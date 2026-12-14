import java.awt.Frame;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Requires an actual desktop session; only sends synthetic input to our window. */
public final class GuiSmokeTest {
    public static void main(String[] args) throws Exception {
        JavaSoundAudio audio = new JavaSoundAudio();
        JFrame[] window = new JFrame[1];
        game1panel[] panel = new game1panel[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                panel[0] = new game1panel(audio, GameClock.system(), false, 0);
                panel[0].initialize();
                window[0] = MaedaDesktopApp.createWindow(panel[0], audio);
            });
            Thread.sleep(150);
            SwingUtilities.invokeAndWait(() -> {
                RestorationTest.mouse(panel[0], MouseEvent.MOUSE_PRESSED, 35, 116);
                RestorationTest.mouse(panel[0], MouseEvent.MOUSE_RELEASED, 35, 116);
            });
            Thread.sleep(1300);
            SwingUtilities.invokeAndWait(() -> {
                ProbeSupport.check(panel[0].state == 1 && panel[0].nlives == 3, "GUI did not start");
                RestorationTest.mouse(panel[0], MouseEvent.MOUSE_MOVED, 90, 116);
            });
            Thread.sleep(50);
            SwingUtilities.invokeAndWait(() -> {
                try {
                    Path output = Path.of(args[0]); Files.createDirectories(output.getParent());
                    ImageIO.write(panel[0].snapshot(), "png", output.toFile());
                } catch (Exception e) { throw new RuntimeException(e); }
                window[0].setState(Frame.ICONIFIED);
            });
            Thread.sleep(100);
            SwingUtilities.invokeAndWait(() -> window[0].setState(Frame.NORMAL));
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                if (window[0] != null) window[0].dispatchEvent(new WindowEvent(window[0], WindowEvent.WINDOW_CLOSING));
                if (panel[0] != null) panel[0].closeGraphics();
            });
            audio.close();
        }
        ProbeSupport.check(audio.awaitClosed(), "Audio worker still running");
        ProbeSupport.check(!panel[0].runningp() && !window[0].isDisplayable(), "Window did not close");
        System.out.println("PASS: real window, synthetic click/move, timer, minimize/restore, close, audio shutdown.");
    }
}
