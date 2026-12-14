import java.awt.Graphics;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class MsgPaint
{
    public int maxbuf;
    public short[] xs;
    int nbuf;
    public int nstrokes;
    CyberIO io;
    int growinc;
    public int strokei;
    
    public MsgPaint(final int pts) {
        this.growinc = 256;
        this.maxbuf = pts * 2;
        this.xs = new short[this.maxbuf];
        this.nbuf = 0;
    }
    
    public void delete1() {
        int nbuf2 = 0;
        for (int i = 0; i < this.nstrokes - 1; ++i) {
            final int j = this.xs[nbuf2];
            nbuf2 += j * 2 + 2 + 1;
        }
        this.nbuf = nbuf2;
        --this.nstrokes;
    }
    
    public void deleteall() {
        this.nstrokes = 0;
        this.nbuf = 0;
    }
    
    public void growstrokes() {
        final short[] nx = new short[this.xs.length + this.growinc];
        for (int i = 0; i < this.nbuf; ++i) {
            nx[i] = this.xs[i];
        }
        System.out.println("grew internal paint buffer: size is " + nx.length);
        this.xs = null;
        this.xs = nx;
    }
    
    public void addstroke(final short[] myx, final short[] myy, final int myn, final Color mycol) {
        if (myn * 2 + 2 + 1 + this.nbuf > this.maxbuf) {
            this.growstrokes();
        }
        this.xs[this.nbuf++] = (short)myn;
        final int col = mycol.getRGB();
        this.xs[this.nbuf++] = (short)((col & 0xFFFF0000) >> 16);
        this.xs[this.nbuf++] = (short)(col & 0xFFFF);
        for (int i = 0; i < myn; ++i) {
            this.xs[this.nbuf++] = myx[i];
            this.xs[this.nbuf++] = myy[i];
        }
        ++this.nstrokes;
    }
    
    public boolean drawAllStrokes(final Graphics g) {
        int p = 0;
        g.setColor(Color.white);
        for (int j = 0; j < this.nstrokes; ++j) {
            final int n = this.xs[p++];
            final int col = this.xs[p] << 16 | (this.xs[p + 1] & 0xFFFF);
            g.setColor(new Color(col));
            p += 2;
            if (n == 1 && this.strokei == j) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p], this.xs[p + 1]);
            }
            for (int i = 0; i < n - 1; ++i) {
                if (this.strokei == j) {
                    g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p + 2], this.xs[p + 3]);
                }
                p += 2;
            }
            p += 2;
        }
        ++this.strokei;
        return this.strokei >= this.nstrokes;
    }
    
    public void draw(final Graphics g) {
        int p = 0;
        g.setColor(Color.white);
        for (int j = 0; j < this.nstrokes; ++j) {
            final int n = this.xs[p++];
            final int col = this.xs[p] << 16 | (this.xs[p + 1] & 0xFFFF);
            g.setColor(new Color(col));
            p += 2;
            if (n == 1) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p], this.xs[p + 1]);
            }
            for (int i = 0; i < n - 1; ++i) {
                g.drawLine(this.xs[p], this.xs[p + 1], this.xs[p + 2], this.xs[p + 3]);
                p += 2;
            }
            p += 2;
        }
    }
}
