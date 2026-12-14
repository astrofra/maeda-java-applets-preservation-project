/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class FinishedCard
extends Panel {
    Orchid ff;
    GraphicsCards cds;
    Button bresubmit;
    MyCmdBar cb;

    public FinishedCard(Orchid f, GraphicsCards cc, MyCmdBar cbl) {
        this.ff = f;
        this.cds = cc;
        this.setLayout(new BorderLayout());
        this.cb = cbl;
        this.add("Center", new MsgPanel2(this.ff));
        Panel p = new Panel();
        this.bresubmit = new Button("Resubmit");
        p.add(this.bresubmit);
        p.add(new Button("New"));
        this.add("South", p);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        if (this.ff.sendResult) {
            this.bresubmit.disable();
        } else {
            this.bresubmit.enable();
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }

    public boolean action(Event e, Object arg) {
        if (e.target instanceof Button) {
            Button k = (Button)e.target;
            if ("New".equals(k.getLabel())) {
                this.ff.internalInit();
                this.cb.mychoice = -1;
                this.cb.repaint();
                ((CardLayout)this.cds.getLayout()).show(this.cds, "title");
            } else if ("Resubmit".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "submit");
            }
        }
        return true;
    }
}

