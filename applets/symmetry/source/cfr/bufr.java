/*
 * Decompiled with CFR 0.152.
 */
public class bufr
extends clockable {
    int len;
    int[] vs;
    int[] ts;
    int curt;

    public bufr(int sz) {
        this.len = sz;
        this.vs = new int[this.len];
        this.ts = new int[this.len];
    }

    public void goval(int x) {
        int i = 0;
        while (i < this.len - 1) {
            this.vs[i] = this.vs[i + 1];
            this.ts[i] = this.ts[i + 1];
            ++i;
        }
        this.vs[i] = x;
        this.ts[i] = this.curt;
    }

    public void clock(int t, GsOT g) {
        this.evalue = this.vs[0];
        this.curt = t;
    }
}

