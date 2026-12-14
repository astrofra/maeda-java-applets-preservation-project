import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderArrxQty extends SliderQuantity
{
    public SliderArrxQty(final Orchid ff) {
        super(ff);
        super.curval = super.f.maxorcharrx;
        super.title = "X-qty:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.maxorcharrx = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.maxorcharrx;
        super.Draw(gr, x, y, w, h);
    }
}
