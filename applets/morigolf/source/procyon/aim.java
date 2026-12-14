import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.image.PixelGrabber;
import java.awt.image.MemoryImageSource;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

class aim
{
    public int[][] v;
    Image im;
    MemoryImageSource ms;
    public int w;
    public int h;
    static int[] graster;
    
    static {
        aim.graster = null;
    }
    
    public void checkgraster(final int w, final int h) {
        if (aim.graster == null) {
            aim.graster = new int[w * h];
        }
        if (aim.graster.length < w * h) {
            aim.graster = null;
            aim.graster = new int[w * h];
        }
    }
    
    public boolean prepgraster() {
        this.checkgraster(this.w, this.h);
        final int[] pixels = aim.graster;
        final PixelGrabber pg = new PixelGrabber(this.im, 0, 0, this.w, this.h, pixels, 0, this.w);
        try {
            pg.grabPixels();
        }
        catch (final InterruptedException ex) {
            System.err.println("interrupted  waiting  for  pixels!");
            return false;
        }
        if ((pg.status() & 0x80) != 0x0) {
            System.err.println("image  fetch  aborted  or  errored");
            return false;
        }
        return true;
    }
    
    public boolean getfromfile(final String s) {
        final MediaTracker mt = new MediaTracker(IdlePanel3.app);
        mt.addImage(this.im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s), 0);
        try {
            mt.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading " + s);
            return false;
        }
        mt.removeImage(this.im, 0);
        this.w = this.im.getWidth(IdlePanel3.app);
        this.h = this.im.getHeight(IdlePanel3.app);
        return true;
    }
    
    public void draw(final Graphics g, final int x, final int y) {
        int k = 0;
        int my = y;
        for (int j = 0; j < this.h; ++j) {
            final int[] p = this.v[j];
            final int lk = p[0];
            int i = 0;
            k = 1;
            while (i < lk) {
                final int tv = p[k++];
                int mx = p[k++];
                final int lv = p[k++];
                final Color c = new Color(tv, tv, tv);
                g.setColor(c);
                while (mx < lv) {
                    g.drawLine(mx + x, my, mx + y, my);
                    ++mx;
                }
                ++i;
            }
            ++my;
        }
    }
    
    public void dorle() {
        final int[] r = aim.graster;
        this.v = new int[this.h][];
        for (int j = 0; j < this.h; ++j) {
            int tc = 0;
            int tv = r[j * this.w];
            int b = 1;
            int bstart = 0;
            for (int i = 1, k = j * this.w + 1; i < this.w; ++i, ++k) {
                final int a = r[k];
                if (a == tv) {
                    ++b;
                }
                else {
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
            }
            final int[] p = new int[++tc * 3 + 1];
            int pc = 0;
            p[pc++] = tc;
            tc = 0;
            tv = (r[j * this.w] & 0xFF);
            b = 1;
            bstart = 0;
            for (int i = 1, k = j * this.w + 1; i < this.w; ++i, ++k) {
                final int a = r[k] & 0xFF;
                if (a == tv) {
                    ++b;
                }
                else {
                    p[pc++] = tv >> 2;
                    p[pc++] = bstart;
                    p[pc++] = b + bstart;
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
            }
            p[pc++] = tv >> 2;
            p[pc++] = bstart;
            p[pc++] = b + bstart;
            ++tc;
            this.v[j] = p;
        }
    }
    
    public aim(final String file) {
        this.getfromfile(file);
        this.prepgraster();
        this.dorle();
    }
    
    public aim(final int[] dat, final int _w, final int _h) {
        this.w = _w;
        this.h = _h;
        this.checkgraster(this.w, this.h);
        for (int k = 0; k < _w * _h; ++k) {
            aim.graster[k] = dat[k];
        }
        this.dorle();
    }
    
    public float predraw(final pxg px, final int x, final int y) {
        return px.abltcount(this, x, y, px.col);
    }
    
    public void draw(final pxg px, final int x, final int y) {
        px.ablt(this, x, y, px.col);
    }
    
    public void drawblend(final pxg px, final int x, final int y, final int alpha) {
        px.ablt2(this, x, y, alpha);
    }
}
