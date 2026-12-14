/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.awt.Point;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.PrintStream;

public class linepak {
    public int[] xs;
    public int[] ys;
    public int npts;
    public boolean selp = false;
    public int rot = 0;
    public String name = "";
    public int year;
    public int month;
    public int day;
    public int id;
    public String mika = "";
    public int dist;
    double tdist;
    public String loc;
    public String tdistr;
    static byte[] bbuf = null;
    float rendersc = 1.0f;
    int rendertx = 0;
    int renderty = 0;

    public void calcdist() {
        this.dist = 0;
        int i = 0;
        while (i < this.npts - 1) {
            int dx = this.xs[i + 1] - this.xs[i];
            int dy = this.ys[i + 1] - this.ys[i];
            this.dist = (int)((double)this.dist + Math.sqrt(dx * dx + dy * dy));
            ++i;
        }
    }

    public void settdist(int td) {
        this.tdist = (double)td / 72.0 * 0.0254;
        if (this.tdist >= 1000.0) {
            this.tdist /= 1000.0;
            int ipart = (int)this.tdist;
            int hpart = (int)(this.tdist * 100.0) - ipart * 100;
            this.tdistr = String.valueOf(ipart) + "." + hpart + "km";
        } else {
            int ipart = (int)this.tdist;
            int hpart = (int)(this.tdist * 10.0) - ipart * 10;
            this.tdistr = String.valueOf(ipart) + "." + hpart + "m";
        }
    }

    public linepak() {
    }

    public linepak(int[] x, int[] y, int n) {
        this.xs = x;
        this.ys = y;
        this.npts = n;
        if (this.xs[0] != 0 || this.ys[0] != 0) {
            this.normalize();
        }
    }

    public void writedata(DataOutputStream ds) {
        try {
            ds.writeInt(this.npts);
            int i = 0;
            while (i < this.npts) {
                ds.writeInt(this.xs[i]);
                ds.writeInt(this.ys[i]);
                ++i;
            }
            ds.writeInt(this.year);
            ds.writeInt(this.month);
            ds.writeInt(this.day);
            ds.writeInt(this.id);
            ds.writeInt(this.rot);
            ds.writeChars(this.name);
            ds.writeChar(10);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int posbyte(byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    public void readdata(DataInputStream ds) {
        try {
            this.npts = ds.readInt();
            this.xs = new int[this.npts];
            this.ys = new int[this.npts];
            if (bbuf == null) {
                bbuf = new byte[8 * this.npts];
            }
            if (this.npts * 8 > bbuf.length) {
                bbuf = null;
                bbuf = new byte[8 * this.npts];
            }
            ds.read(bbuf, 0, 8 * this.npts);
            int j = 0;
            int i = 0;
            while (i < this.npts) {
                this.xs[i] = this.posbyte(bbuf[j]) << 24 | this.posbyte(bbuf[j + 1]) << 16 | this.posbyte(bbuf[j + 2]) << 8 | this.posbyte(bbuf[j + 3]);
                this.ys[i] = this.posbyte(bbuf[j += 4]) << 24 | this.posbyte(bbuf[j + 1]) << 16 | this.posbyte(bbuf[j + 2]) << 8 | this.posbyte(bbuf[j + 3]);
                j += 4;
                ++i;
            }
            this.year = ds.readInt();
            this.month = ds.readInt();
            this.day = ds.readInt();
            this.id = ds.readInt();
            this.rot = ds.readInt();
            this.name = ds.readLine();
            this.name = this.name.trim();
            i = 0;
            while (i < this.name.length()) {
                this.mika = String.valueOf(this.mika) + this.name.charAt(i);
                i += 2;
            }
            this.name = this.mika;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public linepak(onelinecoder olc, String s) {
        try {
            File f = new File(s);
            FileInputStream fp = new FileInputStream(f);
            int nbytes = fp.available();
            byte[] mybytes = new byte[nbytes];
            byte[] mybytes2 = new byte[nbytes];
            fp.read(mybytes2);
            String ss = "";
            int i = 0;
            while (i < nbytes - 4) {
                mybytes[i] = mybytes2[i + 4];
                ++i;
            }
            fp.close();
            olc.decode(mybytes);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        this.xs = olc.newxs();
        this.ys = olc.newys();
        this.npts = olc.numxy();
        if (this.xs[0] != 0 || this.ys[0] != 0) {
            this.normalize();
        }
    }

    public void draw(Graphics g) {
        if (this.npts > 1) {
            int i = 0;
            while (i < this.npts - 1) {
                g.drawLine(this.xs[i], this.ys[i], this.xs[i + 1], this.ys[i + 1]);
                ++i;
            }
        }
    }

    public void render2file(PrintStream dp, Ctm ai, float c, float m, float y, float k, float offx) {
        int i = 0;
        dp.println(String.valueOf(c) + " " + m + " " + y + " " + k + " K");
        if (this.npts > 1) {
            i = 0;
            ai.moveto(this.xs[i], this.ys[i]);
            i = 1;
            while (i < this.npts) {
                ai.lineto(this.xs[i], this.ys[i]);
                ++i;
            }
            i = 0;
            dp.println(String.valueOf(((float)ai.xpts[i] - offx) / 10.0f) + " " + (float)(-ai.ypts[i]) / 10.0f + " m");
            i = 1;
            while (i < ai.npts) {
                dp.println(String.valueOf(((float)ai.xpts[i] - offx) / 10.0f) + " " + (float)(-ai.ypts[i]) / 10.0f + " l");
                dp.flush();
                ++i;
            }
        }
        dp.println("S");
    }

    public void draw(Graphics g, Ctm ai) {
        if (this.npts > 1) {
            int i = 0;
            ai.moveto(this.xs[i], this.ys[i]);
            i = 1;
            while (i < this.npts) {
                ai.lineto(this.xs[i], this.ys[i]);
                ++i;
            }
            ai.stroke(g);
        }
    }

    public Point getstart(Ctm ai) {
        return new Point(ai.x(this.xs[0], this.ys[0]), ai.y(this.xs[0], this.ys[0]));
    }

    public Point getend(Ctm ai) {
        return new Point(ai.x(this.xs[this.npts - 1], this.ys[this.npts - 1]), ai.y(this.xs[this.npts - 1], this.ys[this.npts - 1]));
    }

    public int getrot() {
        double d = 180.0 * Math.atan2(this.xs[this.npts - 1] - this.xs[0], this.ys[this.npts - 1] - this.ys[0]) / Math.PI;
        return (int)(d + 0.5);
    }

    public void normalize() {
        int sx = this.xs[0];
        int sy = this.ys[0];
        int i = 0;
        while (i < this.npts) {
            int n = i;
            this.xs[n] = this.xs[n] - sx;
            int n2 = i++;
            this.ys[n2] = this.ys[n2] - sy;
        }
    }

    public void shrink2square(int dim) {
        float sc;
        int miny;
        int minx;
        int npoints = this.npts;
        int tx = 0;
        int ty = 0;
        int mg = 16;
        dim -= mg;
        tx = ty = mg;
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
        float dx = maxx - minx;
        float dy = maxy - miny;
        if (dx == dy && dx == 0.0f) {
            float f = 1.0f;
        }
        if (dx > dy) {
            sc = (float)dim / dx;
            ty += (int)((float)dim - sc * dy) / 2;
        } else {
            sc = (float)dim / dy;
            tx += (int)((float)dim - sc * dx) / 2;
        }
        i = 0;
        while (i < npoints) {
            this.xs[i] = (int)((float)(this.xs[i] - minx) * sc + 0.5f) + tx;
            this.ys[i] = (int)((float)(this.ys[i] - miny) * sc + 0.5f) + ty;
            ++i;
        }
    }

    public void centerall(int bw, int bh) {
        int miny;
        int minx;
        int npoints = this.npts;
        this.rendertx = bw / 2;
        this.renderty = bh / 2;
        this.rendersc = 1.0f;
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
}

