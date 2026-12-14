/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class submitPanel
extends Panel {
    CalendarPart cal;

    public boolean mouseDown(Event ev, int x, int y) {
        this.cal.mymouse(x, y, true, this.getGraphics());
        return true;
    }

    public boolean mouseUp(Event ev, int x, int y) {
        this.cal.mymouse(x, y, false, this.getGraphics());
        return true;
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        if (r.width <= 0) {
            return;
        }
        this.cal = new CalendarPart(0, 0, r.width, r.height);
        this.cal.paint(g);
    }
}
