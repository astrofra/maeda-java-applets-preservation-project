import java.applet.Applet;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import javax.imageio.ImageIO;

// The reference invokes archived rendering and card decoding. No form is submitted.
public class PoinsettiaReference {
    static class Page extends Applet {
        final Path directory;
        String hexdata;
        Page(String path) { directory = Path.of(path); }
        @Override public URL getCodeBase() { return getDocumentBase(); }
        @Override public URL getDocumentBase() {
            try { return directory.toUri().toURL(); }
            catch (Exception e) { throw new IllegalStateException(e); }
        }
        @Override public Image getImage(URL base, String file) {
            return Toolkit.getDefaultToolkit().createImage(directory.resolve(file).toString());
        }
        @Override public String getParameter(String key) { return key.equals("hexdata") ? hexdata : null; }
    }

    static class Editor extends PoinsettiaPanel {
        Editor(Page page) { super(page, "", "", true); }
        @Override public void start() {}
        @Override public void pause() {}
        @Override public void unpause() {}
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    }

    static class Pickup extends PoinsettiaPickupPanel {
        Pickup(Page page) { super(page); }
        @Override public void start() {}
        @Override public void pause() {}
        @Override public void unpause() {}
        @Override public Image createImage(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); }
    }

    public static void main(String[] args) throws Exception {
        Page page = new Page(args[0]);
        Editor editor = new Editor(page);
        editor.setSize(400, 420);
        BufferedImage frame = new BufferedImage(400, 420, BufferedImage.TYPE_INT_RGB);
        Graphics g = frame.createGraphics();
        editor.paint(g);
        check(editor.tg.curpage.name.equals("start"));
        advance(editor.tg, "main");
        check(editor.pp.ff[0].x == 201 && editor.pp.ff[0].y == 327 && editor.pp.ff[0].n == 0);
        editor.handleEvent(pointer(editor, Event.MOUSE_DOWN, 201, 327));
        editor.redraw(g);
        editor.handleEvent(pointer(editor, Event.MOUSE_UP, 201, 327));
        editor.redraw(g);
        check(editor.pp.selnode == 0);
        int px = editor.pp.palmx, py = editor.pp.palmy;
        editor.handleEvent(pointer(editor, Event.MOUSE_DOWN, px + 36, py + 8));
        editor.redraw(g);
        editor.handleEvent(pointer(editor, Event.MOUSE_UP, px + 36, py + 8));
        check(editor.pp.ff[0].n == 3);
        editor.redraw(g);
        ImageIO.write(frame, "PNG", new File(args[1], "editor.png"));
        g.dispose();

        CyberIOPoinsettia original = new CyberIOPoinsettia(page);
        original.convertEdelnodes2bytes(editor.pp.ff, 128);
        original.byteaddstring("Hello");
        StringBuilder payload = new StringBuilder();
        for (int i = 0; i < original.nbytes; ++i) payload.append(String.format("%02x", original.mybytes[i] & 255));
        page.hexdata = payload.toString();
        Pickup pickup = new Pickup(page);
        pickup.setSize(380, 420);
        BufferedImage received = new BufferedImage(380, 420, BufferedImage.TYPE_INT_RGB);
        Graphics p = received.createGraphics();
        pickup.paint(p);
        check(pickup.hexoutderivedp && pickup.cio.pickupmsg.equals("Hello"));
        advance(pickup.tg, "main");
        check(pickup.pp.ff[0].n == 3);
        pickup.redraw(p);
        ImageIO.write(received, "PNG", new File(args[1], "pickup.png"));
        p.dispose();
        System.out.println("cyberpoinsettia: archived scene transition, node growth, and offline card decoding passed");
        System.exit(0);
    }

    static void advance(tg3 tg, String target) {
        for (int i = 0; i < 12 && !tg.curpage.name.equals(target); ++i) {
            tg.clock(System.currentTimeMillis() + 12000 + i);
        }
        check(tg.curpage.name.equals(target));
    }

    static Event pointer(Object target, int id, int x, int y) {
        return new Event(target, System.currentTimeMillis(), id, x, y, 0, 0);
    }

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected archived CyberPoinsettia state");
    }
}
