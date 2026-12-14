# Shared simulation timing

The user requested a common timing policy for Java, native C++ and WebAssembly
on 2026-10-01, after the initial WASM port. The original selected ring adds an
integer angle on every update; other rings and the round clock use elapsed time.
A 10 ms timer or a sleep after rendering therefore does not by itself guarantee
consistent rotation speed. Earlier controlled pixel comparisons did not test
callback cadence.

## Policy

All ports now use fixed **10 ms simulation substeps**. One display callback may
execute zero, one or several steps. The clock advances its scheduled timestamp
by 10 ms after each step, independently of the time taken to calculate or display
it. The nominal rate is 100 Hz, derived from the recovered worker delay.

- Native C++ and WASM use the same `native-sdl2/src/fixed_step_clock.hpp` and
  `game_loop.hpp`. Java uses `FixedStepClock.java` through the production Swing
  host in `IdlePanel5.java`.
- Each step receives its scheduled time, not the current callback time. Java
  temporarily supplies that timestamp through `nowMillis()` while rendering.
- Old due steps are settled before newly observed mouse/key/restart input is
  applied. Press and release retain the original immediate extra simulation
  step, including a click that begins and ends between display callbacks. These
  extra input steps are intentionally excluded from scheduled-tick counts.
- If the oldest due step is **more than 250 ms late**, discard that backlog,
  release held input and perform one update at current time. At exactly 250 ms
  late the pending steps still run (at most 26 steps per ordinary catch-up).
- Minimize/hidden state stops simulation updates and releases held input.
  Explicit resume discards the paused interval and performs one current step,
  even if the suspension was short. Input while suspended does not advance or
  modify the game. Focus loss without suspension releases held input.
- An active 60-second attempt continues to expire while suspended. The original
  model still chooses the play start on its first completed-countdown update.
  There is no change to this rule, score, lives or collision arithmetic.
- A restart between ticks does not reset the fixed time grid or let a later
  simulation step use a timestamp older than the restart.

The pattern is the fixed-substep loop commonly used in physics engines. There
is no newly introduced physics engine and no fractional delta scaling of the
original integer calculations. The recovered drawing routine also advances the
game: its CPU drawing still runs per substep. Swing painting / SDL presentation
shows the final buffer after the catch-up batch, independently of simulation.
No visual interpolation between adjacent simulation states was added.

The 250 ms bound is an explicit responsiveness policy, not a claim that speed
stays unchanged under arbitrarily slow hardware. Normal callback cadence and
short jitter preserve the scheduled updates; long stalls deliberately skip old
movement while consuming elapsed game time. These rules normalize restoration
speed around the original nominal interval; they do not establish the exact
speed of a 1998 browser/JVM on period hardware.

## Validation

`tools/timing-scenarios.py` generates identical timestamped input with 30, 60,
144 Hz callbacks and irregular 2–120 ms intervals. `TimingReference.java`
exercises the actual Java host clock and mouse/key listeners on the EDT, while
`roulette_timing_tests` exercises the same `GameLoop` used by both SDL hosts.
The browser validator drives that runtime inside the delivered WASM binary.

All three produce **32 identical checkpoints**, containing ring arrays, state,
timer values, input state, scheduled-tick counts and the last simulation time.
The regular/jittered four-second scenarios each perform **401 scheduled ticks**,
including the initial tick at time zero, with the same mouse/keyboard inputs.
Additional checks cover the 250/251 ms overdue boundary, short pause/resume,
ignored input while paused, a 60.5-second stall, timeout/life decrement, restart
between ticks and blur. Explicit expected counts and state assertions supplement
the cross-language comparisons.

The existing 800 field / 46 timeline state checks and 27 visual comparisons
still pass. Chrome 154.0.8037.58 and Firefox 155.0 match native C++ pixels exactly;
the Java raster tolerance remains unchanged. Java's visible-window smoke test
and the native SDL window smoke test passed again, including real minimize and
restore. The updated upload ZIP was extracted outside the repository and tested
in both browsers with all prior asset, input and failure-path checks.

These are controlled callback schedules plus live host smoke tests, not a claim
that physical displays were switched between 30/60/144 Hz. Native testing remains
macOS arm64 only; Safari and physical mobile devices remain untested.

```sh
./tools/compare-timing.sh              # Java/native clocks, model and input
./tools/compare-native.sh              # original game rules and raster oracle
./desktop/gradlew -p desktop --offline check installDist guiSmoke
./run-cpp.sh --smoke-test
./build-wasm.sh
npm --prefix wasm test                # extracted ZIP, including timing comparison
```

Reports: [Java/native timing](../evidence/timing-comparison.json),
[browser timing and package validation](../evidence/wasm-validation.json).
The root launchers remain `run.sh`, `run-cpp.sh` and `run-wasm.sh`.
