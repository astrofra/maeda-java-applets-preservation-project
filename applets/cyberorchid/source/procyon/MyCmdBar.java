import java.awt.Event;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Vector;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class MyCmdBar extends Panel
{
    CyberOrchid gt;
    Image myi;
    Vector v;
    public int mychoice;
    Graphics myg;
    
    public MyCmdBar(final CyberOrchid gg, final Image i) {
        this.mychoice = -1;
        this.gt = gg;
        this.myi = i;
        this.myg = null;
        (this.v = new Vector()).addElement("design");
        this.v.addElement("style");
        this.v.addElement("greeting");
        this.v.addElement("send");
        this.v.addElement("title");
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (this.myg == null) {
            this.myg = g.create();
        }
        g.setColor(Color.white);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.gray);
        for (int i = 0; i < 4; ++i) {
            g.fillRect(3 + i * 71 + 1, 4, 68, 34);
        }
        g.drawImage(this.myi, 0, 0, this);
        if (this.mychoice < 4 && this.mychoice >= 0) {
            this.myg.setColor(Color.gray);
            this.myg.drawRect(1 + this.mychoice * 71 + 1, 2, 71, 37);
            this.myg.setColor(Color.gray);
            this.myg.drawRect(2 + this.mychoice * 71 + 1, 3, 69, 35);
        }
        g.setColor(Color.darkGray);
        g.drawLine(0, r.height - 1, r.width, r.height - 1);
    }
    
    public Dimension preferredSize() {
        return new Dimension(600, 42);
    }
    
    public void updatechoice(final int newchoice) {
        if (newchoice != this.mychoice) {
            if (this.mychoice != -1 && this.mychoice < 4) {
                this.myg.setColor(Color.white);
                this.myg.drawRect(1 + this.mychoice * 71 + 1, 2, 71, 37);
                this.myg.drawRect(2 + this.mychoice * 71 + 1, 3, 69, 35);
            }
            this.mychoice = newchoice;
            if (this.mychoice < 4) {
                this.myg.setColor(Color.gray);
                this.myg.drawRect(1 + this.mychoice * 71 + 1, 2, 71, 37);
                this.myg.setColor(Color.gray);
                this.myg.drawRect(2 + this.mychoice * 71 + 1, 3, 69, 35);
            }
        }
    }
    
    public boolean handleEvent(final Event e) {
        switch (e.id) {
            case 501: {
                int ch = (e.x - 1 - 1) / 73;
                if (ch >= 4) {
                    ch = 4;
                }
                this.updatechoice(ch);
                this.gt.action(new Event(this, -1, ""), this.v.elementAt(ch));
                break;
            }
        }
        return true;
    }
}
