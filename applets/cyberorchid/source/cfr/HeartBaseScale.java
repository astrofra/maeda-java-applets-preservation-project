/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class HeartBaseScale
extends SliderScale {
    public HeartBaseScale(Orchid ff) {
        super(ff);
        this.curval = this.f.heartbasescale;
        this.title = "Base-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.heartbasescale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.heartbasescale;
        super.Draw(gr, x, y, w, h);
    }
}

