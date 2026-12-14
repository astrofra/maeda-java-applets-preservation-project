import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Extract the original embedded graphics through the validated Java decoder. */
public final class ExportNativeAssets {
    static void save(BufferedImage image, Path file) throws Exception {
        if (!ImageIO.write(image, "png", file.toFile())) throw new IllegalStateException("PNG encoder unavailable");
        BufferedImage decoded = ImageIO.read(file.toFile());
        int w = image.getWidth(), h = image.getHeight();
        if (!Arrays.equals(image.getRGB(0, 0, w, h, null, 0, w), decoded.getRGB(0, 0, w, h, null, 0, w)))
            throw new AssertionError("PNG round trip changed pixels: " + file);
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        SwingUtilities.invokeAndWait(() -> {
            game4panel game = new game4panel();
            try {
                game.dovanityinits(game.offg);
                save((BufferedImage)game.shisim, output.resolve("shiseido.png"));
                save((BufferedImage)game.jmim, output.resolve("john-maeda.png"));
                BufferedImage font = new BufferedImage(215, 7, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < 7; y++) for (int x = 0; x < 215; x++)
                    font.setRGB(x, y, game.ff[y * 215 + x] == 1 ? 0xffffffff : 0);
                save(font, output.resolve("font.png"));
                StringBuilder numerals = new StringBuilder();
                for (int[] glyph : game.acs) {
                    for (int value : glyph) numerals.append(value).append(' ');
                    numerals.setLength(numerals.length() - 1);
                    numerals.append('\n');
                }
                Files.writeString(output.resolve("curved-numerals.txt"), numerals);
                System.out.println("Exported 3 PNGs with exact pixel round trips and 10 numeral command rows.");
            } catch (Exception failure) { throw new RuntimeException(failure); }
            finally { game.close(); }
        });
    }
}
