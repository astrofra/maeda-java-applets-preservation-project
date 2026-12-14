import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderRotOrient extends SliderScale
{
    public SliderRotOrient(final Orchid ff) {
        super(ff);
        super.curval = super.f.frotorient;
        super.title = "Orientation:";
    }
    
    public void dochange(final Graphics gr, final float val) {
        super.f.frotorient = val;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        super.curval = super.f.frotorient;
        super.Draw(gr, x, y, w, h);
    }
}
