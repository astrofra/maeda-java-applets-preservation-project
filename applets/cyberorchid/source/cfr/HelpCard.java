/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.Rectangle;

class HelpCard
extends Panel {
    Image helpIm;

    public HelpCard(Image imhlp, Orchid f) {
        this.helpIm = imhlp;
    }

    public void myr(Graphics g, int x, int y, int w, int h) {
        int d = 4;
        int n = h / d;
        int i = 0;
        while (i < n) {
            int v = (int)((float)i * 255.0f / (float)(n - 1));
            g.setColor(new Color(v, v, v));
            g.fillRect(x, y + i * d, w, d);
            ++i;
        }
    }

    public void dostr(Graphics g, int x, int y, int w, int h, String s1, String s2) {
        Font f1 = new Font("System", 1, 12);
        Font f2 = new Font("System", 0, 10);
        g.setFont(f1);
        g.setColor(Color.gray);
        this.myr(g, x, y, w, h);
        g.setColor(Color.lightGray);
        g.drawString(s1, x - 8, 17);
        g.setColor(Color.white);
        g.setFont(f2);
        g.drawString(s2, x - 1 + 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }

    public void paint(Graphics g) {
        int uw = 71;
        int w = 3;
        int i = 5;
        Rectangle r = this.bounds();
        int uh = r.height / 7;
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color.gray);
        int y = 0;
        int x = uw / 5 + 4;
        int h = uh * i;
        --i;
        this.dostr(g, x, y, w, h, "Design", "Adjust the shape and color.");
        this.dostr(g, x += uw, y, w, h -= uh, "Style", "Choose from 7 algorithmic styles.");
        this.dostr(g, x += uw, y, w, h -= uh, "Greeting", "Make a personalized greeting.");
        this.dostr(g, x += uw, y, w, h -= uh, "Send", "Send a card on a specified date.");
        g.setFont(new Font("System", 0, 10));
        String jtm = "Designed by John Maeda";
        g.setColor(Color.gray);
        g.drawString(jtm, r.width - g.getFontMetrics().stringWidth(jtm) - 8, r.height - 8);
    }
}

