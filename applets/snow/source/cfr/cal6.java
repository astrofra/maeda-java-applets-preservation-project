/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;

public class cal6
extends Applet {
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new cal6panel(this));
    }
}
