/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

public class lbuf
extends clockable {
    public int[] xs;
    public int[] ys;
    public int n;
    public int[] bx;
    public int[] by;
    public boolean mirrorp = false;
    public boolean revp = false;
    float[] gctm = null;
    int ox = 0;
    int oy = 0;
    String name = "def";
    static int id = 0;
    boolean relativep = false;
    int xcess = 256;

    void buildbxy() {
        if (this.bx != null) {
            this.bx = null;
            this.by = null;
        }
        this.bx = new int[this.n];
        this.by = new int[this.n];
        this.gctm = null;
    }

    public void setname(String s) {
        this.name = s;
    }

    public void buildname() {
        this.name = String.valueOf(this.name) + id;
        ++id;
    }

    public lbuf() {
        this.n = 0;
    }

    public void mkrelative() {
        int sx = this.xs[0];
        int sy = this.ys[0];
        int i = this.n - 1;
        while (i > 0) {
            int x = this.xs[i];
            int y = this.ys[i];
            this.xs[i] = this.xs[i - 1] - x;
            this.ys[i] = this.ys[i - 1] - y;
            --i;
        }
        --this.n;
        i = 0;
        while (i < this.n - 1) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
            ++i;
        }
        this.relativep = true;
    }

    public void drawrelative(Graphics g, int x, int y) {
        int i = 0;
        while (i < this.n) {
            int nx = x - this.xs[i];
            int ny = y - this.ys[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            ++i;
        }
    }

    public void drawrelativefade(Graphics g, int x, int y) {
        int i = 0;
        while (i < this.n) {
            int nx = x - this.xs[i];
            int ny = y - this.ys[i];
            int gr = 255 - (int)((float)i * 255.0f / (float)(this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            g.fillRect(nx - 4, ny - 4, 8, 8);
            x = nx;
            y = ny;
            ++i;
        }
    }

    public void drawfade(Graphics g) {
        int x = this.xs[0];
        int y = this.ys[0];
        int i = 1;
        while (i < this.n) {
            int nx = this.xs[i];
            int ny = this.ys[i];
            int gr = 255 - (int)((float)i * 255.0f / (float)(this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            ++i;
        }
    }

    public void shrink(int fac) {
        int i = 0;
        while (i < this.n) {
            int n = i;
            this.xs[n] = this.xs[n] / fac;
            int n2 = i++;
            this.ys[n2] = this.ys[n2] / fac;
        }
    }

    public void drawrelativerev(Graphics g, int x, int y) {
        int i = this.n - 1;
        while (i >= 0) {
            int nx = x + this.xs[i];
            int ny = y + this.ys[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            --i;
        }
    }

    public void drawrelativerevfade(Graphics g, int x, int y) {
        int i = this.n - 1;
        while (i >= 0) {
            int nx = x + this.xs[i];
            int ny = y + this.ys[i];
            int gr = (int)((float)i * 255.0f / (float)(this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            --i;
        }
    }

    public void growenough(int targn) {
        if (this.n == 0 || this.xs.length < targn) {
            int newn = targn + this.xcess;
            int[] nxs = new int[newn];
            int[] nys = new int[newn];
            int i = 0;
            while (i < this.n) {
                nxs[i] = this.xs[i];
                nys[i] = this.ys[i];
                ++i;
            }
            this.xs = nxs;
            this.ys = nys;
            System.out.println("lbuf: growenough -> grew internal: " + newn);
        }
    }

    public void rappend(lbuf l) {
        int newn = this.n + l.n;
        this.growenough(newn);
        int i = 0;
        int k = this.n;
        while (i < l.n) {
            this.xs[k] = l.xs[i];
            this.ys[k] = l.ys[i];
            ++i;
            ++k;
        }
        this.n = newn;
    }

    public lbuf(Point[] pts) {
        this.n = pts.length;
        this.xs = new int[this.n];
        this.ys = new int[this.n];
        int i = 0;
        while (i < this.n) {
            this.xs[i] = pts[i].x;
            this.ys[i] = pts[i].y;
            ++i;
        }
        this.buildname();
    }

    public int leak(lbuf l, int npts) {
        if (this.n == 0) {
            return 0;
        }
        if (this.n - npts < 0) {
            npts = this.n;
        }
        l.growenough(npts + l.n);
        int i = 0;
        int k = l.n;
        while (i < npts) {
            l.xs[k] = this.xs[i];
            l.ys[k] = this.ys[i];
            ++i;
            ++k;
        }
        l.n = npts + l.n;
        i = 0;
        while (i < this.n - npts) {
            this.xs[i] = this.xs[i + npts];
            this.ys[i] = this.ys[i + npts];
            ++i;
        }
        this.n -= npts;
        return npts;
    }

    public void mutateend(int dx, int dy) {
        if (this.n < 1) {
            return;
        }
        int i = this.n * 8 / 10;
        while (i < this.n - 1) {
            int n = i;
            this.xs[n] = this.xs[n] * dx;
            int n2 = i++;
            this.ys[n2] = this.ys[n2] * dy;
        }
    }

    public void centerall(int bw, int bh) {
        int miny;
        int minx;
        int npoints = this.n;
        int maxx = minx = this.xs[0];
        int maxy = miny = this.ys[0];
        int i = 0;
        while (i < npoints) {
            if (this.xs[i] > maxx) {
                maxx = this.xs[i];
            }
            if (this.xs[i] < minx) {
                minx = this.xs[i];
            }
            if (this.ys[i] > maxy) {
                maxy = this.ys[i];
            }
            if (this.ys[i] < miny) {
                miny = this.ys[i];
            }
            ++i;
        }
        i = 0;
        while (i < npoints) {
            this.xs[i] = this.xs[i] - minx - (maxx - minx) / 2 + bw / 2;
            this.ys[i] = this.ys[i] - miny - (maxy - miny) / 2 + bh / 2;
            ++i;
        }
    }

    public lbuf(int npts) {
        this.n = npts;
        this.xs = new int[this.n];
        this.ys = new int[this.n];
        this.buildbxy();
        this.buildname();
    }

    lbuf mkmirror() {
        lbuf m = new lbuf();
        m.xs = this.xs;
        m.ys = this.ys;
        m.n = this.n;
        m.buildbxy();
        return m;
    }

    void acquire(lbuf m) {
        int mm = Math.min(m.n, this.n);
        int[] x1 = m.xs;
        int[] y1 = m.ys;
        int i = 0;
        while (i < mm) {
            this.xs[i] = x1[i];
            this.ys[i] = y1[i];
            ++i;
        }
    }

    void setctm(float[] m) {
        this.gctm = m;
    }

    void setorigin(int x, int y) {
        this.ox = x;
        this.oy = y;
    }

    public void shiftally(int y) {
        int i = 0;
        while (i < this.n) {
            int n = i++;
            this.ys[n] = this.ys[n] + y;
        }
    }

    void transform() {
        int y0;
        int x0;
        if (this.revp) {
            x0 = this.xs[this.n - 1];
            y0 = this.ys[this.n - 1];
        } else {
            x0 = this.xs[0];
            y0 = this.ys[0];
        }
        if (this.gctm == null) {
            int i = 0;
            while (i < this.n) {
                int x = this.xs[i] - x0;
                int y = this.ys[i] - y0;
                this.bx[i] = x + this.ox;
                this.by[i] = y + this.oy;
                ++i;
            }
        } else {
            int i = 0;
            while (i < this.n) {
                int x = this.xs[i] - x0;
                int y = this.ys[i] - y0;
                this.bx[i] = (int)((float)x * this.gctm[0] + (float)y * this.gctm[3] + this.gctm[6] + 0.5f) + this.ox;
                this.by[i] = (int)((float)x * this.gctm[1] + (float)y * this.gctm[4] + this.gctm[7] + 0.5f) + this.oy;
                ++i;
            }
        }
    }

    public void clear() {
        int i = 0;
        while (i < this.n) {
            this.xs[i] = this.ox;
            this.ys[i] = this.oy;
            this.bx[i] = this.ox;
            this.by[i] = this.oy;
            ++i;
        }
    }

    public void drawdefault(Graphics g) {
        int lx = this.xs[0];
        int ly = this.ys[1];
        int i = 1;
        while (i < this.n - 1) {
            int x = this.xs[i];
            int y = this.ys[i];
            g.drawLine(lx, ly, x, y);
            lx = x;
            ly = y;
            ++i;
        }
    }

    public void clock(int t, GsOT ot) {
        this.transform();
    }

    void newpt(int x, int y) {
        this.add2buf(x, y);
        int i = this.n - 1;
        while (i > 0) {
            this.xs[i] = this.xs[i - 1];
            this.ys[i] = this.ys[i - 1];
            --i;
        }
        this.xs[0] = x;
        this.ys[0] = y;
    }

    void shiftleft(int amt) {
        if (this.n < amt) {
            this.n = 0;
        } else {
            if (this.n == 0) {
                return;
            }
            int i = 0;
            while (i < this.n - amt) {
                this.xs[i] = this.xs[i + amt];
                this.ys[i] = this.ys[i + amt];
                ++i;
            }
            this.n -= amt;
        }
    }

    void newptrel(int dx, int dy) {
        this.add2buf(dx, dy);
        int i = this.n - 1;
        while (i > 0) {
            this.xs[i] = this.xs[i - 1];
            this.ys[i] = this.ys[i - 1];
            --i;
        }
        this.xs[0] = this.xs[1] + dx;
        this.ys[0] = this.ys[1] + dy;
    }

    void newpt_rev(int x, int y) {
        this.add2buf(x, y);
        int i = 0;
        while (i < this.n - 1) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
            ++i;
        }
        this.xs[i] = x;
        this.ys[i] = y;
        this.revp = true;
    }

    public void setcapture(boolean f) {
    }

    public void add2buf(int x, int y) {
    }

    public void flush() {
    }
}

