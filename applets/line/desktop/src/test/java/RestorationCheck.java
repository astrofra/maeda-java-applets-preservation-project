import java.awt.Component;
import java.awt.Event;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import javax.imageio.ImageIO;

/** Runs original bytecode separately; never invokes its network-loading init(). */
public final class RestorationCheck {
    private static int frames;
    private static int states;

    static final class ManualCalendar extends cal1 {
        @Override public void start() { /* Deterministic updates for comparison. */ }
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        try (URLClassLoader loader = new URLClassLoader(
                new java.net.URL[]{root.resolve("archive/classes").toUri().toURL()},
                ClassLoader.getPlatformClassLoader())) {
            Class<?> original = loader.loadClass("cal1");
            if (original == cal1.class) throw new AssertionError("Original class isolation failed");
            EventQueue.invokeAndWait(() -> {
                try {
                    check(root, original);
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }
            });
        }
        System.out.println("PASS: 1202 magicfun inputs, " + states
                + " complete state comparisons, " + frames + " pixel-identical frames.");
    }

    private static void check(Path root, Class<?> original) throws Exception {
        ManualCalendar restored = new ManualCalendar();
        restored.setAssets(root.resolve("archive/assets"));
        restored.setSize(460, 400);
        restored.init();
        Object reference = original.getConstructor().newInstance();
        ((Component) reference).setSize(460, 400);
        // Substitute only the original Applet's browser/graphics services.
        for (String name : new String[]{"cbl", "cbr", "cbt", "cbb", "cbw", "cbh",
                "shisim", "shisimw", "shisimh", "shisimdx", "shisimdy", "maedaim",
                "maedaimw", "maedaimh", "paintcalledp", "macpatchonp"}) {
            set(reference, name, get(restored, name));
        }
        BufferedImage buffer = new BufferedImage(460, 400, BufferedImage.TYPE_INT_RGB);
        set(reference, "gw", buffer);
        Graphics screen = new BufferedImage(460, 400, BufferedImage.TYPE_INT_RGB).getGraphics();
        screen.setClip(0, 0, 460, 400);
        set(reference, "cacheg", screen);
        invoke(reference, "calcfeb");
        Graphics metrics = buffer.getGraphics();
        original.getMethod("cachestrlens", Graphics.class).invoke(reference, metrics);
        metrics.dispose();
        compareState(reference, restored);

        Method magic = original.getMethod("magicfun", long.class);
        for (long count = 0; count <= 1201; count++) {
            if (!magic.invoke(reference, count).equals(restored.magicfun(count))) {
                throw new AssertionError("magicfun at " + count);
            }
        }
        compareState(reference, restored);

        // Exercise the unchanged civil clock reader away from a second boundary.
        boolean dateMatched = false;
        for (int attempt = 0; attempt < 5; attempt++) {
            long before = System.currentTimeMillis() / 1000;
            invoke(reference, "calccurvals");
            restored.calccurvals();
            if (before == System.currentTimeMillis() / 1000) {
                compareState(reference, restored);
                dateMatched = true;
                break;
            }
        }
        if (!dateMatched) throw new AssertionError("Could not compare civil clock");

        // Controlled drawing date: October 2, 2026, 12:34:56 (local calendar).
        long day = (restored.dimc[9] + 1) * restored.elem_day;
        long hour = day + 12 * restored.elem_hr;
        long minute = hour + 34 * restored.elem_min;
        both(reference, restored, "curmoval", 9L);
        both(reference, restored, "curdyval", day);
        both(reference, restored, "curhrval", hour);
        both(reference, restored, "curminval", minute);
        both(reference, restored, "cursecval", minute + 56 * restored.elem_sec);
        Path captures = root.resolve("reference/java");
        Files.createDirectories(captures);
        event(reference, restored, Event.MOUSE_MOVE, 350, 110);
        tick(reference, restored, 1000);
        ImageIO.write((BufferedImage) restored.gw, "png", captures.resolve("overview.png").toFile());

        event(reference, restored, Event.MOUSE_DOWN, 350, 110);
        both(reference, restored, "lastsctick", 1000L);
        int[] counts = {1, 5, 50, 149, 150, 151, 399, 400, 401, 749, 750, 751, 1199, 1200, 1201};
        for (int count : counts) {
            tick(reference, restored, 1000L + count * 50L);
            if (count == 50 || count == 400 || count == 750 || count == 1200) {
                ImageIO.write((BufferedImage) restored.gw, "png",
                        captures.resolve("zoom-" + count + ".png").toFile());
            }
        }
        event(reference, restored, Event.MOUSE_DRAG, 360, 100);
        tick(reference, restored, 61100);
        event(reference, restored, Event.MOUSE_UP, 360, 100);
        tick(reference, restored, 61200);
        tick(reference, restored, 61700);
        tick(reference, restored, 121200);
        tick(reference, restored, 121250);
        if (restored.sccnt != 0 || restored.scn != 1) {
            throw new AssertionError("Release did not return to the overview");
        }
        long time = 122000;
        for (int[] point : new int[][]{{0, 0}, {0, 399}, {459, 0}, {459, 399}, {-50, 450}}) {
            event(reference, restored, Event.MOUSE_MOVE, point[0], point[1]);
            tick(reference, restored, time += 100);
            event(reference, restored, Event.MOUSE_DOWN, point[0], point[1]);
            both(reference, restored, "lastsctick", time);
            tick(reference, restored, time += 1000);
            event(reference, restored, Event.MOUSE_UP, point[0], point[1]);
            tick(reference, restored, time += 100);
            tick(reference, restored, time += 2000);
        }
        // An exposure repaint must not advance animation.
        long count = restored.sccnt;
        BufferedImage exposed = new BufferedImage(460, 400, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = exposed.getGraphics();
        restored.paint(graphics);
        graphics.dispose();
        if (count != restored.sccnt || !Arrays.equals(pixels(exposed), pixels((BufferedImage) restored.gw))) {
            throw new AssertionError("Repaint changed state or lost the frame");
        }
        screen.dispose();
    }

    private static void event(Object original, cal1 restored, int id, int x, int y) throws Exception {
        original.getClass().getMethod("handleEvent", Event.class).invoke(original,
                new Event(original, 0, id, x, y, 0, 0));
        restored.handleEvent(new Event(restored, 0, id, x, y, 0, 0));
        // Mouse-down reads wall time independently; deterministic ticks set it below.
        if (id != Event.MOUSE_DOWN) compareState(original, restored);
    }

    private static void tick(Object original, cal1 restored, long time) throws Exception {
        both(original, restored, "TC", time);
        invoke(original, "redraw");
        restored.redraw();
        compareState(original, restored);
        if (!Arrays.equals(pixels((BufferedImage) get(original, "gw")),
                pixels((BufferedImage) restored.gw))) throw new AssertionError("Pixel mismatch at " + time);
        frames++;
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, 460, 400, null, 0, 460);
    }

    private static void compareState(Object original, cal1 restored) throws Exception {
        for (Field field : original.getClass().getDeclaredFields()) {
            Class<?> type = field.getType();
            if (type.isPrimitive() || type.isArray() || type == String.class) {
                if (!Objects.deepEquals(get(original, field.getName()), get(restored, field.getName()))) {
                    throw new AssertionError("State mismatch: " + field.getName() + " original="
                            + get(original, field.getName()) + " restored=" + get(restored, field.getName()));
                }
            }
        }
        states++;
    }

    private static Field field(Object object, String name) throws Exception {
        Class<?> type = object instanceof cal1 ? cal1.class : object.getClass();
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
    private static Object get(Object object, String name) throws Exception { return field(object, name).get(object); }
    private static void set(Object object, String name, Object value) throws Exception { field(object, name).set(object, value); }
    private static void both(Object original, cal1 restored, String name, Object value) throws Exception {
        set(original, name, value);
        set(restored, name, value);
    }
    private static void invoke(Object object, String method) throws Exception { object.getClass().getMethod(method).invoke(object); }
}
