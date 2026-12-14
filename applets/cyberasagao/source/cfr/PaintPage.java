/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Rectangle;

class PaintPage
extends Page {
    boolean del1p = false;
    boolean delallp = false;
    boolean addptsp = false;
    short[] xs = new short[256];
    short[] ys = new short[256];
    int npts;

    public void deleteone() {
        if (this.mp.gar.pnt.nstrokes > 0) {
            this.del1p = true;
        }
    }

    public void deleteinfo() {
        if (this.mp.gar.pnt.nstrokes == 0) {
            return;
        }
        this.delallp = true;
    }

    public void calccols() {
        int j = 0;
        this.cols[j++] = Color.red;
        this.cols[j++] = Color.orange;
        this.cols[j++] = Color.pink;
        this.cols[j++] = Color.yellow;
        this.cols[j++] = Color.cyan;
        this.cols[j++] = Color.blue;
        this.cols[j++] = Color.green;
        int i = j;
        while (i < this.cols.length) {
            this.cols[i] = this.blend(Color.darkGray, Color.white, (float)(i - j) / (float)(this.cols.length - 1 - j));
            ++i;
        }
        this.statcol = Color.white;
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }

    public PaintPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void goingto() {
        Graphics g = this.mp.im2.getGraphics();
        this.calccols();
        g.setColor(Color.black);
        Rectangle bds = this.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this.mp.gar.drawLeaves(g);
        this.mp.rendermsg();
        this.mp.gar.drawAsagaos(g);
        this.mp.rendermsg();
        this.mp.gar.renderpaint(g);
        this.mp.unpause();
    }

    public void addpt(int x, int y) {
        if (this.xs.length <= this.npts) {
            this.mp.gar.pnt.addstroke(this.xs, this.ys, this.npts, this.statcol);
            this.npts = 0;
        }
        if (this.npts > 0 && this.xs[this.npts - 1] == x && this.ys[this.npts - 1] == y) {
            return;
        }
        this.xs[this.npts] = (short)x;
        this.ys[this.npts++] = (short)y;
    }

    public void drawpt(Graphics g) {
        if (this.npts > 1) {
            g.drawLine(this.xs[this.npts - 1], this.ys[this.npts - 1], this.xs[this.npts - 2], this.ys[this.npts - 2]);
            return;
        }
        g.drawLine(this.xs[this.npts - 1], this.ys[this.npts - 1], this.xs[this.npts - 1], this.ys[this.npts - 1]);
    }

    public void mousedown(int x, int y) {
        this.addptsp = true;
        this.npts = 0;
    }

    public void mouseup(int x, int y) {
        this.addptsp = false;
        if (this.npts > 0) {
            this.mp.gar.pnt.addstroke(this.xs, this.ys, this.npts, this.statcol);
        }
        this.npts = 0;
    }

    public void drawpen(Graphics g, int x, int y) {
        g.setColor(this.statcol);
        g.drawLine(x, y, x + 2, y - 2);
        x += 2;
        y -= 2;
        if (!this.mbutton) {
            g.drawLine(x, y, x, y - 4);
            g.drawLine(x, y, x + 4, y);
            g.drawLine(x, y - 4, x + 4, y);
            g.setColor(Color.lightGray);
            g.drawLine(x + 4, y, x + 16, y - 12);
            g.drawLine(x, y - 4, x + 12, y - 16);
            return;
        }
        g.setColor(Color.lightGray);
        g.drawLine(x, y, x + 10, y - 10);
    }

    public void redraw(Graphics g) {
        Color c;
        if (this.del1p) {
            c = this.statcol;
            this.mp.gar.pnt.delete1();
            this.goingto();
            this.statcol = c;
            this.del1p = false;
        } else if (this.delallp) {
            this.delallp = false;
            this.mp.gar.pnt.deleteall();
            c = this.statcol;
            this.goingto();
            this.statcol = c;
        }
        super.redraw(g);
        this.bds = this.mp.bounds();
        if (this.addptsp) {
            Graphics g2 = this.mp.im2.getGraphics();
            this.addpt(this.mx, this.my);
            g2.setColor(this.statcol);
            this.drawpt(g2);
        }
        g.drawImage(this.mp.im2, 0, 0, this.mp);
        this.drawpen(g, this.mx + 1, this.my - 1);
    }
}
