/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderRotScale
extends SliderScale {
    public SliderRotScale(Orchid ff) {
        super(ff);
        this.curval = this.f.frotscale;
        this.title = "Scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.frotscale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.frotscale;
        super.Draw(gr, x, y, w, h);
    }
}

