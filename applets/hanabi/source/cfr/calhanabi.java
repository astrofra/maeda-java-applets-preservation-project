/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;
import java.awt.Graphics;

public class calhanabi
extends Applet {
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new cal3panel(this));
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }

    public void paint(Graphics g) {
    }
}
