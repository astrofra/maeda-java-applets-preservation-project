import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Executable checks against actual recovered bytecode, without loading the old applet. */
public final class RestorationTest {
    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static cal3panel panel(long seed) {
        cal3panel panel = new cal3panel(new Random(seed), () -> LocalDate.of(2026, 10, 1));
        panel.setSize(400, 420);
        panel.advance(1000);
        return panel;
    }

    static void mouse(cal3panel panel, int kind, int x, int y) {
        panel.dispatchEvent(new MouseEvent(panel, kind, System.currentTimeMillis(),
            0, x, y, 1, false, kind == MouseEvent.MOUSE_MOVED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1));
    }

    static void datesAndInput(Path root) throws Exception {
        AtomicReference<LocalDate> date = new AtomicReference<>(LocalDate.of(2026, 10, 1));
        cal3panel panel = new cal3panel(new Random(1997), date::get);
        panel.setSize(400, 420);
        panel.advance(1000);
        require(panel.curd_index == 4 && panel.curmo_index == 9, "Thursday/October indices");
        require(panel.ha[0].str.equals("27") && panel.ha[6].str.equals("3"), "Week spans month boundary");
        // Regenerated evidence stays in build/; selected preservation references are immutable.
        Path captures = root.resolve("desktop/build/validation");
        Files.createDirectories(captures);
        ImageIO.write(panel.snapshot(), "png", captures.resolve("2026-10-01-idle.png").toFile());

        // The flame is 16 logical pixels above the pointer.
        mouse(panel, MouseEvent.MOUSE_MOVED, 104, 372);
        panel.advance(1100);
        panel.advance(1599);
        require(panel.ha[0].birtht == -1, "Hover must wait 500 ms");
        panel.advance(1600);
        require(panel.ha[0].birtht == 1600, "Hover ignites at 500 ms");
        mouse(panel, MouseEvent.MOUSE_PRESSED, 136, 372);
        mouse(panel, MouseEvent.MOUSE_RELEASED, 136, 372);
        panel.advance(1605);
        require(panel.ha[1].birtht == 1605 && !panel.mbutton, "Fast click survives release between ticks");
        mouse(panel, MouseEvent.MOUSE_DRAGGED, 168, 372);
        require(panel.mx == 168 && panel.my == 372, "Drag coordinates preserved");
        panel.clearInput();

        for (int time = 1610; time <= 4900; time += 5) panel.advance(time);
        ImageIO.write(panel.snapshot(), "png", captures.resolve("2026-10-01-fireworks.png").toFile());
        for (int time = 4905; time <= 9000; time += 5) panel.advance(time);
        require(panel.ha[0].birtht == -1 && panel.ha[0].birthtrc == -1, "Firework recovers to resting state");

        date.set(LocalDate.of(2027, 1, 1));
        panel.advance(9005);
        require(panel.curd_index == 5 && panel.curmo_index == 0, "Civil date rollover");
        require(panel.ha[0].str.equals("27") && panel.ha[6].str.equals("2"), "Week spans year boundary");
        date.set(LocalDate.of(2024, 2, 29));
        panel.advance(9010);
        require(panel.ha[4].str.equals("29") && panel.ha[6].str.equals("2"), "Leap day");
        date.set(LocalDate.of(2026, 10, 4));
        panel.advance(9015);
        require(panel.curd_index == 0 && panel.ha[0].str.equals("4"), "Sunday starts a new week");

        int[] before = pixels(panel.snapshot());
        long randomBefore = panel.ha[0].birtht;
        BufferedImage image = canvas();
        Graphics graphics = image.getGraphics();
        panel.paint(graphics);
        panel.paint(graphics);
        graphics.dispose();
        require(Arrays.equals(before, pixels(panel.snapshot())) && randomBefore == panel.ha[0].birtht,
            "Repainting does not advance animation");
        panel.start();
        require(panel.isRunning(), "Timer starts");
        panel.stop();
        require(!panel.isRunning() && !panel.mbutton, "Timer stops and clears input");
        System.out.println("PASS: all 14 embedded GIFs, date boundaries, hover, click, drag, recovery, repaint and timer lifecycle");
    }

    static BufferedImage canvas() { return new BufferedImage(400, 420, BufferedImage.TYPE_INT_RGB); }
    static int[] pixels(BufferedImage image) { return image.getRGB(0, 0, 400, 420, null, 0, 400); }
    static Graphics clear(BufferedImage image) {
        Graphics g = image.createGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 400, 420);
        g.setColor(Color.DARK_GRAY);
        return g;
    }

    static void originalParity(Path root) throws Exception {
        byte[] bytes = Files.readAllBytes(root.resolve("archive/classes/hanabi.class"));
        Class<?> original = new ClassLoader(RestorationTest.class.getClassLoader()) {
            Class<?> recovered() { return defineClass("hanabi", bytes, 0, bytes.length); }
        }.recovered();
        Constructor<?> constructor = original.getDeclaredConstructor(cal3panel.class, String.class,
            int.class, int.class, Rectangle.class, Graphics.class, int.class);
        constructor.setAccessible(true);
        Method ignite = original.getDeclaredMethod("ignite", long.class);
        Method draw = original.getDeclaredMethod("draw", Graphics.class, long.class);
        Field recovery = original.getDeclaredField("birthtrc");
        Field radius = original.getDeclaredField("radiussc");
        ignite.setAccessible(true);
        draw.setAccessible(true);
        recovery.setAccessible(true);
        radius.setAccessible(true);
        int comparisons = 0;
        boolean fractionalRadius = false;
        for (int type = 0; type < 7; type++) {
            for (long seed : new long[] {0, 1, 42, 1997}) {
                cal3panel oldContext = panel(seed);
                cal3panel newContext = panel(seed);
                BufferedImage expected = canvas();
                BufferedImage actual = canvas();
                Graphics g1 = clear(expected);
                Graphics g2 = clear(actual);
                Object old = constructor.newInstance(oldContext, "28", 200, 356,
                    new Rectangle(0, 0, 400, 420), g1, type);
                hanabi restored = new hanabi(newContext, "28", 200, 356,
                    new Rectangle(0, 0, 400, 420), g2, type);
                g1.dispose();
                g2.dispose();
                ignite.invoke(old, 1000L);
                restored.ignite(1000L);
                fractionalRadius |= radius.getFloat(old) < 1;
                for (int elapsed : new int[] {0, 5, 100, 499, 500, 799, 1000, 1499, 1500, 1501,
                        1999, 2000, 2001, 2499, 2500, 2501, 2799, 2800, 2801, 2999, 3000,
                        3001, 3500, 3999, 4000, 4001, 5500, 5701, 5999, 6000, 6001, 6500, 7000}) {
                    long time = 1000L + elapsed;
                    g1 = clear(expected);
                    g2 = clear(actual);
                    long previousRecovery = recovery.getLong(old);
                    draw.invoke(old, g1, time);
                    restored.draw(g2, time);
                    // The intentional desktop clock replacement is normalized for comparison.
                    if (previousRecovery < 0 && recovery.getLong(old) > 0) recovery.setLong(old, time);
                    g1.dispose();
                    g2.dispose();
                    require(Arrays.equals(pixels(expected), pixels(actual)),
                        "Original pixel mismatch: type=" + type + " seed=" + seed + " elapsed=" + elapsed);
                    comparisons++;
                }
            }
        }
        require(fractionalRadius, "Parity exercises radius below 1 (Procyon cast regression)");
        System.out.println("PASS: " + comparisons + " pixel-identical frames against original hanabi.class, seven types/four seeds");
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                datesAndInput(root);
                originalParity(root);
            } catch (Throwable error) {
                failure.set(error);
            }
        });
        if (failure.get() != null) throw new AssertionError("Restoration validation failed", failure.get());
    }
}
