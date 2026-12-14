/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Panel;
import java.awt.Rectangle;

public class MenuPanel
extends Panel {
    MainPanel mp;
    CyberAsagao ca;
    int no_icons = 2;
    Image lfImg;
    String[] names;
    Image[] ims;
    int hspacing = 5;
    int margx = 6;
    int margy;
    public Rectangle[] rs;
    int curmode = -1;
    int curhit = -1;
    boolean initp = false;

    public boolean keyDown(Event ev, int key) {
        if (key == 8) {
            this.mp.curp.deleteinfo();
        } else if (key == 1006) {
            this.mp.curp.deleteone();
        }
        return true;
    }

    public void readimgs() {
        String[] nm = this.names;
        MediaTracker mt = new MediaTracker(this.ca);
        if (this.ims == null) {
            this.ims = new Image[nm.length];
            int i = 0;
            while (i < nm.length) {
                this.ims[i] = this.ca.getImage(this.ca.getDocumentBase(), nm[i] + ".gif");
                mt.addImage(this.ims[i], i);
                ++i;
            }
            i = 0;
            while (i < nm.length) {
                try {
                    mt.waitForID(i);
                }
                catch (InterruptedException interruptedException) {
                    System.out.println("problem loading images");
                    return;
                }
                ++i;
            }
        }
    }

    public MenuPanel(MainPanel m, CyberAsagao asa, String[] nm) {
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
        Rectangle r = this.bounds();
        this.rs = new Rectangle[this.ims.length];
        int maxw = this.ims[0].getWidth(this.ca);
        int maxh = this.ims[0].getHeight(this.ca);
        int i = 0;
        while (i < this.ims.length) {
            this.rs[i] = new Rectangle();
            this.rs[i].width = this.ims[i].getWidth(this.ca);
            this.rs[i].height = this.ims[i].getHeight(this.ca);
            maxw = Math.max(this.rs[i].width, maxw);
            maxh = Math.max(this.rs[i].height, maxh);
            ++i;
        }
        this.margy = (r.height - maxh) / 2;
        int totalw = 0;
        int i2 = 0;
        while (i2 < this.ims.length) {
            this.rs[i2].x = this.margx + totalw;
            this.rs[i2].y = this.margy;
            totalw += this.rs[i2].width + this.hspacing;
            ++i2;
        }
    }

    public boolean mouseMove(Event evt, int x, int y) {
        Graphics g = this.getGraphics();
        int i = 0;
        while (i < this.ims.length) {
            if (this.rs[i].inside(x, y) && this.curmode != i) {
                g.setColor(Color.red);
            } else if (this.curmode == i) {
                g.setColor(Color.orange);
            } else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 1, this.rs[i].y - 1, this.rs[i].width + 1, this.rs[i].height + 1);
            }
            ++i;
        }
        return true;
    }

    public void drawhighlrects() {
        Graphics g = this.getGraphics();
        int i = 0;
        while (i < this.ims.length) {
            if (this.curmode == i) {
                g.setColor(Color.red);
            } else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 1, this.rs[i].y - 1, this.rs[i].width + 1, this.rs[i].height + 1);
                g.drawRect(this.rs[i].x - 2, this.rs[i].y - 2, this.rs[i].width + 3, this.rs[i].height + 3);
            }
            ++i;
        }
    }

    public boolean mouseDown(Event evt, int x, int y) {
        Graphics g = this.getGraphics();
        int i = 0;
        while (i < this.ims.length) {
            if (this.rs[i].inside(x, y)) {
                this.curhit = i;
                g.setColor(Color.darkGray);
            } else if (this.curmode == i) {
                g.setColor(Color.gray);
            } else {
                g.setColor(Color.white);
            }
            if (i != 0) {
                g.drawRect(this.rs[i].x - 2, this.rs[i].y - 2, this.rs[i].width + 3, this.rs[i].height + 3);
            }
            ++i;
        }
        return true;
    }

    public boolean mouseUp(Event evt, int x, int y) {
        this.getGraphics();
        int i = 0;
        while (i < this.ims.length) {
            if (i == this.curhit) {
                this.curmode = i;
            }
            ++i;
        }
        this.drawhighlrects();
        if (this.curhit != -1) {
            this.mp.gotopage(this.names[this.curhit]);
        }
        this.curhit = -1;
        return true;
    }

    public void paint(Graphics g) {
        if (!this.initp) {
            this.readimgs();
            this.computemargs();
            this.initp = true;
        }
        Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, r.width, r.height);
        int i = 0;
        while (i < this.ims.length) {
            g.drawImage(this.ims[i], this.rs[i].x, this.rs[i].y, this.ca);
            g.setColor(Color.gray);
            g.drawRect(this.rs[i].x, this.rs[i].y, this.rs[i].width - 1, this.rs[i].height - 1);
            ++i;
        }
        this.drawhighlrects();
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
    }
}
