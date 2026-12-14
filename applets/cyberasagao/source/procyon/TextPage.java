import java.awt.Point;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Rectangle;

// 
// Decompiled by Procyon v0.6.0
// 

class TextPage extends Page
{
    public boolean editp;
    public boolean deltextp;
    int kn;
    Rectangle textr;
    boolean dragp;
    int lastmx;
    int lastmy;
    long lastt;
    boolean flip;
    
    public void deleteinfo() {
        if (!this.editp) {
            this.deltextp = true;
        }
    }
    
    public boolean hastfs() {
        return this.editp;
    }
    
    public void activatetext() {
        if (this.editp) {
            return;
        }
        this.editp = true;
        super.mp.ta.setText(super.mp.gar.txt.str);
        super.mp.ta.move(0, 0);
        super.butstr = super.mp.ca.str("5.2");
        super.sp.repaint();
        super.mp.pause();
        final int b = super.mp.gar.txt.str.length();
        super.mp.ta.select(b, b);
        super.mp.ta.requestFocus();
    }
    
    public void leavingfromcrucial() {
        super.mp.gar.txt.str = super.mp.ta.getText();
    }
    
    public void deactivatetext() {
        if (!this.editp) {
            return;
        }
        this.editp = false;
        this.leavingfromcrucial();
        super.mp.ta.move(1000, 0);
        super.butstr = super.mp.ca.str("5.1");
        super.sp.repaint();
        super.mp.unpause();
    }
    
    public void statdraw(final Graphics g) {
        this.statdrawbut(g);
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
        if (this.drawbutstat(g)) {
            if (this.editp) {
                this.deactivatetext();
                return;
            }
            this.activatetext();
        }
    }
    
    public TextPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.editp = false;
        this.deltextp = false;
        this.kn = 6;
        this.dragp = false;
        this.flip = false;
    }
    
    public void leavingfrom() {
        this.deactivatetext();
    }
    
    public void goingto() {
        final Graphics g = super.mp.im2.getGraphics();
        super.mp.unpause();
        super.mp.rendermsg();
        g.setColor(Color.black);
        final Rectangle bds = super.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        super.mp.gar.drawLeaves(g);
        super.mp.rendermsg();
        super.mp.gar.drawAsagaos(g);
        super.mp.rendermsg();
        super.mp.gar.renderpaint(g);
        super.butstr = "edit";
        this.deactivatetext();
    }
    
    public void redraw(final Graphics g) {
        final int m = 4;
        super.redraw(g);
        super.bds = super.mp.bounds();
        if (this.textr == null) {
            this.textr = new Rectangle();
        }
        final Point loc = super.mp.gar.txt.loc;
        final long t = System.currentTimeMillis();
        if (t - this.lastt > 250L) {
            this.flip = !this.flip;
            this.lastt = t;
        }
        g.drawImage(super.mp.im2, 0, 0, super.mp);
        if (this.flip) {
            g.setColor(Color.lightGray);
        }
        else {
            g.setColor(Color.darkGray);
        }
        this.textr.reshape(loc.x - this.kn - m - 2, loc.y - m, this.kn + m * 2, this.kn + m * 2);
        g.fillRect(loc.x - this.kn - 2, loc.y, this.kn, this.kn);
        g.setColor(Color.white);
        if (this.deltextp) {
            super.mp.gar.txt.str = "";
            this.deltextp = false;
        }
        super.mp.gar.rendertext(g);
        if (!super.mbutton) {
            if (this.dragp) {
                super.mp.gar.txt.loc.translate(super.mx - this.lastmx, super.my - this.lastmy);
            }
            this.dragp = false;
        }
        if (super.mbutton && (this.dragp || this.textr.inside(super.mx, super.my))) {
            if (!this.dragp) {
                this.lastmx = super.mx;
                this.lastmy = super.my;
            }
            this.dragp = true;
            super.mp.gar.txt.loc.translate(super.mx - this.lastmx, super.my - this.lastmy);
        }
        this.lastmx = super.mx;
        this.lastmy = super.my;
        if (this.dragp) {
            g.setColor(Color.gray);
            g.fillRect(loc.x - this.kn - 2, loc.y, this.kn, this.kn);
        }
    }
}
