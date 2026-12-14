import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class AssetLoadingTest {
    @Test
    void allExpectedAssetsArePresentAndLoadable() throws IOException {
        ClassLoader classLoader = getClass().getClassLoader();

        for (String resourceName : expectedAssets()) {
            URL resource = classLoader.getResource("ims/" + resourceName);
            assertNotNull(resource, "Missing resource ims/" + resourceName);

            BufferedImage image = ImageIO.read(resource);
            assertNotNull(image, "Unreadable resource ims/" + resourceName);
        }
    }

    private List<String> expectedAssets() {
        List<String> assets = new ArrayList<>();
        assets.add("shiseido.gif");
        assets.add("maeda2.gif");

        for (int i = 0; i < 10; ++i) {
            assets.add("r" + i + ".gif");
            assets.add("b" + i + ".gif");
        }

        return assets;
    }
}
