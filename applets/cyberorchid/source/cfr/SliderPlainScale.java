/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderPlainScale
extends SliderScale {
    public SliderPlainScale(Orchid ff) {
        super(ff);
        this.curval = this.f.relorchscale;
    }

    public void dochange(Graphics gr, float val) {
        this.f.relorchscale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.relorchscale;
        super.Draw(gr, x, y, w, h);
    }
}

