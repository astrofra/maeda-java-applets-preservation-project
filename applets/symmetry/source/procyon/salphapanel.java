import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Point;

// 
// Decompiled by Procyon v0.6.0
// 

public class salphapanel extends ggg99panel
{
    lbuf[] as;
    int ac;
    celutil cu;
    int[] b;
    Point[] pts;
    lbuf ll;
    lbuf l2;
    lbuf l3;
    shtl2 ms;
    lbuf[] lets;
    int lastmx;
    int lastmy;
    int cnt;
    
    public salphapanel(final Applet app) {
        this.as = new lbuf[26];
        this.ac = 0;
        this.cu = new celutil();
        this.cnt = 0;
    }
    
    public void doinits(final Graphics g) {
        this.b = this.cu.celgetstrokes("atoz.cel");
        this.lets = new lbuf[this.cu.celgetnstrokes(this.b)];
        this.addc(this.ms = new shtl2(3, 1000, super.mx, super.my));
        for (int i = 0; i < this.lets.length; ++i) {
            this.pts = this.cu.celgetnthstroke(i, this.b);
            (this.lets[i] = new lbuf(this.pts)).mkrelative();
            this.lets[i].shrink(2);
        }
        (this.l2 = new lbuf(this.pts)).mkrelative();
        this.l3 = new lbuf();
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        final int tot = this.l2.n;
        int lk = (int)(tot / 30.0f + 0.5f);
        if (lk == 0) {
            lk = tot;
        }
        this.l2.leak(this.l3, lk);
        int dmx = super.mx - this.lastmx;
        int dmy = super.my - this.lastmy;
        final int lim = 10;
        if (Math.abs(dmx) > lim || Math.abs(dmy) > lim) {
            this.cnt = (int)(Math.atan2(dmx, dmy) * 25.0 / 3.141592653589793 / 2.0 + 0.5);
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
        this.ms.goval(super.mx, super.my);
        this.l3.drawrelativerevfade(g, super.mx, super.my);
        int shamt = (int)(this.l3.n / 25.0f + 0.5f);
        if (shamt == 0) {
            shamt = this.l3.n;
        }
        this.l3.shiftleft(shamt);
        gv.drawImage(super.im, 0, 0, this);
        this.clock();
        this.lastmx = super.mx;
        this.lastmy = super.my;
        super.lastmb = super.mbutton;
    }
}
