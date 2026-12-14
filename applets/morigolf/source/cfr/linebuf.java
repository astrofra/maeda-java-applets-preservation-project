/*
 * Decompiled with CFR 0.152.
 */
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.util.Date;

public class linebuf {
    public int bmax;
    public int[] xs;
    public int[] ys;
    public long totdist;
    String name;
    static final int bufmax = 1024;
    short[] xbuf = new short[1024];
    short[] ybuf = new short[1024];
    int bufn = 0;
    boolean capturep = false;

    public linebuf(String _name, int max) {
        this.name = _name;
        this.bmax = max;
        this.xs = new int[this.bmax];
        this.ys = new int[this.bmax];
        this.totdist = 0L;
    }

    public void flush() {
        if (this.bufn == 0) {
            return;
        }
        Date d = new Date();
        try {
            String fname = String.valueOf(this.name) + "_" + d.getMonth() + "_" + d.getDate() + "_" + d.getHours() + "_" + d.getMinutes() + "_" + d.getSeconds() + ".txt";
            FileOutputStream fo = new FileOutputStream(fname);
            DataOutputStream fp = new DataOutputStream(fo);
            fp.writeInt(this.bufn);
            int i = 0;
            while (i < this.bufn) {
                fp.writeShort(this.xbuf[i]);
                fp.writeShort(this.ybuf[i]);
                ++i;
            }
            fo.close();
            this.bufn = 0;
        }
        catch (Exception exception) {}
    }

    public void setcapture(boolean f) {
        this.capturep = f;
        if (f) {
            this.bufn = 0;
        } else {
            this.flush();
        }
    }

    public void add2buf(int x, int y) {
        if (this.capturep) {
            this.xbuf[this.bufn] = (short)x;
            this.ybuf[this.bufn++] = (short)y;
            if (this.bufn == 1024) {
                this.flush();
                this.bufn = 0;
            }
        }
    }

    public int setallx(int v) {
        int i = 0;
        while (i < this.bmax) {
            this.xs[i] = v;
            ++i;
        }
        return v;
    }

    public void clear() {
        this.totdist = 0L;
    }

    public int setally(int v) {
        int i = 0;
        while (i < this.bmax) {
            this.ys[i] = v;
            ++i;
        }
        return v;
    }

    public void setallxy(int x, int y) {
        this.setallx(x);
        this.setally(y);
    }

    public void shift() {
        int dx = this.xs[0] - this.xs[1];
        int dy = this.ys[0] - this.ys[1];
        this.add2buf(this.xs[0], this.ys[0]);
        this.totdist += (long)((int)Math.sqrt(dx * dx + dy * dy));
        int i = 0;
        while (i < this.bmax - 1) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
            ++i;
        }
    }

    public void add(int x, int y) {
        this.shift();
        this.xs[this.bmax - 1] = x;
        this.ys[this.bmax - 1] = y;
    }
}

