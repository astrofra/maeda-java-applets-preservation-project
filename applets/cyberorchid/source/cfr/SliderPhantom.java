/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

class SliderPhantom
extends MyControl {
    public SliderPhantom(Orchid ff) {
        super(ff);
        this.curval = 0.0f;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        float segs = 10.0f;
        this.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.lightGray);
        gr.fillRect(x, y + 8, w, 8);
        this.drawthumb(gr, this.curval, false);
    }
}

