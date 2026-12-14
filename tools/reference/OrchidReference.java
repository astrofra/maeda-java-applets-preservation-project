import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Event;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import javax.imageio.ImageIO;

// The archived applet uses AWT. Its local image stub never opens card services.
public class OrchidReference {
    static class Host extends CyberOrchid {
        final Path directory;
        Host(String root) { directory = Path.of(root); }
        @Override public URL getDocumentBase() {
            try { return directory.toUri().toURL(); }
            catch (Exception e) { throw new IllegalStateException(e); }
        }
        @Override public String getParameter(String key) { return null; }
        @Override public Image getImage(URL base, String file) {
            return Toolkit.getDefaultToolkit().createImage(directory.resolve(file).toString());
        }
    }

    static void layout(Container c) {
        c.doLayout();
        for (Component p : c.getComponents()) if (p instanceof Container panel) layout(panel);
    }

    static <T> T child(Container parent, Class<T> type) {
        for (Component c : parent.getComponents()) if (type.isInstance(c)) return type.cast(c);
        throw new AssertionError(type.getName());
    }

    static Event pointer(Object target, int id, int x, int y) {
        return new Event(target, System.currentTimeMillis(), id, x, y, 0, 0);
    }

    static Graphics graphics(BufferedImage canvas) {
        Graphics g = canvas.createGraphics();
        g.setClip(0, 0, canvas.getWidth(), canvas.getHeight());
        return g;
    }

    public static void main(String[] args) throws Exception {
        Host app = new Host(args[0]);
        Frame frame = new Frame();
        frame.setUndecorated(true);
        frame.setSize(404, 410);
        frame.add(app);
        frame.addNotify();
        app.init();
        try {
            CardLayout cards = (CardLayout)app.cards.getLayout();
            cards.show(app.cards, "design");
            layout(frame);
            OrPanel design = child(child(app.cards, DesignCard.class), OrPanel.class);
            Graphics g = graphics(new BufferedImage(404, 368, BufferedImage.TYPE_INT_RGB));
            design.paint(g);
            design.handleEvent(pointer(design, Event.MOUSE_DOWN, 270, 355));
            design.handleEvent(pointer(design, Event.MOUSE_UP, 270, 355));
            design.handleEvent(pointer(design, Event.MOUSE_DOWN, 396, 166));
            design.handleEvent(pointer(design, Event.MOUSE_UP, 396, 166));
            check((int)(app.flower.myhue * 1000) == 695 && (int)(app.flower.myshape * 1000) == 669);
            g.dispose();

            cards.show(app.cards, "style");
            layout(frame);
            StyleCard style = child(app.cards, StyleCard.class);
            StylePanel selector = child(style, StylePanel.class);
            ShowOrc preview = child(style, ShowOrc.class);
            check(selector.getWidth() == 75 && preview.getWidth() == 328);
            BufferedImage image = new BufferedImage(404, 410, BufferedImage.TYPE_INT_RGB);
            Graphics strip = graphics(image);
            app.cb.paint(strip);
            Graphics left = strip.create(0, 42, 75, 368);
            Graphics right = strip.create(75, 42, 328, 368);
            selector.paint(left);
            preview.paint(right);
            selector.handleEvent(pointer(selector, Event.MOUSE_DOWN, 37, 178));
            check(app.flower.getVariation() == 4);
            ImageIO.write(image, "PNG", new File(args[1]));
            selector.handleEvent(pointer(selector, Event.MOUSE_DOWN, 36, 313));
            check(app.flower.getVariation() == 7);
            preview.handleEvent(pointer(preview, Event.MOUSE_DOWN, 175, 70));
            preview.handleEvent(pointer(preview, Event.MOUSE_UP, 175, 70));
            check(app.flower.fhcount == 1);
            app.flower.messageAddStroke(new int[]{10, 30}, new int[]{20, 50}, 300, 220, 2);
            check(app.flower.msgPpos == 3);
            left.dispose();
            right.dispose();
            strip.dispose();
        } finally {
            frame.dispose();
        }
        System.out.println("cyberorchid: archived panel layout, geometry and controls passed");
        System.exit(0);
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived CyberOrchid state");
    }
}
