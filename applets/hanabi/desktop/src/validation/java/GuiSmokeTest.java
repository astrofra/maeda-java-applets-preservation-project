import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Real desktop window; synthetic AWT input, live timer, minimize/restore and normal close. */
public final class GuiSmokeTest {
    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) throw new IllegalStateException("A graphical session is required");
        Path output = Path.of(args[0]);
        Files.createDirectories(output);
        SwingUtilities.invokeLater(() -> {
            cal3panel panel = new cal3panel(new Random(1997), () -> LocalDate.of(2026, 10, 1));
            JFrame window = HanabiApp.open(panel);
            int[] stage = {0};
            long[] ignition = {-1};
            int[] nativeWait = {0};
            Timer steps = new Timer(250, null);
            steps.addActionListener(event -> {
                try {
                    switch (stage[0]++) {
                        case 0:
                            RestorationTest.require(window.isShowing(), "Native window is visible");
                            RestorationTest.require(panel.getWidth() == 400 && panel.getHeight() == 420,
                                "Content surface is 400 x 420");
                            RestorationTest.require(panel.isRunning(), "Live animation timer runs");
                            RestorationTest.mouse(panel, MouseEvent.MOUSE_MOVED, 296, 372);
                            RestorationTest.mouse(panel, MouseEvent.MOUSE_PRESSED, 296, 372);
                            break;
                        case 1:
                            RestorationTest.require(panel.ha[6].birtht > 0, "Click ignites Saturday firework");
                            ignition[0] = panel.ha[6].birtht;
                            RestorationTest.mouse(panel, MouseEvent.MOUSE_DRAGGED, 250, 300);
                            RestorationTest.require(panel.mbutton && panel.mx == 250, "Held drag updates pointer");
                            RestorationTest.mouse(panel, MouseEvent.MOUSE_RELEASED, 250, 300);
                            break;
                        case 2:
                            RestorationTest.require(panel.ha[6].birtht == ignition[0] && panel.ha[6].cury < 356,
                                "Live timer moves the firework");
                            ImageIO.write(panel.snapshot(), "png", output.resolve("live-window-content.png").toFile());
                            // Capture only this application's content, if screen capture is available.
                            try {
                                Rectangle area = new Rectangle(panel.getLocationOnScreen(), panel.getSize());
                                ImageIO.write(new Robot().createScreenCapture(area), "png",
                                    output.resolve("live-screen.png").toFile());
                                System.out.println("Screen capture saved; inspect before claiming display fidelity.");
                            } catch (Exception unavailable) {
                                System.out.println("Screen capture unavailable: " + unavailable);
                            }
                            RestorationTest.mouse(panel, MouseEvent.MOUSE_PRESSED, 250, 300);
                            window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_LOST_FOCUS));
                            RestorationTest.require(!panel.mbutton, "Focus loss clears held button");
                            window.setState(Frame.ICONIFIED);
                            break;
                        case 3:
                            // macOS can finish its Dock animation after several timer intervals.
                            if (panel.isRunning() && nativeWait[0]++ < 12) {
                                stage[0] = 3;
                                break;
                            }
                            RestorationTest.require(!panel.isRunning(), "Minimize stops timer");
                            nativeWait[0] = 0;
                            window.setState(Frame.NORMAL);
                            break;
                        case 4:
                            if (!panel.isRunning() && nativeWait[0]++ < 12) {
                                stage[0] = 4;
                                break;
                            }
                            RestorationTest.require(panel.isRunning(), "Restore restarts timer");
                            window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
                            RestorationTest.require(!panel.isRunning() && !window.isDisplayable(),
                                "Normal close disposes window and timer");
                            steps.stop();
                            System.out.println("PASS: visible 400x420 window, live animation, press/drag/release, focus loss, minimize/restore, normal close");
                            // Deliberately no System.exit: verify the JVM exits without a surviving worker.
                            break;
                    }
                } catch (Throwable failure) {
                    steps.stop();
                    window.dispose();
                    failure.printStackTrace();
                    System.exit(1);
                }
            });
            steps.start();
        });
    }
}
