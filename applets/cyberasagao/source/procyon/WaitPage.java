import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class WaitPage extends Page
{
    public WaitPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
    }
    
    public void statdraw(final Graphics g) {
    }
    
    public void drawstat(final Event ev, final Graphics g) {
    }
    
    public void redraw(final Graphics g) {
        super.redraw(g);
        super.bds = super.mp.bounds();
        g.setColor(Color.black);
        g.fillRect(0, 0, super.bds.width, super.bds.height);
        g.setColor(Color.white);
        g.drawString(super.mp.ca.str(7), 16, 32);
    }
}
