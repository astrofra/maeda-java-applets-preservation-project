import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderPlainScale extends SliderScale
{
    public SliderPlainScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.relorchscale;
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.relorchscale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.relorchscale;
        super.Draw(gr, x, y, w, h);
    }
}
