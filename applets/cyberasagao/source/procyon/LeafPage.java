import java.awt.image.ImageObserver;
import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Color;
import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

class LeafPage extends Page
{
    Leaf myl;
    Random ran;
    Color backc;
    Color backc2;
    int marg;
    int marg2;
    Color backc3;
    
    public void deleteinfo() {
        if (super.mp.gar.lef.size() > 0) {
            super.mp.gar.lefdelete();
        }
    }
    
    public void deleteone() {
        if (super.mp.gar.lef.size() > 0) {
            super.mp.gar.delete1leaf();
        }
    }
    
    public void goingto() {
        this.calccols();
        super.statcol = super.cols[3];
        super.mp.unpause();
        super.mp.rendermsg();
        final Graphics g2 = super.mp.im2.getGraphics();
        g2.setColor(Color.black);
        final Rectangle bds = super.mp.bounds();
        g2.fillRect(0, 0, bds.width, bds.height);
        super.mp.gar.drawLeaves(g2);
    }
    
    public LeafPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.myl = new Leaf(0, 0, 100, Color.green.getRGB(), 0.0f);
        this.ran = new Random();
        this.backc2 = new Color(149, 227, 244);
        this.marg = 12;
        this.marg2 = this.marg * 2;
    }
    
    public void calccols() {
        for (int i = 0; i < super.cols.length; ++i) {
            super.cols[i] = this.blend(this.blend(Color.green, Color.black, 0.4f), this.blend(Color.green, Color.yellow, 0.5f), i / (float)(super.cols.length - 1));
        }
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }
    
    public void mousedown(final int x, final int y) {
    }
    
    public void mouseup(final int x, final int y) {
        this.myl.x = x;
        this.myl.y = y;
        this.myl.rad = 80 + (int)(this.ran.nextFloat() * 60.0f);
        this.myl.color = super.statcol.getRGB();
        this.myl.rot = this.ran.nextFloat() * 360.0f;
        super.mp.gar.addLeaf(this.myl);
    }
    
    public void redraw(final Graphics g) {
        super.redraw(g);
        if (this.backc == null) {
            this.backc = this.blend(Color.blue, this.blend(Color.black, Color.white, 0.05f), 0.05f);
        }
        if (this.backc3 == null) {
            this.backc3 = this.blend(this.backc, this.backc2, 0.5f);
        }
        super.bds = super.mp.bounds();
        final Graphics g2 = super.mp.im2.getGraphics();
        super.mp.gar.drawNewLeaves(g2);
        g.drawImage(super.mp.im2, 0, 0, super.mp);
        if (this == super.mp.curp) {
            g.setColor(super.statcol);
            g.drawLine(super.mx, 1, super.mx, super.bds.height - 1);
            g.drawLine(1, super.my, super.bds.width - 1, super.my);
        }
    }
}
