import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class MaedaDesktopApp {
    public static void main(String[] args) throws Exception {
        int scale = 1;
        Path snapshot = null;
        boolean audioCheck = false;
        boolean useReconstructed = true;
        for (String arg : args) {
            if (arg.startsWith("--scale=")) scale = Integer.parseInt(arg.substring(8));
            else if (arg.startsWith("--snapshot=")) snapshot = Path.of(arg.substring(11));
            else if (arg.equals("--audio-check")) audioCheck = true;
            else if (arg.equals("--original-audio")) useReconstructed = false;
            else throw new IllegalArgumentException("Unknown argument: " + arg);
        }
        JavaSoundAudio audio = new JavaSoundAudio(useReconstructed);
        System.out.println("Audio: " + audio.originalCount() + " originals + " + audio.reconstructed().size()
                + " reconstructions decoded. Missing: " + audio.missing());
        if (audioCheck) {
            CountDownLatch ready = new CountDownLatch(1);
            String[] error = {null};
            audio.prepare(message -> { error[0] = message; ready.countDown(); });
            boolean completed = ready.await(15, TimeUnit.SECONDS);
            if (completed && error[0] == null) {
                audio.sound("aunotes4/1a.au").play();
                Thread.sleep(650);
            }
            audio.close();
            if (!audio.awaitClosed()) throw new IllegalStateException("Audio did not stop");
            if (!completed || error[0] != null) throw new IllegalStateException("Audio: " + error[0]);
            System.out.println("Audio device opened, note submitted, all lines closed.");
            return;
        }
        final int selectedScale = scale;
        final Path output = snapshot;
        SwingUtilities.invokeAndWait(() -> {
            game1panel panel = new game1panel(audio, GameClock.system(), false, 0);
            panel.setScale(selectedScale);
            panel.initialize();
            if (output != null) {
                panel.ran.setSeed(1998L);
                panel.step(); panel.step();
                try {
                    if (output.toAbsolutePath().getParent() != null)
                        Files.createDirectories(output.toAbsolutePath().getParent());
                    ImageIO.write(panel.snapshot(), "png", output.toFile());
                } catch (Exception e) { throw new RuntimeException(e); }
                finally { panel.closeGraphics(); audio.close(); }
                return;
            }
            createWindow(panel, audio);
        });
    }

    static JFrame createWindow(game1panel panel, JavaSoundAudio audio) {
        JFrame window = new JFrame("do re mi-chi — John Maeda");
        window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        window.setLayout(new BorderLayout());
        window.add(panel, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton sound = new JButton("Son : désactivé");
        JButton restart = new JButton("Nouvelle partie");
        JLabel status = new JLabel(audio.originalCount() + " originaux + " + audio.reconstructed().size() + " reconstruits");
        status.setToolTipText("Reconstruits par transposition : " + String.join(", ", audio.reconstructed())
                + ". Manquants : " + String.join(", ", audio.missing()));
        controls.add(sound); controls.add(restart); controls.add(status);
        window.add(controls, BorderLayout.SOUTH);
        sound.addActionListener(e -> {
            if (panel.soundp) {
                panel.togglesnd(); sound.setText("Son : désactivé");
            } else {
                sound.setEnabled(false);
                audio.prepare(error -> SwingUtilities.invokeLater(() -> {
                    if (!window.isDisplayable()) return;
                    sound.setEnabled(true);
                    if (error == null) {
                        panel.togglesnd(); sound.setText("Son : activé");
                    } else {
                        status.setText("Sortie audio indisponible");
                        status.setToolTipText(error);
                        System.err.println(error);
                    }
                }));
            }
            panel.requestFocusInWindow();
        });
        restart.addActionListener(e -> { panel.dorestart(); panel.requestFocusInWindow(); });
        window.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) { panel.releasePointer(); }
        });
        window.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { panel.closeGraphics(); audio.close(); }
        });
        window.pack();
        window.setResizable(false);
        window.setLocationByPlatform(true);
        window.setVisible(true);
        panel.start();
        panel.requestFocusInWindow();
        return window;
    }
}
