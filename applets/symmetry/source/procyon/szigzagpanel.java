import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class szigzagpanel extends ggg99panel
{
    int npts;
    lbuf lb;
    ctm2 ctm;
    leak lp;
    Image[] arrims;
    int lastmx;
    int lastmy;
    
    public szigzagpanel(final Applet app) {
        this.npts = 40;
        this.lb = new lbuf(this.npts);
        this.ctm = new ctm2();
        this.lp = new leak(150);
        this.arrims = new Image[8];
        this.addc(this.lp);
        for (int j = 0; j < 8; ++j) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        int mult = 1;
        if (super.mbutton) {
            mult = 2;
        }
        this.lb.newpt(super.mx, super.my);
        this.lb.shiftally((super.my > super.cby) ? (-this.lp.evalue * mult) : (this.lp.evalue * mult));
        final int[] x = this.lb.bx;
        final int[] y = this.lb.by;
        this.lb.setorigin(super.mx, super.my);
        g.setColor(Color.white);
        this.lb.transform();
        final int nj = 30;
        final int dw = super.cbw / (nj / 2);
        g.setColor(Color.gray);
        for (int j = -nj; j < nj; ++j) {
            final int off = dw * j;
            for (int i = 0; i < this.npts - 1; ++i) {
                g.drawLine(x[i] + off, y[i], x[i + 1] + off, y[i + 1]);
                g.drawLine(-x[i] + off, super.cbh - y[i], -x[i + 1] + off, super.cbh - y[i + 1]);
            }
        }
        for (int j = -nj; j < nj; ++j) {
            final int off = dw * j;
            g.drawImage(this.arrims[0], x[0] + off, y[0], this);
            g.drawImage(this.arrims[2], -x[0] + off - 9, super.cbh - y[0] - 16, this);
        }
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
        this.lastmx = super.mx;
        this.lastmy = super.my;
    }
}
