import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

class tgo2
{
    public int type;
    final int n = 7;
    public static final int JCENTER = 1;
    public static final int JLEFT = 0;
    public static final int JRIGHT = 2;
    public int justify;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    public static final int FASTEST_FASTUP_XSQ = 6;
    public static final int SLOWEST_SLOWDOWN_XSQ = 7;
    int motiontype;
    public static final int TERMINAL = 0;
    public static final int REWIND = 1;
    public static final int ROUNDTRIP = 2;
    public static final int SINGLEROUNDTRIP = 3;
    public static final int CYCLE_TERMINAL = 4;
    int endtype;
    public Image im;
    float[] vext;
    public boolean fontprimedp;
    public Font myf;
    public String str;
    public boolean disappearp;
    public boolean appearp;
    public boolean visiblep;
    public boolean staticp;
    long localnt;
    long dur0;
    long trig0;
    public long mask;
    public int[] vs;
    public int[] ve;
    public int[] vc;
    public boolean mouserectp;
    public boolean mouserectp0;
    public boolean mouserect0;
    public String mousemsg;
    public Color mouseoncol;
    public Color mouseoffcol;
    long dur;
    long trig;
    long dt;
    boolean firedp;
    long t;
    long trigcycle;
    long tcycle;
    boolean onwaybackp;
    public String s;
    public Image i;
    public int parentid;
    public long id;
    float tscale;
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public void printinfo() {
        String s = "...";
        switch (this.type) {
            case 0: {
                s += "line";
                break;
            }
            case 1: {
                s += "rect";
                break;
            }
            case 2: {
                s += "word";
                break;
            }
            case 3: {
                s += "text";
                break;
            }
            case 4: {
                s += "img";
                break;
            }
            default: {
                s += "unknown";
                break;
            }
        }
        s = s + " " + this.dur + ", " + this.trig;
        this.sp(s);
    }
    
    public int tlength() {
        return (int)(this.dur + this.trig);
    }
    
    public tgo2 createfrom(final tgo2 t, final long newid) {
        for (int i = 0; i < 7; ++i) {
            this.vs[i] = t.vs[i];
            this.ve[i] = t.ve[i];
            this.vc[i] = t.vc[i];
        }
        this.id = newid;
        this.mask = t.mask;
        this.fontprimedp = false;
        this.str = t.str;
        this.im = t.im;
        this.dur0 = t.dur0;
        this.trig0 = t.trig0;
        this.dur = t.dur;
        this.trig = t.trig;
        this.vext = t.vext;
        this.motiontype = t.motiontype;
        this.endtype = t.endtype;
        this.type = t.type;
        this.justify = t.justify;
        this.myf = t.myf;
        this.mouserectp = false;
        return this;
    }
    
    public void initmouserect(final boolean state) {
        this.mouserectp = state;
        this.mouserectp0 = true;
        this.mouserect0 = state;
    }
    
    public void setmsg(final String s) {
        this.mousemsg = s;
    }
    
    public void settype(final int ty) {
        this.type = ty;
    }
    
    public void semirewind() {
        this.t = System.currentTimeMillis();
        this.onwaybackp = false;
    }
    
    public void rewind() {
        this.t = System.currentTimeMillis();
        this.onwaybackp = false;
        this.dur = this.dur0;
        this.trig = this.trig0;
        if (this.mouserectp0) {
            this.mouserectp = this.mouserect0;
            if (!this.mouserect0) {
                this.staticp = true;
                this.setcol1(this.mouseoffcol);
                this.setcol2(this.mouseoffcol);
            }
        }
    }
    
    public void setdur(final long d) {
        this.dur0 = d;
        this.dur = d;
    }
    
    public void settrig(final long d) {
        this.trig0 = d;
        this.trig = d;
    }
    
    public void settext(final String s) {
        this.str = s;
    }
    
    public void setfont(final Font f) {
        this.myf = f;
    }
    
    public tgo2 setdisappear(final boolean d) {
        this.disappearp = d;
        return this;
    }
    
    public tgo2 seteph() {
        this.setappear(true);
        this.setdisappear(true);
        return this;
    }
    
    public tgo2 setstaticend() {
        this.setstatic();
        this.setpos1(this.getpos2());
        this.setpos3(this.getpos4());
        this.setcol1(this.getcol2());
        this.dur = 100L;
        this.trig = 0L;
        this.fontprimedp = false;
        this.visiblep = true;
        return this;
    }
    
    public tgo2 setstatic() {
        this.staticp = true;
        this.visiblep = true;
        return this;
    }
    
    public tgo2 setappear(final boolean d) {
        this.appearp = d;
        return this;
    }
    
    public void roundtrip() {
        for (int i = 0; i < 7; ++i) {
            this.vc[i] = this.ve[i];
            this.ve[i] = this.vs[i];
            this.vs[i] = this.vc[i];
        }
        this.t = System.currentTimeMillis();
        this.onwaybackp = !this.onwaybackp;
    }
    
    public void setcolor(final Graphics g) {
        g.setColor(new Color(this.vc[2], this.vc[3], this.vc[4]));
    }
    
    public tgo2 setmotiontype(final int typ) {
        this.motiontype = typ;
        return this;
    }
    
    public void setendtype(final int nn) {
        this.endtype = nn;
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
    
    public boolean finishedp() {
        return this.t != -1L && this.endtype == 0 && this.localnt - (this.t + this.trig) >= this.dur;
    }
    
    public tgo2() {
        this.motiontype = 5;
        this.fontprimedp = false;
        this.disappearp = false;
        this.appearp = false;
        this.visiblep = false;
        this.staticp = false;
        this.vs = new int[7];
        this.ve = new int[7];
        this.vc = new int[7];
        this.mouserectp = false;
        this.mouserectp0 = false;
        this.mouserect0 = false;
        this.mousemsg = "";
        this.mouseoncol = Color.lightGray;
        this.mouseoffcol = Color.darkGray;
        this.firedp = false;
        this.t = -1L;
        this.tcycle = -1L;
        this.onwaybackp = false;
        this.tscale = 1.0f;
        this.mask = 0L;
        this.t = -1L;
        this.trig = 0L;
    }
    
    public void settscale(final float f) {
        this.tscale = f;
        this.settimes(this.dur, this.trig);
    }
    
    public tgo2 settimes(long a, long b) {
        a *= (long)(double)this.tscale;
        b *= (long)(double)this.tscale;
        this.setdur(a);
        this.settrig(b);
        return this;
    }
    
    public void setpos1(final int x, final int y) {
        this.vs[0] = x;
        this.vs[1] = y;
        this.mask |= 0x1L;
        this.vc[0] = x;
        this.vc[1] = y;
    }
    
    public void setpos2(final int x, final int y) {
        this.ve[0] = x;
        this.ve[1] = y;
        this.mask |= 0x2L;
    }
    
    public void setcol1(final Color c1) {
        if (c1 != null) {
            this.vc[2] = (this.vs[2] = c1.getRed());
            this.vc[3] = (this.vs[3] = c1.getGreen());
            this.vc[4] = (this.vs[4] = c1.getBlue());
        }
    }
    
    public void setcol2(final Color c2) {
        if (c2 != null) {
            this.ve[2] = c2.getRed();
            this.ve[3] = c2.getGreen();
            this.ve[4] = c2.getBlue();
            this.mask |= 0x0L;
        }
    }
    
    public Color getcol1() {
        return new Color(this.vs[2], this.vs[3], this.vs[4]);
    }
    
    public Rectangle getbounds0() {
        return new Rectangle(this.vs[0], this.vs[1], this.vs[5] - this.vs[0], this.vs[6] - this.vs[1]);
    }
    
    public Color getcol2() {
        return new Color(this.ve[2], this.ve[3], this.ve[4]);
    }
    
    public Point getpos1() {
        return new Point(this.vs[0], this.vs[1]);
    }
    
    public Point getpos2() {
        return new Point(this.ve[0], this.ve[1]);
    }
    
    public void myon() {
        if (!this.mouserectp) {
            this.mouserectp = true;
            this.setcol1(this.mouseoffcol);
            this.setcol2(this.mouseoncol);
            this.setmotiontype(4);
            this.staticp = false;
            this.doit();
        }
    }
    
    public static double calcval1(long dt, final long idur, final int imotiontype) {
        boolean tostartp = false;
        double top = 0.0;
        double bot = 0.0;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                tostartp = true;
                break;
            }
            case 3: {
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                break;
            }
            case 4: {
                dt = idur - dt;
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                tostartp = true;
                break;
            }
            case 5: {
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                break;
            }
            default: {
                top = (double)dt;
                bot = (double)idur;
                break;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }
    
    public void myoff() {
        if (this.mouserectp) {
            this.mouserectp = false;
            this.setcol1(this.mouseoncol);
            this.setcol2(this.mouseoffcol);
            this.setmotiontype(4);
            this.staticp = false;
            this.doit();
        }
    }
    
    public void on() {
        this.myon();
    }
    
    public void off() {
        this.myoff();
    }
    
    public Point getpos3() {
        return new Point(this.vs[5], this.vs[6]);
    }
    
    public Point getpos4() {
        return new Point(this.ve[5], this.ve[6]);
    }
    
    public void setcol(final Color c1, final Color c2) {
        this.setcol1(c1);
        this.setcol2(c2);
    }
    
    public void setpos1(final Point pt) {
        this.setpos1(pt.x, pt.y);
    }
    
    public void setpos2(final Point pt) {
        this.setpos2(pt.x, pt.y);
    }
    
    public void setpos3(final Point pt) {
        this.setpos3(pt.x, pt.y);
    }
    
    public void setpos4(final Point pt) {
        this.setpos4(pt.x, pt.y);
    }
    
    public void setpos3(final int x, final int y) {
        this.vs[5] = x;
        this.vs[6] = y;
        this.mask |= 0x32L;
        this.vc[5] = x;
        this.vc[6] = y;
    }
    
    public void setpos4(final int x, final int y) {
        this.ve[5] = x;
        this.ve[6] = y;
        this.mask |= 0x64L;
    }
    
    public void setid(final long md) {
        this.id = md;
    }
    
    public void clock(final long nt) {
        if (this.staticp) {
            return;
        }
        this.visiblep = false;
        if (this.t < 0L) {
            return;
        }
        long dt = nt - this.t;
        this.localnt = nt;
        this.visiblep = true;
        if (dt < this.trig) {
            dt = this.trig;
            for (int i = 0; i < 7; ++i) {
                this.vc[i] = this.vs[i];
            }
            if (this.appearp) {
                this.visiblep = false;
            }
            return;
        }
        dt -= this.trig;
        if (dt >= this.dur) {
            dt = this.dur;
            for (int i = 0; i < 7; ++i) {
                this.vc[i] = this.ve[i];
            }
            if (this.disappearp) {
                this.visiblep = false;
            }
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
                default: {}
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
                case 7: {
                    dt = this.dur - dt;
                    top = dt * dt * dt * dt;
                    bot = this.dur * this.dur * this.dur * dt;
                    tostartp = true;
                    break;
                }
                case 5: {
                    top = dt * dt * dt;
                    bot = this.dur * this.dur * this.dur;
                    break;
                }
                case 6: {
                    top = dt * dt * dt * dt;
                    bot = this.dur * this.dur * this.dur * this.dur;
                    break;
                }
                default: {
                    top = dt;
                    bot = this.dur;
                    break;
                }
            }
            if (tostartp) {
                for (int i = 0; i < 7; ++i) {
                    this.vc[i] = (int)(top * (this.vs[i] - this.ve[i]) / bot + this.ve[i]);
                }
                return;
            }
            for (int i = 0; i < 7; ++i) {
                this.vc[i] = (int)(top * (this.ve[i] - this.vs[i]) / bot + this.vs[i]);
            }
        }
    }
}
