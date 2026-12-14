import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class TrivialApplet extends Applet
{
    public void init() {
        this.setLayout(new BorderLayout());
        this.add("Center", new fparkpanel(this));
        System.out.println("poo");
    }
    
    public void paint(final Graphics graphics) {
    }
}
