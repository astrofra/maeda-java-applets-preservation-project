import java.awt.image.ImageObserver;
import java.awt.Rectangle;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

// 
// Decompiled by Procyon v0.6.0
// 

class SendPage extends Page
{
    CalendarPart cal;
    Font myf;
    boolean sendingp;
    Color bc;
    String endmsg;
    int calv;
    int txtx;
    public boolean editp;
    long lastt;
    boolean flip;
    boolean senddonep;
    
    public void statdraw(final Graphics g) {
        this.statdrawbut(g);
    }
    
    public boolean hastfs() {
        return this.editp;
    }
    
    public void didsend() {
        this.senddonep = false;
        super.butstr = "send";
        super.sp.repaint();
        super.mp.pause();
        this.sendingp = false;
        this.activatetext();
        super.mp.repaint();
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
    }
    
    public SendPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.myf = new Font("System", 0, 12);
        this.sendingp = false;
        this.endmsg = "";
        this.editp = false;
        this.flip = false;
        this.senddonep = false;
        if (this.bc == null) {
            this.bc = this.blend(Color.cyan, Color.black, 0.5f);
        }
    }
    
    public void activatetext() {
        final Rectangle bds = super.mp.bounds();
        this.calv = (int)(bds.height * 0.6f);
        if (this.editp) {
            return;
        }
        this.editp = true;
        super.mp.tf.setText(super.mp.gar.sendto);
        super.mp.tf.move(this.txtx = bds.width / 3 - 24, this.calv - 24);
        super.mp.pause();
        super.mp.tf.selectAll();
        super.mp.tf.requestFocus();
    }
    
    public void deactivatetext() {
        if (!this.editp) {
            return;
        }
        this.editp = false;
        super.mp.tf.move(1000, 1000);
        super.mp.gar.sendto = super.mp.tf.getText();
        super.mp.unpause();
    }
    
    public void goingto() {
        final Graphics g = super.mp.im2.getGraphics();
        g.setColor(Color.black);
        final Rectangle bds = super.mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        super.mp.gar.drawLeaves(g);
        super.mp.rendermsg();
        super.mp.gar.drawAsagaos(g);
        super.mp.rendermsg();
        super.mp.gar.renderpaint(g);
        super.mp.rendermsg();
        super.mp.getpage("text").redrawrough(g);
        this.activatetext();
        this.sendingp = false;
        super.butstr = super.mp.ca.str("6.1");
        super.mp.repaint();
    }
    
    public void leavingfrom() {
        this.senddonep = false;
        if (this.sendingp && !super.mp.senddonep()) {
            super.mp.sendcancel();
        }
        this.deactivatetext();
    }
    
    public void mousedown(final int x, final int y) {
        if (y > this.calv && this.editp) {
            this.cal.mymouse(x, y, true, super.mp.getGraphics());
        }
    }
    
    public void mouseup(final int x, final int y) {
        if (y > this.calv && this.editp) {
            this.cal.mymouse(x, y, false, super.mp.getGraphics());
        }
    }
    
    public void cstr(final Graphics g, final String s, final int x, final int y) {
        if (s == null) {
            return;
        }
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
    }
    
    public void redraw(final Graphics g) {
        super.redraw(g);
        super.bds = super.mp.bounds();
        final int bw = super.bds.width;
        final int bh = super.bds.height;
        if (this.senddonep) {
            this.endmsg = super.mp.gar.getwritemsgs();
            if (super.mp.gar.successp) {
                g.setColor(this.bc);
            }
            else {
                g.setColor(Color.darkGray);
            }
            g.fillRect(0, 0, bw, bh);
            g.setColor(Color.white);
            this.cstr(g, this.endmsg, bw / 2, bh / 2);
            if (super.mbutton) {
                this.didsend();
            }
            return;
        }
        if (this.sendingp) {
            if (super.mp.senddonep()) {
                super.butstr = super.mp.ca.str("6.3");
                this.sendingp = false;
                this.senddonep = true;
                super.sp.repaint();
            }
            g.drawImage(super.mp.im2, 0, 0, bw, bh, super.mp);
            final long t = System.currentTimeMillis();
            if (t - this.lastt > 500L) {
                this.lastt = t;
                this.flip = !this.flip;
            }
            g.setColor(this.flip ? Color.white : Color.red);
            this.cstr(g, super.mp.gar.sendstr, bw / 2, bh / 2);
            return;
        }
        final Rectangle bds;
        final Rectangle r = bds = super.bds;
        final int n = (int)(super.bds.height * 0.6f);
        bds.y = n;
        this.calv = n;
        r.height -= r.y;
        if (this.cal == null) {
            this.cal = new CalendarPart(r.x, r.y, r.width, r.height);
        }
        g.setColor(Color.lightGray);
        g.fillRect(0, 0, bw, bh);
        final int mw = (int)(bw * 0.4f);
        final int mh = (int)(bh * 0.4f);
        g.setColor(Color.darkGray);
        final int jx = (bw - mw) / 2;
        g.fillRect(jx, 32, mw, mh);
        g.setColor(Color.white);
        final int jy = 48;
        this.cstr(g, super.mp.ca.str("6.4"), jx + mw / 2, jy);
        this.cstr(g, super.mp.ca.str("6.5"), jx + mw / 2, jy + 16);
        this.cstr(g, super.mp.ca.str("6.6"), jx + mw / 2, jy + 32);
        g.drawImage(super.mp.im2, jx, 32, mw, mh, super.mp);
        g.setColor(Color.gray);
        g.drawRect(jx, 32, mw - 1, mh - 1);
        this.cal.paint(g);
        g.setFont(this.myf);
        g.setColor(Color.black);
        g.drawString(super.mp.ca.str("6.7"), this.txtx - g.getFontMetrics().stringWidth(super.mp.ca.str("6.7")) - 4, this.calv - 8);
        g.drawLine(0, 0, 0, bh);
        g.drawLine(bw - 1, 0, bw - 1, bh);
        g.drawLine(0, bh - 1, bw, bh - 1);
    }
}
