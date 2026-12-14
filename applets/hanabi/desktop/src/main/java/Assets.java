import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

final class Assets {
    private Assets() {}

    static BufferedImage load(String name) {
        try (InputStream input = Assets.class.getResourceAsStream("/" + name)) {
            if (input == null) {
                throw new IOException("Missing embedded image: " + name);
            }
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IOException("Invalid embedded image: " + name);
            }
            return image;
        } catch (IOException error) {
            throw new IllegalStateException("Cannot load Hanabi artwork", error);
        }
    }
}
