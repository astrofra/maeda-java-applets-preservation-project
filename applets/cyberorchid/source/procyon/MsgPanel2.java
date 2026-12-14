import java.awt.Rectangle;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class MsgPanel2 extends Panel
{
    public String s;
    Orchid ff;
    
    public MsgPanel2(final Orchid f) {
        this.s = "";
        this.ff = f;
    }
    
    public Dimension preferredSize() {
        return new Dimension(410, 30);
    }
    
    public Dimension minimumSize() {
        return new Dimension(410, 30);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        this.s = this.ff.sendResultString;
        if (this.ff.sendResult) {
            g.setColor(Color.black);
        }
        else {
            g.setColor(Color.red);
        }
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.white);
        g.setFont(new Font("System", 0, 12));
        g.drawString(this.s, (r.width - g.getFontMetrics().stringWidth(this.s)) / 2, r.height / 2);
    }
}
