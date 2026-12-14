/*
 * Decompiled with CFR 0.152.
 */
public class threedbuf {
    static final int nmstack = 10;
    float[][] m = new float[4][4];
    float[][] scr = new float[4][4];
    float[][] mx = new float[4][4];
    float[] newv = new float[4];
    float[] scrv = new float[4];
    float[] curv = new float[4];
    float[] v0 = new float[4];
    float[] v1 = new float[4];
    float[] v2p = new float[4];
    float[] v3 = new float[4];
    float[] curv2 = new float[4];
    float[] curv3 = new float[4];
    float[][][] mstack = new float[10][4][4];
    int mst = 0;
    float[] scrf = new float[4];
    static float penx;
    static float peny;
    static float startx;
    static float starty;
    static float penz;
    boolean gpersp = false;
    static float ppt;
    static float ppb;
    int pzc = 0;
    float plainpenz;

    static {
        ppt = 2000.0f;
        ppb = 3100.0f;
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

    void makeidentity3(float[][] a) {
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < 4) {
                a[i][j] = i == j ? 1.0f : 0.0f;
                ++j;
            }
            ++i;
        }
    }

    void copyv3(float[] b, float[] a) {
        int i = 0;
        while (i < 4) {
            b[i] = a[i];
            ++i;
        }
    }

    void copymx3(float[][] b, float[][] a) {
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < 4) {
                b[i][j] = a[i][j];
                ++j;
            }
            ++i;
        }
    }

    void matSetRow3(float[][] a, int j, float x, float y, float z, float d) {
        a[j][0] = x;
        a[j][1] = y;
        a[j][2] = z;
        a[j][3] = d;
    }

    double d2r(double a) {
        return a * Math.PI / 180.0;
    }

    void rotate3(float a, float b, float c) {
        float sina = (float)Math.sin(this.d2r(a));
        float sinb = (float)Math.sin(this.d2r(b));
        float sinc = (float)Math.sin(this.d2r(c));
        float cosa = (float)Math.cos(this.d2r(a));
        float cosb = (float)Math.cos(this.d2r(b));
        float cosc = (float)Math.cos(this.d2r(c));
        this.matSetRow3(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow3(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow3(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow3(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }

    void rotaterad3(float a, float b, float c) {
        float sina = (float)Math.sin(a);
        float sinb = (float)Math.sin(b);
        float sinc = (float)Math.sin(c);
        float cosa = (float)Math.cos(a);
        float cosb = (float)Math.cos(b);
        float cosc = (float)Math.cos(c);
        this.matSetRow3(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow3(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow3(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow3(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }

    void append3(float[][] mat) {
        this.multmx3b(this.mx, this.m, mat);
        this.copymx3(this.m, this.mx);
    }

    void scale3(float x, float y, float z) {
        this.makeidentity3(this.scr);
        this.scr[0][0] = x;
        this.scr[1][1] = y;
        this.scr[2][2] = z;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }

    void rotate3(float v1, float v2, float v3, float dalpha) {
        double alpha = this.d2r(dalpha);
        double theta = Math.atan2(v2, v1);
        double phi = Math.atan2(Math.sqrt(v1 * v1 + v2 * v2), v3);
        float a1 = v1;
        float a2 = v2;
        float a3 = v3;
        float cosPhi = (float)Math.cos(phi);
        float sinPhi = (float)Math.sin(phi);
        float cosPhi2 = cosPhi * cosPhi;
        float sinPhi2 = sinPhi * sinPhi;
        float cosTheta = (float)Math.cos(theta);
        float sinTheta = (float)Math.sin(theta);
        float cosTheta2 = cosTheta * cosTheta;
        float sinTheta2 = sinTheta * sinTheta;
        float cosAlpha = (float)Math.cos(alpha);
        float sinAlpha = (float)Math.sin(alpha);
        float c = 1.0f - cosAlpha;
        float r11 = cosTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * sinTheta2;
        float r12 = sinAlpha * cosPhi + c * sinPhi2 * cosTheta * sinTheta;
        float r13 = sinPhi * (cosPhi * cosTheta * c - sinAlpha * sinTheta);
        float r21 = sinPhi2 * cosTheta * sinTheta * c - sinAlpha * cosPhi;
        float r22 = sinTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * cosTheta2;
        float r23 = sinPhi * (cosPhi * sinTheta * c + sinAlpha * cosTheta);
        float r31 = sinPhi * (cosPhi * cosTheta * c + sinAlpha * sinTheta);
        float r32 = sinPhi * (cosPhi * sinTheta * c - sinAlpha * cosTheta);
        float r33 = cosAlpha * sinPhi2 + cosPhi2;
        float r41 = a1 - a1 * r11 - a2 * r21 - a3 * r31;
        float r42 = a2 - a1 * r12 - a2 * r22 - a3 * r32;
        float r43 = a3 - a1 * r13 - a2 * r23 - a3 * r33;
        this.makeidentity3(this.scr);
        this.scr[0][0] = r11;
        this.scr[0][1] = r21;
        this.scr[0][2] = r31;
        this.scr[0][3] = r41;
        this.scr[1][0] = r12;
        this.scr[1][1] = r22;
        this.scr[1][2] = r32;
        this.scr[1][3] = r42;
        this.scr[2][0] = r13;
        this.scr[2][1] = r23;
        this.scr[2][2] = r33;
        this.scr[2][3] = r43;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }

    void translate3(float x, float y, float z) {
        this.makeidentity3(this.scr);
        this.scr[0][3] = x;
        this.scr[1][3] = y;
        this.scr[2][3] = z;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }

    void xforma3(float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
    }

    void xformb3(float[] v, float[] dest) {
        dest[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        dest[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        dest[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        dest[3] = 1.0f;
    }

    void xformcp3(float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
        this.copyv3(v, this.newv);
    }

    void swap(float[] a, float[] b) {
        System.arraycopy(a, 0, this.scrf, 0, 4);
        System.arraycopy(b, 0, a, 0, 4);
        System.arraycopy(this.scrf, 0, b, 0, 4);
    }

    /*
     * Unable to fully structure code
     */
    void zsort(float[][] v) {
        num_members = v.length;
        v0 = v;
        if (num_members < 2) {
            return;
        }
        r = num_members - 1;
        lp = l = r / 2 + 1;
        rp = r;
        block2: while (true) {
            if (l >= 1) {
                --lp;
            } else {
                try {
                    this.swap(v[rp], v[lp]);
                    if (--r == 1) {
                        break;
                    }
                }
                catch (Exception v0) {}
                --rp;
            }
            jp = j = --l;
            while (true) {
                if (j * 2 > r) continue block2;
                ip = jp;
                jp = j *= 2;
                if (j < r && v[jp][2] < v[kp = jp + 1][2]) {
                    ++j;
                    jp = kp;
                }
                if (v[ip][2] < v[jp][2]) ** break;
                continue block2;
                this.swap(v[ip], v[jp]);
            }
            break;
        }
    }

    void xformpts3(float[][] v, float[][] dest) {
        int i = 0;
        while (i < v.length) {
            v[i][3] = 0.0f;
            this.xformb3(v[i], dest[i]);
            dest[i][3] = i;
            ++i;
        }
        this.zsort(dest);
    }

    void setpersp(boolean val) {
        this.gpersp = val;
    }

    void setperspvals(float num, float den) {
        ppt = num;
        ppb = den;
    }

    public float[] getperspvals() {
        float[] d = new float[]{ppt, ppb};
        return d;
    }

    void setpparams(float top, float bot) {
        ppt = top;
        ppb = bot;
    }

    float zsc(float[] curv) {
        return this.gpersp ? (curv[2] + ppt) / ppb : 1.0f;
    }

    float getx(float x, float y, float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.curv[0] * this.zsc(this.curv);
    }

    float gety(float x, float y, float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.curv[1] * this.zsc(this.curv);
    }

    float getz(float x, float y, float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(this.curv, this.newv);
        return this.zsc(this.curv);
    }

    float getpenz() {
        return penz;
    }

    void multmx3(float[][] c, float[][] a, float[][] b) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                float sum = 0.0f;
                int m = 0;
                while (m < 4) {
                    sum += b[m][j] * a[i][m];
                    ++m;
                }
                c[i][j] = sum;
                ++i;
            }
            ++j;
        }
    }

    void multmx3b(float[][] c, float[][] a, float[][] b) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                float sum = 0.0f;
                int m = 0;
                while (m < 4) {
                    sum += a[m][j] * b[i][m];
                    ++m;
                }
                c[i][j] = sum;
                ++i;
            }
            ++j;
        }
    }

    boolean persp3dp() {
        return this.gpersp;
    }

    public void sp(String s) {
        System.err.println(s);
    }

    public void reset() {
        this.makeidentity3(this.m);
        int i = 0;
        while (i < 10) {
            this.makeidentity3(this.mstack[i]);
            ++i;
        }
        this.mst = 0;
    }

    public threedbuf(boolean persp) {
        this.gpersp = persp;
        this.makeidentity3(this.m);
        int i = 0;
        while (i < 10) {
            this.makeidentity3(this.mstack[i]);
            ++i;
        }
        this.mst = 0;
        System.err.println("*** 3d initted\n");
    }
}

