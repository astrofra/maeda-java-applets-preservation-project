import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import javax.imageio.ImageIO;

/** Same replay compiled against original bytecode and the desktop adaptation. */
public final class RuntimeProbe {
    private static ProbePanel p;
    private static final BufferedImage frame = new BufferedImage(500, 250, BufferedImage.TYPE_INT_RGB);
    private static final Graphics output = frame.getGraphics();
    private static Path destination;
    private static int ticks;

    static void tick(int milliseconds) {
        ProbeSupport.now += milliseconds;
        p.redraw(output);
        ticks++;
    }
    static void waitFor(int milliseconds) {
        for (int i = 0; i < milliseconds; i += 10) tick(10);
    }
    static void snapshot(String name) throws Exception {
        ImageIO.write(frame, "png", destination.resolve(name + ".png").toFile());
    }
    static void start() {
        p.mx = p.rstartb.x + p.rstartb.width / 2;
        p.my = p.rstartb.y + p.rstartb.height / 2;
        p.mbutton = true; tick(10); p.mbutton = false; tick(10);
        waitFor(1200);
        ProbeSupport.check(p.state == 1, "GO did not start play: " + p.state);
    }
    static void point(int worldX, int y) {
        if (worldX + p.orgx > 430) {
            int before = p.orgx;
            p.mbutton = true; tick(10);
            p.mx -= 250; tick(10);
            p.mbutton = false; tick(10);
            ProbeSupport.check(p.orgx == before - 250, "Drag did not scroll");
        }
        p.mx = worldX + p.orgx; p.my = y; tick(10);
        ProbeSupport.check(p.state == 1, "Path failed at level=" + p.levelc + ", tile=" + p.curtile);
    }
    static void moveTo(int worldX, int y) {
        int x = p.mx - p.orgx;
        while (x != worldX) {
            x += Integer.signum(worldX - x) * Math.min(8, Math.abs(worldX - x));
            point(x, p.my);
        }
        while (p.my != y) {
            int yy = p.my + Integer.signum(y - p.my) * Math.min(8, Math.abs(y - p.my));
            point(x, yy);
        }
    }

    public static void main(String[] args) throws Exception {
        destination = Path.of(args[0]); Files.createDirectories(destination);
        p = new ProbePanel();
        tick(10); tick(10);
        p.togglesnd(); tick(10); waitFor(1700);
        snapshot("01-waiting");
        for (int level = 1; level <= 21; level++) {
            ProbeSupport.context = "level-" + level;
            start();
            for (int i = 0; i < 61; i++) {
                Rectangle r = p.rs[i];
                if (i % 2 == 0 && i != 0) moveTo(p.mx - p.orgx, r.y + r.height / 2);
                moveTo(r.x + r.width / 2, i % 2 == 0 ? r.y + r.height / 2 : p.my);
                if (level == 1 && i == 6) snapshot("02-playing");
            }
            // Crossing the finish is expected to change state, so do not use point().
            p.mx = p.x_gameend + p.orgx + 1; tick(10);
            ProbeSupport.check(p.state == 3, "Finish not detected at level " + level);
            if (level == 1) { waitFor(1200); snapshot("03-level-clear"); }
            waitFor(4500);
            ProbeSupport.check(p.state == 0, "Level transition failed");
        }
        ProbeSupport.check(p.levelc == 1 && p.curlevel == 51, "Difficulty cycle did not wrap");
        ProbeSupport.context = "loss";
        for (int life = 3; life >= 1; life--) {
            start(); p.mx = 100; p.my = -20; tick(10);
            ProbeSupport.check(p.state == (life == 1 ? 2 : 4), "Life loss failed");
            waitFor(1700);
        }
        snapshot("04-game-over");
        p.dorestart(); tick(10);
        ProbeSupport.check(p.nlives == 3 && p.totalscore == 0 && p.levelc == 1 && p.state == 0,
                           "Restart did not reset the game");
        int beforeMute = ProbeSupport.plays.size();
        p.togglesnd(); tick(10); start();
        Rectangle first = p.rs[0]; moveTo(first.x + first.width / 2, first.y + first.height / 2);
        ProbeSupport.check(ProbeSupport.plays.size() == beforeMute, "Mute still plays sounds");
        TreeSet<String> used = new TreeSet<>();
        for (String line : ProbeSupport.plays) used.add(line.substring(line.lastIndexOf(',') + 1));
        Files.writeString(destination.resolve("audio-trace.csv"), "time_ms,context,resource\n" + String.join("\n", ProbeSupport.plays) + "\n");
        String summary = "21 levels completed; difficulty wrap, dragging, 3 lives, game over, restart and mute checked.\n"
                + ticks + " ticks; " + (ProbeSupport.now - 1_000) + " ms simulated; "
                + ProbeSupport.plays.size() + " sound requests; " + used.size() + " distinct resources.\n"
                + String.join("\n", used) + "\n";
        Files.writeString(destination.resolve("summary.txt"), summary);
        System.out.println(summary);
        p.offg.dispose(); output.dispose();
    }
}
