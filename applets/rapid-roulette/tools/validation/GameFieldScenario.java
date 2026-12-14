import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Random;
import javax.imageio.ImageIO;

/** Compiled separately against original bytecode and restored code: identical scripted inputs. */
final class GameFieldScenario {
    static void run(game4panel game, Path output) throws Exception {
        Files.createDirectories(output);
        game.ran = new Random(1998);
        game.curt = game.lastupdatet = 10_000;
        game.dolevelinits(true);
        game.dovanityinits(game.offg);
        game.gameenabledp = true;
        game.gamestartt = 10_000;
        StringBuilder report = new StringBuilder();
        int successful = 0;
        int missed = 0;
        for (int frame = 0; frame < 800; frame++) {
            game.curt = 10_000 + frame * 10;
            game.playsecs = frame / 100;
            game.mx = frame % 501;
            game.my = 125;
            game.mbutton = frame % 20 < 3;
            if (frame == 200 || frame == 300 || frame == 500) game.klevup();
            if (frame == 400) {
                game.levelc = 11; // Exercise the original displaced ring centers.
                game.dolevelinits(true);
            }
            int before = game.klev;
            game.drawgamefield(game.offg);
            if (game.klev > before) successful++;
            if (game.klev < before) missed++;
            BufferedImage image = (BufferedImage)game.im;
            int[] pixels = image.getRGB(0, 0, 500, 250, null, 0, 500);
            ByteBuffer bytes = ByteBuffer.allocate(pixels.length * 4);
            bytes.asIntBuffer().put(pixels);
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.array()));
            report.append(frame).append(' ').append(digest).append(' ').append(game.klev)
                .append(' ').append(game.mbc).append(' ').append(Arrays.toString(game.shgat))
                .append(' ').append(Arrays.toString(game.shmd)).append('\n');
            if (frame == 100 || frame == 600) {
                ImageIO.write(image, "png", output.resolve("field-" + frame + ".png").toFile());
            }
        }
        Files.writeString(output.resolve("frames.txt"), report);
        System.out.println("800 game-field frames: " + successful + " successful and " + missed + " missed crossings");
    }
}
