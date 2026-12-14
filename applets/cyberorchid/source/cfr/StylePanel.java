/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class StylePanel
extends Panel {
    Orchid ff;
    ShowOrc sho;
    boolean initp = false;
    int imw = 58;
    int imh = 42;
    int marg;
    int cbl;
    int cbt;
    Graphics myg = null;

    public StylePanel(Orchid f, ShowOrc sorc) {
        this.ff = f;
        this.sho = sorc;
    }

    public void paint(Graphics g) {
        int x;
        Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        this.imw = (int)((float)r.width * 0.8f);
        this.imh = (int)((float)this.imw / 1.414f);
        int y = x = (this.marg = (r.width - this.imw) / 2);
        int dy = this.imh + y + 1;
        this.cbt = this.marg;
        this.cbl = this.marg;
        g.setColor(Color.gray);
        int i = 0;
        while (i < this.ff.numVariations()) {
            g.fillRect(x, y, this.imw - 1, this.imh - 1);
            y += dy;
            ++i;
        }
        y = x;
        i = 0;
        while (i < this.ff.numVariations()) {
            Graphics gg = g.create();
            gg.clipRect(x, y, this.imw, this.imh);
            this.ff.drawVariation(gg, i + 1, x, y, this.imw, this.imh, 0.1f, true);
            g.setColor(Color.gray);
            g.drawRect(x - 1, y - 1, this.imw + 1, this.imh + 1);
            y += dy;
            this.initp = true;
            ++i;
        }
        this.highlightchoice(g, this.ff.getVariation() - 1, true);
        if (this.myg != null) {
            this.myg.dispose();
            this.myg = g.create();
        } else {
            this.myg = g.create();
        }
        g.setColor(Color.gray);
        g.drawLine(r.width - 1, 0, r.width - 1, r.height - 1);
        g.setColor(Color.black);
        g.drawLine(r.width - 1, r.height - 1, r.width - 1, r.height);
    }

    public void highlightchoice(Graphics g, int sel, boolean highl) {
        if (highl) {
            g.setColor(Color.white);
        } else {
            g.setColor(Color.darkGray);
        }
        g.drawRect(this.cbl - 2, this.cbt + sel * (this.imh + this.marg + 1) - 2, this.imw + 3, this.imh + 3);
    }

    public boolean handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                int which;
                if (this.sho.displaymessedup()) {
                    this.repaint();
                }
                if ((which = (e.y - this.cbt) / (this.imh + this.marg)) < 0 || which >= this.ff.numVariations()) break;
                if (++which != this.ff.getVariation()) {
                    this.highlightchoice(this.myg, this.ff.getVariation() - 1, false);
                }
                this.ff.setVariation(which);
                this.highlightchoice(this.myg, this.ff.getVariation() - 1, true);
                this.sho.updatesliders();
                this.sho.reshoworchupdate();
                break;
            }
        }
        return true;
    }
}

