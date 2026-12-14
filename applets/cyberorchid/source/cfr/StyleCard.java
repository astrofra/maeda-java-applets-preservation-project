/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Panel;
import java.awt.Rectangle;

class StyleCard
extends Panel {
    Orchid ff;

    public StyleCard(Orchid f) {
        this.ff = f;
        ShowOrc sorc = new ShowOrc(this.ff);
        GridBagLayout gridbag = new GridBagLayout();
        GridBagConstraints c = new GridBagConstraints();
        this.setLayout(gridbag);
        StylePanel style = new StylePanel(this.ff, sorc);
        c.weightx = 0.17f;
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

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}

