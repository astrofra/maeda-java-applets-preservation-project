/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class szigzagpanel
extends ggg99panel {
    int npts = 40;
    lbuf lb = new lbuf(this.npts);
    ctm2 ctm = new ctm2();
    leak lp = new leak(150);
    Image[] arrims = new Image[8];
    int lastmx;
    int lastmy;

    public szigzagpanel(Applet app) {
        this.addc(this.lp);
        int j = 0;
        while (j < 8) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
            ++j;
        }
    }

    public synchronized void redraw(Graphics gv) {
        int off;
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        int mult = 1;
        if (this.mbutton) {
            mult = 2;
        }
        this.lb.newpt(this.mx, this.my);
        this.lb.shiftally(this.my > this.cby ? -this.lp.evalue * mult : this.lp.evalue * mult);
        int[] x = this.lb.bx;
        int[] y = this.lb.by;
        this.lb.setorigin(this.mx, this.my);
        g.setColor(Color.white);
        this.lb.transform();
        int nj = 30;
        int dw = this.cbw / (nj / 2);
        g.setColor(Color.gray);
        int j = -nj;
        while (j < nj) {
            off = dw * j;
            int i = 0;
            while (i < this.npts - 1) {
                g.drawLine(x[i] + off, y[i], x[i + 1] + off, y[i + 1]);
                g.drawLine(-x[i] + off, this.cbh - y[i], -x[i + 1] + off, this.cbh - y[i + 1]);
                ++i;
            }
            ++j;
        }
        j = -nj;
        while (j < nj) {
            off = dw * j;
            g.drawImage(this.arrims[0], x[0] + off, y[0], this);
            g.drawImage(this.arrims[2], -x[0] + off - 9, this.cbh - y[0] - 16, this);
            ++j;
        }
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
        this.lastmx = this.mx;
        this.lastmy = this.my;
    }
}

