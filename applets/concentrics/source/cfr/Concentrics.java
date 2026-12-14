/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  ConcentricOne
 *  MsgPanel
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Component;

public class Concentrics
extends Applet {
    public void init() {
        super.init();
        String stra = this.getParameter("fontsize");
        int fsize = stra == null ? 10 : Integer.valueOf(stra);
        stra = this.getParameter("page");
        int page = stra == null ? 0 : Integer.valueOf(stra);
        MsgPanel msgpanel = new MsgPanel("Hello");
        ConcentricOne mypanel = new ConcentricOne(page, fsize, msgpanel);
        this.setLayout(new BorderLayout());
        this.add("Center", (Component)mypanel);
        this.add("South", (Component)msgpanel);
    }
}
