/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

class LeafPage
extends Page {
    Leaf myl = new Leaf(0, 0, 100, Color.green.getRGB(), 0.0f);
    Random ran = new Random();
    Color backc;
    Color backc2 = new Color(149, 227, 244);
    int marg = 12;
    int marg2 = this.marg * 2;
    Color backc3;

    public void deleteinfo() {
        if (this.mp.gar.lef.size() > 0) {
            this.mp.gar.lefdelete();
        }
    }

    public void deleteone() {
        if (this.mp.gar.lef.size() > 0) {
            this.mp.gar.delete1leaf();
        }
    }

    public void goingto() {
        this.calccols();
        this.statcol = this.cols[3];
        this.mp.unpause();
        this.mp.rendermsg();
        Graphics g2 = this.mp.im2.getGraphics();
        g2.setColor(Color.black);
        Rectangle bds = this.mp.bounds();
        g2.fillRect(0, 0, bds.width, bds.height);
        this.mp.gar.drawLeaves(g2);
    }

    public LeafPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void calccols() {
        int i = 0;
        while (i < this.cols.length) {
            this.cols[i] = this.blend(this.blend(Color.green, Color.black, 0.4f), this.blend(Color.green, Color.yellow, 0.5f), (float)i / (float)(this.cols.length - 1));
            ++i;
        }
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }

    public void mousedown(int x, int y) {
    }

    public void mouseup(int x, int y) {
        this.myl.x = x;
        this.myl.y = y;
        this.myl.rad = 80 + (int)(this.ran.nextFloat() * 60.0f);
        this.myl.color = this.statcol.getRGB();
        this.myl.rot = this.ran.nextFloat() * 360.0f;
        this.mp.gar.addLeaf(this.myl);
    }

    public void redraw(Graphics g) {
        super.redraw(g);
        if (this.backc == null) {
            this.backc = this.blend(Color.blue, this.blend(Color.black, Color.white, 0.05f), 0.05f);
        }
        if (this.backc3 == null) {
            this.backc3 = this.blend(this.backc, this.backc2, 0.5f);
        }
        this.bds = this.mp.bounds();
        Graphics g2 = this.mp.im2.getGraphics();
        this.mp.gar.drawNewLeaves(g2);
        g.drawImage(this.mp.im2, 0, 0, this.mp);
        if (this == this.mp.curp) {
            g.setColor(this.statcol);
            g.drawLine(this.mx, 1, this.mx, this.bds.height - 1);
            g.drawLine(1, this.my, this.bds.width - 1, this.my);
        }
    }
}
