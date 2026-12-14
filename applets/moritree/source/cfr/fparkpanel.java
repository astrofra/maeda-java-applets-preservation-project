/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Panel;
import java.util.Random;

public class fparkpanel
extends IdlePanel3 {
    tg2 tg;
    img jm;
    static Graphics curg;
    static Panel dummy;
    pxg px;
    static Random ran;

    static {
        ran = new Random();
    }

    public fparkpanel(Applet a) {
        super(a);
        dummy = new Panel();
    }

    public static img getim(String s) {
        MediaTracker mt = new MediaTracker(IdlePanel3.app);
        Image im = IdlePanel3.app.getImage(IdlePanel3.app.getCodeBase(), s);
        mt.addImage(im, 0);
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading " + s);
            return null;
        }
        mt.removeImage(im, 0);
        return new img(im, im.getWidth(IdlePanel3.app), im.getHeight(IdlePanel3.app), IdlePanel3.onepanel);
    }

    public boolean mouseDown(Event ev, int x, int y) {
        super.mouseDown(ev, x, y);
        return true;
    }

    static int myr(int p) {
        return (int)((float)p * ran.nextFloat() + 0.5f);
    }

    static int mynpr(int p) {
        return (int)((float)(p * 2) * ran.nextFloat() - (float)p);
    }

    public int myrw() {
        return (int)((float)(this.cbw * 2) * ran.nextFloat()) - this.cbw / 2;
    }

    public int myrh() {
        return (int)((float)(this.cbh * 2) * ran.nextFloat()) - this.cbh / 2;
    }

    public synchronized void redraw(Graphics gv) {
        String s;
        int d = 5;
        long t = System.currentTimeMillis();
        Graphics g = this.offg;
        curg = gv;
        if (this.tg == null) {
            this.px = new pxg8(this.cbw, this.cbh, this);
            this.px.setrgb(128, 128, 128);
            this.px.fillRect(24, 64, 180, 30);
            this.requestFocus();
            this.tg = new tg2(gv, IdlePanel3.app, this, "Arial", this.cbw, this.cbh);
            this.tg.newpage("main", Color.white);
            tgpage mainpg = this.tg.curpage;
            moritree tt = new moritree(this.px, gv, this.cbw, this.cbh);
            this.tg.mkcustom(tt);
            this.tg.setnoautotransit();
            mainpg.internalrefreshp = true;
            mainpg.whenclosenotifyp = true;
            this.tg.setpage("main");
        }
        if (this.tg.curpage.erasebackp) {
            g.setColor(this.tg.curpage.bg);
            g.fillRect(0, 0, this.cbw, this.cbh);
        }
        this.tg.draw(g, this.mx, this.my, this.mbutton, this.mk, t);
        this.mk = 0;
        if (!this.tg.curpage.internalrefreshp) {
            gv.drawImage(this.im, 0, 0, this);
        } else {
            this.px.draw(gv, 0, 0);
        }
        if (this.mbutton && (s = this.tg.getmsg()) != null) {
            if (s.equals("fontpark_open")) {
                this.tg.setpage("fontpark_open");
            } else if (this.tg.pageexistsp(s)) {
                this.tg.transit2(s);
            }
        }
    }
}

