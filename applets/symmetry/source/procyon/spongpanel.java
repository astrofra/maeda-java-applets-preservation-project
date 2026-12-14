import java.awt.image.ImageObserver;
import java.awt.Color;
import java.applet.Applet;
import java.awt.Graphics;
import java.util.Random;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class spongpanel extends ggg99panel
{
    Image[] arrims;
    final int npts = 50;
    lbuf lb;
    int pn;
    ptcl[] psx;
    ptcl[] psy;
    lbuf[] lbs;
    Random ran;
    
    public void doinits(final Graphics g) {
        super.doinits(g);
        for (int i = 0; i < this.pn; ++i) {
            final int x = (int)(this.ran.nextFloat() * super.cbw);
            final int y = (int)(this.ran.nextFloat() * super.cbh);
            this.psx[i] = new ptcl(0, super.cbw - 2, x, -5, 2, 100, 2500, true, 3);
            this.psy[i] = new ptcl(0, super.cbh - 2, y, -5, 2, 100, 2500, true, 3);
            this.addc(this.psx[i]);
            this.addc(this.psy[i]);
            this.addc(this.lbs[i] = new lbuf(50));
        }
        this.addc(this.lb);
    }
    
    public spongpanel(final Applet app) {
        this.arrims = new Image[8];
        this.lb = new lbuf(50);
        this.pn = 32;
        this.psx = new ptcl[this.pn];
        this.psy = new ptcl[this.pn];
        this.lbs = new lbuf[this.pn];
        this.ran = new Random();
        for (int j = 0; j < 8; ++j) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
        }
    }
    
    public int dist(final int x0, final int y0, final int x1, final int y1) {
        final int dx = x1 - x0;
        final int dy = y1 - y0;
        return (int)(Math.sqrt(dx * dx + dy * dy) + 0.5);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        final int rad = 200;
        g.setColor(Color.white);
        this.lb.newpt(super.mx, super.my);
        this.lb.drawfade(g);
        for (int i = 0; i < this.pn; ++i) {
            final int x = this.psx[i].evalue;
            final int y = this.psy[i].evalue;
            final int dx = x - super.mx;
            final int dy = y - super.my;
            if (super.mbutton) {
                final long t = System.currentTimeMillis();
                final int x2 = (int)(rad * Math.cos(i * 3.141592653589793 * 2.0 / this.pn + t % 1000L * 3.141592653589793 * 2.0 / 1000.0) + 0.5) + super.mx;
                final int y2 = (int)(rad * Math.sin(i * 3.141592653589793 * 2.0 / this.pn + t % 1000L * 3.141592653589793 * 2.0 / 1000.0) + 0.5) + super.my;
                this.psx[i].val = x2 + (x - x2) * 9 / 10;
                this.psy[i].val = y2 + (y - y2) * 9 / 10;
            }
            else {
                this.psx[i].neut();
                this.psy[i].neut();
                int d = this.dist(x, y, super.mx, super.my);
                if (d == 0) {
                    d = 1;
                }
                if (d < rad) {
                    int wx = 4096 - Math.abs(dx) * 4096 / d;
                    int wy = 4096 - Math.abs(dy) * 4096 / d;
                    if (wx < 0) {
                        wx = 0;
                    }
                    if (wy < 0) {
                        wy = 0;
                    }
                    if (dx > 0) {
                        this.psx[i].posi();
                    }
                    else {
                        this.psx[i].nega();
                    }
                    if (dy > 0) {
                        this.psy[i].posi();
                    }
                    else {
                        this.psy[i].nega();
                    }
                }
            }
            this.lbs[i].newpt(x, y);
            this.lbs[i].drawfade(g);
            g.drawImage(this.arrims[0], x, y, this);
        }
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
    }
}
