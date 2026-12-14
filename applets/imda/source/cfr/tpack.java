/*
 * Decompiled with CFR 0.152.
 */
class tpack {
    public float rot;
    public float tx;
    public float ty;
    public float sc;
    public boolean ref = false;
    public float refv;

    public void setvals(float r, float x, float y, float s) {
        this.rot = r;
        this.tx = x;
        this.ty = y;
        this.sc = s;
    }

    public void adjust() {
        this.ty -= 1000.0f;
    }

    public void calcrefv() {
        this.refv = this.ref ? -100 : 100;
    }

    tpack() {
    }
}
