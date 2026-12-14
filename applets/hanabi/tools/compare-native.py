#!/usr/bin/env python3
"""Compare model traces exactly and independent Java/C++ raster outputs with edge tolerance."""
import argparse
import hashlib
import json
from pathlib import Path


def ppm(path):
    data = path.read_bytes()
    header = b"P6\n400 420\n255\n"
    if not data.startswith(header) or len(data) != len(header) + 400 * 420 * 3:
        raise ValueError(f"Unexpected PPM: {path}")
    return [data[i:i+3] for i in range(len(header), len(data), 3)]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("java", type=Path)
    parser.add_argument("native", type=Path)
    parser.add_argument("--report", type=Path, required=True)
    args = parser.parse_args()
    report = {"date": "2026-10-01", "state_comparisons": {}, "frames": [],
              "tolerance": {"changed_pixel_fraction": 0.003,
                            "unmatched_3x3_neighborhood_pixels": 8,
                            "per_channel_rounding": 2}}
    for name in ("states.txt",):
        java = (args.java / name).read_bytes()
        native = (args.native / name).read_bytes()
        if java != native:
            for index, (a, b) in enumerate(zip(java.splitlines(), native.splitlines())):
                if a != b:
                    raise AssertionError(f"{name} differs at line {index+1}:\nJava {a!r}\nC++ {b!r}")
            raise AssertionError(f"{name}: trace lengths differ")
        report["state_comparisons"][name] = {"rows": len(java.splitlines()), "identical": True,
                                              "sha256": hashlib.sha256(java).hexdigest()}
    states = dict(line.split(" ",1) for line in java.decode().splitlines())
    reference = states["cadence-30"]
    for cadence in (60,144,"jitter"):
        if states[f"cadence-{cadence}"] != reference:
            raise AssertionError(f"Callback-dependent simulation: {cadence}")
    if reference.split()[:2] != ["1202","0"]:
        raise AssertionError("Expected 1202 fixed ticks and no stall rebases")
    for name,expected in {"gap-250":(51,0),"gap-251":(52,1),"backwards":(52,1),
                          "suspended":(72,1),"resumed":(73,1),"after-resume":(113,1)}.items():
        if tuple(map(int,states[name].split()[:2])) != expected:
            raise AssertionError(f"Clock policy failed: {name}")
    if states["gap-251"] != states["backwards"]:
        raise AssertionError("A backwards callback altered model state")
    # First firework's fuse must be cleared during stall and suspension, without ignition.
    for name in ("gap-251","suspended","resumed","after-resume"):
        values=states[name].split()
        if values[10:14] != ["-1","-1","-1","0"]:
            raise AssertionError(f"Stale hover ignited or remained armed: {name}")
    report["scheduling"] = {"callback_rates_hz":[30,60,144],"jitter":True,
                            "equal_model_and_tick_count":True,"ticks":1202,
                            "stall_boundary_suspend_resume_input":True}
    frames = sorted(args.java.glob("*.ppm"))
    if not frames:
        raise AssertionError("No comparison frames")
    for file in frames:
        java = ppm(file)
        native = ppm(args.native / file.name)
        changed = [i for i, (a, b) in enumerate(zip(java, native)) if a != b]
        unmatched = 0
        rounding_only = 0
        for i in changed:
            if max(abs(a-b) for a,b in zip(java[i],native[i])) <= 2:
                rounding_only += 1
                continue
            x, y = i % 400, i // 400
            neighbors = [yy * 400 + xx for yy in range(max(0, y-1), min(420, y+2))
                         for xx in range(max(0, x-1), min(400, x+2))]
            if not any(java[i] == native[k] for k in neighbors) or not any(native[i] == java[k] for k in neighbors):
                unmatched += 1
        diff = len(changed) / len(java)
        far = unmatched / len(java)
        report["frames"].append({"name": file.stem, "changed_pixels": len(changed),
                                 "changed_fraction": diff, "unmatched_neighbors": unmatched, "rounding_only": rounding_only})
        if diff > 0.003 or unmatched > 8:
            raise AssertionError(f"{file.name}: {diff:.3%} changed, {far:.3%} beyond edge tolerance")
    report["max_changed_fraction"] = max(frame["changed_fraction"] for frame in report["frames"])
    report["max_unmatched_neighbors"] = max(frame["unmatched_neighbors"] for frame in report["frames"])
    args.report.write_text(json.dumps(report, indent=2) + "\n")
    print(f"PASS: {report['state_comparisons']['states.txt']['rows']} identical Hanabi state snapshots;")
    print(f"{len(frames)} frames within tolerance, max {report['max_changed_fraction']:.3%} changed pixels, "
          f"max {report['max_unmatched_neighbors']} pixels outside the 3x3 neighborhood check.")


if __name__ == "__main__":
    main()
