import java.awt.Color;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class fatom
{
    int sx;
    int sy;
    int sz;
    int ex;
    int ey;
    int ez;
    public int cx;
    public int cy;
    public int cz;
    long t;
    public fatom trigfa;
    long dur0;
    long trig0;
    long dur;
    long trig;
    long localnt;
    boolean permission_to_startp;
    int dims;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    int motiontype;
    public static final int TERMINAL = 0;
    public static final int REWIND = 1;
    public static final int ROUNDTRIP = 2;
    public static final int SINGLEROUNDTRIP = 3;
    public static final int CYCLE_TERMINAL = 4;
    int endtype;
    long trigcycle;
    long tcycle;
    boolean onwaybackp;
    float efloata;
    float efloatb;
    
    public fatom() {
        this.t = -1L;
        this.permission_to_startp = false;
        this.dims = 1;
        this.motiontype = 4;
        this.tcycle = -1L;
        this.onwaybackp = false;
    }
    
    public fatom(final int x1, final int y1, final int x2, final int y2) {
        this.t = -1L;
        this.permission_to_startp = false;
        this.dims = 1;
        this.motiontype = 4;
        this.tcycle = -1L;
        this.onwaybackp = false;
        this.setposition(x1, y1, x2, y2);
    }
    
    public void setposition(final int x1, final int y1, final int x2, final int y2) {
        this.dims = 2;
        this.sx = x1;
        this.cx = x1;
        this.sy = y1;
        this.cy = y1;
        this.ex = x2;
        this.ey = y2;
        this.t = -1L;
    }
    
    public fatom(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        this.t = -1L;
        this.permission_to_startp = false;
        this.dims = 1;
        this.motiontype = 4;
        this.tcycle = -1L;
        this.onwaybackp = false;
        this.setposition(x1, y1, z1, x2, y2, z2);
    }
    
    public void setposition(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        this.dims = 3;
        this.sx = x1;
        this.cx = x1;
        this.sy = y1;
        this.cy = y1;
        this.ex = x2;
        this.ey = y2;
        this.sz = z1;
        this.cz = z1;
        this.ez = z2;
        this.t = -1L;
    }
    
    public fatom(final int x1, final int x2) {
        this.t = -1L;
        this.permission_to_startp = false;
        this.dims = 1;
        this.motiontype = 4;
        this.tcycle = -1L;
        this.onwaybackp = false;
        this.setposition(x1, x2);
    }
    
    public void setdur(final long d) {
        this.dur0 = d;
        this.dur = d;
    }
    
    public void settrig(final long d) {
        this.trig0 = d;
        this.trig = d;
    }
    
    public void setposition(final int x1, final int x2) {
        this.dims = 1;
        this.sx = x1;
        this.cx = x1;
        this.ex = x2;
        this.t = -1L;
    }
    
    public void setmotiontype(final int typ) {
        this.motiontype = typ;
    }
    
    public void setendtype(final int nn) {
        this.endtype = nn;
    }
    
    public void rewind() {
        this.t = System.currentTimeMillis();
        this.onwaybackp = false;
        this.dur = this.dur0;
        this.trig = this.trig0;
    }
    
    public void setendtypecycle(final long cyc, final long trg) {
        this.trigcycle = cyc;
        this.dur = cyc;
        this.endtype = 4;
        this.trig = trg;
    }
    
    public void roundtrip() {
        this.cx = this.ex;
        this.cy = this.ey;
        this.cz = this.ez;
        this.ex = this.sx;
        this.ey = this.sy;
        this.ez = this.sz;
        this.sx = this.cx;
        this.sy = this.cy;
        this.sz = this.cz;
        this.t = System.currentTimeMillis();
        this.onwaybackp = !this.onwaybackp;
    }
    
    public void doit() {
        this.onwaybackp = false;
        this.t = System.currentTimeMillis();
    }
    
    public void doit(final long mydur) {
        this.doit(mydur, 0L);
    }
    
    public void doit(final long mydur, final long mytrig) {
        this.doit();
        this.setdur(mydur);
        this.settrig(mytrig);
    }
    
    public void draw(final Graphics g) {
        g.setColor(Color.red);
        g.fillOval(this.cx, this.cy, 8, 8);
    }
    
    public boolean finishedp() {
        return this.t != -1L && this.endtype == 0 && this.localnt - (this.t + this.trig) >= this.dur;
    }
    
    public void clock(final long nt) {
        this.localnt = nt;
        if (this.endtype == 4 && this.t == -1L) {
            if (this.tcycle == -1L) {
                this.tcycle = System.currentTimeMillis();
            }
            else if (System.currentTimeMillis() - this.tcycle >= this.trigcycle) {
                this.doit();
            }
        }
        if (this.trigfa != null && !this.trigfa.finishedp()) {
            return;
        }
        if (this.t == -1L) {
            this.cx = this.sx;
            this.cy = this.sy;
            this.cz = this.sz;
            return;
        }
        long dt = nt - this.t;
        if (dt <= this.trig) {
            this.cx = this.sx;
            this.cy = this.sy;
            this.cz = this.sz;
            return;
        }
        dt -= this.trig;
        if (dt >= this.dur) {
            this.cx = this.ex;
            this.cy = this.ey;
            this.cz = this.ez;
            switch (this.endtype) {
                case 2: {
                    this.roundtrip();
                    return;
                }
                case 1: {
                    this.rewind();
                    return;
                }
                case 4: {
                    this.tcycle = -1L;
                    this.t = -1L;
                    return;
                }
                case 3: {
                    if (this.onwaybackp) {
                        this.roundtrip();
                        this.t = -1L;
                        return;
                    }
                    System.out.println("singleround return");
                    this.roundtrip();
                    this.onwaybackp = true;
                    this.trig = 0L;
                }
            }
        }
        else {
            boolean tostartp = false;
            long top = 0L;
            long bot = 0L;
            switch (this.motiontype) {
                case 2: {
                    dt = this.dur - dt;
                    top = dt * dt;
                    bot = this.dur * this.dur;
                    tostartp = true;
                    break;
                }
                case 3: {
                    top = dt * dt;
                    bot = this.dur * this.dur;
                    break;
                }
                case 4: {
                    dt = this.dur - dt;
                    top = dt * dt * dt;
                    bot = this.dur * this.dur * this.dur;
                    tostartp = true;
                    break;
                }
                case 5: {
                    top = dt * dt * dt;
                    bot = this.dur * this.dur * this.dur;
                    break;
                }
                default: {
                    top = dt;
                    bot = this.dur;
                    break;
                }
            }
            if (tostartp) {
                this.cx = (int)(top * (this.sx - this.ex) / bot + this.ex);
                if (this.dims > 1) {
                    this.cy = (int)(top * (this.sy - this.ey) / bot + this.ey);
                }
                if (this.dims > 2) {
                    this.cz = (int)(top * (this.sz - this.ez) / bot + this.ez);
                }
            }
            else {
                this.cx = (int)(top * (this.ex - this.sx) / bot + this.sx);
                if (this.dims > 1) {
                    this.cy = (int)(top * (this.ey - this.sy) / bot + this.sy);
                }
                if (this.dims > 2) {
                    this.cz = (int)(top * (this.ez - this.sz) / bot + this.sz);
                }
            }
        }
    }
    
    public void efloat(final float ia, final float ib, final int idur, final int itrig) {
        this.setposition(0, 10000);
        this.doit(idur, itrig);
        this.efloata = ia;
        this.efloatb = ib;
    }
    
    public float fval() {
        this.clock(System.currentTimeMillis());
        float v;
        if (this.onwaybackp) {
            v = (this.cx - this.sx) * (this.efloata - this.efloatb) / (this.ex - this.sx) + this.efloatb;
        }
        else {
            v = (this.cx - this.sx) * (this.efloatb - this.efloata) / (this.ex - this.sx) + this.efloata;
        }
        return v;
    }
}
