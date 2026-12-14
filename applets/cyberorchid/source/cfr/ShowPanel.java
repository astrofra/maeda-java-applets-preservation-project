/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class ShowPanel
extends Panel {
    public ShowPanel(Orchid f, ShowOrc sorc) {
        this.setLayout(new BorderLayout());
        this.add("South", sorc);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, r.width, r.height);
    }
}

