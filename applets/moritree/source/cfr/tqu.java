/*
 * Decompiled with CFR 0.152.
 */
class tqu
extends clocked {
    tpod[] tp;
    int tpn = 16;
    int tn;
    twrap ma;

    public tqu(twrap _ma) {
        this.ma = _ma;
        this.tp = new tpod[this.tpn];
        this.tn = 0;
    }

    public void add(tpod _t) {
        if (this.tn >= this.tpn) {
            tpod[] tp2 = new tpod[this.tpn * 2];
            System.arraycopy(this.tp, 0, tp2, 0, this.tpn);
            this.tpn *= 2;
            this.tp = tp2;
        }
        this.tp[this.tn++] = _t;
        _t.acquireparentinfo(this);
    }

    public void ffwd() {
        if (this.tn > 0) {
            tpod ct = this.tp[0];
            --this.tn;
            this.ma.reportexpired(true);
            System.arraycopy(this.tp, 1, this.tp, 0, this.tn);
        }
    }

    public float curphase(long nt) {
        if (this.tn > 0) {
            tpod ct = this.tp[0];
            return ct.curphase(nt);
        }
        return 0.0f;
    }

    public void purge() {
        this.tn = 0;
        this.ma.reportexpired(true);
        this.ma.emptyp = true;
    }

    public void clock(long t) {
        if (this.tn > 0) {
            tpod ct = this.tp[0];
            if (ct.unbornp()) {
                ct.birth(t);
            }
            if (t >= ct.bornt + ct.lifet) {
                ct.expire();
                --this.tn;
                this.ma.reportexpired(true);
                System.arraycopy(this.tp, 1, this.tp, 0, this.tn);
                if (this.tn > 0) {
                    this.ma.emptyp = false;
                }
            } else {
                ct.clock(t);
                this.ma.emptyp = false;
                this.ma.info = ct.info;
            }
        } else {
            this.ma.emptyp = true;
        }
    }
}

