// 
// Decompiled by Procyon v0.6.0
// 

class tpodblend2 extends tpodblend
{
    public tpodblend2(final long _lifet, final float[] pack, final int cptype, final boolean revp) {
        super(_lifet, pack, cptype, revp);
    }
    
    public tpodblend2(final long _lifet, final float[] pack) {
        super(_lifet, pack);
    }
    
    public void clock(final long t) {
        final float[] c = super.ma.a;
        final int n = super.ma.len;
        float alph = (t - super.bornt) / (float)super.lifet;
        --alph;
        alph = 1.0f - alph * alph;
        alph = 1.0f - alph;
        if (super.reversep) {
            alph = 1.0f - alph;
        }
        for (int i = 0; i < n; ++i) {
            c[i] = super.a[i] + (super.b[i] - super.a[i]) * alph;
        }
    }
}
