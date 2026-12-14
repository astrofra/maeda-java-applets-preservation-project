import java.awt.Graphics;
import java.awt.Color;
import java.awt.image.ImageObserver;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class MenuPanel extends Panel
{
    MainPanel mp;
    CyberAsagao ca;
    int no_icons;
    Image lfImg;
    String[] names;
    Image[] ims;
    int hspacing;
    int margx;
    int margy;
    public Rectangle[] rs;
    int curmode;
    int curhit;
    boolean initp;
    
    public boolean keyDown(final Event ev, final int key) {
        if (key == 8) {
            this.mp.curp.deleteinfo();
        }
        else if (key == 1006) {
            this.mp.curp.deleteone();
        }
        return true;
    }
    
    public void readimgs() {
        final String[] nm = this.names;
        final MediaTracker mt = new MediaTracker(this.ca);
        if (this.ims == null) {
            this.ims = new Image[nm.length];
            for (int i = 0; i < nm.length; ++i) {
                mt.addImage(this.ims[i] = this.ca.getImage(this.ca.getDocumentBase(), nm[i] + ".gif"), i);
            }
            for (int i = 0; i < nm.length; ++i) {
                try {
                    mt.waitForID(i);
                }
                catch (final InterruptedException ex) {
                    System.out.println("problem loading images");
                    return;
                }
            }
        }
    }
    
    public MenuPanel(final MainPanel m, final CyberAsagao asa, final String[] nm) {
        this.no_icons = 2;
        this.hspacing = 5;
        this.margx = 6;
        this.curmode = -1;
        this.curhit = -1;
        this.initp = false;
        this.mp = m;
        this.ca = asa;
        this.names = nm;
    }
    
    public Dimension preferredSize() {
        return new Dimension(284, 44);
    }
    
    public Dimension minimumSize() {
        return new Dimension(284, 44);
    }
    
    public void computemargs() {
        final Rectangle r = this.bounds();
        this.rs = new Rectangle[this.ims.length];
        int maxw = this.ims[0].getWidth(this.ca);
        int maxh = this.ims[0].getHeight(this.ca);
        for (int i = 0; i < this.ims.length; ++i) {
            this.rs[i] = new Rectangle();
            this.rs[i].width = this.ims[i].getWidth(this.ca);
            this.rs[i].height = this.ims[i].getHeight(this.ca);
            maxw = Math.max(this.rs[i].width, maxw);
            maxh = Math.max(this.rs[i].height, maxh);
        }
        this.margy = (r.height - maxh) / 2;
        int totalw = 0;
        for (int j = 0; j < this.ims.length; ++j) {
            this.rs[j].x = this.margx + totalw;
            this.rs[j].y = this.margy;
            totalw += this.rs[j].width + this.hspacing;
        }
    }
    
    public boolean mouseMove(final Event evt, final int x, final int y) {
        final Graphics g = this.getGraphics();
        for (int i = 0; i < this.ims.length; ++i) {
            if (this.rs[i].inside(x, y) && this.curmode != i) {
                g.setColor(Color.red);
            }
            else if (this.curmode == i) {
                g.setColor(Color.orange);
            }
            else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 1, this.rs[i].y - 1, this.rs[i].width + 1, this.rs[i].height + 1);
            }
        }
        return true;
    }
    
    public void drawhighlrects() {
        final Graphics g = this.getGraphics();
        for (int i = 0; i < this.ims.length; ++i) {
            if (this.curmode == i) {
                g.setColor(Color.red);
            }
            else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 1, this.rs[i].y - 1, this.rs[i].width + 1, this.rs[i].height + 1);
                g.drawRect(this.rs[i].x - 2, this.rs[i].y - 2, this.rs[i].width + 3, this.rs[i].height + 3);
            }
        }
    }
    
    public boolean mouseDown(final Event evt, final int x, final int y) {
        final Graphics g = this.getGraphics();
        for (int i = 0; i < this.ims.length; ++i) {
            if (this.rs[i].inside(x, y)) {
                this.curhit = i;
                g.setColor(Color.darkGray);
            }
            else if (this.curmode == i) {
                g.setColor(Color.gray);
            }
            else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 2, this.rs[i].y - 2, this.rs[i].width + 3, this.rs[i].height + 3);
            }
        }
        return true;
    }
    
    public boolean mouseUp(final Event evt, final int x, final int y) {
        this.getGraphics();
        for (int i = 0; i < this.ims.length; ++i) {
            if (i == this.curhit) {
                this.curmode = i;
            }
        }
        this.drawhighlrects();
        if (this.curhit != -1) {
            this.mp.gotopage(this.names[this.curhit]);
        }
        this.curhit = -1;
        return true;
    }
    
    public void paint(final Graphics g) {
        if (!this.initp) {
            this.readimgs();
            this.computemargs();
            this.initp = true;
        }
        final Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, r.width, r.height);
        for (int i = 0; i < this.ims.length; ++i) {
            g.drawImage(this.ims[i], this.rs[i].x, this.rs[i].y, this.ca);
            g.setColor(Color.gray);
            g.drawRect(this.rs[i].x, this.rs[i].y, this.rs[i].width - 1, this.rs[i].height - 1);
        }
        this.drawhighlrects();
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
    }
}
