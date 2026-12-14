/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Panel;
import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.awt.image.MemoryImageSource;

class pxg8
extends pxg {
    IndexColorModel imc;
    byte[] b;
    byte[] lbuf;
    byte[][][] alut;
    byte[][][] mlut;
    boolean antialias = true;

    public void copyfrompxg(pxg pp) {
        pxg8 p = (pxg8)pp;
        System.arraycopy(p.b, 0, this.b, 0, this.cbt);
    }

    public void fade2white(int level) {
        int i = 0;
        while (i < this.cbt) {
            if ((0xFF & this.b[i]) < level) {
                this.b[i] = (byte)(level & 0xFF);
            }
            ++i;
        }
    }

    public void fade2black(int level) {
        int i = 0;
        while (i < this.cbt) {
            if ((0xFF & this.b[i]) > level) {
                this.b[i] = (byte)(level & 0xFF);
            }
            ++i;
        }
    }

    public void buildalut() {
        int dest;
        int src;
        int alpha;
        int k;
        int j;
        this.alut = new byte[64][64][64];
        int i = 0;
        while (i < 64) {
            j = 0;
            while (j < 64) {
                k = 0;
                while (k < 64) {
                    alpha = i << 2;
                    src = j << 2;
                    dest = k << 2;
                    this.alut[63 - i][j][k] = (byte)(dest + (src - dest) * alpha / 252);
                    ++k;
                }
                ++j;
            }
            ++i;
        }
        this.mlut = new byte[64][64][64];
        i = 0;
        while (i < 64) {
            j = 0;
            while (j < 64) {
                k = 0;
                while (k < 64) {
                    alpha = i << 2;
                    src = j << 2;
                    dest = k << 2;
                    this.mlut[i][j][k] = (byte)(src * dest / 252 * alpha / 252);
                    ++k;
                }
                ++j;
            }
            ++i;
        }
        System.out.println("* alpha lut built");
    }

    public pxg8(int w, int h, Panel p) {
        super(w, h, p);
        byte[] gs = new byte[256];
        byte[] gs2 = new byte[256];
        int i = 0;
        while (i < 256) {
            gs2[i] = -1;
            gs[i] = (byte)(i & 0xFF);
            ++i;
        }
        this.imc = new IndexColorModel(8, 256, gs, gs, gs);
        this.b = new byte[this.cbt];
        this.ms = new MemoryImageSource(this.cbw, this.cbh, (ColorModel)this.imc, this.b, 0, this.cbw);
        this.im = p.createImage(this.ms);
        this.ms.setAnimated(true);
        this.lbuf = new byte[this.cbw];
        this.mode = 8;
        System.out.println("--> using pxg8 new");
        this.buildalut();
    }

    public void setrgb(int r, int g, int b) {
        this.setgray(r);
    }

    public void setgray(int b) {
        if (b < 0) {
            b = 0;
        }
        if (b > 255) {
            b = 255;
        }
        this.col = b;
    }

    public void drawRect(int x, int y, int w, int h) {
        this.fillRect(x, y, w, 1);
        this.fillRect(x, y + h - 1, w, 1);
        this.fillRect(x, y, 1, h);
        this.fillRect(x + w - 1, y, 1, h);
    }

    public void fillRect(int x, int y, int w, int h) {
        byte bcol = (byte)this.col;
        if (x < this.clipx1 && x + w < this.clipx1) {
            return;
        }
        if (y < this.clipy1 && y + h < this.clipy1) {
            return;
        }
        if (x > this.clipx2 || y > this.clipy2) {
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
        if (x >= this.cbw) {
            x = this.cbw - 1;
        }
        if (y >= this.cbh) {
            y = this.cbh - 1;
        }
        if (x + w >= this.cbw) {
            w = this.cbw - x;
        }
        if (y + h >= this.cbh) {
            h = this.cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int i = x;
        while (i < x2) {
            this.lbuf[i] = bcol;
            ++i;
        }
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            System.arraycopy(this.lbuf, x, this.b, k, w);
            ++j;
            k += this.cbw;
        }
    }

    public void invertRect(int x, int y, int w, int h) {
        byte bcol = (byte)this.col;
        if (x < this.clipx1 && x + w < this.clipx1) {
            return;
        }
        if (y < this.clipy1 && y + h < this.clipy1) {
            return;
        }
        if (x > this.clipx2 || y > this.clipy2) {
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
        if (x >= this.cbw) {
            x = this.cbw - 1;
        }
        if (y >= this.cbh) {
            y = this.cbh - 1;
        }
        if (x + w >= this.cbw) {
            w = this.cbw - x;
        }
        if (y + h >= this.cbh) {
            h = this.cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this.b[k + i] = (byte)(255 - (0xFF & this.b[k + i]));
                ++i;
            }
            ++j;
            k += this.cbw;
        }
    }

    public void brightenRect(int x, int y, int w, int h) {
        byte bcol = (byte)this.col;
        if (x < this.clipx1 && x + w < this.clipx1) {
            return;
        }
        if (y < this.clipy1 && y + h < this.clipy1) {
            return;
        }
        if (x > this.clipx2 || y > this.clipy2) {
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
        if (x >= this.cbw) {
            x = this.cbw - 1;
        }
        if (y >= this.cbh) {
            y = this.cbh - 1;
        }
        if (x + w >= this.cbw) {
            w = this.cbw - x;
        }
        if (y + h >= this.cbh) {
            h = this.cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this.b[k + i] = (byte)(127 + (0xFF & this.b[k + i]) / 4);
                ++i;
            }
            ++j;
            k += this.cbw;
        }
    }

    public void darkenRect(int x, int y, int w, int h) {
        byte bcol = (byte)this.col;
        if (x < this.clipx1 && x + w < this.clipx1) {
            return;
        }
        if (y < this.clipy1 && y + h < this.clipy1) {
            return;
        }
        if (x > this.clipx2 || y > this.clipy2) {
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
        if (x >= this.cbw) {
            x = this.cbw - 1;
        }
        if (y >= this.cbh) {
            y = this.cbh - 1;
        }
        if (x + w >= this.cbw) {
            w = this.cbw - x;
        }
        if (y + h >= this.cbh) {
            h = this.cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this.b[k + i] = (byte)(190 + (0xFF & this.b[k + i]) / 4);
                ++i;
            }
            ++j;
            k += this.cbw;
        }
    }

    public void blt(img srcim, int sx1, int sy1, int w, int h, int x1, int y1) {
        byte[] src = srcim.bsbyte;
        int sw = srcim.w;
        int sh = srcim.h;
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
        if (x1 > this.cbw || y1 > this.cbh) {
            return;
        }
        if (x2 > this.cbw) {
            w = this.cbw - x1;
        }
        if (y2 > this.cbh) {
            h = this.cbh - y1;
        }
        int sx2 = sx1 + w;
        int sy2 = sy1 + h;
        if (sx2 > sw) {
            w = sw - sx1;
        }
        if (sy2 > sh) {
            h = sh - sy1;
        }
        x2 = x1 + w;
        y2 = y1 + h;
        int j = y1;
        int srcp = sy1 * sw;
        int destp = y1 * this.cbw;
        while (j < y2) {
            System.arraycopy(src, sx1 + srcp, this.b, x1 + destp, w);
            ++j;
            srcp += sw;
            destp += this.cbw;
        }
    }

    public void fadeRect(int x, int y, int w, int h) {
        byte bcol = (byte)this.col;
        if (x < this.clipx1 && x + w < this.clipx1) {
            return;
        }
        if (y < this.clipy1 && y + h < this.clipy1) {
            return;
        }
        if (x > this.clipx2 || y > this.clipy2) {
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
        if (x >= this.cbw) {
            x = this.cbw - 1;
        }
        if (y >= this.cbh) {
            y = this.cbh - 1;
        }
        if (x + w >= this.cbw) {
            w = this.cbw - x;
        }
        if (y + h >= this.cbh) {
            h = this.cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int i = x;
        while (i < x2) {
            this.lbuf[i] = bcol;
            ++i;
        }
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            System.arraycopy(this.lbuf, x, this.b, k, w);
            ++j;
            k += this.cbw;
        }
    }

    public float abltcount(aim a, int atx, int aty, int g) {
        int k = 0;
        int dest = 0;
        int cnt = 0;
        int tot = 0;
        int[][] v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= this.clipy2 || atx >= this.clipx2) {
            return 0.0f;
        }
        if (atx + w < this.clipx1 || aty + h < this.clipy1) {
            return 0.0f;
        }
        int j = 0;
        int bbase = aty * this.cbw;
        while (j < h) {
            int[] p = v[j];
            int lk = p[0];
            if (my >= this.clipy1 && my < this.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != 63) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        int dmx = atx;
                        if (x1 < this.clipx1) {
                            mx += this.clipx1 - x1;
                            x1 = this.clipx1;
                        }
                        if (x2 >= this.clipx2) {
                            lv -= x2 - this.clipx2;
                            x2 = this.clipx2;
                        }
                        int bstart = bbase + x1;
                        int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = this.b[bstart] & 0xFF;
                                if (dest < 250) {
                                    ++cnt;
                                }
                                ++tot;
                                ++bstart;
                            }
                        }
                        catch (Exception exception) {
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
            if (++my == this.cbh) break;
            ++j;
            bbase += this.cbw;
        }
        if (tot == 0) {
            return 0.0f;
        }
        return (float)cnt / (float)tot;
    }

    public void ablt(aim a, int atx, int aty, int g) {
        int k = 0;
        int dest = 0;
        int[][] v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= this.clipy2 || atx >= this.clipx2) {
            return;
        }
        if (atx + w < this.clipx1 || aty + h < this.clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this.cbw;
        while (j < h) {
            int[] p = v[j];
            int lk = p[0];
            if (my >= this.clipy1 && my < this.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != 63) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        int dmx = atx;
                        if (x1 < this.clipx1) {
                            mx += this.clipx1 - x1;
                            x1 = this.clipx1;
                        }
                        if (x2 >= this.clipx2) {
                            lv -= x2 - this.clipx2;
                            x2 = this.clipx2;
                        }
                        int bstart = bbase + x1;
                        int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = this.b[bstart] & 0xFF;
                                this.b[bstart++] = this.alut[tv][g][dest >> 2];
                            }
                        }
                        catch (Exception exception) {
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
            if (++my == this.cbh) break;
            ++j;
            bbase += this.cbw;
        }
    }

    public void ablt2(aim a, int atx, int aty, int blend) {
        int k = 0;
        int dest = 0;
        int src = 0;
        int alpha = 0;
        int[][] v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        blend >>= 2;
        if (aty >= this.clipy2 || atx >= this.clipx2) {
            return;
        }
        if (atx + w < this.clipx1 || aty + h < this.clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this.cbw;
        while (j < h) {
            int[] p = v[j];
            int lk = p[0];
            if (my >= this.clipy1 && my < this.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    int dmx = atx;
                    if (x1 < this.clipx1) {
                        mx += this.clipx1 - x1;
                        x1 = this.clipx1;
                    }
                    if (x2 >= this.clipx2) {
                        lv -= x2 - this.clipx2;
                        x2 = this.clipx2;
                    }
                    int bstart = bbase + x1;
                    int bbend = bbase + x2;
                    try {
                        while (bstart < bbend) {
                            dest = this.b[bstart] & 0xFF;
                            this.b[bstart++] = this.alut[blend][tv][dest >> 2];
                        }
                    }
                    catch (Exception exception) {
                        System.out.println("here " + alpha + "/" + src + " tv g: " + tv);
                        System.out.println("blt atx aty: " + atx + "," + aty);
                        System.out.println("bstart:" + bstart);
                        System.out.println("tv: " + tv);
                        System.out.println("dest: " + (dest >> 2));
                    }
                    ++i;
                }
            }
            if (++my == this.cbh) break;
            ++j;
            bbase += this.cbw;
        }
    }

    public void blt(aim a, int atx, int aty) {
        int k = 0;
        int[][] v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        if (aty >= this.clipy2 || atx >= this.clipx2) {
            return;
        }
        if (atx + w < this.clipx1 || aty + h < this.clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this.cbw;
        while (j < h) {
            int[] p = v[j];
            int lk = p[0];
            if (my >= this.clipy1 && my < this.clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++] << 2;
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    int dmx = atx;
                    if (x1 < this.clipx1) {
                        mx += this.clipx1 - x1;
                        x1 = this.clipx1;
                    }
                    if (x2 >= this.clipx2) {
                        lv -= x2 - this.clipx2;
                        x2 = this.clipx2;
                    }
                    int bstart = bbase + x1;
                    int bbend = bbase + x2;
                    while (bstart < bbend) {
                        this.b[bstart++] = (byte)tv;
                    }
                    ++i;
                }
            }
            if (++my == this.cbh) break;
            ++j;
            bbase += this.cbw;
        }
    }

    public void setDot(int x, int y, int val) {
        if (x < 0 || x > this.cbw || y < 0 || y > this.cbh) {
            return;
        }
        int checkVal = val < 0 ? 0 : (val > 255 ? 255 : val);
        this.b[x + y * this.cbw] = (byte)(0xFF & checkVal);
    }

    void intensifyPixel(int x, int y, float dist) {
        if (x < 0 || x > this.cbw || y < 0 || y > this.cbh) {
            return;
        }
        if (dist < 0.0f) {
            dist = 0.0f - dist;
        }
        if (dist > 1.0f) {
            return;
        }
        int index = y * this.cbw + x;
        int val = (int)((float)(0xFF & this.b[index]) * dist + (float)this.col * (1.0f - dist));
        if (val > 255) {
            val = 255;
        } else if (val < 0) {
            val = 0;
        }
        this.b[index] = (byte)(0xFF & val);
    }

    public void line(int ox1, int oy1, int ox2, int oy2) {
        int incrNE;
        int incrE;
        int d;
        int y2;
        int y1;
        int x2;
        int x1;
        int sdx = 0;
        int sdy = 0;
        int incy = 0;
        int incx = 0;
        boolean backwards = false;
        boolean slopeDown = false;
        if (ox1 == ox2) {
            int y22;
            int y12;
            int x = ox1;
            if (oy1 < oy2) {
                y12 = oy1;
                y22 = oy2;
            } else {
                y12 = oy2;
                y22 = oy1;
            }
            int y = y12;
            while (y <= y22) {
                this.intensifyPixel(x, y, 0.0f);
                ++y;
            }
            return;
        }
        float slope = (float)(oy2 - oy1) / (float)(ox2 - ox1);
        int which = slope >= 0.0f && slope <= 1.0f ? 1 : (slope > 1.0f ? 2 : (slope < -1.0f ? 3 : 4));
        if ((which == 1 || which == 2 || which == 4) && ox1 > ox2 || which == 3 && ox1 < ox2) {
            x1 = ox2;
            x2 = ox1;
            y1 = oy2;
            y2 = oy1;
        } else {
            x1 = ox1;
            y1 = oy1;
            x2 = ox2;
            y2 = oy2;
        }
        int dx = x2 - x1;
        int dy = y2 - y1;
        if (which == 1) {
            sdx = dx;
            d = 2 * dy - dx;
            incy = 1;
            incrE = 2 * dy;
            incrNE = 2 * (dy - dx);
        } else if (which == 2) {
            sdy = dy;
            d = 2 * dx - dy;
            incx = 1;
            incrE = 2 * dx;
            incrNE = 2 * (dx - dy);
        } else if (which == 3) {
            sdy = -dy;
            d = -2 * dx - dy;
            incx = -1;
            incrE = -2 * dx;
            incrNE = -2 * (dx + dy);
        } else {
            sdx = -dx;
            d = -2 * dy - dx;
            incy = -1;
            incrE = -2 * dy;
            incrNE = -2 * (dy + dx);
        }
        if (which == 1 || which == 4) {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdx) * invDenom;
            int x = x1;
            int y = y1;
            if (this.antialias) {
                this.intensifyPixel(x, y, 0.0f);
                this.intensifyPixel(x, y + 1, twoDX);
                this.intensifyPixel(x, y - 1, twoDX);
            } else {
                this.intensifyPixel(x, y, 0.0f);
            }
            while (x < x2) {
                if (d < 0) {
                    twoV = d + dx;
                    d += incrE;
                    ++x;
                } else {
                    twoV = d - dx;
                    d += incrNE;
                    ++x;
                    y += incy;
                }
                float scratch = (float)twoV * invDenom;
                if (this.antialias) {
                    this.intensifyPixel(x, y, scratch);
                    this.intensifyPixel(x, y + 1, twoDX - scratch);
                    this.intensifyPixel(x, y - 1, twoDX + scratch);
                    continue;
                }
                this.intensifyPixel(x, y, 0.0f);
            }
        } else {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdy) * invDenom;
            int x = x1;
            int y = y1;
            if (this.antialias) {
                this.intensifyPixel(x, y, 0.0f);
                this.intensifyPixel(x + 1, y, twoDX);
                this.intensifyPixel(x - 1, y, twoDX);
            } else {
                this.intensifyPixel(x, y, 0.0f);
            }
            while (y < y2) {
                if (d < 0) {
                    twoV = d + dy;
                    d += incrE;
                    ++y;
                } else {
                    twoV = d - dy;
                    d += incrNE;
                    ++y;
                    x += incx;
                }
                float scratch = (float)twoV * invDenom;
                if (this.antialias) {
                    this.intensifyPixel(x, y, scratch);
                    this.intensifyPixel(x + 1, y, twoDX - scratch);
                    this.intensifyPixel(x - 1, y, twoDX + scratch);
                    continue;
                }
                this.intensifyPixel(x, y, 0.0f);
            }
        }
    }
}

