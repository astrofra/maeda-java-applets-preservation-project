import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Desktop replacement for the applet's unsafe worker thread. State belongs to the EDT. */
public abstract class IdlePanel extends JPanel {
    public static final int WIDTH = 400;
    public static final int HEIGHT = 420;
    public int mx;
    public int my;
    public boolean mbutton;
    private final long epoch = System.nanoTime();
    private final BufferedImage frame = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    final FixedStepClock clock = new FixedStepClock();
    private final Timer timer = new Timer(5, event -> pulse(now()));

    protected IdlePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent event) { moveAt(now(), event.getX(), event.getY()); }
            @Override public void mouseDragged(MouseEvent event) { moveAt(now(), event.getX(), event.getY()); }
            @Override public void mousePressed(MouseEvent event) {
                pressAt(now(), event.getX(), event.getY());
                requestFocusInWindow();
            }
            @Override public void mouseReleased(MouseEvent event) { releaseAt(now(), event.getX(), event.getY()); }
            @Override public void mouseExited(MouseEvent event) { clearAt(now()); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent event) { clearAt(now()); }
        });
    }

    final long now() { return 1L + (System.nanoTime() - epoch) / 1_000_000L; }

    final void advance(long time) {
        Graphics graphics = frame.createGraphics();
        try {
            redraw(graphics, time);
        } finally {
            graphics.dispose();
        }
        repaint();
    }

    public final void start() {
        resumeAt(now());
        timer.start();
    }

    public final void stop() {
        timer.stop();
        suspendAt(now());
    }

    final int pulse(long time) { return clock.advance(time, this::advance, this::clearInput); }
    final void resumeAt(long time) { clock.resume(time); pulse(time); }
    final void suspendAt(long time) { pulse(time); clock.suspend(); clearInput(); }
    final void moveAt(long time, int x, int y) {
        pulse(time);
        // Also allow deterministic, manually stepped validation without a live timer.
        if (clock.running || clock.ticks == 0) { mx = x; my = y; }
    }
    final void pressAt(long time, int x, int y) {
        moveAt(time, x, y);
        if (clock.running || clock.ticks == 0) { mbutton = true; pointerPressed(time); }
    }
    final void releaseAt(long time, int x, int y) { moveAt(time, x, y); mbutton = false; }
    final void clearAt(long time) { pulse(time); clearInput(); }

    final boolean isRunning() { return timer.isRunning(); }

    final void clearInput() {
        mbutton = false;
        mx = -100;
        my = -100;
        inputCleared();
    }

    protected void inputCleared() {}

    protected void pointerPressed(long time) {}

    public abstract void redraw(Graphics graphics, long time);

    @Override protected final void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.drawImage(frame, 0, 0, null);
    }

    final BufferedImage snapshot() {
        BufferedImage copy = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = copy.createGraphics();
        graphics.drawImage(frame, 0, 0, null);
        graphics.dispose();
        return copy;
    }
}
