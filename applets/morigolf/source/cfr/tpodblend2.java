/*
 * Decompiled with CFR 0.152.
 */
class tpodblend2
extends tpodblend {
    public tpodblend2(long _lifet, float[] pack, int cptype, boolean revp) {
        super(_lifet, pack, cptype, revp);
    }

    public tpodblend2(long _lifet, float[] pack) {
        super(_lifet, pack);
    }

    public void clock(long t) {
        float[] c = this.ma.a;
        int n = this.ma.len;
        float alph = (float)(t - this.bornt) / (float)this.lifet;
        alph -= 1.0f;
        alph = 1.0f - alph * alph;
        alph = 1.0f - alph;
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

