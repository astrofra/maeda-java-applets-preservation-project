import java.applet.Applet;
import java.awt.Event;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class IMDAReference {
    static class Page extends Applet {
        @Override public String getParameter(String key) {
            return key.equals("text") ? "XINTERXMEDIAXDESIGNXASSOCIATION" : null;
        }
    }

    static class ReferencePanel extends imdapanel {
        ReferencePanel() { super(new Page()); }
        @Override public void start() {}
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    }

    public static void main(String[] args) throws Exception {
        ReferencePanel panel = new ReferencePanel();
        panel.setSize(640, 320);
        BufferedImage frame = new BufferedImage(640, 320, BufferedImage.TYPE_INT_RGB);
        var graphics = frame.createGraphics();
        panel.paint(graphics);
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_MOVE, 167, 130, 0, 0));
        panel.redraw(graphics);
        check(panel.cycle == 0 && panel.maxbufactive == 31);
        Thread.sleep(1700);
        panel.redraw(graphics);
        check(panel.cycle == 1 && panel.showind == 14);
        Thread.sleep(200);
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_DOWN, 290, 100, 0, 0));
        panel.redraw(graphics);
        Thread.sleep(110);
        panel.redraw(graphics);
        check(panel.mbutton);
        ImageIO.write(frame, "PNG", new File(args[0]));
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_UP, 290, 100, 0, 0));
        check(!panel.mbutton);
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived IMDA state");
    }
}
