// 
// Decompiled by Procyon v0.6.0
// 

class tpod extends clocked
{
    tqu tq;
    twrap ma;
    long bornt;
    long lifet;
    float[] a;
    float[] b;
    int cptype;
    int info;
    
    public tpod(final long _lifet, final int _cptype, final float[] pack) {
        this.bornt = -1L;
        this.lifet = _lifet;
        this.cptype = _cptype;
        if (this.cptype == 2) {
            System.arraycopy(pack, 0, this.b = new float[pack.length], 0, pack.length);
        }
        else {
            this.b = pack;
        }
    }
    
    public boolean unbornp() {
        return this.bornt == -1L;
    }
    
    public void clock(final long t) {
    }
    
    public float curphase(final long nt) {
        if (this.bornt != -1L) {
            return (nt - this.bornt) / (float)this.lifet;
        }
        return 0.0f;
    }
    
    public void birth(final long nt) {
        this.bornt = nt;
        this.a = this.ma.acquirestate();
        switch (this.cptype) {
            case 3: {
                final float[] bnew = new float[this.b.length];
                System.arraycopy(this.b, 0, bnew, 0, this.b.length);
                this.b = bnew;
                break;
            }
        }
        if (this.lifet < 0L) {
            double sum = 0.0;
            for (int i = 0; i < this.ma.len; ++i) {
                final double db = this.a[i] - this.b[i];
                sum += db * db;
            }
            sum = Math.sqrt(sum);
            this.lifet = (long)(sum * 1000.0 / -this.lifet);
        }
    }
    
    public void expire() {
        System.arraycopy(this.b, 0, this.ma.a, 0, this.b.length);
        System.arraycopy(this.b, 0, this.a, 0, this.b.length);
    }
    
    public void acquireparentinfo(final tqu _t) {
        this.tq = _t;
        this.ma = this.tq.ma;
    }
}
