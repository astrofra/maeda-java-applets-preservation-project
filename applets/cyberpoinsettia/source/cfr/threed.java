/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

public class threed {
    int ONEHALF = 32768;
    int lastx;
    int lasty;
    int penx;
    int peny;
    float[][] m = new float[4][4];
    float[][] scr = new float[4][4];
    float[][] mx = new float[4][4];
    float[] newv = new float[4];
    float[] scrv = new float[4];
    float[] curv = new float[4];
    final int nmstack = 10;
    float[] v0 = new float[4];
    float[] v1 = new float[4];
    float[] v2p = new float[4];
    float[] v3 = new float[4];
    float[][][] mstack = new float[10][4][4];
    int mst;
    public int startx;
    public int starty;

    public void push() {
        if (this.mst == 10) {
            System.out.println("Stack overflow...");
            return;
        }
        this.copymx(this.mstack[this.mst], this.m);
        ++this.mst;
        this.copymx(this.mstack[this.mst], this.m);
    }

    public void pop() {
        --this.mst;
        if (this.mst < 0) {
            System.out.println("Stack underflow...");
            return;
        }
        this.copymx(this.m, this.mstack[this.mst]);
    }

    double d2r(double d) {
        return d * Math.PI / 180.0;
    }

    public void makeidentity(float[][] a) {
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

    public void copyv(float[] b, float[] a) {
        int i = 0;
        while (i < 4) {
            b[i] = a[i];
            ++i;
        }
    }

    public void copymx(float[][] b, float[][] a) {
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

    public void printv(float[] a) {
        System.out.println("vector");
        System.out.println(a[0] + " " + a[1] + " " + a[2] + " " + a[3]);
    }

    public void printmx(float[][] a) {
        System.out.println("a matrix");
        int j = 0;
        while (j < 4) {
            System.out.println(a[0][j] + " " + a[1][j] + " " + a[2][j] + " " + a[3][j]);
            ++j;
        }
    }

    public void matSetRow(float[][] a, int j, float x, float y, float z, float d) {
        a[j][0] = x;
        a[j][1] = y;
        a[j][2] = z;
        a[j][3] = d;
    }

    public void rotate(float a, float b, float c) {
        float sina = (float)Math.sin(this.d2r(a));
        float sinb = (float)Math.sin(this.d2r(b));
        float sinc = (float)Math.sin(this.d2r(c));
        float cosa = (float)Math.cos(this.d2r(a));
        float cosb = (float)Math.cos(this.d2r(b));
        float cosc = (float)Math.cos(this.d2r(c));
        this.matSetRow(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }

    public void rotaterad(float a, float b, float c) {
        float sina = (float)Math.sin(a);
        float sinb = (float)Math.sin(b);
        float sinc = (float)Math.sin(c);
        float cosa = (float)Math.cos(a);
        float cosb = (float)Math.cos(b);
        float cosc = (float)Math.cos(c);
        this.matSetRow(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }

    public void xform(float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
    }

    public void xform(float[] v, float[] dest) {
        dest[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        dest[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        dest[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        dest[3] = 1.0f;
    }

    public void xformcp(float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
        this.copyv(v, this.newv);
    }

    public void xformpts(int n, float[][] v, float[][] dest) {
        int i = 0;
        while (i < n) {
            this.xform(v[i], dest[i]);
            ++i;
        }
    }

    public void outlinefaces(Graphics g, int n, int[][] fs, float[][] v) {
        int i = 0;
        while (i < n) {
            int lasty;
            int lastx;
            int[] jj = fs[i];
            int startx = lastx = (int)(v[jj[1]][0] + 0.5f);
            int starty = lasty = (int)(v[jj[1]][1] + 0.5f);
            int j = 2;
            while (j < jj[0] + 1) {
                int newx = (int)(v[jj[j]][0] + 0.5f);
                int newy = (int)(v[jj[j]][1] + 0.5f);
                g.drawLine(lastx, lasty, newx, newy);
                lastx = newx;
                lasty = newy;
                ++j;
            }
            g.drawLine(lastx, lasty, startx, starty);
            ++i;
        }
    }

    public void moveto(Graphics g, float x, float y, float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xform(this.scrv);
        this.copyv(this.curv, this.newv);
        this.penx = (int)this.curv[0];
        this.peny = (int)this.curv[1];
        this.startx = this.penx;
        this.starty = this.peny;
    }

    public void closepath(Graphics g) {
        g.drawLine(this.penx, this.peny, this.startx, this.starty);
    }

    public void lineto(Graphics g, float x, float y, float z) {
        this.scrv[0] = x;
        this.scrv[1] = y;
        this.scrv[2] = z;
        this.scrv[3] = 1.0f;
        this.xform(this.scrv);
        g.drawLine((int)this.curv[0], (int)this.curv[1], (int)this.newv[0], (int)this.newv[1]);
        this.copyv(this.curv, this.newv);
        this.penx = (int)this.curv[0];
        this.peny = (int)this.curv[1];
    }

    public void scale(float x, float y, float z) {
        this.makeidentity(this.scr);
        this.scr[0][0] = x;
        this.scr[1][1] = y;
        this.scr[2][2] = z;
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }

    public void translate(float x, float y, float z) {
        this.makeidentity(this.scr);
        this.scr[0][3] = x;
        this.scr[1][3] = y;
        this.scr[2][3] = z;
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }

    public void show() {
        this.printmx(this.m);
    }

    public void multmx(float[][] c, float[][] a, float[][] b) {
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

    public threed() {
        this.makeidentity(this.m);
        int i = 0;
        while (i < 10) {
            this.makeidentity(this.mstack[i]);
            ++i;
        }
    }
}
