/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class ssmallbigpanel
extends ggg99panel {
    Image[] arrims = new Image[8];
    Image backim;
    int windw;
    int marg;
    int windn;
    Graphics bg;
    final int npts = 50;
    lbuf lb = new lbuf(50);
    Image[] sims;
    Image[] sims2;
    int[] simw;
    int[] simh;
    Graphics[] sg;
    Graphics[] sg2;

    public void doinits(Graphics g) {
        super.doinits(g);
        this.marg = 100;
        this.marg = 0;
        this.windn = 4;
        this.windw = this.cbw / this.windn;
        this.backim = this.createImage(this.windw + this.marg * 2, this.cbh + this.marg * 2);
        this.bg = this.backim.getGraphics();
        this.bg.translate(this.marg, this.marg);
        this.simw = new int[this.windn];
        this.simh = new int[this.windn];
        this.sims = new Image[this.windn];
        this.sg = new Graphics[this.windn];
        this.sims2 = new Image[this.windn];
        this.sg2 = new Graphics[this.windn];
        System.out.println("did inits");
        int i = 0;
        while (i < this.windn) {
            this.simw[i] = this.windw / (i + 1);
            this.simh[i] = this.cbh / (i + 1);
            this.sims[i] = this.createImage(this.windw, this.cbh);
            this.sg[i] = this.sims[i].getGraphics();
            this.sims2[i] = this.createImage(this.simw[i], this.simh[i]);
            this.sg2[i] = this.sims2[i].getGraphics();
            ++i;
        }
        this.addc(this.lb);
    }

    public ssmallbigpanel(Applet app) {
        int j = 0;
        while (j < 8) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
            ++j;
        }
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        int seg = this.mx / this.windw;
        if (seg < 0) {
            seg = 0;
        }
        if (seg > this.windn - 1) {
            seg = this.windn - 1;
        }
        int xoff = seg * this.windw;
        this.lb.newpt(this.mx, this.my);
        int[] xs = this.lb.bx;
        int[] ys = this.lb.by;
        this.bg.setColor(Color.white);
        this.bg.setColor(Color.red);
        this.lb.setorigin(this.mx - xoff, this.my);
        int i = 0;
        while (i < 49) {
            this.bg.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            ++i;
        }
        i = 0;
        i = 0;
        while (i < 4) {
            g.drawImage(this.backim, i * this.windw, 0, this.windw / (i + 1), this.cbh / (i + 1), this);
            ++i;
        }
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
    }
}

