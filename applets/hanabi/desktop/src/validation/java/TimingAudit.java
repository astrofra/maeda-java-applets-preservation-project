import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Diagnostic measurements of the current scheduler, not a timing-conformance test. */
public final class TimingAudit {
    static final class CountedRandom extends Random {
        long calls;
        CountedRandom(long seed) { super(seed); }
        @Override protected int next(int bits) { calls++; return super.next(bits); }
    }

    static final class Probe extends cal3panel {
        List<Long> stamps = new ArrayList<>();
        Probe() { super(new CountedRandom(1997), () -> LocalDate.of(2026, 10, 1)); }
        @Override public void redraw(Graphics g, long time) {
            if (stamps != null) stamps.add(time);
            super.redraw(g, time);
        }
    }

    static Probe prepared() {
        Probe panel = new Probe();
        panel.setSize(400, 420);
        panel.clearInput();
        panel.advance(1000);
        panel.ha[0].ignite(1000);
        panel.stamps.clear();
        ((CountedRandom) panel.ran).calls = 0;
        return panel;
    }

    static void controlled(String name, List<Long> callbacks) {
        Probe panel = prepared();
        long end = -1, recovered = -1;
        int apex = 0, phase = -1, pixelHash = 0;
        long randomAtMidpoint = -1;
        for (long elapsed : callbacks) {
            panel.advance(1000 + elapsed);
            if (elapsed == 4000) {
                apex = panel.ha[0].cury;
                phase = panel.ha[0].curph;
                pixelHash = Arrays.hashCode(RestorationTest.pixels(panel.snapshot()));
                randomAtMidpoint = ((CountedRandom) panel.ran).calls;
            }
            if (end < 0 && panel.ha[0].birtht == -1) end = elapsed;
            if (end >= 0 && recovered < 0 && panel.ha[0].birthtrc == -1) recovered = elapsed;
        }
        System.out.printf(Locale.ROOT,
            "%s,updates=%d,randomCalls=%d,randomAt4s=%d,yAt4s=%d,phaseAt4s=%d,pixelsAt4s=%08x,endMs=%d,recoveredMs=%d%n",
            name, panel.stamps.size(), ((CountedRandom) panel.ran).calls, randomAtMidpoint,
            apex, phase, pixelHash, end, recovered);
    }

    static List<Long> regular(int hz) {
        List<Long> times = new ArrayList<>();
        for (int i = 1; i <= hz * 7; i++) times.add(Math.round(i * 1000.0 / hz));
        return times;
    }

    static void replays() {
        System.out.println("LEGACY REPLAY (bypasses the fixed scheduler): one advance(timestamp) per imposed callback, 7 seconds, seed 1997, type 0");
        for (int hz : new int[] {30, 60, 144, 200}) controlled(hz + "Hz", regular(hz));
        List<Long> jitter = new ArrayList<>();
        int[] delays = {7, 19, 3, 21, 11, 39};
        long time = 0;
        int i = 0;
        // End each 100 ms cycle exactly; all scenarios observe 4 and 7 seconds.
        while (time < 7000) { time += delays[i++ % delays.length]; jitter.add(time); }
        controlled("jitter-3..39ms", jitter);
        List<Long> stall = regular(200);
        stall.removeIf(t -> t > 2500 && t < 3500);
        controlled("200Hz-with-1s-stall", stall);

        Probe hover = new Probe();
        hover.setSize(400, 420);
        hover.advance(1000);
        hover.mx = 104;
        hover.my = 372;
        hover.advance(1005);
        hover.advance(1500);
        long before = hover.ha[0].birtht;
        hover.advance(1505);
        System.out.printf("HOVER: before500ms=%d,ignition=%d,fuseMs=%d%n",
            before, hover.ha[0].birtht, hover.ha[0].birtht - 1005);

        // Inspect hover clearing through the current suspension/input methods.
        Probe input = new Probe();
        input.setSize(400, 420);
        input.advance(1000);
        input.mx = 104;
        input.my = 372;
        input.advance(1100);
        input.stop();
        input.dispatchEvent(new MouseEvent(input, MouseEvent.MOUSE_MOVED, 0, 0, 104, 372, 0, false));
        input.advance(5000);
        System.out.printf("SUSPENDED-HOVER: returned-to-same-day-before-next-frame,ignited=%s,fuseAfterResume=%d%n",
            input.ha[0].birtht > 0, input.ha[0].flamet);
    }

    static CompletableFuture<Void> live(boolean delayed) {
        CompletableFuture<Void> done = new CompletableFuture<>();
        SwingUtilities.invokeLater(() -> {
            Probe panel = new Probe();
            JFrame window = HanabiApp.open(panel);
            long[] begun = {0};
            Timer warmup = new Timer(200, e -> {
                panel.clearInput();
                panel.ha[0].ignite(panel.now());
                panel.stamps.clear();
                begun[0] = System.nanoTime();
                if (delayed) {
                    Timer blockage = new Timer(400, event -> {
                        try { Thread.sleep(120); }
                        catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                    });
                    blockage.setRepeats(false);
                    blockage.start();
                }
                Timer end = new Timer(1500, event -> {
                    double seconds = (System.nanoTime() - begun[0]) / 1e9;
                    panel.stop();
                    window.dispose();
                    long[] gaps = new long[Math.max(0, panel.stamps.size() - 1)];
                    for (int j = 1; j < panel.stamps.size(); j++) gaps[j - 1] = panel.stamps.get(j) - panel.stamps.get(j - 1);
                    Arrays.sort(gaps);
                    System.out.printf(Locale.ROOT,
                        "LIVE-%s: elapsed=%.3fs,updates=%d,updatesPerSecond=%.2f,medianGapMs=%d,maxGapMs=%d,nominalDue=%.0f%n",
                        delayed ? "120ms-EDT-stall" : "normal", seconds, panel.stamps.size(),
                        panel.stamps.size() / seconds, gaps[gaps.length / 2], gaps[gaps.length - 1], seconds * 200);
                    done.complete(null);
                });
                end.setRepeats(false);
                end.start();
            });
            warmup.setRepeats(false);
            warmup.start();
        });
        return done;
    }

    static CompletableFuture<Void> suspension() {
        CompletableFuture<Void> done = new CompletableFuture<>();
        SwingUtilities.invokeLater(() -> {
            Probe panel = new Probe();
            JFrame window = HanabiApp.open(panel);
            panel.clearInput();
            panel.ha[0].ignite(panel.now());
            panel.advance(panel.now());
            long atStop = panel.now();
            panel.stop();
            int count = panel.stamps.size();
            Timer resume = new Timer(1800, event -> {
                long clockAdvance = panel.now() - atStop;
                int whileStopped = panel.stamps.size() - count;
                panel.start();
                long phaseAdvance = panel.ha[0].phdt[0];
                panel.stop();
                window.dispose();
                System.out.printf("LIVE-SUSPENSION: updatesWhileStopped=%d,clockAdvancedMs=%d,phaseElapsedOnResumeMs=%d%n",
                    whileStopped, clockAdvance, phaseAdvance);
                done.complete(null);
            });
            resume.setRepeats(false);
            resume.start();
        });
        return done;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("DIAGNOSTIC ONLY: controlled legacy replay followed by the current live scheduler; no historical hardware cadence is inferred.");
        Field field = IdlePanel.class.getDeclaredField("timer");
        field.setAccessible(true);
        SwingUtilities.invokeAndWait(() -> {
            try {
                Timer timer = (Timer) field.get(new Probe());
                System.out.println("Swing timer: delayMs=" + timer.getDelay() + ",coalesces=" + timer.isCoalesce());
            } catch (IllegalAccessException error) { throw new RuntimeException(error); }
            replays();
        });
        live(false).get(10, TimeUnit.SECONDS);
        live(true).get(10, TimeUnit.SECONDS);
        suspension().get(10, TimeUnit.SECONDS);
    }
}
