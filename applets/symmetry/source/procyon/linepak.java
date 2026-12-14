import java.awt.Point;
import java.io.PrintStream;
import java.awt.Graphics;
import java.io.FileInputStream;
import java.io.File;
import java.io.DataInputStream;
import java.io.DataOutputStream;

// 
// Decompiled by Procyon v0.6.0
// 

public class linepak
{
    public int[] xs;
    public int[] ys;
    public int npts;
    public boolean selp;
    public int rot;
    public String name;
    public int year;
    public int month;
    public int day;
    public int id;
    public String mika;
    public int dist;
    double tdist;
    public String loc;
    public String tdistr;
    static byte[] bbuf;
    float rendersc;
    int rendertx;
    int renderty;
    
    public void calcdist() {
        this.dist = 0;
        for (int i = 0; i < this.npts - 1; ++i) {
            final int dx = this.xs[i + 1] - this.xs[i];
            final int dy = this.ys[i + 1] - this.ys[i];
            this.dist += (int)Math.sqrt(dx * dx + dy * dy);
        }
    }
    
    public void settdist(final int td) {
        this.tdist = td / 72.0 * 0.0254;
        if (this.tdist >= 1000.0) {
            this.tdist /= 1000.0;
            final int ipart = (int)this.tdist;
            final int hpart = (int)(this.tdist * 100.0) - ipart * 100;
            this.tdistr = String.valueOf(ipart) + "." + hpart + "km";
        }
        else {
            final int ipart = (int)this.tdist;
            final int hpart = (int)(this.tdist * 10.0) - ipart * 10;
            this.tdistr = String.valueOf(ipart) + "." + hpart + "m";
        }
    }
    
    public linepak() {
        this.selp = false;
        this.rot = 0;
        this.name = "";
        this.mika = "";
        this.rendersc = 1.0f;
        this.rendertx = 0;
        this.renderty = 0;
    }
    
    public linepak(final int[] x, final int[] y, final int n) {
        this.selp = false;
        this.rot = 0;
        this.name = "";
        this.mika = "";
        this.rendersc = 1.0f;
        this.rendertx = 0;
        this.renderty = 0;
        this.xs = x;
        this.ys = y;
        this.npts = n;
        if (this.xs[0] != 0 || this.ys[0] != 0) {
            this.normalize();
        }
    }
    
    public void writedata(final DataOutputStream ds) {
        try {
            ds.writeInt(this.npts);
            for (int i = 0; i < this.npts; ++i) {
                ds.writeInt(this.xs[i]);
                ds.writeInt(this.ys[i]);
            }
            ds.writeInt(this.year);
            ds.writeInt(this.month);
            ds.writeInt(this.day);
            ds.writeInt(this.id);
            ds.writeInt(this.rot);
            ds.writeChars(this.name);
            ds.writeChar(10);
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public void readdata(final DataInputStream ds) {
        try {
            this.npts = ds.readInt();
            this.xs = new int[this.npts];
            this.ys = new int[this.npts];
            if (linepak.bbuf == null) {
                linepak.bbuf = new byte[8 * this.npts];
            }
            if (this.npts * 8 > linepak.bbuf.length) {
                linepak.bbuf = null;
                linepak.bbuf = new byte[8 * this.npts];
            }
            ds.read(linepak.bbuf, 0, 8 * this.npts);
            int j = 0;
            for (int i = 0; i < this.npts; ++i) {
                this.xs[i] = (this.posbyte(linepak.bbuf[j]) << 24 | this.posbyte(linepak.bbuf[j + 1]) << 16 | this.posbyte(linepak.bbuf[j + 2]) << 8 | this.posbyte(linepak.bbuf[j + 3]));
                j += 4;
                this.ys[i] = (this.posbyte(linepak.bbuf[j]) << 24 | this.posbyte(linepak.bbuf[j + 1]) << 16 | this.posbyte(linepak.bbuf[j + 2]) << 8 | this.posbyte(linepak.bbuf[j + 3]));
                j += 4;
            }
            this.year = ds.readInt();
            this.month = ds.readInt();
            this.day = ds.readInt();
            this.id = ds.readInt();
            this.rot = ds.readInt();
            this.name = ds.readLine();
            this.name = this.name.trim();
            for (int i = 0; i < this.name.length(); i += 2) {
                this.mika = String.valueOf(this.mika) + this.name.charAt(i);
            }
            this.name = this.mika;
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    public linepak(final onelinecoder olc, final String s) {
        this.selp = false;
        this.rot = 0;
        this.name = "";
        this.mika = "";
        this.rendersc = 1.0f;
        this.rendertx = 0;
        this.renderty = 0;
        try {
            final File f = new File(s);
            final FileInputStream fp = new FileInputStream(f);
            final int nbytes = fp.available();
            final byte[] mybytes = new byte[nbytes];
            final byte[] mybytes2 = new byte[nbytes];
            fp.read(mybytes2);
            final String ss = "";
            for (int i = 0; i < nbytes - 4; ++i) {
                mybytes[i] = mybytes2[i + 4];
            }
            fp.close();
            olc.decode(mybytes);
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
        this.xs = olc.newxs();
        this.ys = olc.newys();
        this.npts = olc.numxy();
        if (this.xs[0] != 0 || this.ys[0] != 0) {
            this.normalize();
        }
    }
    
    public void draw(final Graphics g) {
        if (this.npts > 1) {
            for (int i = 0; i < this.npts - 1; ++i) {
                g.drawLine(this.xs[i], this.ys[i], this.xs[i + 1], this.ys[i + 1]);
            }
        }
    }
    
    public void render2file(final PrintStream dp, final Ctm ai, final float c, final float m, final float y, final float k, final float offx) {
        int i = 0;
        dp.println(String.valueOf(c) + " " + m + " " + y + " " + k + " K");
        if (this.npts > 1) {
            i = 0;
            ai.moveto((float)this.xs[i], (float)this.ys[i]);
            for (i = 1; i < this.npts; ++i) {
                ai.lineto((float)this.xs[i], (float)this.ys[i]);
            }
            i = 0;
            dp.println(String.valueOf((ai.xpts[i] - offx) / 10.0f) + " " + -ai.ypts[i] / 10.0f + " m");
            for (i = 1; i < ai.npts; ++i) {
                dp.println(String.valueOf((ai.xpts[i] - offx) / 10.0f) + " " + -ai.ypts[i] / 10.0f + " l");
                dp.flush();
            }
        }
        dp.println("S");
    }
    
    public void draw(final Graphics g, final Ctm ai) {
        if (this.npts > 1) {
            int i = 0;
            ai.moveto((float)this.xs[i], (float)this.ys[i]);
            for (i = 1; i < this.npts; ++i) {
                ai.lineto((float)this.xs[i], (float)this.ys[i]);
            }
            ai.stroke(g);
        }
    }
    
    public Point getstart(final Ctm ai) {
        return new Point(ai.x((float)this.xs[0], (float)this.ys[0]), ai.y((float)this.xs[0], (float)this.ys[0]));
    }
    
    public Point getend(final Ctm ai) {
        return new Point(ai.x((float)this.xs[this.npts - 1], (float)this.ys[this.npts - 1]), ai.y((float)this.xs[this.npts - 1], (float)this.ys[this.npts - 1]));
    }
    
    public int getrot() {
        final double d = 180.0 * Math.atan2(this.xs[this.npts - 1] - this.xs[0], this.ys[this.npts - 1] - this.ys[0]) / 3.141592653589793;
        return (int)(d + 0.5);
    }
    
    public void normalize() {
        final int sx = this.xs[0];
        final int sy = this.ys[0];
        for (int i = 0; i < this.npts; ++i) {
            final int[] xs = this.xs;
            final int n = i;
            xs[n] -= sx;
            final int[] ys = this.ys;
            final int n2 = i;
            ys[n2] -= sy;
        }
    }
    
    public void shrink2square(int dim) {
        final int npoints = this.npts;
        int tx = 0;
        int ty = 0;
        final int mg = 16;
        dim -= mg;
        ty = (tx = mg);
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
        final float dx = (float)(maxx - minx);
        final float dy = (float)(maxy - miny);
        if (dx == dy && dx == 0.0f) {}
        float sc;
        if (dx > dy) {
            sc = dim / dx;
            ty += (int)(dim - sc * dy) / 2;
        }
        else {
            sc = dim / dy;
            tx += (int)(dim - sc * dx) / 2;
        }
        for (int i = 0; i < npoints; ++i) {
            this.xs[i] = (int)((this.xs[i] - minx) * sc + 0.5f) + tx;
            this.ys[i] = (int)((this.ys[i] - miny) * sc + 0.5f) + ty;
        }
    }
    
    public void centerall(final int bw, final int bh) {
        final int npoints = this.npts;
        this.rendertx = bw / 2;
        this.renderty = bh / 2;
        this.rendersc = 1.0f;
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
    
    static {
        linepak.bbuf = null;
    }
}
