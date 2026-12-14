/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;

class MsgPaint {
    public int maxbuf;
    public short[] xs;
    int nbuf;
    public int nstrokes;
    CyberIO io;
    int growinc = 256;
    public int strokei;

    public MsgPaint(int pts) {
        this.maxbuf = pts * 2;
        this.xs = new short[this.maxbuf];
        this.nbuf = 0;
    }

    public void delete1() {
        int nbuf2 = 0;
        int i = 0;
        while (i < this.nstrokes - 1) {
            short j = this.xs[nbuf2];
            nbuf2 += j * 2 + 2 + 1;
            ++i;
        }
        this.nbuf = nbuf2;
        --this.nstrokes;
    }

    public void deleteall() {
        this.nstrokes = 0;
        this.nbuf = 0;
    }

    public void growstrokes() {
        short[] nx = new short[this.xs.length + this.growinc];
        int i = 0;
        while (i < this.nbuf) {
            nx[i] = this.xs[i];
            ++i;
        }
        System.out.println("grew internal paint buffer: size is " + nx.length);
        this.xs = null;
        this.xs = nx;
    }

    public void addstroke(short[] myx, short[] myy, int myn, Color mycol) {
        if (myn * 2 + 2 + 1 + this.nbuf > this.maxbuf) {
            this.growstrokes();
        }
        this.xs[this.nbuf++] = (short)myn;
        int col = mycol.getRGB();
        this.xs[this.nbuf++] = (short)((col & 0xFFFF0000) >> 16);
        this.xs[this.nbuf++] = (short)(col & 0xFFFF);
        int i = 0;
        while (i < myn) {
            this.xs[this.nbuf++] = myx[i];
            this.xs[this.nbuf++] = myy[i];
            ++i;
        }
        ++this.nstrokes;
    }

    public boolean drawAllStrokes(Graphics g) {
        int p = 0;
        g.setColor(Color.white);
        int j = 0;
        while (j < this.nstrokes) {
            short n = this.xs[p++];
            int col = this.xs[p] << 16 | this.xs[p + 1] & 0xFFFF;
            g.setColor(new Color(col));
            p += 2;
            if (n == 1 && this.strokei == j) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p], this.xs[p + 1]);
            }
            int i = 0;
            while (i < n - 1) {
                if (this.strokei == j) {
                    g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p + 2], this.xs[p + 3]);
                }
                p += 2;
                ++i;
            }
            p += 2;
            ++j;
        }
        ++this.strokei;
        return this.strokei >= this.nstrokes;
    }

    public void draw(Graphics g) {
        int p = 0;
        g.setColor(Color.white);
        int j = 0;
        while (j < this.nstrokes) {
            short n = this.xs[p++];
            int col = this.xs[p] << 16 | this.xs[p + 1] & 0xFFFF;
            g.setColor(new Color(col));
            p += 2;
            if (n == 1) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p], this.xs[p + 1]);
            }
            int i = 0;
            while (i < n - 1) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p + 2], this.xs[p + 3]);
                p += 2;
                ++i;
            }
            p += 2;
            ++j;
        }
    }
}
