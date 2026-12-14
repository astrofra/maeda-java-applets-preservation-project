import java.awt.Rectangle;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class HelpCard extends Panel
{
    Image helpIm;
    
    public HelpCard(final Image imhlp, final Orchid f) {
        this.helpIm = imhlp;
    }
    
    public void myr(final Graphics g, final int x, final int y, final int w, final int h) {
        final int d = 4;
        for (int n = h / d, i = 0; i < n; ++i) {
            final int v = (int)(i * 255.0f / (n - 1));
            g.setColor(new Color(v, v, v));
            g.fillRect(x, y + i * d, w, d);
        }
    }
    
    public void dostr(final Graphics g, final int x, final int y, final int w, final int h, final String s1, final String s2) {
        final Font f1 = new Font("System", 1, 12);
        final Font f2 = new Font("System", 0, 10);
        g.setFont(f1);
        g.setColor(Color.gray);
        this.myr(g, x, y, w, h);
        g.setColor(Color.lightGray);
        g.drawString(s1, x - 8, 17);
        g.setColor(Color.white);
        g.setFont(f2);
        g.drawString(s2, x - 1 + 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }
    
    public void paint(final Graphics g) {
        final int uw = 71;
        final int w = 3;
        int i = 5;
        final Rectangle r = this.bounds();
        final int uh = r.height / 7;
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color.gray);
        final int y = 0;
        int x = uw / 5 + 4;
        int h = uh * i;
        --i;
        this.dostr(g, x, y, w, h, "Design", "Adjust the shape and color.");
        x += uw;
        h -= uh;
        this.dostr(g, x, y, w, h, "Style", "Choose from 7 algorithmic styles.");
        x += uw;
        h -= uh;
        this.dostr(g, x, y, w, h, "Greeting", "Make a personalized greeting.");
        x += uw;
        h -= uh;
        this.dostr(g, x, y, w, h, "Send", "Send a card on a specified date.");
        g.setFont(new Font("System", 0, 10));
        final String jtm = "Designed by John Maeda";
        g.setColor(Color.gray);
        g.drawString(jtm, r.width - g.getFontMetrics().stringWidth(jtm) - 8, r.height - 8);
    }
}
