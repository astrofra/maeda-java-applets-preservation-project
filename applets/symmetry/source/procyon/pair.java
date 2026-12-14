// 
// Decompiled by Procyon v0.6.0
// 

public class pair extends clockable
{
    float[] gctm;
    clockable cl1;
    clockable cl2;
    int evalue2;
    
    public pair(final clockable _cl1, final clockable _cl2) {
        this.gctm = null;
        this.gctm = null;
        this.cl1 = _cl1;
        this.cl2 = _cl2;
    }
    
    void setctm(final float[] m) {
        this.gctm = m;
    }
    
    public void clock(final int t, final GsOT g) {
        this.clkcheck(this.cl1, t, g);
        this.clkcheck(this.cl2, t, g);
        final int x = this.cl1.evalue;
        final int y = this.cl2.evalue;
        if (this.gctm == null) {
            super.evalue = x;
            this.evalue2 = y;
        }
        else {
            super.evalue = (int)(x * this.gctm[0] + y * this.gctm[3] + this.gctm[6] + 0.5f);
            this.evalue2 = (int)(x * this.gctm[1] + y * this.gctm[4] + this.gctm[7] + 0.5f);
        }
    }
}
