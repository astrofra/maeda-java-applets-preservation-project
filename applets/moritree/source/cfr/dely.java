/*
 * Decompiled with CFR 0.152.
 */
public class dely
extends clockable {
    int len;
    int[] vs;
    long[] ts;
    clockable cl;

    public dely(int sz, clockable _cl) {
        this.len = sz;
        this.vs = new int[this.len];
        this.ts = new long[this.len];
        this.cl = _cl;
    }

    public void goval(int x, long t) {
        int i = 0;
        while (i < this.len - 1) {
            this.vs[i] = this.vs[i + 1];
            this.ts[i] = this.ts[i + 1];
            ++i;
        }
        this.vs[i] = x;
        this.ts[i] = t;
    }

    public void clock(long t, GsOT g) {
        this.clkcheck(this.cl, t, g);
        this.goval(this.cl.evalue, t);
        this.evalue = this.vs[0];
    }
}

