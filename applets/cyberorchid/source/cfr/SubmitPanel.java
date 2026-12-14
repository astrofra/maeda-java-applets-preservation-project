/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class SubmitPanel
extends Panel {
    Orchid ff;
    public MsgPanel msgs;

    public SubmitPanel(Orchid f) {
        this.ff = f;
        Panel p = new Panel();
        p.setBackground(Color.darkGray);
        Button okButton = new Button("Send");
        p.add(okButton);
        Button cancelButton = new Button("Cancel");
        p.add(cancelButton);
        this.setLayout(new BorderLayout());
        this.add("Center", p);
        this.msgs = new MsgPanel("Press 'Send' to submit card to server.");
        this.add("South", this.msgs);
    }

    public void msg(String s) {
        this.msgs.setText(s);
        this.msgs.repaint();
    }

    public String getmsg() {
        return this.msgs.getText();
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}

