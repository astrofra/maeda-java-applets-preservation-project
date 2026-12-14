/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderCloudQty
extends SliderScale {
    public SliderCloudQty(Orchid ff) {
        super(ff);
        this.curval = this.f.maxorchcloud;
        this.title = "Amount:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.generateCLOUD(val);
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.maxorchcloud;
        super.Draw(gr, x, y, w, h);
    }
}

