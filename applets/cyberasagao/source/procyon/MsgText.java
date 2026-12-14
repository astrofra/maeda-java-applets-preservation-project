import java.awt.Color;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.Point;

// 
// Decompiled by Procyon v0.6.0
// 

class MsgText
{
    public String str;
    public Point loc;
    public int strokei;
    Font myf;
    
    public MsgText(final String s) {
        this.myf = new Font("System", 0, 12);
        this.str = s;
        this.loc = new Point(32, 32);
    }
    
    public boolean drawAllText(final Graphics g) {
        final Font f = this.myf;
        g.setColor(Color.white);
        g.setFont(f);
        final int x = this.loc.x;
        final int y = this.loc.y;
        int line = 0;
        final int line_sp = 15;
        String s = "";
        final int len = this.str.length();
        ++this.strokei;
        for (int i = 0; i < len; ++i) {
            final char c = this.str.charAt(i);
            if (c == this.strokei) {
                return false;
            }
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            }
            else {
                s += c;
            }
        }
        if (!s.equals("")) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
        return true;
    }
    
    public void draw(final Graphics g) {
        final Font f = this.myf;
        g.setColor(Color.white);
        g.setFont(f);
        final int x = this.loc.x;
        final int y = this.loc.y;
        int line = 0;
        final int line_sp = 15;
        String s = "";
        for (int len = this.str.length(), i = 0; i < len; ++i) {
            final char c = this.str.charAt(i);
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            }
            else {
                s += c;
            }
        }
        if (!s.equals("")) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
    }
}
