import java.awt.image.ImageObserver;
import java.awt.Color;
import java.applet.Applet;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class soctopuspanel extends ggg99panel
{
    ctm2 ai;
    clockable c1;
    clockable c2;
    int nc;
    analstrk[] an;
    pair[] ps;
    
    public void doinits(final Graphics g) {
        super.doinits(g);
        this.c1 = new extd(0, super.cbw);
        this.c2 = new extd(1, super.cbh);
        this.addc(this.c1);
        this.addc(this.c2);
        for (int i = 0; i < this.nc; ++i) {
            this.addc(this.ps[i] = new pair(this.c1, this.c2));
            this.ai.identity();
            this.ai.translate((float)(i % 4 * 15), (float)(i / 4 * 15));
            this.ps[i].setctm(this.ai.getctm());
            this.addc(this.an[i] = new analstrk(30, this.ps[i]));
        }
    }
    
    public soctopuspanel(final Applet app) {
        this.ai = new ctm2();
        this.nc = 16;
        this.an = new analstrk[this.nc];
        this.ps = new pair[this.nc];
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        for (int i = 0; i < this.nc; ++i) {
            final float[] ct = this.ps[i].gctm;
        }
        this.clock();
        for (int i = 0; i < this.nc; ++i) {
            this.an[i].draw(g);
        }
        gv.drawImage(super.im, 0, 0, this);
    }
}
