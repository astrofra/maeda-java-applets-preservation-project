// 
// Decompiled by Procyon v0.6.0
// 

public class ptcl extends clockable
{
    static final int stWrap = 0;
    static final int stClip = 1;
    static final int stBounce = 2;
    bev eng1;
    int[] eng1p;
    bev eng2;
    int[] eng2p;
    long lastt;
    int type;
    int bumpdist;
    int val;
    int dval;
    int maxval;
    int minval;
    int damp;
    int weight;
    int sign1;
    int sign2;
    
    public void setweight(final int w) {
        this.weight = w;
        this.weight = 4096;
    }
    
    public void inits(final int _min, final int _max, final int cval, final int dper, final int _type, final int trise, final int tdecay, final boolean negadrivep, final int _damp) {
        this.eng1p[0] = 0;
        this.eng1 = new bev(0, this.eng1p, 0, null, 0, trise, 3, tdecay, true, true);
        this.eng2 = null;
        if (negadrivep) {
            this.eng2p[0] = 0;
            this.eng2 = new bev(0, this.eng2p, 0, null, 0, trise, 3, tdecay, true, true);
        }
        this.damp = _damp;
        this.maxval = _max;
        this.minval = _min;
        this.val = cval;
        this.weight = 4096;
        if (dper < 0) {
            this.dval = (this.maxval - this.minval) * (-dper * 4096 / 100) / 4096;
        }
        else {
            this.dval = dper;
        }
        this.bumpdist = (this.maxval - this.minval) / 50;
        this.lastt = -1L;
        this.type = _type;
    }
    
    public ptcl(final int _min, final int _max, final int cval, final int dper) {
        this.eng1p = new int[1];
        this.eng2p = new int[1];
        this.sign1 = 1;
        this.inits(_min, _max, cval, dper, this.sign2 = 1, 500, 1000, true, 5);
    }
    
    public ptcl(final int _min, final int _max, final int cval, final int dper, final int _type, final int trise, final int tdecay, final boolean negadrivep, final int _damp) {
        this.eng1p = new int[1];
        this.eng2p = new int[1];
        this.sign1 = 1;
        this.sign2 = 1;
        this.inits(_min, _max, cval, dper, _type, trise, tdecay, negadrivep, _damp);
    }
    
    public void clock(final long t, final GsOT ot) {
        if (this.lastt == -1L) {
            this.lastt = t;
        }
        final long dt = t - this.lastt;
        this.eng1.clock(t, ot);
        this.val += this.eng1.evalue * this.dval / 4096 / this.damp * this.sign1;
        if (this.eng2 != null) {
            this.eng2.clock(t, ot);
            this.val -= this.eng2.evalue * this.dval / 4096 / this.damp * this.sign2;
        }
        switch (this.type) {
            case 0: {
                if (this.val < this.minval) {
                    this.val = this.maxval - (this.minval - this.val);
                }
                if (this.val > this.maxval) {
                    this.val = this.minval + (this.val - this.maxval);
                    break;
                }
                break;
            }
            case 1: {
                if (this.val < this.minval) {
                    this.val = this.minval;
                }
                if (this.val > this.maxval) {
                    this.val = this.maxval;
                    break;
                }
                break;
            }
            case 2: {
                if (this.val < this.minval) {
                    this.sign1 = ((this.sign1 > 0) ? -1 : 1);
                    this.sign2 = -this.sign1;
                    this.val = this.minval + this.bumpdist;
                }
                if (this.val > this.maxval) {
                    this.sign1 = ((this.sign1 > 0) ? -1 : 1);
                    this.sign2 = -this.sign1;
                    this.val = this.maxval - this.bumpdist;
                    break;
                }
                break;
            }
        }
        super.evalue = this.val;
    }
    
    public int setval(final int v) {
        return this.val = v;
    }
    
    void posi() {
        this.eng1.adjall(4096);
        this.eng1p[0] = 1;
    }
    
    void neut() {
        this.eng1p[0] = (this.eng2p[0] = 0);
    }
    
    void nega() {
        this.eng2.adjall(4096);
        this.eng2p[0] = 1;
    }
    
    void posi(int amt) {
        if (amt == 0) {
            amt = 1;
        }
        this.eng1.adjall(amt);
        this.eng1p[0] = 1;
    }
    
    void nega(int amt) {
        if (amt == 0) {
            amt = 1;
        }
        this.eng2.adjall(amt);
        this.eng2p[0] = 1;
    }
}
