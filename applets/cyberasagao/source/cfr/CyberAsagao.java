/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;

public class CyberAsagao
extends Applet {
    String[][] pinfo = new String[][]{{"0.1", "string", ""}, {"0.2", "string", ""}, {"1", "string", ""}, {"1.1", "string", ""}, {"1.2", "string", ""}, {"2", "string", ""}, {"3", "string", ""}, {"4", "string", ""}, {"5", "string", ""}, {"5.1", "string", ""}, {"5.2", "string", ""}, {"6", "string", ""}, {"6.1", "string", ""}, {"6.2", "string", ""}, {"6.3", "string", ""}, {"6.4", "string", ""}, {"6.5", "string", ""}, {"6.6", "string", ""}, {"6.7", "string", ""}, {"7", "string", ""}, {"8.1", "string", ""}, {"8.11", "string", ""}, {"8.2", "string", ""}, {"8.21", "string", ""}, {"8.3", "string", ""}, {"8.31", "string", ""}, {"8.4", "string", ""}, {"8.41", "string", ""}, {"8.5", "string", ""}, {"8.51", "string", ""}, {"8.6", "string", ""}, {"8.7", "string", ""}, {"8.8", "string", ""}, {"9", "string", ""}, {"10", "string", ""}, {"10.1", "string", ""}, {"10.2", "string", ""}, {"10.3", "string", ""}, {"11", "string", ""}, {"12", "string", ""}, {"13", "string", ""}, {"14", "string", ""}, {"15", "string", ""}, {"16", "string", ""}, {"17", "string", ""}};

    public String str(int n) {
        String s = this.getParameter("" + n);
        if (s == null) {
            System.out.println("couldn't get string '" + n + "'");
            return ":)";
        }
        return s;
    }

    public String str(String s) {
        String ms = this.getParameter(s);
        if (ms == null) {
            System.out.println("couldn't get string '" + s + "'");
            return ":)";
        }
        return ms;
    }

    public String[][] getParameterInfo() {
        return this.pinfo;
    }

    public void init() {
        MainPanel mp;
        super.init();
        this.setLayout(new BorderLayout());
        String userid = "iwaki";
        String passwd = "michio";
        StatusPanel sp = new StatusPanel(Color.green);
        sp.mp = mp = new MainPanel(sp, this, userid, passwd);
        MenuPanel menu = new MenuPanel(mp, this, mp.getNames());
        this.add("North", menu);
        this.add("Center", mp);
        this.add("South", sp);
        mp.menu = menu;
        sp.repaint();
    }

    public void paint(Graphics g) {
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
