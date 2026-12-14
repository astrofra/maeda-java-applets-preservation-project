/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.util.Random;

public class ssymmetrypanel
extends ggg99panel {
    public ctm2 ctm = new ctm2();
    lbuf[] ls = new lbuf[8];
    int npts = 75;
    Point[] orgs = new Point[8];
    Image[] arrims = new Image[8];
    static final int aw = 9;
    static final int ah = 16;
    int[] arrxy;

    public ssymmetrypanel(Applet app) {
        int[] nArray = new int[16];
        nArray[2] = -16;
        nArray[4] = -9;
        nArray[5] = -16;
        nArray[7] = -9;
        nArray[8] = -9;
        nArray[10] = -16;
        nArray[11] = -9;
        nArray[13] = -16;
        this.arrxy = nArray;
        this.ls[0] = new lbuf(this.npts);
        int j = 1;
        while (j < 8) {
            this.ls[j] = this.ls[0].mkmirror();
            ++j;
        }
        j = 1;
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
        int i = 0;
        while (i < 8) {
            this.addc(this.ls[i]);
            ++i;
        }
        j = 0;
        while (j < 8) {
            this.arrims[j] = app.getImage(app.getDocumentBase(), "arrow" + j + ".gif");
            ++j;
        }
    }

    public void doinits(Graphics g) {
        super.doinits(g);
        Random ran = new Random();
        int i = 0;
        while (i < 8) {
            this.orgs[i] = new Point((int)((float)(this.cbh / 2) * ran.nextFloat()), (int)((float)(this.cbh / 2) * ran.nextFloat()));
            ++i;
        }
    }

    public synchronized void redraw(Graphics gv) {
        int j;
        Graphics g = this.offg;
        this.ls[0].newpt(this.mx, this.my);
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        if (this.initp) {
            if (this.ls[0].xs[0] == this.ls[0].xs[this.npts - 1] && this.ls[0].ys[0] == this.ls[0].ys[this.npts - 1]) {
                j = 0;
                while (j < 8) {
                    this.ls[j].setorigin(this.mx, this.my);
                    this.ls[j].clear();
                    ++j;
                }
            }
            this.initp = false;
        }
        if (this.capturep) {
            this.capturep = false;
        }
        if (this.clearp) {
            this.clearp = false;
        }
        g.setColor(Color.gray);
        int nmx = this.mx - this.cbx;
        int nmy = this.my - this.cby;
        j = 0;
        while (j < 8) {
            int[] x = this.ls[j].bx;
            int[] y = this.ls[j].by;
            this.ls[j].setorigin(this.ls[0].xs[j * this.npts / 8], this.ls[0].ys[j * this.npts / 8]);
            if (this.mbutton && j == 0) {
                g.setColor(Color.gray);
            } else {
                g.setColor(Color.darkGray);
            }
            int i = 0;
            while (i < this.npts - 1) {
                g.drawLine(x[i], y[i], x[i + 1], y[i + 1]);
                ++i;
            }
            g.drawImage(this.arrims[j], x[0] + this.arrxy[j * 2] - 1, y[0] + this.arrxy[j * 2 + 1] - 1, this);
            ++j;
        }
        j = 0;
        j = 1;
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmb = this.mbutton;
    }
}

