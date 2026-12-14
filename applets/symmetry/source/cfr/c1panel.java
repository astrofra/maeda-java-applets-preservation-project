/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;

public class c1panel
extends ggg99panel {
    analstrk an;
    clockable c1;
    clockable c2;
    int nc = 16;
    clockable[] c1s = new clockable[this.nc];
    clockable[] c2s = new clockable[this.nc];
    pair[] ps = new pair[this.nc];
    ctm2 ai = new ctm2();
    int lastmx;
    int lastmy;

    public c1panel(Applet app) {
    }

    public void doinits(Graphics g) {
        this.c1 = new dely(64, new alu(0, 50, new extd(0, this.cbw)));
        this.c2 = new dely(64, new alu(0, 50, new extd(1, this.cbh)));
        this.addc(this.c1);
        this.addc(this.c2);
        int i = 0;
        while (i < this.nc) {
            this.c1s[i] = new dtap(i * 4096 / this.nc, (dely)this.c1);
            this.c2s[i] = new dtap(i * 4096 / this.nc, (dely)this.c2);
            this.ps[i] = new pair(this.c1s[i], this.c2s[i]);
            this.addc(this.ps[i]);
            this.ai.identity();
            this.ai.translate(-this.cbx, -this.cby);
            this.ai.rotate(5.0f * (float)i / (float)this.nc);
            this.ai.translate(this.cbx, this.cby);
            this.ps[i].setctm(this.ai.getctm());
            ++i;
        }
        this.an = new analstrk(64, this.ps[0]);
        this.addc(this.an);
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        this.clock();
        g.setColor(Color.white);
        g.drawLine(this.c1.evalue, this.c2.evalue, this.cbx, this.cby);
        this.an.draw(g);
        gv.drawImage(this.im, 0, 0, this);
        this.lastmx = this.mx;
        this.lastmy = this.my;
        this.lastmb = this.mbutton;
    }
}

