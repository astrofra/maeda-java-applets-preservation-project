/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderTreeWidth
extends SliderScale {
    public SliderTreeWidth(Orchid ff) {
        super(ff);
        this.curval = this.f.fhtreescale;
        this.title = "Tree W:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.fhtreescale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.fhtreescale;
        super.Draw(gr, x, y, w, h);
    }
}

