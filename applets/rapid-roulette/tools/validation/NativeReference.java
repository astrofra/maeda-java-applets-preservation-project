import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Random;
import javax.swing.SwingUtilities;

/** Independent Java oracle for native model states and raster comparison. */
public final class NativeReference {
    static String trace(game4panel g) {
        StringBuilder s = new StringBuilder();
        long[] values = {g.state, g.klev, g.mbc, g.levelc, g.nlives, g.totalscore, g.thisscore,
            g.playsecs, g.gameenabledp ? 1 : 0, g.statejustchangedp ? 1 : 0, g.kdegshift,
            g.gamestartt, g.statecht, g.lastupdatet, g.tlevel};
        for (long value : values) s.append(value).append(' ');
        int[][] arrays = {g.shgat, g.shmd, g.shmx, g.shmy, g.shdth, g.shgw, g.shcy};
        for (int[] array : arrays) for (int value : array) s.append(value).append(' ');
        s.setLength(s.length() - 1);
        return s.toString();
    }
    static void save(game4panel game, Path path) throws Exception {
        BufferedImage image = game.snapshot();
        try (OutputStream out = Files.newOutputStream(path)) {
            out.write("P6\n500 250\n255\n".getBytes(StandardCharsets.US_ASCII));
            for (int y = 0; y < 250; y++) for (int x = 0; x < 500; x++) {
                int rgb = image.getRGB(x,y); out.write(rgb >> 16); out.write(rgb >> 8); out.write(rgb);
            }
        }
    }
    static game4panel game(long[] time) {
        return new game4panel(new Random(1998), () -> time[0], () -> LocalTime.of(10,15,30));
    }
    static void fields(Path output) throws Exception {
        game4panel g = game(new long[]{10000});
        try {
            g.ran = new Random(1998); g.dolevelinits(true); g.dovanityinits(g.offg);
            g.gameenabledp = true; g.gamestartt = 10000;
            StringBuilder result = new StringBuilder();
            for (int frame = 0; frame < 800; frame++) {
                g.curt = 10000 + frame * 10; g.playsecs = frame / 100;
                g.mx = frame % 501; g.my = 125; g.mbutton = frame % 20 < 3;
                if (frame == 200 || frame == 300 || frame == 500) g.klevup();
                if (frame == 400) { g.levelc = 11; g.dolevelinits(true); }
                g.drawgamefield(g.offg);
                result.append(frame).append(' ').append(trace(g)).append('\n');
                if (frame % 100 == 0) save(g, output.resolve("field-" + frame + ".ppm"));
            }
            Files.writeString(output.resolve("fields.txt"), result);
        } finally { g.close(); }
    }
    static void timeline(Path script, Path output) throws Exception {
        long[] time = {10000}; game4panel g = game(time);
        try {
            StringBuilder result = new StringBuilder();
            for (String line : Files.readAllLines(script)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] c = line.split(" +"); String label = c[0], op = c[1];
                switch (op) {
                    case "TICK": time[0] += Long.parseLong(c[2]); g.step(); save(g, output.resolve(label + ".ppm")); break;
                    case "DOWN": case "UP":
                        g.mx = Integer.parseInt(c[2]); g.my = Integer.parseInt(c[3]);
                        g.mbutton = op.equals("DOWN"); g.dragp = false; g.step(); break;
                    case "KEY": g.keyPressed(Integer.parseInt(c[2])); break;
                    case "NEW": g.releaseInput(); g.dorestart(); g.step(); break;
                    default: throw new IllegalArgumentException(op);
                }
                result.append(label).append(' ').append(trace(g)).append('\n');
            }
            Files.writeString(output.resolve("timeline.txt"), result);
        } finally { g.close(); }
    }
    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[1]); Files.createDirectories(output);
        SwingUtilities.invokeAndWait(() -> {
            try { fields(output); timeline(Path.of(args[0]), output); }
            catch (Exception error) { throw new RuntimeException(error); }
        });
        System.out.println("Java native-port oracle exported.");
    }
}
