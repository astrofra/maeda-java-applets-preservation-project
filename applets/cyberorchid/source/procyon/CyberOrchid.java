import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Button;
import java.awt.Event;
import java.awt.Component;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class CyberOrchid extends Applet
{
    GraphicsCards cards;
    Orchid flower;
    String home;
    int port;
    MyCmdBar cb;
    
    public String[][] getParameterInfo() {
        final String[][] info = { { "userid", "string", "User-id" }, { "passwd", "string", "Password" } };
        return info;
    }
    
    public void init() {
        final String stra = this.getParameter("userid");
        final String strb = this.getParameter("passwd");
        if (stra != null && strb != null) {}
        this.home = this.getDocumentBase().getHost();
        this.port = this.getDocumentBase().getPort();
        if (this.home.equals("")) {
            this.home = "venus.imrf.or.jp";
            this.port = 80;
        }
        if (this.port == -1) {
            this.port = 80;
        }
        this.flower = new Orchid();
        this.flower.userid = stra;
        this.flower.passwd = strb;
        this.setLayout(new BorderLayout());
        this.add("Center", this.cards = new GraphicsCards(null, this.flower, this.home, this.port, this.cb));
        this.add("North", this.cb = new MyCmdBar(this, this.getImage(this.getDocumentBase(), "buttons.gif")));
        this.resize(404, 410);
    }
    
    public boolean action(final Event evt, final Object arg) {
        if (evt.target instanceof Button || evt.target instanceof MyCmdBar) {
            if ("design".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
            else if ("style".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
            else if ("finished".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
            else if ("greeting".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
            else if ("send".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
            else if ("title".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
        }
        return true;
    }
    
    public static void main(final String[] args) {
        AppletFrame.startApplet("CyberOrchid", "Cyber Orchid", args);
    }
}
