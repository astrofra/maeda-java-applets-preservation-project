import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Deterministic behavior checks: no sleeps, network, or external test framework. */
public final class RestorationTest {
    static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    static void mouse(game4panel game, int id, int x, int y) {
        int button = id == MouseEvent.MOUSE_PRESSED || id == MouseEvent.MOUSE_RELEASED
            ? MouseEvent.BUTTON1 : MouseEvent.NOBUTTON;
        game.dispatchEvent(new MouseEvent(game, id, 0, 0, x, y, 1, false, button));
    }

    static void click(game4panel game, int x, int y) {
        mouse(game, MouseEvent.MOUSE_PRESSED, x, y);
        mouse(game, MouseEvent.MOUSE_RELEASED, x, y);
    }

    static void button(game4panel game) {
        click(game, game.butr.x + game.butr.width / 2, game.butr.y + 8);
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        SwingUtilities.invokeAndWait(() -> {
            try { verify(output); }
            catch (Exception failure) { throw new RuntimeException(failure); }
        });
        System.out.println("PASS: initialization, embedded graphics, countdown, controls, click latch,"
            + " successful/missed crossings, WIN/NEXT/score, timeout/lives/GAME OVER, restart,"
            + " paint isolation, clock separation and final-layer bounds");
    }

    static void verify(Path output) throws Exception {
        long[] time = {10_000};
        game4panel game = new game4panel(new Random(1998), () -> time[0], () -> LocalTime.of(10, 15, 30));
        game.setSize(500, 250);
        game.mx = 250;
        game.step();
        require(game.state == 0 && game.klev == 1 && game.nlives == 3, "Initial game state");
        require(game.getticket() == 0 && !game.nigorop, "Effective original HTML settings");
        require(game.shisim.getWidth(null) == 65 && game.jmim.getHeight(null) == 52
            && game.ff.length == 215 * 7, "Embedded logos and pixel font decode");
        require(game.shrad[15] == 252 && game.shgw[0] == 58, "Original ring geometry");
        ImageIO.write(game.snapshot(), "png", output.resolve("start.png").toFile());
        int[] angles = game.shgat.clone();
        BufferedImage paintTarget = new BufferedImage(500, 250, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = paintTarget.getGraphics();
        game.paint(graphics);
        game.paint(graphics);
        graphics.dispose();
        require(Arrays.equals(angles, game.shgat), "Repainting does not advance the simulation");

        button(game);
        require(game.state == 1 && !game.gameenabledp, "START enters countdown");
        time[0] += 1499;
        game.step();
        require(!game.gameenabledp, "Countdown lasts 1500 ms");
        time[0]++;
        game.step();
        require(game.gameenabledp && game.playsecs == 0, "Countdown starts timed play");
        int angle = game.shgat[game.klev];
        mouse(game, MouseEvent.MOUSE_MOVED, 500, 125);
        game.step();
        require(game.shgat[game.klev] - angle == 16, "Right edge preserves integer speed");
        angle = game.shgat[game.klev];
        mouse(game, MouseEvent.MOUSE_MOVED, 0, 125);
        game.step();
        require(game.shgat[game.klev] - angle == -16, "Left edge reverses rotation");
        mouse(game, MouseEvent.MOUSE_MOVED, 250, 125);
        game.keyPressed('j');
        require(game.kdegshift == -5, "Original J shortcut");
        game.keyPressed('L');
        require(game.kdegshift == 0, "Original L shortcut");

        // Freeze ring velocities and find a real opening using the original geometry.
        Arrays.fill(game.shdth, 0);
        game.shgat[1] = 0;
        boolean opening = false;
        for (int degrees = 0; degrees < 360; degrees++) {
            game.shgat[2] = degrees;
            game.step();
            if (game.sectarcs(game.offg, game.shmx[1], game.shmy[1], game.shrad[1],
                    game.shmd[1] - 12, 12, game.shmx[2], game.shmy[2], game.shrad[2],
                    game.shmd[2], game.shgw[2])) { opening = true; break; }
        }
        require(opening, "A reachable opening exists");
        mouse(game, MouseEvent.MOUSE_PRESSED, 250, 125);
        require(game.klev == 2, "Click through opening advances");
        game.step();
        game.step();
        require(game.klev == 2, "Held click advances once");
        mouse(game, MouseEvent.MOUSE_DRAGGED, 251, 126);
        require(game.dragp && game.mbutton && game.mx == 251, "Drag preserves held input");
        mouse(game, MouseEvent.MOUSE_RELEASED, 250, 125);
        require(!game.mbutton && game.mbc == 0, "Release clears click latch");
        game.shgw[3] = 0;
        game.shgat[3] = game.shgat[2] + 180;
        click(game, 250, 125);
        require(game.klev == 1, "Missed opening retreats one layer");
        game.shgw[3] = 58;
        time[0] += 12_000;
        game.step();
        ImageIO.write(game.snapshot(), "png", output.resolve("playing.png").toFile());

        // Exercise the retained I shortcut all the way out, including a simultaneous click.
        while (game.klev < 15) game.keyPressed('I');
        mouse(game, MouseEvent.MOUSE_PRESSED, 250, 125);
        mouse(game, MouseEvent.MOUSE_RELEASED, 250, 125);
        game.step();
        require(game.state == 5 && game.levelc == 2 && game.totalscore == 48, "WIN credits remaining seconds once");
        ImageIO.write(game.snapshot(), "png", output.resolve("win.png").toFile());
        game.step();
        require(game.totalscore == 48, "Win score is not duplicated");
        time[0] += 1500;
        game.step();
        game.step();
        require(game.state == 2, "WIN transitions to NEXT");
        button(game);
        require(game.state == 1 && game.klev == 1 && game.shgw[0] == 56, "NEXT builds next level");

        for (int life = 2; life >= 0; life--) {
            time[0] += 1500;
            game.step();
            time[0] += 60_000;
            game.step();
            require(game.state == 4, "60 seconds leads to timeout");
            game.step();
            require(game.nlives == life, "Timeout decrements one life");
            if (life > 0) {
                require(game.state == 4, "AGAIN offered while lives remain");
                button(game);
                require(game.state == 1, "AGAIN restarts countdown");
            }
        }
        game.step();
        require(game.state == 3 && game.nlives == 0, "Three failures reach GAME OVER");
        ImageIO.write(game.snapshot(), "png", output.resolve("game-over.png").toFile());
        game.dorestart();
        game.step();
        require(game.state == 0 && game.totalscore == 0 && game.levelc == 1 && game.nlives == 3,
            "External New game resets score, level and lives");
        game.step();
        button(game);
        require(game.klev == 1 && game.shgw[0] == 58, "Restart creates a new first-level maze");
        require(game.timestr.equals("10:15:30"), "Wall clock remains separate from game duration");
        game.close();
    }
}
