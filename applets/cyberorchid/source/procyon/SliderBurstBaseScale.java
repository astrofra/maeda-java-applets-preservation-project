import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderBurstBaseScale extends SliderScale
{
    public SliderBurstBaseScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.scbasescale;
        super.title = "Min-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.scbasescale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.scbasescale;
        super.Draw(gr, x, y, w, h);
    }
}
