import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class smusclepanel extends ggg99panel
{
    shtl sh1;
    shtl sh2;
    shtl2 sh;
    bufr mbx;
    bufr mby;
    lbuf lb;
    Image arrim;
    int npts;
    int lastmx;
    int lastmy;
    int[] xc;
    int[] yc;
    
    public smusclepanel(final Applet app) {
        this.npts = 100;
        this.sh1 = new shtl(0, 2500, 0);
        this.sh2 = new shtl(0, 2500, 0);
        this.sh = new shtl2(3, 2500, 0, 0);
        this.addc(this.mbx = new bufr(16));
        this.addc(this.mby = new bufr(16));
        this.addc(this.sh1);
        this.addc(this.sh2);
        this.addc(this.sh);
        this.arrim = app.getImage(app.getDocumentBase(), "arrow.gif");
        this.xc = new int[this.npts];
        this.yc = new int[this.npts];
        this.lb = new lbuf(this.npts);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        this.mbx.goval(super.mx);
        this.mby.goval(super.my);
        this.sh.goval(super.mx, super.my);
        this.sh1.goval(super.mx);
        this.sh2.goval(super.my);
        int dmx = this.lastmx - super.mx;
        int dmy = this.lastmy - super.my;
        if (super.mbutton) {
            if (Math.abs(dmy) > Math.abs(dmx)) {
                dmx = 0;
            }
            else {
                dmy = 0;
            }
        }
        final int snx = (dmx > 0) ? 1 : -1;
        final int sny = (dmy > 0) ? 1 : -1;
        this.lb.newpt(-1 * snx * dmx * dmx, -1 * sny * dmy * dmy);
        final int n = this.lb.n;
        int x = super.mx;
        int y = super.my;
        final int[] xs = this.lb.xs;
        final int[] ys = this.lb.ys;
        for (int i = 0; i < n; ++i) {
            final int nx = x - xs[i];
            final int ny = y - ys[i];
            final int gr = 255 - (int)(i * 255.0f / (n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            this.xc[i] = x;
            this.yc[i] = y;
            x = nx;
            y = ny;
        }
        for (int j = this.npts - 1; j >= 0; --j) {
            g.drawImage(this.arrim, this.xc[j], this.yc[j], this);
        }
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
        this.lastmx = super.mx;
        this.lastmy = super.my;
    }
}
