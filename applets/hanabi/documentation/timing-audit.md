# Java timing audit — 2026-10-01

> Historical audit of the Java implementation at `e483167`. The later Hanabi
> C++ restoration corrects both Java and C++ scheduling; see [current timing](timing.md).
> Measurements below are preserved rather than rewritten as current results.


Audited runtime: commit `26b3de5`. The user requested verification against the
current `reactivate-maeda-java` skill, specifically its **Simulation cadence across
ports** section. This milestone adds diagnostics and documentation; production
Java sources and their scheduling behavior are unchanged.

## Conclusion

The port does **not yet satisfy the skill's cadence requirements**. It has a
monotonic clock and correctly keeps simulation out of Swing paint, but still runs
one state-mutating redraw per timer callback, without fixed-step accumulation or
catch-up. A 5 ms Swing timer is not a guaranteed 200 simulation updates per second.

There is no single global speed multiplier to correct. Most trajectories and
phase durations use elapsed milliseconds; flame cycling, random draws, stored
positions at phase transitions, and recovery transitions also depend on the
callbacks that actually occur. Lower update rates change the visual sequence
without proportionally lengthening each firework's nominal duration.

## Recovered timing evidence

- `source/cfr/IdlePanel.java` and `evidence/IdlePanel.javap.txt`: the original loop
  draws and **then** sleeps 5 ms. Its actual period also includes drawing cost and
  scheduling delays. 200 updates/s is a nominal upper bound, not measured
  historical performance. The skill's 10 ms Rapid Roulette example does not apply
  to Hanabi.
- `source/cfr/cal3panel.java`: each redraw reads `System.currentTimeMillis()`.
  `hanabi` computes its phases and many positions from elapsed milliseconds.
- Original type durations (0 through 6): 6000, 2800, 1500, 3000, 3000, 4000,
  3000 ms. Hover fuse: 500 ms. Recovery fade parameter: 600 ms, starting near the
  end of the effect. These constants and arithmetic are retained.
- `desktop/src/main/java/IdlePanel.java:21`: `Timer(5)` calls exactly one
  `advance(now())`. Actual inspection confirms `coalesces=true`.
- `cal3panel.flicker`, `drawkrisflame`, and several `hanabi.draw*` methods mutate
  flame indices or consume random values on every redraw. The original shared
  random stream therefore advances a different amount at different callback rates.
- `hanabi.drawrise` stores `cury`; later explosion phases reuse the last sampled
  ascent position. Skipping the transition can shift the explosion center.

## Controlled callback replay

Command, requiring a graphical session for its subsequent live checks:

```sh
./desktop/gradlew -p desktop --offline --no-daemon timingAudit
```

`TimingAudit` exercises the production `advance(timestamp)` path once per imposed
callback, using the actual model/rendering code. Each scenario uses seed 1997,
date 2026-10-01, type 0 ignited at t=1000 ms, and seven seconds of elapsed time.
These are controlled callback **delivery** rates, not physical display refresh
rates and not an independent implementation of the scheduler. The next section
measures the actual Swing timer.

| Callback scenario | Updates in 7 s | Random calls | Effect ends after | Fully recovered after |
| --- | ---: | ---: | ---: | ---: |
| 30 Hz | 210 | 16,801 | 6033 ms | 6367 ms |
| 60 Hz | 420 | 33,451 | 6017 ms | 6333 ms |
| 144 Hz | 1008 | 80,098 | 6007 ms | 6306 ms |
| 200 Hz | 1400 | 111,151 | 6005 ms | 6310 ms |
| Jitter, 3–39 ms intervals | 420 | 33,451 | 6007 ms | 6326 ms |
| 200 Hz with 1 s stall | 1201 | 94,360 | 6005 ms | 6310 ms |

At four seconds, all four regular rates reach phase 1 and an explosion-center
Y coordinate of 55, but their frame hashes and random-stream positions differ.
The one-second stall scenario misses 199 intermediate updates and leaves Y at 58
instead of 55. It does not catch up. The tested jitter sequence happens to produce
the same four-second image as regular 60 Hz, but its completion/recovery timing
still differs. Raw values and hashes are in `evidence/java-timing-audit.txt`.

The 500 ms hover fuse passes when callbacks straddle its deadline. This confirms
elapsed-time semantics, not guaranteed input latency during an EDT stall.

## Live host measurement and suspension

Host: macOS 14.1 arm64 / OpenJDK 25.0.2. A real visible window runs the production
Swing timer and renderer. After a 200 ms warmup, a type 0 firework is measured for
about 1.5 seconds. The diagnostic subclass records redraw timestamps.

| Scenario | Measured updates/s | Median interval | Longest interval |
| --- | ---: | ---: | ---: |
| Normal | 161.81 | 6 ms | 7 ms |
| One intentional 120 ms EDT blockage | 151.17 | 6 ms | 128 ms |

These short measurements include instrumentation and reflect this run on this
host. They are not a monitor-FPS measurement or a benchmark of a 1997 browser.
The blocked case directly demonstrates a gap without subsequent fixed-step
catch-up. The duration-based motion is not uniformly slowed by the ratio 162/200.

Calling the same `stop()`/`start()` methods used for minimize/restore produced
zero updates while stopped, but the clock advanced **1807 ms**, and phase time
jumped forward by the same amount immediately on resumption. The current policy
pauses rendering/ticks, **not elapsed animation time**. It was previously described
too loosely as a pause. The original code also used wall-clock timestamps, so this
is not proof that the port introduced that behavior; the current skill requires
the policy to be explicit and tested.

An additional controlled input case confirms a stale hover fuse: `stop()` clears
the held button and pointer, but not each firework's `flamet`. Returning to the
same day before the first resumed update can ignite immediately from the old fuse.
Press handling also mutates state immediately, without an earlier-due-ticks policy.
These paths need attention when implementing an accumulator.

## What the earlier validation proves

The 924 original-bytecode pixel comparisons establish reconstruction fidelity for
identical explicitly supplied timestamps and random state. They do **not** establish
equivalent scheduling, execution speed, jitter response, or pause behavior. There
is no historical timing capture in the archive with which to establish the exact
perceived speed on the original hardware.

## Recommended correction, not applied by this audit

1. Establish a documented 5 ms fixed simulation step from Hanabi's own timing
   evidence. Treat this as a normalized restoration cadence, not a measured
   historical rate. Feed scheduled monotonic timestamps to the existing renderer;
   it currently performs simulation/random updates and must run once per substep.
2. Use elapsed-time accumulation so ordinary late callbacks process all due
   substeps, then request one presentation. Preserve the original formulas and
   operation order instead of multiplying movement by variable frame time.
3. Choose and document a bounded catch-up policy for long stalls and whether
   minimizing pauses animation time or allows it to advance. Keep the civil
   calendar clock separate. Clear stale button/hover state on suspension.
4. Process previously due substeps before applying newly observed input, preserve
   short-click behavior, and guarantee monotonic simulation timestamps on restart.
5. Test the revised actual scheduler at 30/60/144 Hz, with jitter, stalls, input
   and suspension. Compare update counts, state, random stream and phase timers;
   retain original-bytecode rendering comparisons and live host checks.

No runtime correction or additional port was requested or made in this audit.
