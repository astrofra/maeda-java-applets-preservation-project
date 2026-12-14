/*
 * Decompiled with CFR 0.152.
 */
public class pair
extends clockable {
    float[] gctm = null;
    clockable cl1;
    clockable cl2;
    int evalue2;

    public pair(clockable _cl1, clockable _cl2) {
        this.cl1 = _cl1;
        this.cl2 = _cl2;
    }

    void setctm(float[] m) {
        this.gctm = m;
    }

    public void clock(int t, GsOT g) {
        this.clkcheck(this.cl1, t, g);
        this.clkcheck(this.cl2, t, g);
        int x = this.cl1.evalue;
        int y = this.cl2.evalue;
        if (this.gctm == null) {
            this.evalue = x;
            this.evalue2 = y;
        } else {
            this.evalue = (int)((float)x * this.gctm[0] + (float)y * this.gctm[3] + this.gctm[6] + 0.5f);
            this.evalue2 = (int)((float)x * this.gctm[1] + (float)y * this.gctm[4] + this.gctm[7] + 0.5f);
        }
    }
}

