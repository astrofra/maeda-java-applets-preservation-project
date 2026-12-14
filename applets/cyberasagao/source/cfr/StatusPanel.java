/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

public class StatusPanel
extends Panel {
    Color c;
    Font butf = new Font("System", 0, 12);
    public MainPanel mp;
    public int divx;
    public int divw;

    public StatusPanel(Color a) {
        this.c = a;
    }

    public boolean handleEvent(Event e) {
        this.mp.curp.myHandleEvent(e);
        return super.handleEvent(e);
    }

    public Dimension preferredSize() {
        return new Dimension(284, 24);
    }

    public Dimension minimumSize() {
        return new Dimension(284, 24);
    }

    public void paint(Graphics g) {
        this.redraw(g);
    }

    public void redraw(Graphics g) {
        Rectangle r = this.bounds();
        this.divx = r.width * 2 / 3;
        g.setFont(this.butf);
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, this.divx, r.height);
        g.setColor(Color.white);
        this.divw = r.width - this.divx - 1;
        g.fillRect(this.divx, 0, this.divw, r.height);
        g.setColor(Color.black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color.orange);
        g.drawString(this.mp.curp.doc, 8, 17);
        this.mp.curp.statdraw(g);
    }

    public boolean keyDown(Event ev, int key) {
        if (key == 8) {
            this.mp.curp.deleteinfo();
        }
        return true;
    }
}
