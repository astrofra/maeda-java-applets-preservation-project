/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class stendrilpanel
extends ggg99panel {
    bev b;
    loon ln;
    ptcl pcx;
    ptcl pcy;
    shtl sh;
    bnet bn;
    int[] ms = new int[1];
    ptcl[] pcxs = new ptcl[20];
    ptcl[] pcys = new ptcl[20];
    lbuf[] lb = new lbuf[20];
    Image arrim;
    Image arrimH;
    int totcm = 0;
    final int maxy = 512;
    int[] xs = new int[512];
    int[] ys = new int[512];
    int[][] xss = new int[20][512];
    int[][] yss = new int[20][512];
    int nxy = 0;

    public stendrilpanel(Applet app) {
        this.b = new bev(0, this.ms, 0, null, 4, 1250, 2, 1250, true, true);
        this.addc(this.b);
        this.arrim = app.getImage(app.getDocumentBase(), "arrow.gif");
        this.arrimH = app.getImage(app.getDocumentBase(), "arrowH2.gif");
        int i = 1;
        while (i < 20) {
            this.pcxs[i] = new ptcl(0, 640, 100, -i - 1);
            this.addc(this.pcxs[i]);
            this.pcys[i] = new ptcl(0, 480, 100, -i - 1);
            this.addc(this.pcys[i]);
            this.lb[i] = new lbuf(40);
            ++i;
        }
    }

    public synchronized void redraw(Graphics gv) {
        int j;
        Graphics g = this.offg;
        int i = 1;
        while (i < 20) {
            this.lb[i].setcapture(this.mbutton);
            ++i;
        }
        this.ms[0] = this.mbutton ? 1 : 0;
        int gm = 255 - this.b.evalue * 128 / 4096;
        g.setColor(new Color(gm, gm, gm));
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        i = 1;
        while (i < 20) {
            int dx = this.mx - this.pcxs[i].evalue;
            int dy = this.my - this.pcys[i].evalue;
            this.pcxs[i].neut();
            this.pcys[i].neut();
            if (dx > 0) {
                this.pcxs[i].posi();
            } else {
                this.pcxs[i].nega();
            }
            if (dy > 0) {
                this.pcys[i].posi();
            } else {
                this.pcys[i].nega();
            }
            ++i;
        }
        this.clock();
        i = 1;
        while (i < 20) {
            this.lb[i].newpt(this.pcxs[i].evalue, this.pcys[i].evalue);
            this.xss[i][this.nxy] = this.pcxs[i].evalue;
            this.yss[i][this.nxy] = this.pcys[i].evalue;
            ++i;
        }
        g.setColor(Color.white);
        g.setColor(Color.gray);
        i = 0;
        while (i < this.lb[1].n - 1) {
            int gr = i * 196 / this.lb[1].n;
            Color fg1 = Color.lightGray;
            Color fg2 = new Color(gr, gr, gr);
            if (i == this.lb[1].n - 2) {
                fg2 = Color.white;
            }
            Color fg3 = this.blend(fg1, fg2, 1.0f - (float)this.b.evalue / 4096.0f);
            g.setColor(fg3);
            j = 1;
            while (j < 20) {
                g.drawLine(this.lb[j].xs[i], this.lb[j].ys[i], this.lb[j].xs[i + 1], this.lb[j].ys[i + 1]);
                ++j;
            }
            ++i;
        }
        if (this.clearp) {
            this.clearp = false;
        }
        if (this.mbutton) {
            j = 1;
            while (j < 20) {
                g.drawImage(this.arrim, this.lb[j].xs[0], this.lb[j].ys[0], this);
                ++j;
            }
        } else {
            j = 1;
            while (j < 20) {
                g.drawImage(this.arrimH, this.lb[j].xs[0], this.lb[j].ys[0], this);
                ++j;
            }
        }
        gv.drawImage(this.im, 0, 0, this);
        this.lastmb = this.mbutton;
    }
}

