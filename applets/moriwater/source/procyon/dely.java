// 
// Decompiled by Procyon v0.6.0
// 

public class dely extends clockable
{
    int len;
    int[] vs;
    long[] ts;
    clockable cl;
    
    public dely(final int sz, final clockable _cl) {
        this.len = sz;
        this.vs = new int[this.len];
        this.ts = new long[this.len];
        this.cl = _cl;
    }
    
    public void goval(final int x, final long t) {
        int i;
        for (i = 0; i < this.len - 1; ++i) {
            this.vs[i] = this.vs[i + 1];
            this.ts[i] = this.ts[i + 1];
        }
        this.vs[i] = x;
        this.ts[i] = t;
    }
    
    public void clock(final long t, final GsOT g) {
        this.clkcheck(this.cl, t, g);
        this.goval(this.cl.evalue, t);
        super.evalue = this.vs[0];
    }
}
