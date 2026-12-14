/*
 * Decompiled with CFR 0.152.
 */
public class ctm2 {
    public float[] gctm = new float[9];
    int cp = 0;
    final int N = 16;
    public float[][] ctms = new float[16][9];
    public float[] scr1 = new float[9];
    public float[] scr2 = new float[9];

    public void init() {
        this.cp = 0;
        this.identityctm(this.gctm);
        this.CopyMat3x3(this.gctm, this.ctms[0]);
    }

    public ctm2() {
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

    void MultMat3x3(float[] a, float[] b, float[] dest) {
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

    void identityctm(float[] a) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void CopyMat3x3(float[] a, float[] b) {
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

    void MakeTranslationMatrix(float[] a, float dx, float dy) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = dx;
        a[7] = dy;
        a[8] = 1.0f;
    }

    void MakeScaleMatrix(float[] a, float sx, float sy) {
        a[0] = sx;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = sy;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void MakeRotationMatrix(float[] a, float theta) {
        float ct = (float)Math.cos(theta);
        float st = (float)Math.sin(theta);
        a[0] = ct;
        a[1] = st;
        a[2] = 0.0f;
        a[3] = -st;
        a[4] = ct;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    public float[] getctm() {
        float[] m = new float[9];
        this.CopyMat3x3(this.gctm, m);
        return m;
    }

    public float[] getctm(float[] m) {
        this.CopyMat3x3(this.gctm, m);
        return m;
    }

    public int r2d(double r) {
        return (int)(r * 180.0 / Math.PI + 0.5);
    }

    public double d2r(float d) {
        return (double)d * Math.PI / 180.0;
    }

    public void rotate(float rdeg) {
        this.MakeRotationMatrix(this.scr1, (float)((double)rdeg * Math.PI / 180.0 * (double)rdeg));
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }

    public void rotaterad(float rdeg) {
        this.MakeRotationMatrix(this.scr1, rdeg);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }

    public void translate(float dx, float dy) {
        this.MakeTranslationMatrix(this.scr1, dx, dy);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }

    public void identity() {
        this.identityctm(this.gctm);
    }

    public void scale(float sx, float sy) {
        this.MakeScaleMatrix(this.scr1, sx, sy);
        this.MultMat3x3(this.gctm, this.scr1, this.scr2);
        this.CopyMat3x3(this.scr2, this.gctm);
    }

    public int x(float x, float y) {
        return (int)(x * this.gctm[0] + y * this.gctm[3] + this.gctm[6] + 0.5f);
    }

    public float xf(float x, float y) {
        return (int)(x * this.gctm[0] + y * this.gctm[3] + this.gctm[6]);
    }

    public int xsc(float x) {
        return (int)(x * this.gctm[0] + 0.5f);
    }

    public int ysc(float x) {
        return (int)(x * this.gctm[4] + 0.5f);
    }

    public int y(float x, float y) {
        return (int)(x * this.gctm[1] + y * this.gctm[4] + this.gctm[7] + 0.5f);
    }

    public int yf(float x, float y) {
        return (int)(x * this.gctm[1] + y * this.gctm[4] + this.gctm[7]);
    }
}

