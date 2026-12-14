import java.awt.image.ImageProducer;
import java.awt.image.ColorModel;
import java.awt.image.MemoryImageSource;
import java.awt.Panel;
import java.awt.image.IndexColorModel;

// 
// Decompiled by Procyon v0.6.0
// 

class pxg8 extends pxg
{
    IndexColorModel imc;
    byte[] b;
    byte[] lbuf;
    byte[][][] alut;
    byte[][][] mlut;
    boolean antialias;
    
    public void copyfrompxg(final pxg pp) {
        final pxg8 p = (pxg8)pp;
        System.arraycopy(p.b, 0, this.b, 0, super.cbt);
    }
    
    public void fade2white(final int level) {
        for (int i = 0; i < super.cbt; ++i) {
            if ((0xFF & this.b[i]) < level) {
                this.b[i] = (byte)(level & 0xFF);
            }
        }
    }
    
    public void fade2black(final int level) {
        for (int i = 0; i < super.cbt; ++i) {
            if ((0xFF & this.b[i]) > level) {
                this.b[i] = (byte)(level & 0xFF);
            }
        }
    }
    
    public void buildalut() {
        this.alut = new byte[64][64][64];
        for (int i = 0; i < 64; ++i) {
            for (int j = 0; j < 64; ++j) {
                for (int k = 0; k < 64; ++k) {
                    final int alpha = i << 2;
                    final int src = j << 2;
                    final int dest = k << 2;
                    this.alut[63 - i][j][k] = (byte)(dest + (src - dest) * alpha / 252);
                }
            }
        }
        this.mlut = new byte[64][64][64];
        for (int i = 0; i < 64; ++i) {
            for (int j = 0; j < 64; ++j) {
                for (int k = 0; k < 64; ++k) {
                    final int alpha = i << 2;
                    final int src = j << 2;
                    final int dest = k << 2;
                    this.mlut[i][j][k] = (byte)(src * dest / 252 * alpha / 252);
                }
            }
        }
        System.out.println("* alpha lut built");
    }
    
    public pxg8(final int w, final int h, final Panel p) {
        super(w, h, p);
        this.antialias = true;
        final byte[] gs = new byte[256];
        final byte[] gs2 = new byte[256];
        for (int i = 0; i < 256; ++i) {
            gs2[i] = -1;
            gs[i] = (byte)(i & 0xFF);
        }
        this.imc = new IndexColorModel(8, 256, gs, gs, gs);
        this.b = new byte[super.cbt];
        super.ms = new MemoryImageSource(super.cbw, super.cbh, this.imc, this.b, 0, super.cbw);
        super.im = p.createImage(super.ms);
        super.ms.setAnimated(true);
        this.lbuf = new byte[super.cbw];
        super.mode = 8;
        System.out.println("--> using pxg8 new");
        this.buildalut();
    }
    
    public void setrgb(final int r, final int g, final int b) {
        this.setgray(r);
    }
    
    public void setgray(int b) {
        if (b < 0) {
            b = 0;
        }
        if (b > 255) {
            b = 255;
        }
        super.col = b;
    }
    
    public void drawRect(final int x, final int y, final int w, final int h) {
        this.fillRect(x, y, w, 1);
        this.fillRect(x, y + h - 1, w, 1);
        this.fillRect(x, y, 1, h);
        this.fillRect(x + w - 1, y, 1, h);
    }
    
    public void fillRect(int x, int y, int w, int h) {
        final byte bcol = (byte)super.col;
        if (x < super.clipx1 && x + w < super.clipx1) {
            return;
        }
        if (y < super.clipy1 && y + h < super.clipy1) {
            return;
        }
        if (x > super.clipx2 || y > super.clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= super.cbw) {
            x = super.cbw - 1;
        }
        if (y >= super.cbh) {
            y = super.cbh - 1;
        }
        if (x + w >= super.cbw) {
            w = super.cbw - x;
        }
        if (y + h >= super.cbh) {
            h = super.cbh - y;
        }
        final int x2 = x + w;
        final int y2 = y + h;
        for (int i = x; i < x2; ++i) {
            this.lbuf[i] = bcol;
        }
        for (int j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            System.arraycopy(this.lbuf, x, this.b, k, w);
        }
    }
    
    public void invertRect(int x, int y, int w, int h) {
        final byte bcol = (byte)super.col;
        if (x < super.clipx1 && x + w < super.clipx1) {
            return;
        }
        if (y < super.clipy1 && y + h < super.clipy1) {
            return;
        }
        if (x > super.clipx2 || y > super.clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= super.cbw) {
            x = super.cbw - 1;
        }
        if (y >= super.cbh) {
            y = super.cbh - 1;
        }
        if (x + w >= super.cbw) {
            w = super.cbw - x;
        }
        if (y + h >= super.cbh) {
            h = super.cbh - y;
        }
        final int x2 = x + w;
        for (int y2 = y + h, j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            for (int i = 0; i < w; ++i) {
                this.b[k + i] = (byte)(255 - (0xFF & this.b[k + i]));
            }
        }
    }
    
    public void brightenRect(int x, int y, int w, int h) {
        final byte bcol = (byte)super.col;
        if (x < super.clipx1 && x + w < super.clipx1) {
            return;
        }
        if (y < super.clipy1 && y + h < super.clipy1) {
            return;
        }
        if (x > super.clipx2 || y > super.clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= super.cbw) {
            x = super.cbw - 1;
        }
        if (y >= super.cbh) {
            y = super.cbh - 1;
        }
        if (x + w >= super.cbw) {
            w = super.cbw - x;
        }
        if (y + h >= super.cbh) {
            h = super.cbh - y;
        }
        final int x2 = x + w;
        for (int y2 = y + h, j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            for (int i = 0; i < w; ++i) {
                this.b[k + i] = (byte)(127 + (0xFF & this.b[k + i]) / 4);
            }
        }
    }
    
    public void darkenRect(int x, int y, int w, int h) {
        final byte bcol = (byte)super.col;
        if (x < super.clipx1 && x + w < super.clipx1) {
            return;
        }
        if (y < super.clipy1 && y + h < super.clipy1) {
            return;
        }
        if (x > super.clipx2 || y > super.clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= super.cbw) {
            x = super.cbw - 1;
        }
        if (y >= super.cbh) {
            y = super.cbh - 1;
        }
        if (x + w >= super.cbw) {
            w = super.cbw - x;
        }
        if (y + h >= super.cbh) {
            h = super.cbh - y;
        }
        final int x2 = x + w;
        for (int y2 = y + h, j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            for (int i = 0; i < w; ++i) {
                this.b[k + i] = (byte)(190 + (0xFF & this.b[k + i]) / 4);
            }
        }
    }
    
    public void blt(final img srcim, int sx1, int sy1, int w, int h, int x1, int y1) {
        final byte[] src = srcim.bsbyte;
        final int sw = srcim.w;
        final int sh = srcim.h;
        if (x1 + sw < 0 || y1 + sh < 0) {
            return;
        }
        if (x1 < 0) {
            sx1 -= x1;
            w += x1;
            x1 = 0;
        }
        if (y1 < 0) {
            sy1 -= y1;
            h += y1;
            y1 = 0;
        }
        int x2 = x1 + w;
        int y2 = y1 + h;
        if (x1 > super.cbw || y1 > super.cbh) {
            return;
        }
        if (x2 > super.cbw) {
            w = super.cbw - x1;
        }
        if (y2 > super.cbh) {
            h = super.cbh - y1;
        }
        final int sx2 = sx1 + w;
        final int sy2 = sy1 + h;
        if (sx2 > sw) {
            w = sw - sx1;
        }
        if (sy2 > sh) {
            h = sh - sy1;
        }
        x2 = x1 + w;
        y2 = y1 + h;
        for (int j = y1, srcp = sy1 * sw, destp = y1 * super.cbw; j < y2; ++j, srcp += sw, destp += super.cbw) {
            System.arraycopy(src, sx1 + srcp, this.b, x1 + destp, w);
        }
    }
    
    public void fadeRect(int x, int y, int w, int h) {
        final byte bcol = (byte)super.col;
        if (x < super.clipx1 && x + w < super.clipx1) {
            return;
        }
        if (y < super.clipy1 && y + h < super.clipy1) {
            return;
        }
        if (x > super.clipx2 || y > super.clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= super.cbw) {
            x = super.cbw - 1;
        }
        if (y >= super.cbh) {
            y = super.cbh - 1;
        }
        if (x + w >= super.cbw) {
            w = super.cbw - x;
        }
        if (y + h >= super.cbh) {
            h = super.cbh - y;
        }
        final int x2 = x + w;
        final int y2 = y + h;
        for (int i = x; i < x2; ++i) {
            this.lbuf[i] = bcol;
        }
        for (int j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            System.arraycopy(this.lbuf, x, this.b, k, w);
        }
    }
    
    public float abltcount(final aim a, final int atx, final int aty, int g) {
        int k = 0;
        int dest = 0;
        int cnt = 0;
        int tot = 0;
        final int[][] v = a.v;
        final int w = a.w;
        final int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= super.clipy2 || atx >= super.clipx2) {
            return 0.0f;
        }
        if (atx + w < super.clipx1 || aty + h < super.clipy1) {
            return 0.0f;
        }
        for (int j = 0, bbase = aty * super.cbw; j < h; ++j, bbase += super.cbw) {
            final int[] p = v[j];
            final int lk = p[0];
            if (my >= super.clipy1 && my < super.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    final int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != 63) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        final int dmx = atx;
                        if (x1 < super.clipx1) {
                            mx += super.clipx1 - x1;
                            x1 = super.clipx1;
                        }
                        if (x2 >= super.clipx2) {
                            lv -= x2 - super.clipx2;
                            x2 = super.clipx2;
                        }
                        int bstart = bbase + x1;
                        final int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = (this.b[bstart] & 0xFF);
                                if (dest < 250) {
                                    ++cnt;
                                }
                                ++tot;
                                ++bstart;
                            }
                        }
                        catch (final Exception ex) {
                            System.out.println("here");
                            System.out.println("blt atx aty: " + atx + "," + aty);
                            System.out.println("bstart:" + bstart);
                            System.out.println("tv: " + tv);
                            System.out.println("g: " + g);
                            System.out.println("dest: " + (dest >> 2));
                            System.out.println("alut:" + this.alut[tv][g][dest >> 2]);
                        }
                    }
                    ++i;
                }
            }
            if (++my == super.cbh) {
                break;
            }
        }
        if (tot == 0) {
            return 0.0f;
        }
        return cnt / (float)tot;
    }
    
    public void ablt(final aim a, final int atx, final int aty, int g) {
        int k = 0;
        int dest = 0;
        final int[][] v = a.v;
        final int w = a.w;
        final int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= super.clipy2 || atx >= super.clipx2) {
            return;
        }
        if (atx + w < super.clipx1 || aty + h < super.clipy1) {
            return;
        }
        for (int j = 0, bbase = aty * super.cbw; j < h; ++j, bbase += super.cbw) {
            final int[] p = v[j];
            final int lk = p[0];
            if (my >= super.clipy1 && my < super.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    final int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != 63) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        final int dmx = atx;
                        if (x1 < super.clipx1) {
                            mx += super.clipx1 - x1;
                            x1 = super.clipx1;
                        }
                        if (x2 >= super.clipx2) {
                            lv -= x2 - super.clipx2;
                            x2 = super.clipx2;
                        }
                        int bstart = bbase + x1;
                        final int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = (this.b[bstart] & 0xFF);
                                this.b[bstart++] = this.alut[tv][g][dest >> 2];
                            }
                        }
                        catch (final Exception ex) {
                            System.out.println("here");
                            System.out.println("blt atx aty: " + atx + "," + aty);
                            System.out.println("bstart:" + bstart);
                            System.out.println("tv: " + tv);
                            System.out.println("g: " + g);
                            System.out.println("dest: " + (dest >> 2));
                            System.out.println("alut:" + this.alut[tv][g][dest >> 2]);
                        }
                    }
                    ++i;
                }
            }
            if (++my == super.cbh) {
                break;
            }
        }
    }
    
    public void ablt2(final aim a, final int atx, final int aty, int blend) {
        int k = 0;
        int dest = 0;
        final int src = 0;
        final int alpha = 0;
        final int[][] v = a.v;
        final int w = a.w;
        final int h = a.h;
        int my = aty;
        blend >>= 2;
        if (aty >= super.clipy2 || atx >= super.clipx2) {
            return;
        }
        if (atx + w < super.clipx1 || aty + h < super.clipy1) {
            return;
        }
        for (int j = 0, bbase = aty * super.cbw; j < h; ++j, bbase += super.cbw) {
            final int[] p = v[j];
            final int lk = p[0];
            if (my >= super.clipy1 && my < super.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    final int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    final int dmx = atx;
                    if (x1 < super.clipx1) {
                        mx += super.clipx1 - x1;
                        x1 = super.clipx1;
                    }
                    if (x2 >= super.clipx2) {
                        lv -= x2 - super.clipx2;
                        x2 = super.clipx2;
                    }
                    int bstart = bbase + x1;
                    final int bbend = bbase + x2;
                    try {
                        while (bstart < bbend) {
                            dest = (this.b[bstart] & 0xFF);
                            this.b[bstart++] = this.alut[blend][tv][dest >> 2];
                        }
                    }
                    catch (final Exception ex) {
                        System.out.println("here " + alpha + "/" + src + " tv g: " + tv);
                        System.out.println("blt atx aty: " + atx + "," + aty);
                        System.out.println("bstart:" + bstart);
                        System.out.println("tv: " + tv);
                        System.out.println("dest: " + (dest >> 2));
                    }
                    ++i;
                }
            }
            if (++my == super.cbh) {
                break;
            }
        }
    }
    
    public void blt(final aim a, final int atx, final int aty) {
        int k = 0;
        final int[][] v = a.v;
        final int w = a.w;
        final int h = a.h;
        int my = aty;
        if (aty >= super.clipy2 || atx >= super.clipx2) {
            return;
        }
        if (atx + w < super.clipx1 || aty + h < super.clipy1) {
            return;
        }
        for (int j = 0, bbase = aty * super.cbw; j < h; ++j, bbase += super.cbw) {
            final int[] p = v[j];
            final int lk = p[0];
            if (my >= super.clipy1 && my < super.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    final int tv = p[k++] << 2;
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    final int dmx = atx;
                    if (x1 < super.clipx1) {
                        mx += super.clipx1 - x1;
                        x1 = super.clipx1;
                    }
                    if (x2 >= super.clipx2) {
                        lv -= x2 - super.clipx2;
                        x2 = super.clipx2;
                    }
                    for (int bstart = bbase + x1, bbend = bbase + x2; bstart < bbend; this.b[bstart++] = (byte)tv) {}
                    ++i;
                }
            }
            if (++my == super.cbh) {
                break;
            }
        }
    }
    
    public void setDot(final int x, final int y, final int val) {
        if (x < 0 || x > super.cbw || y < 0 || y > super.cbh) {
            return;
        }
        int checkVal;
        if (val < 0) {
            checkVal = 0;
        }
        else if (val > 255) {
            checkVal = 255;
        }
        else {
            checkVal = val;
        }
        this.b[x + y * super.cbw] = (byte)(0xFF & checkVal);
    }
    
    void intensifyPixel(final int x, final int y, float dist) {
        if (x < 0 || x > super.cbw || y < 0 || y > super.cbh) {
            return;
        }
        if (dist < 0.0f) {
            dist = 0.0f - dist;
        }
        if (dist > 1.0f) {
            return;
        }
        final int index = y * super.cbw + x;
        int val = (int)((0xFF & this.b[index]) * dist + super.col * (1.0f - dist));
        if (val > 255) {
            val = 255;
        }
        else if (val < 0) {
            val = 0;
        }
        this.b[index] = (byte)(0xFF & val);
    }
    
    public void line(final int ox1, final int oy1, final int ox2, final int oy2) {
        int sdx = 0;
        int sdy = 0;
        int incy = 0;
        int incx = 0;
        final boolean backwards = false;
        final boolean slopeDown = false;
        if (ox1 == ox2) {
            final int x = ox1;
            int y1;
            int y2;
            if (oy1 < oy2) {
                y1 = oy1;
                y2 = oy2;
            }
            else {
                y1 = oy2;
                y2 = oy1;
            }
            for (int y3 = y1; y3 <= y2; ++y3) {
                this.intensifyPixel(x, y3, 0.0f);
            }
            return;
        }
        final float slope = (oy2 - oy1) / (float)(ox2 - ox1);
        int which;
        if (slope >= 0.0f && slope <= 1.0f) {
            which = 1;
        }
        else if (slope > 1.0f) {
            which = 2;
        }
        else if (slope < -1.0f) {
            which = 3;
        }
        else {
            which = 4;
        }
        int y1;
        int y2;
        int x2;
        int x3;
        if (((which == 1 || which == 2 || which == 4) && ox1 > ox2) || (which == 3 && ox1 < ox2)) {
            x2 = ox2;
            x3 = ox1;
            y1 = oy2;
            y2 = oy1;
        }
        else {
            x2 = ox1;
            y1 = oy1;
            x3 = ox2;
            y2 = oy2;
        }
        final int dx = x3 - x2;
        final int dy = y2 - y1;
        int d;
        int incrE;
        int incrNE;
        if (which == 1) {
            sdx = dx;
            d = 2 * dy - dx;
            incy = 1;
            incrE = 2 * dy;
            incrNE = 2 * (dy - dx);
        }
        else if (which == 2) {
            sdy = dy;
            d = 2 * dx - dy;
            incx = 1;
            incrE = 2 * dx;
            incrNE = 2 * (dx - dy);
        }
        else if (which == 3) {
            sdy = -dy;
            d = -2 * dx - dy;
            incx = -1;
            incrE = -2 * dx;
            incrNE = -2 * (dx + dy);
        }
        else {
            sdx = -dx;
            d = -2 * dy - dx;
            incy = -1;
            incrE = -2 * dy;
            incrNE = -2 * (dy + dx);
        }
        if (which == 1 || which == 4) {
            int twoV = 0;
            final float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            final float twoDX = 2 * sdx * invDenom;
            int x = x2;
            int y3 = y1;
            if (this.antialias) {
                this.intensifyPixel(x, y3, 0.0f);
                this.intensifyPixel(x, y3 + 1, twoDX);
                this.intensifyPixel(x, y3 - 1, twoDX);
            }
            else {
                this.intensifyPixel(x, y3, 0.0f);
            }
            while (x < x3) {
                if (d < 0) {
                    twoV = d + dx;
                    d += incrE;
                    ++x;
                }
                else {
                    twoV = d - dx;
                    d += incrNE;
                    ++x;
                    y3 += incy;
                }
                final float scratch = twoV * invDenom;
                if (this.antialias) {
                    this.intensifyPixel(x, y3, scratch);
                    this.intensifyPixel(x, y3 + 1, twoDX - scratch);
                    this.intensifyPixel(x, y3 - 1, twoDX + scratch);
                }
                else {
                    this.intensifyPixel(x, y3, 0.0f);
                }
            }
        }
        else {
            int twoV = 0;
            final float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            final float twoDX = 2 * sdy * invDenom;
            int x = x2;
            int y3 = y1;
            if (this.antialias) {
                this.intensifyPixel(x, y3, 0.0f);
                this.intensifyPixel(x + 1, y3, twoDX);
                this.intensifyPixel(x - 1, y3, twoDX);
            }
            else {
                this.intensifyPixel(x, y3, 0.0f);
            }
            while (y3 < y2) {
                if (d < 0) {
                    twoV = d + dy;
                    d += incrE;
                    ++y3;
                }
                else {
                    twoV = d - dy;
                    d += incrNE;
                    ++y3;
                    x += incx;
                }
                final float scratch = twoV * invDenom;
                if (this.antialias) {
                    this.intensifyPixel(x, y3, scratch);
                    this.intensifyPixel(x + 1, y3, twoDX - scratch);
                    this.intensifyPixel(x - 1, y3, twoDX + scratch);
                }
                else {
                    this.intensifyPixel(x, y3, 0.0f);
                }
            }
        }
    }
}
