// 
// Decompiled by Procyon v0.6.0
// 

class tpack
{
    public float rot;
    public float tx;
    public float ty;
    public float sc;
    public boolean ref;
    public float refv;
    
    public void setvals(final float r, final float x, final float y, final float s) {
        this.rot = r;
        this.tx = x;
        this.ty = y;
        this.sc = s;
    }
    
    public void adjust() {
        this.ty -= 1000.0f;
    }
    
    public void calcrefv() {
        this.refv = (float)(this.ref ? -100 : 100);
    }
    
    tpack() {
        this.ref = false;
    }
}
