/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;
import java.awt.Label;

public class imda
extends Applet {
    Label label1;

    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new imdapanel(this));
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
