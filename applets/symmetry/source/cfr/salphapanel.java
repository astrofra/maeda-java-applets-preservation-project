/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

public class salphapanel
extends ggg99panel {
    lbuf[] as = new lbuf[26];
    int ac = 0;
    celutil cu = new celutil();
    int[] b;
    Point[] pts;
    lbuf ll;
    lbuf l2;
    lbuf l3;
    shtl2 ms;
    lbuf[] lets;
    int lastmx;
    int lastmy;
    int cnt = 0;

    public salphapanel(Applet app) {
    }

    public void doinits(Graphics g) {
        this.b = this.cu.celgetstrokes("atoz.cel");
        this.lets = new lbuf[this.cu.celgetnstrokes(this.b)];
        this.ms = new shtl2(3, 1000, this.mx, this.my);
        this.addc(this.ms);
        int i = 0;
        while (i < this.lets.length) {
            this.pts = this.cu.celgetnthstroke(i, this.b);
            this.lets[i] = new lbuf(this.pts);
            this.lets[i].mkrelative();
            this.lets[i].shrink(2);
            ++i;
        }
        this.l2 = new lbuf(this.pts);
        this.l2.mkrelative();
        this.l3 = new lbuf();
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        int tot = this.l2.n;
        int lk = (int)((float)tot / 30.0f + 0.5f);
        if (lk == 0) {
            lk = tot;
        }
        this.l2.leak(this.l3, lk);
        int dmx = this.mx - this.lastmx;
        int dmy = this.my - this.lastmy;
        int lim = 10;
        if (Math.abs(dmx) > lim || Math.abs(dmy) > lim) {
            this.cnt = (int)(Math.atan2(dmx, dmy) * 25.0 / Math.PI / 2.0 + 0.5);
            if (this.cnt < 0) {
                this.cnt = 0;
            }
            if (this.cnt > 25) {
                this.cnt = 25;
            }
            this.l2.rappend(this.lets[this.cnt]);
        }
        if (dmx < -lim) {
            dmx = -lim;
        }
        if (dmy < -lim) {
            dmy = -lim;
        }
        if (dmx > lim) {
            dmx = lim;
        }
        if (dmy > lim) {
            dmy = lim;
        }
        this.l3.mutateend(dmx / 5 + 1, 1);
        g.setColor(Color.white);
        this.ms.goval(this.mx, this.my);
        this.l3.drawrelativerevfade(g, this.mx, this.my);
        int shamt = (int)((float)this.l3.n / 25.0f + 0.5f);
        if (shamt == 0) {
            shamt = this.l3.n;
        }
        this.l3.shiftleft(shamt);
        gv.drawImage(this.im, 0, 0, this);
        this.clock();
        this.lastmx = this.mx;
        this.lastmy = this.my;
        this.lastmb = this.mbutton;
    }
}

