/*
 * Decompiled with CFR 0.152.
 */
public class leak
extends clockable {
    int lps;
    int lastt = -1;
    int lastsec = -1;
    int startt = 0;
    int hps = 1;
    int lasthps = 1;

    public leak(int leakpersec) {
        this.lps = leakpersec;
    }

    public void clock(int t, GsOT g) {
        int tsec = t / 1000;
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
        this.evalue = this.lps / this.lasthps;
    }
}

