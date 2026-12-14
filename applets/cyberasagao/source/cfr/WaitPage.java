/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;

class WaitPage
extends Page {
    public WaitPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void statdraw(Graphics g) {
    }

    public void drawstat(Event ev, Graphics g) {
    }

    public void redraw(Graphics g) {
        super.redraw(g);
        this.bds = this.mp.bounds();
        g.setColor(Color.black);
        g.fillRect(0, 0, this.bds.width, this.bds.height);
        g.setColor(Color.white);
        g.drawString(this.mp.ca.str(7), 16, 32);
    }
}
