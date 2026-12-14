import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Event;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.util.Random;
import java.awt.Graphics;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class ScribbleCard extends Panel
{
    int x1;
    int y1;
    int x2;
    int y2;
    int xl;
    int yl;
    Orchid f;
    Graphics myrg;
    int cbt;
    int cbb;
    int cbl;
    int cbr;
    int cbw;
    int cbh;
    int npts;
    int[] xs;
    int[] ys;
    Random ran;
    
    public void CompactCurve() {
        int n = 0;
        int i = 0;
        double ang_count = 0.0;
        long dist_count = 0L;
        final int lastx = this.xs[this.npts - 1];
        final int lasty = this.ys[this.npts - 1];
        int prevx = this.xs[0];
        int prevy = this.ys[0];
        i = (n = 1);
        double last_ang = 0.0;
        int addx = prevx;
        int addy = prevy;
        while (i++ < this.npts) {
            final int newx = this.xs[i];
            final int newy = this.ys[i];
            final int dx = newx - prevx;
            final int dy = newy - prevy;
            final long cur_dist = dx * dx + dy * dy;
            dist_count += cur_dist;
            final double new_ang = Math.atan2(dy, dx);
            final double delta_ang = new_ang - last_ang;
            ang_count += delta_ang;
            if (Math.abs(ang_count) > 6.0 || dist_count > 20L) {
                dist_count = 0L;
                ang_count = 0.0;
                this.xs[n] = newx;
                this.ys[n] = newy;
                addx = newx;
                addy = newy;
                ++n;
            }
            prevx = newx;
            prevy = newy;
            last_ang = new_ang;
        }
        if (lastx != addx || lasty != addy) {
            this.xs[n] = lastx;
            this.ys[n] = lasty;
            ++n;
        }
        System.out.println("compaction:" + this.npts + " points to " + n + " points");
        this.npts = n;
    }
    
    public ScribbleCard(final Orchid ff) {
        this.myrg = null;
        this.npts = 0;
        this.xs = new int[128];
        this.ys = new int[128];
        this.ran = new Random();
        this.f = ff;
        this.setLayout(new BorderLayout());
    }
    
    public boolean handleEvent(final Event e) {
        switch (e.id) {
            case 501: {
                final Rectangle ar = this.myrg.getClipRect();
                if (ar.height != this.cbb - this.cbt) {
                    this.repaint();
                }
                this.npts = 0;
                this.x1 = e.x;
                this.y1 = e.y;
                this.xs[this.npts] = e.x - this.cbl;
                this.ys[this.npts++] = e.y - this.cbl;
                break;
            }
            case 506: {
                this.myrg.setColor(Color.black);
                if (e.x != this.x1 || e.y != this.y1) {
                    this.myrg.drawLine(this.x1, this.y1, e.x, e.y);
                    if (this.npts == this.xs.length) {
                        this.npts = this.xs.length - 1;
                    }
                    this.xs[this.npts] = e.x - this.cbl;
                    this.ys[this.npts++] = e.y - this.cbl;
                    this.x1 = e.x;
                    this.y1 = e.y;
                    break;
                }
                break;
            }
            case 502: {
                this.myrg.setColor(Color.black);
                if (this.npts > 1) {
                    this.f.messageAddStroke(this.xs, this.ys, (float)this.cbw, (float)this.cbh, this.npts);
                    break;
                }
                break;
            }
        }
        return true;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (this.myrg == null) {
            this.cbw = (int)(r.width * 0.75f);
            this.cbh = (int)(this.cbw / 1.414f);
            this.cbl = (r.width - this.cbw) / 2;
            this.cbt = (r.height - this.cbh) / 2;
            this.cbb = this.cbt + this.cbh;
            this.cbr = this.cbl + this.cbw;
        }
        if (this.myrg != null) {
            this.myrg.dispose();
            this.myrg = g.create();
        }
        else {
            this.myrg = g.create();
        }
        this.myrg.clipRect(this.cbl, this.cbt, this.cbr - this.cbl, this.cbb - this.cbt);
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.white);
        g.fillRect(this.cbl, this.cbt, this.cbr - this.cbl - 1, this.cbb - this.cbt - 1);
        g.setColor(Color.black);
        g.drawRect(this.cbl, this.cbt, this.cbr - this.cbl - 1, this.cbb - this.cbt - 1);
        g.drawLine(0, 0, r.width, 0);
        g.drawLine(0, r.height - 1, r.width, r.height - 1);
        g.setColor(Color.black);
        g.drawLine(this.cbl + 1, this.cbb, this.cbr, this.cbb);
        g.drawLine(this.cbr, this.cbb, this.cbr, this.cbt + 1);
        this.myrg.setColor(Color.black);
        this.f.messageDrawStrokes(this.myrg, this.cbl, this.cbt, this.cbw, this.cbh);
    }
    
    public void clear() {
        this.f.messageClearStrokes();
        this.repaint();
    }
}
