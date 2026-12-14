import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderArryQty extends SliderQuantity
{
    public SliderArryQty(final Orchid ff) {
        super(ff);
        super.curval = super.f.maxorcharry;
        super.title = "Y-qty:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.maxorcharry = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.maxorcharry;
        super.Draw(gr, x, y, w, h);
    }
}
