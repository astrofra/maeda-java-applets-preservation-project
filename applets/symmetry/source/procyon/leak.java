// 
// Decompiled by Procyon v0.6.0
// 

public class leak extends clockable
{
    int lps;
    int lastt;
    int lastsec;
    int startt;
    int hps;
    int lasthps;
    
    public leak(final int leakpersec) {
        this.lastt = -1;
        this.lastsec = -1;
        this.startt = 0;
        this.hps = 1;
        this.lasthps = 1;
        this.lps = leakpersec;
    }
    
    public void clock(final int t, final GsOT g) {
        final int tsec = t / 1000;
        if (this.lastt == -1) {
            this.lastt = t;
            this.lastsec = tsec;
            this.hps = 0;
        }
        if (tsec > this.lastsec) {
            this.startt = t;
            this.lasthps = (this.hps + this.lasthps) / 2;
            this.hps = 0;
            this.lastsec = tsec;
        }
        ++this.hps;
        if (this.lasthps < 1) {
            this.lasthps = 1;
        }
        super.evalue = this.lps / this.lasthps;
    }
}
