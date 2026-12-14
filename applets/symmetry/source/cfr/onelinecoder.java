/*
 * Decompiled with CFR 0.152.
 */
public class onelinecoder {
    public int[] xs;
    public int[] ys;
    public int nbytes;
    public static final int ENCODEMAX = 2048;
    static int[] xbuf = new int[2048];
    static int[] ybuf = new int[2048];
    public int npoints;
    public byte[] bs;
    static byte[] bsbuf = new byte[2048];
    int curb;
    int curh;
    public byte[] info;
    oneline99 ol;
    int[] bsize = new int[]{2, 4, 8, 12};

    public onelinecoder(oneline99 o) {
        this.ol = o;
    }

    public int[] newxs() {
        int[] x = new int[this.npoints];
        int i = 0;
        while (i < this.npoints) {
            x[i] = this.xs[i];
            ++i;
        }
        return x;
    }

    public int[] newys() {
        int[] y = new int[this.npoints];
        int i = 0;
        while (i < this.npoints) {
            y[i] = this.ys[i];
            ++i;
        }
        return y;
    }

    public int numxy() {
        return this.npoints;
    }

    public String strbyte(byte b) {
        String s = "";
        int i = 7;
        while (i >= 0) {
            s = (b & 1 << i) > 0 ? String.valueOf(s) + "1" : String.valueOf(s) + "0";
            --i;
        }
        return s;
    }

    public int posbyte(byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    public int singledecode(byte flags) {
        int res = 0;
        int bid = flags & 3;
        res = bid == 3 ? this.posbyte(this.getbits(8)) << 4 | this.posbyte(this.getbits(4)) : this.posbyte(this.getbits(this.bsize[bid]));
        return res * ((flags & 4) > 0 ? -1 : 1);
    }

    public int decode(byte[] myb) {
        String s = "";
        this.bs = myb;
        this.curb = 1;
        this.npoints = this.posbyte(this.bs[this.curb]) * 256 | this.posbyte(this.bs[this.curb + 1]);
        this.curb += 2;
        int firstx = 0;
        int firsty = 0;
        this.xs = new int[this.npoints];
        this.ys = new int[this.npoints];
        this.info = new byte[this.npoints];
        this.curh = 0;
        int i = 0;
        while (i < this.npoints) {
            this.info[i] = (byte)(this.getbits(3) << 4 | this.getbits(3));
            ++i;
        }
        if (this.curh != 0) {
            this.curh = 0;
            ++this.curb;
        }
        this.ol.msg("uncompressing...");
        i = 0;
        while (i < this.npoints) {
            byte x = (byte)(this.info[i] >> 4);
            byte y = (byte)(this.info[i] & 0xF);
            onelinecoder.xbuf[i] = this.singledecode(x);
            onelinecoder.ybuf[i] = this.singledecode(y);
            if (this.ol.cancelp) {
                this.ol.successp = false;
                return 0;
            }
            ++i;
        }
        this.xs[0] = firstx;
        this.ys[0] = firsty;
        this.ol.msg("final data prep...");
        i = 1;
        while (i < this.npoints) {
            this.xs[i] = xbuf[i] + this.xs[i - 1];
            this.ys[i] = ybuf[i] + this.ys[i - 1];
            if (this.ol.cancelp) {
                this.ol.successp = false;
                return 0;
            }
            ++i;
        }
        return this.npoints;
    }

    public byte getbits(int nbits) {
        byte res;
        int mask = 0;
        int i = 0;
        while (i < nbits) {
            mask = (byte)(mask | 1 << i);
            ++i;
        }
        String s = "Getbits: nbits: " + nbits + " curb/curh: " + this.curb + "/" + this.curh + " ... active byte: " + this.strbyte(this.bs[this.curb]);
        if (this.curh + nbits > 8) {
            int sh = 8 - this.curh - nbits;
            s = String.valueOf(s) + " shift is " + sh;
            res = (byte)((this.bs[this.curb] & mask >> -sh) << -sh);
            this.curh = 0;
            ++this.curb;
            byte res2 = (byte)((this.bs[this.curb] & ((byte)(mask << 8 + sh) & 0xFF)) >> 8 + sh);
            s = String.valueOf(s) + " res is " + this.strbyte(res) + ", res2 is " + this.strbyte(res2);
            res = (byte)(res | res2);
            this.curh = -sh;
        } else {
            int sh = 8 - this.curh - nbits;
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

    public void addbits(byte b, int nbits) {
        if (this.curh + nbits > 8) {
            int sh = 8 - this.curh - nbits;
            int n = this.curb++;
            this.bs[n] = (byte)(this.bs[n] | b >> -sh);
            this.curh = 0;
            int n2 = this.curb;
            this.bs[n2] = (byte)(this.bs[n2] | b << 8 + sh);
            this.curh = -sh;
        } else {
            int n = this.curb;
            this.bs[n] = (byte)(this.bs[n] | b << 8 - this.curh - nbits);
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
        } else {
            b = 0;
        }
        if (a < 4) {
            b = (byte)(b | 0);
        } else if (a < 16) {
            b = (byte)(b | 1);
        } else if (a < 256) {
            b = (byte)(b | 2);
        } else if (a < 4096) {
            b = (byte)(b | 3);
        } else {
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
        } else if (a < 16) {
            this.addbits((byte)a, 4);
        } else if (a < 256) {
            this.addbits((byte)a, 8);
        } else if (a < 4096) {
            this.addbits((byte)(a >> 4), 8);
            this.addbits((byte)(a & 0xF), 4);
        }
    }

    public byte[] encode(int[] myx, int[] myy, int mynpoints) {
        int firstx = myx[0];
        int firsty = myy[0];
        this.bs = bsbuf;
        this.curh = 0;
        this.curb = 0;
        onelinecoder.xbuf[0] = 0;
        onelinecoder.ybuf[0] = 0;
        int i = 1;
        while (i < mynpoints) {
            onelinecoder.xbuf[i] = myx[i] - myx[i - 1];
            onelinecoder.ybuf[i] = myy[i] - myy[i - 1];
            ++i;
        }
        this.xs = xbuf;
        this.ys = ybuf;
        this.npoints = mynpoints;
        this.curh = 0;
        ++this.curb;
        i = 0;
        while (i < this.bs.length) {
            this.bs[i] = 0;
            ++i;
        }
        this.bs[0] = 15;
        this.bs[this.curb++] = (byte)(this.npoints >> 8 & 0xFF);
        this.bs[this.curb++] = (byte)(this.npoints & 0xFF);
        i = 0;
        while (i < this.npoints) {
            this.infoencode(this.xs[i]);
            this.infoencode(this.ys[i]);
            ++i;
        }
        if (this.curh != 0) {
            this.curh = 0;
            ++this.curb;
        }
        i = 0;
        while (i < mynpoints) {
            this.singleencode(this.xs[i]);
            this.singleencode(this.ys[i]);
            ++i;
        }
        this.nbytes = this.curb + 1;
        return this.bs;
    }

    public void test() {
        int[] myx = new int[25];
        int[] myy = new int[25];
        int i = 0;
        while (i < myx.length) {
            myx[i] = i;
            myy[i] = -(myx.length - i);
            ++i;
        }
        byte[] myb = this.encode(myx, myy, myx.length);
        i = 0;
        while (i < this.nbytes) {
            System.out.println("encodebyte[" + i + "]= " + this.strbyte(myb[i]));
            ++i;
        }
        this.decode(myb);
    }
}

