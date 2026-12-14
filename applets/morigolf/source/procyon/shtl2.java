// 
// Decompiled by Procyon v0.6.0
// 

public class shtl2 extends clockable
{
    bev b;
    int aval;
    int bval;
    int aval2;
    int bval2;
    int[] trig;
    int pixpermsec;
    int evalue2;
    
    int calcdur(final int dpix) {
        return dpix * this.pixpermsec / 1000;
    }
    
    public shtl2(final int _type, final int _pixpermsec, final int _ival1, final int _ival2) {
        (this.trig = new int[1])[0] = 0;
        this.pixpermsec = _pixpermsec;
        this.b = new bev(0, this.trig, 0, null, _type, this.calcdur(100), _type, 0, false, false);
        super.evalue = _ival1;
        this.bval = _ival1;
        this.aval = _ival1;
        this.evalue2 = _ival2;
        this.bval2 = _ival2;
        this.aval2 = _ival2;
    }
    
    public void clock(final long t, final GsOT ot) {
        this.b.clock(t, ot);
        super.evalue = this.b.evalue * (this.aval - this.bval) / 4096 + this.bval;
        this.evalue2 = this.b.evalue * (this.aval2 - this.bval2) / 4096 + this.bval2;
    }
    
    void goval(final int bv, final int bv2) {
        if (bv != this.aval) {
            this.b.terminate();
            this.aval = bv;
            this.bval = super.evalue;
            this.aval2 = bv2;
            this.bval2 = this.evalue2;
            this.trig[0] = 1;
            final int dur1 = this.calcdur(Math.abs(bv - super.evalue));
            final int dur2 = this.calcdur(Math.abs(bv2 - this.evalue2));
            this.b.settrise((dur1 + dur2) / 2);
        }
    }
}
