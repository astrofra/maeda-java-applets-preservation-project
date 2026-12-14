import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderBurstMaxScale extends SliderScale
{
    public SliderBurstMaxScale(final Orchid ff) {
        super(ff);
        super.curval = super.f.scmaxscale;
        super.title = "Max-scale:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.scmaxscale = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.scmaxscale;
        super.Draw(gr, x, y, w, h);
    }
}
