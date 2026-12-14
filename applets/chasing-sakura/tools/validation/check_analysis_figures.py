#!/usr/bin/env python3
"""Compare the plotting model with unchanged archived Java bytecode (JDK 21)."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
import generate_analysis_figures as figures
import numpy as np


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home", type=Path, default=os.environ.get("JDK21_HOME"), required="JDK21_HOME" not in os.environ)
    parser.add_argument("--output", type=Path, default=ROOT / "dist/analysis/bytecode-validation.json")
    parser.add_argument("--seed", type=int, default=1234)
    args = parser.parse_args()
    oracle = ROOT / "tools/validation/AnalysisFigureOracle.java"
    java = args.java_home / "bin/java"
    javac = args.java_home / "bin/javac"
    with tempfile.TemporaryDirectory(prefix="sakura-figures-") as temp:
        subprocess.run([str(javac), "-cp", str(ROOT / "archive/classes"), "-d", temp, str(oracle)], check=True)
        result = subprocess.run([str(java), "-cp", os.pathsep.join([temp, str(ROOT / "archive/classes")]),
                                 "AnalysisFigureOracle", str(args.seed)], text=True, capture_output=True, check=True)
    actual = {}
    for line in result.stdout.splitlines():
        name, value = line.split("=", 1)
        actual[name] = np.array(json.loads(value))
    m = figures.Model(args.seed)
    expected = {"song": m.song, "font": m.font,
                "flowers": [m.flower(angle, size) for size in [9, 6] for angle in [0, 1, figures.F32(np.cos(1000) * np.pi / 3000)]],
                "vertices": [m.polygon([150, 200, a], size) for size in [5, 20] for a in range(360)],
                "warps": [figures.warp(m.scattered(), m.flower(), t) for t in [0, 1, 250, 500, 999, 1000]],
                "fade": [figures.blend(m.babyblue, m.cursor, figures.F32(t) / figures.F32(500)) for t in [0, 10, 125, 250, 375, 499, 500]],
                "radii": m.rings()[0], "ring_colors": m.rings()[1], "random_pinks": m.random_pinks,
                "moves": [figures.move([x, y, 358], [9, -5], t) for x, y, t in [(291, 2, 100), (292, 3, 100), (2, 0, 150), (270, 300, 350)]],
                "captures": [[int(figures.caught([159, 195], [mx, 195], 11))] * 3 for mx in [159, 169, 170]]}
    # Rasterize the actual Matplotlib artists' logical rectangles independently
    # of the AWT oracle, so a wrong dot_text() mapping is caught too.
    for mode, name in enumerate(["normal", "point", "vertical"]):
        fig, ax = figures.plt.subplots()
        figures.dot_text(ax, m, "6", 20, 60, 4, mode=name)
        pixels = set()
        for rect in ax.patches:
            x, y = rect.get_xy()
            for xx in range(int(x), int(x + rect.get_width())):
                for yy in range(int(y), int(y + rect.get_height())):
                    pixels.add((xx, yy))
        expected[f"glyph_{mode}"] = sorted(pixels, key=lambda point: (point[1], point[0]))
        figures.plt.close(fig)
    if set(actual) != set(expected):
        raise AssertionError(f"Unexpected oracle fields: {set(actual) ^ set(expected)}")
    checks = {}
    for key, value in expected.items():
        value = np.asarray(value).reshape(-1)
        if not np.array_equal(actual[key], value):
            mismatches = np.flatnonzero(actual[key] != value)
            raise AssertionError(f"{key}: mismatches at {mismatches[:10]} (Java/Python "
                                 f"{actual[key][mismatches[:10]]}/{value[mismatches[:10]]})")
        checks[key] = {"match": True, "integer_values": len(value)}
    report = {"description": "Python model versus unchanged archived bytecode; not AWT/Matplotlib image equality",
              "seed": args.seed, "checks": checks,
              "integer_values_compared": sum(check["integer_values"] for check in checks.values()),
              "jdk": subprocess.run([str(java), "-version"], capture_output=True, text=True, check=True).stderr.strip(),
              "sources_sha256": {str(p.relative_to(ROOT)): figures.sha256(p) for p in [
                  oracle, Path(__file__).resolve(), Path(figures.__file__), ROOT / "archive/classes/game2panel.class",
                  ROOT / "archive/classes/IdlePanel3.class"]},
              "substitutions": ["Applet parameter host returns null", "BufferedImage scratch surfaces", "No audio playback",
                                "drawrotrect argument recorder only during warp comparison", "Explicit state, seed and timestamps"]}
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n")
    print(f"PASS: {len(checks)} comparisons, {report['integer_values_compared']} integer values; {args.output}")


if __name__ == "__main__":
    main()
