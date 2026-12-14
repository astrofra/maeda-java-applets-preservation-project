import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class cal6 extends Applet
{
    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new cal6panel(this));
    }
}
