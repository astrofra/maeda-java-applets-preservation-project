/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.Rectangle;

public class IdlePanel5
extends Panel
implements Runnable {
    Thread engine;
    boolean macp = false;
    boolean dragp = false;
    public long sleep = 10L;
    boolean pausep = false;
    boolean disableidlep = false;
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
    public boolean mbutton = false;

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

    public IdlePanel5(Applet a) {
        this.app = a;
        this.ai = new twod();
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
        if (this.engine == null) {
            return false;
        }
        return !this.pausep;
    }

    public void start() {
        this.engine = new Thread(this);
        this.engine.start();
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
        Graphics g = this.getGraphics();
        if (g != null && !this.disableidlep) {
            this.redraw(g);
        }
    }

    public void run() {
        while (true) {
            this.step();
            try {
                Thread.sleep(this.sleep);
                continue;
            }
            catch (InterruptedException interruptedException) {
                this.stop();
                continue;
            }
            break;
        }
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        long curt = System.currentTimeMillis();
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

    public void doinits(Graphics g) {
    }

    public void paint(Graphics g) {
        this.buildgraphicsandgo(g);
    }

    public void buildgraphicsandgo(Graphics g) {
        Rectangle r = this.bounds();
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

    public boolean handleEvent(Event e) {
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
                if (this.my >= 100) break;
                this.my = -100;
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

    public void rendervec(Graphics g, int[] p) {
        int j = 0;
        boolean done = false;
        while (!done) {
            int cmd = p[j++];
            switch (cmd) {
                case 0: {
                    this.ai.moveto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 1: {
                    this.ai.lineto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 2: {
                    this.ai.curveto(p[j], p[j + 1], p[j + 2], p[j + 3], p[j + 4], p[j + 5]);
                    j += 6;
                    break;
                }
                case 3: {
                    g.setColor(new Color(p[j], p[j], p[j]));
                    done = true;
                    break;
                }
                case 8: {
                    this.ai.fill(g);
                    break;
                }
                case 9: {
                    this.ai.stroke(g);
                    break;
                }
                case 10: {
                    this.ai.fill(g);
                    done = true;
                    break;
                }
                case 11: {
                    this.ai.stroke(g);
                    done = true;
                    break;
                }
            }
        }
    }

    public void render2(Graphics g, int[][] v) {
        int i = 0;
        this.ai.push();
        while (true) {
            int n = ++i;
            ++i;
            int[] p = v[n];
            if (p[0] == -1) break;
            this.rendervec(g, p);
        }
        this.ai.pop();
    }

    public void comvec(int[] p, int[] xy) {
        int j = 0;
        long xc = 0L;
        long yc = 0L;
        long n = 0L;
        long nt = 0L;
        boolean done = false;
        while (!done) {
            int cmd = p[j++];
            switch (cmd) {
                case 0: {
                    xc += ++n * (long)p[j];
                    yc += n * (long)p[j + 1];
                    j += 2;
                    break;
                }
                case 1: {
                    xc += ++n * (long)p[j];
                    yc += n * (long)p[j + 1];
                    j += 2;
                    break;
                }
                case 2: {
                    xc += ++n * (long)p[j];
                    yc += n * (long)p[j + 1];
                    xc += ++n * (long)p[j + 2];
                    yc += n * (long)p[j + 3];
                    xc += ++n * (long)p[j + 4];
                    yc += n * (long)p[j + 5];
                    j += 6;
                    break;
                }
                case 10: {
                    done = true;
                    break;
                }
                case 11: {
                    done = true;
                    break;
                }
            }
        }
        j = 0;
        while ((long)j < n) {
            nt += (long)(j + 1);
            ++j;
        }
        xy[0] = (int)(xc /= nt);
        xy[1] = (int)(yc /= nt);
    }

    public void comvec2(int[][] v, int[] xy) {
        int i = 0;
        this.ai.push();
        while (true) {
            int n = ++i;
            ++i;
            int[] p = v[n];
            if (p[0] == -1) break;
            this.comvec(p, xy);
        }
        this.ai.pop();
    }
}
