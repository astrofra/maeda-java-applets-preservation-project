import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Event;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class submitPanel extends Panel
{
    CalendarPart cal;
    
    public submitPanel() {
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        this.cal.mymouse(x, y, true, this.getGraphics());
        return true;
    }
    
    public boolean mouseUp(final Event ev, final int x, final int y) {
        this.cal.mymouse(x, y, false, this.getGraphics());
        return true;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (r.width > 0) {
            (this.cal = new CalendarPart(0, 0, r.width, r.height)).paint(g);
        }
    }
}
