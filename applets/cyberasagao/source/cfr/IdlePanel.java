/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;

public class IdlePanel
extends Panel
implements Runnable {
    Thread engine;
    boolean macp = false;
    boolean dragp = false;
    public long sleep = 10L;
    boolean pausep = false;
    boolean disableidlep = false;
    public int mx;
    public int my;
    public boolean mbutton = false;

    public boolean pausedp() {
        return this.pausep;
    }

    public void prpause() {
        System.out.println("pauseplay............. " + (this.disableidlep ? "PAUSEDP" : "PLAY"));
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
        System.out.println("**start");
        System.out.println(this.engine == null);
        System.out.println("blah");
        System.out.println("starting thread");
        this.engine = new Thread(this);
        this.engine.start();
        this.engine.setPriority(1);
        System.out.println("*** engine is " + this.engine.isAlive());
        this.repaint();
    }

    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            System.out.println("**stopping thread");
            this.engine.stop();
            this.engine = null;
            System.out.println(this.engine);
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

    public synchronized void redraw(Graphics g) {
    }

    public void suspend() {
        System.out.println("**suspend request");
        if (this.pausep) {
            return;
        }
        this.pausep = true;
        if (this.macp) {
            this.stop();
            return;
        }
        this.engine.suspend();
    }

    public void resume() {
        System.out.println("**resume request " + this.pausep);
        if (!this.pausep) {
            return;
        }
        this.pausep = false;
        System.out.println("*** here");
        if (this.macp) {
            this.start();
            return;
        }
        this.engine.resume();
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
