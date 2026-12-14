/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class ab4
extends qus {
    int val = 0;
    int x;
    int y;
    int d;

    public ab4(int _x, int _y, int _dim) {
        this.x = _x;
        this.y = _y;
        this.d = _dim;
        if (qus.lastqus == null) {
            this.iconfig(1);
        } else {
            this.iacquire(qus.lastqus);
        }
        this.oconfig(1);
    }

    public void clockable(long t, GsOT ot) {
        boolean updatep = false;
        this.rcv(t);
        int nval = this.val + this.vi[0];
        if (nval != this.val) {
            updatep = true;
        }
        if (nval > 4) {
            this.vo[0] = 1;
            this.val = nval - 5;
            this.xmit();
        }
        if (updatep) {
            Graphics graphics = ot.g;
        }
    }
}

