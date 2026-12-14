import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Event;
import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Button;
import java.awt.Checkbox;
import java.awt.CheckboxGroup;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class GreetingCard extends Panel
{
    InputCards icards;
    
    public GreetingCard(final Orchid f) {
        this.setBackground(Color.lightGray);
        this.setLayout(new BorderLayout());
        this.add("Center", this.icards = new InputCards(f));
        final Panel p = new Panel();
        final CheckboxGroup group = new CheckboxGroup();
        Checkbox b;
        p.add(b = new Checkbox("Text", group, true));
        p.add(b = new Checkbox("Draw", group, false));
        p.add(new Button("Erase All"));
        this.add("North", p);
        ((CardLayout)this.icards.getLayout()).show(this.icards, group.getCurrent().getLabel());
    }
    
    public boolean action(final Event e, final Object arg) {
        if (e.target instanceof Checkbox) {
            final Checkbox j = (Checkbox)e.target;
            if ("Text".equals(j.getLabel())) {
                this.icards.ActivateText();
            }
            else if ("Draw".equals(j.getLabel())) {
                this.icards.ActivateScribble();
            }
        }
        if (e.target instanceof Button) {
            this.icards.Erase();
        }
        return true;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(r.x, r.y, r.width, r.height);
    }
}
