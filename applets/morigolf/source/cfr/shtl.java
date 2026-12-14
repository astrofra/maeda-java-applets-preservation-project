/*
 * Decompiled with CFR 0.152.
 */
public class shtl
extends clockable {
    bev b;
    int aval;
    int bval;
    int cval;
    int[] trig = new int[1];
    int pixpermsec;

    int calcdur(int dpix) {
        return dpix * this.pixpermsec / 1000;
    }

    public shtl(int _type, int _pixpermsec, int _ival) {
        this.trig[0] = 0;
        this.pixpermsec = _pixpermsec;
        this.b = new bev(0, this.trig, 0, null, _type, this.calcdur(100), _type, 0, false, false);
        this.bval = this.evalue = _ival;
        this.aval = this.evalue;
    }

    public void clock(long t, GsOT ot) {
        this.b.clock(t, ot);
        this.evalue = this.b.evalue * (this.aval - this.bval) / 4096 + this.bval;
    }

    void plus(int m) {
        this.goval(this.evalue + m);
    }

    void minus(int m) {
        this.goval(this.evalue - m);
    }

    void goval(int bv) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = this.evalue;
            this.trig[0] = 1;
            this.b.settrise(this.calcdur(Math.abs(bv - this.evalue)));
        }
    }

    void gofromtoval(int a, int bv) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = a;
            this.trig[0] = 1;
            this.b.settrise(this.calcdur(Math.abs(bv - a)));
        }
    }
}

