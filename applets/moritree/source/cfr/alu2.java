/*
 * Decompiled with CFR 0.152.
 */
public class alu2
extends alu {
    static final int aAVG = 8;
    static final int aMIN = 9;
    static final int aMAX = 10;
    clockable cl2;

    public alu2(int _ty, clockable _cl, clockable _cl2) {
        super(_ty, -1, _cl);
        this.cl2 = _cl2;
    }

    public void clock(long t, GsOT ot) {
        if (!this.cl.autoclockedp) {
            this.cl.clock(t, ot);
        }
        if (!this.cl2.autoclockedp) {
            this.cl2.clock(t, ot);
        }
        switch (this.ty) {
            case 0: {
                this.evalue = this.cl.evalue + this.cl2.evalue;
                break;
            }
            case 1: {
                this.evalue = this.cl.evalue - this.cl2.evalue;
                break;
            }
            case 2: {
                this.evalue = this.cl.evalue * this.cl2.evalue;
                break;
            }
            case 3: {
                this.evalue = this.cl.evalue / this.cl2.evalue;
                break;
            }
            case 8: {
                this.evalue = (this.cl.evalue + this.cl2.evalue) / 2;
                break;
            }
            case 9: {
                this.evalue = this.cl.evalue > this.cl2.evalue ? this.cl2.evalue : this.cl.evalue;
                break;
            }
            case 10: {
                this.evalue = this.cl.evalue < this.cl2.evalue ? this.cl2.evalue : this.cl.evalue;
                break;
            }
        }
    }
}

