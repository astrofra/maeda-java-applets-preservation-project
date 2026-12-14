#!/usr/bin/env python3
"""Derive missing audio, with provenance. Requires FFmpeg with rubberband.

Pitch assignments are inferred from the chromatic a/b series and major x chords.
They are restoration hypotheses, not recovered original recordings.
"""
import hashlib
import json
from pathlib import Path
import struct
import subprocess
import wave

ROOT = Path(__file__).resolve().parents[1]
# target, source, semitones. Octave counterparts are preferred when available.
RECIPES = [
    ("3a", "3b", -12), ("6a", "6b", -12), ("9a", "9b", -12), ("11a", "11b", -12),
    ("2b", "2a", 12), ("5b", "5a", 12), ("x1", "x13", -12),
    ("x4", "x3", 1), ("x7", "x6", 1), ("x12", "x11", 1),
]


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    version = subprocess.check_output(["ffmpeg", "-version"], text=True).splitlines()[0]
    records = []
    for target, source, semitones in RECIPES:
        original = ROOT / f"archive/assets/aunotes4/{source}.au"
        output = ROOT / f"reconstruction/audio/aunotes4/{target}.wav"
        assert not (ROOT / f"archive/assets/aunotes4/{target}.au").exists(), "Original now available; review recipe"
        output.parent.mkdir(parents=True, exist_ok=True)
        _, _, frames, encoding, rate, channels = struct.unpack(">6I", original.read_bytes()[:24])
        assert (encoding, channels) == (1, 1)  # 8-bit mono mu-law, one byte per frame
        ratio = 2 ** (semitones / 12)
        duration = frames / rate
        filters = (f"aresample=48000,rubberband=tempo=1:pitch={ratio:.15g}:pitchq=quality:window=long:transients=smooth:detector=soft,"
                   f"aresample={rate},apad=whole_len={frames},atrim=end_sample={frames},"
                   f"afade=t=out:st={duration - 0.01:.9f}:d=0.01")
        command = ["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", str(original),
                   "-af", filters, "-c:a", "pcm_f32le", "-ar", str(rate), "-ac", "1", "-f", "f32le", "-"]
        # Keep floating-point overshoots until we can prevent PCM clipping.
        raw = subprocess.check_output(command)
        values = [v[0] for v in struct.iter_unpack("<f", raw)]
        assert len(values) == frames
        peak = max(abs(value) for value in values)
        assert peak > 0
        gain = min(1.0, 0.95 / peak)
        pcm = [round(value * gain * 32767) for value in values]
        with wave.open(str(output), "wb") as audio:
            audio.setnchannels(1); audio.setsampwidth(2); audio.setframerate(rate)
            audio.writeframes(struct.pack(f"<{len(pcm)}h", *pcm))
        with wave.open(str(output)) as audio:
            assert (audio.getnframes(), audio.getframerate(), audio.getnchannels(), audio.getsampwidth()) == (frames, rate, 1, 2)
        records.append({
            "status": "reconstructed-not-original", "target_resource": f"aunotes4/{target}.au",
            "source": str(original.relative_to(ROOT)), "source_sha256": sha(original),
            "output": str(output.relative_to(ROOT)), "sha256": sha(output),
            "semitones": semitones, "frequency_ratio": ratio, "duration_seconds": duration,
            "method": "Rubber Band pitch shift, tempo=1, long window, smooth/soft; 48 kHz intermediate; float peak control at 0.95; 8 kHz PCM16 output; 10 ms end fade",
            "gain": gain,
            "ffmpeg": version, "filter": filters,
            "confidence": "inferred pitch; historical timbre and envelope unverified",
        })
        print(f"{target}.wav <- {source}.au: {semitones:+d} semitones, ratio {ratio:.9f}")
    (ROOT / "reconstruction/manifest.json").write_text(json.dumps(records, indent=2) + "\n")


if __name__ == "__main__":
    main()
