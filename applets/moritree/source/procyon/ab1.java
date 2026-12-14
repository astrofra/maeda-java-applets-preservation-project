// 
// Decompiled by Procyon v0.6.0
// 

class ab1 extends qus
{
    int val;
    int x;
    int y;
    int d;
    
    public ab1(final int _x, final int _y, final int _dim) {
        this.val = 0;
        this.x = _x;
        this.y = _y;
        this.d = _dim;
        if (qus.lastqus == null) {
            this.iconfig(1);
        }
        else {
            this.iacquire(qus.lastqus);
        }
        this.oconfig(1);
    }
    
    public void clockable(final long t, final GsOT ot) {
        boolean updatep = false;
        this.rcv(t);
        final int nval = this.val + super.vi[0];
        if (nval != this.val) {
            updatep = true;
        }
        if (nval > 1) {
            super.vo[0] = 1;
            this.val = nval - 1;
            this.xmit();
        }
    }
}
