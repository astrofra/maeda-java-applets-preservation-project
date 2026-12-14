import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderFreehBaseScale extends SliderScale
{
    public SliderFreehBaseScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.fhbasescale;
        super.title = "Base-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.fhbasescale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.fhbasescale;
        super.Draw(gr, x, y, w, h);
    }
}
