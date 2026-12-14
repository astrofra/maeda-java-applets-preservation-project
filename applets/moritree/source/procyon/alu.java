// 
// Decompiled by Procyon v0.6.0
// 

public class alu extends clockable
{
    static final int aADD = 0;
    static final int aSUB = 1;
    static final int aMUL = 2;
    static final int aDIV = 3;
    static final int aONE = 4;
    int op;
    int ty;
    clockable cl;
    
    public alu(final int _ty, final int _op, final clockable _cl) {
        this.op = _op;
        this.ty = _ty;
        this.cl = _cl;
    }
    
    public alu(final clockable _cl) {
        this.ty = 4;
        this.cl = _cl;
    }
    
    public void clock(final long t, final GsOT ot) {
        if (!this.cl.autoclockedp) {
            this.cl.clock(t, ot);
        }
        switch (this.ty) {
            case 0: {
                super.evalue = this.cl.evalue + this.op;
                break;
            }
            case 1: {
                super.evalue = this.cl.evalue - this.op;
                break;
            }
            case 2: {
                super.evalue = this.cl.evalue * this.op;
                break;
            }
            case 3: {
                super.evalue = this.cl.evalue / this.op;
                break;
            }
            case 4: {
                super.evalue = (this.cl.evalue + 2048) / 4096;
                break;
            }
        }
    }
}
