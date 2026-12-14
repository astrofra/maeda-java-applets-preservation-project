#!/usr/bin/env python3
"""Verify cross-language host timing, with expectations independent of the clocks."""
import argparse
from datetime import date
import hashlib
import json
from pathlib import Path

p = argparse.ArgumentParser()
p.add_argument('java', type=Path)
p.add_argument('native', type=Path)
p.add_argument('--report', type=Path, required=True)
a = p.parse_args()
assert a.java.read_bytes() == a.native.read_bytes(), 'Java/native runtime timing traces differ'
rows = {r.split()[0]: list(map(int, r.split()[1:])) for r in a.native.read_text().splitlines()}
for t in range(10000, 14001, 1000):
    expected = rows[f'cadence-30-{t}']
    for mode in ['60', '144', 'jitter']:
        assert rows[f'cadence-{mode}-{t}'] == expected, (mode, t)
    assert expected[-6] == (t - 10000) // 10 + 1
    assert expected[-1] == t
assert rows['boundary-250'][-6] == 27 and rows['boundary-250'][-3] == 1
assert rows['boundary-251'][-6] == 2 and rows['boundary-251'][-3] == 0
assert rows['pause-10050'] == rows['pause-10060'], 'Input must not advance a suspended game'
assert rows['pause-10050'][-6] == 1
assert rows['pause-10100'][-6] == 2 and rows['pause-10100'][-1] == 10100
assert rows['pause-10110'][-6] == 3
assert rows['elapsed-timeout'][0] == 4 and rows['elapsed-timeout'][-3] == 0
assert rows['elapsed-timeout'][-6] == rows['elapsed-playing'][-6] + 1
assert rows['elapsed-life'][4] == 2
assert rows['elapsed-restart'][0] == 0 and rows['elapsed-restart'][4] == 3
assert rows['elapsed-restart'][-1] == 72513
assert rows['elapsed-after-restart'][-1] == 72520
assert rows['elapsed-after-restart'][-6] == rows['elapsed-restart'][-6] + 1
assert rows['elapsed-blur'][-3] == 0
report = dict(date=date.today().isoformat(), java_native_identical=True, checkpoints=len(rows),
              trace_sha256=hashlib.sha256(a.native.read_bytes()).hexdigest(),
              cadence_cases=['30 Hz', '60 Hz', '144 Hz', 'jitter 2–120 ms'],
              fixed_step_ms=10, ticks_per_four_seconds_including_origin=401,
              scenarios=['timed mouse movement/press/release/drag and keyboard input',
                         'exact 250 ms vs 251 ms overdue threshold',
                         'short explicit suspension/resume and ignored suspended input',
                         '60.5-second stall, cleared held input, timeout and life decrement',
                         'restart between ticks without moving simulation time backwards',
                         'focus loss releases input'],
              scope='Production Java Swing scheduler/listeners and shared native/WASM GameLoop with controlled clocks; real display hardware rates are not emulated')
a.report.parent.mkdir(parents=True, exist_ok=True)
a.report.write_text(json.dumps(report, indent=2) + '\n')
print(f'PASS: {len(rows)} identical Java/native checkpoints, 30/60/144 Hz + jitter, input, stalls and suspension')
