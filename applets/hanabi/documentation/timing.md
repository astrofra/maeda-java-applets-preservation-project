# Shared Java, C++ and WebAssembly timing

The earlier [Java timing audit](timing-audit.md) describes commit `e483167` and
remains historical evidence. The native restoration milestone implements its
recommended correction in both existing ports.

The recovered `IdleApplet.run()` requests a **5 ms sleep**. Hanabi combines
elapsed-time trajectories with per-draw random consumption, flicker and stored
positions. A callback that draws once every 33 ms therefore cannot replace the
nominal loop faithfully merely by receiving the correct elapsed timestamp.

Both ports now use scheduled 5 ms simulation timestamps. A Swing callback or SDL
loop iteration executes every due step, then presents the latest result. Drawing
still runs within each step because the recovered routines mutate state. Java
repaint paints the saved image; it does not advance the artwork. SDL presentation
also has no simulation side effects. Integer arithmetic is not rescaled by a
variable delta time.

## Explicit policy

- Initial start executes one step at the current positive monotonic timestamp.
  Subsequent steps are scheduled at +5 ms intervals. Repeated start while already
  running does not add an extra step.
- Gaps **up to and including 250 ms** catch up completely. A gap **over 250 ms**
  clears stale input, drops the old backlog, rebases to the current timestamp and
  executes one step. This bounds work after long host stalls. An elapsed-time
  trajectory can jump after such a stall; that is an explicit tradeoff.
- Older due steps run before newly observed pointer/button/focus input. A quick
  press keeps the Java restoration's double `fire(time,true)` call to arm a fuse
  and request ignition, with no extra drawing or simulation step. Rendering
  commits the ignition at the next scheduled step.
- Focus loss and mouse exit clear the held button, pointer and hover fuse.
  They do not suspend animation. Minimize/hidden stops scheduled updates and
  clears input. Input received during an established suspension is ignored.
- The monotonic elapsed clock **continues while minimized**, preserving the
  earlier restoration's elapsed-time behavior. Resume rebases, executes one
  current step and does not replay hidden ticks. An in-flight effect can advance
  to another phase or finish on return. No pre-suspension hover fuse survives.
- Backwards callback timestamps are ignored. Normal clocks are monotonic;
  the guard is also covered by controlled tests.

The Java and C++ clock implementations live in `FixedStepClock.java` and
`native-sdl2/src/clock.hpp`; the input adapters are `IdlePanel.java` and
`native-sdl2/src/runtime.hpp`. The native event loop invokes this same tested
runtime rather than duplicating its scheduler.

## Controlled and live results (2026-10-01)

`./tools/compare-native.sh` drives both actual runtime schedulers at 30, 60 and
144 callbacks/s, plus irregular 1–120 ms intervals. Identical input timestamps
include quick clicks, hover, focus clearing, minimize/resume and another click.
All runs end with **1,202 simulation steps**, zero unplanned rebases and identical
recorded state in both languages. Additional checks cover the 250/251 ms boundary,
backwards callbacks, suspended press rejection and cleared hover on resume.
Native CTest also compares final pixels at 30/60/144/200 Hz. These are controlled
simulations of callback delivery, not measurements on monitors at those rates.

On this macOS host, the live Swing diagnostic recorded 301 updates over 1.501 s
both normally and with a deliberate 120 ms EDT blockage, with 5 ms between
scheduled timestamps. Its measured rate was about 200.5 updates/s (endpoint
rounding includes an initial/final tick). The old audit measured about 162/s
without catch-up. A live SDL run, launched from `/tmp` with networking blocked,
recorded 380 simulation steps over 1,900 ms, 200 presented frames and zero stall
rebases. Display frame rate and simulation cadence are now independent.

The native minimize/restore smoke test observed one bounded rebase during the
host's window transition; it still passed suspension, resume, input clearing
and shutdown checks. The Java suspension diagnostic executed zero hidden steps
and observed 1,806 ms of elapsed phase time on return, as intended by this policy.

`timingAudit` retains a clearly labelled **legacy replay** using direct
`advance(timestamp)` calls to explain the old rate dependence; that section
bypasses the new scheduler. Its later live sections measure the current runtime.
No test establishes how fast a particular 1997 browser/JVM/computer executed the
original applet. The 200 Hz target is an interpretation of the recovered nominal
5 ms delay, made consistent across the restored ports.

## WebAssembly extension (2026-10-01)

The browser port compiles the native `Runtime` and `FixedStepClock` directly.
requestAnimationFrame supplies callback opportunities, while those classes run
the due 5 ms simulation steps. Visibility suspension/rebasing, blur clearing and
input ordering use the same methods as native. Browser local `Date` supplies the
civil calendar separately from the monotonic animation clock.

The extracted upload ZIP passes all 303 recorded Java/native state snapshots in
Chrome and Firefox, including the same 1,202-step 30/60/144 Hz/jitter fixture and
stall/suspension boundaries. Live browser samples are near 200 steps/s; recorded
values and limitations are in `evidence/wasm-validation.json` and
[the web report](wasm-port.md). Browser canvas pixels match native exactly in the
59-frame comparison. No desktop scheduling code was changed for the web port.
