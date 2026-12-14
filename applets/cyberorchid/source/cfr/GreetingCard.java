/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.CardLayout;
import java.awt.Checkbox;
import java.awt.CheckboxGroup;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class GreetingCard
extends Panel {
    InputCards icards;

    public GreetingCard(Orchid f) {
        this.setBackground(Color.lightGray);
        this.setLayout(new BorderLayout());
        this.icards = new InputCards(f);
        this.add("Center", this.icards);
        Panel p = new Panel();
        CheckboxGroup group = new CheckboxGroup();
        Checkbox b = new Checkbox("Text", group, true);
        p.add(b);
        b = new Checkbox("Draw", group, false);
        p.add(b);
        p.add(new Button("Erase All"));
        this.add("North", p);
        ((CardLayout)this.icards.getLayout()).show(this.icards, group.getCurrent().getLabel());
    }

    public boolean action(Event e, Object arg) {
        if (e.target instanceof Checkbox) {
            Checkbox j = (Checkbox)e.target;
            if ("Text".equals(j.getLabel())) {
                this.icards.ActivateText();
            } else if ("Draw".equals(j.getLabel())) {
                this.icards.ActivateScribble();
            }
        }
        if (e.target instanceof Button) {
            this.icards.Erase();
        }
        return true;
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.lightGray);
        g.fillRect(r.x, r.y, r.width, r.height);
    }
}

