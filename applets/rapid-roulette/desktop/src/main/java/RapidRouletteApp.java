import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Local, offline host for John Maeda's Rapid Roulette. */
public final class RapidRouletteApp {
    private RapidRouletteApp() {}

    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--help")) {
            System.out.println("Rapid Roulette — John Maeda\n"
                + "Click START, move left/right to rotate, click at a light opening to advance.\n"
                + "New game restarts. Original shortcuts: J/L turn, I advances a layer.");
            return;
        }
        if (args.length != 0) {
            System.err.println("Usage: run.sh [--help]");
            System.exit(2);
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Rapid Roulette requires a graphical desktop session.");
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> open(new game4panel()));
    }

    static JFrame open(game4panel game) {
        JFrame window = new JFrame("Rapid Roulette — John Maeda");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.add(game, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton restart = new JButton("New game");
        restart.addActionListener(event -> {
            game.restartGame();
            game.requestFocusInWindow();
        });
        controls.add(restart);
        window.add(controls, BorderLayout.SOUTH);
        window.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { game.stop(); }
            @Override public void windowClosed(WindowEvent event) { game.close(); }
            @Override public void windowIconified(WindowEvent event) { game.stop(); }
            @Override public void windowDeiconified(WindowEvent event) { game.start(); }
        });
        window.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent event) { game.releaseInput(); }
        });
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        game.start();
        game.requestFocusInWindow();
        return window;
    }
}
