import java.applet.Applet;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;

/** Test-only host for unchanged original classes; run with JDK 21 (Applet available). */
@SuppressWarnings("removal")
public final class OriginalComparison {
    static final class Parameters extends Applet {
        @Override public String getParameter(String name) { return null; }
    }
    static final class Legacy extends game2panel {
        long testMillis;
        Legacy() {
            super(new Parameters(), false, 0, true, true);
            cbw = 300; cbh = 400; cbx = 150; cby = 200;
            im = createImage(cbw, cbh); offg = im.getGraphics();
            ran.setSeed(1234);
        }
        @Override public Image createImage(int w, int h) {
            return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        }
        @Override public void buildtimestr() {
            LocalDateTime d = LocalDateTime.ofInstant(Instant.ofEpochMilli(testMillis), ZoneId.systemDefault());
            hrs = d.getHour(); mins = d.getMinute(); secs = d.getSecond();
            String separator = secs % 2 == 0 ? ":" : " ";
            curt = testMillis;
            if (hrs > 12) hrs -= 12;
            if (hrs == 0) hrs = 12;
            timestr = hrs < 10 ? " " + hrs : "" + hrs;
            timestr += separator + (mins < 10 ? "0" : "") + mins + separator;
            timestr += (secs < 10 ? "0" : "") + secs;
            realsecs = secs;
        }
    }
    static int frames;
    static Object field(Object object, String name) throws Exception {
        Class<?> type = object.getClass();
        while (type != null) {
            try { Field f = type.getDeclaredField(name); f.setAccessible(true); return f.get(object); }
            catch (NoSuchFieldException e) { type = type.getSuperclass(); }
        }
        throw new NoSuchFieldException(name);
    }
    static void compare(Legacy old, GamePanel now, BufferedImage image, long millis) throws Exception {
        old.testMillis = millis;
        Graphics g = image.getGraphics(); old.redraw(g); g.dispose();
        now.tickAt(millis, millis);
        for (String name : new String[]{"state", "nlives", "levelc", "nhit", "totalscore", "granularity", "curt",
            "lastupdatet", "gamestartt", "posarrx", "posarry", "posarrdeg", "poshitp", "dx", "dy", "ff", "sakurasong"}) {
            if (!Arrays.deepEquals(new Object[]{field(old, name)}, new Object[]{field(now, name)}))
                throw new AssertionError("Original state mismatch: " + name + " frame " + frames);
        }
        int[] expected = image.getRGB(0, 0, 300, 400, null, 0, 300);
        int[] actual = now.snapshot().getRGB(0, 0, 300, 400, null, 0, 300);
        if (!Arrays.equals(expected, actual)) {
            int count = 0; for (int i = 0; i < expected.length; i++) if (expected[i] != actual[i]) count++;
            throw new AssertionError("Original raster mismatch: " + count + " pixels at frame " + frames);
        }
        frames++;
    }
    static void input(Legacy old, GamePanel now, int x, int y, boolean down) {
        old.mx = now.mx = x; old.my = now.my = y; old.mbutton = now.mbutton = down;
    }
    public static void main(String[] args) throws Exception {
        Legacy old = new Legacy();
        GamePanel now = new GamePanel(new AssetStore(AssetStore.locate()), false, 0, true, true);
        now.ran.setSeed(1234);
        BufferedImage image = new BufferedImage(300, 400, BufferedImage.TYPE_INT_RGB);
        long t = 1_759_320_000_000L;
        compare(old, now, image, t);
        for (int i = 0; i < 100; i++) compare(old, now, image, t += 10);
        input(old, now, 30, 378, true); compare(old, now, image, t);
        input(old, now, 30, 378, false); compare(old, now, image, t);
        while (now.state == 1 && t < 1_759_320_010_000L) {
            int i = 0; while (i < 120 && now.poshitp[i]) i++;
            if (i < 120) input(old, now, now.posarrx[i], now.posarry[i], false);
            compare(old, now, image, t += 10);
        }
        if (now.state != 5) throw new AssertionError("Expected a win");
        input(old, now, -1000, -1000, false);
        for (int i = 0; i < 202; i++) compare(old, now, image, t += 10);
        for (int life = 0; life < 3; life++) {
            input(old, now, 30, 378, true); compare(old, now, image, t);
            input(old, now, -1000, -1000, false); compare(old, now, image, t);
            compare(old, now, image, t += 60_000);
            for (int i = 0; i < 102; i++) compare(old, now, image, t += 10);
        }
        for (int i = 0; i < 100; i++) compare(old, now, image, t += 10);
        old.dorestart(); now.dorestart(); compare(old, now, image, t += 10);
        compare(old, now, image, t += 10);
        now.close();
        old.offg.dispose(); old.backimg.dispose(); old.backimcpg.dispose();
        System.out.println("PASS: " + frames + " frames pixel-identical to unchanged original bytecode at controlled timestamps.");
        System.out.println("Covered idle, START press/release, collection, win, CONT, timeouts, game over, restart; state arrays identical.");
        System.out.println("Clock and image surface supplied by test host; this is not a historical browser-speed measurement.");
    }
}
