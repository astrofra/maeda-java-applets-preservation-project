/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;

class tgo2 {
    public int type;
    final int n = 7;
    public static final int JCENTER = 1;
    public static final int JLEFT = 0;
    public static final int JRIGHT = 2;
    public int justify = 0;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    int motiontype = 5;
    public static final int TERMINAL = 0;
    public static final int REWIND = 1;
    public static final int ROUNDTRIP = 2;
    public static final int SINGLEROUNDTRIP = 3;
    public static final int CYCLE_TERMINAL = 4;
    int endtype = 0;
    public Rectangle textbdsr = null;
    public Image im;
    public boolean fontprimedp = false;
    public Font myf = null;
    public String str = null;
    public boolean disappearp = false;
    public boolean appearp = false;
    public boolean visiblep = false;
    public boolean staticp = false;
    long localnt;
    long dur0;
    long trig0;
    public long mask = 0L;
    public int[] vs = new int[7];
    public int[] ve = new int[7];
    public int[] vc = new int[7];
    public boolean mouserectp = false;
    public boolean mouserectp0 = false;
    public boolean mouserect0 = false;
    public String mousemsg = "";
    public Color mouseoncol = Color.black;
    public Color mouseoffcol = Color.black;
    public boolean mouserovalp = true;
    long dur;
    long trig = 0L;
    long dt;
    boolean firedp = false;
    long t = -1L;
    long trigcycle = 0L;
    long tcycle = -1L;
    boolean onwaybackp = false;
    public String s = null;
    public Image i = null;
    public int parentid;
    public long id;
    float tscale = 1.0f;

    public void sp(String s) {
        System.out.println(s);
    }

    public void closing(float dt) {
    }

    public void printinfo() {
        String s = "...";
        switch (this.type) {
            case 0: {
                s = String.valueOf(s) + "line";
                break;
            }
            case 1: {
                s = String.valueOf(s) + "rect";
                break;
            }
            case 2: {
                s = String.valueOf(s) + "word";
                break;
            }
            case 3: {
                s = String.valueOf(s) + "text";
                break;
            }
            case 4: {
                s = String.valueOf(s) + "img";
                break;
            }
            case 5: {
                s = String.valueOf(s) + "dnp";
                break;
            }
            default: {
                s = String.valueOf(s) + "unknown";
            }
        }
        s = String.valueOf(s) + " " + this.dur + ", " + this.trig;
        this.sp(s);
    }

    public int tlength() {
        return (int)(this.dur + this.trig);
    }

    public tgo2 createfrom(tgo2 t, long newid) {
        int i = 0;
        while (i < 7) {
            this.vs[i] = t.vs[i];
            this.ve[i] = t.ve[i];
            this.vc[i] = t.vc[i];
            ++i;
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
        this.motiontype = t.motiontype;
        this.endtype = t.endtype;
        this.type = t.type;
        this.justify = t.justify;
        this.myf = t.myf;
        this.mouserectp = false;
        return this;
    }

    public void initmouserect(boolean state) {
        this.mouserectp = state;
        this.mouserectp0 = true;
        this.mouserect0 = state;
    }

    public void setmsg(String s) {
        this.mousemsg = s;
    }

    public void settype(int ty) {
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

    public void setdur(long d) {
        this.dur = this.dur0 = d;
    }

    public void settrig(long d) {
        this.trig = this.trig0 = d;
    }

    public void settext(String s) {
        this.str = s;
    }

    public void setfont(Font f) {
        this.myf = f;
    }

    public tgo2 setdisappear(boolean d) {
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

    public tgo2 setappear(boolean d) {
        this.appearp = d;
        return this;
    }

    public void roundtrip() {
        int i = 0;
        while (i < 7) {
            this.vc[i] = this.ve[i];
            this.ve[i] = this.vs[i];
            this.vs[i] = this.vc[i];
            ++i;
        }
        this.t = System.currentTimeMillis();
        this.onwaybackp ^= true;
    }

    public void setcolor(Graphics g) {
        g.setColor(new Color(this.vc[2], this.vc[3], this.vc[4]));
    }

    public tgo2 setmotiontype(int typ) {
        this.motiontype = typ;
        return this;
    }

    public void setendtype(int nn) {
        this.endtype = nn;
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

    public boolean finishedp() {
        if (this.t == -1L) {
            return false;
        }
        return this.endtype == 0 && this.localnt - (this.t + this.trig) >= this.dur;
    }

    public void settscale(float f) {
        this.tscale = f;
        this.settimes(this.dur, this.trig);
    }

    public tgo2 settimes(long a, long b) {
        long div = 3L;
        a = (long)((double)a * (double)this.tscale);
        b = (long)((double)b * (double)this.tscale);
        this.setdur(a);
        this.settrig(b);
        return this;
    }

    public void setpos1(int x, int y) {
        this.vs[0] = x;
        this.vs[1] = y;
        this.mask |= 1L;
        this.vc[0] = x;
        this.vc[1] = y;
    }

    public void setpos2(int x, int y) {
        this.ve[0] = x;
        this.ve[1] = y;
        this.mask |= 2L;
    }

    public void setcol1(Color c1) {
        if (c1 != null) {
            this.vc[2] = this.vs[2] = c1.getRed();
            this.vc[3] = this.vs[3] = c1.getGreen();
            this.vc[4] = this.vs[4] = c1.getBlue();
        }
    }

    public void setcol2(Color c2) {
        if (c2 != null) {
            this.ve[2] = c2.getRed();
            this.ve[3] = c2.getGreen();
            this.ve[4] = c2.getBlue();
            this.mask |= 0L;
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

    public void setcol(Color c1, Color c2) {
        this.setcol1(c1);
        this.setcol2(c2);
    }

    public void setpos1(Point pt) {
        this.setpos1(pt.x, pt.y);
    }

    public void setpos2(Point pt) {
        this.setpos2(pt.x, pt.y);
    }

    public void setpos3(Point pt) {
        this.setpos3(pt.x, pt.y);
    }

    public void setpos4(Point pt) {
        this.setpos4(pt.x, pt.y);
    }

    public void setpos3(int x, int y) {
        this.vs[5] = x;
        this.vs[6] = y;
        this.mask |= 0x32L;
        this.vc[5] = x;
        this.vc[6] = y;
    }

    public void setpos4(int x, int y) {
        this.ve[5] = x;
        this.ve[6] = y;
        this.mask |= 0x64L;
    }

    public void setid(long md) {
        this.id = md;
    }

    public void clock(long nt) {
        long bot;
        long top;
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
            int i = 0;
            while (i < 7) {
                this.vc[i] = this.vs[i];
                ++i;
            }
            if (this.appearp) {
                this.visiblep = false;
            }
            return;
        }
        if ((dt -= this.trig) >= this.dur) {
            dt = this.dur;
            int i = 0;
            while (i < 7) {
                this.vc[i] = this.ve[i];
                ++i;
            }
            if (this.disappearp) {
                this.visiblep = false;
            }
            switch (this.endtype) {
                case 2: {
                    this.roundtrip();
                    break;
                }
                case 1: {
                    this.rewind();
                    break;
                }
                case 4: {
                    this.tcycle = -1L;
                    this.t = -1L;
                    break;
                }
                case 3: {
                    if (this.onwaybackp) {
                        this.roundtrip();
                        this.t = -1L;
                        break;
                    }
                    System.out.println("singleround return");
                    this.roundtrip();
                    this.onwaybackp = true;
                    this.trig = 0L;
                    break;
                }
            }
            return;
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
            int i = 0;
            while (i < 7) {
                this.vc[i] = (int)(top * (long)(this.vs[i] - this.ve[i]) / bot + (long)this.ve[i]);
                ++i;
            }
        } else {
            int i = 0;
            while (i < 7) {
                this.vc[i] = (int)(top * (long)(this.ve[i] - this.vs[i]) / bot + (long)this.vs[i]);
                ++i;
            }
        }
    }
}

