/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;

public class sony3
extends Applet {
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new sony3panel(this));
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
