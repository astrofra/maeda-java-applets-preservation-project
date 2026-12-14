/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;

public class Poinsettia
extends Applet {
    public void init() {
        String userid = "iwaki";
        String passwd = "michio";
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new PoinsettiaPanel(this, userid, passwd, true));
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
