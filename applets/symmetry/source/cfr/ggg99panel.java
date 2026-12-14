/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Event;
import java.util.Vector;

public class ggg99panel
extends IdlePanel3 {
    public Vector v = new Vector();
    boolean lastmb = false;
    boolean capturep = false;
    boolean initp = false;
    boolean clearp = false;

    public void addc(clockable c) {
        c.setautoclock(true);
        this.v.addElement(c);
    }

    public void clock() {
        int t = (int)System.currentTimeMillis();
        extd.mx = this.mx * 4096 / this.cbw;
        extd.my = this.my * 4096 / this.cbh;
        extd.mb = this.mbutton ? 4096 : 0;
        int i = 0;
        while (i < this.v.size()) {
            ((clockable)this.v.elementAt(i)).clock(t, null);
            ++i;
        }
    }

    public boolean mouseUp(Event ev, int x, int y) {
        this.capturep = true;
        return super.mouseUp(ev, x, y);
    }

    public boolean mouseDown(Event ev, int x, int y) {
        this.clearp = true;
        this.initp = true;
        return super.mouseDown(ev, x, y);
    }
}

