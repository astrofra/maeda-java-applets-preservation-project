import java.awt.Event;
import java.awt.Graphics;
import java.awt.Component;
import java.awt.Color;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class CyberAsagao extends Applet
{
    String[][] pinfo;
    
    public String str(final int n) {
        final String s = this.getParameter("" + n);
        if (s == null) {
            System.out.println("couldn't get string '" + n + "'");
            return ":)";
        }
        return s;
    }
    
    public String str(final String s) {
        final String ms = this.getParameter(s);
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
        super.init();
        this.setLayout(new BorderLayout());
        final String userid = "iwaki";
        final String passwd = "michio";
        final StatusPanel sp = new StatusPanel(Color.green);
        final MainPanel mp = new MainPanel(sp, this, userid, passwd);
        sp.mp = mp;
        final MenuPanel menu = new MenuPanel(mp, this, mp.getNames());
        this.add("North", menu);
        this.add("Center", mp);
        this.add("South", sp);
        mp.menu = menu;
        sp.repaint();
    }
    
    public void paint(final Graphics g) {
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
    
    public CyberAsagao() {
        this.pinfo = new String[][] { { "0.1", "string", "" }, { "0.2", "string", "" }, { "1", "string", "" }, { "1.1", "string", "" }, { "1.2", "string", "" }, { "2", "string", "" }, { "3", "string", "" }, { "4", "string", "" }, { "5", "string", "" }, { "5.1", "string", "" }, { "5.2", "string", "" }, { "6", "string", "" }, { "6.1", "string", "" }, { "6.2", "string", "" }, { "6.3", "string", "" }, { "6.4", "string", "" }, { "6.5", "string", "" }, { "6.6", "string", "" }, { "6.7", "string", "" }, { "7", "string", "" }, { "8.1", "string", "" }, { "8.11", "string", "" }, { "8.2", "string", "" }, { "8.21", "string", "" }, { "8.3", "string", "" }, { "8.31", "string", "" }, { "8.4", "string", "" }, { "8.41", "string", "" }, { "8.5", "string", "" }, { "8.51", "string", "" }, { "8.6", "string", "" }, { "8.7", "string", "" }, { "8.8", "string", "" }, { "9", "string", "" }, { "10", "string", "" }, { "10.1", "string", "" }, { "10.2", "string", "" }, { "10.3", "string", "" }, { "11", "string", "" }, { "12", "string", "" }, { "13", "string", "" }, { "14", "string", "" }, { "15", "string", "" }, { "16", "string", "" }, { "17", "string", "" } };
    }
}
