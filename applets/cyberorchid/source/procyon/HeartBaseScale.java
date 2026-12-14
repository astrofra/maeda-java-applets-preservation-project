import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class HeartBaseScale extends SliderScale
{
    public HeartBaseScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.heartbasescale;
        super.title = "Base-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.heartbasescale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.heartbasescale;
        super.Draw(gr, x, y, w, h);
    }
}
