// 
// Decompiled by Procyon v0.6.0
// 

public class bufr extends clockable
{
    int len;
    int[] vs;
    long[] ts;
    long curt;
    
    public bufr(final int sz) {
        this.len = sz;
        this.vs = new int[this.len];
        this.ts = new long[this.len];
    }
    
    public void goval(final int x) {
        int i;
        for (i = 0; i < this.len - 1; ++i) {
            this.vs[i] = this.vs[i + 1];
            this.ts[i] = this.ts[i + 1];
        }
        this.vs[i] = x;
        this.ts[i] = this.curt;
    }
    
    public void clock(final long t, final GsOT g) {
        super.evalue = this.vs[0];
        this.curt = t;
    }
}
