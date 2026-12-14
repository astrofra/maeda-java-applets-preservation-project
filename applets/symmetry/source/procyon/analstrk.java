import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class analstrk extends clockable
{
    public pair p;
    int len;
    int[] xs;
    int[] ys;
    int[] ts;
    boolean[] fs;
    double[] as;
    int[] ds;
    
    public analstrk(final int _sz, final pair _p1) {
        this.len = _sz;
        this.p = _p1;
        this.xs = new int[this.len];
        this.ys = new int[this.len];
        this.ts = new int[this.len];
        this.as = new double[this.len];
        this.fs = new boolean[this.len];
        this.ds = new int[this.len];
    }
    
    public void goval(final int x, final int y, final int t) {
        int i;
        for (i = 0; i < this.len - 1; ++i) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
            this.ts[i] = this.ts[i + 1];
        }
        this.xs[i] = x;
        this.ys[i] = y;
        this.ts[i] = t;
    }
    
    public void calcangles() {
        for (int i = 0; i < this.len - 1; ++i) {
            final double dx = this.xs[i + 1] - this.xs[i];
            final double dy = this.ys[i + 1] - this.ys[i];
            this.as[i] = Math.atan2(dx, dy);
        }
    }
    
    public void findcrosspts() {
        int dum = 0;
        for (int i = 0; i < this.len; ++i) {
            this.fs[i] = false;
        }
        for (int j = 0; j < this.len - 1; ++j) {
            int xa0 = this.xs[j];
            int xa2 = this.xs[j + 1];
            int ya0 = this.ys[j];
            int ya2 = this.ys[j + 1];
            if (xa0 > xa2) {
                dum = xa2;
                xa2 = xa0;
                xa0 = dum;
            }
            if (ya0 > ya2) {
                dum = ya2;
                ya2 = ya0;
                ya0 = dum;
            }
            for (int i = 0; i < this.len - 1; ++i) {
                final int xb0 = this.xs[i];
                final int xb2 = this.xs[i + 1];
                final int yb0 = this.ys[i];
                final int yb2 = this.ys[i + 1];
                if (((xb0 >= xa0 && xb0 <= xa2 && yb0 >= ya0 && yb0 <= ya2) || (xb2 >= xa0 && xb2 <= xa2 && yb2 >= ya0 && yb2 <= ya2)) && Math.abs(i - j) > 3) {
                    this.fs[j] = true;
                    this.ds[j] = i;
                    break;
                }
            }
        }
    }
    
    public void draw(final Graphics g) {
        for (int i = 0; i < this.len - 1; ++i) {
            g.drawLine(this.xs[i], this.ys[i], this.xs[i + 1], this.ys[i + 1]);
        }
    }
    
    public void clock(final int t, final GsOT g) {
        this.clkcheck(this.p, t, g);
        this.goval(this.p.evalue, this.p.evalue2, t);
        super.evalue = this.xs[0];
        super.evalue = this.ys[0];
    }
}
