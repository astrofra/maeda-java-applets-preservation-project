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
    public long sleep = 20L;
    public int mx;
    public int my;
    public boolean mbutton = false;

    public void start() {
        if (this.engine == null) {
            this.engine = new Thread(this);
            this.engine.start();
            this.engine.setPriority(10);
        }
    }

    public void setpace(long l) {
        this.sleep = l;
    }

    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }

    public void run() {
        while (true) {
            Graphics graphics;
            if ((graphics = this.getGraphics()) != null) {
                this.redraw(graphics);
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

    public synchronized void redraw(Graphics graphics) {
    }

    public void hide() {
        this.engine.suspend();
        super.hide();
    }

    public void show() {
        this.engine.resume();
        super.show();
    }

    public boolean handleEvent(Event event) {
        switch (event.id) {
            case 501: 
            case 506: {
                this.mbutton = true;
                this.mx = event.x;
                this.my = event.y;
                break;
            }
            case 502: 
            case 503: {
                this.mbutton = false;
                this.mx = event.x;
                this.my = event.y;
            }
        }
        return super.handleEvent(event);
    }
}
