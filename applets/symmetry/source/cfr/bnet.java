/*
 * Decompiled with CFR 0.152.
 */
public class bnet
extends clockable {
    static final int MAXNET = 4;
    clockable[] ws = new clockable[4];
    int[] vs = new int[4];
    int wn = 0;
    int defvalue;

    public bnet(int _defvalue) {
        this.defvalue = _defvalue;
    }

    public void clock(int t, GsOT ot) {
        if (this.wn != 0) {
            int tot = 0;
            int wtot = 0;
            int i = 0;
            while (i < this.wn) {
                int w = this.ws[i].evalue;
                tot += w * this.vs[i];
                wtot += w;
                ++i;
            }
            tot += (4096 - wtot / this.wn) * this.defvalue;
            this.value = tot /= 4096;
            if (this.value > 4096) {
                this.value = 4096;
            }
        } else {
            this.value = this.defvalue;
        }
        this.clockxlate();
    }

    public void add(clockable w, int v) {
        this.ws[this.wn] = w;
        this.vs[this.wn] = v;
        ++this.wn;
        if (this.wn >= 4) {
            --this.wn;
            this.sp("bnet overflow\n");
        }
    }
}

