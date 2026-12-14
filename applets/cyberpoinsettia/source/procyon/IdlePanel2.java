import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class IdlePanel2 extends Panel implements Runnable
{
    Thread engine;
    boolean macp;
    boolean dragp;
    public long sleep;
    boolean pausep;
    boolean disableidlep;
    Image im;
    Graphics offg;
    Rectangle cb;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    public int mx;
    public int my;
    public boolean mbutton;
    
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
        return this.engine != null && !this.pausep;
    }
    
    public void start() {
        (this.engine = new Thread(this)).start();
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
            final Graphics g = this.getGraphics();
            if (g != null && !this.disableidlep) {
                this.redraw(g);
            }
            try {
                Thread.sleep(this.sleep);
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (r.width > 0 && this.im == null) {
            this.cbw = r.width;
            this.cbh = r.height;
            this.cbx = this.cbw / 2 + 2;
            this.cby = this.cbh / 2;
        }
    }
    
    public synchronized void redraw(final Graphics g) {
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
    
    public boolean handleEvent(final Event e) {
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
    
    public IdlePanel2() {
        this.macp = false;
        this.dragp = false;
        this.sleep = 10L;
        this.pausep = false;
        this.disableidlep = false;
        this.mbutton = false;
    }
}
