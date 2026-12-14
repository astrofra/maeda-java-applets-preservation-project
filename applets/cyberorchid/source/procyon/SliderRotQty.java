import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderRotQty extends SliderQuantity
{
    public SliderRotQty(final Orchid ff) {
        super(ff);
        super.curval = super.f.frotcount;
        super.title = "Quantity:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.frotcount = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.frotcount;
        super.Draw(gr, x, y, w, h);
    }
}
