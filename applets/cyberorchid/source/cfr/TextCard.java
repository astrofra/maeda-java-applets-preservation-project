/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Panel;
import java.awt.Rectangle;
import java.awt.TextComponent;
import java.util.Random;

class TextCard
extends Panel {
    public TextComponent message = null;
    int cbw;
    int cbh;
    int cbl;
    int cbt;
    Orchid f;
    Random ran = new Random();
    int nlines = 1;

    public TextCard(Orchid ff) {
        this.f = ff;
        Rectangle r = this.bounds();
        GridBagLayout gridbag = new GridBagLayout();
        GridBagConstraints constraints = new GridBagConstraints();
        this.setLayout(gridbag);
        this.cbw = (int)((float)r.width * 0.75f);
        this.cbh = (int)((float)this.cbw / 1.414f);
        this.cbl = (r.width - this.cbw) / 2;
        this.cbt = (r.height - this.cbh) / 2;
        this.cbt = 24;
        this.cbl = 24;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.fill = 1;
        constraints.insets = new Insets(this.cbl, this.cbt, this.cbl, this.cbt);
        this.setBackground(Color.white);
        this.message = this.f.ta;
        gridbag.setConstraints(this.message, constraints);
        this.add(this.message);
        this.f.ta.selectAll();
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}

