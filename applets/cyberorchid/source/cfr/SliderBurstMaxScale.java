/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderBurstMaxScale
extends SliderScale {
    public SliderBurstMaxScale(Orchid ff) {
        super(ff);
        this.curval = this.f.scmaxscale;
        this.title = "Max-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.scmaxscale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.scmaxscale;
        super.Draw(gr, x, y, w, h);
    }
}

