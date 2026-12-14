import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class ShowPanel extends Panel
{
    public ShowPanel(final Orchid f, final ShowOrc sorc) {
        this.setLayout(new BorderLayout());
        this.add("South", sorc);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, r.width, r.height);
    }
}
