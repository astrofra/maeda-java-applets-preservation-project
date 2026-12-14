import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderRotBaseScale extends SliderScale
{
    public SliderRotBaseScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.rotbasescale;
        super.title = "Min-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.rotbasescale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.rotbasescale;
        super.Draw(gr, x, y, w, h);
    }
}
