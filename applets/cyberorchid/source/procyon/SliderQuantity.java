import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderQuantity extends MyControl
{
    int[] a0;
    int[] a1;
    int[] a2;
    int[] a3;
    int[] a4;
    
    public void drawnum(final Graphics g, final int n, final int x, final int y) {
        int j = 0;
        final int ind = n * 3;
        if (n > 9) {
            return;
        }
        for (int i = 0; i < 3; ++i) {
            if (this.a0[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
        }
        ++j;
        for (int i = 0; i < 3; ++i) {
            if (this.a1[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
        }
        ++j;
        for (int i = 0; i < 3; ++i) {
            if (this.a2[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
        }
        ++j;
        for (int i = 0; i < 3; ++i) {
            if (this.a3[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
        }
        ++j;
        for (int i = 0; i < 3; ++i) {
            if (this.a4[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
        }
        ++j;
    }
    
    public SliderQuantity(final Orchid ff) {
        super(ff);
        this.a0 = new int[] { 0, 1, 0, 0, 1, 0, 0, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 0 };
        this.a1 = new int[] { 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 0, 1, 1, 0, 1, 1, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0, 1, 1, 0, 1 };
        this.a2 = new int[] { 1, 0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 1 };
        this.a3 = new int[] { 1, 0, 1, 0, 1, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 0, 1, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 0, 1 };
        this.a4 = new int[] { 0, 1, 0, 0, 1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 0, 0, 1, 1, 0, 1, 0, 1, 1, 0, 1, 1, 0 };
        super.curval = 0.0f;
        super.title = "Quantity:";
    }
    
    public void drawthumb(final Graphics gr, float val, final boolean erasep) {
        final int xval = (int)((super.bds.width - 8) * val) + super.bds.x;
        if (erasep) {
            gr.setColor(Color.darkGray);
            gr.fillRect(super.bds.x, super.bds.y, super.bds.width, 8);
        }
        else {
            final int x = super.bds.x;
            final int y = super.bds.y;
            final int w = super.bds.width;
            final int h = super.bds.height;
            final float segs = 9.0f;
            if (val >= 1.0f) {
                val = 0.999f;
            }
            final int j = (int)(val * 9.0f);
            final int seglen = (int)(w / segs);
            for (int i = 0; i < (int)segs; ++i) {
                final int left = (int)(i * w / segs);
                final int segw = (int)((i + 1) * w / segs - left) - 1;
                if (i == j) {
                    gr.setColor(Color.white);
                    if (i == (int)segs - 1) {
                        gr.fillRect(left + x + 1, y + 1, w - left - 2, 6);
                    }
                    else if (i == 0) {
                        gr.fillRect(left + x + 1, y + 1, segw - 1, 6);
                    }
                    else {
                        gr.fillRect(left + x, y + 1, segw, 6);
                    }
                }
            }
        }
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        final float segs = 9.0f;
        super.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.gray);
        gr.fillRect(x, y + 8, w, 8);
        final int seglen = (int)(w / segs);
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * w / segs);
            final float val = i / (segs - 1.0f);
            gr.setColor(Color.black);
            final int segw = (int)((i + 1) * w / segs - left) - 1;
            if (i == (int)segs - 1) {
                gr.fillRect(left + x, y + 8, w - left, 8);
            }
            else {
                gr.fillRect(left + x, y + 8, segw, 8);
            }
            gr.setColor(Color.white);
            this.drawnum(gr, i + 1, left + x + 1 + segw / 2 - 2, 8 + y + 2);
        }
        this.drawthumb(gr, super.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }
}
