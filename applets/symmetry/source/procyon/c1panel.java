import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class c1panel extends ggg99panel
{
    analstrk an;
    clockable c1;
    clockable c2;
    int nc;
    clockable[] c1s;
    clockable[] c2s;
    pair[] ps;
    ctm2 ai;
    int lastmx;
    int lastmy;
    
    public c1panel(final Applet app) {
        this.nc = 16;
        this.c1s = new clockable[this.nc];
        this.c2s = new clockable[this.nc];
        this.ps = new pair[this.nc];
        this.ai = new ctm2();
    }
    
    public void doinits(final Graphics g) {
        this.c1 = new dely(64, new alu(0, 50, new extd(0, super.cbw)));
        this.c2 = new dely(64, new alu(0, 50, new extd(1, super.cbh)));
        this.addc(this.c1);
        this.addc(this.c2);
        for (int i = 0; i < this.nc; ++i) {
            final pair[] ps = this.ps;
            final int n = i;
            final clockable[] c1s = this.c1s;
            final int n2 = i;
            final dtap cl1 = new dtap(i * 4096 / this.nc, (dely)this.c1);
            c1s[n2] = cl1;
            this.addc(ps[n] = new pair(cl1, this.c2s[i] = new dtap(i * 4096 / this.nc, (dely)this.c2)));
            this.ai.identity();
            this.ai.translate((float)(-super.cbx), (float)(-super.cby));
            this.ai.rotate(5.0f * i / this.nc);
            this.ai.translate((float)super.cbx, (float)super.cby);
            this.ps[i].setctm(this.ai.getctm());
        }
        this.addc(this.an = new analstrk(64, this.ps[0]));
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        this.clock();
        g.setColor(Color.white);
        g.drawLine(this.c1.evalue, this.c2.evalue, super.cbx, super.cby);
        this.an.draw(g);
        gv.drawImage(super.im, 0, 0, this);
        this.lastmx = super.mx;
        this.lastmy = super.my;
        super.lastmb = super.mbutton;
    }
}
