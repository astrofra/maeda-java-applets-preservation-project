/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderBurstBaseScale
extends SliderScale {
    public SliderBurstBaseScale(Orchid ff) {
        super(ff);
        this.curval = this.f.scbasescale;
        this.title = "Min-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.scbasescale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.scbasescale;
        super.Draw(gr, x, y, w, h);
    }
}

