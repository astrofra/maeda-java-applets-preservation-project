import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class clockable
{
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
    static Vector autov;
    boolean autoclockedp;
    int evalue;
    int value;
    int[] xlate;
    int nxlate;
    
    static {
        clockable.autov = new Vector();
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public clockable() {
        this.autoclockedp = false;
        this.xlate = null;
        final int n = 0;
        this.evalue = n;
        this.value = n;
    }
    
    public void ac() {
        this.setautoclock(true);
    }
    
    public void setautoclock(final boolean v) {
        this.autoclockedp = v;
        if (v) {
            clockable.autov.addElement(this);
        }
        else {
            clockable.autov.removeElement(this);
        }
    }
    
    public void clockxlate() {
        if (this.xlate != null) {
            this.evalue = this.xlate[this.value * this.nxlate / 4096];
        }
        else {
            this.evalue = this.value;
        }
    }
    
    public void setxlate(final int[] x, final int n) {
        this.xlate = x;
        this.nxlate = n;
    }
    
    public void clock(final long t, final GsOT ot) {
    }
    
    public float getf() {
        return this.evalue / 4096.0f;
    }
    
    public float getfpn() {
        return (this.evalue - 2048) / 2048.0f;
    }
    
    public void clkcheck(final clockable c, final long t, final GsOT ot) {
        if (!c.autoclockedp) {
            c.clock(t, ot);
        }
    }
    
    static void idle(final long t, final GsOT ot) {
        for (int n = clockable.autov.size(), i = 0; i < n; ++i) {
            final clockable c = clockable.autov.elementAt(i);
            c.clock(t, ot);
        }
    }
}
