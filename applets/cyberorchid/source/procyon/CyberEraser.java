import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class CyberEraser extends MyControl
{
    public CyberEraser(final Orchid ff) {
        super(ff);
        super.curval = 0.0f;
        super.title = "Erase All";
    }
    
    public void DrawLabel(final Graphics gr, final int x, final int y, final int w, final int h) {
        final Font f = new Font("System", 0, 9);
        gr.setColor(Color.white);
        gr.setFont(f);
        gr.drawString(super.title, x + w / 2 - gr.getFontMetrics().stringWidth(super.title) / 2, y + h - 5);
    }
    
    public void Draw(final Graphics gr, final int x, final int y, final int w, final int h) {
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, h);
        super.bds = new Rectangle(x, y, w, h);
        this.DrawLabel(gr, x, y, w, h);
    }
    
    public boolean MouseDown(final Graphics gr, final int x, final int y) {
        gr.setColor(Color.lightGray);
        gr.fillRect(super.bds.x, super.bds.y, super.bds.width, super.bds.height);
        this.DrawLabel(gr, super.bds.x, super.bds.y, super.bds.width, super.bds.height);
        return false;
    }
    
    public boolean MouseUp(final Graphics gr, final int x, final int y) {
        gr.setColor(Color.darkGray);
        gr.fillRect(super.bds.x, super.bds.y, super.bds.width, super.bds.height);
        this.DrawLabel(gr, super.bds.x, super.bds.y, super.bds.width, super.bds.height);
        if (super.f.fhcount != 0) {
            super.f.fhcount = 0;
            return true;
        }
        return false;
    }
    
    public boolean MouseMoved(final Graphics gr, final int x, final int y) {
        return false;
    }
}
