/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

class SliderBackColor
extends MyControl {
    public SliderBackColor(Orchid ff) {
        super(ff);
        this.curval = ff.bkgndcolorval;
        this.title = "Background:";
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        int left;
        float segs = 10.0f;
        this.bds = new Rectangle(x, y, w, h);
        this.curval = this.f.bkgndcolorval;
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        int i = 0;
        while (i < (int)segs) {
            left = (int)((float)(i * w / 2) / segs);
            float val = (float)i / (segs - 1.0f);
            gr.setColor(new Color(val, val, val));
            gr.fillRect(left + x, y + 8, (int)((float)((i + 1) * w / 2) / segs - (float)left), 8);
            ++i;
        }
        segs = 30.0f;
        i = 0;
        while (i < (int)segs) {
            left = (int)((float)(i * w / 2) / segs);
            gr.setColor(Color.getHSBColor((float)i / segs, 1.0f, 1.0f));
            if (i == (int)segs - 1) {
                gr.fillRect(left + x + w / 2, y + 8, w - left - w / 2, 8);
            } else {
                gr.fillRect(left + x + w / 2, y + 8, (int)((float)((i + 1) * w / 2) / segs - (float)left), 8);
            }
            ++i;
        }
        this.drawthumb(gr, this.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }

    public void dochange(Graphics gr, float val) {
        if (this.curval >= 1.0f) {
            this.curval = 0.999999f;
        }
        this.f.setBkgndColorVal(this.curval);
    }
}

