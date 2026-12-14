/*
 * Decompiled with CFR 0.152.
 */
public class extd
extends clockable {
    static int mx;
    static int my;
    static int mb;
    static final int eMX = 0;
    static final int eMY = 1;
    static final int eMB = 2;
    int op;
    int ty;
    clockable cl;
    int postmul = 1;

    public extd(int _ty) {
        this.ty = _ty;
    }

    public extd(int _ty, int pm) {
        this.ty = _ty;
        this.postmul = pm;
    }

    public void clock(int t, GsOT ot) {
        switch (this.ty) {
            case 0: {
                this.evalue = mx;
                break;
            }
            case 1: {
                this.evalue = my;
                break;
            }
            case 2: {
                this.evalue = mb;
                break;
            }
        }
        this.evalue = this.evalue * this.postmul / 4096;
    }
}

