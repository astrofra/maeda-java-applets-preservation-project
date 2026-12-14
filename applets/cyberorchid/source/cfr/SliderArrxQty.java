/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderArrxQty
extends SliderQuantity {
    public SliderArrxQty(Orchid ff) {
        super(ff);
        this.curval = this.f.maxorcharrx;
        this.title = "X-qty:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.maxorcharrx = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.maxorcharrx;
        super.Draw(gr, x, y, w, h);
    }
}

