// 
// Decompiled by Procyon v0.6.0
// 

public class threedbuf2
{
    static final int nmstack = 128;
    float[] m;
    float[] scr;
    float[] mx;
    float[] newv;
    float[] scrv;
    float[] curv;
    float[] v0;
    float[] v1;
    float[] v2p;
    float[] v3;
    float[] curv2;
    float[] curv3;
    float[][] mstack;
    int mst;
    float[] ident;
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
        threedbuf2.ppt = 2000.0f;
        threedbuf2.ppb = 3100.0f;
    }
    
    void push3() {
        if (this.mst == 128) {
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
    
    void makeidentity3(final float[] a) {
        this.copymx3(a, this.ident);
    }
    
    void copyv3(final float[] b, final float[] a) {
        System.arraycopy(a, 0, b, 0, 4);
    }
    
    void copymx3(final float[] b, final float[] a) {
        System.arraycopy(a, 0, b, 0, 16);
    }
    
    void matSetRow3(final float[] a, final int j, final float x, final float y, final float z, final float d) {
        int ind = j << 2;
        a[ind++] = x;
        a[ind++] = y;
        a[ind++] = z;
        a[ind++] = d;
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
    
    void append3(final float[] mat) {
        this.multmx3b(this.mx, this.m, mat);
        this.copymx3(this.m, this.mx);
    }
    
    void scale3(final float x, final float y, final float z) {
        this.makeidentity3(this.scr);
        this.scr[0] = x;
        this.scr[5] = y;
        this.scr[10] = z;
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
        int i = 0;
        this.scr[i++] = r11;
        this.scr[i++] = r14;
        this.scr[i++] = r17;
        this.scr[i++] = r20;
        this.scr[i++] = r12;
        this.scr[i++] = r15;
        this.scr[i++] = r18;
        this.scr[i++] = r21;
        this.scr[i++] = r13;
        this.scr[i++] = r16;
        this.scr[i++] = r19;
        this.scr[i++] = r22;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void translate3(final float x, final float y, final float z) {
        this.makeidentity3(this.scr);
        this.scr[3] = x;
        this.scr[7] = y;
        this.scr[11] = z;
        this.multmx3(this.mx, this.m, this.scr);
        this.copymx3(this.m, this.mx);
    }
    
    void xforma3(final float[] v) {
        this.newv[0] = this.m[0] * v[0] + this.m[1] * v[1] + this.m[2] * v[2] + this.m[3] * v[3];
        this.newv[1] = this.m[4] * v[0] + this.m[5] * v[1] + this.m[6] * v[2] + this.m[7] * v[3];
        this.newv[2] = this.m[8] * v[0] + this.m[9] * v[1] + this.m[10] * v[2] + this.m[7] * v[3];
        this.newv[3] = 1.0f;
    }
    
    void xformb3(final float[] v, final float[] dest) {
        dest[0] = this.m[0] * v[0] + this.m[1] * v[1] + this.m[2] * v[2] + this.m[3] * v[3];
        dest[1] = this.m[4] * v[0] + this.m[5] * v[1] + this.m[6] * v[2] + this.m[7] * v[3];
        dest[2] = this.m[8] * v[0] + this.m[9] * v[1] + this.m[10] * v[2] + this.m[11] * v[3];
        dest[3] = 1.0f;
    }
    
    void xformcp3(final float[] v) {
        this.newv[0] = this.m[0] * v[0] + this.m[1] * v[1] + this.m[2] * v[2] + this.m[3] * v[3];
        this.newv[1] = this.m[4] * v[0] + this.m[5] * v[1] + this.m[6] * v[2] + this.m[7] * v[3];
        this.newv[2] = this.m[8] * v[0] + this.m[9] * v[1] + this.m[10] * v[2] + this.m[11] * v[3];
        this.newv[3] = 1.0f;
        this.copyv3(v, this.newv);
    }
    
    void swap(final float[] a, final float[] b) {
        System.arraycopy(a, 0, this.scrf, 0, 4);
        System.arraycopy(b, 0, a, 0, 4);
        System.arraycopy(this.scrf, 0, b, 0, 4);
    }
    
    void zsort(final float[][] v, final int[] inds) {
        final int num_members = v.length;
        final float[][] v2 = v;
        if (num_members < 2) {
            return;
        }
        int r = num_members - 1;
        int lp;
        int l = lp = r / 2 + 1;
        int rp = r;
        for (int i = 0; i < num_members; ++i) {
            inds[i] = i;
        }
        while (true) {
            if (l >= 1) {
                --l;
                --lp;
            }
            else {
                try {
                    final int a = inds[rp];
                    inds[rp] = inds[lp];
                    inds[lp] = a;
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
                    if (v[inds[jp]][2] < v[inds[kp]][2]) {
                        ++j;
                        jp = kp;
                    }
                }
                if (v[inds[ip]][2] >= v[inds[jp]][2]) {
                    break;
                }
                final int a = inds[ip];
                inds[ip] = inds[jp];
                inds[jp] = a;
            }
        }
    }
    
    void xformpts3(final float[][] v, final float[][] dest, final int[] inds) {
        for (int i = 0; i < v.length; ++i) {
            v[i][3] = 0.0f;
            this.xformb3(v[i], dest[i]);
            dest[i][3] = (float)i;
        }
        this.zsort(dest, inds);
    }
    
    void xformpts3(final float[][] v, final float[][] dest) {
        for (int i = 0; i < v.length; ++i) {
            v[i][3] = 0.0f;
            this.xformb3(v[i], dest[i]);
            dest[i][3] = (float)i;
        }
    }
    
    void setpersp(final boolean val) {
        this.gpersp = val;
    }
    
    void setperspvals(final float num, final float den) {
        threedbuf2.ppt = num;
        threedbuf2.ppb = den;
    }
    
    public float[] getperspvals() {
        final float[] d = { threedbuf2.ppt, threedbuf2.ppb };
        return d;
    }
    
    void setpparams(final float top, final float bot) {
        threedbuf2.ppt = top;
        threedbuf2.ppb = bot;
    }
    
    float zsc(final float[] curv) {
        return this.gpersp ? ((curv[2] + threedbuf2.ppt) / threedbuf2.ppb) : 1.0f;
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
    
    void getxyz(final float[] dest, final float x, final float y, final float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xforma3(this.scrv);
        this.copyv3(dest, this.newv);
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
        return threedbuf2.penz;
    }
    
    void multmx3(final float[] c, final float[] a, final float[] b) {
        for (int j = 0; j < 4; ++j) {
            for (int i = 0; i < 4; ++i) {
                float sum = 0.0f;
                for (int m = 0; m < 4; ++m) {
                    sum += b[m * 4 + j] * a[i * 4 + m];
                }
                c[i * 4 + j] = sum;
            }
        }
    }
    
    void multmx3b(final float[] c, final float[] a, final float[] b) {
        for (int j = 0; j < 4; ++j) {
            for (int i = 0; i < 4; ++i) {
                float sum = 0.0f;
                for (int m = 0; m < 4; ++m) {
                    sum += a[m * 4 + j] * b[i * 4 + m];
                }
                c[i * 4 + j] = sum;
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
        for (int i = 0; i < 128; ++i) {
            this.makeidentity3(this.mstack[i]);
        }
        this.mst = 0;
    }
    
    public threedbuf2(final boolean persp) {
        this.m = new float[16];
        this.scr = new float[16];
        this.mx = new float[16];
        this.newv = new float[4];
        this.scrv = new float[4];
        this.curv = new float[4];
        this.v0 = new float[4];
        this.v1 = new float[4];
        this.v2p = new float[4];
        this.v3 = new float[4];
        this.curv2 = new float[4];
        this.curv3 = new float[4];
        this.mstack = new float[128][16];
        this.mst = 0;
        this.ident = new float[] { 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f };
        this.scrf = new float[4];
        this.gpersp = false;
        this.pzc = 0;
        this.gpersp = persp;
        this.makeidentity3(this.m);
        for (int i = 0; i < 128; ++i) {
            this.makeidentity3(this.mstack[i]);
        }
        this.mst = 0;
        System.err.println("*** 3d initted\n");
    }
}
