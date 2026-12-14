import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;

public final class RestorationTest {
    public static void main(String[] args) throws Exception {
        try (JavaSoundAudio originals = new JavaSoundAudio(false);
             JavaSoundAudio restored = new JavaSoundAudio(true)) {
            ProbeSupport.check(originals.loadedCount() == 23 && originals.missing().size() == 10,
                               "Original audio inventory changed; review archive and reconstruction");
            ProbeSupport.check(restored.originalCount() == 23 && restored.reconstructed().size() == 10
                    && restored.loadedCount() == 33 && restored.missing().isEmpty(), "Incomplete restored audio");
            for (var sample : restored.samples().values()) {
                ProbeSupport.check(sample.format().getSampleRate() == 8000
                        && sample.format().getChannels() == 1 && sample.pcm().length >= 8002,
                        "Audio decoding or length mismatch");
            }
        }
        SwingUtilities.invokeAndWait(() -> {
            // A modern epoch exposed the original's uninitialized first-play clock.
            ProbeSupport.now = 1_790_000_000_000L;
            ProbePanel panel = new ProbePanel();
            panel.setScale(2); panel.setSize(panel.getPreferredSize());
            panel.step(); panel.step();
            mouse(panel, MouseEvent.MOUSE_PRESSED, 70, 232);
            mouse(panel, MouseEvent.MOUSE_RELEASED, 70, 232);
            ProbeSupport.now += 20; panel.step();
            ProbeSupport.check(panel.state == 1 && panel.nlives == 3, "First GO loses a life");
            ProbeSupport.check(panel.mx == 35 && panel.my == 116, "Scaled mouse coordinates differ");
            long before = panel.curt;
            BufferedImage exposure = new BufferedImage(1000, 500, BufferedImage.TYPE_INT_RGB);
            Graphics g = exposure.createGraphics();
            panel.paint(g); panel.paint(g); g.dispose();
            ProbeSupport.check(panel.curt == before, "Exposure advanced gameplay");
            panel.mbutton = true; panel.dragp = true; panel.releasePointer();
            ProbeSupport.check(!panel.mbutton && !panel.dragp, "Stuck drag after focus loss");
            panel.start(); ProbeSupport.check(panel.runningp(), "Timer not started");
            panel.closeGraphics(); ProbeSupport.check(!panel.runningp(), "Timer still running");
        });
        System.out.println("PASS: 33 audio decodes; original-only mode; first GO; 2x input; expose; focus; shutdown.");
    }

    static void mouse(game1panel panel, int id, int x, int y) {
        panel.dispatchEvent(new MouseEvent(panel, id, System.currentTimeMillis(), 0, x, y, 1, false,
                id == MouseEvent.MOUSE_MOVED || id == MouseEvent.MOUSE_DRAGGED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1));
    }
}
