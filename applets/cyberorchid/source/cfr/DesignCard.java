/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class DesignCard
extends Panel {
    Orchid flower;
    OrPanel orpanel;

    public DesignCard(Orchid f) {
        this.flower = f;
        this.setLayout(new BorderLayout());
        this.orpanel = new OrPanel(f);
        this.add("Center", this.orpanel);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }
}

