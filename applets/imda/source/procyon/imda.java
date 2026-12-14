import java.awt.Event;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Label;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class imda extends Applet
{
    Label label1;
    
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new imdapanel(this));
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
}
