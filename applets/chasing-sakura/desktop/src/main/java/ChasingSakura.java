import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Desktop entry point for John Maeda's Chasing Sakura / Oikake zakura. */
public final class ChasingSakura {
    static JFrame createWindow(AssetStore assets) {
        GamePanel game = new GamePanel(assets, false, 0, true, true);
        JFrame frame = new JFrame("Chasing Sakura — John Maeda (1998)");
        frame.setName("ChasingSakura");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.add(game, BorderLayout.CENTER);
        JPanel controls = new JPanel();
        JButton sound = new JButton("sound");
        sound.setToolTipText("Enable or disable the original sounds");
        sound.addActionListener(e -> game.perform(() -> {
            game.togglesnd();
            sound.setText(game.soundp ? "sound: on" : "sound: off");
        }));
        JButton restart = new JButton("new game");
        restart.addActionListener(e -> game.perform(game::dorestart));
        controls.add(sound);
        controls.add(restart);
        frame.add(controls, BorderLayout.SOUTH);
        WindowAdapter lifecycle = new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) { game.suspendGame(); }
            @Override public void windowGainedFocus(WindowEvent e) {
                if ((frame.getExtendedState() & JFrame.ICONIFIED) == 0) game.resumeGame();
            }
            @Override public void windowIconified(WindowEvent e) { game.suspendGame(); }
            @Override public void windowDeiconified(WindowEvent e) { if (frame.isFocused()) game.resumeGame(); }
            @Override public void windowClosed(WindowEvent e) { game.close(); }
        };
        frame.addWindowListener(lifecycle);
        frame.addWindowFocusListener(lifecycle);
        frame.addWindowStateListener(e -> {
            if ((e.getNewState() & JFrame.ICONIFIED) != 0) game.suspendGame();
            else if (frame.isFocused()) game.resumeGame();
        });
        game.initialize(System.currentTimeMillis());
        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
        game.start();
        return frame;
    }

    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Chasing Sakura needs a graphical desktop session.");
        }
        AssetStore assets = new AssetStore(AssetStore.locate());
        SwingUtilities.invokeLater(() -> createWindow(assets));
    }
}
