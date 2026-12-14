import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class FlowerPage extends Page
{
    Asagao myl;
    
    public void deleteinfo() {
        if (super.mp.gar.asa.size() > 0) {
            super.mp.gar.asadelete();
        }
    }
    
    public void deleteone() {
        if (super.mp.gar.asa.size() > 0) {
            super.mp.gar.delete1asa();
        }
    }
    
    public FlowerPage(final MainPanel m, final StatusPanel s, final String n, final String d) {
        super(m, s, n, d);
        this.myl = new Asagao(0, 0, 100, Color.red.getRGB(), 0.0f);
    }
    
    public void calccols() {
        for (int i = 0; i < super.cols.length; ++i) {
            super.cols[i] = Color.getHSBColor(i / (float)super.cols.length, 1.0f, 1.0f);
        }
    }
    
    public void goingto() {
        System.out.println("goingto called");
        final Graphics g = super.mp.im2.getGraphics();
        g.setColor(Color.black);
        final Rectangle bds = super.mp.bounds();
        super.mp.rendermsg();
        g.fillRect(0, 0, bds.width, bds.height);
        super.mp.gar.drawLeaves(g);
        super.mp.rendermsg();
        super.mp.gar.drawAsagaos(g);
        this.calccols();
        super.statcol = super.cols[super.cols.length - 1];
        super.mp.unpause();
    }
    
    public void mousedown(final int x, final int y) {
    }
    
    public void mouseup(final int x, final int y) {
        this.myl.rad = 35 + (int)(super.mp.ran.nextFloat() * 30.0f);
        this.myl.color = super.statcol.getRGB();
        this.myl.x = x;
        this.myl.y = y;
        this.myl.rot = (float)(super.mp.ran.nextFloat() * 3.141592653589793 * 2.0 / 5.0);
        super.mp.gar.addAsagao(this.myl);
    }
    
    public void redraw(final Graphics g) {
        super.redraw(g);
        super.bds = super.mp.bounds();
        final Graphics g2 = super.mp.im2.getGraphics();
        super.mp.gar.drawNewAsagaos(g2);
        g.drawImage(super.mp.im2, 0, 0, super.mp);
        if (this == super.mp.curp) {
            g.setColor(super.statcol);
            g.drawLine(super.mx, 1, super.mx, super.bds.height - 1);
            g.drawLine(1, super.my, super.bds.width - 1, super.my);
        }
    }
    
    public void drawstat(final Event ev, final Graphics g) {
        super.drawstat(ev, g);
        this.drawcolstat(g);
    }
}
