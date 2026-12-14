import java.awt.Event;
import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class Cal0 extends Applet
{
    public String[][] getParameterInfo() {
        return new String[][] { { "fontsize", "string", "fs" } };
    }
    
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new UniverseCal(this));
    }
    
    public void paint(final Graphics graphics) {
    }
    
    public boolean handleEvent(final Event evt) {
        return super.handleEvent(evt);
    }
}
