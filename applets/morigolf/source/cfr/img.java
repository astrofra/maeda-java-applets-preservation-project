/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Panel;
import java.awt.image.MemoryImageSource;
import java.awt.image.PixelGrabber;

public class img {
    public Image im;
    public int w;
    public int h;
    Panel p;
    public int[][] vs;
    static int[] graster = null;
    public int[] bs;
    public byte[] bsbyte;
    int rastertype = 0;
    MemoryImageSource ms;
    Image origim;
    int[] orig;

    public img(Image _im, int _w, int _h, Panel _p) {
        this.im = _im;
        this.w = _w;
        this.h = _h;
        this.p = _p;
    }

    public void draw(Graphics g, int x, int y) {
        g.drawImage(this.im, x, y, this.p);
    }

    public int posbyte(byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    public void implantalpha(byte[] b) {
        int n = this.w * this.h;
        try {
            int i = 0;
            while (i < n) {
                int p = this.posbyte(b[i]);
                this.bs[i] = this.bs[i] & 0xFF000000 | p << 8 | p | p << 16;
                ++i;
            }
            this.ms.newPixels();
            this.im.flush();
            MediaTracker mt = new MediaTracker(IdlePanel3.app);
            mt.addImage(this.im, 0);
            long t = System.currentTimeMillis();
            try {
                mt.waitForID(0);
                long nt = System.currentTimeMillis();
                System.out.println("waited: " + (nt - t));
            }
            catch (InterruptedException interruptedException) {
                System.out.println("problem loading ");
                return;
            }
            mt.removeImage(this.im, 0);
        }
        catch (Exception exception) {
            System.out.println("caught exception");
        }
    }

    public void mkalphaimg() {
        this.alphaizemono(0, 0, 0);
        this.ms.setAnimated(true);
    }

    public void alphaizemono(int r, int g, int b) {
        if (!this.prepgraster()) {
            return;
        }
        boolean index = false;
        int[] dat = new int[this.w * this.h];
        int[] pixels = graster;
        int j = 0;
        while (j < this.h) {
            int i = 0;
            while (i < this.w) {
                int pixel = 255 - pixels[j * this.w + i];
                int alpha = pixel >> 24 & 0xFF;
                dat[i + j * this.w] = (pixel & 0xFF) << 24 | r << 16 | g << 8 | b;
                ++i;
            }
            ++j;
        }
        this.ms = new MemoryImageSource(this.w, this.h, dat, 0, this.w);
        Image nim = this.p.createImage(this.ms);
        this.origim = this.im;
        this.im = nim;
        this.bs = dat;
    }

    public boolean prepgraster() {
        if (graster == null) {
            graster = new int[this.w * this.h];
        }
        if (graster.length < this.w * this.h) {
            graster = null;
            graster = new int[this.w * this.h];
        }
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

    public void setmaxmin(int max, int min) {
        byte[] targ = this.bsbyte;
        if (this.orig == null) {
            this.orig = new int[this.bsbyte.length];
            System.arraycopy(this.bsbyte, 0, this.orig, 0, this.orig.length);
        }
        int i = 0;
        while (i < this.bsbyte.length) {
            ++i;
        }
    }

    public void rasterize(int type) {
        if (!this.prepgraster()) {
            return;
        }
        this.rastertype = type;
        int[] pixels = graster;
        this.vs = null;
        this.bs = null;
        if (type == 0) {
            this.vs = new int[this.w * this.h][3];
        } else if (type == 3) {
            this.bsbyte = new byte[this.w * this.h];
        } else {
            this.bs = new int[this.w * this.h];
        }
        int j = 0;
        while (j < this.h) {
            int i = 0;
            while (i < this.w) {
                int pixel = pixels[j * this.w + i];
                int alpha = pixel >> 24 & 0xFF;
                int red = pixel >> 16 & 0xFF;
                int green = pixel >> 8 & 0xFF;
                int blue = pixel & 0xFF;
                if (type == 0) {
                    this.vs[i + j * this.w][0] = red;
                    this.vs[i + j * this.w][1] = green;
                    this.vs[i + j * this.w][2] = blue;
                } else if (type == 3) {
                    this.bsbyte[i + j * this.w] = (byte)((pixel & 0xFF) / 2 + 127);
                } else {
                    this.bs[i + j * this.w] = type == 1 ? pixel & 0xFF : alpha;
                }
                ++i;
            }
            ++j;
        }
        System.out.println("rasterized " + this.w + "," + this.h);
    }

    public void rasterizergb() {
        this.rasterize(0);
    }

    public void rasterizealpha() {
        this.rasterize(2);
    }

    public void rasterizemono() {
        this.rasterize(1);
    }
}

