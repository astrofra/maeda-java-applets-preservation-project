import java.awt.image.PixelGrabber;
import java.awt.image.ImageProducer;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.image.ImageObserver;
import java.awt.Graphics;
import java.awt.image.MemoryImageSource;
import java.awt.Panel;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class img
{
    public Image im;
    public int w;
    public int h;
    Panel p;
    public int[][] vs;
    static int[] graster;
    public int[] bs;
    public byte[] bsbyte;
    int rastertype;
    MemoryImageSource ms;
    Image origim;
    int[] orig;
    
    static {
        img.graster = null;
    }
    
    public img(final Image _im, final int _w, final int _h, final Panel _p) {
        this.rastertype = 0;
        this.im = _im;
        this.w = _w;
        this.h = _h;
        this.p = _p;
    }
    
    public void draw(final Graphics g, final int x, final int y) {
        g.drawImage(this.im, x, y, this.p);
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public void implantalpha(final byte[] b) {
        final int n = this.w * this.h;
        try {
            for (int i = 0; i < n; ++i) {
                final int p = this.posbyte(b[i]);
                this.bs[i] = ((this.bs[i] & 0xFF000000) | p << 8 | p | p << 16);
            }
            this.ms.newPixels();
            this.im.flush();
            final MediaTracker mt = new MediaTracker(IdlePanel3.app);
            mt.addImage(this.im, 0);
            final long t = System.currentTimeMillis();
            try {
                mt.waitForID(0);
                final long nt = System.currentTimeMillis();
                System.out.println("waited: " + (nt - t));
            }
            catch (final InterruptedException ex) {
                System.out.println("problem loading ");
                return;
            }
            mt.removeImage(this.im, 0);
        }
        catch (final Exception ex2) {
            System.out.println("caught exception");
        }
    }
    
    public void mkalphaimg() {
        this.alphaizemono(0, 0, 0);
        this.ms.setAnimated(true);
    }
    
    public void alphaizemono(final int r, final int g, final int b) {
        if (!this.prepgraster()) {
            return;
        }
        final int index = 0;
        final int[] dat = new int[this.w * this.h];
        final int[] pixels = img.graster;
        for (int j = 0; j < this.h; ++j) {
            for (int i = 0; i < this.w; ++i) {
                final int pixel = 255 - pixels[j * this.w + i];
                final int alpha = pixel >> 24 & 0xFF;
                dat[i + j * this.w] = ((pixel & 0xFF) << 24 | r << 16 | g << 8 | b);
            }
        }
        final Panel p = this.p;
        final MemoryImageSource memoryImageSource = new MemoryImageSource(this.w, this.h, dat, 0, this.w);
        this.ms = memoryImageSource;
        final Image nim = p.createImage(memoryImageSource);
        this.origim = this.im;
        this.im = nim;
        this.bs = dat;
    }
    
    public boolean prepgraster() {
        if (img.graster == null) {
            img.graster = new int[this.w * this.h];
        }
        if (img.graster.length < this.w * this.h) {
            img.graster = null;
            img.graster = new int[this.w * this.h];
        }
        final int[] pixels = img.graster;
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
    
    public void setmaxmin(final int max, final int min) {
        final byte[] targ = this.bsbyte;
        if (this.orig == null) {
            this.orig = new int[this.bsbyte.length];
            System.arraycopy(this.bsbyte, 0, this.orig, 0, this.orig.length);
        }
        for (int i = 0; i < this.bsbyte.length; ++i) {}
    }
    
    public void rasterize(final int type) {
        if (!this.prepgraster()) {
            return;
        }
        this.rastertype = type;
        final int[] pixels = img.graster;
        this.vs = null;
        this.bs = null;
        if (type == 0) {
            this.vs = new int[this.w * this.h][3];
        }
        else if (type == 3) {
            this.bsbyte = new byte[this.w * this.h];
        }
        else {
            this.bs = new int[this.w * this.h];
        }
        for (int j = 0; j < this.h; ++j) {
            for (int i = 0; i < this.w; ++i) {
                final int pixel = pixels[j * this.w + i];
                final int alpha = pixel >> 24 & 0xFF;
                final int red = pixel >> 16 & 0xFF;
                final int green = pixel >> 8 & 0xFF;
                final int blue = pixel & 0xFF;
                if (type == 0) {
                    this.vs[i + j * this.w][0] = red;
                    this.vs[i + j * this.w][1] = green;
                    this.vs[i + j * this.w][2] = blue;
                }
                else if (type == 3) {
                    this.bsbyte[i + j * this.w] = (byte)((pixel & 0xFF) / 2 + 127);
                }
                else if (type == 1) {
                    this.bs[i + j * this.w] = (pixel & 0xFF);
                }
                else {
                    this.bs[i + j * this.w] = alpha;
                }
            }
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
