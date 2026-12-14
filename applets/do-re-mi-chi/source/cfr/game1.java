/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;

public class game1
extends Applet {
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
        this.gp = new game1panel(this, soundp, ticket);
        if (v != null) {
            if (v.toLowerCase().equals("true")) {
                soundp = true;
            }
            this.gp.setsoundp(soundp);
        }
        if ((v = this.getParameter("ticket")) != null && !v.equals("")) {
            ticket = Integer.parseInt(v);
        }
        this.setLayout(new BorderLayout());
        this.add("Center", this.gp);
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
