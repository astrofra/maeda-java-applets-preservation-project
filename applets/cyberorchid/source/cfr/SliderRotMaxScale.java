/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderRotMaxScale
extends SliderScale {
    public SliderRotMaxScale(Orchid ff) {
        super(ff);
        this.curval = this.f.rotmaxscale;
        this.title = "Max-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.rotmaxscale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.rotmaxscale;
        super.Draw(gr, x, y, w, h);
    }
}

