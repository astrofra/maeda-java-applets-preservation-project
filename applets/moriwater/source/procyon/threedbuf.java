// 
// Decompiled by Procyon v0.6.0
// 

public class threedbuf
{
    static final int nmstack = 10;
    float[][] m;
    float[][] scr;
    float[][] mx;
    float[] newv;
    float[] scrv;
    float[] curv;
    float[] v0;
    float[] v1;
    float[] v2p;
    float[] v3;
    float[] curv2;
    float[] curv3;
    float[][][] mstack;
    int mst;
    float[] scrf;
    static float penx;
    static float peny;
    static float startx;
    static float starty;
    static float penz;
    boolean gpersp;
    static float ppt;
    static float ppb;
    int pzc;
    float plainpenz;
    
    static {
        threedbuf.ppt = 2000.0f;
        threedbuf.ppb = 3100.0f;
    }
    
    void push3() {
        if (this.mst == 10) {
            System.err.println("3d Stack overflow...\n");
            return;
        }
        this.copymx3(this.mstack[this.mst], this.m);
        ++this.mst;
        this.copymx3(this.mstack[this.mst], this.m);
    }
    
    void pop3() {
        --this.mst;
        if (this.mst < 0) {
            return;
        }
        this.copymx3(this.m, this.mstack[this.mst]);
    }
    
    void makeidentity3(final float[][] a) {
        for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < 4; ++j) {
                if (i == j) {
                    a[i][j] = 1.0f;
                }
                else {
                    a[i][j] = 0.0f;
                }
            }
        }
    }
    
    void copyv3(final float[] b, final float[] a) {
        for (int i = 0; i < 4; ++i) {
            b[i] = a[i];
        }
    }
    
    void copymx3(final float[][] b, final float[][] a) {
        for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < 4; ++j) {
                b[i][j] = a[i][j];
            }
        }
    }
    
    void matSetRow3(final float[][] a, final int j, final float x, final float y, final float z, final float d) {
        a[j][0] = x;
        a[j][1] = y;
        a[j][2] = z;
        a[j][3] = d;
    }
    
    double d2r(final double a) {
        return a * 3.141592653589793 / 180.0;
    }
    
    void rotate3(final float a, final float b, final float c) {
        final float sina = (float)Math.sin(this.d2r(a));
        final float sinb = (float)Math.sin(this.d2r(b));
        final float sinc = (float)Math.sin(this.d2r(c));
        final float cosa = (float)Math.cos(this.d2r(a));
        final float cosb = (float)Math.cos(this.d2r(b));
        final float cosc = (float)Math.cos(this.d2r(c));
        this.matSetRow3(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow3(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow3(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow3(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void rotaterad3(final float a, final float b, final float c) {
        final float sina = (float)Math.sin(a);
        final float sinb = (float)Math.sin(b);
        final float sinc = (float)Math.sin(c);
        final float cosa = (float)Math.cos(a);
        final float cosb = (float)Math.cos(b);
        final float cosc = (float)Math.cos(c);
        this.matSetRow3(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow3(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow3(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow3(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void append3(final float[][] mat) {
        this.multmx3b(this.mx, this.m, mat);
        this.copymx3(this.m, this.mx);
    }
    
    void scale3(final float x, final float y, final float z) {
        this.makeidentity3(this.scr);
        this.scr[0][0] = x;
        this.scr[1][1] = y;
        this.scr[2][2] = z;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void rotate3(final float v1, final float v2, final float v3, final float dalpha) {
        final double alpha = this.d2r(dalpha);
        final double theta = Math.atan2(v2, v1);
        final double phi = Math.atan2(Math.sqrt(v1 * v1 + v2 * v2), v3);
        final float a1 = v1;
        final float a2 = v2;
        final float a3 = v3;
        final float cosPhi = (float)Math.cos(phi);
        final float sinPhi = (float)Math.sin(phi);
        final float cosPhi2 = cosPhi * cosPhi;
        final float sinPhi2 = sinPhi * sinPhi;
        final float cosTheta = (float)Math.cos(theta);
        final float sinTheta = (float)Math.sin(theta);
        final float cosTheta2 = cosTheta * cosTheta;
        final float sinTheta2 = sinTheta * sinTheta;
        final float cosAlpha = (float)Math.cos(alpha);
        final float sinAlpha = (float)Math.sin(alpha);
        final float c = 1.0f - cosAlpha;
        final float r11 = cosTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * sinTheta2;
        final float r12 = sinAlpha * cosPhi + c * sinPhi2 * cosTheta * sinTheta;
        final float r13 = sinPhi * (cosPhi * cosTheta * c - sinAlpha * sinTheta);
        final float r14 = sinPhi2 * cosTheta * sinTheta * c - sinAlpha * cosPhi;
        final float r15 = sinTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * cosTheta2;
        final float r16 = sinPhi * (cosPhi * sinTheta * c + sinAlpha * cosTheta);
        final float r17 = sinPhi * (cosPhi * cosTheta * c + sinAlpha * sinTheta);
        final float r18 = sinPhi * (cosPhi * sinTheta * c - sinAlpha * cosTheta);
        final float r19 = cosAlpha * sinPhi2 + cosPhi2;
        final float r20 = a1 - a1 * r11 - a2 * r14 - a3 * r17;
        final float r21 = a2 - a1 * r12 - a2 * r15 - a3 * r18;
        final float r22 = a3 - a1 * r13 - a2 * r16 - a3 * r19;
        this.makeidentity3(this.scr);
        this.scr[0][0] = r11;
        this.scr[0][1] = r14;
        this.scr[0][2] = r17;
        this.scr[0][3] = r20;
        this.scr[1][0] = r12;
        this.scr[1][1] = r15;
        this.scr[1][2] = r18;
        this.scr[1][3] = r21;
        this.scr[2][0] = r13;
        this.scr[2][1] = r16;
        this.scr[2][2] = r19;
        this.scr[2][3] = r22;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void translate3(final float x, final float y, final float z) {
        this.makeidentity3(this.scr);
        this.scr[0][3] = x;
        this.scr[1][3] = y;
        this.scr[2][3] = z;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void xforma3(final float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
    }
    
    void xformb3(final float[] v, final float[] dest) {
        dest[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        dest[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        dest[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        dest[3] = 1.0f;
    }
    
    void xformcp3(final float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
        this.copyv3(v, this.newv);
    }
    
    void swap(final float[] a, final float[] b) {
        System.arraycopy(a, 0, this.scrf, 0, 4);
        System.arraycopy(b, 0, a, 0, 4);
        System.arraycopy(this.scrf, 0, b, 0, 4);
    }
    
    void zsort(final float[][] v) {
        final int num_members = v.length;
        final float[][] v2 = v;
        if (num_members < 2) {
            return;
        }
        int r = num_members - 1;
        int lp;
        int l = lp = r / 2 + 1;
        int rp = r;
        while (true) {
            if (l >= 1) {
                --l;
                --lp;
            }
            else {
                try {
                    this.swap(v[rp], v[lp]);
                    if (--r == 1) {
                        break;
                    }
                }
                catch (final Exception ex) {}
                --rp;
            }
            int jp;
            int j = jp = l;
            while (j * 2 <= r) {
                j *= 2;
                final int ip = jp;
                if ((jp = j) < r) {
                    final int kp = jp + 1;
                    if (v[jp][2] < v[kp][2]) {
                        ++j;
                        jp = kp;
                    }
                }
                if (v[ip][2] >= v[jp][2]) {
                    break;
                }
                this.swap(v[ip], v[jp]);
            }
        }
    }
    
    void xformpts3(final float[][] v, final float[][] dest) {
        for (int i = 0; i < v.length; ++i) {
            v[i][3] = 0.0f;
            this.xformb3(v[i], dest[i]);
            dest[i][3] = (float)i;
        }
        this.zsort(dest);
    }
    
    void setpersp(final boolean val) {
        this.gpersp = val;
    }
    
    void setperspvals(final float num, final float den) {
        threedbuf.ppt = num;
        threedbuf.ppb = den;
    }
    
    public float[] getperspvals() {
        final float[] d = { threedbuf.ppt, threedbuf.ppb };
        return d;
    }
    
    void setpparams(final float top, final float bot) {
        threedbuf.ppt = top;
        threedbuf.ppb = bot;
    }
    
    float zsc(final float[] curv) {
        return this.gpersp ? ((curv[2] + threedbuf.ppt) / threedbuf.ppb) : 1.0f;
    }
    
    float getx(final float x, final float y, final float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.curv[0] * this.zsc(this.curv);
    }
    
    float gety(final float x, final float y, final float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.curv[1] * this.zsc(this.curv);
    }
    
    float getz(final float x, final float y, final float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.zsc(this.curv);
    }
    
    float getpenz() {
        return threedbuf.penz;
    }
    
    void multmx3(final float[][] c, final float[][] a, final float[][] b) {
        for (int j = 0; j < 4; ++j) {
            for (int i = 0; i < 4; ++i) {
                float sum = 0.0f;
                for (int m = 0; m < 4; ++m) {
                    sum += b[m][j] * a[i][m];
                }
                c[i][j] = sum;
            }
        }
    }
    
    void multmx3b(final float[][] c, final float[][] a, final float[][] b) {
        for (int j = 0; j < 4; ++j) {
            for (int i = 0; i < 4; ++i) {
                float sum = 0.0f;
                for (int m = 0; m < 4; ++m) {
                    sum += a[m][j] * b[i][m];
                }
                c[i][j] = sum;
            }
        }
    }
    
    boolean persp3dp() {
        return this.gpersp;
    }
    
    public void sp(final String s) {
        System.err.println(s);
    }
    
    public void reset() {
        this.makeidentity3(this.m);
        for (int i = 0; i < 10; ++i) {
            this.makeidentity3(this.mstack[i]);
        }
        this.mst = 0;
    }
    
    public threedbuf(final boolean persp) {
        this.m = new float[4][4];
        this.scr = new float[4][4];
        this.mx = new float[4][4];
        this.newv = new float[4];
        this.scrv = new float[4];
        this.curv = new float[4];
        this.v0 = new float[4];
        this.v1 = new float[4];
        this.v2p = new float[4];
        this.v3 = new float[4];
        this.curv2 = new float[4];
        this.curv3 = new float[4];
        this.mstack = new float[10][4][4];
        this.mst = 0;
        this.scrf = new float[4];
        this.gpersp = false;
        this.pzc = 0;
        this.gpersp = persp;
        this.makeidentity3(this.m);
        for (int i = 0; i < 10; ++i) {
            this.makeidentity3(this.mstack[i]);
        }
        this.mst = 0;
        System.err.println("*** 3d initted\n");
    }
}
