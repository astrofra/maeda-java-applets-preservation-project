import java.applet.Applet;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Uses unchanged archive/classes; no applet lifecycle or worker thread is started. */
@SuppressWarnings("removal")
public final class OriginalProbe extends game4panel {
    OriginalProbe() {
        super(new Applet() {
            @Override public String getParameter(String name) { return null; }
        }, false, 0, false, true);
        cbw = 500;
        cbh = 250;
        cbx = 250;
        cby = 125;
        im = createImage(cbw, cbh);
        offg = im.getGraphics();
    }

    @Override public Image createImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }

    @Override public void start() { throw new AssertionError("Legacy worker must not start"); }

    public static void main(String[] args) throws Exception {
        OriginalProbe game = new OriginalProbe();
        try { GameFieldScenario.run(game, Path.of(args[0])); }
        finally { game.offg.dispose(); }
    }
}
