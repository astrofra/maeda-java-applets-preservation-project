/*
 * Decompiled with CFR 0.152.
 */
class tpod
extends clocked {
    tqu tq;
    twrap ma;
    long bornt = -1L;
    long lifet;
    float[] a;
    float[] b;
    int cptype;
    int info;

    public tpod(long _lifet, int _cptype, float[] pack) {
        this.lifet = _lifet;
        this.cptype = _cptype;
        if (this.cptype == 2) {
            this.b = new float[pack.length];
            System.arraycopy(pack, 0, this.b, 0, pack.length);
        } else {
            this.b = pack;
        }
    }

    public boolean unbornp() {
        return this.bornt == -1L;
    }

    public void clock(long t) {
    }

    public float curphase(long nt) {
        if (this.bornt != -1L) {
            return (float)(nt - this.bornt) / (float)this.lifet;
        }
        return 0.0f;
    }

    public void birth(long nt) {
        this.bornt = nt;
        this.a = this.ma.acquirestate();
        switch (this.cptype) {
            case 3: {
                float[] bnew = new float[this.b.length];
                System.arraycopy(this.b, 0, bnew, 0, this.b.length);
                this.b = bnew;
                break;
            }
        }
        if (this.lifet < 0L) {
            double sum = 0.0;
            int i = 0;
            while (i < this.ma.len) {
                double db = this.a[i] - this.b[i];
                sum += db * db;
                ++i;
            }
            sum = Math.sqrt(sum);
            this.lifet = (long)(sum * 1000.0 / (double)(-this.lifet));
        }
    }

    public void expire() {
        System.arraycopy(this.b, 0, this.ma.a, 0, this.b.length);
        System.arraycopy(this.b, 0, this.a, 0, this.b.length);
    }

    public void acquireparentinfo(tqu _t) {
        this.tq = _t;
        this.ma = this.tq.ma;
    }
}

