import java.applet.Applet;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.Map;
import java.util.Vector;
import javax.imageio.ImageIO;

// The same local AWT host is compiled separately against each archived JAR.
public class FontParkReference {
    static class Page extends Applet {
        final Path directory;
        final Map<String, String> parameters;
        Page(String path, Map<String, String> parameters) {
            directory = Path.of(path);
            this.parameters = parameters;
        }
        @Override public URL getCodeBase() { return null; }
        @Override public String getParameter(String key) { return parameters.get(key); }
        @Override public Image getImage(URL base, String file) {
            return Toolkit.getDefaultToolkit().createImage(directory.resolve(file).toString());
        }
    }

    static class ReferencePanel extends fparkpanel {
        final BufferedImage frame;
        ReferencePanel(Page page, int width, int height) {
            super(page);
            setSize(width, height);
            frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        }
        @Override public void start() {}
        @Override public Graphics getGraphics() { return frame.createGraphics(); }
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
        void draw() {
            Graphics graphics = frame.createGraphics();
            redraw(graphics);
            graphics.dispose();
        }
        void input(int event, int x, int y, int key) {
            handleEvent(new Event(this, System.currentTimeMillis(), event, x, y, key, 0));
        }
    }

    public static void main(String[] args) throws Exception {
        String slug = args[0];
        boolean tree = slug.equals("moritree"), golf = slug.equals("morigolf");
        var parameters = Map.of("sizes", "15,20,25,50", "course", "golfims/golf/mori",
                                "hole", "450,69", "player", "222,428", "copyright", golf || tree ?
                                "Copyright 2002. Morisawa Co., Ltd." : "Copyright 2001. Morisawa Co., Ltd.");
        ReferencePanel panel = new ReferencePanel(new Page(args[1], parameters),
                                                 tree ? 400 : golf ? 256 : 300, golf ? 256 : 400);
        Graphics graphics = panel.frame.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        panel.input(Event.MOUSE_MOVE, 167, 130, 0);
        panel.draw();

        // Each published panel has one type-9 drawing object on its main page.
        Object model = panel.tg.curpage.curv.elementAt(0);
        if (tree) {
            check(((Vector<?>)field(model, "allbn")).size() == 45);
            var roots = (Vector<?>)field(model, "allbn");
            int before = children(roots);
            panel.input(Event.KEY_PRESS, 167, 130, 'q');
            panel.draw();
            check(children(roots) > before);
            panel.input(Event.KEY_PRESS, 167, 130, ' ');
            panel.draw();
            check((int)field(model, "whichnam") == 1);
            Thread.sleep(640);
            panel.draw();
        } else if (golf) {
            check(!(boolean)field(model, "startgamep"));
            panel.input(Event.MOUSE_DOWN, 60, 25, 0);
            panel.draw();
            panel.input(Event.MOUSE_UP, 60, 25, 0);
            panel.draw();
            check((boolean)field(model, "startgamep") && (int)field(model, "npls") == 2);
            check((int)field(model, "ballx") == 222 && (int)field(model, "bally") == 428);
            for (int i = 0; i < 36; ++i) {
                Thread.sleep(34);
                panel.input(Event.MOUSE_MOVE, 128, 251, 0);
                panel.draw();
            }
            int y = (int)field(model, "bally") + (int)field(model, "scrolly");
            check(y == 172);
            panel.input(Event.MOUSE_DOWN, 230, y + 8, 0);
            panel.draw();
            panel.input(Event.MOUSE_DRAG, 126, y + 11, 0);
            panel.draw();
            check((boolean)field(model, "draggingp"));
        } else {
            var drops = (Vector<?>)field(model, "v");
            check(drops.isEmpty() && (int)field(model, "ylev") == 200);
            panel.input(Event.MOUSE_DOWN, 150, 100, 0);
            panel.draw();
            check(drops.size() == 1 && (int)field(model, "tylev") == 202);
            for (int i = 0; i < 10; ++i) {
                Thread.sleep(42);
                panel.input(Event.MOUSE_MOVE, 150, 100, 0);
                panel.draw();
            }
            check((int)field(drops.elementAt(0), "phase") == 1);
        }

        ImageIO.write(panel.frame, "PNG", new File(args[2]));
        System.out.println(slug + ": archived Java state checks passed");
    }

    static int children(Vector<?> roots) throws Exception {
        int n = 0;
        for (Object root : roots) n += ((Vector<?>)field(root, "v")).size();
        return n;
    }

    static Object field(Object object, String name) throws Exception {
        var field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived FontPark state");
    }
}
