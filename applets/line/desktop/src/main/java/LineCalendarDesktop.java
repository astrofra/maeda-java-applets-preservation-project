import java.awt.Event;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;

/** Window, local resources and input bridge; no calendar drawing logic. */
public final class LineCalendarDesktop {
    public static void main(String[] args) throws Exception {
        if (args.length != 0) {
            throw new IllegalArgumentException("Usage: java -jar line-calendar.jar");
        }
        Path location = Path.of(LineCalendarDesktop.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        Path assets = (Files.isDirectory(location) ? location : location.getParent())
                .resolve("assets");
        EventQueue.invokeAndWait(() -> open(assets));
    }

    static Frame open(Path assets) {
        if (!EventQueue.isDispatchThread()) {
            throw new IllegalStateException("Create the window on the event thread");
        }
        cal1 calendar = new cal1();
        calendar.setAssets(assets);
        Frame frame = new Frame("Calendar #2 “Line” — John Maeda");
        frame.add(calendar);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationByPlatform(true);

        MouseAdapter mouse = new MouseAdapter() {
            private void forward(MouseEvent event) {
                calendar.handleEvent(new Event(calendar, event.getWhen(), event.getID(),
                        event.getX(), event.getY(), 0, 0));
            }
            @Override public void mouseMoved(MouseEvent event) { forward(event); }
            @Override public void mouseDragged(MouseEvent event) { forward(event); }
            @Override public void mousePressed(MouseEvent event) { forward(event); }
            @Override public void mouseReleased(MouseEvent event) { forward(event); }
        };
        calendar.addMouseListener(mouse);
        calendar.addMouseMotionListener(mouse);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                release(calendar);
                calendar.stop();
                frame.dispose();
            }
            @Override public void windowClosed(WindowEvent event) { calendar.stop(); }
            @Override public void windowIconified(WindowEvent event) { release(calendar); }
        });
        frame.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent event) { release(calendar); }
        });
        try {
            calendar.init();
            frame.setVisible(true);
            return frame;
        } catch (RuntimeException | Error exception) {
            calendar.stop();
            frame.dispose();
            throw exception;
        }
    }

    private static void release(cal1 calendar) {
        if (calendar.mbutton) {
            calendar.handleEvent(new Event(calendar, System.currentTimeMillis(),
                    Event.MOUSE_UP, calendar.mx, calendar.my, 0, 0));
        }
    }
}
