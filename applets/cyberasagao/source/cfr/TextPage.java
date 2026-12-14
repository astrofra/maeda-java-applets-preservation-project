/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

class TextPage
extends Page {
    public boolean editp = false;
    public boolean deltextp = false;
    int kn = 6;
    Rectangle textr;
    boolean dragp = false;
    int lastmx;
    int lastmy;
    long lastt;
    boolean flip = false;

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
        this.mp.ta.setText(this.mp.gar.txt.str);
        this.mp.ta.move(0, 0);
        this.butstr = this.mp.ca.str("5.2");
        this.sp.repaint();
        this.mp.pause();
        int b = this.mp.gar.txt.str.length();
        this.mp.ta.select(b, b);
        this.mp.ta.requestFocus();
    }

    public void leavingfromcrucial() {
        this.mp.gar.txt.str = this.mp.ta.getText();
    }

    public void deactivatetext() {
        if (!this.editp) {
            return;
        }
        this.editp = false;
        this.leavingfromcrucial();
        this.mp.ta.move(1000, 0);
        this.butstr = this.mp.ca.str("5.1");
        this.sp.repaint();
        this.mp.unpause();
    }

    public void statdraw(Graphics g) {
        this.statdrawbut(g);
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
        if (this.drawbutstat(g)) {
            if (this.editp) {
                this.deactivatetext();
                return;
            }
            this.activatetext();
        }
    }

    public TextPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void leavingfrom() {
        this.deactivatetext();
    }

    public void goingto() {
        Graphics g = this.mp.im2.getGraphics();
        this.mp.unpause();
        this.mp.rendermsg();
        g.setColor(Color.black);
        Rectangle bds = this.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this.mp.gar.drawLeaves(g);
        this.mp.rendermsg();
        this.mp.gar.drawAsagaos(g);
        this.mp.rendermsg();
        this.mp.gar.renderpaint(g);
        this.butstr = "edit";
        this.deactivatetext();
    }

    public void redraw(Graphics g) {
        int m = 4;
        super.redraw(g);
        this.bds = this.mp.bounds();
        if (this.textr == null) {
            this.textr = new Rectangle();
        }
        Point loc = this.mp.gar.txt.loc;
        long t = System.currentTimeMillis();
        if (t - this.lastt > 250L) {
            this.flip = !this.flip;
            this.lastt = t;
        }
        g.drawImage(this.mp.im2, 0, 0, this.mp);
        if (this.flip) {
            g.setColor(Color.lightGray);
        } else {
            g.setColor(Color.darkGray);
        }
        this.textr.reshape(loc.x - this.kn - m - 2, loc.y - m, this.kn + m * 2, this.kn + m * 2);
        g.fillRect(loc.x - this.kn - 2, loc.y, this.kn, this.kn);
        g.setColor(Color.white);
        if (this.deltextp) {
            this.mp.gar.txt.str = "";
            this.deltextp = false;
        }
        this.mp.gar.rendertext(g);
        if (!this.mbutton) {
            if (this.dragp) {
                this.mp.gar.txt.loc.translate(this.mx - this.lastmx, this.my - this.lastmy);
            }
            this.dragp = false;
        }
        if (this.mbutton && (this.dragp || this.textr.inside(this.mx, this.my))) {
            if (!this.dragp) {
                this.lastmx = this.mx;
                this.lastmy = this.my;
            }
            this.dragp = true;
            this.mp.gar.txt.loc.translate(this.mx - this.lastmx, this.my - this.lastmy);
        }
        this.lastmx = this.mx;
        this.lastmy = this.my;
        if (this.dragp) {
            g.setColor(Color.gray);
            g.fillRect(loc.x - this.kn - 2, loc.y, this.kn, this.kn);
        }
    }
}
