/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.CardLayout;
import java.awt.Event;

public class CyberOrchid
extends Applet {
    GraphicsCards cards;
    Orchid flower;
    String home;
    int port;
    MyCmdBar cb;

    public String[][] getParameterInfo() {
        String[][] info = new String[][]{{"userid", "string", "User-id"}, {"passwd", "string", "Password"}};
        return info;
    }

    public void init() {
        String stra = this.getParameter("userid");
        String strb = this.getParameter("passwd");
        boolean bl = stra == null || strb == null;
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
        this.cards = new GraphicsCards(null, this.flower, this.home, this.port, this.cb);
        this.add("Center", this.cards);
        this.cb = new MyCmdBar(this, this.getImage(this.getDocumentBase(), "buttons.gif"));
        this.add("North", this.cb);
        this.resize(404, 410);
    }

    public boolean action(Event evt, Object arg) {
        if (evt.target instanceof Button || evt.target instanceof MyCmdBar) {
            if ("design".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            } else if ("style".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            } else if ("finished".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            } else if ("greeting".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            } else if ("send".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            } else if ("title".equals(arg)) {
                ((CardLayout)this.cards.getLayout()).show(this.cards, (String)arg);
            }
        }
        return true;
    }

    public static void main(String[] args) {
        AppletFrame.startApplet("CyberOrchid", "Cyber Orchid", args);
    }
}

