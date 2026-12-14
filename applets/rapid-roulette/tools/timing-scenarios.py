#!/usr/bin/env python3
"""Identical observed input times with regular/jittered display callbacks."""
import sys
from pathlib import Path

lines = ['# label operation absolute-milliseconds optional-arguments; seed 1998, civil time 10:15:30']

def emit(label, op, t, *args):
    lines.append(' '.join(map(str, [label, op, t, *args])))

for mode in ['30', '60', '144', 'jitter']:
    name = 'cadence-' + mode
    emit(name, 'RESET', 10000)
    if mode == 'jitter':
        times = [10000]
        gaps = [7, 31, 2, 85, 13, 120, 6, 19]
        while times[-1] < 14000:
            times.append(min(14000, times[-1] + gaps[(len(times) - 1) % len(gaps)]))
    else:
        hz = int(mode)
        times = [10000 + (n * 1000 + hz // 2) // hz for n in range(hz * 4 + 1)]
    commands = [(t, 0, 'PULSE', []) for t in times]
    inputs = [(10000, 'MOVE', [500, 125]), (10015, 'DOWN', [250, 114]),
              (10018, 'UP', [250, 114]), (11520, 'MOVE', [500, 125]),
              (12237, 'MOVE', [0, 125]), (12343, 'KEY', [108]),
              (12405, 'DOWN', [250, 125]), (12407, 'UP', [250, 125]),
              (12555, 'MOVE', [375, 125]), (12777, 'KEY', [105]),
              (13234, 'DOWN', [300, 125]), (13236, 'DRAG', [450, 126]),
              (13245, 'UP', [450, 126])]
    commands += [(t, 1, op, args) for t, op, args in inputs]
    commands += [(t, 2, 'MARK', []) for t in range(10000, 14001, 1000)]
    for t, _, op, args in sorted(commands):
        emit(f'{name}-{t}' if op == 'MARK' else name, op, t, *args)

for name, gap in [('boundary-250', 260), ('boundary-251', 261)]:
    emit(name, 'RESET', 10000)
    emit(name, 'PULSE', 10000)
    emit(name, 'DOWN', 10000, 250, 114)
    emit(name, 'MARK', 10000 + gap)

emit('pause', 'RESET', 10000)
for op, t, args in [('PULSE', 10000, []), ('DOWN', 10000, [250, 114]),
                    ('SUSPEND', 10005, []), ('MARK', 10050, []),
                    ('DOWN', 10060, [500, 125]), ('MARK', 10060, []),
                    ('RESUME', 10100, []), ('MARK', 10100, []),
                    ('MARK', 10110, [])]:
    emit(f'pause-{t}' if op == 'MARK' else 'pause', op, t, *args)

emit('elapsed', 'RESET', 10000)
emit('elapsed', 'PULSE', 10000)
emit('elapsed', 'DOWN', 10000, 250, 114)
emit('elapsed', 'UP', 10000, 250, 114)
for t in range(10100, 12001, 100): emit('elapsed', 'PULSE', t)
emit('elapsed-playing', 'MARK', 12000)
emit('elapsed', 'DOWN', 12005, 400, 125)
emit('elapsed-timeout', 'MARK', 72500)
emit('elapsed-life', 'MARK', 72510)
emit('elapsed', 'NEW', 72513)
emit('elapsed-restart', 'MARK', 72513)
emit('elapsed-after-restart', 'MARK', 72520)
emit('elapsed', 'DOWN', 72523, 250, 114)
emit('elapsed', 'BLUR', 72524)
emit('elapsed-blur', 'MARK', 72530)

Path(sys.argv[1]).write_text('\n'.join(lines) + '\n')
