import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Replaces IdlePanel3's browser/Thread.stop lifecycle, retaining its math helpers. */
public class IdlePanel3 extends JPanel {
    Image im;
    Graphics offg;
    int cbw = 500, cbh = 250, cbx = 250, cby = 125;
    Rectangle cb = new Rectangle(0, 0, cbw, cbh);
    public int mx, my;
    public boolean mbutton;
    boolean dragp;
    private final BufferedImage frame = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
    private final Timer timer = new Timer(10, e -> step());
    private int scale = 1;
    private boolean initialized;

    public IdlePanel3() {
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            private void position(MouseEvent e) { mx = e.getX() / scale; my = e.getY() / scale; }
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow(); position(e); dragp = false; mbutton = true; step();
            }
            @Override public void mouseReleased(MouseEvent e) {
                position(e); dragp = false; mbutton = false; step();
            }
            @Override public void mouseMoved(MouseEvent e) {
                position(e); dragp = false; mbutton = false;
            }
            @Override public void mouseDragged(MouseEvent e) {
                position(e); dragp = true; mbutton = true;
            }
            @Override public void mouseExited(MouseEvent e) { if (my < 100) my = -100; }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { releasePointer(); }
        });
    }

    public void setScale(int scale) {
        if (scale < 1 || scale > 4) throw new IllegalArgumentException("Scale must be 1..4");
        this.scale = scale;
        revalidate();
    }
    @Override public Dimension getPreferredSize() { return new Dimension(cbw * scale, cbh * scale); }
    @Override public Image createImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }
    public void initialize() {
        if (initialized) return;
        im = createImage(cbw, cbh);
        offg = im.getGraphics();
        Graphics g = frame.createGraphics();
        try { doinits(g); } finally { g.dispose(); }
        initialized = true;
    }
    public void start() { initialize(); timer.start(); }
    public void stop() { timer.stop(); }
    public boolean runningp() { return timer.isRunning(); }
    public void releasePointer() { mbutton = false; dragp = false; }
    public void closeGraphics() { stop(); if (offg != null) offg.dispose(); }
    public void step() {
        if (!initialized) return;
        Graphics g = frame.createGraphics();
        try { redraw(g); } finally { g.dispose(); }
        repaint();
    }
    public void doinits(Graphics g) {}
    public void redraw(Graphics g) {}
    public BufferedImage snapshot() {
        BufferedImage copy = new BufferedImage(cbw, cbh, BufferedImage.TYPE_INT_RGB);
        Graphics g = copy.createGraphics();
        try { g.drawImage(frame, 0, 0, null); } finally { g.dispose(); }
        return copy;
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D target = (Graphics2D) g.create();
        try {
            target.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                   RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            target.drawImage(frame, 0, 0, cbw * scale, cbh * scale, null);
        } finally { target.dispose(); }
    }
    public double calcval1(long dt, long idur, int imotiontype) {
        double bot;
        double top;
        boolean tostartp = false;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = dt * dt;
                bot = idur * idur;
                tostartp = true;
                break;
            }
            case 3: {
                top = dt * dt;
                bot = idur * idur;
                break;
            }
            case 4: {
                dt = idur - dt;
                top = dt * dt * dt;
                bot = idur * idur * idur;
                tostartp = true;
                break;
            }
            case 5: {
                top = dt * dt * dt;
                bot = idur * idur * idur;
                break;
            }
            default: {
                top = dt;
                bot = idur;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }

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
