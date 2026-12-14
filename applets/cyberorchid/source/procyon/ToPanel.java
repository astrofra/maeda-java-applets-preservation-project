import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.TextField;
import java.awt.Component;
import java.awt.Color;
import java.awt.Label;
import java.awt.Dimension;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class ToPanel extends Panel
{
    Orchid ff;
    
    public Dimension preferredSize() {
        return new Dimension(410, 25);
    }
    
    public Dimension minimumSize() {
        return new Dimension(410, 25);
    }
    
    public ToPanel(final Orchid f) {
        this.ff = f;
        final Label l1 = new Label("E-mail to:");
        l1.setBackground(Color.lightGray);
        this.add(l1);
        this.add(this.ff.to);
        final TextField f2 = this.ff.to;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
