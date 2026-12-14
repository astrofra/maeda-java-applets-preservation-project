/*
 * Decompiled with CFR 0.152.
 */
public class alu
extends clockable {
    static final int aADD = 0;
    static final int aSUB = 1;
    static final int aMUL = 2;
    static final int aDIV = 3;
    static final int aONE = 4;
    int op;
    int ty;
    clockable cl;

    public alu(int _ty, int _op, clockable _cl) {
        this.op = _op;
        this.ty = _ty;
        this.cl = _cl;
    }

    public alu(clockable _cl) {
        this.ty = 4;
        this.cl = _cl;
    }

    public void clock(long t, GsOT ot) {
        if (!this.cl.autoclockedp) {
            this.cl.clock(t, ot);
        }
        switch (this.ty) {
            case 0: {
                this.evalue = this.cl.evalue + this.op;
                break;
            }
            case 1: {
                this.evalue = this.cl.evalue - this.op;
                break;
            }
            case 2: {
                this.evalue = this.cl.evalue * this.op;
                break;
            }
            case 3: {
                this.evalue = this.cl.evalue / this.op;
                break;
            }
            case 4: {
                this.evalue = (this.cl.evalue + 2048) / 4096;
                break;
            }
        }
    }
}

