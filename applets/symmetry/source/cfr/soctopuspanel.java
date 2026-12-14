/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;

public class soctopuspanel
extends ggg99panel {
    ctm2 ai = new ctm2();
    clockable c1;
    clockable c2;
    int nc = 16;
    analstrk[] an = new analstrk[this.nc];
    pair[] ps = new pair[this.nc];

    public void doinits(Graphics g) {
        super.doinits(g);
        this.c1 = new extd(0, this.cbw);
        this.c2 = new extd(1, this.cbh);
        this.addc(this.c1);
        this.addc(this.c2);
        int i = 0;
        while (i < this.nc) {
            this.ps[i] = new pair(this.c1, this.c2);
            this.addc(this.ps[i]);
            this.ai.identity();
            this.ai.translate(i % 4 * 15, i / 4 * 15);
            this.ps[i].setctm(this.ai.getctm());
            this.an[i] = new analstrk(30, this.ps[i]);
            this.addc(this.an[i]);
            ++i;
        }
    }

    public soctopuspanel(Applet app) {
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        int i = 0;
        while (i < this.nc) {
            float[] ct = this.ps[i].gctm;
            ++i;
        }
        this.clock();
        i = 0;
        while (i < this.nc) {
            this.an[i].draw(g);
            ++i;
        }
        gv.drawImage(this.im, 0, 0, this);
    }
}

