/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.TextComponent;

class SendPage
extends Page {
    CalendarPart cal;
    Font myf = new Font("System", 0, 12);
    boolean sendingp = false;
    Color bc;
    String endmsg = "";
    int calv;
    int txtx;
    public boolean editp = false;
    long lastt;
    boolean flip = false;
    boolean senddonep = false;

    public void statdraw(Graphics g) {
        this.statdrawbut(g);
    }

    public boolean hastfs() {
        return this.editp;
    }

    public void didsend() {
        this.senddonep = false;
        this.butstr = "send";
        this.sp.repaint();
        this.mp.pause();
        this.sendingp = false;
        this.activatetext();
        this.mp.repaint();
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
    }

    public SendPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
        if (this.bc == null) {
            this.bc = this.blend(Color.cyan, Color.black, 0.5f);
        }
    }

    public void activatetext() {
        Rectangle bds = this.mp.bounds();
        this.calv = (int)((float)bds.height * 0.6f);
        if (this.editp) {
            return;
        }
        this.editp = true;
        ((TextComponent)this.mp.tf).setText(this.mp.gar.sendto);
        this.txtx = bds.width / 3 - 24;
        this.mp.tf.move(this.txtx, this.calv - 24);
        this.mp.pause();
        this.mp.tf.selectAll();
        this.mp.tf.requestFocus();
    }

    public void deactivatetext() {
        if (!this.editp) {
            return;
        }
        this.editp = false;
        this.mp.tf.move(1000, 1000);
        this.mp.gar.sendto = this.mp.tf.getText();
        this.mp.unpause();
    }

    public void goingto() {
        Graphics g = this.mp.im2.getGraphics();
        g.setColor(Color.black);
        Rectangle bds = this.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this.mp.gar.drawLeaves(g);
        this.mp.rendermsg();
        this.mp.gar.drawAsagaos(g);
        this.mp.rendermsg();
        this.mp.gar.renderpaint(g);
        this.mp.rendermsg();
        this.mp.getpage("text").redrawrough(g);
        this.activatetext();
        this.sendingp = false;
        this.butstr = this.mp.ca.str("6.1");
        this.mp.repaint();
    }

    public void leavingfrom() {
        this.senddonep = false;
        if (this.sendingp && !this.mp.senddonep()) {
            this.mp.sendcancel();
        }
        this.deactivatetext();
    }

    public void mousedown(int x, int y) {
        if (y > this.calv && this.editp) {
            this.cal.mymouse(x, y, true, this.mp.getGraphics());
        }
    }

    public void mouseup(int x, int y) {
        if (y > this.calv && this.editp) {
            this.cal.mymouse(x, y, false, this.mp.getGraphics());
        }
    }

    public void cstr(Graphics g, String s, int x, int y) {
        if (s == null) {
            return;
        }
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    public void redraw(Graphics g) {
        super.redraw(g);
        this.bds = this.mp.bounds();
        int bw = this.bds.width;
        int bh = this.bds.height;
        if (this.senddonep) {
            this.endmsg = this.mp.gar.getwritemsgs();
            if (this.mp.gar.successp) {
                g.setColor(this.bc);
            } else {
                g.setColor(Color.darkGray);
            }
            g.fillRect(0, 0, bw, bh);
            g.setColor(Color.white);
            this.cstr(g, this.endmsg, bw / 2, bh / 2);
            if (this.mbutton) {
                this.didsend();
            }
            return;
        }
        if (this.sendingp) {
            if (this.mp.senddonep()) {
                this.butstr = this.mp.ca.str("6.3");
                this.sendingp = false;
                this.senddonep = true;
                this.sp.repaint();
            }
            g.drawImage(this.mp.im2, 0, 0, bw, bh, this.mp);
            long t = System.currentTimeMillis();
            if (t - this.lastt > 500L) {
                this.lastt = t;
                this.flip = !this.flip;
            }
            g.setColor(this.flip ? Color.white : Color.red);
            this.cstr(g, this.mp.gar.sendstr, bw / 2, bh / 2);
            return;
        }
        Rectangle r = this.bds;
        this.calv = r.y = (int)((float)this.bds.height * 0.6f);
        r.height -= r.y;
        if (this.cal == null) {
            this.cal = new CalendarPart(r.x, r.y, r.width, r.height);
        }
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, bw, bh);
        int mw = (int)((float)bw * 0.4f);
        int mh = (int)((float)bh * 0.4f);
        g.setColor(Color.darkGray);
        int jx = (bw - mw) / 2;
        g.fillRect(jx, 32, mw, mh);
        g.setColor(Color.white);
        int jy = 48;
        this.cstr(g, this.mp.ca.str("6.4"), jx + mw / 2, jy);
        this.cstr(g, this.mp.ca.str("6.5"), jx + mw / 2, jy + 16);
        this.cstr(g, this.mp.ca.str("6.6"), jx + mw / 2, jy + 32);
        g.drawImage(this.mp.im2, jx, 32, mw, mh, this.mp);
        g.setColor(Color.gray);
        g.drawRect(jx, 32, mw - 1, mh - 1);
        this.cal.paint(g);
        g.setFont(this.myf);
        g.setColor(Color.black);
        g.drawString(this.mp.ca.str("6.7"), this.txtx - g.getFontMetrics().stringWidth(this.mp.ca.str("6.7")) - 4, this.calv - 8);
        g.drawLine(0, 0, 0, bh);
        g.drawLine(bw - 1, 0, bw - 1, bh);
        g.drawLine(0, bh - 1, bw, bh - 1);
    }
}
