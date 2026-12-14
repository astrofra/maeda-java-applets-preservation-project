import java.io.OutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.util.Date;

// 
// Decompiled by Procyon v0.6.0
// 

public class linebuf
{
    public int bmax;
    public int[] xs;
    public int[] ys;
    public long totdist;
    String name;
    static final int bufmax = 1024;
    short[] xbuf;
    short[] ybuf;
    int bufn;
    boolean capturep;
    
    public linebuf(final String _name, final int max) {
        this.xbuf = new short[1024];
        this.ybuf = new short[1024];
        this.bufn = 0;
        this.capturep = false;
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
        final Date d = new Date();
        try {
            final String fname = String.valueOf(this.name) + "_" + d.getMonth() + "_" + d.getDate() + "_" + d.getHours() + "_" + d.getMinutes() + "_" + d.getSeconds() + ".txt";
            final FileOutputStream fo = new FileOutputStream(fname);
            final DataOutputStream fp = new DataOutputStream(fo);
            fp.writeInt(this.bufn);
            for (int i = 0; i < this.bufn; ++i) {
                fp.writeShort(this.xbuf[i]);
                fp.writeShort(this.ybuf[i]);
            }
            fo.close();
            this.bufn = 0;
        }
        catch (final Exception ex) {}
    }
    
    public void setcapture(final boolean f) {
        this.capturep = f;
        if (f) {
            this.bufn = 0;
        }
        else {
            this.flush();
        }
    }
    
    public void add2buf(final int x, final int y) {
        if (this.capturep) {
            this.xbuf[this.bufn] = (short)x;
            this.ybuf[this.bufn++] = (short)y;
            if (this.bufn == 1024) {
                this.flush();
                this.bufn = 0;
            }
        }
    }
    
    public int setallx(final int v) {
        for (int i = 0; i < this.bmax; ++i) {
            this.xs[i] = v;
        }
        return v;
    }
    
    public void clear() {
        this.totdist = 0L;
    }
    
    public int setally(final int v) {
        for (int i = 0; i < this.bmax; ++i) {
            this.ys[i] = v;
        }
        return v;
    }
    
    public void setallxy(final int x, final int y) {
        this.setallx(x);
        this.setally(y);
    }
    
    public void shift() {
        final int dx = this.xs[0] - this.xs[1];
        final int dy = this.ys[0] - this.ys[1];
        this.add2buf(this.xs[0], this.ys[0]);
        this.totdist += (int)Math.sqrt(dx * dx + dy * dy);
        for (int i = 0; i < this.bmax - 1; ++i) {
            this.xs[i] = this.xs[i + 1];
            this.ys[i] = this.ys[i + 1];
        }
    }
    
    public void add(final int x, final int y) {
        this.shift();
        this.xs[this.bmax - 1] = x;
        this.ys[this.bmax - 1] = y;
    }
}
