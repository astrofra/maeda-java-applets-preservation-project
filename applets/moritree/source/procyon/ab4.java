import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class ab4 extends qus
{
    int val;
    int x;
    int y;
    int d;
    
    public ab4(final int _x, final int _y, final int _dim) {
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
        if (nval > 4) {
            super.vo[0] = 1;
            this.val = nval - 5;
            this.xmit();
        }
        if (updatep) {
            final Graphics g = ot.g;
        }
    }
}
