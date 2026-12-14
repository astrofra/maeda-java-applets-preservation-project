/*
 * Decompiled with CFR 0.152.
 */
class tpodblend
extends tpod {
    boolean reversep = false;

    public tpodblend(long _lifet, float[] pack) {
        super(_lifet, 1, pack);
    }

    public tpodblend(long _lifet, float[] pack, int _cptype, boolean revp) {
        super(_lifet, _cptype, pack);
        this.reversep = revp;
    }

    public void clock(long t) {
        float[] c = this.ma.a;
        int n = this.ma.len;
        float alph = (float)(t - this.bornt) / (float)this.lifet;
        if (this.reversep) {
            alph = 1.0f - alph;
        }
        int i = 0;
        while (i < n) {
            c[i] = this.a[i] + (this.b[i] - this.a[i]) * alph;
            ++i;
        }
    }
}

