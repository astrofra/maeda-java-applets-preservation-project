import java.awt.Component;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;

/** Runs the archived levi.class with a controlled RNG and offscreen AWT graphics. */
public class JeansReference {
    private static void snapshot(Component applet, Path path) throws Exception {
        var image = new BufferedImage(283, 190, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = image.getGraphics();
        try { applet.paint(graphics); }
        finally { graphics.dispose(); }
        ImageIO.write(image, "png", path.toFile());
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        Class<?> source = Class.forName("levi");
        Component applet = (Component) source.getConstructor().newInstance();
        applet.setSize(283, 190);
        var random = source.getDeclaredField("ran");
        random.setAccessible(true);
        random.set(applet, new Random(42));
        source.getMethod("init").invoke(applet);
        snapshot(applet, output.resolve("jeans-seeded-initial.png"));
        source.getMethod("mouseDown", Event.class, int.class, int.class).invoke(applet, null, 100, 120);
        snapshot(applet, output.resolve("jeans-seeded-pressed.png"));
    }
}
