/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

class CoverPage
extends Page {
    Color bc;
    boolean helpp = false;
    Font f1 = new Font("System", 1, 12);
    Font f2 = new Font("System", 0, 12);
    int minrot;
    int rot;
    int drot = this.minrot = 3;
    long lastt;
    long tlen = 5000L;
    int hue;
    Color[] cols;
    long tb;
    long td;
    long tb0 = 100L;
    long td0 = 100L;
    Random ran = new Random();

    public void myr(Graphics g, int x, int y, int w, int h) {
        int d = 4;
        int n = h / d;
        int i = 0;
        while (i < n) {
            int v = (int)((float)i * 255.0f / (float)(n - 1));
            g.setColor(new Color(v, v, v));
            g.fillRect(x, y + i * d, w, d);
            ++i;
        }
    }

    public void dostr(Graphics g, int x, int y, int w, int h, String s1, String s2) {
        g.setFont(this.f1);
        g.setColor(Color.gray);
        this.myr(g, x - w, y + 8, w, h - 8);
        g.setColor(Color.lightGray);
        g.drawString(s1, x - g.getFontMetrics().stringWidth(s1), 17);
        g.setColor(Color.white);
        g.setFont(this.f2);
        g.drawString(s2, x - 1 - 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }

    public CoverPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void statdraw(Graphics g) {
        this.statdrawbut(g);
    }

    public void endhelp() {
        this.helpp = false;
        this.butstr = this.mp.ca.str("1.1");
        this.sp.repaint();
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
        if (this.drawbutstat(g)) {
            this.helpp = !this.helpp;
            this.butstr = this.helpp ? this.mp.ca.str("1.2") : this.mp.ca.str("1.1");
            this.sp.repaint();
        }
    }

    public void goingto() {
        this.butstr = this.mp.ca.str("1.1");
        this.lastt = System.currentTimeMillis();
        this.helpp = false;
    }

    public void blow(long t) {
        if (t - this.tb > this.tb0) {
            this.drot += 3;
            this.tb = t;
        }
        if (this.drot > 90) {
            this.drot = 90 + (int)(this.ran.nextFloat() * 10.0f);
        }
    }

    public void decay(long t) {
        if (t - this.td > this.td0) {
            --this.drot;
            this.td = t;
            this.tb = t;
        }
        if (this.drot < this.minrot) {
            this.drot = this.minrot;
        }
    }

    public void drawhelp(Graphics g) {
        int i = 5;
        int uw = 71;
        Rectangle[] rs = this.mp.menu.rs;
        int uh = (this.bds.height - 100) / 5;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.bds.width, this.bds.height);
        int y = 0;
        int x = uw / 5 + 4;
        i = 0;
        int h = uh;
        int w = 3;
        i = 1;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, this.mp.ca.str("8.1"), this.mp.ca.str("8.11"));
        this.dostr(g, rs[++i].x + rs[i].width, y, w, h += uh, this.mp.ca.str("8.2"), this.mp.ca.str("8.21"));
        this.dostr(g, rs[++i].x + rs[i].width, y, w, h += uh, this.mp.ca.str("8.3"), this.mp.ca.str("8.31"));
        this.dostr(g, rs[++i].x + rs[i].width, y, w, h += uh, this.mp.ca.str("8.4"), this.mp.ca.str("8.41"));
        this.dostr(g, rs[++i].x + rs[i].width, y, w, h += uh, this.mp.ca.str("8.5"), this.mp.ca.str("8.51"));
        g.setFont(this.f2);
        g.setColor(Color.red);
        int my = y + 48;
        g.drawString(this.mp.ca.str("8.6"), 8, this.bds.height - my - 30);
        g.setColor(Color.lightGray);
        g.drawString(this.mp.ca.str("8.7"), 16, this.bds.height - my - 15);
        g.drawString(this.mp.ca.str("8.8"), 16, this.bds.height - my);
        g.drawImage(this.mp.maeda2im, 8, this.bds.height - this.mp.maeda2imh - 8, this.mp);
    }

    public void redraw(Graphics g) {
        super.redraw(g);
        this.bds = this.mp.bounds();
        if (this.helpp) {
            if (this.mbutton) {
                this.endhelp();
                return;
            }
            this.drawhelp(g);
            return;
        }
        int cx = this.bds.width / 2;
        int cy = this.bds.height / 2;
        int rad = this.bds.height / 2;
        if (this.bc == null) {
            this.bc = this.blend(Color.cyan, Color.green, 0.5f);
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, this.bds.width, this.bds.height);
        long t = System.currentTimeMillis();
        if (this.mbutton) {
            this.blow(t);
        }
        this.rot -= this.drot;
        this.lastt = t;
        int j = 0;
        int dshift = 0;
        int myd = 10;
        int dr = 16;
        int r = rad;
        while (r >= 0) {
            this.hue = (int)(t % 100000L * 1000L / 100000L);
            Color c = Color.getHSBColor((float)this.hue / 1000.0f, 1.0f, 1.0f);
            ++this.hue;
            double rads = -Math.PI * (double)(this.rot + dshift) / 180.0;
            if (this.hue == 1000) {
                this.hue = 0;
            }
            g.setColor(Color.white);
            if (j < 5) {
                g.fillArc(cx - r, cy - r, r * 2, r * 2, this.rot + dshift, myd);
            }
            ++j;
            g.setColor(c);
            g.drawArc(cx - r, cy - r, r * 2, r * 2, this.rot + dshift + myd, 72 - myd);
            dshift += 72;
            dshift %= 360;
            r -= dr;
        }
        g.drawImage(this.mp.maedaim, 0, this.bds.height - this.mp.maedaimh + 2, this.mp);
        this.decay(t);
    }
}
