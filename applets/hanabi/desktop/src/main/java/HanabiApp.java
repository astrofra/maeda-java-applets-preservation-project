import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.Random;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class HanabiApp {
    private HanabiApp() {}

    static JFrame open(cal3panel panel) {
        JFrame window = new JFrame("Hanabi Calendar — John Maeda");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setContentPane(panel);
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(null);
        window.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { panel.stop(); }
            @Override public void windowClosed(WindowEvent event) { panel.stop(); }
            @Override public void windowIconified(WindowEvent event) { panel.stop(); }
            @Override public void windowDeiconified(WindowEvent event) { panel.start(); }
        });
        window.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent event) { panel.clearAt(panel.now()); }
        });
        window.setVisible(true);
        panel.start();
        return window;
    }

    public static void main(String[] args) {
        Supplier<LocalDate> dates = LocalDate::now;
        Random random = new Random();
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--date":
                        LocalDate fixed = LocalDate.parse(args[++i]);
                        dates = () -> fixed;
                        break;
                    case "--seed":
                        random = new Random(Long.parseLong(args[++i]));
                        break;
                    case "--help":
                        System.out.println("Usage: ./run.sh [--date YYYY-MM-DD] [--seed INTEGER]\n"
                            + "Click a day, or hover the flame over it for half a second.");
                        return;
                    default:
                        throw new IllegalArgumentException("Unknown option: " + args[i]);
                }
            }
        } catch (RuntimeException error) {
            System.err.println("Invalid arguments. Use ./run.sh --help");
            System.exit(2);
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Hanabi requires a graphical desktop session.");
            System.exit(1);
            return;
        }
        Supplier<LocalDate> selectedDates = dates;
        Random selectedRandom = random;
        SwingUtilities.invokeLater(() -> open(new cal3panel(selectedRandom, selectedDates)));
    }
}
