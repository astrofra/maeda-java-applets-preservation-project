import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class threed
{
    int ONEHALF;
    int lastx;
    int lasty;
    int penx;
    int peny;
    float[][] m;
    float[][] scr;
    float[][] mx;
    float[] newv;
    float[] scrv;
    float[] curv;
    final int nmstack = 10;
    float[] v0;
    float[] v1;
    float[] v2p;
    float[] v3;
    float[][][] mstack;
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
    
    double d2r(final double d) {
        return d * 3.141592653589793 / 180.0;
    }
    
    public void makeidentity(final float[][] a) {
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
    
    public void copyv(final float[] b, final float[] a) {
        for (int i = 0; i < 4; ++i) {
            b[i] = a[i];
        }
    }
    
    public void copymx(final float[][] b, final float[][] a) {
        for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < 4; ++j) {
                b[i][j] = a[i][j];
            }
        }
    }
    
    public void printv(final float[] a) {
        System.out.println("vector");
        System.out.println(a[0] + " " + a[1] + " " + a[2] + " " + a[3]);
    }
    
    public void printmx(final float[][] a) {
        System.out.println("a matrix");
        for (int j = 0; j < 4; ++j) {
            System.out.println(a[0][j] + " " + a[1][j] + " " + a[2][j] + " " + a[3][j]);
        }
    }
    
    public void matSetRow(final float[][] a, final int j, final float x, final float y, final float z, final float d) {
        a[j][0] = x;
        a[j][1] = y;
        a[j][2] = z;
        a[j][3] = d;
    }
    
    public void rotate(final float a, final float b, final float c) {
        final float sina = (float)Math.sin(this.d2r(a));
        final float sinb = (float)Math.sin(this.d2r(b));
        final float sinc = (float)Math.sin(this.d2r(c));
        final float cosa = (float)Math.cos(this.d2r(a));
        final float cosb = (float)Math.cos(this.d2r(b));
        final float cosc = (float)Math.cos(this.d2r(c));
        this.matSetRow(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }
    
    public void rotaterad(final float a, final float b, final float c) {
        final float sina = (float)Math.sin(a);
        final float sinb = (float)Math.sin(b);
        final float sinc = (float)Math.sin(c);
        final float cosa = (float)Math.cos(a);
        final float cosb = (float)Math.cos(b);
        final float cosc = (float)Math.cos(c);
        this.matSetRow(this.scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this.matSetRow(this.scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this.matSetRow(this.scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this.matSetRow(this.scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }
    
    public void xform(final float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
    }
    
    public void xform(final float[] v, final float[] dest) {
        dest[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        dest[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        dest[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        dest[3] = 1.0f;
    }
    
    public void xformcp(final float[] v) {
        this.newv[0] = this.m[0][0] * v[0] + this.m[0][1] * v[1] + this.m[0][2] * v[2] + this.m[0][3] * v[3];
        this.newv[1] = this.m[1][0] * v[0] + this.m[1][1] * v[1] + this.m[1][2] * v[2] + this.m[1][3] * v[3];
        this.newv[2] = this.m[2][0] * v[0] + this.m[2][1] * v[1] + this.m[2][2] * v[2] + this.m[2][3] * v[3];
        this.newv[3] = 1.0f;
        this.copyv(v, this.newv);
    }
    
    public void xformpts(final int n, final float[][] v, final float[][] dest) {
        for (int i = 0; i < n; ++i) {
            this.xform(v[i], dest[i]);
        }
    }
    
    public void outlinefaces(final Graphics g, final int n, final int[][] fs, final float[][] v) {
        for (final int[] jj : fs) {
            final int startx;
            int lastx = startx = (int)(v[jj[1]][0] + 0.5f);
            final int starty;
            int lasty = starty = (int)(v[jj[1]][1] + 0.5f);
            for (int j = 2; j < jj[0] + 1; ++j) {
                final int newx = (int)(v[jj[j]][0] + 0.5f);
                final int newy = (int)(v[jj[j]][1] + 0.5f);
                g.drawLine(lastx, lasty, newx, newy);
                lastx = newx;
                lasty = newy;
            }
            g.drawLine(lastx, lasty, startx, starty);
        }
    }
    
    public void moveto(final Graphics g, final float x, final float y, final float z) {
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
    
    public void closepath(final Graphics g) {
        g.drawLine(this.penx, this.peny, this.startx, this.starty);
    }
    
    public void lineto(final Graphics g, final float x, final float y, final float z) {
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
    
    public void scale(final float x, final float y, final float z) {
        this.makeidentity(this.scr);
        this.scr[0][0] = x;
        this.scr[1][1] = y;
        this.scr[2][2] = z;
        this.multmx(this.mx, this.m, this.scr);
        this.copymx(this.m, this.mx);
    }
    
    public void translate(final float x, final float y, final float z) {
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
    
    public void multmx(final float[][] c, final float[][] a, final float[][] b) {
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
    
    public threed() {
        this.ONEHALF = 32768;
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
        this.mstack = new float[10][4][4];
        this.makeidentity(this.m);
        for (int i = 0; i < 10; ++i) {
            this.makeidentity(this.mstack[i]);
        }
    }
}
