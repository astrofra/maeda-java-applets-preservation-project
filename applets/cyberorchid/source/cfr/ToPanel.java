/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Rectangle;
import java.awt.TextField;

class ToPanel
extends Panel {
    Orchid ff;

    public Dimension preferredSize() {
        return new Dimension(410, 25);
    }

    public Dimension minimumSize() {
        return new Dimension(410, 25);
    }

    public ToPanel(Orchid f) {
        this.ff = f;
        Label l1 = new Label("E-mail to:");
        l1.setBackground(Color.lightGray);
        this.add(l1);
        this.add(this.ff.to);
        TextField f1 = this.ff.to;
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}

