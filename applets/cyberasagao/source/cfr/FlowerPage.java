/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Rectangle;

class FlowerPage
extends Page {
    Asagao myl = new Asagao(0, 0, 100, Color.red.getRGB(), 0.0f);

    public void deleteinfo() {
        if (this.mp.gar.asa.size() > 0) {
            this.mp.gar.asadelete();
        }
    }

    public void deleteone() {
        if (this.mp.gar.asa.size() > 0) {
            this.mp.gar.delete1asa();
        }
    }

    public FlowerPage(MainPanel m, StatusPanel s, String n, String d) {
        super(m, s, n, d);
    }

    public void calccols() {
        int i = 0;
        while (i < this.cols.length) {
            this.cols[i] = Color.getHSBColor((float)i / (float)this.cols.length, 1.0f, 1.0f);
            ++i;
        }
    }

    public void goingto() {
        System.out.println("goingto called");
        Graphics g = this.mp.im2.getGraphics();
        g.setColor(Color.black);
        Rectangle bds = this.mp.bounds();
        this.mp.rendermsg();
        g.fillRect(0, 0, bds.width, bds.height);
        this.mp.gar.drawLeaves(g);
        this.mp.rendermsg();
        this.mp.gar.drawAsagaos(g);
        this.calccols();
        this.statcol = this.cols[this.cols.length - 1];
        this.mp.unpause();
    }

    public void mousedown(int x, int y) {
    }

    public void mouseup(int x, int y) {
        this.myl.rad = 35 + (int)(this.mp.ran.nextFloat() * 30.0f);
        this.myl.color = this.statcol.getRGB();
        this.myl.x = x;
        this.myl.y = y;
        this.myl.rot = (float)((double)this.mp.ran.nextFloat() * Math.PI * 2.0 / 5.0);
        this.mp.gar.addAsagao(this.myl);
    }

    public void redraw(Graphics g) {
        super.redraw(g);
        this.bds = this.mp.bounds();
        Graphics g2 = this.mp.im2.getGraphics();
        this.mp.gar.drawNewAsagaos(g2);
        g.drawImage(this.mp.im2, 0, 0, this.mp);
        if (this == this.mp.curp) {
            g.setColor(this.statcol);
            g.drawLine(this.mx, 1, this.mx, this.bds.height - 1);
            g.drawLine(1, this.my, this.bds.width - 1, this.my);
        }
    }

    public void drawstat(Event ev, Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }
}
