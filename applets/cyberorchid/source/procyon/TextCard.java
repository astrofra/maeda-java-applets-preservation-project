import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Component;
import java.awt.Color;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Random;
import java.awt.TextComponent;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class TextCard extends Panel
{
    public TextComponent message;
    int cbw;
    int cbh;
    int cbl;
    int cbt;
    Orchid f;
    Random ran;
    int nlines;
    
    public TextCard(final Orchid ff) {
        this.message = null;
        this.ran = new Random();
        this.nlines = 1;
        this.f = ff;
        final Rectangle r = this.bounds();
        final GridBagLayout gridbag = new GridBagLayout();
        final GridBagConstraints constraints = new GridBagConstraints();
        this.setLayout(gridbag);
        this.cbw = (int)(r.width * 0.75f);
        this.cbh = (int)(this.cbw / 1.414f);
        this.cbl = (r.width - this.cbw) / 2;
        this.cbt = (r.height - this.cbh) / 2;
        final int n = 24;
        this.cbt = n;
        this.cbl = n;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.fill = 1;
        constraints.insets = new Insets(this.cbl, this.cbt, this.cbl, this.cbt);
        this.setBackground(Color.white);
        gridbag.setConstraints(this.message = this.f.ta, constraints);
        this.add(this.message);
        this.f.ta.selectAll();
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
