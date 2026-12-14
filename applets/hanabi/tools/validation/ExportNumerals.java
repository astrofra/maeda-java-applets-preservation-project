import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Capture the modern Java reference's numerals, not an original historical font. */
public final class ExportNumerals {
    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        BufferedImage rgb = new BufferedImage(1280, 200, BufferedImage.TYPE_INT_RGB);
        Graphics g = rgb.getGraphics();
        g.setColor(Color.WHITE);
        StringBuilder metrics = new StringBuilder();
        StringBuilder provenance = new StringBuilder("Modern reference numeral atlas, not recovered original artwork.\n");
        provenance.append("JVM: ").append(System.getProperty("java.version")).append('\n');
        provenance.append("Platform: ").append(System.getProperty("os.name")).append(' ')
            .append(System.getProperty("os.arch")).append('\n');
        for (int size = 0; size < 5; size++) {
            Font font = new Font("Helvetica", Font.BOLD, 9 + size * 3);
            g.setFont(font);
            provenance.append(font.getPSName()).append(" size ").append(font.getSize()).append('\n');
            for (int day = 1; day <= 31; day++) {
                String s = Integer.toString(day);
                metrics.append(g.getFontMetrics().stringWidth(s)).append(day == 31 ? '\n' : ' ');
                g.drawString(s, day * 40, size * 40 + 28);
            }
        }
        g.dispose();
        BufferedImage atlas = new BufferedImage(1280, 200, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 200; y++) for (int x = 0; x < 1280; x++) {
            int value = rgb.getRGB(x, y) & 0xffffff;
            int coverage = value & 255;
            if (value != coverage * 0x010101) throw new AssertionError("Unexpected color subpixel rendering");
            atlas.setRGB(x, y, (coverage << 24) | 0xffffff);
        }
        ImageIO.write(atlas, "png", output.resolve("numerals.png").toFile());
        Files.writeString(output.resolve("numeral-widths.txt"), metrics);
        Files.writeString(output.resolve("numerals-provenance.txt"), provenance);
        System.out.println(provenance);
    }
}
