import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Image;
import java.applet.Applet;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class IdlePanel5 extends Panel implements Runnable
{
    Thread engine;
    boolean macp;
    boolean dragp;
    public long sleep;
    boolean pausep;
    boolean disableidlep;
    Applet app;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    twod ai;
    Image im;
    Graphics offg;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    Rectangle cb;
    public int mx;
    public int my;
    public boolean mbutton;
    
    public double calcval1(long dt, final long idur, final int imotiontype) {
        boolean tostartp = false;
        double top = 0.0;
        double bot = 0.0;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                tostartp = true;
                break;
            }
            case 3: {
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                break;
            }
            case 4: {
                dt = idur - dt;
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                tostartp = true;
                break;
            }
            case 5: {
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                break;
            }
            default: {
                top = (double)dt;
                bot = (double)idur;
                break;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }
    
    public IdlePanel5(final Applet a) {
        this.macp = false;
        this.dragp = false;
        this.sleep = 10L;
        this.pausep = false;
        this.disableidlep = false;
        this.mbutton = false;
        this.app = a;
        this.ai = new twod();
    }
    
    public void fr(final Graphics g, final Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
    }
    
    public void frr(final Graphics g, final Rectangle r) {
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }
    
    public void pr(final Graphics g, final Rectangle r) {
        g.fillRect(r.x, r.y, r.width, r.height);
    }
    
    public void prr(final Graphics g, final Rectangle r) {
        g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }
    
    public void br(final Graphics g, final Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
        g.drawLine(r.x, r.y, r.x + r.width, r.y + r.height);
        g.drawLine(r.x, r.y + r.height, r.x + r.width, r.y);
    }
    
    Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public void fb(final Graphics g) {
        g.setColor(Color.black);
    }
    
    public void fw(final Graphics g) {
        g.setColor(Color.white);
    }
    
    public void fgr(final Graphics g) {
        g.setColor(Color.gray);
    }
    
    public void fred(final Graphics g) {
        g.setColor(Color.red);
    }
    
    public void fgrn(final Graphics g) {
        g.setColor(Color.green);
    }
    
    public void fcyn(final Graphics g) {
        g.setColor(Color.cyan);
    }
    
    public void fdkgr(final Graphics g) {
        g.setColor(Color.darkGray);
    }
    
    public void fltgr(final Graphics g) {
        g.setColor(Color.lightGray);
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public boolean pausedp() {
        return this.pausep;
    }
    
    public void prpause() {
    }
    
    public synchronized void pause() {
        this.disableidlep = true;
        this.prpause();
    }
    
    public synchronized void unpause() {
        this.disableidlep = false;
        this.prpause();
    }
    
    public boolean runningp() {
        return this.engine != null && !this.pausep;
    }
    
    public void start() {
        (this.engine = new Thread(this)).start();
        this.engine.setPriority(1);
        this.repaint();
    }
    
    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            System.out.println("**stopping thread");
            this.engine.stop();
            this.engine = null;
            System.out.println(this.engine);
        }
    }
    
    public synchronized void step() {
        final Graphics g = this.getGraphics();
        if (g != null && !this.disableidlep) {
            this.redraw(g);
        }
    }
    
    public void run() {
        while (true) {
            this.step();
            try {
                Thread.sleep(this.sleep);
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        final long curt = System.currentTimeMillis();
        g.setColor(Color.white);
        g.drawString("" + curt, 5, 17);
        gv.drawImage(this.im, 0, 0, this);
    }
    
    public void suspend() {
        System.out.println("**suspend request");
        this.pause();
    }
    
    public void resume() {
        System.out.println("**resume request " + this.pausep);
        this.unpause();
    }
    
    public void hide() {
        this.suspend();
        super.hide();
    }
    
    public void show() {
        this.resume();
        super.show();
    }
    
    public void doinits(final Graphics g) {
    }
    
    public void paint(final Graphics g) {
        this.buildgraphicsandgo(g);
    }
    
    public void buildgraphicsandgo(final Graphics g) {
        final Rectangle r = this.bounds();
        if (this.im == null && r.width > 1) {
            this.cbw = r.width;
            this.cbh = r.height;
            this.cbx = this.cbw / 2;
            this.cby = this.cbh / 2;
            this.cb = new Rectangle(0, 0, this.cbw, this.cbh);
            g.setColor(Color.gray);
            g.fillRect(0, 0, this.cbw, this.cbh);
            g.setColor(Color.darkGray);
            g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
            g.setColor(Color.black);
            g.drawString("Loading applet ...", 5, 17);
            this.doinits(g);
            System.out.println("Buffer: " + this.cbw + " x " + this.cbh);
            this.im = this.createImage(this.cbw, this.cbh);
            this.offg = this.im.getGraphics();
            this.start();
        }
    }
    
    public boolean handleEvent(final Event e) {
        switch (e.id) {
            case 501: {
                this.dragp = false;
                this.mbutton = true;
                this.mx = e.x;
                this.my = e.y;
                this.step();
                break;
            }
            case 506: {
                this.dragp = true;
                this.mbutton = true;
                this.mx = e.x;
                this.my = e.y;
                break;
            }
            case 505: {
                if (this.my < 100) {
                    this.my = -100;
                    break;
                }
                break;
            }
            case 502: {
                this.dragp = false;
                this.mbutton = false;
                this.mx = e.x;
                this.my = e.y;
                this.step();
                break;
            }
            case 503: {
                this.dragp = false;
                this.mbutton = false;
                this.mx = e.x;
                this.my = e.y;
                break;
            }
        }
        return super.handleEvent(e);
    }
    
    public void rendervec(final Graphics g, final int[] p) {
        int j = 0;
        boolean done = false;
        while (!done) {
            final int cmd = p[j++];
            switch (cmd) {
                default: {
                    continue;
                }
                case 0: {
                    this.ai.moveto((float)p[j], (float)p[j + 1]);
                    j += 2;
                    continue;
                }
                case 1: {
                    this.ai.lineto((float)p[j], (float)p[j + 1]);
                    j += 2;
                    continue;
                }
                case 2: {
                    this.ai.curveto((float)p[j], (float)p[j + 1], (float)p[j + 2], (float)p[j + 3], (float)p[j + 4], (float)p[j + 5]);
                    j += 6;
                    continue;
                }
                case 3: {
                    g.setColor(new Color(p[j], p[j], p[j]));
                    done = true;
                    continue;
                }
                case 8: {
                    this.ai.fill(g);
                    continue;
                }
                case 9: {
                    this.ai.stroke(g);
                    continue;
                }
                case 10: {
                    this.ai.fill(g);
                    done = true;
                    continue;
                }
                case 11: {
                    this.ai.stroke(g);
                    done = true;
                    continue;
                }
            }
        }
    }
    
    public void render2(final Graphics g, final int[][] v) {
        int i = 0;
        ++i;
        this.ai.push();
        while (true) {
            final int[] p = v[i++];
            if (p[0] == -1) {
                break;
            }
            this.rendervec(g, p);
        }
        this.ai.pop();
    }
    
    public void comvec(final int[] p, final int[] xy) {
        int j = 0;
        long xc = 0L;
        long yc = 0L;
        long n = 0L;
        long nt = 0L;
        boolean done = false;
        while (!done) {
            final int cmd = p[j++];
            switch (cmd) {
                default: {
                    continue;
                }
                case 0: {
                    ++n;
                    xc += n * p[j];
                    yc += n * p[j + 1];
                    j += 2;
                    continue;
                }
                case 1: {
                    ++n;
                    xc += n * p[j];
                    yc += n * p[j + 1];
                    j += 2;
                    continue;
                }
                case 2: {
                    ++n;
                    xc += n * p[j];
                    yc += n * p[j + 1];
                    ++n;
                    xc += n * p[j + 2];
                    yc += n * p[j + 3];
                    ++n;
                    xc += n * p[j + 4];
                    yc += n * p[j + 5];
                    j += 6;
                    continue;
                }
                case 10: {
                    done = true;
                    continue;
                }
                case 11: {
                    done = true;
                    continue;
                }
            }
        }
        for (j = 0; j < n; ++j) {
            nt += j + 1;
        }
        xc /= nt;
        yc /= nt;
        xy[0] = (int)xc;
        xy[1] = (int)yc;
    }
    
    public void comvec2(final int[][] v, final int[] xy) {
        int i = 0;
        ++i;
        this.ai.push();
        while (true) {
            final int[] p = v[i++];
            if (p[0] == -1) {
                break;
            }
            this.comvec(p, xy);
        }
        this.ai.pop();
    }
}
