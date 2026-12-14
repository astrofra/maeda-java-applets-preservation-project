import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.image.PixelGrabber;
import java.util.Random;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

class aimcluster
{
    static int w;
    static int h;
    static int[] graster;
    static Image im;
    static Random ran;
    
    static {
        aimcluster.graster = null;
        aimcluster.ran = new Random();
    }
    
    static boolean prepgraster(final Image im) {
        if (aimcluster.graster == null) {
            aimcluster.graster = new int[aimcluster.w * aimcluster.h];
        }
        if (aimcluster.graster.length < aimcluster.w * aimcluster.h) {
            aimcluster.graster = null;
            aimcluster.graster = new int[aimcluster.w * aimcluster.h];
        }
        final int[] pixels = aimcluster.graster;
        final PixelGrabber pg = new PixelGrabber(im, 0, 0, aimcluster.w, aimcluster.h, pixels, 0, aimcluster.w);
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
    
    static boolean getfromfile(final String s) {
        final MediaTracker mt = new MediaTracker(IdlePanel3.app);
        mt.addImage(aimcluster.im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s), 0);
        try {
            mt.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading " + s);
            return false;
        }
        mt.removeImage(aimcluster.im, 0);
        aimcluster.w = aimcluster.im.getWidth(IdlePanel3.app);
        aimcluster.h = aimcluster.im.getHeight(IdlePanel3.app);
        return true;
    }
    
    static aim[][] divvyxy(final String s, final int nx, final int ny) {
        final aim[][] a = new aim[nx][ny];
        getfromfile(s);
        prepgraster(aimcluster.im);
        final int sw = aimcluster.w / nx;
        final int sh = aimcluster.h / ny;
        final int[] dat = new int[sw * sh];
        for (int y = 0, mj = 0; y < aimcluster.h; y += sh, ++mj) {
            for (int x = 0, mi = 0; x < aimcluster.w; x += sw, ++mi) {
                for (int j = 0; j < sh; ++j) {
                    for (int i = 0; i < sw; ++i) {
                        dat[i + j * sw] = (0xFF & aimcluster.graster[(y + j) * aimcluster.w + (x + i)]);
                    }
                }
                a[mi][mj] = new aim(dat, sw, sh);
            }
        }
        return a;
    }
    
    static aim[] divvyx(final String s, final int nx) {
        final aim[] a = new aim[nx];
        int x = 0;
        getfromfile(s);
        prepgraster(aimcluster.im);
        final int sw = aimcluster.w / nx;
        final int sh = aimcluster.h;
        final int[] dat = new int[sw * sh];
        final int y = 0;
        x = 0;
        for (int mi = 0; x < aimcluster.w; x += sw, ++mi) {
            for (int j = 0; j < sh; ++j) {
                for (int i = 0; i < sw; ++i) {
                    dat[i + j * sw] = (0xFF & aimcluster.graster[j * aimcluster.w + (i + x)]);
                }
            }
            a[mi] = new aim(dat, sw, sh);
        }
        return a;
    }
    
    static aim[] divvyy(final String s, final int ny) {
        final aim[] a = new aim[ny];
        final int x = 0;
        getfromfile(s);
        prepgraster(aimcluster.im);
        final int sw = aimcluster.w;
        final int sh = aimcluster.h / ny;
        final int[] dat = new int[sw * sh];
        for (int y = 0, mj = 0; y < aimcluster.h; y += sh, ++mj) {
            for (int j = 0; j < sh; ++j) {
                for (int i = 0; i < sw; ++i) {
                    dat[i + j * sw] = (0xFF & aimcluster.graster[(y + j) * aimcluster.w + i]);
                }
            }
            a[mj] = new aim(dat, sw, sh);
        }
        return a;
    }
}
