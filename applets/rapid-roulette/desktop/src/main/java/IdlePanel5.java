import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.LongSupplier;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Desktop replacement for the archived worker/Panel host. State belongs to the EDT. */
abstract class IdlePanel5 extends JPanel {
    final int cbw = 500;
    final int cbh = 250;
    final int cbx = cbw / 2;
    final int cby = cbh / 2;
    final Rectangle cb = new Rectangle(0, 0, cbw, cbh);
    final BufferedImage im = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
    final Graphics offg = im.getGraphics();
    int mx;
    int my;
    boolean mbutton;
    boolean dragp;
    private final LongSupplier time;
    private final FixedStepClock clock;
    private final Timer timer = new Timer(10, event -> pulse());
    private boolean scheduled, rendering;
    private long renderTime;
    int simulationTicks;

    IdlePanel5(LongSupplier time) {
        this.time = time;
        clock = new FixedStepClock(time.getAsLong());
        setPreferredSize(new Dimension(cbw, cbh));
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            private long position(MouseEvent event) {
                long timestamp = time.getAsLong();
                prepareInput(timestamp);
                mx = event.getX();
                my = event.getY();
                return timestamp;
            }
            @Override public void mousePressed(MouseEvent event) {
                if (clock.suspended()) return;
                requestFocusInWindow();
                long timestamp = position(event);
                dragp = false;
                mbutton = true;
                renderAt(timestamp); // The original also advances on each edge.
                repaint();
            }
            @Override public void mouseReleased(MouseEvent event) {
                if (clock.suspended()) return;
                long timestamp = position(event);
                releaseInput();
                renderAt(timestamp);
                repaint();
            }
            @Override public void mouseMoved(MouseEvent event) {
                if (clock.suspended()) return;
                position(event);
                releaseInput();
            }
            @Override public void mouseDragged(MouseEvent event) {
                if (clock.suspended()) return;
                position(event);
                dragp = true;
                mbutton = true;
            }
            @Override public void mouseExited(MouseEvent event) {
                if (my < 100) my = -100;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent event) {
                if (clock.suspended()) return;
                prepareInput(time.getAsLong());
                IdlePanel5.this.keyPressed(event.getKeyChar());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent event) { releaseInput(); }
        });
    }

    static LongSupplier monotonicClock() {
        long wallOrigin = System.currentTimeMillis();
        long tickOrigin = System.nanoTime();
        return () -> wallOrigin + (System.nanoTime() - tickOrigin) / 1_000_000L;
    }

    final long nowMillis() { return rendering ? renderTime : time.getAsLong(); }
    final void start() { clock.suspend(false); pulse(); timer.start(); }
    final void stop() { timer.stop(); suspendSimulation(true); }
    final boolean isRunning() { return timer.isRunning(); }
    final void releaseInput() { mbutton = false; dragp = false; }

    final void suspendSimulation(boolean value) { releaseInput(); clock.suspend(value); }
    final int pulse() { return pulseAt(time.getAsLong()); }
    private int pulseAt(long timestamp) {
        scheduled = true;
        int count = clock.advance(timestamp, this::renderAt, this::releaseInput);
        simulationTicks += count;
        if (count > 0) repaint();
        return count;
    }
    private void prepareInput(long timestamp) { if (scheduled) pulseAt(timestamp); }
    final void restartGame() {
        long timestamp = time.getAsLong();
        prepareInput(timestamp);
        if (clock.suspended()) return;
        releaseInput(); dorestart(); renderAt(timestamp); repaint();
    }
    private void renderAt(long timestamp) {
        rendering = true; renderTime = timestamp;
        try { renderFrame(); }
        finally { rendering = false; }
    }

    final void step() {
        // Direct model step for the original-bytecode/Java comparison fixtures.
        renderAt(time.getAsLong());
        repaint();
    }

    final void close() {
        stop();
        offg.dispose();
    }

    protected abstract void renderFrame();
    public abstract void keyPressed(int key);
    public abstract void dorestart();

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        // Exposure/repaint must never advance the game. Keep the 500 x 250 raster.
        graphics.drawImage(im, 0, 0, this);
    }

    @Override public Image createImage(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    final BufferedImage snapshot() {
        BufferedImage copy = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = copy.getGraphics();
        graphics.drawImage(im, 0, 0, null);
        graphics.dispose();
        return copy;
    }

    // Same float interpolation and truncation as the original IdlePanel5.blend.
    Color blend(Color c, Color c2, float per) {
        int r = (int)(c.getRed() * per + (1.0f - per) * c2.getRed());
        int g = (int)(c.getGreen() * per + (1.0f - per) * c2.getGreen());
        int b = (int)(c.getBlue() * per + (1.0f - per) * c2.getBlue());
        return new Color(Math.max(0, Math.min(255, r)),
                         Math.max(0, Math.min(255, g)), Math.max(0, Math.min(255, b)));
    }
}
