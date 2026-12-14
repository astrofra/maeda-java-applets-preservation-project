/*
 * Decompiled with CFR 0.152.
 */
public class shtl2
extends clockable {
    bev b;
    int aval;
    int bval;
    int aval2;
    int bval2;
    int[] trig = new int[1];
    int pixpermsec;
    int evalue2;

    int calcdur(int dpix) {
        return dpix * this.pixpermsec / 1000;
    }

    public shtl2(int _type, int _pixpermsec, int _ival1, int _ival2) {
        this.trig[0] = 0;
        this.pixpermsec = _pixpermsec;
        this.b = new bev(0, this.trig, 0, null, _type, this.calcdur(100), _type, 0, false, false);
        this.bval = this.evalue = _ival1;
        this.aval = this.evalue;
        this.bval2 = this.evalue2 = _ival2;
        this.aval2 = this.evalue2;
    }

    public void clock(long t, GsOT ot) {
        this.b.clock(t, ot);
        this.evalue = this.b.evalue * (this.aval - this.bval) / 4096 + this.bval;
        this.evalue2 = this.b.evalue * (this.aval2 - this.bval2) / 4096 + this.bval2;
    }

    void goval(int bv, int bv2) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = this.evalue;
            this.aval2 = bv2;
            this.bval2 = this.evalue2;
            this.trig[0] = 1;
            int dur1 = this.calcdur(Math.abs(bv - this.evalue));
            int dur2 = this.calcdur(Math.abs(bv2 - this.evalue2));
            this.b.settrise((dur1 + dur2) / 2);
        }
    }
}

