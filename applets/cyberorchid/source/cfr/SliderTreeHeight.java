/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderTreeHeight
extends SliderScale {
    public SliderTreeHeight(Orchid ff) {
        super(ff);
        this.curval = this.f.maxorcharry;
        this.title = "Tree H:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.maxorcharry = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.maxorcharry;
        super.Draw(gr, x, y, w, h);
    }
}

