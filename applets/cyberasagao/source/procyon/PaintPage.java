import java.awt.image.ImageObserver;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Event;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class PaintPage extends Page
{
    boolean del1p;
    boolean delallp;
    boolean addptsp;
    short[] xs;
    short[] ys;
    int npts;
    
    public void deleteone() {
        if (super.mp.gar.pnt.nstrokes > 0) {
            this.del1p = true;
        }
    }
    
    public void deleteinfo() {
        if (super.mp.gar.pnt.nstrokes == 0) {
            return;
        }
        this.delallp = true;
    }
    
    public void calccols() {
        int j = 0;
        super.cols[j++] = Color.red;
        super.cols[j++] = Color.orange;
        super.cols[j++] = Color.pink;
        super.cols[j++] = Color.yellow;
        super.cols[j++] = Color.cyan;
        super.cols[j++] = Color.blue;
        super.cols[j++] = Color.green;
        for (int i = j; i < super.cols.length; ++i) {
            super.cols[i] = this.blend(Color.darkGray, Color.white, (i - j) / (float)(super.cols.length - 1 - j));
        }
        super.statcol = Color.white;
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }
    
    public PaintPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.del1p = false;
        this.delallp = false;
        this.addptsp = false;
        this.xs = new short[256];
        this.ys = new short[256];
    }
    
    public void goingto() {
        final Graphics g = super.mp.im2.getGraphics();
        this.calccols();
        g.setColor(Color.black);
        final Rectangle bds = super.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        super.mp.gar.drawLeaves(g);
        super.mp.rendermsg();
        super.mp.gar.drawAsagaos(g);
        super.mp.rendermsg();
        super.mp.gar.renderpaint(g);
        super.mp.unpause();
    }
    
    public void addpt(final int x, final int y) {
        if (this.xs.length <= this.npts) {
            super.mp.gar.pnt.addstroke(this.xs, this.ys, this.npts, super.statcol);
            this.npts = 0;
        }
        if (this.npts > 0 && this.xs[this.npts - 1] == x && this.ys[this.npts - 1] == y) {
            return;
        }
        this.xs[this.npts] = (short)x;
        this.ys[this.npts++] = (short)y;
    }
    
    public void drawpt(final Graphics g) {
        if (this.npts > 1) {
            g.drawLine(this.xs[this.npts - 1], this.ys[this.npts - 1], this.xs[this.npts - 2], this.ys[this.npts - 2]);
            return;
        }
        g.drawLine(this.xs[this.npts - 1], this.ys[this.npts - 1], this.xs[this.npts - 1], this.ys[this.npts - 1]);
    }
    
    public void mousedown(final int x, final int y) {
        this.addptsp = true;
        this.npts = 0;
    }
    
    public void mouseup(final int x, final int y) {
        this.addptsp = false;
        if (this.npts > 0) {
            super.mp.gar.pnt.addstroke(this.xs, this.ys, this.npts, super.statcol);
        }
        this.npts = 0;
    }
    
    public void drawpen(final Graphics g, int x, int y) {
        g.setColor(super.statcol);
        g.drawLine(x, y, x + 2, y - 2);
        x += 2;
        y -= 2;
        if (!super.mbutton) {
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
    
    public void redraw(final Graphics g) {
        if (this.del1p) {
            final Color c = super.statcol;
            super.mp.gar.pnt.delete1();
            this.goingto();
            super.statcol = c;
            this.del1p = false;
        }
        else if (this.delallp) {
            this.delallp = false;
            super.mp.gar.pnt.deleteall();
            final Color c = super.statcol;
            this.goingto();
            super.statcol = c;
        }
        super.redraw(g);
        super.bds = super.mp.bounds();
        if (this.addptsp) {
            final Graphics g2 = super.mp.im2.getGraphics();
            this.addpt(super.mx, super.my);
            g2.setColor(super.statcol);
            this.drawpt(g2);
        }
        g.drawImage(super.mp.im2, 0, 0, super.mp);
        this.drawpen(g, super.mx + 1, super.my - 1);
    }
}
