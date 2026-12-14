import java.awt.Dimension;
import java.awt.BorderLayout;
import java.awt.Image;
import java.awt.Panel;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

public class cal2 extends Panel {
    private static final int APPLET_WIDTH = 400;
    private static final int APPLET_HEIGHT = 400;

    Image shisim;
    Image maedaim;
    Image[] imsr;
    Image[] imsb;
    cal2panel panel;

    public cal2() {
        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(APPLET_WIDTH, APPLET_HEIGHT));
    }

    public void init() {
        this.removeAll();
        this.shisim = this.loadImage("ims/shiseido.gif");
        this.maedaim = this.loadImage("ims/maeda2.gif");
        this.imsr = new Image[10];
        this.imsb = new Image[10];
        for (int i = 0; i < this.imsr.length; ++i) {
            this.imsr[i] = this.loadImage("ims/r" + i + ".gif");
            this.imsb[i] = this.loadImage("ims/b" + i + ".gif");
        }
        this.panel = new cal2panel(this.shisim, this.maedaim, this.imsr, this.imsb);
        this.add("Center", this.panel);
        this.validate();
    }

    public void shutdown() {
        if (this.panel != null) {
            this.panel.stop();
        }
    }

    private BufferedImage loadImage(String resourcePath) {
        URL resource = cal2.class.getClassLoader().getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Missing resource: " + resourcePath);
        }

        try {
            return ImageIO.read(resource);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load resource: " + resourcePath, exception);
        }
    }
}
