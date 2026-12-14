import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.Font;
import java.awt.Color;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class StatusPanel extends Panel
{
    Color c;
    Font butf;
    public MainPanel mp;
    public int divx;
    public int divw;
    
    public StatusPanel(final Color a) {
        this.butf = new Font("System", 0, 12);
        this.c = a;
    }
    
    public boolean handleEvent(final Event e) {
        this.mp.curp.myHandleEvent(e);
        return super.handleEvent(e);
    }
    
    public Dimension preferredSize() {
        return new Dimension(284, 24);
    }
    
    public Dimension minimumSize() {
        return new Dimension(284, 24);
    }
    
    public void paint(final Graphics g) {
        this.redraw(g);
    }
    
    public void redraw(final Graphics g) {
        final Rectangle r = this.bounds();
        this.divx = r.width * 2 / 3;
        g.setFont(this.butf);
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, this.divx, r.height);
        g.setColor(Color.white);
        this.divw = r.width - this.divx - 1;
        g.fillRect(this.divx, 0, this.divw, r.height);
        g.setColor(Color.black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color.orange);
        g.drawString(this.mp.curp.doc, 8, 17);
        this.mp.curp.statdraw(g);
    }
    
    public boolean keyDown(final Event ev, final int key) {
        if (key == 8) {
            this.mp.curp.deleteinfo();
        }
        return true;
    }
}
