import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class sorienterpanel extends ggg99panel
{
    int npts;
    lbuf lb;
    ctm2 ctm;
    shtl sh;
    float curang;
    int lastmx;
    int lastmy;
    float lastang;
    float targang;
    
    public sorienterpanel(final Applet app) {
        this.npts = 150;
        this.lb = new lbuf(this.npts);
        this.ctm = new ctm2();
        this.sh = new shtl(3, 3000, 0);
        this.curang = 0.0f;
        this.targang = 0.0f;
        this.lb.setctm(this.ctm.gctm);
        this.addc(this.sh);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        this.lb.newpt(super.mx, super.my);
        int[] xs = this.lb.xs;
        int[] ys = this.lb.ys;
        int dx = xs[1] - xs[0];
        int dy = ys[1] - ys[0];
        int ang1 = this.ctm.r2d(Math.atan2(dx, dy));
        ang1 = this.ctm.r2d(this.lastang);
        dx = this.lastmx - super.mx;
        dy = this.lastmy - super.my;
        if (Math.abs(dx) > 4 && Math.abs(dy) > 4) {
            final int ang2 = this.ctm.r2d(Math.atan2(dx, dy));
            this.sh.goval(ang2);
        }
        this.sh.sp(String.valueOf(this.sh.evalue));
        final float theang = (float)this.ctm.d2r((float)(this.sh.evalue % 360));
        this.lastang = theang;
        this.ctm.push();
        this.ctm.rotaterad(theang);
        xs = this.lb.bx;
        ys = this.lb.by;
        this.lb.setctm(this.ctm.gctm);
        this.lb.setorigin(super.mx, super.my);
        this.lb.transform();
        for (int i = 0; i < this.npts - 1; ++i) {
            g.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
        }
        this.ctm.pop();
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
        this.lastmx = super.mx;
        this.lastmy = super.my;
    }
}
