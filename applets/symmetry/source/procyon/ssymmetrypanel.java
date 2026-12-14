import java.awt.image.ImageObserver;
import java.awt.Color;
import java.util.Random;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;
import java.awt.Point;

// 
// Decompiled by Procyon v0.6.0
// 

public class ssymmetrypanel extends ggg99panel
{
    public ctm2 ctm;
    lbuf[] ls;
    int npts;
    Point[] orgs;
    Image[] arrims;
    static final int aw = 9;
    static final int ah = 16;
    int[] arrxy;
    
    public ssymmetrypanel(final Applet app) {
        this.ctm = new ctm2();
        this.ls = new lbuf[8];
        this.npts = 75;
        this.orgs = new Point[8];
        this.arrims = new Image[8];
        this.arrxy = new int[] { 0, 0, -16, 0, -9, -16, 0, -9, -9, 0, -16, -9, 0, -16, 0, 0 };
        this.ls[0] = new lbuf(this.npts);
        for (int j = 1; j < 8; ++j) {
            this.ls[j] = this.ls[0].mkmirror();
        }
        int j = 1;
        this.ctm.identity();
        this.ctm.rotate(90.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.rotate(180.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.rotate(270.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.scale(-1.0f, 1.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.scale(-1.0f, 1.0f);
        this.ctm.rotate(90.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.scale(-1.0f, 1.0f);
        this.ctm.rotate(180.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        this.ctm.identity();
        this.ctm.scale(-1.0f, 1.0f);
        this.ctm.rotate(270.0f);
        this.ls[j++].setctm(this.ctm.getctm());
        for (int i = 0; i < 8; ++i) {
            this.addc(this.ls[i]);
        }
        for (j = 0; j < 8; ++j) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
        }
    }
    
    public void doinits(final Graphics g) {
        super.doinits(g);
        final Random ran = new Random();
        for (int i = 0; i < 8; ++i) {
            this.orgs[i] = new Point((int)(super.cbh / 2 * ran.nextFloat()), (int)(super.cbh / 2 * ran.nextFloat()));
        }
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        this.ls[0].newpt(super.mx, super.my);
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        if (super.initp) {
            if (this.ls[0].xs[0] == this.ls[0].xs[this.npts - 1] && this.ls[0].ys[0] == this.ls[0].ys[this.npts - 1]) {
                for (int j = 0; j < 8; ++j) {
                    this.ls[j].setorigin(super.mx, super.my);
                    this.ls[j].clear();
                }
            }
            super.initp = false;
        }
        if (super.capturep) {
            super.capturep = false;
        }
        if (super.clearp) {
            super.clearp = false;
        }
        g.setColor(Color.gray);
        final int nmx = super.mx - super.cbx;
        final int nmy = super.my - super.cby;
        for (int j = 0; j < 8; ++j) {
            final int[] x = this.ls[j].bx;
            final int[] y = this.ls[j].by;
            this.ls[j].setorigin(this.ls[0].xs[j * this.npts / 8], this.ls[0].ys[j * this.npts / 8]);
            if (super.mbutton && j == 0) {
                g.setColor(Color.gray);
            }
            else {
                g.setColor(Color.darkGray);
            }
            for (int i = 0; i < this.npts - 1; ++i) {
                g.drawLine(x[i], y[i], x[i + 1], y[i + 1]);
            }
            g.drawImage(this.arrims[j], x[0] + this.arrxy[j * 2] - 1, y[0] + this.arrxy[j * 2 + 1] - 1, this);
        }
        int j = 0;
        j = 1;
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        super.lastmb = super.mbutton;
    }
}
