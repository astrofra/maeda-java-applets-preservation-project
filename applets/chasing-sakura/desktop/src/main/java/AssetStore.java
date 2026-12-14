import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.sampled.UnsupportedAudioFileException;

/** External resources, located relative to the installation rather than the cwd. */
final class AssetStore implements AutoCloseable {
    static final String[] NOTES = {"9a.au", "10a.au", "2b.au", "3b.au", "7b.au", "9b.au", "10b.au"};
    private final BufferedImage font, signature, shiseido;
    final Map<String, SoundSample> sounds = new LinkedHashMap<>();

    static Path locate() throws URISyntaxException, IOException {
        Path code = Path.of(AssetStore.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path dir = Files.isDirectory(code) ? code : code.getParent();
        for (int i = 0; dir != null && i < 5; i++, dir = dir.getParent()) {
            Path candidate = dir.resolve("assets");
            if (Files.isDirectory(candidate)) return candidate;
        }
        throw new IOException("Missing assets directory beside the application");
    }

    AssetStore(Path root) throws IOException, UnsupportedAudioFileException {
        font = image(root.resolve("graphics/font.png"), 215, 7);
        signature = image(root.resolve("graphics/john-maeda.png"), 52, 10);
        shiseido = image(root.resolve("graphics/shiseido.png"), 65, 12);
        for (String note : NOTES) {
            String name = "aunotes4sm/" + note;
            sounds.put(name, new SoundSample(root.resolve(name)));
        }
    }

    private static BufferedImage image(Path path, int w, int h) throws IOException {
        BufferedImage image = ImageIO.read(path.toFile());
        if (image == null || image.getWidth() != w || image.getHeight() != h)
            throw new IOException("Missing or invalid image resource: " + path);
        return image;
    }

    int[] fontBits() {
        int[] bits = new int[215 * 7];
        for (int i = 0; i < bits.length; i++) bits[i] = font.getRaster().getSample(i % 215, i / 215, 0) == 0 ? 0 : 1;
        return bits;
    }

    char[] signatureBits() {
        char[] bits = new char[52 * 10];
        for (int i = 0; i < bits.length; i++) bits[i] = (char)(signature.getRaster().getSample(i % 52, i / 52, 0) == 0 ? 0 : 1);
        return bits;
    }

    String shiseidoHex() {
        StringBuilder result = new StringBuilder(65 * 12 * 2);
        for (int y = 0; y < 12; y++) for (int x = 0; x < 65; x++) {
            int v = shiseido.getRaster().getSample(x, y, 0);
            result.append(Character.forDigit(v >>> 4, 16)).append(Character.forDigit(v & 15, 16));
        }
        return result.toString();
    }

    SoundSample sound(String name) {
        SoundSample sound = sounds.get(name);
        if (sound == null) throw new IllegalArgumentException("Unrecovered audio resource: " + name);
        return sound;
    }

    void stopSounds() { sounds.values().forEach(SoundSample::stop); }
    @Override public void close() { sounds.values().forEach(SoundSample::close); }
}
