/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

public class analstrk
extends clockable {
    public pair p;
    int len;
    int[] xs;
    int[] ys;
    int[] ts;
    boolean[] fs;
    double[] as;
    int[] ds;

    public analstrk(int _sz, pair _p1) {
        this.len = _sz;
        this.p = _p1;
        this.xs = new int[this.len];
        this.ys = new int[this.len];
        this.ts = new int[this.len];
        this.as = new double[this.len];
        this.fs = new boolean[this.len];
        this.ds = new int[this.len];
    }

    public void goval(int x, int y, int t) {
        int i = 0;
        while (i < this.len - 1) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
            this.ts[i] = this.ts[i + 1];
            ++i;
        }
        this.xs[i] = x;
        this.ys[i] = y;
        this.ts[i] = t;
    }

    public void calcangles() {
        int i = 0;
        while (i < this.len - 1) {
            double dx = this.xs[i + 1] - this.xs[i];
            double dy = this.ys[i + 1] - this.ys[i];
            this.as[i] = Math.atan2(dx, dy);
            ++i;
        }
    }

    public void findcrosspts() {
        int dum = 0;
        int i = 0;
        while (i < this.len) {
            this.fs[i] = false;
            ++i;
        }
        int j = 0;
        while (j < this.len - 1) {
            int xa0 = this.xs[j];
            int xa1 = this.xs[j + 1];
            int ya0 = this.ys[j];
            int ya1 = this.ys[j + 1];
            if (xa0 > xa1) {
                dum = xa1;
                xa1 = xa0;
                xa0 = dum;
            }
            if (ya0 > ya1) {
                dum = ya1;
                ya1 = ya0;
                ya0 = dum;
            }
            i = 0;
            while (i < this.len - 1) {
                int xb0 = this.xs[i];
                int xb1 = this.xs[i + 1];
                int yb0 = this.ys[i];
                int yb1 = this.ys[i + 1];
                if ((xb0 >= xa0 && xb0 <= xa1 && yb0 >= ya0 && yb0 <= ya1 || xb1 >= xa0 && xb1 <= xa1 && yb1 >= ya0 && yb1 <= ya1) && Math.abs(i - j) > 3) {
                    this.fs[j] = true;
                    this.ds[j] = i;
                    break;
                }
                ++i;
            }
            ++j;
        }
    }

    public void draw(Graphics g) {
        int i = 0;
        while (i < this.len - 1) {
            g.drawLine(this.xs[i], this.ys[i], this.xs[i + 1], this.ys[i + 1]);
            ++i;
        }
    }

    public void clock(int t, GsOT g) {
        this.clkcheck(this.p, t, g);
        this.goval(this.p.evalue, this.p.evalue2, t);
        this.evalue = this.xs[0];
        this.evalue = this.ys[0];
    }
}

