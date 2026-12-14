// 
// Decompiled by Procyon v0.6.0
// 

public class onelinecoder
{
    public int[] xs;
    public int[] ys;
    public int nbytes;
    public static final int ENCODEMAX = 2048;
    static int[] xbuf;
    static int[] ybuf;
    public int npoints;
    public byte[] bs;
    static byte[] bsbuf;
    int curb;
    int curh;
    public byte[] info;
    oneline99 ol;
    int[] bsize;
    
    public onelinecoder(final oneline99 o) {
        this.bsize = new int[] { 2, 4, 8, 12 };
        this.ol = o;
    }
    
    public int[] newxs() {
        final int[] x = new int[this.npoints];
        for (int i = 0; i < this.npoints; ++i) {
            x[i] = this.xs[i];
        }
        return x;
    }
    
    public int[] newys() {
        final int[] y = new int[this.npoints];
        for (int i = 0; i < this.npoints; ++i) {
            y[i] = this.ys[i];
        }
        return y;
    }
    
    public int numxy() {
        return this.npoints;
    }
    
    public String strbyte(final byte b) {
        String s = "";
        for (int i = 7; i >= 0; --i) {
            if ((b & 1 << i) > 0) {
                s = String.valueOf(s) + "1";
            }
            else {
                s = String.valueOf(s) + "0";
            }
        }
        return s;
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public int singledecode(final byte flags) {
        int res = 0;
        final int bid = flags & 0x3;
        if (bid == 3) {
            res = (this.posbyte(this.getbits(8)) << 4 | this.posbyte(this.getbits(4)));
        }
        else {
            res = this.posbyte(this.getbits(this.bsize[bid]));
        }
        return res * (((flags & 0x4) > 0) ? -1 : 1);
    }
    
    public int decode(final byte[] myb) {
        final String s = "";
        this.bs = myb;
        this.curb = 1;
        this.npoints = (this.posbyte(this.bs[this.curb]) * 256 | this.posbyte(this.bs[this.curb + 1]));
        this.curb += 2;
        final int firstx = 0;
        final int firsty = 0;
        this.xs = new int[this.npoints];
        this.ys = new int[this.npoints];
        this.info = new byte[this.npoints];
        this.curh = 0;
        for (int i = 0; i < this.npoints; ++i) {
            this.info[i] = (byte)(this.getbits(3) << 4 | this.getbits(3));
        }
        if (this.curh != 0) {
            this.curh = 0;
            ++this.curb;
        }
        this.ol.msg("uncompressing...");
        for (int i = 0; i < this.npoints; ++i) {
            final byte x = (byte)(this.info[i] >> 4);
            final byte y = (byte)(this.info[i] & 0xF);
            onelinecoder.xbuf[i] = this.singledecode(x);
            onelinecoder.ybuf[i] = this.singledecode(y);
            if (this.ol.cancelp) {
                this.ol.successp = false;
                return 0;
            }
        }
        this.xs[0] = firstx;
        this.ys[0] = firsty;
        this.ol.msg("final data prep...");
        for (int i = 1; i < this.npoints; ++i) {
            this.xs[i] = onelinecoder.xbuf[i] + this.xs[i - 1];
            this.ys[i] = onelinecoder.ybuf[i] + this.ys[i - 1];
            if (this.ol.cancelp) {
                this.ol.successp = false;
                return 0;
            }
        }
        return this.npoints;
    }
    
    public byte getbits(final int nbits) {
        byte mask = 0;
        for (int i = 0; i < nbits; ++i) {
            mask |= (byte)(1 << i);
        }
        String s = "Getbits: nbits: " + nbits + " curb/curh: " + this.curb + "/" + this.curh + " ... active byte: " + this.strbyte(this.bs[this.curb]);
        byte res;
        if (this.curh + nbits > 8) {
            final int sh = 8 - this.curh - nbits;
            s = String.valueOf(s) + " shift is " + sh;
            res = (byte)((this.bs[this.curb] & mask >> -sh) << -sh);
            this.curh = 0;
            ++this.curb;
            final byte res2 = (byte)((this.bs[this.curb] & ((byte)(mask << 8 + sh) & 0xFF)) >> 8 + sh);
            s = String.valueOf(s) + " res is " + this.strbyte(res) + ", res2 is " + this.strbyte(res2);
            res |= res2;
            this.curh = -sh;
        }
        else {
            final int sh = 8 - this.curh - nbits;
            res = (byte)((this.bs[this.curb] & mask << sh) >> sh);
            this.curh += nbits;
        }
        s = String.valueOf(s) + "  val is " + this.strbyte(res);
        if (this.curh == 8) {
            ++this.curb;
            this.curh = 0;
        }
        return res;
    }
    
    public void addbits(final byte b, final int nbits) {
        if (this.curh + nbits > 8) {
            final int sh = 8 - this.curh - nbits;
            final byte[] bs = this.bs;
            final int curb = this.curb;
            bs[curb] |= (byte)(b >> -sh);
            this.curh = 0;
            ++this.curb;
            final byte[] bs2 = this.bs;
            final int curb2 = this.curb;
            bs2[curb2] |= (byte)(b << 8 + sh);
            this.curh = -sh;
        }
        else {
            final byte[] bs3 = this.bs;
            final int curb3 = this.curb;
            bs3[curb3] |= (byte)(b << 8 - this.curh - nbits);
            this.curh += nbits;
        }
        if (this.curh == 8) {
            ++this.curb;
            this.curh = 0;
        }
    }
    
    public void infoencode(int a) {
        byte b = 0;
        if (a < 0) {
            b = 4;
            a = -a;
        }
        else {
            b = 0;
        }
        if (a < 4) {
            b |= 0x0;
        }
        else if (a < 16) {
            b |= 0x1;
        }
        else if (a < 256) {
            b |= 0x2;
        }
        else if (a < 4096) {
            b |= 0x3;
        }
        else {
            System.out.println("infoencode: Got number bigger than limits ... uh oh ....");
        }
        this.addbits(b, 3);
    }
    
    public void singleencode(int a) {
        if (a < 0) {
            a = -a;
        }
        if (a < 4) {
            this.addbits((byte)a, 2);
        }
        else if (a < 16) {
            this.addbits((byte)a, 4);
        }
        else if (a < 256) {
            this.addbits((byte)a, 8);
        }
        else if (a < 4096) {
            this.addbits((byte)(a >> 4), 8);
            this.addbits((byte)(a & 0xF), 4);
        }
    }
    
    public byte[] encode(final int[] myx, final int[] myy, final int mynpoints) {
        final int firstx = myx[0];
        final int firsty = myy[0];
        this.bs = onelinecoder.bsbuf;
        final int n = 0;
        this.curh = n;
        this.curb = n;
        onelinecoder.xbuf[0] = 0;
        onelinecoder.ybuf[0] = 0;
        for (int i = 1; i < mynpoints; ++i) {
            onelinecoder.xbuf[i] = myx[i] - myx[i - 1];
            onelinecoder.ybuf[i] = myy[i] - myy[i - 1];
        }
        this.xs = onelinecoder.xbuf;
        this.ys = onelinecoder.ybuf;
        this.npoints = mynpoints;
        this.curh = 0;
        ++this.curb;
        for (int i = 0; i < this.bs.length; ++i) {
            this.bs[i] = 0;
        }
        this.bs[0] = 15;
        this.bs[this.curb++] = (byte)(this.npoints >> 8 & 0xFF);
        this.bs[this.curb++] = (byte)(this.npoints & 0xFF);
        for (int i = 0; i < this.npoints; ++i) {
            this.infoencode(this.xs[i]);
            this.infoencode(this.ys[i]);
        }
        if (this.curh != 0) {
            this.curh = 0;
            ++this.curb;
        }
        for (int i = 0; i < mynpoints; ++i) {
            this.singleencode(this.xs[i]);
            this.singleencode(this.ys[i]);
        }
        this.nbytes = this.curb + 1;
        return this.bs;
    }
    
    public void test() {
        final int[] myx = new int[25];
        final int[] myy = new int[25];
        for (int i = 0; i < myx.length; ++i) {
            myy[myx[i] = i] = -(myx.length - i);
        }
        final byte[] myb = this.encode(myx, myy, myx.length);
        for (int i = 0; i < this.nbytes; ++i) {
            System.out.println("encodebyte[" + i + "]= " + this.strbyte(myb[i]));
        }
        this.decode(myb);
    }
    
    static {
        onelinecoder.xbuf = new int[2048];
        onelinecoder.ybuf = new int[2048];
        onelinecoder.bsbuf = new byte[2048];
    }
}
