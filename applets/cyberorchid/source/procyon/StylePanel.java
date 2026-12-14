import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class StylePanel extends Panel
{
    Orchid ff;
    ShowOrc sho;
    boolean initp;
    int imw;
    int imh;
    int marg;
    int cbl;
    int cbt;
    Graphics myg;
    
    public StylePanel(final Orchid f, final ShowOrc sorc) {
        this.initp = false;
        this.imw = 58;
        this.imh = 42;
        this.myg = null;
        this.ff = f;
        this.sho = sorc;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        this.imw = (int)(r.width * 0.8f);
        this.imh = (int)(this.imw / 1.414f);
        final int marg = (r.width - this.imw) / 2;
        this.marg = marg;
        int y;
        final int x = y = marg;
        final int dy = this.imh + y + 1;
        this.cbt = this.marg;
        this.cbl = this.marg;
        g.setColor(Color.gray);
        for (int i = 0; i < this.ff.numVariations(); ++i) {
            g.fillRect(x, y, this.imw - 1, this.imh - 1);
            y += dy;
        }
        y = x;
        for (int i = 0; i < this.ff.numVariations(); ++i) {
            final Graphics gg = g.create();
            gg.clipRect(x, y, this.imw, this.imh);
            this.ff.drawVariation(gg, i + 1, x, y, this.imw, this.imh, 0.1f, true);
            g.setColor(Color.gray);
            g.drawRect(x - 1, y - 1, this.imw + 1, this.imh + 1);
            y += dy;
            this.initp = true;
        }
        this.highlightchoice(g, this.ff.getVariation() - 1, true);
        if (this.myg != null) {
            this.myg.dispose();
            this.myg = g.create();
        }
        else {
            this.myg = g.create();
        }
        g.setColor(Color.gray);
        g.drawLine(r.width - 1, 0, r.width - 1, r.height - 1);
        g.setColor(Color.black);
        g.drawLine(r.width - 1, r.height - 1, r.width - 1, r.height);
    }
    
    public void highlightchoice(final Graphics g, final int sel, final boolean highl) {
        if (highl) {
            g.setColor(Color.white);
        }
        else {
            g.setColor(Color.darkGray);
        }
        g.drawRect(this.cbl - 2, this.cbt + sel * (this.imh + this.marg + 1) - 2, this.imw + 3, this.imh + 3);
    }
    
    public boolean handleEvent(final Event e) {
        switch (e.id) {
            case 501: {
                if (this.sho.displaymessedup()) {
                    this.repaint();
                }
                int which = (e.y - this.cbt) / (this.imh + this.marg);
                if (which >= 0 && which < this.ff.numVariations()) {
                    if (++which != this.ff.getVariation()) {
                        this.highlightchoice(this.myg, this.ff.getVariation() - 1, false);
                    }
                    this.ff.setVariation(which);
                    this.highlightchoice(this.myg, this.ff.getVariation() - 1, true);
                    this.sho.updatesliders();
                    this.sho.reshoworchupdate();
                    break;
                }
                break;
            }
        }
        return true;
    }
}
