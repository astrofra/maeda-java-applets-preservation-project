/*
 * Decompiled with CFR 0.152.
 */
class qu
extends clockable {
    int n;
    int[] v;
    int vs;
    int vgrow = 16;
    long lastt = 0L;
    long dt = 1000L;

    public void grow() {
        int[] nv = new int[this.v.length + this.vgrow];
        int i = 0;
        while (i < this.v.length) {
            nv[i] = this.v[i];
            ++i;
        }
        this.vs = this.v.length + this.vgrow;
        this.v = null;
        this.v = nv;
    }

    public boolean availp(long t) {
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
            int vv = this.v[0];
            int i = 1;
            while (i < this.n) {
                this.v[i - 1] = this.v[i];
                ++i;
            }
            --this.n;
            return vv;
        }
        return 0;
    }

    public void clr() {
        this.n = 0;
    }

    public void push(int p) {
        if (this.n >= this.v.length) {
            this.grow();
        }
        this.v[this.n] = p;
        ++this.n;
    }

    public qu() {
        this.n = 0;
        this.v = new int[this.vgrow];
        this.vs = this.vgrow;
    }

    public qu(long _dt) {
    }

    public int size() {
        return this.n;
    }
}

