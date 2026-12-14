/*
 * Decompiled with CFR 0.152.
 */
class eint {
    long t = -1L;
    long dur;
    public boolean donep = false;
    int a;
    int b;

    public void rewind() {
        this.t = -1L;
        this.donep = false;
    }

    public eint(int n, int n2, int n3) {
        this.a = n;
        this.b = n2;
        this.dur = n3;
    }

    public int val() {
        if (this.t == -1L) {
            this.t = System.currentTimeMillis();
            return this.a;
        }
        long l = System.currentTimeMillis();
        if (l - this.t >= this.dur) {
            this.donep = true;
            return this.b;
        }
        return (int)((l - this.t) * (long)(this.b - this.a) / this.dur) + this.a;
    }
}
