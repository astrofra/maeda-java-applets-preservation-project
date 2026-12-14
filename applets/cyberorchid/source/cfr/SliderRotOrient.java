/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class SliderRotOrient
extends SliderScale {
    public SliderRotOrient(Orchid ff) {
        super(ff);
        this.curval = this.f.frotorient;
        this.title = "Orientation:";
    }

    public void dochange(Graphics gr, float val) {
        this.f.frotorient = val;
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        this.curval = this.f.frotorient;
        super.Draw(gr, x, y, w, h);
    }
}

