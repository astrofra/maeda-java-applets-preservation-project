import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class SliderScale extends MyControl
{
    public SliderScale(final Orchid ff) {
        super(ff);
        super.curval = 0.0f;
        super.title = "Scale:";
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        final float segs = 7.0f;
        super.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.gray);
        gr.fillRect(x, y + 8, w, 8);
        gr.setColor(Color.white);
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * w / segs);
            gr.fillRect(left + x, 8 + (7 - i) + y, (int)((i + 1) * w / segs - left), 8 - (7 - i));
        }
        this.drawthumb(gr, super.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }
}
