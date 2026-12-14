import java.awt.Point;
import java.awt.Color;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class lbuf extends clockable
{
    public int[] xs;
    public int[] ys;
    public int n;
    public int[] bx;
    public int[] by;
    public boolean mirrorp;
    public boolean revp;
    float[] gctm;
    int ox;
    int oy;
    String name;
    static int id;
    boolean relativep;
    int xcess;
    
    void buildbxy() {
        if (this.bx != null) {
            this.bx = null;
            this.by = null;
        }
        this.bx = new int[this.n];
        this.by = new int[this.n];
        this.gctm = null;
    }
    
    public void setname(final String s) {
        this.name = s;
    }
    
    public void buildname() {
        this.name = String.valueOf(this.name) + lbuf.id;
        ++lbuf.id;
    }
    
    public lbuf() {
        this.mirrorp = false;
        this.revp = false;
        this.gctm = null;
        this.ox = 0;
        this.oy = 0;
        this.name = "def";
        this.relativep = false;
        this.xcess = 256;
        this.n = 0;
    }
    
    public void mkrelative() {
        final int sx = this.xs[0];
        final int sy = this.ys[0];
        for (int i = this.n - 1; i > 0; --i) {
            final int x = this.xs[i];
            final int y = this.ys[i];
            this.xs[i] = this.xs[i - 1] - x;
            this.ys[i] = this.ys[i - 1] - y;
        }
        --this.n;
        for (int i = 0; i < this.n - 1; ++i) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
        }
        this.relativep = true;
    }
    
    public void drawrelative(final Graphics g, int x, int y) {
        for (int i = 0; i < this.n; ++i) {
            final int nx = x - this.xs[i];
            final int ny = y - this.ys[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
        }
    }
    
    public void drawrelativefade(final Graphics g, int x, int y) {
        for (int i = 0; i < this.n; ++i) {
            final int nx = x - this.xs[i];
            final int ny = y - this.ys[i];
            final int gr = 255 - (int)(i * 255.0f / (this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            g.fillRect(nx - 4, ny - 4, 8, 8);
            x = nx;
            y = ny;
        }
    }
    
    public void drawfade(final Graphics g) {
        int x = this.xs[0];
        int y = this.ys[0];
        for (int i = 1; i < this.n; ++i) {
            final int nx = this.xs[i];
            final int ny = this.ys[i];
            final int gr = 255 - (int)(i * 255.0f / (this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
        }
    }
    
    public void shrink(final int fac) {
        for (int i = 0; i < this.n; ++i) {
            final int[] xs = this.xs;
            final int n = i;
            xs[n] /= fac;
            final int[] ys = this.ys;
            final int n2 = i;
            ys[n2] /= fac;
        }
    }
    
    public void drawrelativerev(final Graphics g, int x, int y) {
        for (int i = this.n - 1; i >= 0; --i) {
            final int nx = x + this.xs[i];
            final int ny = y + this.ys[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
        }
    }
    
    public void drawrelativerevfade(final Graphics g, int x, int y) {
        for (int i = this.n - 1; i >= 0; --i) {
            final int nx = x + this.xs[i];
            final int ny = y + this.ys[i];
            final int gr = (int)(i * 255.0f / (this.n - 1) + 0.5f);
            g.setColor(new Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
        }
    }
    
    public void growenough(final int targn) {
        if (this.n == 0 || this.xs.length < targn) {
            final int newn = targn + this.xcess;
            final int[] nxs = new int[newn];
            final int[] nys = new int[newn];
            for (int i = 0; i < this.n; ++i) {
                nxs[i] = this.xs[i];
                nys[i] = this.ys[i];
            }
            this.xs = nxs;
            this.ys = nys;
            System.out.println("lbuf: growenough -> grew internal: " + newn);
        }
    }
    
    public void rappend(final lbuf l) {
        final int newn = this.n + l.n;
        this.growenough(newn);
        for (int i = 0, k = this.n; i < l.n; ++i, ++k) {
            this.xs[k] = l.xs[i];
            this.ys[k] = l.ys[i];
        }
        this.n = newn;
    }
    
    public lbuf(final Point[] pts) {
        this.mirrorp = false;
        this.revp = false;
        this.gctm = null;
        this.ox = 0;
        this.oy = 0;
        this.name = "def";
        this.relativep = false;
        this.xcess = 256;
        this.n = pts.length;
        this.xs = new int[this.n];
        this.ys = new int[this.n];
        for (int i = 0; i < this.n; ++i) {
            this.xs[i] = pts[i].x;
            this.ys[i] = pts[i].y;
        }
        this.buildname();
    }
    
    public int leak(final lbuf l, int npts) {
        if (this.n == 0) {
            return 0;
        }
        if (this.n - npts < 0) {
            npts = this.n;
        }
        l.growenough(npts + l.n);
        for (int i = 0, k = l.n; i < npts; ++i, ++k) {
            l.xs[k] = this.xs[i];
            l.ys[k] = this.ys[i];
        }
        l.n += npts;
        for (int i = 0; i < this.n - npts; ++i) {
            this.xs[i] = this.xs[i + npts];
            this.ys[i] = this.ys[i + npts];
        }
        this.n -= npts;
        return npts;
    }
    
    public void mutateend(final int dx, final int dy) {
        if (this.n < 1) {
            return;
        }
        for (int i = this.n * 8 / 10; i < this.n - 1; ++i) {
            final int[] xs = this.xs;
            final int n = i;
            xs[n] *= dx;
            final int[] ys = this.ys;
            final int n2 = i;
            ys[n2] *= dy;
        }
    }
    
    public void centerall(final int bw, final int bh) {
        final int npoints = this.n;
        int maxx;
        int minx = maxx = this.xs[0];
        int maxy;
        int miny = maxy = this.ys[0];
        for (int i = 0; i < npoints; ++i) {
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
        }
        for (int i = 0; i < npoints; ++i) {
            this.xs[i] = this.xs[i] - minx - (maxx - minx) / 2 + bw / 2;
            this.ys[i] = this.ys[i] - miny - (maxy - miny) / 2 + bh / 2;
        }
    }
    
    public lbuf(final int npts) {
        this.mirrorp = false;
        this.revp = false;
        this.gctm = null;
        this.ox = 0;
        this.oy = 0;
        this.name = "def";
        this.relativep = false;
        this.xcess = 256;
        this.n = npts;
        this.xs = new int[this.n];
        this.ys = new int[this.n];
        this.buildbxy();
        this.buildname();
    }
    
    lbuf mkmirror() {
        final lbuf m = new lbuf();
        m.xs = this.xs;
        m.ys = this.ys;
        m.n = this.n;
        m.buildbxy();
        return m;
    }
    
    void acquire(final lbuf m) {
        final int mm = Math.min(m.n, this.n);
        final int[] x1 = m.xs;
        final int[] y1 = m.ys;
        for (int i = 0; i < mm; ++i) {
            this.xs[i] = x1[i];
            this.ys[i] = y1[i];
        }
    }
    
    void setctm(final float[] m) {
        this.gctm = m;
    }
    
    void setorigin(final int x, final int y) {
        this.ox = x;
        this.oy = y;
    }
    
    public void shiftally(final int y) {
        for (int i = 0; i < this.n; ++i) {
            final int[] ys = this.ys;
            final int n = i;
            ys[n] += y;
        }
    }
    
    void transform() {
        int x0;
        int y0;
        if (this.revp) {
            x0 = this.xs[this.n - 1];
            y0 = this.ys[this.n - 1];
        }
        else {
            x0 = this.xs[0];
            y0 = this.ys[0];
        }
        if (this.gctm == null) {
            for (int i = 0; i < this.n; ++i) {
                final int x2 = this.xs[i] - x0;
                final int y2 = this.ys[i] - y0;
                this.bx[i] = x2 + this.ox;
                this.by[i] = y2 + this.oy;
            }
        }
        else {
            for (int i = 0; i < this.n; ++i) {
                final int x2 = this.xs[i] - x0;
                final int y2 = this.ys[i] - y0;
                this.bx[i] = (int)(x2 * this.gctm[0] + y2 * this.gctm[3] + this.gctm[6] + 0.5f) + this.ox;
                this.by[i] = (int)(x2 * this.gctm[1] + y2 * this.gctm[4] + this.gctm[7] + 0.5f) + this.oy;
            }
        }
    }
    
    public void clear() {
        for (int i = 0; i < this.n; ++i) {
            this.xs[i] = this.ox;
            this.ys[i] = this.oy;
            this.bx[i] = this.ox;
            this.by[i] = this.oy;
        }
    }
    
    public void drawdefault(final Graphics g) {
        int lx = this.xs[0];
        int ly = this.ys[1];
        for (int i = 1; i < this.n - 1; ++i) {
            final int x = this.xs[i];
            final int y = this.ys[i];
            g.drawLine(lx, ly, x, y);
            lx = x;
            ly = y;
        }
    }
    
    public void clock(final int t, final GsOT ot) {
        this.transform();
    }
    
    void newpt(final int x, final int y) {
        this.add2buf(x, y);
        for (int i = this.n - 1; i > 0; --i) {
            this.xs[i] = this.xs[i - 1];
            this.ys[i] = this.ys[i - 1];
        }
        this.xs[0] = x;
        this.ys[0] = y;
    }
    
    void shiftleft(final int amt) {
        if (this.n < amt) {
            this.n = 0;
        }
        else {
            if (this.n == 0) {
                return;
            }
            for (int i = 0; i < this.n - amt; ++i) {
                this.xs[i] = this.xs[i + amt];
                this.ys[i] = this.ys[i + amt];
            }
            this.n -= amt;
        }
    }
    
    void newptrel(final int dx, final int dy) {
        this.add2buf(dx, dy);
        for (int i = this.n - 1; i > 0; --i) {
            this.xs[i] = this.xs[i - 1];
            this.ys[i] = this.ys[i - 1];
        }
        this.xs[0] = this.xs[1] + dx;
        this.ys[0] = this.ys[1] + dy;
    }
    
    void newpt_rev(final int x, final int y) {
        this.add2buf(x, y);
        int i;
