// 
// Decompiled by Procyon v0.6.0
// 

public class bnet extends clockable
{
    static final int MAXNET = 4;
    clockable[] ws;
    int[] vs;
    int wn;
    int defvalue;
    
    public bnet(final int _defvalue) {
        this.ws = new clockable[4];
        this.vs = new int[4];
        this.wn = 0;
        this.defvalue = _defvalue;
    }
    
    public void clock(final int t, final GsOT ot) {
        if (this.wn != 0) {
            int tot = 0;
            int wtot = 0;
            for (int i = 0; i < this.wn; ++i) {
                final int w = this.ws[i].evalue;
                tot += w * this.vs[i];
                wtot += w;
            }
            tot += (4096 - wtot / this.wn) * this.defvalue;
            tot /= 4096;
            super.value = tot;
            if (super.value > 4096) {
                super.value = 4096;
            }
        }
        else {
            super.value = this.defvalue;
        }
        this.clockxlate();
    }
    
    public void add(final clockable w, final int v) {
        this.ws[this.wn] = w;
        this.vs[this.wn] = v;
        ++this.wn;
        if (this.wn >= 4) {
            --this.wn;
            this.sp("bnet overflow\n");
        }
    }
}
