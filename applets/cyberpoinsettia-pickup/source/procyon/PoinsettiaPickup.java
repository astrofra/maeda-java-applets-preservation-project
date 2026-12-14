import java.awt.Event;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class PoinsettiaPickup extends Applet
{
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", (Component)new PoinsettiaPickupPanel((Applet)this));
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
}
