// 
// Decompiled by Procyon v0.6.0
// 

public class loon extends clockable
{
    bev eng1;
    int[] eng1p;
    bev eng2;
    int[] eng2p;
    long lastt;
    int type;
    int val;
    int dval;
    int maxval;
    int minval;
    boolean breathreqp;
    int startdefl;
    int startinfl;
    int decayspeed;
    int diffval;
    int deflspeed;
    
    public loon(final int _min, final int _max, final int cval, final int dper, final int sp) {
        this.eng1p = new int[1];
        this.eng2p = new int[1];
        this.eng1p[0] = 0;
        this.eng1 = new bev(0, this.eng1p, 0, null, 3, 250, 3, 0, false, true);
        this.eng2p[0] = 0;
        (this.eng2 = new bev(0, this.eng2p, 0, null, 0, 1000, 3, 0, false, true)).setstate(-1L, 2, 0, 0);
        this.maxval = _max;
        this.minval = _min;
        this.val = cval;
        this.diffval = this.maxval - this.minval;
        this.deflspeed = sp;
        if (dper < 0) {
            this.dval = this.diffval * (-dper * 4096 / 100) / 4096;
        }
        else {
            this.dval = dper;
        }
        this.lastt = -1L;
        this.breathreqp = false;
    }
    
    void breath() {
        if (this.eng1.state == 0) {
            this.breathreqp = true;
        }
    }
    
    public void clock(final long t, final GsOT ot) {
        if (this.lastt == -1L) {
            this.lastt = t;
        }
        final int st = this.eng1.state;
        if (this.breathreqp) {
            this.eng1p[0] = 1;
            this.eng1.clock(t, ot);
            this.eng2.clock(t, ot);
            this.eng1p[0] = 0;
            this.breathreqp = false;
            this.startinfl = this.val;
        }
        else {
            this.eng1.clock(t, ot);
            this.eng2.clock(t, ot);
        }
        switch (st) {
            case 2: {
                this.eng2.setstate(t, 2);
                this.eng2.setprops(0, 0, 0, this.val * this.deflspeed / this.diffval, false, false);
                this.eng1.setstate(t, 0);
                this.startdefl = this.val;
                break;
            }
            case 1: {
                this.val = this.startinfl + this.eng1.evalue * this.dval / 4096;
                break;
            }
            case -1:
            case 0: {
                this.val = this.eng2.evalue * this.startdefl / 4096;
                break;
            }
        }
        if (this.val > this.maxval) {
            this.val = this.maxval;
        }
        else if (this.val < this.minval) {
            this.val = this.minval;
        }
        super.evalue = this.val;
    }
}
