/*
 * Decompiled with CFR 0.152.
 */
class efloatsin {
    long t = -1L;
    long dur;
    float a;
    float b;

    public efloatsin(float f, float f2, int n) {
        this.a = f;
        this.b = f2;
        this.dur = n;
    }

    public float val() {
        if (this.t == -1L) {
            this.t = System.currentTimeMillis();
            return this.a;
        }
        long l = System.currentTimeMillis();
        long l2 = l - this.t;
        double d = (double)l2 * 2.0 * Math.PI / (double)this.dur;
        return (float)((double)(this.b - this.a) * Math.sin(d) + 0.0) + this.a;
    }
}
