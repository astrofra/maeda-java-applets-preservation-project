// 
// Decompiled by Procyon v0.6.0
// 

class eint
{
    long t;
    long dur;
    public boolean donep;
    int a;
    int b;
    
    public void rewind() {
        this.t = -1L;
        this.donep = false;
    }
    
    public eint(final int a, final int b, final int n) {
        this.t = -1L;
        this.donep = false;
        this.a = a;
        this.b = b;
        this.dur = n;
    }
    
    public int val() {
        if (this.t == -1L) {
            this.t = System.currentTimeMillis();
            return this.a;
        }
        final long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - this.t >= this.dur) {
            this.donep = true;
            return this.b;
        }
        return (int)((currentTimeMillis - this.t) * (this.b - this.a) / this.dur) + this.a;
    }
}
