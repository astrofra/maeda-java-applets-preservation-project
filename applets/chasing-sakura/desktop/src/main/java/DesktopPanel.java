import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** EDT-owned replacement for IdlePanel3; painting never changes game state. */
abstract class DesktopPanel extends JPanel {
    final AssetStore assets;
    Image im;
    Graphics offg;
    final int cbw = 300, cbh = 400, cbx = 150, cby = 200;
    final Rectangle cb = new Rectangle(0, 0, cbw, cbh);
    int mx, my;
    boolean mbutton, dragp;
    long simulationMillis, civilMillis;
    private final BufferedImage displayed = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
    private final Graphics displayGraphics = displayed.getGraphics();
    private final Timer timer;
    FixedStepClock clock;
    private boolean closed;

    DesktopPanel(AssetStore assets) {
        this.assets = assets;
        setPreferredSize(new Dimension(cbw, cbh));
        setFocusable(true);
        im = createImage(cbw, cbh);
        offg = im.getGraphics();
        timer = new Timer(10, e -> advanceTo(System.nanoTime(), System.currentTimeMillis()));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { input(e, false, false, false); }
            @Override public void mouseDragged(MouseEvent e) { input(e, true, true, false); }
            @Override public void mousePressed(MouseEvent e) { input(e, true, false, true); }
            @Override public void mouseReleased(MouseEvent e) { input(e, false, false, true); }
            @Override public void mouseExited(MouseEvent e) {
                advanceTo(System.nanoTime(), System.currentTimeMillis());
                if (my < 100) my = -100; // Original mouse-exit behavior.
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    void initialize(long startMillis) {
        clock = new FixedStepClock(System.nanoTime(), startMillis);
        tickAt(startMillis, startMillis);
    }

    void start() { timer.start(); }
    boolean running() { return timer.isRunning(); }

    void advanceTo(long nanos, long wallMillis) {
        if (clock == null || closed) return;
        clock.advance(nanos, t -> tickAt(t, wallMillis));
        repaint();
    }

    private void input(MouseEvent e, boolean down, boolean drag, boolean immediate) {
        if (clock == null || clock.suspended() || closed) return;
        long wall = System.currentTimeMillis();
        advanceTo(System.nanoTime(), wall); // Older ticks see older input.
        mx = e.getX();
        my = e.getY();
        mbutton = down;
        dragp = drag;
        if (immediate) tickAt(clock.millis(), wall); // Historical extra press/release step.
        repaint();
    }

    void perform(Runnable action) {
        advanceTo(System.nanoTime(), System.currentTimeMillis());
        action.run();
    }

    void suspendGame() {
        if (clock == null || closed || clock.suspended()) return;
        long wall = System.currentTimeMillis();
        clock.suspend(System.nanoTime(), t -> tickAt(t, wall));
        mbutton = dragp = false;
        assets.stopSounds();
        timer.stop();
    }

    void resumeGame() {
        if (clock == null || closed || !clock.suspended()) return;
        clock.resume(System.nanoTime());
        timer.start();
    }

    void tickAt(long simulated, long civil) {
        simulationMillis = simulated;
        civilMillis = civil;
        redraw(displayGraphics);
    }

    BufferedImage snapshot() {
        BufferedImage result = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
        Graphics g = result.getGraphics();
        g.drawImage(displayed, 0, 0, null);
        g.dispose();
        return result;
    }

    void close() {
        timer.stop();
        closed = true;
        mbutton = dragp = false;
        assets.close();
        offg.dispose();
        displayGraphics.dispose();
    }

    @Override public Image createImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(displayed, 0, 0, null);
    }

    public abstract void redraw(Graphics g);
    public void fr(Graphics g, Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    public void frr(Graphics g, Rectangle r) {
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }

    public void pr(Graphics g, Rectangle r) {
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    public void prr(Graphics g, Rectangle r) {
        g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }

    public void br(Graphics g, Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
        g.drawLine(r.x, r.y, r.x + r.width, r.y + r.height);
        g.drawLine(r.x, r.y + r.height, r.x + r.width, r.y);
    }

    Color blend(Color c, Color c2, float per) {
        int bn;
        int gn;
        float r = c.getRed();
        float g = c.getGreen();
        float b = c.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        if ((gn = (int)(g * per + (1.0f - per) * g2)) < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        if ((bn = (int)(b * per + (1.0f - per) * b2)) < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }

    public void fb(Graphics g) {
        g.setColor(Color.black);
    }

    public void fw(Graphics g) {
        g.setColor(Color.white);
    }

    public void fgr(Graphics g) {
        g.setColor(Color.gray);
    }

    public void fred(Graphics g) {
        g.setColor(Color.red);
    }

    public void fgrn(Graphics g) {
        g.setColor(Color.green);
    }

    public void fcyn(Graphics g) {
        g.setColor(Color.cyan);
    }

    public void fdkgr(Graphics g) {
        g.setColor(Color.darkGray);
    }

    public void fltgr(Graphics g) {
        g.setColor(Color.lightGray);
    }

    public void sp(String s) {
        System.out.println(s);
    }

}
