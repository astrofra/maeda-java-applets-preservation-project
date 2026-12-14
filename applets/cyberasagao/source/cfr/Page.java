/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;

class Page {
    StatusPanel sp;
    MainPanel mp;
    public Rectangle bds;
    int mx;
    int my;
    boolean mbutton;
    public String name;
    public String doc;
    public Color statcol = Color.green;
    Rectangle statr;
    public Color[] cols;
    Rectangle butr;
    String butstr = "";
    Font butf = new Font("System", 0, 12);
    int mx2;
    int my2;
    boolean mbutton2;
    Rectangle bds2;
    boolean colsetp = false;
    boolean butp = false;

    public boolean hastfs() {
        return false;
    }

    public void deleteinfo() {
    }

    public void deleteone() {
    }

    public void leavingfromcrucial() {
    }

    public Color blend(Color c, Color c2, float per) {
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

    public Page(MainPanel m, StatusPanel s, String n, String d) {
        this.sp = s;
        this.name = n;
        this.doc = d;
        this.mp = m;
        this.bds = m.bounds();
        this.cols = new Color[11];
    }

    public void goingto() {
    }

    public void leavingfrom() {
    }

    public void mousedown(int x, int y) {
    }

    public void mouseup(int x, int y) {
    }

    public void statdrawcol(Graphics g) {
        if (this.statr == null) {
            if (this.bds2 == null) {
                this.bds2 = this.sp.bounds();
            }
            if (this.bds2 != null) {
                this.statr = new Rectangle(this.bds2.width - 24, (this.bds2.height - 16) / 2, 16, 16);
            }
        }
        if (this.statr != null) {
            g.setColor(this.statcol);
            g.fillRect(this.statr.x, this.statr.y, this.statr.width, this.statr.height);
            g.setColor(Color.darkGray);
            g.drawRect(this.statr.x, this.statr.y, this.statr.width - 1, this.statr.height - 1);
            g.drawString(this.mp.ca.str("0.1"), this.statr.x - 4 - g.getFontMetrics().stringWidth("Color:"), 17);
        }
    }

    public void statdrawbut(Graphics g) {
        if (this.butr == null) {
            if (this.bds2 == null) {
                this.bds2 = this.sp.bounds();
            }
            if (this.bds2 != null) {
                this.butr = new Rectangle(this.sp.divx + 16, (this.bds2.height - 20) / 2, this.bds2.width - this.sp.divx - 32, 19);
            }
        }
        if (this.butr != null) {
            g.setColor(Color.gray);
            g.fillRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
            g.setColor(Color.darkGray);
            g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
            g.setColor(Color.white);
            g.setFont(this.butf);
            g.drawString(this.butstr, this.butr.x + this.butr.width / 2 - g.getFontMetrics().stringWidth(this.butstr) / 2, 16);
        }
    }

    public void statdraw(Graphics g) {
        this.statdrawcol(g);
    }

    public void myHandleEvent(Event ev) {
        switch (ev.id) {
            case 501: 
            case 502: 
            case 506: {
                this.drawstat(ev, this.sp.getGraphics());
                return;
            }
        }
    }

    public void redraw(Graphics g) {
        this.mx = this.mp.mx;
        this.my = this.mp.my;
        this.mbutton = this.mp.mbutton;
    }

    public void redrawrough(Graphics g) {
        this.redraw(g);
    }

    public void calccols() {
        int i = 0;
        while (i < this.cols.length) {
            this.cols[i] = this.blend(Color.green, Color.black, (float)i / (float)(this.cols.length - 1));
            ++i;
        }
    }

    public void drawcolstat(Graphics g) {
        int ch = this.bds2.height - 1;
        int cx = this.sp.divx;
        int cy = 0;
        int div = 8;
        int x = 2;
        if (!this.mbutton2) {
            this.sp.redraw(g);
            this.colsetp = false;
        }
        if (this.colsetp || this.mbutton2 && this.statr.inside(this.mx2, this.my2)) {
            this.colsetp = true;
            g.setColor(Color.white);
            x = cx;
            int i = 0;
            while (i < this.cols.length) {
                Rectangle r = new Rectangle(x, cy, div, ch);
                g.setColor(this.cols[i]);
                g.fillRect(x, cy, div, ch);
                if (r.inside(this.mx2, this.my2)) {
                    this.statcol = this.cols[i];
                    g.setColor(Color.white);
                    g.drawRect(x, cy, div - 1, ch - 1);
                }
                x += div;
                ++i;
            }
            g.setColor(this.statcol);
            g.fillRect(this.statr.x + 1, this.statr.y + 1, this.statr.width - 2, this.statr.height - 2);
        }
    }

    public boolean drawbutstat(Graphics g) {
        if (this.mbutton2 && this.butr.inside(this.mx2, this.my2)) {
            g.setColor(Color.lightGray);
            this.butp = true;
            g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
        }
        if (!this.mbutton2 && this.butp) {
            g.setColor(Color.darkGray);
            this.butp = false;
            g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
            return true;
        }
        return false;
    }

    public void drawstat(Event ev, Graphics g) {
        this.mx2 = ev.x;
        this.my2 = ev.y;
        this.bds2 = this.sp.bounds();
        this.mbutton2 = ev.id == 501 || ev.id == 506;
    }
}
