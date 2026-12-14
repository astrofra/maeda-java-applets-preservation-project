/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;

public class spongpanel
extends ggg99panel {
    Image[] arrims = new Image[8];
    final int npts = 50;
    lbuf lb = new lbuf(50);
    int pn = 32;
    ptcl[] psx = new ptcl[this.pn];
    ptcl[] psy = new ptcl[this.pn];
    lbuf[] lbs = new lbuf[this.pn];
    Random ran = new Random();

    public void doinits(Graphics g) {
        super.doinits(g);
        int i = 0;
        while (i < this.pn) {
            int x = (int)(this.ran.nextFloat() * (float)this.cbw);
            int y = (int)(this.ran.nextFloat() * (float)this.cbh);
            this.psx[i] = new ptcl(0, this.cbw - 2, x, -5, 2, 100, 2500, true, 3);
            this.psy[i] = new ptcl(0, this.cbh - 2, y, -5, 2, 100, 2500, true, 3);
            this.addc(this.psx[i]);
            this.addc(this.psy[i]);
            this.lbs[i] = new lbuf(50);
            this.addc(this.lbs[i]);
            ++i;
        }
        this.addc(this.lb);
    }

    public spongpanel(Applet app) {
        int j = 0;
        while (j < 8) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
            ++j;
        }
    }

    public int dist(int x0, int y0, int x1, int y1) {
        int dx = x1 - x0;
        int dy = y1 - y0;
        return (int)(Math.sqrt(dx * dx + dy * dy) + 0.5);
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        int rad = 200;
        g.setColor(Color.white);
        this.lb.newpt(this.mx, this.my);
        this.lb.drawfade(g);
        int i = 0;
        while (i < this.pn) {
            int x = this.psx[i].evalue;
            int y = this.psy[i].evalue;
            int dx = x - this.mx;
            int dy = y - this.my;
            if (this.mbutton) {
                long t = System.currentTimeMillis();
                int x0 = (int)((double)rad * Math.cos((double)i * Math.PI * 2.0 / (double)this.pn + (double)(t % 1000L) * Math.PI * 2.0 / 1000.0) + 0.5) + this.mx;
                int y0 = (int)((double)rad * Math.sin((double)i * Math.PI * 2.0 / (double)this.pn + (double)(t % 1000L) * Math.PI * 2.0 / 1000.0) + 0.5) + this.my;
                this.psx[i].val = x0 + (x - x0) * 9 / 10;
                this.psy[i].val = y0 + (y - y0) * 9 / 10;
            } else {
                this.psx[i].neut();
                this.psy[i].neut();
                int d = this.dist(x, y, this.mx, this.my);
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
                    } else {
                        this.psx[i].nega();
                    }
                    if (dy > 0) {
                        this.psy[i].posi();
                    } else {
                        this.psy[i].nega();
                    }
                }
            }
            this.lbs[i].newpt(x, y);
            this.lbs[i].drawfade(g);
            g.drawImage(this.arrims[0], x, y, this);
            ++i;
        }
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
    }
}

