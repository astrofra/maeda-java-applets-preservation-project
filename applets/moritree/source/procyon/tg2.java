import java.awt.Image;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.image.ImageObserver;
import java.awt.FontMetrics;
import java.util.StringTokenizer;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Font;
import java.awt.Panel;
import java.applet.Applet;
import java.awt.Graphics;
import java.util.Vector;
import java.util.Hashtable;

// 
// Decompiled by Procyon v0.6.0
// 

public class tg2
{
    public tgpage curpage;
    Hashtable vh;
    Vector pagev;
    Vector curv;
    long vids;
    long ids;
    final int line = 0;
    final int rect = 1;
    final int word = 2;
    final int text = 3;
    final int img = 4;
    final int dnp = 5;
    final int frect = 6;
    final int cntword = 7;
    final int olpword = 8;
    final int custom = 9;
    long lastt;
    Graphics myg;
    Applet app;
    Panel myp;
    public final int myfsize = 12;
    public Font myf;
    int cbw;
    int cbh;
    public boolean mouseronp;
    public tgpage cloakpage;
    public Vector cloakcurv;
    long transitt;
    public int antc;
    public int antd;
    boolean lastmb;
    boolean clickvalidp;
    int mtype;
    int etype;
    
    void sp(final String s) {
        System.out.println(s);
    }
    
    public void mouseroff() {
        this.mouseronp = false;
    }
    
    public void mouseron() {
        this.mouseronp = true;
    }
    
    public tg2(final Graphics g, final Applet a, final Panel p, final String fontname, final int _cbw, final int _cbh) {
        this.vh = new Hashtable();
        this.pagev = new Vector();
        this.vids = 0L;
        this.ids = 0L;
        this.lastt = 0L;
        this.mouseronp = true;
        this.transitt = 650L;
        this.antc = 0;
        this.antd = 1;
        this.lastmb = false;
        this.clickvalidp = false;
        this.mtype = 5;
        this.etype = 0;
        this.sp("*************** ............. Hello from tg2.");
        this.sp("Copyright 2001, MAEDASTUDIO LLC. All Rights Reserved.");
        this.app = a;
        this.myp = p;
        this.myg = g.create();
        this.myf = new Font(fontname, 0, 12);
        this.cbw = _cbw;
        this.cbh = _cbh;
    }
    
    public long newpage(final String name, final Color bgcol) {
        this.vh.put(name, this.curpage = new tgpage(name, bgcol));
        this.curv = this.curpage.curv;
        this.pagev.addElement(this.curpage);
        this.curpage.id = this.vids++;
        return this.vids - 1L;
    }
    
    public long cloaknewpage(final String name, final Color bgcol) {
        this.cloakpage = this.curpage;
        this.cloakcurv = this.curv;
        this.vh.put(name, this.curpage = new tgpage(name, bgcol));
        this.curv = this.curpage.curv;
        this.pagev.addElement(this.curpage);
        this.curpage.id = this.vids++;
        return this.vids - 1L;
    }
    
    public void endcloak() {
        this.curpage = this.cloakpage;
        this.curv = this.cloakcurv;
    }
    
    public boolean is(final String s) {
        return this.curpage.name.equals(s);
    }
    
    public void settransition(final String s) {
        this.curpage.settransition(s);
    }
    
    public void setnoautotransit() {
        this.curpage.usetransitp = false;
    }
    
    public void switch2page(final String name) {
        this.setpage(name);
    }
    
    public String getmsg() {
        if (this.clickvalidp && this.curpage.curhighl != null) {
            final String s = this.curpage.curhighl.mousemsg;
            return s;
        }
        return null;
    }
    
    public boolean pageexistsp(final String n) {
        return this.getpage(n) != null;
    }
    
    public tgpage getpage(final String name) {
        return this.vh.get(name);
    }
    
    public void setpage(final String name) {
        this.curpage = this.getpage(name);
        this.curv = this.curpage.curv;
        this.fire();
    }
    
    public void transit2(final String toname) {
        final String s1 = this.curpage.name;
        if (s1.equals(toname)) {
            this.sp("already here!: " + toname);
        }
        else if (this.getpage(toname) == null) {
            this.sp("no such page exists: " + toname);
        }
        else {
            if (this.curpage.whenclosenotifyp) {
                final long t = System.currentTimeMillis();
                long nt;
                while ((nt = System.currentTimeMillis()) - t < this.curpage.closenotifyt) {
                    this.closing((nt - t) / (float)this.curpage.closenotifyt);
                }
            }
            if (this.curpage.usetransitp) {
                if (this.getpage(String.valueOf(s1) + "2" + toname) != null) {
                    this.switch2page(String.valueOf(s1) + "2" + toname);
                }
                else {
                    this.autobuildtransition(s1, toname, this.transitt);
                    this.switch2page(String.valueOf(s1) + "2" + toname);
                }
            }
            else {
                this.switch2page(toname);
            }
        }
    }
    
    public tgo2 isthereanything1(final Vector v, final boolean[] res) {
        for (int i = 0; i < v.size(); ++i) {
            final tgo2 t = v.elementAt(i);
            if (!t.disappearp && !res[i]) {
                res[i] = true;
                return t;
            }
        }
        return null;
    }
    
    public tgo2 isthereanything2(final Vector v, final boolean[] res) {
        for (int i = 0; i < v.size(); ++i) {
            final tgo2 t = v.elementAt(i);
            if (!t.appearp && !res[i]) {
                res[i] = true;
                return t;
            }
        }
        return null;
    }
    
    public tgo2 istherea(final Vector v, final int type, final boolean[] res, final tgo2 t1) {
        for (int i = 0; i < v.size(); ++i) {
            final tgo2 t2 = v.elementAt(i);
            if (!t2.appearp && !res[i] && t2.type == type) {
                if (type != 2) {
                    res[i] = true;
                    return t2;
                }
                if (t2.str.equals(t1.str)) {
                    res[i] = true;
                    return t2;
                }
            }
        }
        return null;
    }
    
    static int blend(final int r, final int r2, final float per) {
        return (int)(r2 + (r - r2) * per + 0.5f);
    }
    
    static Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r2 + (r - r2) * per);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g2 + (g - g2) * per);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b2 + (b - b2) * per);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public Point midpt(final Point p1, final Point p2) {
        return new Point((p1.x + p2.x) / 2, (p1.y + p2.y) / 2);
    }
    
    public void autocrafttransitdifftype(final tgo2 t1, final tgo2 t2, final long dur) {
        Point p2 = null;
        Point p3 = null;
        Color c2 = null;
        final tgo2 t3 = new tgo2();
        if (t2 == null) {
            p2 = t1.getpos2();
            p3 = t1.getpos4();
            c2 = this.curpage.bg;
        }
        else if (t1 == null) {
            p2 = t2.getpos1();
            p3 = t2.getpos3();
            c2 = this.curpage.bg;
        }
        else {
            p2 = this.midpt(t1.getpos2(), t2.getpos1());
            p3 = this.midpt(t1.getpos4(), t2.getpos3());
            c2 = blend(t1.getcol2(), t2.getcol1(), 0.5f);
        }
        if (t1 != null) {
            t3.createfrom(t1, this.ids++);
            t3.settimes(dur / 2L, 0L);
            t3.setdisappear(true);
            t3.setmotiontype(1);
            t3.setpos1(t1.getpos2());
            t3.setpos2(p2);
            t3.setpos3(t1.getpos4());
            t3.setpos4(p3);
            t3.setcol1(t1.getcol2());
            t3.setcol2(c2);
            if (t2 == null) {
                t3.fontprimedp = true;
            }
            this.curpage.addElement(t3);
        }
        if (t2 != null) {
            t3.createfrom(t2, this.ids++);
            t3.settimes(dur / 2L, dur / 2L);
            t3.setappear(true);
            t3.setmotiontype(1);
            t3.setpos2(t2.getpos1());
            t3.setpos1(p2);
            t3.setpos4(t2.getpos3());
            t3.setpos3(p3);
            t3.setcol1(c2);
            t3.setcol2(t2.getcol1());
            t3.fontprimedp = t2.fontprimedp;
            this.curpage.addElement(t3);
        }
    }
    
    public void autocrafttransitsametype(final tgo2 t1, final tgo2 t2, final long dur) {
        final tgo2 t3 = new tgo2();
        t3.createfrom(t2, this.ids++);
        t3.settimes(dur, 0L);
        t3.setmotiontype(2);
        if (t1.type == 2) {
            if (!t1.fontprimedp) {
                this.calctextbds(this.myg, t1);
            }
            if (!t2.fontprimedp) {
                this.calctextbds(this.myg, t2);
            }
        }
        t3.setpos1(t1.getpos2());
        t3.setpos2(t2.getpos1());
        t3.setpos3(t1.getpos4());
        t3.setpos4(t2.getpos3());
        t3.setcol1(t1.getcol2());
        t3.setcol2(t2.getcol1());
        t3.fontprimedp = t1.fontprimedp;
        this.curpage.addElement(t3);
    }
    
    public void listpagestats() {
        System.out.println("(((((((((( page stats ))))))))))");
        for (int j = 0; j < this.pagev.size(); ++j) {
            final tgpage p = this.pagev.elementAt(j);
            this.sp(String.valueOf(p.name) + ":: " + p.curv.size() + "objs.");
            for (int i = 0; i < p.curv.size(); ++i) {
                final tgo2 t = p.curv.elementAt(i);
                t.printinfo();
            }
        }
    }
    
    public long autobuildstaticend(final String src, final String dest, final Color bg) {
        final long newid = this.newpage(dest, bg);
        final tgpage sv = this.getpage(src);
        final Vector v = sv.curv;
        for (int i = 0; i < v.size(); ++i) {
            final tgo2 tg1 = v.elementAt(i);
            if (!tg1.disappearp) {
                final tgo2 tg2 = new tgo2();
                this.curv.addElement(tg2.createfrom(tg1, this.ids++));
                tg2.setstaticend();
                tg2.mouserectp = tg1.mouserectp;
                tg2.mousemsg = tg1.mousemsg;
            }
        }
        return newid;
    }
    
    public void autobuildtransition(final String s1, final String s2, final long dur) {
        final tgpage t1 = this.getpage(s1);
        final tgpage t2 = this.getpage(s2);
        final Vector v1 = t1.curv;
        final Vector v2 = t2.curv;
        final boolean[] r1 = new boolean[v1.size()];
        final boolean[] r2 = new boolean[v2.size()];
        for (int i = 0; i < v1.size(); ++i) {
            r1[i] = false;
        }
        for (int i = 0; i < v2.size(); ++i) {
            r2[i] = false;
        }
        this.newpage(String.valueOf(s1) + "2" + s2, blend(t1.bg, t2.bg, 0.5f));
        for (int i = 0; i < v1.size(); ++i) {
            final tgo2 tg1 = v1.elementAt(i);
            final tgo2 tge2;
            if (tg1.type != 9 && !tg1.disappearp && (tge2 = this.istherea(v2, tg1.type, r2, tg1)) != null) {
                this.autocrafttransitsametype(tg1, tge2, dur);
                r1[i] = true;
            }
        }
        this.curpage.settransition(s2);
        for (int i = 0; i < v1.size(); ++i) {
            final tgo2 tg1 = v1.elementAt(i);
            if (tg1.type != 9 && !tg1.disappearp && !r1[i]) {
                this.autocrafttransitdifftype(tg1, null, dur);
                r1[i] = true;
            }
        }
        for (int i = 0; i < v2.size(); ++i) {
            final tgo2 tge2 = v2.elementAt(i);
            if (tge2.type != 9 && !tge2.appearp && !r2[i]) {
                this.autocrafttransitdifftype(null, tge2, dur);
                r2[i] = true;
            }
        }
    }
    
    public void printtags() {
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            System.out.println(t.mousemsg);
        }
    }
    
    public tgo2 gettagged(final String s) {
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            if (t.mousemsg.equals(s)) {
                return t;
            }
        }
        return null;
    }
    
    public void fire() {
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            t.rewind();
            t.doit();
        }
    }
    
    public void clock(final long nt) {
        boolean exitedp = false;
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            if (this.curpage.transitionp && i == 0 && this.curpage.longest.finishedp()) {
                exitedp = true;
                break;
            }
            t.clock(nt);
        }
        if (exitedp) {
            this.switch2page(this.curpage.transittarg);
            for (int j = 0; j < this.curv.size(); ++j) {
                final tgo2 t2 = this.curv.elementAt(j);
                t2.clock(nt);
            }
        }
    }
    
    public void calctextbds(final Graphics g, final tgo2 t) {
        g.setFont(t.myf);
        final int h = 16;
        final int w = g.getFontMetrics().stringWidth(t.str) + 4;
        final int[] vs = t.vs;
        final int n = 5;
        final int[] ve = t.ve;
        final int n2 = 5;
        final int[] vc = t.vc;
        final int n3 = 5;
        final int n4 = w + 4;
        vc[n3] = n4;
        vs[n] = (ve[n2] = n4);
        final int[] vs2 = t.vs;
        final int n5 = 6;
        final int[] ve2 = t.ve;
        final int n6 = 6;
        final int[] vc2 = t.vc;
        final int n7 = 6;
        final int n8 = h + 4;
        vc2[n7] = n8;
        vs2[n5] = (ve2[n6] = n8);
        t.fontprimedp = true;
        switch (t.justify) {
            case 1: {
                final int[] vc3 = t.vc;
                final int n9 = 0;
                final int[] vs3 = t.vs;
                final int n10 = 0;
                vc3[n9] = (vs3[n10] -= w / 2);
                final int[] ve3 = t.ve;
                final int n11 = 0;
                ve3[n11] -= w / 2;
                break;
            }
            case 2: {
                final int[] vc4 = t.vc;
                final int n12 = 0;
                final int[] vs4 = t.vs;
                final int n13 = 0;
                vc4[n12] = (vs4[n13] -= w);
                final int[] ve4 = t.ve;
                final int n14 = 0;
                ve4[n14] -= w;
                break;
            }
        }
        t.textbdsr = new Rectangle(t.vc[0], t.vc[1], t.vc[5], t.vc[6]);
    }
    
    public void mydrawtext(final Graphics g, final String w, final int wx, final int wy, final int mode) {
        final StringTokenizer st = new StringTokenizer(w, "$");
        int y = wy;
        int x = wx;
        final FontMetrics fm = g.getFontMetrics();
        while (st.hasMoreTokens()) {
            final String s = st.nextToken();
            switch (mode) {
                case 0: {
                    x = wx;
                    break;
                }
                case 2: {
                    x = wx - fm.stringWidth(s);
                    break;
                }
                case 1: {
                    x = wx - fm.stringWidth(s) / 2;
                    break;
                }
                default: {
                    x = wx;
                    break;
                }
            }
            g.drawString(s, x, y);
            y += 16;
        }
    }
    
    public void closing(final float nt) {
        for (int i = this.curv.size() - 1; i >= 0; --i) {
            final tgo2 t = this.curv.elementAt(i);
            t.closing(nt);
        }
    }
    
    public void draw(final Graphics g, final int mx, final int my, final boolean mb, final int mk, final long nt) {
        final boolean highlp = false;
        final tgo2 lastcurhighl = this.curpage.curhighl;
        this.clock(nt);
        this.curpage.curhighl = null;
        for (int i = this.curv.size() - 1; i >= 0; --i) {
            final tgo2 t = this.curv.elementAt(i);
            if (t.visiblep) {
                if (t.type == 2 && !t.fontprimedp) {
                    this.calctextbds(g, t);
                    t.clock(nt);
                }
                final int x1 = t.vc[0];
                final int y1 = t.vc[1];
                int x2 = t.vc[5];
                int y2 = t.vc[6];
                while (true) {
                    switch (t.type) {
                        default: {
                            this.sp("unknown tag");
                        }
                        case 5: {
                            if (x1 >= mx || x2 <= mx || y1 >= my || y2 <= my || !t.mouserectp || this.curpage.curhighl != null || !this.mouseronp) {
                                break;
                            }
                            if (!this.lastmb && mb) {
                                this.clickvalidp = true;
                            }
                            if (lastcurhighl != (this.curpage.curhighl = t)) {
                                this.antc = 0;
                            }
                            if (nt - this.lastt > 100L) {
                                ++this.antc;
                                this.lastt = nt;
                            }
                            if (this.antc == 5) {
                                this.antc = 0;
                            }
                            final int gr = 255 - 255 * this.antc / 4;
                            this.antc = 0;
                            if (nt % 500L > 200L) {
                                g.copyArea(x1, y1, x2 - x1, y2 - y1, -2, -2);
                                g.drawRect(x1 - 2, y1 - 2, x2 - x1, y2 - y1);
                            }
                            if (nt % 500L > 200L) {
                                g.drawLine(x1, y2, x2, y2);
                                g.drawLine(x2, y2, x2, y1);
                                break;
                            }
                            break;
                        }
                        case 0: {
                            t.setcolor(g);
                            g.drawLine(x1, y1, x2, y2);
                            continue;
                        }
                        case 1: {
                            t.setcolor(g);
                            g.fillRect(x1, y1, x2 - x1, y2 - y1);
                            continue;
                        }
                        case 6: {
                            t.setcolor(g);
                            g.drawRect(x1, y1, x2 - x1 - 1, y2 - y1 - 1);
                            continue;
                        }
                        case 2: {
                            t.setcolor(g);
                            g.setFont(this.myf);
                            g.drawString(t.str, x1 + 4, y1 + 12 + 2);
                            x2 += x1;
                            y2 += y1;
                            continue;
                        }
                        case 3: {
                            t.setcolor(g);
                            this.mydrawtext(g, t.str, x1, y1 + 12 + 2, t.justify);
                            continue;
                        }
                        case 7: {
                            t.setcolor(g);
                            this.mydrawtext(g, t.str = String.valueOf(t.vc[5]), x1, y1 + 12 + 2, t.justify);
                            continue;
                        }
                        case 4: {
                            t.setcolor(g);
                            g.drawImage(t.im, x1, y1, this.app);
                            g.drawRect(x1, y1, x2, y2);
                            x2 += x1;
                            y2 += y1;
                            continue;
                        }
                        case 9: {
                            ((tgo2custom)t).draw(g, this.cbw, this.cbh, mx, my, mb, mk, nt);
                            continue;
                        }
                    }
                    break;
                }
            }
        }
        if (!this.mouseronp) {
            this.curpage.curhighl = null;
        }
        this.lastmb = mb;
    }
    
    public void setallmotiontype(final int type) {
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            t.type = type;
        }
    }
    
    public void setmotiontype(final int type) {
        this.mtype = type;
    }
    
    public void setendtype(final int type) {
        this.etype = type;
    }
    
    public tgo2 gettype(final Vector v, final int type, final boolean[] f) {
        for (int i = 0; i < v.size(); ++i) {
            final tgo2 t = v.elementAt(i);
            if (t.type == type && !f[i]) {
                f[i] = true;
                return t;
            }
        }
        return null;
    }
    
    public tgo2 hittest(final int x, final int y) {
        for (int i = 0; i < this.curv.size(); ++i) {
            final tgo2 t = this.curv.elementAt(i);
            if (t.vc[0] < x && t.vc[5] > x && t.vc[1] < y && t.vc[6] > y && t.mouserectp) {
                return t;
            }
        }
        return null;
    }
    
    public int getmotiontype() {
        return this.mtype;
    }
    
    public int getendtype() {
        return this.etype;
    }
    
    public void setmouserect(final tgo2 t, final String s) {
        t.mousemsg = s;
        t.initmouserect(true);
    }
    
    public void setmouserect(final int x, final int y, final int w, final int h, final String s) {
        final tgo2 t = this.mkfrect(Color.white, x, y, w, h);
        t.mousemsg = s;
        t.initmouserect(true);
    }
    
    public void setmouserect(final tgo2 t, final String s, final boolean state) {
        t.mousemsg = s;
        t.initmouserect(state);
    }
    
    public void setmouserect(final tgo2 t, final String s, final boolean state, final Color col1, final Color col2) {
        t.mousemsg = s;
        t.initmouserect(state);
        t.mouseoffcol = col1;
        t.mouseoncol = col2;
    }
    
    public tgo2 mkline(final Color c, final int x1, final int y1, final int x2, final int y2) {
        return this.mkline(100L, 0L, c, c, x1, y1, x2, y2, x1, y1, x2, y2).setstatic();
    }
    
    public tgo2 mkline(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final int x3, final int y3, final int x4, final int y4) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x3, y3);
        t.setpos3(x2, y2);
        t.setpos4(x4, y4);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(0);
        return t;
    }
    
    public tgo2 mkword(final Color c, final int x, final int y, final String s, final int just) {
        return this.mkword(100L, 0L, c, c, x, y, x, y, s, just).setstatic();
    }
    
    public tgo2 mkcustom(final tgo2custom tc) {
        tc.setid(this.ids++);
        tc.settype(9);
        this.curpage.addElement(tc);
        return tc;
    }
    
    public tgo2 mkword(final long dur, final long trig, final Color c1, final Color c2, int x1, int y1, int x2, int y2, final String str, final int just) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        x1 -= 2;
        x2 -= 2;
        y1 -= 2;
        y2 -= 2;
        t.justify = just;
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(0, 0);
        t.setpos4(0, 0);
        t.settext(str);
        t.setfont(this.myf);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(2);
        return t;
    }
    
    public tgo2 mktext(final Color c, final int x, final int y, final String s, final int just) {
        return this.mktext(100L, 0L, c, c, x, y, x, y, s, just).setstatic();
    }
    
    public tgo2 mktext(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final String str, final int just) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.justify = just;
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(0, 0);
        t.setpos4(0, 0);
        t.settext(str);
        t.setfont(this.myf);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(3);
        return t;
    }
    
    public tgo2 mkcntword(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final int cnt0, final int cnt1, final int just) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.justify = just;
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(cnt0, 0);
        t.setpos4(cnt1, 0);
        t.settext(String.valueOf(cnt0));
        t.setfont(this.myf);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(7);
        return t;
    }
    
    public tgo2 mkdnp(final Color c, final int x, final int y, final int pts) {
        return this.mkdnp(100L, 0L, c, c, x, y, x, y, pts, pts).setstatic();
    }
    
    public tgo2 mkdnp(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final int ptstart, final int ptend) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(ptstart, 0);
        t.setpos4(ptend, 0);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(5);
        return t;
    }
    
    public tgo2 mkfrect(final Color c, final int x, final int y, final int w, final int h) {
        return this.mkfrect(100L, 0L, c, c, x, y, w, h, x, y, w, h).setstatic();
    }
    
    public tgo2 mkrect(final Color c, final int x, final int y, final int w, final int h) {
        return this.mkrect(100L, 0L, c, c, x, y, w, h, x, y, w, h).setstatic();
    }
    
    public tgo2 mkimg(final Color c, final int x, final int y, final String s) {
        return this.mkimg(100L, 0L, c, c, x, y, x, y, s);
    }
    
    public tgo2 mkimg(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final String str) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        final MediaTracker mt = new MediaTracker(this.app);
        mt.addImage(t.im = this.app.getImage(this.app.getCodeBase(), str), 0);
        try {
            mt.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading " + str);
            return null;
        }
        final int w = t.im.getWidth(this.app);
        final int h = t.im.getHeight(this.app);
        t.setpos3(w, h);
        t.setpos4(w, h);
        if (c1 != null) {
            t.setcol(c1, c2);
        }
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(4);
        return t;
    }
    
    public tgo2 mkimg(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int x2, final int y2, final Image sim) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.im = sim;
        final int w = t.im.getWidth(this.app);
        final int h = t.im.getHeight(this.app);
        t.setpos3(w, h);
        t.setpos4(w, h);
        if (c1 != null) {
            t.setcol(c1, c2);
        }
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(4);
        return t;
    }
    
    public tgo2 mkrect(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int w1, final int h1, final int x2, final int y2, final int w2, final int h2) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(w1 + x1, h1 + y1);
        t.setpos4(w2 + x2, h2 + y2);
        if (c1 != null) {
            t.setcol(c1, c2);
        }
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(1);
        return t;
    }
    
    public tgo2 mkfrect(final long dur, final long trig, final Color c1, final Color c2, final int x1, final int y1, final int w1, final int h1, final int x2, final int y2, final int w2, final int h2) {
        final tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(w1 + x1, h1 + y1);
        t.setpos4(w2 + x2, h2 + y2);
        if (c1 != null) {
            t.setcol(c1, c2);
        }
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(6);
        return t;
    }
}
