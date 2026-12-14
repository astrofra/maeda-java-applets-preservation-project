// 
// Decompiled by Procyon v0.6.0
// 

public class dtap extends clockable
{
    dely dl;
    int ind;
    
    public dtap(final int _ind, final dely _cl) {
        this.dl = _cl;
        this.ind = _ind * (this.dl.len - 1) / 4096;
    }
    
    public void clock(final long t, final GsOT g) {
        super.evalue = this.dl.vs[this.ind];
    }
}
