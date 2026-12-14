// 
// Decompiled by Procyon v0.6.0
// 

class efloatsin
{
    long t;
    long dur;
    float a;
    float b;
    
    public efloatsin(final float a, final float b, final int n) {
        this.t = -1L;
        this.a = a;
        this.b = b;
        this.dur = n;
    }
    
    public float val() {
        if (this.t == -1L) {
            this.t = System.currentTimeMillis();
            return this.a;
        }
        return (float)((this.b - this.a) * Math.sin((System.currentTimeMillis() - this.t) * 2.0 * 3.141592653589793 / this.dur) + 0.0) + this.a;
    }
}
