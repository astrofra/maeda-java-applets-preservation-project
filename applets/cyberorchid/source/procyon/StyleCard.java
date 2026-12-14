import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class StyleCard extends Panel
{
    Orchid ff;
    
    public StyleCard(final Orchid f) {
        this.ff = f;
        final ShowOrc sorc = new ShowOrc(this.ff);
        final GridBagLayout gridbag = new GridBagLayout();
        final GridBagConstraints c = new GridBagConstraints();
        this.setLayout(gridbag);
        final StylePanel style = new StylePanel(this.ff, sorc);
        c.weightx = 0.17000000178813934;
        c.weighty = 1.0;
        c.fill = 1;
        gridbag.setConstraints(style, c);
        this.add(style);
        c.weightx = 1.0 - c.weightx;
        c.weighty = 1.0;
        c.fill = 1;
        gridbag.setConstraints(sorc, c);
        this.add(sorc);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
