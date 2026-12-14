/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Panel;
import java.awt.image.ColorModel;
import java.awt.image.DirectColorModel;
import java.awt.image.MemoryImageSource;

class pxg24
extends pxg {
    DirectColorModel dm = new DirectColorModel(24, 0xFF0000, 65280, 255);
    int[] v = new int[this.cbt];
    int[] lbuf;
    int col;

    public pxg24(int w, int h, Panel p) {
        super(w, h, p);
        int i = 0;
        while (i < this.cbt) {
            this.v[i] = -16777216;
            ++i;
        }
        this.ms = new MemoryImageSource(this.cbw, this.cbh, (ColorModel)this.dm, this.v, 0, this.cbw);
        this.ms.setAnimated(true);
        this.lbuf = new int[this.cbw];
        this.im = p.createImage(this.ms);
        this.mode = 24;
        System.out.println("--> using pxg24");
    }

    public void setrgb(int r, int g, int b) {
        this.col = r << 16 | g << 8 | b;
    }

    public void fillRect(int x, int y, int w, int h) {
        if (x < 0) {
            x = 0;
        }
        if (y < 0) {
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
            this.lbuf[i] = this.col;
            ++i;
        }
        int j = y;
        int k = y * this.cbw + x;
        while (j < y2) {
            System.arraycopy(this.lbuf, x, this.v, k, w);
            ++j;
            k += this.cbw;
        }
    }
}

