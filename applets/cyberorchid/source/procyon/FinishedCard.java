import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class FinishedCard extends Panel
{
    Orchid ff;
    GraphicsCards cds;
    Button bresubmit;
    MyCmdBar cb;
    
    public FinishedCard(final Orchid f, final GraphicsCards cc, final MyCmdBar cbl) {
        this.ff = f;
        this.cds = cc;
        this.setLayout(new BorderLayout());
        this.cb = cbl;
        this.add("Center", new MsgPanel2(this.ff));
        final Panel p = new Panel();
        p.add(this.bresubmit = new Button("Resubmit"));
        p.add(new Button("New"));
        this.add("South", p);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (this.ff.sendResult) {
            this.bresubmit.disable();
        }
        else {
            this.bresubmit.enable();
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }
    
    public boolean action(final Event e, final Object arg) {
        if (e.target instanceof Button) {
            final Button k = (Button)e.target;
            if ("New".equals(k.getLabel())) {
                this.ff.internalInit();
                this.cb.mychoice = -1;
                this.cb.repaint();
                ((CardLayout)this.cds.getLayout()).show(this.cds, "title");
            }
            else if ("Resubmit".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "submit");
            }
        }
        return true;
    }
}
