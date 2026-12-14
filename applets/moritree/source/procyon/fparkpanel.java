import java.awt.Color;
import java.awt.Event;
import java.awt.Image;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.applet.Applet;
import java.util.Random;
import java.awt.Panel;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class fparkpanel extends IdlePanel3
{
    tg2 tg;
    img jm;
    static Graphics curg;
    static Panel dummy;
    pxg px;
    static Random ran;
    
    static {
        fparkpanel.ran = new Random();
    }
    
    public fparkpanel(final Applet a) {
        super(a);
        fparkpanel.dummy = new Panel();
    }
    
    public static img getim(final String s) {
        final MediaTracker mt = new MediaTracker(IdlePanel3.app);
        final Image im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s);
        mt.addImage(im, 0);
        try {
            mt.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading " + s);
            return null;
        }
        mt.removeImage(im, 0);
        return new img(im, im.getWidth(IdlePanel3.app), im.getHeight(IdlePanel3.app), IdlePanel3.onepanel);
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        super.mouseDown(ev, x, y);
        return true;
    }
    
    static int myr(final int p) {
        return (int)(p * fparkpanel.ran.nextFloat() + 0.5f);
    }
    
    static int mynpr(final int p) {
        return (int)(p * 2 * fparkpanel.ran.nextFloat() - p);
    }
    
    public int myrw() {
        return (int)(super.cbw * 2 * fparkpanel.ran.nextFloat()) - super.cbw / 2;
    }
    
    public int myrh() {
        return (int)(super.cbh * 2 * fparkpanel.ran.nextFloat()) - super.cbh / 2;
    }
    
    public synchronized void redraw(final Graphics gv) {
        final int d = 5;
        final long t = System.currentTimeMillis();
        final Graphics g = super.offg;
        fparkpanel.curg = gv;
        if (this.tg == null) {
            (this.px = new pxg8(super.cbw, super.cbh, this)).setrgb(128, 128, 128);
            this.px.fillRect(24, 64, 180, 30);
            this.requestFocus();
            (this.tg = new tg2(gv, IdlePanel3.app, this, "Arial", super.cbw, super.cbh)).newpage("main", Color.white);
            final tgpage mainpg = this.tg.curpage;
            final moritree tt = new moritree(this.px, gv, super.cbw, super.cbh);
            this.tg.mkcustom(tt);
            this.tg.setnoautotransit();
            mainpg.internalrefreshp = true;
            mainpg.whenclosenotifyp = true;
            this.tg.setpage("main");
        }
        if (this.tg.curpage.erasebackp) {
            g.setColor(this.tg.curpage.bg);
            g.fillRect(0, 0, super.cbw, super.cbh);
        }
        this.tg.draw(g, super.mx, super.my, super.mbutton, super.mk, t);
        super.mk = 0;
        if (!this.tg.curpage.internalrefreshp) {
            gv.drawImage(super.im, 0, 0, this);
        }
        else {
            this.px.draw(gv, 0, 0);
        }
        final String s;
        if (super.mbutton && (s = this.tg.getmsg()) != null) {
            if (s.equals("fontpark_open")) {
                this.tg.setpage("fontpark_open");
            }
            else if (this.tg.pageexistsp(s)) {
                this.tg.transit2(s);
            }
        }
    }
}
