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

class DesignCard extends Panel
{
    Orchid flower;
    OrPanel orpanel;
    
    public DesignCard(final Orchid f) {
        this.flower = f;
        this.setLayout(new BorderLayout());
        this.add("Center", this.orpanel = new OrPanel(f));
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }
}
