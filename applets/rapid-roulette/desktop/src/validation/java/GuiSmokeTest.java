import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Visible native window, live timer, synthetic AWT input and clean normal shutdown. */
public final class GuiSmokeTest {
    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) throw new IllegalStateException("A graphical session is required");
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        SwingUtilities.invokeLater(() -> {
            game4panel game = new game4panel();
            JFrame window = RapidRouletteApp.open(game);
            int[] stage = {0};
            int[] attempts = {0};
            int[] angle = {0};
            Timer steps = new Timer(250, null);
            steps.addActionListener(event -> {
                try {
                    switch (stage[0]++) {
                        case 0:
                            RestorationTest.require(window.isShowing() && game.getWidth() == 500
                                && game.getHeight() == 250, "Visible 500 x 250 game surface");
                            RestorationTest.require(game.isRunning(), "Animation timer runs");
                            RestorationTest.button(game);
                            RestorationTest.require(game.state == 1, "Native START input");
                            break;
                        case 1:
                            if (!game.gameenabledp && attempts[0]++ < 12) { stage[0] = 1; break; }
                            RestorationTest.require(game.gameenabledp, "Live countdown completes");
                            attempts[0] = 0;
                            RestorationTest.mouse(game, MouseEvent.MOUSE_MOVED, 450, 125);
                            angle[0] = game.shgat[game.klev];
                            break;
                        case 2:
                            RestorationTest.require(game.shgat[game.klev] != angle[0], "Live maze rotates");
                            ImageIO.write(game.snapshot(), "png", output.resolve("live-window-content.png").toFile());
                            try {
                                Rectangle bounds = new Rectangle(game.getLocationOnScreen(), game.getSize());
                                ImageIO.write(new Robot().createScreenCapture(bounds), "png",
                                    output.resolve("live-screen.png").toFile());
                            } catch (Exception unavailable) {
                                System.out.println("Screen capture unavailable: " + unavailable);
                            }
                            RestorationTest.mouse(game, MouseEvent.MOUSE_PRESSED, 250, 125);
                            RestorationTest.mouse(game, MouseEvent.MOUSE_DRAGGED, 300, 150);
                            RestorationTest.require(game.mbutton && game.dragp, "Native drag input");
                            RestorationTest.mouse(game, MouseEvent.MOUSE_RELEASED, 300, 150);
                            RestorationTest.require(!game.mbutton, "Native release input");
                            RestorationTest.mouse(game, MouseEvent.MOUSE_PRESSED, 250, 125);
                            // The OS may not grant a background test process focus. AWT discards
                            // synthetic WINDOW_LOST_FOCUS events for a window that is not focused;
                            // explicitly exercise the registered callback in that case as well.
                            WindowEvent focusLoss = new WindowEvent(window, WindowEvent.WINDOW_LOST_FOCUS);
                            for (var listener : window.getWindowFocusListeners()) listener.windowLostFocus(focusLoss);
                            RestorationTest.require(!game.mbutton, "Focus loss releases input");
                            JPanel controls = (JPanel)window.getContentPane().getComponent(1);
                            ((JButton)controls.getComponent(0)).doClick();
                            RestorationTest.require(game.state == 0, "Visible New game button resets");
                            window.setState(Frame.ICONIFIED);
                            break;
                        case 3:
                            if (game.isRunning() && attempts[0]++ < 16) { stage[0] = 3; break; }
                            RestorationTest.require(!game.isRunning(), "Minimize stops timer");
                            attempts[0] = 0;
                            window.setState(Frame.NORMAL);
                            break;
                        case 4:
                            if (!game.isRunning() && attempts[0]++ < 16) { stage[0] = 4; break; }
                            RestorationTest.require(game.isRunning(), "Restore restarts timer");
                            window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
                            RestorationTest.require(!game.isRunning() && !window.isDisplayable(), "Normal close stops game");
                            steps.stop();
                            System.out.println("PASS: native window, START/countdown, live animation, drag/release,"
                                + " focus loss, New game, minimize/restore, normal close; no System.exit");
                            break;
                    }
                } catch (Throwable failure) {
                    steps.stop();
                    game.stop();
                    window.dispose();
                    failure.printStackTrace();
                    System.exit(1);
                }
            });
            steps.start();
        });
    }
}
