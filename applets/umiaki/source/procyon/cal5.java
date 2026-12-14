import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class cal5 extends Applet
{
    public String[][] getParameterInfo() {
        return new String[][] { { "macspeed", "string", "fs" }, { "winnavigator", "string", "fs" } };
    }
    
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new cal5panel(this));
    }
    
    public void paint(final Graphics graphics) {
    }
}
