/*
 * Decompiled with CFR 0.152.
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;
import java.util.Random;

class ScribbleCard
extends Panel {
    int x1;
    int y1;
    int x2;
    int y2;
    int xl;
    int yl;
    Orchid f;
    Graphics myrg = null;
    int cbt;
    int cbb;
    int cbl;
    int cbr;
    int cbw;
    int cbh;
    int npts = 0;
    int[] xs = new int[128];
    int[] ys = new int[128];
    Random ran = new Random();

    public void CompactCurve() {
        int n = 0;
        int i = 0;
        double ang_count = 0.0;
        long dist_count = 0L;
        int lastx = this.xs[this.npts - 1];
        int lasty = this.ys[this.npts - 1];
        int prevx = this.xs[0];
        int prevy = this.ys[0];
        i = 1;
        n = 1;
        double last_ang = 0.0;
        int addx = prevx;
        int addy = prevy;
        while (i++ < this.npts) {
            int newx = this.xs[i];
            int newy = this.ys[i];
            int dx = newx - prevx;
            int dy = newy - prevy;
            long cur_dist = dx * dx + dy * dy;
            double new_ang = Math.atan2(dy, dx);
            double delta_ang = new_ang - last_ang;
            if (Math.abs(ang_count += delta_ang) > 6.0 || (dist_count += cur_dist) > 20L) {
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

    public ScribbleCard(Orchid ff) {
        this.f = ff;
        this.setLayout(new BorderLayout());
    }

    public boolean handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                Rectangle ar = this.myrg.getClipRect();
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
                if (e.x == this.x1 && e.y == this.y1) break;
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
            case 502: {
                this.myrg.setColor(Color.black);
                if (this.npts <= 1) break;
                this.f.messageAddStroke(this.xs, this.ys, this.cbw, this.cbh, this.npts);
                break;
            }
        }
        return true;
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        if (this.myrg == null) {
            this.cbw = (int)((float)r.width * 0.75f);
            this.cbh = (int)((float)this.cbw / 1.414f);
            this.cbl = (r.width - this.cbw) / 2;
            this.cbt = (r.height - this.cbh) / 2;
            this.cbb = this.cbt + this.cbh;
            this.cbr = this.cbl + this.cbw;
        }
        if (this.myrg != null) {
            this.myrg.dispose();
            this.myrg = g.create();
        } else {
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

