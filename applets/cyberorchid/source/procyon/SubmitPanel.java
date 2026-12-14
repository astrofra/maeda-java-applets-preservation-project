import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Button;
import java.awt.Color;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class SubmitPanel extends Panel
{
    Orchid ff;
    public MsgPanel msgs;
    
    public SubmitPanel(final Orchid f) {
        this.ff = f;
        final Panel p = new Panel();
        p.setBackground(Color.darkGray);
        final Button okButton = new Button("Send");
        p.add(okButton);
        final Button cancelButton = new Button("Cancel");
        p.add(cancelButton);
        this.setLayout(new BorderLayout());
        this.add("Center", p);
        this.add("South", this.msgs = new MsgPanel("Press 'Send' to submit card to server."));
    }
    
    public void msg(final String s) {
        this.msgs.setText(s);
        this.msgs.repaint();
    }
    
    public String getmsg() {
        return this.msgs.getText();
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
