// 
// Decompiled by Procyon v0.6.0
// 

public class shtl extends clockable
{
    bev b;
    int aval;
    int bval;
    int cval;
    int[] trig;
    int pixpermsec;
    
    int calcdur(final int dpix) {
        return dpix * this.pixpermsec / 1000;
    }
    
    public shtl(final int _type, final int _pixpermsec, final int _ival) {
        (this.trig = new int[1])[0] = 0;
        this.pixpermsec = _pixpermsec;
        this.b = new bev(0, this.trig, 0, null, _type, this.calcdur(100), _type, 0, false, false);
        super.evalue = _ival;
        this.bval = _ival;
        this.aval = _ival;
    }
    
    public void clock(final long t, final GsOT ot) {
        this.b.clock(t, ot);
        super.evalue = this.b.evalue * (this.aval - this.bval) / 4096 + this.bval;
    }
    
    void plus(final int m) {
        this.goval(super.evalue + m);
    }
    
    void minus(final int m) {
        this.goval(super.evalue - m);
    }
    
    void goval(final int bv) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = super.evalue;
            this.trig[0] = 1;
            this.b.settrise(this.calcdur(Math.abs(bv - super.evalue)));
        }
    }
    
    void gofromtoval(final int a, final int bv) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = a;
            this.trig[0] = 1;
            this.b.settrise(this.calcdur(Math.abs(bv - a)));
        }
    }
}
