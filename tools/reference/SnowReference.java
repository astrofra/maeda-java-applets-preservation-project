import java.applet.Applet;
import java.awt.Event;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class SnowReference {
    static class Assets extends Applet {
        final Path original;
        final Path documented;
        Assets(String root) {
            original = Path.of(root, "archive/assets");
            documented = Path.of(root, "reconstruction/assets");
        }
        @Override public URL getCodeBase() { return null; }
        @Override public Image getImage(URL base, String file) {
            Path archive = original.resolve(file);
            return Toolkit.getDefaultToolkit().createImage((Files.exists(archive) ? archive : documented.resolve(file)).toString());
        }
    }

    static class ReferencePanel extends cal6panel {
        ReferencePanel(String root) { super(new Assets(root)); }
        @Override public void start() {}
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    }

    public static void main(String[] args) throws Exception {
        ReferencePanel panel = new ReferencePanel(args[0]);
        panel.setSize(400, 400);
        BufferedImage frame = new BufferedImage(400, 400, BufferedImage.TYPE_INT_RGB);
        var graphics = frame.createGraphics();
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_MOVE, 167, 130, 0, 0));
        panel.redraw(graphics);
        if (panel.n != 6) throw new AssertionError("Unexpected initial Snowflake state");
        long start = System.nanoTime();
        for (int i = 0; i <= 80; ++i) {
            double angle = i * Math.PI / 14;
            long time = (25 * (i + 1)) - (System.nanoTime() - start) / 1_000_000;
            if (time > 0) Thread.sleep(time);
            int x = 200 + (int)(104 * Math.cos(angle));
            int y = 200 + (int)(104 * Math.sin(angle));
            panel.handleEvent(new Event(panel, 0, Event.MOUSE_MOVE, x, y, 0, 0));
            panel.redraw(graphics);
        }
        if (panel.n != 7 || !panel.erasingp) throw new AssertionError("Unexpected Snowflake state after turning");
        ImageIO.write(frame, "PNG", new File(args[1]));
    }
}
