import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderBackColor extends MyControl
{
    public SliderBackColor(final Orchid ff) {
        super(ff);
        super.curval = ff.bkgndcolorval;
        super.title = "Background:";
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        float segs = 10.0f;
        super.bds = new Rectangle(x, y, w, h);
        super.curval = super.f.bkgndcolorval;
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * w / 2 / segs);
            final float val = i / (segs - 1.0f);
            gr.setColor(new Color(val, val, val));
            gr.fillRect(left + x, y + 8, (int)((i + 1) * w / 2 / segs - left), 8);
        }
        segs = 30.0f;
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * w / 2 / segs);
            gr.setColor(Color.getHSBColor(i / segs, 1.0f, 1.0f));
            if (i == (int)segs - 1) {
                gr.fillRect(left + x + w / 2, y + 8, w - left - w / 2, 8);
            }
            else {
                gr.fillRect(left + x + w / 2, y + 8, (int)((i + 1) * w / 2 / segs - left), 8);
            }
        }
        this.drawthumb(gr, super.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }
    
    public void dochange(final Graphics gr, final float val) {
        if (super.curval >= 1.0f) {
            super.curval = 0.999999f;
        }
        super.f.setBkgndColorVal(super.curval);
    }
}
