/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;

class MsgText {
    public String str;
    public Point loc;
    public int strokei;
    Font myf = new Font("System", 0, 12);

    public MsgText(String s) {
        this.str = s;
        this.loc = new Point(32, 32);
    }

    public boolean drawAllText(Graphics g) {
        Font f = this.myf;
        g.setColor(Color.white);
        g.setFont(f);
        int x = this.loc.x;
        int y = this.loc.y;
        int line = 0;
        int line_sp = 15;
        String s = "";
        int len = this.str.length();
        ++this.strokei;
        int i = 0;
        while (i < len) {
            char c = this.str.charAt(i);
            if (c == this.strokei) {
                return false;
            }
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            } else {
                s = s + c;
            }
            ++i;
        }
        if (!s.equals("")) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
        return true;
    }

    public void draw(Graphics g) {
        Font f = this.myf;
        g.setColor(Color.white);
        g.setFont(f);
        int x = this.loc.x;
        int y = this.loc.y;
        int line = 0;
        int line_sp = 15;
        String s = "";
        int len = this.str.length();
        int i = 0;
        while (i < len) {
            char c = this.str.charAt(i);
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            } else {
                s = s + c;
            }
            ++i;
        }
        if (!s.equals("")) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
    }
}
