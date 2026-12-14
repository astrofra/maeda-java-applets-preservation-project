#!/usr/bin/env python3
"""Exercise every original firework type, phase, recovery, input and calendar boundaries."""
from pathlib import Path
import sys

lines=[]
for seed in (0, 1, 42, 1997):
    lines += [f"RESET {seed} 2026-10-01", f"MARK seed-{seed}-idle capture"]
    for day in range(7):
        lines.append(f"IGNITE 1000 {day}")
    for time in range(1005, 8001, 5):
        lines.append(f"STEP {time}")
        if time % 100 == 0:
            lines.append(f"MARK seed-{seed}-t-{time}" + (" capture" if time in (1100,1500,2000,2500,3000,3500,4000,4500,5000,6000,7000,8000) else ""))
lines += ["RESET 1997 2026-10-01", "MOVE 104 372 0", "STEP 1100", "STEP 1599", "MARK hover-before", "STEP 1600", "MARK hover-after capture",
          "MOVE 136 372 1", "CLICK 1601", "MOVE 136 372 0", "STEP 1605", "MARK click capture", "CLEAR", "STEP 1610", "MARK clear"]
for i,date in enumerate(("2027-01-01","2024-02-29","2026-10-04","2000-03-01","2100-03-01")):
    lines += [f"DATE {date}",f"STEP {2000+i*5}",f"MARK date-{date} capture"]
# Actual runtime schedulers: callbacks at multiple rates, jitter and input between ticks.
for cadence in (30, 60, 144, "jitter"):
    lines += ["RUNTIME 1997 2026-10-01 1000"]
    if cadence == "jitter":
        pulses=[];time=1000;intervals=(1,49,7,120,3,80,17);i=0
        while time < 9000:
            time += intervals[i % len(intervals)];i+=1
            if time < 9000: pulses.append(time)
    else:
        pulses=[1000 + int(i*1000/cadence) for i in range(1,8*cadence)]
    events={1033:"PRESS 1033 296 372",1034:"RELEASE 1034 296 372",
            1401:"MOTION 1401 250 300",1500:"FOCUS 1500",
            3001:"MOTION 3001 104 372",3600:"FOCUS 3600",
            4901:"MOTION 4901 136 372",5200:"SUSPEND 5200",
            7200:"RESUME 7200",7601:"PRESS 7601 232 372",7602:"RELEASE 7602 232 372"}
    for time in sorted(set(pulses)|set(events)|{9000}):
        lines.append(f"PULSE {time}")
        if time in events:lines.append(events[time])
    lines.append(f"CLOCKMARK cadence-{cadence}")
# Catch-up boundary, suspended input, backwards callbacks, stale hover and resume.
lines += ["RUNTIME 42 2026-10-01 1000", "MOTION 1001 104 372", "PULSE 1250", "CLOCKMARK gap-250",
          "PULSE 1501", "CLOCKMARK gap-251", "PULSE 1500", "CLOCKMARK backwards",
          "SUSPEND 1601", "PRESS 1700 104 372", "PULSE 2600", "CLOCKMARK suspended",
          "RESUME 3000", "CLOCKMARK resumed", "PULSE 3200", "CLOCKMARK after-resume"]
Path(sys.argv[1]).write_text("\n".join(lines)+"\n")
