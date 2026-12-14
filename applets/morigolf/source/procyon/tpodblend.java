// 
// Decompiled by Procyon v0.6.0
// 

class tpodblend extends tpod
{
    boolean reversep;
    
    public tpodblend(final long _lifet, final float[] pack) {
        super(_lifet, 1, pack);
        this.reversep = false;
    }
    
    public tpodblend(final long _lifet, final float[] pack, final int _cptype, final boolean revp) {
        super(_lifet, _cptype, pack);
        this.reversep = false;
        this.reversep = revp;
    }
    
    public void clock(final long t) {
        final float[] c = super.ma.a;
        final int n = super.ma.len;
        float alph = (t - super.bornt) / (float)super.lifet;
        if (this.reversep) {
            alph = 1.0f - alph;
        }
        for (int i = 0; i < n; ++i) {
            c[i] = super.a[i] + (super.b[i] - super.a[i]) * alph;
        }
    }
}
