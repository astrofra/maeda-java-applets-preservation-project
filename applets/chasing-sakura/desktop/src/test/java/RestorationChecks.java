import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Behavioral checks of the restoration, without third-party test dependencies. */
public final class RestorationChecks {
    static final long BASE = 1_759_320_000_000L;
    static int assertions;
    static void check(boolean ok, String message) {
        assertions++;
        if (!ok) throw new AssertionError(message);
    }
    static GamePanel panel() throws Exception {
        GamePanel p = new GamePanel(new AssetStore(AssetStore.locate()), false, 0, true, true);
        p.setSize(300, 400);
        p.ran.setSeed(1234);
        p.initialize(BASE);
        p.tickAt(BASE + 10, BASE + 10);
        return p;
    }
    static void begin(GamePanel p, long t) {
        p.mx = 30; p.my = 378; p.mbutton = true;
        p.tickAt(t, t);
        check(p.state == 1, "START begins the game");
        p.mbutton = false;
        p.tickAt(t, t);
    }
    static String state(GamePanel p) {
        return p.state + ":" + p.levelc + ":" + p.nhit + ":" + p.nlives + ":" + p.totalscore
            + ":" + p.curt + ":" + p.lastupdatet + ":" + p.gamestartt
            + Arrays.toString(p.posarrdeg) + Arrays.toString(p.posarrx)
            + Arrays.toString(p.posarry) + Arrays.toString(p.poshitp);
    }
    static void capture(GamePanel p, String name) throws Exception {
        String target = System.getProperty("sakura.captures");
        if (target != null) {
            Path directory = Path.of(target);
            Files.createDirectories(directory);
            ImageIO.write(p.snapshot(), "png", directory.resolve(name + ".png").toFile());
        }
    }
    static void rules() throws Exception {
        GamePanel p = panel();
        check(p.cbw == 300 && p.cbh == 400 && p.nigorop, "HTML dimensions and palette");
        check(p.posc == 120, "120 petal cells");
        check(!p.soundp && p.cryptcode == 0, "Recovered page sound/ticket defaults");
        for (SoundSample sound : p.assets.sounds.values()) check(sound.frames() == 4001, "AU PCM decode");
        for (int note : p.sakurasong) check(p.insndsubset(note), "Every melody note was recovered");
        capture(p, "idle");
        begin(p, BASE + 20);
        p.mx = p.my = -1000;
        int angle = p.posarrdeg[0];
        p.tickAt(BASE + 30, BASE + 30);
        check(p.posarrdeg[0] == (angle + 4) % 360, "Four-degree rotation per simulation step");
        String beforePaint = state(p);
        BufferedImage canvas = new BufferedImage(300, 400, BufferedImage.TYPE_INT_RGB);
        Graphics g = canvas.getGraphics();
        for (int i = 0; i < 20; i++) p.paint(g);
        g.dispose();
        check(beforePaint.equals(state(p)), "Painting does not advance the game");
        long t = BASE + 40;
        for (; p.state == 1 && t < BASE + 10_000; t += 10) {
            int i = 0;
            while (i < 120 && p.poshitp[i]) i++;
            if (i < 120) { p.mx = p.posarrx[i]; p.my = p.posarry[i]; }
            p.tickAt(t, t);
            if (p.nhit >= 45 && p.nhit < 50) capture(p, "playing");
        }
        check(p.state == 5 && p.nhit == 120 && p.levelc == 2 && p.totalscore > 0,
              "Mouse movement collects every petal and wins with score");
        capture(p, "win");
        p.mx = p.my = -1000;
        for (int i = 0; i < 202; i++, t += 10) p.tickAt(t, t);
        check(p.state == 2 && p.granularity == 20, "Win animation reaches CONT, petals shrink");
        capture(p, "continue");
        for (int life = 2; life >= 0; life--) {
            begin(p, t);
            p.mx = p.my = -1000;
            t += 60_000;
            p.tickAt(t, t);
            check(p.state == 4 && p.nlives == life, "60-second timeout spends a life");
            t += 10; p.tickAt(t, t);
            t += 1000; p.tickAt(t, t);
            check(p.state == (life == 0 ? 3 : 2), "Timeout animation reaches correct state");
        }
        t += 500; p.tickAt(t, t);
        capture(p, "game-over");
        p.dorestart(); p.tickAt(t + 10, t + 10);
        check(p.state == 0 && p.levelc == 1 && p.nlives == 3 && p.totalscore == 0,
              "New game restores score, level and lives");
        check(p.granularity == 20, "Original restart size quirk retained");
        p.mbutton = p.dragp = true;
        p.suspendGame();
        check(!p.mbutton && !p.dragp && p.clock.suspended() && !p.running(), "Suspension releases input and timer");
        p.close();
        check(!p.running(), "Close stops timer");
    }
    static String schedule(int hz, boolean jitter) throws Exception {
        GamePanel p = panel();
        FixedStepClock clock = new FixedStepClock(0, BASE);
        TreeSet<Long> callbacks = new TreeSet<>();
        if (jitter) {
            long t = 0;
            int[] gaps = {3, 17, 41, 130, 9, 67, 11};
            for (int i = 0; t < 5000; i++) { t += gaps[i % gaps.length]; callbacks.add(Math.min(t, 5000) * 1_000_000); }
        } else {
            for (int i = 1; i <= 5 * hz; i++) callbacks.add(i * 1_000_000_000L / hz);
        }
        // Input/suspension events share exact timestamps across presentation rates.
        long[] events = {250, 260, 500, 850, 1500, 2000, 3000, 3500, 5000};
        for (long event : events) callbacks.add(event * 1_000_000);
        for (long ns : callbacks) {
            clock.advance(ns, sim -> p.tickAt(sim, sim));
            if (ns == 250_000_000L) {
                p.mx = 30; p.my = 378; p.mbutton = true;
                p.tickAt(clock.millis(), clock.millis());
            } else if (ns == 260_000_000L) {
                p.mbutton = false; p.tickAt(clock.millis(), clock.millis());
            } else if (ns == 500_000_000L || ns == 850_000_000L || ns == 1_500_000_000L || ns == 3_500_000_000L) {
                p.mx = (int)(ns / 1_000_000 % 300); p.my = (int)(ns / 1_000_000 % 400);
            } else if (ns == 2_000_000_000L) {
                clock.suspend(ns, sim -> p.tickAt(sim, sim));
                p.mbutton = p.dragp = false;
            } else if (ns == 3_000_000_000L) clock.resume(ns);
        }
        check(clock.ticks == 400, "400 simulation ticks with one second suspended at " + hz + " Hz");
        String result = state(p);
        p.close();
        return result;
    }
    static void scheduling() throws Exception {
        String baseline = schedule(60, false);
        check(baseline.equals(schedule(30, false)), "30/60 Hz state equivalence");
        check(baseline.equals(schedule(144, false)), "144/60 Hz state equivalence");
        check(baseline.equals(schedule(0, true)), "Jitter/130 ms delay state equivalence");
        FixedStepClock clock = new FixedStepClock(0, BASE);
        clock.advance(2_000_000_000L, t -> {});
        check(clock.ticks == 25 && clock.discardedNanos == 1_750_000_000L, "Long stall catch-up bounded at 250 ms");
        clock.advance(2_010_000_000L, t -> {});
        check(clock.ticks == 26, "Normal cadence resumes after long stall");
    }
    public static void main(String[] args) throws Exception {
        final Throwable[] failure = {null};
        SwingUtilities.invokeAndWait(() -> {
            try { rules(); scheduling(); }
            catch (Throwable e) { failure[0] = e; }
        });
        if (failure[0] != null) throw new AssertionError(failure[0]);
        System.out.println("PASS: " + assertions + " checks; resources, rules, input, rendering, lifecycle, 30/60/144 Hz and jitter.");
    }
}
