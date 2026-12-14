import java.awt.image.ImageObserver;
import java.awt.Color;
import java.applet.Applet;
import java.awt.Graphics;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class ssmallbigpanel extends ggg99panel
{
    Image[] arrims;
    Image backim;
    int windw;
    int marg;
    int windn;
    Graphics bg;
    final int npts = 50;
    lbuf lb;
    Image[] sims;
    Image[] sims2;
    int[] simw;
    int[] simh;
    Graphics[] sg;
    Graphics[] sg2;
    
    public void doinits(final Graphics g) {
        super.doinits(g);
        this.marg = 100;
        this.marg = 0;
        this.windn = 4;
        this.windw = super.cbw / this.windn;
        this.backim = this.createImage(this.windw + this.marg * 2, super.cbh + this.marg * 2);
        (this.bg = this.backim.getGraphics()).translate(this.marg, this.marg);
        this.simw = new int[this.windn];
        this.simh = new int[this.windn];
        this.sims = new Image[this.windn];
        this.sg = new Graphics[this.windn];
        this.sims2 = new Image[this.windn];
        this.sg2 = new Graphics[this.windn];
        System.out.println("did inits");
        for (int i = 0; i < this.windn; ++i) {
            this.simw[i] = this.windw / (i + 1);
            this.simh[i] = super.cbh / (i + 1);
            this.sims[i] = this.createImage(this.windw, super.cbh);
            this.sg[i] = this.sims[i].getGraphics();
            this.sims2[i] = this.createImage(this.simw[i], this.simh[i]);
            this.sg2[i] = this.sims2[i].getGraphics();
        }
        this.addc(this.lb);
    }
    
    public ssmallbigpanel(final Applet app) {
        this.arrims = new Image[8];
        this.lb = new lbuf(50);
        for (int j = 0; j < 8; ++j) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        int seg = super.mx / this.windw;
        if (seg < 0) {
            seg = 0;
        }
        if (seg > this.windn - 1) {
            seg = this.windn - 1;
        }
        final int xoff = seg * this.windw;
        this.lb.newpt(super.mx, super.my);
        final int[] xs = this.lb.bx;
        final int[] ys = this.lb.by;
        this.bg.setColor(Color.white);
        this.bg.setColor(Color.red);
        this.lb.setorigin(super.mx - xoff, super.my);
        for (int i = 0; i < 49; ++i) {
            this.bg.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
        }
        int i;
        for (i = 0, i = 0; i < 4; ++i) {
            g.drawImage(this.backim, i * this.windw, 0, this.windw / (i + 1), super.cbh / (i + 1), this);
        }
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
    }
}
