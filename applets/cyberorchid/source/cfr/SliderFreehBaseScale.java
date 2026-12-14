/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderFreehBaseScale
extends SliderScale {
    public SliderFreehBaseScale(Orchid ff) {
        super(ff);
        this.curval = this.f.fhbasescale;
        this.title = "Base-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.fhbasescale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.fhbasescale;
        super.Draw(gr, x, y, w, h);
    }
}

