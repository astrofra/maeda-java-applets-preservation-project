import java.awt.image.ImageObserver;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.image.MemoryImageSource;
import java.awt.Panel;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

public class pxg
{
    int cbw;
    int cbh;
    int cbt;
    Image im;
    Panel p;
    final int pxg_mode8 = 8;
    final int pxg_mode24 = 24;
    int col;
    MemoryImageSource ms;
    int mode;
    int clipx1;
    int clipy1;
    int clipx2;
    int clipy2;
    
    public pxg(final int w, final int h, final Panel _p) {
        this.mode = 24;
        this.cbw = w;
        this.cbh = h;
        this.cbt = w * h;
        this.p = _p;
        this.setClip(0, 0, w, h);
    }
    
    public void setgray(final int g) {
    }
    
    public void setColor(final Color c) {
        final int r = c.getRed();
        final int g = c.getGreen();
        final int b = c.getBlue();
        this.setrgb(r, g, b);
    }
    
    public void setrgb(final int r, final int g, final int b) {
    }
    
    public void fade2white(final int level) {
    }
    
    public void fade2black(final int level) {
    }
    
    public void drawRect(final int x, final int y, final int w, final int h) {
    }
    
    public void fillRect(final int x, final int y, final int w, final int h) {
    }
    
    public void invertRect(final int x, final int y, final int w, final int h) {
    }
    
    public void brightenRect(final int x, final int y, final int w, final int h) {
    }
    
    public void darkenRect(final int x, final int y, final int w, final int h) {
    }
    
    public void draw(final Graphics g, final int x, final int y) {
        this.ms.newPixels();
        g.drawImage(this.im, x, y, this.p);
    }
    
    public void blt(final img b, final int sx, final int sy, final int w, final int h, final int x, final int y) {
    }
    
    public void blt(final int[] b, final int sx, final int sy, final int w, final int h, final int x, final int y) {
    }
    
    public void blt(final aim a, final int atx, final int aty) {
    }
    
    public void copyfrompxg(final pxg p) {
    }
    
    public void ablt(final aim a, final int atx, final int aty, final int g) {
    }
    
    public void ablt2(final aim a, final int atx, final int aty, final int blend) {
    }
    
    public void setClip(final int x, final int y, final int w, final int h) {
        this.clipx1 = x;
        this.clipx2 = x + w;
        this.clipy1 = y;
        this.clipy2 = y + h;
    }
    
    public void line(final int x1, final int y1, final int x2, final int y2) {
    }
    
    public float abltcount(final aim a, final int atx, final int aty, final int g) {
        return 0.0f;
    }
}
