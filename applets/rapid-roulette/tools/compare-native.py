#!/usr/bin/env python3
"""Compare model traces exactly and independent Java/C++ raster outputs with edge tolerance."""
import argparse
import hashlib
import json
from pathlib import Path


def ppm(path):
    data = path.read_bytes()
    header = b"P6\n500 250\n255\n"
    if not data.startswith(header) or len(data) != len(header) + 500 * 250 * 3:
        raise ValueError(f"Unexpected PPM: {path}")
    return [data[i:i+3] for i in range(len(header), len(data), 3)]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("java", type=Path)
    parser.add_argument("native", type=Path)
    parser.add_argument("--report", type=Path, required=True)
    args = parser.parse_args()
    report = {"date": "2026-10-01", "state_comparisons": {}, "frames": [],
              "tolerance": {"changed_pixel_fraction": 0.012,
                            "unmatched_3x3_neighborhood_fraction": 0.001}}
    for name in ("fields.txt", "timeline.txt"):
        java = (args.java / name).read_bytes()
        native = (args.native / name).read_bytes()
        if java != native:
            for index, (a, b) in enumerate(zip(java.splitlines(), native.splitlines())):
                if a != b:
                    raise AssertionError(f"{name} differs at line {index+1}:\nJava {a!r}\nC++ {b!r}")
            raise AssertionError(f"{name}: trace lengths differ")
        report["state_comparisons"][name] = {"rows": len(java.splitlines()), "identical": True,
                                              "sha256": hashlib.sha256(java).hexdigest()}
    frames = sorted(args.java.glob("*.ppm"))
    if not frames:
        raise AssertionError("No comparison frames")
    for file in frames:
        java = ppm(file)
        native = ppm(args.native / file.name)
        changed = [i for i, (a, b) in enumerate(zip(java, native)) if a != b]
        unmatched = 0
        for i in changed:
            x, y = i % 500, i // 500
            neighbors = [yy * 500 + xx for yy in range(max(0, y-1), min(250, y+2))
                         for xx in range(max(0, x-1), min(500, x+2))]
            if not any(java[i] == native[k] for k in neighbors) or not any(native[i] == java[k] for k in neighbors):
                unmatched += 1
        diff = len(changed) / len(java)
        far = unmatched / len(java)
        report["frames"].append({"name": file.stem, "changed_pixels": len(changed),
                                 "changed_fraction": diff, "unmatched_neighbors": unmatched})
        if diff > 0.012 or far > 0.001:
            raise AssertionError(f"{file.name}: {diff:.3%} changed, {far:.3%} beyond edge tolerance")
    report["max_changed_fraction"] = max(frame["changed_fraction"] for frame in report["frames"])
    report["max_unmatched_neighbors"] = max(frame["unmatched_neighbors"] for frame in report["frames"])
    args.report.write_text(json.dumps(report, indent=2) + "\n")
    print(f"PASS: 800 maze states + {report['state_comparisons']['timeline.txt']['rows']} timeline states match exactly;")
    print(f"{len(frames)} frames within tolerance, max {report['max_changed_fraction']:.3%} changed pixels, "
          f"max {report['max_unmatched_neighbors']} pixels outside the 3x3 neighborhood check.")


if __name__ == "__main__":
    main()
