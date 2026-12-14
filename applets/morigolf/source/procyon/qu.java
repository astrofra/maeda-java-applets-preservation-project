// 
// Decompiled by Procyon v0.6.0
// 

class qu extends clockable
{
    int n;
    int[] v;
    int vs;
    int vgrow;
    long lastt;
    long dt;
    
    public void grow() {
        final int[] nv = new int[this.v.length + this.vgrow];
        for (int i = 0; i < this.v.length; ++i) {
            nv[i] = this.v[i];
        }
        this.vs = this.v.length + this.vgrow;
        this.v = null;
        this.v = nv;
    }
    
    public boolean availp(final long t) {
        if (t - this.lastt > this.dt) {
            this.lastt = t;
            return this.n > 0;
        }
        return false;
    }
    
    public int get() {
        if (this.n > 0) {
            return this.v[0];
        }
        return -1234;
    }
    
    public int pop() {
        if (this.n > 0) {
            final int vv = this.v[0];
            for (int i = 1; i < this.n; ++i) {
                this.v[i - 1] = this.v[i];
            }
            --this.n;
            return vv;
        }
        return 0;
    }
    
    public void clr() {
        this.n = 0;
    }
    
    public void push(final int p) {
        if (this.n >= this.v.length) {
            this.grow();
        }
        this.v[this.n] = p;
        ++this.n;
    }
    
    public qu() {
        this.vgrow = 16;
        this.lastt = 0L;
        this.dt = 1000L;
        this.n = 0;
        this.v = new int[this.vgrow];
        this.vs = this.vgrow;
    }
    
    public qu(final long _dt) {
        this.vgrow = 16;
        this.lastt = 0L;
        this.dt = 1000L;
    }
    
    public int size() {
        return this.n;
    }
}
