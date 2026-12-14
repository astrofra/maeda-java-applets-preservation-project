import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderTreeHeight extends SliderScale
{
    public SliderTreeHeight(final Orchid ff) {
        super(ff);
        super.curval = super.f.maxorcharry;
        super.title = "Tree H:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.maxorcharry = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.maxorcharry;
        super.Draw(gr, x, y, w, h);
    }
}
