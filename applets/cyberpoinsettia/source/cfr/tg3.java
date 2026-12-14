/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;

public class tg3 {
    public tgpage curpage;
    Hashtable vh = new Hashtable();
    Vector pagev = new Vector();
    Vector curv;
    long vids;
    long ids;
    final int line = 0;
    final int rect = 1;
    final int word = 2;
    final int text = 3;
    final int img = 4;
    final int frect = 5;
    final int cntword = 6;
    final int olpword = 7;
    final int ext = 8;
    long lastt;
    tg3ext[] exts = new tg3ext[16];
    int extcount;
    Ctm ai;
    Graphics myg;
    Applet app;
    IdlePanel2 myp;
    public final int myfsize = 12;
    public Font myf;
    public boolean mouseronp = true;
    public tgpage cloakpage;
    public Vector cloakcurv;
    long transitt = 650L;
    public int antc;
    public int antd = 1;
    Rectangle lastr = new Rectangle();
    boolean lastrp = false;
    int mtype = 5;
    int etype;

    void sp(String s) {
        System.out.println(s);
    }

    public void mouseroff() {
        this.mouseronp = false;
    }

    public void mouseron() {
        this.mouseronp = true;
    }

    public tg3(Ctm aictm, Graphics g, Applet a, IdlePanel2 p, String fontname) {
        this.sp("*************** ............. Hello from tg3.");
        this.sp("Copyright 1997, MAEDASTUDIO LLC. All Rights Reserved.");
        this.ai = aictm;
        this.app = a;
        this.myp = p;
        this.myg = g.create();
        this.myf = new Font(fontname, 0, 12);
    }

    public int addexttype(tg3ext ext) {
        this.exts[this.extcount] = ext;
        ext.init(this.ai, this.app, this.myp, this.myg, this.myf);
        ++this.extcount;
        System.out.println("extension at : " + (this.extcount - 1));
        return this.extcount - 1;
    }

    public long newpage(String name, Color bgcol) {
        this.curpage = new tgpage(name, bgcol);
        this.vh.put(name, this.curpage);
        this.curv = this.curpage.curv;
        this.pagev.addElement(this.curpage);
        this.curpage.id = this.vids++;
        return this.vids - 1L;
    }

    public long cloaknewpage(String name, Color bgcol) {
        this.cloakpage = this.curpage;
        this.cloakcurv = this.curv;
        this.curpage = new tgpage(name, bgcol);
        this.vh.put(name, this.curpage);
        this.curv = this.curpage.curv;
        this.pagev.addElement(this.curpage);
        this.curpage.id = this.vids++;
        return this.vids - 1L;
    }

    public void endcloak() {
        this.curpage = this.cloakpage;
        this.curv = this.cloakcurv;
    }

    public boolean is(String s) {
        return this.curpage.name.equals(s);
    }

    public void settransition(String s) {
        this.curpage.settransition(s);
    }

    public void switch2page(String name) {
        this.setpage(name);
    }

    public String getmsg() {
        if (this.curpage.curhighl != null) {
            return this.curpage.curhighl.mousemsg;
        }
        return null;
    }

    public boolean pageexistsp(String n) {
        return this.getpage(n) != null;
    }

    public tgpage getpage(String name) {
        return (tgpage)this.vh.get(name);
    }

    public void setpage(String name) {
        this.curpage = this.getpage(name);
        this.curv = this.curpage.curv;
        this.fire();
    }

    public void transit2(String toname) {
        String s1 = this.curpage.name;
        if (s1.equals(toname)) {
            this.sp("already here!: " + toname);
            return;
        }
        if (this.getpage(toname) == null) {
            this.sp("no such page exists: " + toname);
            return;
        }
        if (this.getpage(s1 + "2" + toname) != null) {
            this.switch2page(s1 + "2" + toname);
            return;
        }
        this.autobuildtransition(s1, toname, this.transitt);
        this.switch2page(s1 + "2" + toname);
    }

    public tgo2 isthereanything1(Vector v, boolean[] res) {
        int i = 0;
        while (i < v.size()) {
            tgo2 t = (tgo2)v.elementAt(i);
            if (!t.disappearp && !res[i]) {
                res[i] = true;
                return t;
            }
            ++i;
        }
        return null;
    }

    public tgo2 isthereanything2(Vector v, boolean[] res) {
        int i = 0;
        while (i < v.size()) {
            tgo2 t = (tgo2)v.elementAt(i);
            if (!t.appearp && !res[i]) {
                res[i] = true;
                return t;
            }
            ++i;
        }
        return null;
    }

    public tgo2 istherea(Vector v, int type, boolean[] res, tgo2 t1) {
        int i = 0;
        while (i < v.size()) {
            tgo2 t = (tgo2)v.elementAt(i);
            if (!t.appearp && !res[i] && t.type == type) {
                if (type == 2) {
                    if (t.str.equals(t1.str)) {
                        res[i] = true;
                        return t;
                    }
                } else {
                    res[i] = true;
                    return t;
                }
            }
            ++i;
        }
        return null;
    }

    public Color blend(Color c, Color c2, float per) {
        int bn;
        int gn;
        float r = c.getRed();
        float g = c.getGreen();
        float b = c.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        if ((gn = (int)(g * per + (1.0f - per) * g2)) < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        if ((bn = (int)(b * per + (1.0f - per) * b2)) < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }

    public Point midpt(Point p1, Point p2) {
        return new Point((p1.x + p2.x) / 2, (p1.y + p2.y) / 2);
    }

    public void autocrafttransitdifftype(tgo2 t1, tgo2 t2, long dur) {
        Point p2 = null;
        Point p4 = null;
        Color c2 = null;
        tgo2 t3 = new tgo2();
        if (t2 == null) {
            p2 = t1.getpos2();
            p4 = t1.getpos4();
            c2 = this.curpage.bg;
        } else if (t1 == null) {
            p2 = t2.getpos1();
            p4 = t2.getpos3();
            c2 = this.curpage.bg;
        } else {
            p2 = this.midpt(t1.getpos2(), t2.getpos1());
            p4 = this.midpt(t1.getpos4(), t2.getpos3());
            c2 = this.blend(t1.getcol2(), t2.getcol1(), 0.5f);
        }
        if (t1 != null) {
            t3.createfrom(t1, this.ids++);
            t3.settimes(dur / 2L, 0L);
            t3.setdisappear(true);
            t3.setmotiontype(1);
            t3.setpos1(t1.getpos2());
            t3.setpos2(p2);
            t3.setpos3(t1.getpos4());
            t3.setpos4(p4);
            t3.setcol1(t1.getcol2());
            t3.setcol2(c2);
            t3.vext = t1.vext;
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
            t3.setpos3(p4);
            t3.setcol1(c2);
            t3.setcol2(t2.getcol1());
            t3.vext = t2.vext;
            t3.fontprimedp = t2.fontprimedp;
            this.curpage.addElement(t3);
        }
    }

    public void autocrafttransitsametype(tgo2 t1, tgo2 t2, long dur) {
        tgo2 t3 = new tgo2();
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
        t3.vext = t1.vext;
        this.curpage.addElement(t3);
    }

    public void listpagestats() {
        System.out.println("(((((((((( page stats ))))))))))");
        int j = 0;
        while (j < this.pagev.size()) {
            tgpage p = (tgpage)this.pagev.elementAt(j);
            this.sp(p.name + ":: " + p.curv.size() + "objs.");
            int i = 0;
            while (i < p.curv.size()) {
                tgo2 t = (tgo2)p.curv.elementAt(i);
                t.printinfo();
                ++i;
            }
            ++j;
        }
    }

    public long autobuildstaticend(String src, String dest, Color bg) {
        long pgid = this.newpage(dest, bg);
        tgpage sv = this.getpage(src);
        Vector v = sv.curv;
        int i = 0;
        while (i < v.size()) {
            tgo2 tg1 = (tgo2)v.elementAt(i);
            if (!tg1.disappearp) {
                tgo2 tg2 = new tgo2();
                this.curv.addElement(tg2.createfrom(tg1, this.ids++));
                tg2.setstaticend();
                tg2.mouserectp = tg1.mouserectp;
                tg2.mousemsg = tg1.mousemsg;
            }
            ++i;
        }
        return pgid;
    }

    public long autobuildtransition(String s1, String s2, long dur) {
        tgo2 tg2;
        tgo2 tg1;
        tgpage t1 = this.getpage(s1);
        tgpage t2 = this.getpage(s2);
        Vector v1 = t1.curv;
        Vector v2 = t2.curv;
        boolean[] r1 = new boolean[v1.size()];
        boolean[] r2 = new boolean[v2.size()];
        int i = 0;
        while (i < v1.size()) {
            r1[i] = false;
            ++i;
        }
        i = 0;
        while (i < v2.size()) {
            r2[i] = false;
            ++i;
        }
        long pgid = this.newpage(s1 + "2" + s2, this.blend(t1.bg, t2.bg, 0.5f));
        i = 0;
        while (i < v1.size()) {
            tg1 = (tgo2)v1.elementAt(i);
            if (!tg1.disappearp && (tg2 = this.istherea(v2, tg1.type, r2, tg1)) != null) {
                this.autocrafttransitsametype(tg1, tg2, dur);
                r1[i] = true;
            }
            ++i;
        }
        this.curpage.settransition(s2);
        i = 0;
        while (i < v1.size()) {
            tg1 = (tgo2)v1.elementAt(i);
            if (!tg1.disappearp && !r1[i]) {
                this.autocrafttransitdifftype(tg1, null, dur);
                r1[i] = true;
            }
            ++i;
        }
        i = 0;
        while (i < v2.size()) {
            tg2 = (tgo2)v2.elementAt(i);
            if (!tg2.appearp && !r2[i]) {
                this.autocrafttransitdifftype(null, tg2, dur);
                r2[i] = true;
            }
            ++i;
        }
        return pgid;
    }

    public void printtags() {
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            System.out.println(t.mousemsg);
            ++i;
        }
    }

    public tgo2 gettagged(String s) {
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (t.mousemsg.equals(s)) {
                return t;
            }
            ++i;
        }
        return null;
    }

    public void fire() {
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            t.rewind();
            t.doit();
            ++i;
        }
    }

    public void clock(long nt) {
        boolean exitedp = false;
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (this.curpage.transitionp && i == 0 && this.curpage.longest.finishedp()) {
                exitedp = true;
                break;
            }
            t.clock(nt);
            ++i;
        }
        if (exitedp) {
            this.switch2page(this.curpage.transittarg);
            int i2 = 0;
            while (i2 < this.curv.size()) {
                tgo2 t = (tgo2)this.curv.elementAt(i2);
                t.clock(nt);
                ++i2;
            }
        }
    }

    public void calctextbds(Graphics g, tgo2 t) {
        g.setFont(t.myf);
        int h = 16;
        int w = g.getFontMetrics().stringWidth(t.str) + 4;
        t.ve[5] = t.vc[5] = w + 4;
        t.vs[5] = t.vc[5];
        t.ve[6] = t.vc[6] = h + 4;
        t.vs[6] = t.vc[6];
        t.fontprimedp = true;
        switch (t.justify) {
            case 1: {
                t.vc[0] = t.vs[0] = t.vs[0] - w / 2;
                t.ve[0] = t.ve[0] - w / 2;
                return;
            }
            case 2: {
                t.vc[0] = t.vs[0] = t.vs[0] - w;
                t.ve[0] = t.ve[0] - w;
                return;
            }
        }
    }

    public void mydrawtext(Graphics g, String w, int wx, int wy, int mode) {
        StringTokenizer st = new StringTokenizer(w, "$");
        int y = wy;
        int x = wx;
        FontMetrics fm = g.getFontMetrics();
        while (st.hasMoreTokens()) {
            String s = st.nextToken();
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
                }
            }
            g.drawString(s, x, y);
            y += 16;
        }
    }

    public void checkmousedown(int mx, int my) {
        tgo2 lastcurhighl = this.curpage.curhighl;
        this.curpage.curhighl = null;
        int i = this.curv.size() - 1;
        while (i >= 0) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (t.visiblep) {
                boolean bl = t.type == 2 && !t.fontprimedp;
                int x1 = t.vc[0];
                int y1 = t.vc[1];
                int x2 = t.vc[5];
                int y2 = t.vc[6];
                switch (t.type) {
                    case 2: {
                        x2 += x1;
                        y2 += y1;
                        break;
                    }
                }
                if (t.mouserectp) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t.mouserectp && this.curpage.curhighl == null && this.mouseronp) {
                    this.curpage.curhighl = t;
                    if (lastcurhighl != t) {
                        this.antc = 0;
                    }
                }
            }
            --i;
        }
        if (!this.mouseronp) {
            this.curpage.curhighl = null;
        }
    }

    public void draw(Graphics g, int mx, int my, long nt, boolean mouserdrawp) {
        tgo2 lastcurhighl = this.curpage.curhighl;
        this.clock(nt);
        this.curpage.curhighl = null;
        int i = this.curv.size() - 1;
        while (i >= 0) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (t.visiblep) {
                if (t.type == 2 && !t.fontprimedp) {
                    this.calctextbds(g, t);
                    t.clock(nt);
                }
                int x1 = t.vc[0];
                int y1 = t.vc[1];
                int x2 = t.vc[5];
                int y2 = t.vc[6];
                switch (t.type) {
                    case 0: {
                        t.setcolor(g);
                        g.drawLine(x1, y1, x2, y2);
                        break;
                    }
                    case 1: {
                        t.setcolor(g);
                        g.fillRect(x1, y1, x2 - x1, y2 - y1);
                        break;
                    }
                    case 5: {
                        t.setcolor(g);
                        g.drawRect(x1, y1, x2 - x1 - 1, y2 - y1 - 1);
                        break;
                    }
                    case 2: {
                        t.setcolor(g);
                        g.drawString(t.str, x1 + 4, y1 + 12 + 2);
                        break;
                    }
                    case 3: {
                        t.setcolor(g);
                        this.mydrawtext(g, t.str, x1, y1 + 12 + 2, t.justify);
                        break;
                    }
                    case 6: {
                        t.setcolor(g);
                        t.str = "" + t.vc[5];
                        this.mydrawtext(g, t.str, x1, y1 + 12 + 2, t.justify);
                        break;
                    }
                    case 4: {
                        t.setcolor(g);
                        g.drawImage(t.im, x1, y1, this.app);
                        g.drawRect(x1, y1, x2, y2);
                        break;
                    }
                    default: {
                        int dim = t.type - 8;
                        if (t.type < 8 || dim >= this.extcount) break;
                        t.setcolor(g);
                        this.exts[dim].draw(g, x1, y1, x2, y2, t.vext);
                    }
                }
                if (t.mouserectp && t.type == 4) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t.mouserectp && this.curpage.curhighl == null && this.mouseronp) {
                    this.curpage.curhighl = t;
                    if (lastcurhighl != t) {
                        this.antc = 0;
                    }
                    if (nt - this.lastt > 100L) {
                        ++this.antc;
                        this.lastt = nt;
                    }
                    if (this.antc == 5) {
                        this.antc = 0;
                    }
                    int gr = 255 - 255 * this.antc / 4;
                    g.setColor(new Color(gr, gr, gr));
                    if (mouserdrawp) {
                        g.drawRect(x1 - this.antc - 1, y1 - this.antc - 1, x2 - x1 + this.antc * 2 + 1, y2 - y1 + this.antc * 2 + 1);
                    }
                }
            }
            --i;
        }
        if (!this.mouseronp) {
            this.curpage.curhighl = null;
        }
    }

    public void drawjustmousercheck(Graphics g, int mx, int my, long nt) {
        tgo2 lastcurhighl = this.curpage.curhighl;
        if (this.lastrp) {
            g.setColor(Color.black);
            g.drawRect(this.lastr.x, this.lastr.y, this.lastr.width, this.lastr.height);
        }
        this.curpage.curhighl = null;
        int i = this.curv.size() - 1;
        while (i >= 0) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (t.visiblep) {
                boolean bl = t.type == 2 && !t.fontprimedp;
                int x1 = t.vc[0];
                int y1 = t.vc[1];
                int x2 = t.vc[5];
                int y2 = t.vc[6];
                switch (t.type) {
                    case 2: {
                        x2 += x1;
                        y2 += y1;
                        break;
                    }
                }
                if (t.mouserectp && t.type != 1) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t.mouserectp && this.curpage.curhighl == null && this.mouseronp) {
                    this.curpage.curhighl = t;
                    if (lastcurhighl != t) {
                        this.antc = 0;
                    }
                    if (nt - this.lastt > 100L) {
                        this.lastrp = true;
                        ++this.antc;
                        this.lastt = nt;
                    }
                    if (this.antc == 5) {
                        this.antc = 0;
                    }
                    int gr = 255 - 255 * this.antc / 4;
                    g.setColor(new Color(gr, gr, gr));
                    this.lastrp = true;
                    this.lastr.x = x1 - this.antc - 1;
                    this.lastr.y = y1 - this.antc - 1;
                    this.lastr.width = x2 - x1 + this.antc * 2 + 1;
                    this.lastr.height = y2 - y1 + this.antc * 2 + 1;
                    g.drawRect(this.lastr.x, this.lastr.y, this.lastr.width, this.lastr.height);
                }
            }
            --i;
        }
        if (!this.mouseronp) {
            this.curpage.curhighl = null;
        }
    }

    public void setallmotiontype(int type) {
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            t.type = type;
            ++i;
        }
    }

    public void setmotiontype(int type) {
        this.mtype = type;
    }

    public void setendtype(int type) {
        this.etype = type;
    }

    public tgo2 gettype(Vector v, int type, boolean[] f) {
        int i = 0;
        while (i < v.size()) {
            tgo2 t = (tgo2)v.elementAt(i);
            if (t.type == type && !f[i]) {
                f[i] = true;
                return t;
            }
            ++i;
        }
        return null;
    }

    public tgo2 hittest(int x, int y) {
        int i = 0;
        while (i < this.curv.size()) {
            tgo2 t = (tgo2)this.curv.elementAt(i);
            if (t.vc[0] < x && t.vc[5] > x && t.vc[1] < y && t.vc[6] > y && t.mouserectp) {
                return t;
            }
            ++i;
        }
        return null;
    }

    public int getmotiontype() {
        return this.mtype;
    }

    public int getendtype() {
        return this.etype;
    }

    public void setmouserect(tgo2 t, String s) {
        t.mousemsg = s;
        t.initmouserect(true);
    }

    public void setmouserect(tgo2 t, String s, boolean state) {
        t.mousemsg = s;
        t.initmouserect(state);
    }

    public void setmouserect(tgo2 t, String s, boolean state, Color col1, Color col2) {
        t.mousemsg = s;
        t.initmouserect(state);
        t.mouseoffcol = col1;
        t.mouseoncol = col2;
    }

    public tgo2 mkline(Color c, int x1, int y1, int x2, int y2) {
        return this.mkline(100L, 0L, c, c, x1, y1, x2, y2, x1, y1, x2, y2).setstatic();
    }

    public tgo2 mkline(long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4) {
        tgo2 t = new tgo2();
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

    public tgo2 mkword(Color c, int x, int y, String s, int just) {
        return this.mkword(100L, 0L, c, c, x, y, x, y, s, just).setstatic();
    }

    public tgo2 mkword(long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, String str, int just) {
        tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.justify = just;
        t.setpos1(x1 -= 2, y1 -= 2);
        t.setpos2(x2 -= 2, y2 -= 2);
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

    public tgo2 mktext(Color c, int x, int y, String s, int just) {
        return this.mktext(100L, 0L, c, c, x, y, x, y, s, just).setstatic();
    }

    public tgo2 mktext(long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, String str, int just) {
        tgo2 t = new tgo2();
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

    public tgo2 mkcntword(long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int cnt0, int cnt1, int just) {
        tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.justify = just;
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(cnt0, 0);
        t.setpos4(cnt1, 0);
        t.settext("" + cnt0);
        t.setfont(this.myf);
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(6);
        return t;
    }

    public tgo2 mkexttype(int exttype, Color c, int x1, int y1, int x3, int y3, float[] v) {
        return this.mkexttype(exttype, 100L, 0L, c, c, x1, y1, x1, y1, x3, y3, x3, y3, v).setstatic();
    }

    public tgo2 mkexttype(int exttype, long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4, float[] v) {
        tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        t.setpos3(x3, y3);
        t.setpos4(x4, y4);
        t.vext = v;
        t.setcol(c1, c2);
        t.settimes(dur, trig);
        this.curpage.addElement(t);
        t.setmotiontype(this.mtype);
        t.setendtype(this.etype);
        t.settype(8 + exttype);
        return t;
    }

    public tgo2 mkfrect(Color c, int x, int y, int w, int h) {
        return this.mkfrect(100L, 0L, c, c, x, y, w, h, x, y, w, h).setstatic();
    }

    public tgo2 mkrect(Color c, int x, int y, int w, int h) {
        return this.mkrect(100L, 0L, c, c, x, y, w, h, x, y, w, h).setstatic();
    }

    public tgo2 mkimg(long dur, long trig, Color c1, Color c2, int x1, int y1, int x2, int y2, String str) {
        tgo2 t = new tgo2();
        t.setid(this.ids++);
        t.setpos1(x1, y1);
        t.setpos2(x2, y2);
        MediaTracker mt = new MediaTracker(this.app);
        t.im = this.app.getImage(this.app.getCodeBase(), str);
        mt.addImage(t.im, 0);
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading " + str);
            return null;
        }
        int w = t.im.getWidth(this.app);
        int h = t.im.getHeight(this.app);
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

    public tgo2 mkrect(long dur, long trig, Color c1, Color c2, int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        tgo2 t = new tgo2();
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

    public tgo2 mkfrect(long dur, long trig, Color c1, Color c2, int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        tgo2 t = new tgo2();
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
        t.settype(5);
        return t;
    }
}
