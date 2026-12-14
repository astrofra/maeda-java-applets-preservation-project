import java.awt.Event;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class ggg99panel extends IdlePanel3
{
    public Vector v;
    boolean lastmb;
    boolean capturep;
    boolean initp;
    boolean clearp;
    
    public ggg99panel() {
        this.v = new Vector();
        this.lastmb = false;
        this.capturep = false;
        this.initp = false;
        this.clearp = false;
    }
    
    public void addc(final clockable c) {
        c.setautoclock(true);
        this.v.addElement(c);
    }
    
    public void clock() {
        final int t = (int)System.currentTimeMillis();
        extd.mx = super.mx * 4096 / super.cbw;
        extd.my = super.my * 4096 / super.cbh;
        extd.mb = (super.mbutton ? 4096 : 0);
        for (int i = 0; i < this.v.size(); ++i) {
            this.v.elementAt(i).clock(t, null);
        }
    }
    
    public boolean mouseUp(final Event ev, final int x, final int y) {
        this.capturep = true;
        return super.mouseUp(ev, x, y);
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        this.clearp = true;
        this.initp = true;
        return super.mouseDown(ev, x, y);
    }
}
