/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.image.PixelGrabber;
import java.util.Random;

class aimcluster {
    static int w;
    static int h;
    static int[] graster;
    static Image im;
    static Random ran;

    static {
        graster = null;
        ran = new Random();
    }

    static boolean prepgraster(Image im) {
        if (graster == null) {
            graster = new int[w * h];
        }
        if (graster.length < w * h) {
            graster = null;
            graster = new int[w * h];
        }
        int[] pixels = graster;
        PixelGrabber pg = new PixelGrabber(im, 0, 0, w, h, pixels, 0, w);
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

    static boolean getfromfile(String s) {
        MediaTracker mt = new MediaTracker(IdlePanel3.app);
        im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s);
        mt.addImage(im, 0);
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading " + s);
            return false;
        }
        mt.removeImage(im, 0);
        w = im.getWidth(IdlePanel3.app);
        h = im.getHeight(IdlePanel3.app);
        return true;
    }

    static aim[][] divvyxy(String s, int nx, int ny) {
        aim[][] a = new aim[nx][ny];
        aimcluster.getfromfile(s);
        aimcluster.prepgraster(im);
        int sw = w / nx;
        int sh = h / ny;
        int[] dat = new int[sw * sh];
        int y = 0;
        int mj = 0;
        while (y < h) {
            int x = 0;
            int mi = 0;
            while (x < w) {
                int j = 0;
                while (j < sh) {
                    int i = 0;
                    while (i < sw) {
                        dat[i + j * sw] = 0xFF & graster[(y + j) * w + (x + i)];
                        ++i;
                    }
                    ++j;
                }
                a[mi][mj] = new aim(dat, sw, sh);
                x += sw;
                ++mi;
            }
            y += sh;
            ++mj;
        }
        return a;
    }

    static aim[] divvyx(String s, int nx) {
        aim[] a = new aim[nx];
        int x = 0;
        aimcluster.getfromfile(s);
        aimcluster.prepgraster(im);
        int sw = w / nx;
        int sh = h;
        int[] dat = new int[sw * sh];
        boolean y = false;
        x = 0;
        int mi = 0;
        while (x < w) {
            int j = 0;
            while (j < sh) {
                int i = 0;
                while (i < sw) {
                    dat[i + j * sw] = 0xFF & graster[j * w + (i + x)];
                    ++i;
                }
                ++j;
            }
            a[mi] = new aim(dat, sw, sh);
            x += sw;
            ++mi;
        }
        return a;
    }

    static aim[] divvyy(String s, int ny) {
        aim[] a = new aim[ny];
        boolean x = false;
        aimcluster.getfromfile(s);
        aimcluster.prepgraster(im);
        int sw = w;
        int sh = h / ny;
        int[] dat = new int[sw * sh];
        int y = 0;
        int mj = 0;
        while (y < h) {
            int j = 0;
            while (j < sh) {
                int i = 0;
                while (i < sw) {
                    dat[i + j * sw] = 0xFF & graster[(y + j) * w + i];
                    ++i;
                }
                ++j;
            }
            a[mj] = new aim(dat, sw, sh);
            y += sh;
            ++mj;
        }
        return a;
    }

    aimcluster() {
    }
}

