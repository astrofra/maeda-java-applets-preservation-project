// 
// Decompiled by Procyon v0.6.0
// 

public class ctm2
{
    public float[] gctm;
    int cp;
    final int N = 16;
    public float[][] ctms;
    public float[] scr1;
    public float[] scr2;
    
    public void init() {
        this.cp = 0;
        this.identityctm(this.gctm);
        this.CopyMat3x3(this.gctm, this.ctms[0]);
    }
    
    public ctm2() {
        this.gctm = new float[9];
        this.cp = 0;
        this.ctms = new float[16][9];
        this.scr1 = new float[9];
        this.scr2 = new float[9];
        this.init();
    }
    
    public void push() {
        if (this.cp >= 16) {
            return;
        }
        this.CopyMat3x3(this.gctm, this.ctms[this.cp]);
        ++this.cp;
        this.CopyMat3x3(this.gctm, this.ctms[this.cp]);
    }
    
    public void pop() {
        --this.cp;
        if (this.cp < 0) {
            return;
        }
        this.CopyMat3x3(this.ctms[this.cp], this.gctm);
    }
    
    void MultMat3x3(final float[] a, final float[] b, final float[] dest) {
        dest[0] = a[0] * b[0] + a[1] * b[3] + a[2] * b[6];
        dest[1] = a[0] * b[1] + a[1] * b[4] + a[2] * b[7];
        dest[2] = 0.0f;
        dest[3] = a[3] * b[0] + a[4] * b[3] + a[5] * b[6];
        dest[4] = a[3] * b[1] + a[4] * b[4] + a[5] * b[7];
        dest[5] = 0.0f;
        dest[6] = a[6] * b[0] + a[7] * b[3] + a[8] * b[6];
        dest[7] = a[6] * b[1] + a[7] * b[4] + a[8] * b[7];
        dest[8] = 1.0f;
    }
    
    void identityctm(final float[] a) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[3] = (a[2] = 0.0f);
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[7] = (a[6] = 0.0f);
        a[8] = 1.0f;
    }
    
    void CopyMat3x3(final float[] a, final float[] b) {
        b[0] = a[0];
        b[1] = a[1];
        b[2] = a[2];
        b[3] = a[3];
        b[4] = a[4];
        b[5] = a[5];
        b[6] = a[6];
        b[7] = a[7];
        b[8] = a[8];
    }
    
    void MakeTranslationMatrix(final float[] a, final float dx, final float dy) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[3] = (a[2] = 0.0f);
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = dx;
        a[7] = dy;
        a[8] = 1.0f;
    }
    
    void MakeScaleMatrix(final float[] a, final float sx, final float sy) {
        a[0] = sx;
        a[1] = 0.0f;
        a[3] = (a[2] = 0.0f);
        a[4] = sy;
        a[5] = 0.0f;
        a[7] = (a[6] = 0.0f);
        a[8] = 1.0f;
    }
    
    void MakeRotationMatrix(final float[] a, final float theta) {
        final float ct = (float)Math.cos(theta);
        final float st = (float)Math.sin(theta);
        a[0] = ct;
        a[1] = st;
        a[2] = 0.0f;
        a[3] = -st;
        a[4] = ct;
        a[5] = 0.0f;
        a[7] = (a[6] = 0.0f);
        a[8] = 1.0f;
    }
    
    public float[] getctm() {
        final float[] m = new float[9];
        this.CopyMat3x3(this.gctm, m);
        return m;
    }
    
    public float[] getctm(final float[] m) {
        this.CopyMat3x3(this.gctm, m);
        return m;
    }
    
    public int r2d(final double r) {
        return (int)(r * 180.0 / 3.141592653589793 + 0.5);
    }
    
    public double d2r(final float d) {
        return d * 3.141592653589793 / 180.0;
    }
    
    public void rotate(final float rdeg) {
        this.MakeRotationMatrix(this.scr1, (float)(rdeg * 3.141592653589793 / 180.0 * rdeg));
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }
    
    public void rotaterad(final float rdeg) {
        this.MakeRotationMatrix(this.scr1, rdeg);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }
    
    public void translate(final float dx, final float dy) {
        this.MakeTranslationMatrix(this.scr1, dx, dy);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }
    
    public void identity() {
        this.identityctm(this.gctm);
    }
    
    public void scale(final float sx, final float sy) {
        this.MakeScaleMatrix(this.scr1, sx, sy);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }
    
    public int x(final float x, final float y) {
        return (int)(x * this.gctm[0] + y * this.gctm[3] + this.gctm[6] + 0.5f);
    }
    
    public float xf(final float x, final float y) {
        return (float)(int)(x * this.gctm[0] + y * this.gctm[3] + this.gctm[6]);
    }
    
    public int xsc(final float x) {
        return (int)(x * this.gctm[0] + 0.5f);
    }
    
    public int ysc(final float x) {
        return (int)(x * this.gctm[4] + 0.5f);
    }
    
    public int y(final float x, final float y) {
        return (int)(x * this.gctm[1] + y * this.gctm[4] + this.gctm[7] + 0.5f);
    }
    
    public int yf(final float x, final float y) {
        return (int)(x * this.gctm[1] + y * this.gctm[4] + this.gctm[7]);
    }
}
