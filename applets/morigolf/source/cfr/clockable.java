/*
 * Decompiled with CFR 0.152.
 */
import java.util.Vector;

public class clockable {
    static final int bt = 1;
    static final int bf = 0;
    static final int stLIN = 0;
    static final int stF = 1;
    static final int stF2 = 2;
    static final int stS = 3;
    static final int stS2 = 4;
    static final int cTrue = 0;
    static final int cFalse = 1;
    static final int cMask = 2;
    static final int cEq = 3;
    static final int cLt = 4;
    static final int cGt = 5;
    static final int cEqp = 6;
    static final int cLtp = 7;
    static final int cGtp = 8;
    static final int cUnknown = 9;
    static final int stDecay = -1;
    static final int stLo = 0;
    static final int stRise = 1;
    static final int stHi = 2;
    static final int LO = 0;
    static final int HI = 4096;
    static final int ONE = 4096;
    static Vector autov = new Vector();
    boolean autoclockedp = false;
    int evalue = 0;
    int value = 0;
    int[] xlate = null;
    int nxlate;

    public void sp(String s) {
        System.out.println(s);
    }

    public void ac() {
        this.setautoclock(true);
    }

    public void setautoclock(boolean v) {
        this.autoclockedp = v;
        if (v) {
            autov.addElement(this);
        } else {
            autov.removeElement(this);
        }
    }

    public void clockxlate() {
        this.evalue = this.xlate != null ? this.xlate[this.value * this.nxlate / 4096] : this.value;
    }

    public void setxlate(int[] x, int n) {
        this.xlate = x;
        this.nxlate = n;
    }

    public void clock(long t, GsOT ot) {
    }

    public float getf() {
        return (float)this.evalue / 4096.0f;
    }

    public float getfpn() {
        return (float)(this.evalue - 2048) / 2048.0f;
    }

    public void clkcheck(clockable c, long t, GsOT ot) {
        if (!c.autoclockedp) {
            c.clock(t, ot);
        }
    }

    static void idle(long t, GsOT ot) {
        int n = autov.size();
        int i = 0;
        while (i < n) {
            clockable c = (clockable)autov.elementAt(i);
            c.clock(t, ot);
            ++i;
        }
    }
}

