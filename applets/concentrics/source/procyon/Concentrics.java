import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

//
// Decompiled by Procyon v0.6.0
//

public class Concentrics extends Applet
{
    public void init() {
        super.init();
        String stra = this.getParameter("fontsize");
        int fsize;
        if (stra == null) {
            fsize = 10;
        }
        else {
            fsize = Integer.valueOf(stra);
        }
        stra = this.getParameter("page");
        int page;
        if (stra == null) {
            page = 0;
        }
        else {
            page = Integer.valueOf(stra);
        }
        final MsgPanel msgpanel = new MsgPanel("Hello");
        final ConcentricOne mypanel = new ConcentricOne(page, fsize, msgpanel);
        this.setLayout(new BorderLayout());
        this.add("Center", (Component)mypanel);
        this.add("South", (Component)msgpanel);
    }
}
