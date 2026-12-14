# Desktop fidelity record

The adaptation baseline is the unmodified [CFR output](../source/cfr/cal1.java).
The original is [cal1.class](../archive/classes/cal1.class), SHA-256
`b1cb9f9da7c66ce693c19db760bcb9de11d14a2f49547e3e6a0885421ee0ab29`.
The desktop counterpart is [cal1.java](../desktop/src/main/java/cal1.java).
No recovered method or field has been removed. `cacheg` remains as a documentary
field although the desktop does not retain a window graphics context.

## Complete method correspondence

| Recovered method | Desktop counterpart and change |
| --- | --- |
| `cal1()` | CFR's field initializers retained; implicit constructor now calls `DesktopApplet`. |
| `start()` | Unchanged, including original thread creation and priority order. |
| `stop()` | Cooperative interrupt and engine invalidation replace unsupported `Thread.stop()`. |
| `run()` | Original clock read → `calccurvals()` → `redraw()` → 30 ms sleep; updates run synchronously on the AWT event thread. Loop ends on interruption or engine replacement. |
| `cachestrlens(Graphics)` | Unchanged. |
| `calccurvals()` | Unchanged, including separate `new Date()` and deprecated date accessors. |
| `calcfeb()` | Unchanged, including leap years, redundant margin assignment and initialization-only year labels. |
| `initpaints()` | Unchanged calculations; dispose the temporary font metrics graphics after use. `createImage` now yields a CPU BufferedImage through the adapter. |
| `magicfun(long)` | Unchanged, including the endpoint oddity documented in source findings. |
| `redraw()` | All computation and draw calls unchanged. Removed cached screen-context guard; dispose the offscreen graphics and request repaint instead of drawing through a retained screen context. |
| `getParameterInfo()` | Unchanged, retained as documentary applet metadata. |
| `init()` | Unchanged; same parameter lookup, asset load order, MediaTrackers, size queries, `initpaints()` and `start()`. Services resolve to the adapter. |
| `drawrefline(Graphics)` | Unchanged, including repeated calls. |
| `drawtick(Graphics,int)` | Unchanged. |
| `drawdisp(Graphics)` | Unchanged in full: loops, numeric casts, arithmetic order, integer divisions, font calculations and draw order. |
| `paint(Graphics)` | Presents the completed `gw` buffer, instead of saving a transient window graphics context. Does not advance animation. |
| `handleEvent(Event)` | Original switch, coordinates, fall-through and wall-clock reads retained. Press-time clip-size check uses component bounds because no transient screen context is kept. |

## Platform substitutions

`DesktopApplet` replaces `java.applet.Applet` with an AWT `Panel`; it supplies
only the services used by this work. It returns the original HTML parameter
`macpatch=false`, reads the two original GIFs from local files with ImageIO,
rejects missing/unsupported images and non-file resource URLs, and creates
460 × 400 RGB buffers. Both recovered GIFs have one frame; no GIF animation is
discarded. `update()` presents the buffer without an extra background erase.

`LineCalendarDesktop` owns the fixed-size AWT Frame, initializes on the event
thread and bridges modern mouse listeners to the unchanged legacy event switch.
Coordinates remain logical 460 × 400 coordinates. On HiDPI screens AWT may scale
presentation; the calendar buffer itself stays at its original resolution.
No antialiasing or font replacement is introduced. The JVM's installed Helvetica
or font mapping determines its actual glyph rasterization.

The timing policy remains elapsed-time zoom with a 30 ms sleep after each
completed update; it is not a fixed-step rewrite. Marshalling to the event thread
adds queue delay but serializes input, drawing and painting safely. Rendering
does not retain a Graphics object across paint callbacks. These changes remove
the obsolete applet/thread APIs from the runtime, whose only modules are
`java.base` and `java.desktop` (checked with `jdeps`).

Losing window focus or minimizing generates a release if a button was held.
The loop continues while minimized, civil time advances, and the released zoom
returns naturally to its overview. Ordinary delays use the original elapsed-time
calculation and original maximum zoom clamp; no new catch-up cap is imposed.
Closing interrupts the engine and disposes the window. Input releases added for
desktop focus/minimization are the only additional interaction semantics.

## Validation and limits

On macOS arm64 with Homebrew OpenJDK 25.0.2, the test loads the **original binary**
in an isolated classloader, with local images and offscreen graphics substituted
for browser services. It compares every primitive, array and String field after
controlled interactions and compares every pixel of each 460 × 400 frame.
Results: 1,202 `magicfun` inputs, 57 state comparisons and 41 identical frames,
including zoom stage boundaries, maximum, drag, release and out-of-bounds points.
Date initialization and current civil-time calculation are also compared.

The live test opens an actual AWT window, lets the actual sleep/EDT engine run,
dispatches synthetic AWT mouse events, verifies zoom and return, releases held
input on focus/minimize notifications, then closes the window and joins the
engine. It does not move the user's pointer or claim physical mouse testing.
Synthetic minimize notifications test event handling, not the macOS minimize
animation. `paint()` is separately checked to reproduce the buffer without
changing zoom state. A relocated JAR is launched with its assets from a path
containing spaces, with `/` as working directory.

These are same-JVM comparisons, not claims of identical rasterization on a
1997 JVM or validation of every historical platform. Historical screenshots
were not recovered. Windows/Linux and JDK 21 execution have not been tested;
the build targets Java 21 bytecode and was tested using JDK 25. No bundled JVM
or native/browser port is delivered.

## Reproduce

With JDK 25 available, from the repository root:

```sh
./desktop/gradlew -p desktop prepareDesktop verifyRestoration verifyWindow
diff -u source/cfr/cal1.java desktop/src/main/java/cal1.java
jdeps --multi-release 21 --print-module-deps desktop/build/libs/line-calendar.jar
```

The comparison test needs a display and a JVM retaining the old Applet class
to load the archived binary; the desktop application itself does not use Applet.
Gradle 9.4.0 is pinned with its distribution checksum. Its complete Wrapper was
reused from the local `maeda-calendar-chasing-sakura` project; none of that
project's artwork or restoration code was reused.
