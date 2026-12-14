import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Live macOS/desktop test: actual window, Robot mouse, audio lines and lifecycle. */
public final class GuiSmoke {
    static JFrame frame;
    static GamePanel game;
    static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }
    static void check(boolean condition, String name) { if (!condition) throw new AssertionError(name); }
    static JButton button(String prefix) {
        for (Component c : frame.getContentPane().getComponents()) {
            if (c instanceof JPanel panel && !(c instanceof GamePanel)) {
                for (Component b : panel.getComponents()) if (b instanceof JButton button && button.getText().startsWith(prefix)) return button;
            }
        }
        throw new AssertionError("Button not found: " + prefix);
    }
    public static void main(String[] args) throws Exception {
        try {
            AssetStore assets = new AssetStore(AssetStore.locate());
            edt(() -> {
                frame = ChasingSakura.createWindow(assets);
                for (Component c : frame.getContentPane().getComponents()) if (c instanceof GamePanel p) game = p;
                frame.toFront(); frame.requestFocus();
            });
            Robot robot = new Robot();
            robot.setAutoDelay(25);
            robot.delay(500);
            Point origin = new Point();
            edt(() -> origin.setLocation(game.getLocationOnScreen()));
            robot.mouseMove(origin.x + 30, origin.y + 378);
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            robot.delay(200);
            edt(() -> check(game.state == 1, "Live START click"));
            System.out.println("PASS: actual START press/release reached PLAY");
            for (int n = 0; n < 35; n++) {
                Point target = new Point();
                edt(() -> { int i = 0; while (i < 120 && game.poshitp[i]) i++; if (i < 120) target.setLocation(game.posarrx[i], game.posarry[i]); });
                robot.mouseMove(origin.x + target.x, origin.y + target.y);
            }
            edt(() -> { check(game.nhit > 0, "Live mouse movement collects petals"); System.out.println("PASS: live mouse movement collected " + game.nhit + " cells"); });
            long[] ticks = new long[2];
            edt(() -> ticks[0] = game.clock.ticks);
            long wall = System.nanoTime();
            robot.delay(1000);
            edt(() -> ticks[1] = game.clock.ticks);
            long duration = (System.nanoTime() - wall) / 1_000_000;
            long count = ticks[1] - ticks[0];
            check(Math.abs(count - duration / 10) <= 5, "Live simulation cadence");
            System.out.println("PASS: live cadence " + count + " ticks over " + duration + " ms");
            edt(() -> button("sound").doClick());
            robot.delay(650);
            edt(() -> check(game.soundp && game.sndloadedp, "Sound enabled and loaded"));
            for (SoundSample sound : assets.sounds.values()) {
                sound.play(); robot.delay(70);
                check(sound.outputAvailable(), "Audio Clip opened on actual output device");
                sound.stop();
            }
            System.out.println("PASS: all seven original sounds opened and started on host audio output");
            edt(() -> button("sound").doClick());
            edt(() -> frame.setState(JFrame.ICONIFIED));
            robot.delay(1200);
            long[] paused = new long[1];
            edt(() -> {
                System.out.println("Minimize state: frame=" + frame.getExtendedState() + ", focused=" + frame.isFocused()
                    + ", suspended=" + game.clock.suspended() + ", timer=" + game.running());
                check(game.clock.suspended() && !game.running(), "Minimize pauses"); paused[0] = game.clock.millis();
            });
            robot.delay(300);
            edt(() -> check(paused[0] == game.clock.millis(), "Suspended game time is frozen"));
            edt(() -> { frame.setState(JFrame.NORMAL); frame.toFront(); frame.requestFocus(); });
            robot.delay(500);
            robot.mouseMove(origin.x + 25, origin.y + 80);
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK); robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            robot.delay(200);
            edt(() -> check(!game.clock.suspended() && game.running(), "Resume restarts timer"));
            System.out.println("PASS: minimize/resume freezes game time and resumes animation");
            edt(() -> button("new game").doClick());
            robot.delay(100);
            edt(() -> check(game.state == 0 && game.totalscore == 0 && game.nlives == 3, "New game button"));
            Rectangle bounds = new Rectangle();
            edt(() -> bounds.setBounds(frame.getBounds()));
            ImageIO.write(robot.createScreenCapture(bounds), "png", Path.of(args[0]).toFile());
            edt(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
            edt(() -> check(!frame.isDisplayable() && !game.running(), "Window close stops timer"));
            System.out.println("PASS: restart, window capture, close and timer shutdown");
        } finally {
            if (frame != null) edt(() -> { if (frame.isDisplayable()) frame.dispose(); });
        }
    }
}
