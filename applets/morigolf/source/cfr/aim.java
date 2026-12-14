/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.image.MemoryImageSource;
import java.awt.image.PixelGrabber;

class aim {
    public int[][] v;
    Image im;
    MemoryImageSource ms;
    public int w;
    public int h;
    static int[] graster = null;

    public void checkgraster(int w, int h) {
        if (graster == null) {
            graster = new int[w * h];
        }
        if (graster.length < w * h) {
            graster = null;
            graster = new int[w * h];
        }
    }

    public boolean prepgraster() {
        this.checkgraster(this.w, this.h);
        int[] pixels = graster;
        PixelGrabber pg = new PixelGrabber(this.im, 0, 0, this.w, this.h, pixels, 0, this.w);
        try {
            pg.grabPixels();
        }
        catch (InterruptedException interruptedException) {
            System.err.println("interrupted  waiting  for  pixels!");
            return false;
        }
        if ((pg.status() & 0x80) != 0) {
            System.err.println("image  fetch  aborted  or  errored");
            return false;
        }
        return true;
    }

    public boolean getfromfile(String s) {
        MediaTracker mt = new MediaTracker(IdlePanel3.app);
        this.im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s);
        mt.addImage(this.im, 0);
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading " + s);
            return false;
        }
        mt.removeImage(this.im, 0);
        this.w = this.im.getWidth(IdlePanel3.app);
        this.h = this.im.getHeight(IdlePanel3.app);
        return true;
    }

    public void draw(Graphics g, int x, int y) {
        int k = 0;
        int my = y;
        int j = 0;
        while (j < this.h) {
            int[] p = this.v[j];
            int lk = p[0];
            int i = 0;
            k = 1;
            while (i < lk) {
                int tv = p[k++];
                int mx = p[k++];
                int lv = p[k++];
                Color c = new Color(tv, tv, tv);
                g.setColor(c);
                while (mx < lv) {
                    g.drawLine(mx + x, my, mx + y, my);
                    ++mx;
                }
                ++i;
            }
            ++my;
            ++j;
        }
    }

    public void dorle() {
        int[] r = graster;
        this.v = new int[this.h][];
        int j = 0;
        while (j < this.h) {
            int a;
            int tc = 0;
            int tv = r[j * this.w];
            int b = 1;
            int bstart = 0;
            int i = 1;
            int k = j * this.w + 1;
            while (i < this.w) {
                a = r[k];
                if (a == tv) {
                    ++b;
                } else {
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
                ++i;
                ++k;
            }
            int[] p = new int[++tc * 3 + 1];
            int pc = 0;
            p[pc++] = tc;
            tc = 0;
            tv = r[j * this.w] & 0xFF;
            b = 1;
            bstart = 0;
            i = 1;
            k = j * this.w + 1;
            while (i < this.w) {
                a = r[k] & 0xFF;
                if (a == tv) {
                    ++b;
                } else {
                    p[pc++] = tv >> 2;
                    p[pc++] = bstart;
                    p[pc++] = b + bstart;
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
                ++i;
                ++k;
            }
            p[pc++] = tv >> 2;
            p[pc++] = bstart;
            p[pc++] = b + bstart;
            ++tc;
            this.v[j] = p;
            ++j;
        }
    }

    public aim(String file) {
        this.getfromfile(file);
        this.prepgraster();
        this.dorle();
    }

    public aim(int[] dat, int _w, int _h) {
        this.w = _w;
        this.h = _h;
        this.checkgraster(this.w, this.h);
        int k = 0;
        while (k < _w * _h) {
            aim.graster[k] = dat[k];
            ++k;
        }
        this.dorle();
    }

    public float predraw(pxg px, int x, int y) {
        return px.abltcount(this, x, y, px.col);
    }

    public void draw(pxg px, int x, int y) {
        px.ablt(this, x, y, px.col);
    }

    public void drawblend(pxg px, int x, int y, int alpha) {
        px.ablt2(this, x, y, alpha);
    }
}

