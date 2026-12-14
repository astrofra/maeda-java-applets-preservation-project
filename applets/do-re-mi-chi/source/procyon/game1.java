import java.awt.Event;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class game1 extends Applet
{
    game1panel gp;
    
    public String getscore() {
        return "" + this.gp.getscore();
    }
    
    public String getlevel() {
        return "" + this.gp.getlevel();
    }
    
    public String getticket() {
        return "" + this.gp.getticket();
    }
    
    public void gamerestart() {
        this.gp.dorestart();
    }
    
    public void togglesnd() {
        this.gp.togglesnd();
    }
    
    public void init() {
        super.init();
        boolean soundp = false;
        int ticket = 0;
        String v = this.getParameter("sounds");
        this.gp = new game1panel((Applet)this, soundp, ticket);
        if (v != null) {
            if (v.toLowerCase().equals("true")) {
                soundp = true;
            }
            this.gp.setsoundp(soundp);
        }
        v = this.getParameter("ticket");
        if (v != null && !v.equals("")) {
            ticket = Integer.parseInt(v);
        }
        this.setLayout(new BorderLayout());
        this.add("Center", (Component)this.gp);
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
}
