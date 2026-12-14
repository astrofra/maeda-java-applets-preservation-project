/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.image.MemoryImageSource;

public class pxg {
    int cbw;
    int cbh;
    int cbt;
    Image im;
    Panel p;
    final int pxg_mode8 = 8;
    final int pxg_mode24 = 24;
    int col;
    MemoryImageSource ms;
    int mode = 24;
    int clipx1;
    int clipy1;
    int clipx2;
    int clipy2;

    public pxg(int w, int h, Panel _p) {
        this.cbw = w;
        this.cbh = h;
        this.cbt = w * h;
        this.p = _p;
        this.setClip(0, 0, w, h);
    }

    public void setgray(int g) {
    }

    public void setColor(Color c) {
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        this.setrgb(r, g, b);
    }

    public void setrgb(int r, int g, int b) {
    }

    public void fade2white(int level) {
    }

    public void fade2black(int level) {
    }

    public void drawRect(int x, int y, int w, int h) {
    }

    public void fillRect(int x, int y, int w, int h) {
    }

    public void invertRect(int x, int y, int w, int h) {
    }

    public void brightenRect(int x, int y, int w, int h) {
    }

    public void darkenRect(int x, int y, int w, int h) {
    }

    public void draw(Graphics g, int x, int y) {
        this.ms.newPixels();
        g.drawImage(this.im, x, y, this.p);
    }

    public void blt(img b, int sx, int sy, int w, int h, int x, int y) {
    }

    public void blt(int[] b, int sx, int sy, int w, int h, int x, int y) {
    }

    public void blt(aim a, int atx, int aty) {
    }

    public void copyfrompxg(pxg p) {
    }

    public void ablt(aim a, int atx, int aty, int g) {
    }

    public void ablt2(aim a, int atx, int aty, int blend) {
    }

    public void setClip(int x, int y, int w, int h) {
        this.clipx1 = x;
        this.clipx2 = x + w;
        this.clipy1 = y;
        this.clipy2 = y + h;
    }

    public void line(int x1, int y1, int x2, int y2) {
    }

    public float abltcount(aim a, int atx, int aty, int g) {
        return 0.0f;
    }
}

