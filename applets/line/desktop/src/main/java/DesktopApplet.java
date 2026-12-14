import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Desktop-only substitutes for the Applet services actually used by cal1. */
public class DesktopApplet extends Panel {
    private Path assets;

    public void setAssets(Path directory) {
        this.assets = directory.toAbsolutePath().normalize();
    }

    public void init() {
        if (this.assets == null) {
            throw new IllegalStateException("An assets directory is required");
        }
    }

    public String getParameter(String name) {
        // Value from the archived HTML; not an operating-system preference.
        return "macpatch".equals(name) ? "false" : null;
    }

    public URL getCodeBase() {
        try {
            if (!Files.isDirectory(this.assets)) {
                throw new IOException("Missing assets directory: " + this.assets);
            }
            return this.assets.toUri().toURL();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot open calendar assets", exception);
        }
    }

    public Image getImage(URL base, String name) {
        try {
            URL url = new URL(base, name);
            if (!"file".equals(url.getProtocol())) {
                throw new IOException("Calendar assets must be local files");
            }
            BufferedImage image = ImageIO.read(url);
            if (image == null) {
                throw new IOException("Unsupported or missing image: " + url);
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load " + name, exception);
        }
    }

    @Override
    public Image createImage(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(460, 400);
    }

    @Override
    public void update(Graphics graphics) {
        paint(graphics);
    }
}
