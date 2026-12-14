/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class HeartElemScale
extends SliderScale {
    public HeartElemScale(Orchid ff) {
        super(ff);
        this.curval = this.f.heartelementscale;
        this.title = "Element-scale:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.heartelementscale = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.heartelementscale;
        super.Draw(gr, x, y, w, h);
    }
}

