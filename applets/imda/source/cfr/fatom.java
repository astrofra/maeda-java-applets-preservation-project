/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;

public class fatom {
    int sx;
    int sy;
    int sz;
    int ex;
    int ey;
    int ez;
    public int cx;
    public int cy;
    public int cz;
    long t = -1L;
    public fatom trigfa;
    long dur0;
    long trig0;
    long dur;
    long trig;
    long localnt;
    boolean permission_to_startp = false;
    int dims = 1;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    int motiontype = 4;
    public static final int TERMINAL = 0;
    public static final int REWIND = 1;
    public static final int ROUNDTRIP = 2;
    public static final int SINGLEROUNDTRIP = 3;
    public static final int CYCLE_TERMINAL = 4;
    int endtype;
    long trigcycle;
    long tcycle = -1L;
    boolean onwaybackp = false;
    float efloata;
    float efloatb;

    public fatom() {
    }

    public fatom(int x1, int y1, int x2, int y2) {
        this.setposition(x1, y1, x2, y2);
    }

    public void setposition(int x1, int y1, int x2, int y2) {
        this.dims = 2;
        this.cx = this.sx = x1;
        this.cy = this.sy = y1;
        this.ex = x2;
        this.ey = y2;
        this.t = -1L;
    }

    public fatom(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.setposition(x1, y1, z1, x2, y2, z2);
    }

    public void setposition(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.dims = 3;
        this.cx = this.sx = x1;
        this.cy = this.sy = y1;
        this.ex = x2;
        this.ey = y2;
        this.cz = this.sz = z1;
        this.ez = z2;
        this.t = -1L;
    }

    public fatom(int x1, int x2) {
        this.setposition(x1, x2);
    }

    public void setdur(long d) {
        this.dur = this.dur0 = d;
    }

    public void settrig(long d) {
        this.trig = this.trig0 = d;
    }

    public void setposition(int x1, int x2) {
        this.dims = 1;
        this.cx = this.sx = x1;
        this.ex = x2;
        this.t = -1L;
    }

    public void setmotiontype(int typ) {
        this.motiontype = typ;
    }

    public void setendtype(int nn) {
        this.endtype = nn;
    }

    public void rewind() {
        this.t = System.currentTimeMillis();
        this.onwaybackp = false;
        this.dur = this.dur0;
        this.trig = this.trig0;
    }

    public void setendtypecycle(long cyc, long trg) {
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

    public void doit(long mydur) {
        this.doit(mydur, 0L);
    }

    public void doit(long mydur, long mytrig) {
        this.doit();
        this.setdur(mydur);
        this.settrig(mytrig);
    }

    public void draw(Graphics g) {
        g.setColor(Color.red);
        g.fillOval(this.cx, this.cy, 8, 8);
    }

    public boolean finishedp() {
        if (this.t == -1L) {
            return false;
        }
        return this.endtype == 0 && this.localnt - (this.t + this.trig) >= this.dur;
    }

    public void clock(long nt) {
        long bot;
        long top;
        this.localnt = nt;
        if (this.endtype == 4 && this.t == -1L) {
            if (this.tcycle == -1L) {
                this.tcycle = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - this.tcycle >= this.trigcycle) {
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
        if ((dt -= this.trig) >= this.dur) {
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
                    return;
                }
                default: {
                    return;
                }
            }
        }
        boolean tostartp = false;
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
            }
        }
        if (tostartp) {
            this.cx = (int)(top * (long)(this.sx - this.ex) / bot + (long)this.ex);
            if (this.dims > 1) {
                this.cy = (int)(top * (long)(this.sy - this.ey) / bot + (long)this.ey);
            }
            if (this.dims > 2) {
                this.cz = (int)(top * (long)(this.sz - this.ez) / bot + (long)this.ez);
                return;
            }
        } else {
            this.cx = (int)(top * (long)(this.ex - this.sx) / bot + (long)this.sx);
            if (this.dims > 1) {
                this.cy = (int)(top * (long)(this.ey - this.sy) / bot + (long)this.sy);
            }
            if (this.dims > 2) {
                this.cz = (int)(top * (long)(this.ez - this.sz) / bot + (long)this.sz);
            }
        }
    }

    public void efloat(float ia, float ib, int idur, int itrig) {
        this.setposition(0, 10000);
        this.doit(idur, itrig);
        this.efloata = ia;
        this.efloatb = ib;
    }

    public float fval() {
        this.clock(System.currentTimeMillis());
        float v = this.onwaybackp ? (float)(this.cx - this.sx) * (this.efloata - this.efloatb) / (float)(this.ex - this.sx) + this.efloatb : (float)(this.cx - this.sx) * (this.efloatb - this.efloata) / (float)(this.ex - this.sx) + this.efloata;
        return v;
    }
}
