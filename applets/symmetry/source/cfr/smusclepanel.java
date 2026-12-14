/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class smusclepanel
extends ggg99panel {
    shtl sh1 = new shtl(0, 2500, 0);
    shtl sh2 = new shtl(0, 2500, 0);
    shtl2 sh = new shtl2(3, 2500, 0, 0);
    bufr mbx = new bufr(16);
    bufr mby;
    lbuf lb;
    Image arrim;
    int npts = 100;
    int lastmx;
    int lastmy;
    int[] xc;
    int[] yc;

    public smusclepanel(Applet app) {
        this.addc(this.mbx);
        this.mby = new bufr(16);
        this.addc(this.mby);
        this.addc(this.sh1);
        this.addc(this.sh2);
        this.addc(this.sh);
        this.arrim = app.getImage(app.getDocumentBase(), "arrow.gif");
        this.xc = new int[this.npts];
        this.yc = new int[this.npts];
        this.lb = new lbuf(this.npts);
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        this.mbx.goval(this.mx);
        this.mby.goval(this.my);
        this.sh.goval(this.mx, this.my);
        this.sh1.goval(this.mx);
        this.sh2.goval(this.my);
        int dmx = this.lastmx - this.mx;
        int dmy = this.lastmy - this.my;
        if (this.mbutton) {
            if (Math.abs(dmy) > Math.abs(dmx)) {
                dmx = 0;
            } else {
                dmy = 0;
            }
        }
        int snx = dmx > 0 ? 1 : -1;
        int sny = dmy > 0 ? 1 : -1;
        this.lb.newpt(-1 * snx * dmx * dmx, -1 * sny * dmy * dmy);
        int n = this.lb.n;
        int x = this.mx;
        int y = this.my;
        int[] xs = this.lb.xs;
        int[] ys = this.lb.ys;
        int i = 0;
        while (i < n) {
            int nx = x - xs[i];
            int ny = y - ys[i];
            int gr = 255 - (int)((float)i * 255.0f / (float)(n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            this.xc[i] = x;
            this.yc[i] = y;
            x = nx;
            y = ny;
            ++i;
        }
        int i2 = this.npts - 1;
        while (i2 >= 0) {
            g.drawImage(this.arrim, this.xc[i2], this.yc[i2], this);
            --i2;
        }
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
        this.lastmx = this.mx;
        this.lastmy = this.my;
    }
}

