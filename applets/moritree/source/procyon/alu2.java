// 
// Decompiled by Procyon v0.6.0
// 

public class alu2 extends alu
{
    static final int aAVG = 8;
    static final int aMIN = 9;
    static final int aMAX = 10;
    clockable cl2;
    
    public alu2(final int _ty, final clockable _cl, final clockable _cl2) {
        super(_ty, -1, _cl);
        this.cl2 = _cl2;
    }
    
    public void clock(final long t, final GsOT ot) {
        if (!super.cl.autoclockedp) {
            super.cl.clock(t, ot);
        }
        if (!this.cl2.autoclockedp) {
            this.cl2.clock(t, ot);
        }
        switch (super.ty) {
            case 0: {
                super.evalue = super.cl.evalue + this.cl2.evalue;
                break;
            }
            case 1: {
                super.evalue = super.cl.evalue - this.cl2.evalue;
                break;
            }
            case 2: {
                super.evalue = super.cl.evalue * this.cl2.evalue;
                break;
            }
            case 3: {
                super.evalue = super.cl.evalue / this.cl2.evalue;
                break;
            }
            case 8: {
                super.evalue = (super.cl.evalue + this.cl2.evalue) / 2;
                break;
            }
            case 9: {
                super.evalue = ((super.cl.evalue > this.cl2.evalue) ? this.cl2.evalue : super.cl.evalue);
                break;
            }
            case 10: {
                super.evalue = ((super.cl.evalue < this.cl2.evalue) ? this.cl2.evalue : super.cl.evalue);
                break;
            }
        }
    }
}
