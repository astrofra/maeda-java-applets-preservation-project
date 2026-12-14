import java.awt.Event;
import java.awt.Graphics;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class IdlePanel extends Panel implements Runnable
{
    Thread engine;
    public long sleep;
    public int mx;
    public int my;
    public boolean mbutton;
    
    public void start() {
        if (this.engine == null) {
            (this.engine = new Thread(this)).start();
            this.engine.setPriority(10);
        }
    }
    
    public void setpace(final long sleep) {
        this.sleep = sleep;
    }
    
    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }
    
    public void run() {
        while (true) {
            final Graphics graphics = this.getGraphics();
            if (graphics != null) {
                this.redraw(graphics);
            }
            try {
                Thread.sleep(this.sleep);
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public synchronized void redraw(final Graphics graphics) {
    }
    
    public void hide() {
        this.engine.suspend();
        super.hide();
    }
    
    public void show() {
        this.engine.resume();
        super.show();
    }
    
    public boolean handleEvent(final Event evt) {
        switch (evt.id) {
            case 501:
            case 506: {
                this.mbutton = true;
                this.mx = evt.x;
                this.my = evt.y;
                break;
            }
            case 502:
            case 503: {
                this.mbutton = false;
                this.mx = evt.x;
                this.my = evt.y;
                break;
            }
        }
        return super.handleEvent(evt);
    }
    
    public IdlePanel() {
        this.sleep = 20L;
        this.mbutton = false;
    }
}
