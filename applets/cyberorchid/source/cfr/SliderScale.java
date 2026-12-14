/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

class SliderScale
extends MyControl {
    public SliderScale(Orchid ff) {
        super(ff);
        this.curval = 0.0f;
        this.title = "Scale:";
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        float segs = 7.0f;
        this.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.gray);
        gr.fillRect(x, y + 8, w, 8);
        gr.setColor(Color.white);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * w) / segs);
            gr.fillRect(left + x, 8 + (7 - i) + y, (int)((float)((i + 1) * w) / segs - (float)left), 8 - (7 - i));
            ++i;
        }
        this.drawthumb(gr, this.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }
}

