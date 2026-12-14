/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;

public class sorienterpanel
extends ggg99panel {
    int npts = 150;
    lbuf lb = new lbuf(this.npts);
    ctm2 ctm = new ctm2();
    shtl sh = new shtl(3, 3000, 0);
    float curang = 0.0f;
    int lastmx;
    int lastmy;
    float lastang;
    float targang = 0.0f;

    public sorienterpanel(Applet app) {
        this.lb.setctm(this.ctm.gctm);
        this.addc(this.sh);
    }

    public synchronized void redraw(Graphics gv) {
        float theang;
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        this.lb.newpt(this.mx, this.my);
        int[] xs = this.lb.xs;
        int[] ys = this.lb.ys;
        int dx = xs[1] - xs[0];
        int dy = ys[1] - ys[0];
        int ang1 = this.ctm.r2d(Math.atan2(dx, dy));
        ang1 = this.ctm.r2d(this.lastang);
        dx = this.lastmx - this.mx;
        dy = this.lastmy - this.my;
        if (Math.abs(dx) > 4 && Math.abs(dy) > 4) {
            int ang2 = this.ctm.r2d(Math.atan2(dx, dy));
            this.sh.goval(ang2);
        }
        this.sh.sp(String.valueOf(this.sh.evalue));
        this.lastang = theang = (float)this.ctm.d2r(this.sh.evalue % 360);
        this.ctm.push();
        this.ctm.rotaterad(theang);
        xs = this.lb.bx;
        ys = this.lb.by;
        this.lb.setctm(this.ctm.gctm);
        this.lb.setorigin(this.mx, this.my);
        this.lb.transform();
        int i = 0;
        while (i < this.npts - 1) {
            g.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            ++i;
        }
        this.ctm.pop();
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
        this.lastmx = this.mx;
        this.lastmy = this.my;
    }
}

