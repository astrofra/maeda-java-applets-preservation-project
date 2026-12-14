/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderRotBaseScale
extends SliderScale {
    public SliderRotBaseScale(Orchid ff) {
        super(ff);
        this.curval = this.f.rotbasescale;
        this.title = "Min-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.rotbasescale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.rotbasescale;
        super.Draw(gr, x, y, w, h);
    }
}

