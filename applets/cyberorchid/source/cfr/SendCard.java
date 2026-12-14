/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Button;
import java.awt.CardLayout;
import java.awt.Checkbox;
import java.awt.CheckboxGroup;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class SendCard
extends Panel {
    Panel butpanel;
    GraphicsCards cds;
    PrePanel prepan;
    ToPanel topan;
    CalPanel calpan;
    int mailer = 0;
    Orchid ff;

    public SendCard(Orchid f, GraphicsCards cards) {
        this.cds = cards;
        this.ff = f;
        Panel p = new Panel();
        this.setBackground(Color.lightGray);
        CheckboxGroup group = new CheckboxGroup();
        Checkbox b = new Checkbox("E-mail", group, true);
        p.add(b);
        b = new Checkbox("Real mail", group, false);
        p.add(b);
        b.disable();
        Button c = new Button("Send");
        p.add(c);
        if (f.userid == null || f.passwd == null) {
            c.disable();
        }
        this.add(p);
        this.butpanel = p;
        PrePanel prepan = new PrePanel(f);
        this.add(prepan);
        ToPanel topan = new ToPanel(f);
        this.add(topan);
        CalPanel calpan = new CalPanel(f);
        this.add(calpan);
    }

    public boolean action(Event e, Object arg) {
        if (e.target instanceof Checkbox) {
            Checkbox j = (Checkbox)e.target;
            if ("E-mail".equals(j.getLabel())) {
                this.ff.mailType = this.mailer = 0;
            }
        } else if (e.target instanceof Button) {
            Button k = (Button)e.target;
            if ("Send".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "submit");
            } else if ("Cancel".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "title");
            }
        }
        return true;
    }

    public void update(Graphics g) {
        this.paint(g);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}

