import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Cal2DesktopApp {
    private Cal2DesktopApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            cal2 applet = new cal2();
            applet.init();

            JFrame frame = new JFrame("Maeda Calendar 2");
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.setContentPane(applet);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    applet.shutdown();
                    frame.dispose();
                    System.exit(0);
                }
            });
            frame.pack();
            frame.setResizable(false);
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }
}
