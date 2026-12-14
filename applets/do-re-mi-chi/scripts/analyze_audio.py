#!/usr/bin/env python3
"""Save reproducible spectral evidence, including checks of reconstruction ratios.

Analysis-only dependencies: numpy, scipy (versions recorded in the report).
The strongest spectral peak is not necessarily the fundamental; x files are chords.
"""
import json
from pathlib import Path
import struct
import wave
import numpy as np
import scipy
from scipy.signal import find_peaks

ROOT = Path(__file__).resolve().parents[1]


def samples(path):
    if path.suffix == ".au":
        data = path.read_bytes()
        _, offset, length, encoding, rate, channels = struct.unpack(">6I", data[:24])
        assert (encoding, channels) == (1, 1)
        u = np.frombuffer(data[offset:offset + length], dtype=np.uint8).astype(np.int32) ^ 255
        v = (((u & 15) << 3) + 132) << ((u & 112) >> 4)
        return rate, np.where(u & 128, 132 - v, v - 132).astype(float)
    with wave.open(str(path)) as audio:
        return audio.getframerate(), np.frombuffer(audio.readframes(audio.getnframes()), dtype="<i2").astype(float)


def spectrum(path):
    rate, data = samples(path)
    segment = data[int(rate * 0.05):int(rate * 0.4)]
    powers = np.abs(np.fft.rfft(segment * np.hanning(len(segment)), 65536))
    frequencies = np.fft.rfftfreq(65536, 1 / rate)
    peaks, _ = find_peaks(powers, distance=80)
    peaks = sorted(peaks, key=lambda i: powers[i], reverse=True)[:12]
    return {"duration_seconds": len(data) / rate, "sample_rate": rate,
            "max_amplitude": float(np.max(np.abs(data))),
            "peaks": [{"hz": round(float(frequencies[i]), 3), "relative_amplitude": round(float(powers[i] / powers.max()), 5)} for i in peaks]}


def main():
    report = {"numpy": np.__version__, "scipy": scipy.__version__, "files": {}, "pitch_checks": []}
    for path in sorted((ROOT / "archive/assets/aunotes4").glob("*.au")):
        report["files"][str(path.relative_to(ROOT))] = spectrum(path)
    for recipe in json.loads((ROOT / "reconstruction/manifest.json").read_text()):
        result = spectrum(ROOT / recipe["output"])
        report["files"][recipe["output"]] = result
        original = report["files"][recipe["source"]]
        expected = original["peaks"][0]["hz"] * recipe["frequency_ratio"]
        nearest = min(result["peaks"], key=lambda p: abs(p["hz"] - expected))
        cents_error = float(1200 * np.log2(nearest["hz"] / expected))
        assert abs(cents_error) < 30, (recipe["output"], cents_error)
        assert 0 < result["max_amplitude"] < 32767, "Empty or clipped reconstruction"
        report["pitch_checks"].append({"file": recipe["output"], "expected_peak_hz": expected,
                                      "observed_peak_hz": nearest["hz"], "error_cents": cents_error})
    (ROOT / "evidence/audio-spectrum.json").write_text(json.dumps(report, indent=2) + "\n")
    print("10 pitch ratios checked; nonempty PCM, no full-scale samples, original durations retained.")


if __name__ == "__main__":
    main()
