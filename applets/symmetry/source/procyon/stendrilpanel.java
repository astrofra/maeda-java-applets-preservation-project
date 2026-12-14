import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class stendrilpanel extends ggg99panel
{
    bev b;
    loon ln;
    ptcl pcx;
    ptcl pcy;
    shtl sh;
    bnet bn;
    int[] ms;
    ptcl[] pcxs;
    ptcl[] pcys;
    lbuf[] lb;
    Image arrim;
    Image arrimH;
    int totcm;
    final int maxy = 512;
    int[] xs;
    int[] ys;
    int[][] xss;
    int[][] yss;
    int nxy;
    
    public stendrilpanel(final Applet app) {
        this.ms = new int[1];
        this.pcxs = new ptcl[20];
        this.pcys = new ptcl[20];
        this.lb = new lbuf[20];
        this.totcm = 0;
        this.xs = new int[512];
        this.ys = new int[512];
        this.xss = new int[20][512];
        this.yss = new int[20][512];
        this.nxy = 0;
        this.addc(this.b = new bev(0, this.ms, 0, null, 4, 1250, 2, 1250, true, true));
        this.arrim = app.getImage(app.getDocumentBase(), "arrow.gif");
        this.arrimH = app.getImage(app.getDocumentBase(), "arrowH2.gif");
        for (int i = 1; i < 20; ++i) {
            this.addc(this.pcxs[i] = new ptcl(0, 640, 100, -i - 1));
            this.addc(this.pcys[i] = new ptcl(0, 480, 100, -i - 1));
            this.lb[i] = new lbuf(40);
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        for (int i = 1; i < 20; ++i) {
            this.lb[i].setcapture(super.mbutton);
        }
        this.ms[0] = (super.mbutton ? 1 : 0);
        final int gm = 255 - this.b.evalue * 128 / 4096;
        g.setColor(new Color(gm, gm, gm));
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        for (int i = 1; i < 20; ++i) {
            final int dx = super.mx - this.pcxs[i].evalue;
            final int dy = super.my - this.pcys[i].evalue;
            this.pcxs[i].neut();
            this.pcys[i].neut();
            if (dx > 0) {
                this.pcxs[i].posi();
            }
            else {
                this.pcxs[i].nega();
            }
            if (dy > 0) {
                this.pcys[i].posi();
            }
            else {
                this.pcys[i].nega();
            }
        }
        this.clock();
        for (int i = 1; i < 20; ++i) {
            this.lb[i].newpt(this.pcxs[i].evalue, this.pcys[i].evalue);
            this.xss[i][this.nxy] = this.pcxs[i].evalue;
            this.yss[i][this.nxy] = this.pcys[i].evalue;
        }
        g.setColor(Color.white);
        g.setColor(Color.gray);
        for (int i = 0; i < this.lb[1].n - 1; ++i) {
            final int gr = i * 196 / this.lb[1].n;
            final Color fg1 = Color.lightGray;
            Color fg2 = new Color(gr, gr, gr);
            if (i == this.lb[1].n - 2) {
                fg2 = Color.white;
            }
            final Color fg3 = this.blend(fg1, fg2, 1.0f - this.b.evalue / 4096.0f);
            g.setColor(fg3);
            for (int j = 1; j < 20; ++j) {
                g.drawLine(this.lb[j].xs[i], this.lb[j].ys[i], this.lb[j].xs[i + 1], this.lb[j].ys[i + 1]);
            }
        }
        if (super.clearp) {
            super.clearp = false;
        }
        if (super.mbutton) {
            for (int j = 1; j < 20; ++j) {
                g.drawImage(this.arrim, this.lb[j].xs[0], this.lb[j].ys[0], this);
            }
        }
        else {
            for (int j = 1; j < 20; ++j) {
                g.drawImage(this.arrimH, this.lb[j].xs[0], this.lb[j].ys[0], this);
            }
        }
        gv.drawImage(super.im, 0, 0, this);
        super.lastmb = super.mbutton;
    }
}
