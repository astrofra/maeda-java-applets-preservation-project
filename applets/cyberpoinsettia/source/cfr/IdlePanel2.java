/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.Rectangle;

public class IdlePanel2
extends Panel
implements Runnable {
    Thread engine;
    boolean macp = false;
    boolean dragp = false;
    public long sleep = 10L;
    boolean pausep = false;
    boolean disableidlep = false;
    Image im;
    Graphics offg;
    Rectangle cb;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    public int mx;
    public int my;
    public boolean mbutton = false;

    public boolean pausedp() {
        return this.pausep;
    }

    public void prpause() {
    }

    public synchronized void pause() {
        this.disableidlep = true;
        this.prpause();
    }

    public synchronized void unpause() {
        this.disableidlep = false;
        this.prpause();
    }

    public boolean runningp() {
        if (this.engine == null) {
            return false;
        }
        return !this.pausep;
    }

    public void start() {
        this.engine = new Thread(this);
        this.engine.start();
        this.engine.setPriority(1);
        this.repaint();
    }

    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }

    public void run() {
        while (true) {
            Graphics g;
            if ((g = this.getGraphics()) != null && !this.disableidlep) {
                this.redraw(g);
            }
            try {
                Thread.sleep(this.sleep);
                continue;
            }
            catch (InterruptedException interruptedException) {
                this.stop();
                continue;
            }
            break;
        }
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        if (r.width > 0 && this.im == null) {
            this.cbw = r.width;
            this.cbh = r.height;
            this.cbx = this.cbw / 2 + 2;
            this.cby = this.cbh / 2;
        }
    }

    public synchronized void redraw(Graphics g) {
    }

    public void suspend() {
        System.out.println("**suspend request");
        this.pause();
    }

    public void resume() {
        System.out.println("**resume request " + this.pausep);
        this.unpause();
    }

    public void hide() {
        this.suspend();
        super.hide();
    }

    public void show() {
        this.resume();
        super.show();
    }

    public boolean handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                this.dragp = false;
                this.mbutton = true;
                this.mx = e.x;
                this.my = e.y;
                break;
            }
            case 506: {
                this.dragp = true;
                this.mbutton = true;
                this.mx = e.x;
                this.my = e.y;
                break;
            }
            case 502: 
            case 503: {
                this.dragp = false;
                this.mbutton = false;
                this.mx = e.x;
                this.my = e.y;
                break;
            }
        }
        return super.handleEvent(e);
    }
}
