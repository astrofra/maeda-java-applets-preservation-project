import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.Map;
import javax.imageio.ImageIO;

// AWT host for the archived classes, using only local images and the published parameters.
public class AsagaoReference {
    static class PageParameters extends CyberAsagao {
        final Path directory;
        final Map<String, String> parameters;
        PageParameters(String path) {
            directory = Path.of(path);
            parameters = Map.ofEntries(Map.entry("0.1", "Color:"), Map.entry("0.2", "rendering..."),
                Map.entry("1", "@Å"), Map.entry("1.1", "help"), Map.entry("1.2", "back"),
                Map.entry("2", "click to add leaf"), Map.entry("3", "click to add flower"),
                Map.entry("4", "write in freehand"), Map.entry("5", "click 'edit' to change text"),
                Map.entry("5.1", "edit"), Map.entry("5.2", "done"), Map.entry("6", "'send' is disabled"),
                Map.entry("6.1", "send"), Map.entry("6.4", "cannot"), Map.entry("6.5", "preview"),
                Map.entry("6.6", "image"), Map.entry("6.7", "Send to: "), Map.entry("7", "loading..."));
        }
        @Override public URL getCodeBase() { return getDocumentBase(); }
        @Override public URL getDocumentBase() {
            try { return directory.toUri().toURL(); }
            catch (Exception e) { throw new IllegalStateException(e); }
        }
        @Override public String getParameter(String key) { return parameters.get(key); }
        @Override public Image getImage(URL base, String file) {
            return Toolkit.getDefaultToolkit().createImage(directory.resolve(file).toString());
        }
    }

    static class ReferencePanel extends MainPanel {
        BufferedImage frame;
        ReferencePanel(StatusPanel status, PageParameters page) {
            super(status, page, "", "");
            setSize(400, 392);
            frame = new BufferedImage(400, 392, BufferedImage.TYPE_INT_RGB);
        }
        @Override public void start() {}
        @Override public Graphics getGraphics() { return frame.createGraphics(); }
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
        void draw() {
            Graphics graphics = frame.createGraphics();
            redraw(graphics);
            graphics.dispose();
        }
        void input(int event, int x, int y) {
            handleEvent(new Event(this, System.currentTimeMillis(), event, x, y, 0, 0));
        }
    }

    public static void main(String[] args) throws Exception {
        PageParameters applet = new PageParameters(args[0]);
        StatusPanel status = new StatusPanel(Color.green);
        ReferencePanel panel = new ReferencePanel(status, applet);
        status.mp = panel;
        status.setSize(400, 24);
        panel.draw();
        panel.paint(panel.frame.createGraphics());
        check(panel.curp.name.equals("cover"));
        panel.gotopage("leaf");
        panel.input(Event.MOUSE_DOWN, 148, 129);
        panel.input(Event.MOUSE_UP, 148, 129);
        check(panel.gar.lef.size() == 1);
        panel.gotopage("flower");
        panel.input(Event.MOUSE_DOWN, 173, 138);
        panel.input(Event.MOUSE_UP, 173, 138);
        check(panel.gar.asa.size() == 1);
        Thread.sleep(1100);
        panel.draw();
        check(((Asagao)panel.gar.asa.elementAt(0)).donep);
        ImageIO.write(panel.frame, "PNG", new File(args[1]));
        panel.gotopage("paint");
        panel.input(Event.MOUSE_DOWN, 141, 174);
        panel.draw();
        panel.input(Event.MOUSE_DRAG, 173, 205);
        panel.draw();
        panel.input(Event.MOUSE_UP, 173, 205);
        check(panel.gar.pnt.nstrokes == 1);
        panel.gotopage("text");
        TextPage text = (TextPage)panel.curp;
        text.activatetext();
        panel.ta.setText("Hello Maeda");
        text.deactivatetext();
        check(panel.gar.txt.str.equals("Hello Maeda"));
        panel.gotopage("send");
        panel.draw();
        check(panel.curp instanceof SendPage && ((SendPage)panel.curp).cal != null);
        System.out.println("cyberasagao: archived standalone drawing and preview checks passed");
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived CyberAsagao state");
    }
}
