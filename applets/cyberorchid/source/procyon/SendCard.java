import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Event;
import java.awt.Button;
import java.awt.Component;
import java.awt.Checkbox;
import java.awt.CheckboxGroup;
import java.awt.Color;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class SendCard extends Panel
{
    Panel butpanel;
    GraphicsCards cds;
    PrePanel prepan;
    ToPanel topan;
    CalPanel calpan;
    int mailer;
    Orchid ff;
    
    public SendCard(final Orchid f, final GraphicsCards cards) {
        this.mailer = 0;
        this.cds = cards;
        this.ff = f;
        final Panel p = new Panel();
        this.setBackground(Color.lightGray);
        final CheckboxGroup group = new CheckboxGroup();
        Checkbox b;
        p.add(b = new Checkbox("E-mail", group, true));
        p.add(b = new Checkbox("Real mail", group, false));
        b.disable();
        final Button c;
        p.add(c = new Button("Send"));
        if (f.userid == null || f.passwd == null) {
            c.disable();
        }
        this.add(p);
        this.butpanel = p;
        final PrePanel prepan = new PrePanel(f);
        this.add(prepan);
        final ToPanel topan = new ToPanel(f);
        this.add(topan);
        final CalPanel calpan = new CalPanel(f);
        this.add(calpan);
    }
    
    public boolean action(final Event e, final Object arg) {
        if (e.target instanceof Checkbox) {
            final Checkbox j = (Checkbox)e.target;
            if ("E-mail".equals(j.getLabel())) {
                this.mailer = 0;
                this.ff.mailType = this.mailer;
            }
        }
        else if (e.target instanceof Button) {
            final Button k = (Button)e.target;
            if ("Send".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "submit");
            }
            else if ("Cancel".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "title");
            }
        }
        return true;
    }
    
    public void update(final Graphics g) {
        this.paint(g);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
