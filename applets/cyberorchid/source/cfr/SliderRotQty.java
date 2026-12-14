/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderRotQty
extends SliderQuantity {
    public SliderRotQty(Orchid ff) {
        super(ff);
        this.curval = this.f.frotcount;
        this.title = "Quantity:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.frotcount = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.frotcount;
        super.Draw(gr, x, y, w, h);
    }
}

