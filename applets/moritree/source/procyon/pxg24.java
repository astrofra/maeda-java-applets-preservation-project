import java.awt.image.ImageProducer;
import java.awt.image.ColorModel;
import java.awt.image.MemoryImageSource;
import java.awt.Panel;
import java.awt.image.DirectColorModel;

// 
// Decompiled by Procyon v0.6.0
// 

class pxg24 extends pxg
{
    DirectColorModel dm;
    int[] v;
    int[] lbuf;
    int col;
    
    public pxg24(final int w, final int h, final Panel p) {
        super(w, h, p);
        this.dm = new DirectColorModel(24, 16711680, 65280, 255);
        this.v = new int[super.cbt];
        for (int i = 0; i < super.cbt; ++i) {
            this.v[i] = -16777216;
        }
        (super.ms = new MemoryImageSource(super.cbw, super.cbh, this.dm, this.v, 0, super.cbw)).setAnimated(true);
        this.lbuf = new int[super.cbw];
        super.im = p.createImage(super.ms);
        super.mode = 24;
        System.out.println("--> using pxg24");
    }
    
    public void setrgb(final int r, final int g, final int b) {
        this.col = (r << 16 | g << 8 | b);
    }
    
    public void fillRect(int x, int y, int w, int h) {
        if (x < 0) {
            x = 0;
        }
        if (y < 0) {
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
            this.lbuf[i] = this.col;
        }
        for (int j = y, k = y * super.cbw + x; j < y2; ++j, k += super.cbw) {
            System.arraycopy(this.lbuf, x, this.v, k, w);
        }
    }
}
