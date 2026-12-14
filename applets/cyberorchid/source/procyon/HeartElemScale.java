import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class HeartElemScale extends SliderScale
{
    public HeartElemScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.heartelementscale;
        super.title = "Element-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.heartelementscale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.heartelementscale;
        super.Draw(gr, x, y, w, h);
    }
}
