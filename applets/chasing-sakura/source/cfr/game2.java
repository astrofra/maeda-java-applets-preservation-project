/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  game2panel
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Event;

public class game2
extends Applet {
    game2panel gp;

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

    public boolean getflag(String s) {
        String a = this.getParameter(s);
        if (a != null) {
            return a.toLowerCase().equals("true");
        }
        return false;
    }

    public void init() {
        super.init();
        boolean soundp = false;
        int ticket = 0;
        String v = this.getParameter("sounds");
        this.gp = new game2panel((Applet)this, soundp, ticket, !this.getflag("hqcolorp"), this.getflag("hqsoundp"));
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
        this.add("Center", (Component)this.gp);
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
