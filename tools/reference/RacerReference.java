import java.applet.Applet;
import java.awt.Event;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class RacerReference {
    static class ReferencePanel extends game3panel {
        ReferencePanel() { super(new Applet() { @Override public String getParameter(String key) { return null; } }, false, 0, true, false); }
        @Override public void start() {}
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    }

    public static void main(String[] args) throws Exception {
        ReferencePanel panel = new ReferencePanel();
        panel.setSize(600, 320);
        BufferedImage frame = new BufferedImage(600, 320, BufferedImage.TYPE_INT_RGB);
        var graphics = frame.createGraphics();
        panel.paint(graphics);
        panel.redraw(graphics);
        check(panel.state == 0 && panel.nlives == 3 && panel.getticket() == 0 && panel.getlevel() == 1);
        int x = panel.butr.x + panel.butr.width / 2, y = panel.butr.y + panel.butr.height / 2;
        check(x == 300 && y == 187);
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_DOWN, x, y, 0, 0));
        panel.redraw(graphics);
        check(panel.state == 1);
        panel.handleEvent(new Event(panel, 0, Event.MOUSE_UP, x, y, 0, 0));
        long start = System.nanoTime();
        for (int i = 0; i <= 3250; i += 50) {
            long time = i - (System.nanoTime() - start) / 1_000_000;
            if (time > 0) Thread.sleep(time);
            panel.handleEvent(new Event(panel, 0, Event.MOUSE_MOVE, 396, 252, 0, 0));
            panel.redraw(graphics);
        }
        check(panel.lastcycstoppedp);
        ImageIO.write(frame, "PNG", new File(args[0]));
        panel.dorestart();
        panel.redraw(graphics);
        check(panel.state == 0 && panel.nlives == 3);
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived Number Racer state");
    }
}
