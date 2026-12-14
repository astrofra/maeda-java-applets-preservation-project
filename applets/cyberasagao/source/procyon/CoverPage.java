import java.awt.Rectangle;
import java.awt.image.ImageObserver;
import java.awt.Event;
import java.awt.Graphics;
import java.util.Random;
import java.awt.Font;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class CoverPage extends Page
{
    Color bc;
    boolean helpp;
    Font f1;
    Font f2;
    int minrot;
    int rot;
    int drot;
    long lastt;
    long tlen;
    int hue;
    Color[] cols;
    long tb;
    long td;
    long tb0;
    long td0;
    Random ran;
    
    public void myr(final Graphics g, final int x, final int y, final int w, final int h) {
        final int d = 4;
        for (int n = h / d, i = 0; i < n; ++i) {
            final int v = (int)(i * 255.0f / (n - 1));
            g.setColor(new Color(v, v, v));
            g.fillRect(x, y + i * d, w, d);
        }
    }
    
    public void dostr(final Graphics g, final int x, final int y, final int w, final int h, final String s1, final String s2) {
        g.setFont(this.f1);
        g.setColor(Color.gray);
        this.myr(g, x - w, y + 8, w, h - 8);
        g.setColor(Color.lightGray);
        g.drawString(s1, x - g.getFontMetrics().stringWidth(s1), 17);
        g.setColor(Color.white);
        g.setFont(this.f2);
        g.drawString(s2, x - 1 - 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }
    
    public CoverPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.helpp = false;
        this.f1 = new Font("System", 1, 12);
        this.f2 = new Font("System", 0, 12);
        this.minrot = 3;
        this.drot = this.minrot;
        this.tlen = 5000L;
        this.tb0 = 100L;
        this.td0 = 100L;
        this.ran = new Random();
    }
    
    public void statdraw(final Graphics g) {
        this.statdrawbut(g);
    }
    
    public void endhelp() {
        this.helpp = false;
        super.butstr = super.mp.ca.str("1.1");
        super.sp.repaint();
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
        if (this.drawbutstat(g)) {
            this.helpp = !this.helpp;
            if (this.helpp) {
                super.butstr = super.mp.ca.str("1.2");
            }
            else {
                super.butstr = super.mp.ca.str("1.1");
            }
            super.sp.repaint();
        }
    }
    
    public void goingto() {
        super.butstr = super.mp.ca.str("1.1");
        this.lastt = System.currentTimeMillis();
        this.helpp = false;
    }
    
    public void blow(final long t) {
        if (t - this.tb > this.tb0) {
            this.drot += 3;
            this.tb = t;
        }
        if (this.drot > 90) {
            this.drot = 90 + (int)(this.ran.nextFloat() * 10.0f);
        }
    }
    
    public void decay(final long t) {
        if (t - this.td > this.td0) {
            --this.drot;
            this.td = t;
            this.tb = t;
        }
        if (this.drot < this.minrot) {
            this.drot = this.minrot;
        }
    }
    
    public void drawhelp(final Graphics g) {
        int i = 5;
        final int uw = 71;
        final Rectangle[] rs = super.mp.menu.rs;
        final int uh = (super.bds.height - 100) / 5;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.bds.width, super.bds.height);
        final int y = 0;
        final int x = uw / 5 + 4;
        i = 0;
        int h = uh;
        final int w = 3;
        i = 1;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, super.mp.ca.str("8.1"), super.mp.ca.str("8.11"));
        ++i;
        h += uh;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, super.mp.ca.str("8.2"), super.mp.ca.str("8.21"));
        ++i;
        h += uh;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, super.mp.ca.str("8.3"), super.mp.ca.str("8.31"));
        ++i;
        h += uh;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, super.mp.ca.str("8.4"), super.mp.ca.str("8.41"));
        ++i;
        h += uh;
        this.dostr(g, rs[i].x + rs[i].width, y, w, h, super.mp.ca.str("8.5"), super.mp.ca.str("8.51"));
        g.setFont(this.f2);
        g.setColor(Color.red);
        final int my = y + 48;
        g.drawString(super.mp.ca.str("8.6"), 8, super.bds.height - my - 30);
        g.setColor(Color.lightGray);
        g.drawString(super.mp.ca.str("8.7"), 16, super.bds.height - my - 15);
        g.drawString(super.mp.ca.str("8.8"), 16, super.bds.height - my);
        g.drawImage(super.mp.maeda2im, 8, super.bds.height - super.mp.maeda2imh - 8, super.mp);
    }
    
    public void redraw(final Graphics g) {
        super.redraw(g);
        super.bds = super.mp.bounds();
        if (!this.helpp) {
            final int cx = super.bds.width / 2;
            final int cy = super.bds.height / 2;
            final int rad = super.bds.height / 2;
            if (this.bc == null) {
                this.bc = this.blend(Color.cyan, Color.green, 0.5f);
            }
            g.setColor(Color.black);
            g.fillRect(0, 0, super.bds.width, super.bds.height);
            final long t = System.currentTimeMillis();
            if (super.mbutton) {
                this.blow(t);
            }
            this.rot -= this.drot;
            this.lastt = t;
            int j = 0;
            int dshift = 0;
            final int myd = 10;
            for (int dr = 16, r = rad; r >= 0; r -= dr) {
                this.hue = (int)(t % 100000L * 1000L / 100000L);
                final Color c = Color.getHSBColor(this.hue / 1000.0f, 1.0f, 1.0f);
                ++this.hue;
                final double rads = -3.141592653589793 * (this.rot + dshift) / 180.0;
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
            }
            g.drawImage(super.mp.maedaim, 0, super.bds.height - super.mp.maedaimh + 2, super.mp);
            this.decay(t);
            return;
        }
        if (super.mbutton) {
            this.endhelp();
            return;
        }
        this.drawhelp(g);
    }
}
