import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderPhantom extends MyControl
{
    public SliderPhantom(final Orchid ff) {
        super(ff);
        super.curval = 0.0f;
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        final float segs = 10.0f;
        super.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.lightGray);
        gr.fillRect(x, y + 8, w, 8);
        this.drawthumb(gr, super.curval, false);
    }
}
