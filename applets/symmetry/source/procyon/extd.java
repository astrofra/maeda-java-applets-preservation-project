// 
// Decompiled by Procyon v0.6.0
// 

public class extd extends clockable
{
    static int mx;
    static int my;
    static int mb;
    static final int eMX = 0;
    static final int eMY = 1;
    static final int eMB = 2;
    int op;
    int ty;
    clockable cl;
    int postmul;
    
    public extd(final int _ty) {
        this.postmul = 1;
        this.ty = _ty;
    }
    
    public extd(final int _ty, final int pm) {
        this.postmul = 1;
        this.ty = _ty;
        this.postmul = pm;
    }
    
    public void clock(final int t, final GsOT ot) {
        switch (this.ty) {
            case 0: {
                super.evalue = extd.mx;
                break;
            }
            case 1: {
                super.evalue = extd.my;
                break;
            }
            case 2: {
                super.evalue = extd.mb;
                break;
            }
        }
        super.evalue = super.evalue * this.postmul / 4096;
    }
}
