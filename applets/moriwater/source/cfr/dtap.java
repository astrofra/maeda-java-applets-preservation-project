/*
 * Decompiled with CFR 0.152.
 */
public class dtap
extends clockable {
    dely dl;
    int ind;

    public dtap(int _ind, dely _cl) {
        this.dl = _cl;
        this.ind = _ind * (this.dl.len - 1) / 4096;
    }

    public void clock(long t, GsOT g) {
        this.evalue = this.dl.vs[this.ind];
    }
}

