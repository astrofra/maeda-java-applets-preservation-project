import java.awt.Event;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class Poinsettia extends Applet
{
    public void init() {
        final String userid = "iwaki";
        final String passwd = "michio";
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new PoinsettiaPanel(this, userid, passwd, true));
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
}
