/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  PoinsettiaPickupPanel
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Event;

public class PoinsettiaPickup
extends Applet {
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", (Component)new PoinsettiaPickupPanel((Applet)this));
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
