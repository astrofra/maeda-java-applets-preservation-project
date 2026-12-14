import java.util.Date;
import java.util.StringTokenizer;
import java.applet.Applet;
import java.awt.image.ImageObserver;
import java.awt.Event;
import java.awt.Image;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.applet.AudioClip;
import java.awt.Graphics;
import java.awt.Color;
import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

class game3panel extends IdlePanel3
{
    long curt;
    long tstart;
    Random ran;
    int totalscore;
    int maxlives;
    int nlives;
    int thisscore;
    int levelc;
    boolean nigorop;
    boolean sndmixp;
    Color fgcol;
    Color bgcol;
    Color pyloncol;
    Color timecol;
    int winstep;
    Graphics backimg;
    long gamestartt;
    int nhit;
    int scoreindx;
    int scoreindy;
    int scoreindtexty;
    final long timestep = 100L;
    AudioClip sp2snd;
    long sp2sndt;
    int[] webcolhexarr;
    Color[] webcol;
    int[] webpinks;
    int[] webblues;
    final int st_IDLE = 0;
    final int st_PLAY = 1;
    final int st_CONT = 2;
    final int st_GAMEOVER = 3;
    final int st_TIMEOUT = 4;
    final int st_WIN = 5;
    final int st_SHOWSCORES = 6;
    int state;
    long statecht;
    boolean statejustchangedp;
    String scorestr;
    int scoreposx;
    int[] trackspec;
    int[] heightspec;
    int[] tspec;
    int[] tspectot;
    int[] b1;
    int[] b2;
    int[] x1s;
    int[] x2s;
    int[] ys;
    int[] x1sc;
    int[] x2sc;
    int[] ysc;
    int[] ph;
    int[] xscr;
    int[] yscr;
    Rectangle r1;
    Rectangle r2;
    Rectangle r3;
    int lastgp2track;
    int lastgp2height;
    int maxnt;
    int maxnm;
    int maxdt;
    int tott;
    int lanewidth;
    Color[] cols;
    Color[] cols2;
    long taccelstart;
    long tstartoff;
    long lastdt;
    long laststart;
    boolean lastcycstoppedp;
    long lastcurt;
    long accel;
    int curscore;
    static int[] pys;
    static int[] pyas;
    static int[] pxbs;
    static int[] pxv;
    static int[] pyv;
    static Point[][] pgrid;
    static boolean pinitp;
    Font f;
    Rectangle butr;
    String topgamelist;
    final int maxtgl = 10;
    int[] scores;
    int[] levels;
    String[] names;
    int shisw;
    int shish;
    Image shisim;
    int jmimw;
    int jmimh;
    char[] jmarr;
    Image jmim;
    Image jmim2;
    char[] shischars;
    int cryptcode;
    int hrs;
    int mins;
    int secs;
    int realsecs;
    String timestr;
    AudioClip[] snds;
    AudioClip[] snds2;
    boolean soundp;
    boolean sndloadedp;
    boolean newsoundp;
    int[] sndsubset;
    boolean sndsubsetp;
    int th;
    boolean restartp;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    char[] ffchars;
    final int ww = 215;
    final int hh = 7;
    
    public boolean keyDown(final Event ev, final int key) {
        return true;
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public void dolevelinits(final boolean newracep) {
        if (newracep) {
            this.newrace((this.levelc - 1) / 20.0f);
            return;
        }
        this.racereset();
    }
    
    public Color gray(final float val) {
        final int g = (int)(val * 255.0f);
        final Color c = new Color(g, g, g);
        return c;
    }
    
    public void sndplay2(final int n) {
        if (!this.sndloadedp) {
            return;
        }
        if (!this.soundp) {
            return;
        }
        if (this.sndmixp) {
            this.snds[n].play();
            return;
        }
        if (this.sp2snd != null && this.curt - this.sp2sndt < 500L) {
            this.sp2snd.stop();
        }
        (this.sp2snd = this.snds[n]).play();
        this.sp2sndt = this.curt;
    }
    
    public void buildwebcols() {
        for (int i = 0; i < 216; ++i) {
            this.webcol[i] = new Color(this.webcolhexarr[i]);
        }
    }
    
    public void drawwebcols(final Graphics g) {
        final int n = 16;
        final int dim = super.cbw / n;
        new Font("System", 9, 0);
        for (int k = 0; k < 216; ++k) {
            final int i = k % n;
            final int j = k / n;
            g.setColor(this.webcol[k]);
            g.fillRect(i * dim, j * dim, dim, dim);
            g.setColor(Color.black);
            g.drawString("" + k, i * dim - 1, j * dim + dim - 2 - 1);
            g.setColor(Color.white);
            g.drawString("" + k, i * dim, j * dim + dim - 2);
        }
    }
    
    public void statechange(final int st) {
        this.statecht = this.curt;
        this.state = st;
        this.statejustchangedp = true;
    }
    
    public void setscore(final int newscore) {
        this.totalscore = newscore;
        this.scorestr = this.totalscore + " L" + this.levelc;
        this.scoreposx = this.scoreindx - this.scorestr.length() * 12 - 5;
    }
    
    public void drawscore(final Graphics g) {
        g.setColor(Color.gray);
        this.zdraws2(g, this.scorestr, this.scoreposx, this.scoreindtexty, 2);
    }
    
    public void drawlives(final Graphics g) {
        final String s = this.nlives + " MORE";
        g.setColor(Color.green);
        this.zdraws2(g, s, this.scoreindx + 8, this.scoreindtexty, 2);
    }
    
    public void drawdecals(final Graphics g) {
        g.drawImage(this.shisim, 8, 9, this);
        g.drawImage(this.jmim, super.cbw - 14, super.cbh - 73, this);
    }
    
    public void dogameinits() {
        this.dolevelinits(true);
        final Color foo = this.blend(this.bgcol, this.pyloncol, 0.75f);
        final Color foo2 = this.blend(this.bgcol, this.pyloncol, 0.25f);
        for (int i = 0; i < this.maxnm; ++i) {
            this.cols[i] = this.blend(foo, foo2, i / (float)(this.maxnm - 1));
            this.cols2[i] = this.blend(foo, this.timecol, i / (float)(this.maxnm - 1));
        }
    }
    
    public int getpoints2(final int[] d, final int[] ls, final int[] tls, final int n, int start, final int pace, final int paceoff, final int[] vals, final int m, final int guess) {
        int curlen = 0;
        int curind = 0;
        start += paceoff;
        int i;
        if (guess == -1) {
            for (i = 0; i < n && start >= curlen + ls[i]; curlen += ls[i], ++i) {}
        }
        else {
            for (i = guess, curlen = tls[i], i = guess; i < n && start >= curlen + ls[i]; curlen += ls[i], ++i) {}
        }
        curind = i;
        final int mystart = i;
        int cur = start;
        for (i = 0; i < m; ++i) {
            if (cur > curlen + ls[curind]) {
                curlen += ls[curind];
                ++curind;
            }
            if (curind >= n - 1) {
                while (i < m) {
                    vals[i] = d[n - 1];
                    ++i;
                }
                break;
            }
            int ind1 = curind;
            final int base = ls[curind];
            final int off = cur - curlen;
            int ind2;
            if (ind1 >= n - 1) {
                ind1 = n - 1;
                ind2 = n - 1;
            }
            else if (ind1 == n - 2) {
                ind2 = ind1;
            }
            else {
                ind2 = ind1 + 1;
            }
            if (d[ind1] < d[ind2]) {
                vals[i] = (int)(d[ind1] + (d[ind2] - d[ind1]) * (1.0 - (Math.cos(3.141592653589793 * off / base) + 1.0) / 2.0));
            }
            else if (d[ind1] > d[ind2]) {
                vals[i] = (int)(d[ind1] + (d[ind2] - d[ind1]) * (1.0 - (Math.cos(3.141592653589793 * off / base) + 1.0) / 2.0));
            }
            else {
                vals[i] = d[ind1];
            }
            cur += pace;
        }
        return mystart;
    }
    
    public void racereset() {
        this.tstartoff = 0L;
        this.lastdt = 0L;
        this.accel = 0L;
        this.tstart = System.currentTimeMillis();
        this.laststart = 0L;
        this.taccelstart = -1L;
        this.lastgp2track = -1;
        this.lastgp2height = -1;
        this.lastcycstoppedp = false;
    }
    
    public void newrace(final float complexity) {
        final int nt = this.maxnt;
        final int nm = this.maxnm;
        final int dt = this.maxdt;
        this.racereset();
        if (this.trackspec == null) {
            this.trackspec = new int[nt];
            this.tspec = new int[nt];
            this.tspectot = new int[nt];
            this.heightspec = new int[nt];
            this.b1 = new int[nm];
            this.b2 = new int[nm];
            this.cols = new Color[nm];
            this.cols2 = new Color[nm];
            this.x1s = new int[nm];
            this.x2s = new int[nm];
            this.ys = new int[nm];
            this.x1sc = new int[nm];
            this.x2sc = new int[nm];
            this.ysc = new int[nm];
            this.ph = new int[nm];
        }
        while (this.tott < 63000) {
            this.tott = 0;
            for (int i = 0; i < nt; ++i) {
                this.trackspec[i] = (int)((this.ran.nextFloat() - 0.5f) * (complexity * 250.0f + 150.0f));
                this.heightspec[i] = (int)(this.ran.nextFloat() * (0.0f + complexity * 250.0f));
                if (i == 0) {
                    this.tspectot[i] = 0;
                }
                else {
                    this.tspectot[i] = this.tspectot[i - 1] + this.tspec[i - 1];
                }
                this.tspec[i] = (int)(this.ran.nextFloat() * 0.5f * (1.0f - complexity) * dt + dt);
                this.tott += this.tspec[i];
            }
            this.sp("total time: " + this.tott);
            this.lanewidth = (int)((1.0f - complexity) * 30.0f + 70.0f);
        }
    }
    
    public void drawgamefield(final Graphics g) {
        final int nt = this.maxnt;
        final int nm = this.maxnm;
        final int dt = this.maxdt;
        long newaccel = 0L;
        g.setColor(this.bgcol);
        g.fillRect(0, 0, super.cbw, super.cbh);
        this.drawdecals(g);
        g.setColor(Color.darkGray);
        final long curt;
        final long tc = curt = System.currentTimeMillis();
        final int lw = this.lanewidth;
        int start;
        if (this.lastcycstoppedp) {
            start = (int)this.laststart;
            this.tstartoff += curt - this.lastcurt;
        }
        else {
            start = (int)(curt - this.tstart - this.tstartoff + this.accel);
        }
        this.lastdt = start - this.laststart;
        this.laststart = start;
        this.lastcurt = curt;
        final int thissec = (int)(curt - this.tstart) / 1000;
        final int tracksec = start / 1000;
        this.curscore = 60 - thissec;
        if (tracksec > 59) {
            if (this.state == 1) {
                this.statechange(5);
            }
            else if (this.state == 0 || this.state == 6) {
                this.newrace(this.ran.nextFloat() * 0.8f);
            }
        }
        if (thissec > 59) {
            this.statechange(4);
        }
        int motion = 300;
        final int pace = dt / nm;
        if (super.mbutton && !this.lastcycstoppedp) {
            if (this.taccelstart == -1L) {
                this.taccelstart = curt;
            }
            long wt = curt - this.taccelstart;
            if (wt > 3000L) {
                wt = 3000L;
            }
            motion = (int)(300L - 100L * wt / 3000L);
            newaccel = pace * 4 * this.lastdt * wt / 600L / 3000L;
        }
        else {
            this.taccelstart = -1L;
        }
        this.lastgp2track = this.getpoints2(this.trackspec, this.tspec, this.tspectot, nt, start, pace, 0, this.b1, nm, this.lastgp2track);
        this.lastgp2height = this.getpoints2(this.heightspec, this.tspec, this.tspectot, nt, start, pace, 0, this.b2, nm, this.lastgp2height);
        for (int i = 0; i < nm; ++i) {
            final int x1 = this.b1[i] - lw;
            final int x2 = this.b1[i] + lw;
            final int y = this.b2[i] - (nm - 1 - i) * 15;
            this.x1sc[i] = x1;
            this.x2sc[i] = x2;
            this.ysc[i] = y;
        }
        final float a = start % motion / (float)motion;
        final int ylev = super.cbh / 3;
        int lasttval = (start + pace * (nm - 2)) / 1000;
        for (int i = nm - 2; i >= 0; --i) {
            final int tval = (start + pace * i) / 1000;
            int x3 = (int)(a * (this.x1sc[i] - this.x1sc[i + 1]) + this.x1sc[i + 1] + 0.5f);
            int x4 = (int)(a * (this.x2sc[i] - this.x2sc[i + 1]) + this.x2sc[i + 1] + 0.5f);
            int y2 = (int)(a * (this.ysc[i] - this.ysc[i + 1]) + this.ysc[i + 1] + 0.5f);
            final float h = (i + 1) * a + (1.0f - a) * (i + 2);
            x3 = (int)(x3 / h + 0.5f);
            x4 = (int)(x4 / h + 0.5f);
            y2 = (int)(y2 / h + 0.5f);
            this.ph[i] = (int)(70.0f / h + 0.5f);
            final int b = this.ph[i] / 5;
            this.x1s[i] = super.cbx + x3 * 2;
            this.x2s[i] = super.cbx + x4 * 2;
            this.ys[i] = ylev - y2;
            x3 = this.x1s[i];
            x4 = this.x2s[i];
            y2 = this.ys[i];
            g.setColor(this.bgcol);
            g.fillRect(x3, y2, x4 - x3, super.cbh);
            g.setColor(this.cols[i]);
            g.drawLine(0, y2, x3, y2);
            g.drawLine(super.cbw, y2, x4, y2);
            g.setColor(this.cols2[i]);
            if (lasttval != tval) {
                this.zdraws(g, tval + 1 + "", x4, y2 - 7 * b, b);
                if (tval + 1 > 9) {
                    this.zdraws(g, tval + 1 + "", x3 - b * 11, y2 - 7 * b, b);
                }
                else {
                    this.zdraws(g, tval + 1 + "", x3 - b * 5, y2 - 7 * b, b);
                }
            }
            else {
                g.setColor(this.pyloncol);
                g.drawLine(x3, y2 - this.ph[i] / 2, x3, y2);
                g.drawLine(x4, y2 - this.ph[i] / 2, x4, y2);
            }
            lasttval = tval;
        }
        for (int i = 0; i < 2; ++i) {
            int x3 = this.x1sc[i];
            int x4 = this.x2sc[i];
            int y2 = this.ysc[i];
            final float h = (float)(i + 1);
            x3 = (int)(x3 / h + 0.5f);
            x4 = (int)(x4 / h + 0.5f);
            y2 = (int)(y2 / h + 0.5f);
            this.x1sc[i] = super.cbx + x3 * 2;
            this.x2sc[i] = super.cbx + x4 * 2;
            this.ysc[i] = ylev - y2;
        }
        final int dx1 = this.x2sc[0] - this.x1sc[0];
        final int dx2 = this.x2sc[1] - this.x1sc[1];
        int a2 = dx1 / 2 + this.x1sc[0];
        int a3 = dx2 / 2 + this.x1sc[1];
        final int xcent = a2;
        int dm = super.mx - xcent;
        if (this.state == 0 || this.state == 6) {
            dm = 0;
        }
        a2 += dm;
        a3 += dm * dx2 / dx1;
        final int l1 = a2 - (int)(dx1 * 0.2);
        final int l2 = a3 - (int)(dx2 * 0.2);
        final int r1 = a2 + (int)(dx1 * 0.2);
        final int r2 = a3 + (int)(dx2 * 0.2);
        if (l1 - 10 < this.x1sc[0] || l2 - 10 < this.x1sc[1] || r1 + 10 > this.x2sc[0] || r2 + 10 > this.x2sc[1]) {
            if (curt % 500L > 250L) {
                g.setColor(Color.darkGray);
            }
            else {
                g.setColor(Color.red);
            }
            this.tstartoff += this.lastdt;
            this.lastcycstoppedp = true;
        }
        else {
            g.setColor(this.fgcol);
            this.lastcycstoppedp = false;
            if (super.mbutton) {
                this.accel += newaccel;
            }
        }
        if (thissec > 56 && curt % 500L > 250L) {
            g.setColor(Color.lightGray);
        }
        this.drawpstr(g, (thissec > 9) ? ("" + thissec) : ("0" + thissec), a2 - (int)(dx1 * 0.2), a2 + (int)(dx1 * 0.2), a3 - (int)(dx2 * 0.2), a3 + (int)(dx2 * 0.2), this.ysc[0] - this.ysc[1], this.ysc[0]);
    }
    
    public void drawpstr(final Graphics g, final String str, final int a, final int c, final int d, final int f, final int e, final int ylevel) {
        final int n = 8;
        final int nbloks = 12;
        if (e == 0) {
            return;
        }
        if (!game3panel.pinitp) {
            for (int i = 0; i < 12; ++i) {
                for (int j = 0; j < 8; ++j) {
                    game3panel.pgrid[i][j] = new Point(0, 0);
                }
            }
            game3panel.pinitp = true;
        }
        for (int i = 0; i < n; ++i) {
            game3panel.pys[i] = 4096 * i / (i + 3);
        }
        final int m1 = (d - a) * 4096 / e;
        final int m2 = (f - c) * 4096 / e;
        for (int i = 0; i < n; ++i) {
            final int y = game3panel.pys[i] * e / 4096;
            game3panel.pys[i] = ylevel - y;
            game3panel.pyas[i] = m1 * y / 4096 + a;
            game3panel.pxbs[i] = m2 * y / 4096 + c;
        }
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < nbloks; ++j) {
                game3panel.pgrid[j][i].x = (game3panel.pxbs[i] - game3panel.pyas[i]) * j / (nbloks - 1) + game3panel.pyas[i];
                game3panel.pgrid[j][i].y = game3panel.pys[i];
            }
        }
        final char ch1 = str.charAt(0);
        final char ch2 = str.charAt(1);
        int ss;
        int s = ss = (ch1 - '0') * 5;
        for (int j = 6; j >= 0; --j) {
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    game3panel.pxv[0] = game3panel.pgrid[i][j].x;
                    game3panel.pyv[0] = game3panel.pgrid[i][j].y;
                    game3panel.pxv[1] = game3panel.pgrid[i + 1][j].x;
                    game3panel.pyv[1] = game3panel.pgrid[i + 1][j].y;
                    game3panel.pxv[2] = game3panel.pgrid[i + 1][j + 1].x;
                    game3panel.pyv[2] = game3panel.pgrid[i + 1][j + 1].y;
                    game3panel.pxv[3] = game3panel.pgrid[i][j + 1].x;
                    game3panel.pyv[3] = game3panel.pgrid[i][j + 1].y;
                    g.fillPolygon(game3panel.pxv, game3panel.pyv, 4);
                }
                ++s;
            }
            ss += 215;
        }
        s = (ss = (ch2 - '0') * 5);
        for (int j = 6; j >= 0; --j) {
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    game3panel.pxv[0] = game3panel.pgrid[i + 6][j].x;
                    game3panel.pyv[0] = game3panel.pgrid[i + 6][j].y;
                    game3panel.pxv[1] = game3panel.pgrid[i + 1 + 6][j].x;
                    game3panel.pyv[1] = game3panel.pgrid[i + 1 + 6][j].y;
                    game3panel.pxv[2] = game3panel.pgrid[i + 1 + 6][j + 1].x;
                    game3panel.pyv[2] = game3panel.pgrid[i + 1 + 6][j + 1].y;
                    game3panel.pxv[3] = game3panel.pgrid[i + 6][j + 1].x;
                    game3panel.pyv[3] = game3panel.pgrid[i + 6][j + 1].y;
                    g.fillPolygon(game3panel.pxv, game3panel.pyv, 4);
                }
                ++s;
            }
            ss += 215;
        }
    }
    
    public boolean dobut(final Graphics g, final String s, final boolean mb, final long curt) {
        final int slen = 6 * s.length();
        final int oh = 24;
        final int ow = 16 + slen;
        boolean val = false;
        this.butr.x = super.cbx - ow / 2;
        this.butr.y = super.cbh - 3 * oh * 2;
        this.butr.width = ow;
        this.butr.height = oh - 1;
        if (curt % 500L > 250L) {
            g.setColor(Color.darkGray);
        }
        else {
            g.setColor(Color.white);
        }
        if (this.butr.inside(super.mx, super.my)) {
            g.setColor(Color.orange);
            if (mb) {
                g.setColor(Color.red);
                val = true;
            }
        }
        g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
        this.zdraws(g, s, this.butr.x + ow / 2 - slen / 2 + 1, this.butr.y + 8, 1);
        return val;
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        final long warpdt = 1500L;
        if (super.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        this.buildtimestr();
        if (this.shisim == null) {
            this.dovanityinits(g);
            this.scoreindx = super.cbw - 90;
            this.scoreindy = 10;
            this.scoreindtexty = this.scoreindy + 14;
        }
        if (this.topgamelist != null) {
            this.state = 6;
        }
        switch (this.state) {
            case 5: {
                final long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    ++this.levelc;
                    this.thisscore = this.curscore;
                    this.setscore(this.totalscore + this.thisscore);
                }
                this.drawgamefield(super.offg);
                if (dt < warpdt) {
                    if (this.curt % 200L > 100L) {
                        g.setColor(Color.gray);
                    }
                    else {
                        super.offg.setColor(Color.white);
                    }
                    this.zdraws(super.offg, "WIN", super.cbx - 41 + 2, super.cby - 5 - 32, 4);
                    int v = (int)(this.thisscore * dt * 2L / warpdt);
                    if (v < 0) {
                        v = 0;
                    }
                    if (v > this.thisscore) {
                        v = this.thisscore;
                    }
                    if (v < 10) {
                        this.zdraws(super.offg, "" + v, super.cbx - 13 + 2, super.cby - 5 + 32, 4);
                    }
                    else {
                        this.zdraws(super.offg, "" + v, super.cbx - 27 + 2, super.cby - 5 + 32, 4);
                    }
                }
                else {
                    this.racereset();
                    this.statechange(2);
                }
                this.drawscore(super.offg);
                break;
            }
            case 4: {
                final long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    --this.nlives;
                    if (this.nlives == 0) {
                        this.statechange(3);
                        return;
                    }
                }
                if (this.dobut(g, "AGAIN", super.mbutton, this.curt)) {
                    this.dolevelinits(false);
                    this.statechange(1);
                }
                if (this.levelc > 1) {
                    this.drawscore(super.offg);
                }
                this.drawlives(super.offg);
                break;
            }
            case 1: {
                this.statejustchangedp = false;
                if (this.curt - this.statecht < 2000L) {
                    final int n = (int)(3L - (this.curt - this.statecht) / 500L);
                    this.tstart = this.curt;
                    this.drawgamefield(super.offg);
                    this.racereset();
                    for (int i = 0; i < 4; ++i) {
                        if (i == n) {
                            switch (n) {
                                case 3: {
                                    g.setColor(Color.red);
                                    break;
                                }
                                case 2: {
                                    g.setColor(Color.orange);
                                    break;
                                }
                                case 1: {
                                    g.setColor(Color.green);
                                    break;
                                }
                                default: {
                                    g.setColor(Color.white);
                                    break;
                                }
                            }
                        }
                        else {
                            g.setColor(Color.darkGray);
                        }
                        this.zdraws(g, "" + i, super.cbx - 9, super.cbh / 3 - i * 30 + 16, 3);
                    }
                }
                else {
                    this.drawgamefield(super.offg);
                }
                this.drawscore(super.offg);
                break;
            }
            case 0: {
                this.statejustchangedp = false;
                this.drawgamefield(super.offg);
                if (this.dobut(g, "START", super.mbutton, this.curt)) {
                    this.statechange(1);
                    this.nhit = 0;
                    this.gamestartt = this.curt;
                    this.levelc = 1;
                    this.setscore(0);
                    this.nlives = 3;
                    this.dolevelinits(true);
                    break;
                }
                break;
            }
            case 2: {
                this.statejustchangedp = false;
                this.tstart = this.curt;
                this.racereset();
                this.drawgamefield(super.offg);
                if (this.dobut(g, "NEXT", super.mbutton, this.curt)) {
                    this.dolevelinits(true);
                    this.statechange(1);
                }
                if (this.levelc > 1) {
                    this.drawscore(super.offg);
                }
                this.drawlives(super.offg);
                break;
            }
            case 3: {
                this.statejustchangedp = false;
                this.drawscore(g);
                if (this.curt % 1000L > 300L) {
                    g.setColor(Color.red);
                }
                else {
                    g.setColor(Color.orange);
                }
                this.zdraws(g, "GAME OVER", super.cbx - 55 + 2, super.cby - 5, 2);
                break;
            }
            case 6: {
                final int cr = super.cbh / 14;
                final int x = super.cbx;
                int y = (super.cbh - cr * 10) / 2;
                g.setFont(this.f);
                this.drawgamefield(super.offg);
                for (int j = 0; j < 10; ++j) {
                    final int offx = (this.secs - (9 - j) * 6) * super.cbw / 60;
                    g.setColor(Color.gray);
                    final String s = "L" + this.levels[j] + " " + this.scores[j];
                    this.zdraws(g, s, offx + x, y - 7, 1);
                    this.zdraws(g, s, offx + x - super.cbw, y - 7, 1);
                    this.zdraws(g, s, offx + x + super.cbw, y - 7, 1);
                    g.setColor(Color.white);
                    final int dx = g.getFontMetrics().stringWidth(this.names[j]);
                    g.drawString(this.names[j], offx + x - 8 - dx, y);
                    g.drawString(this.names[j], offx + x - 8 - dx - super.cbw, y);
                    g.drawString(this.names[j], offx + x - 8 - dx + super.cbw, y);
                    g.setColor(Color.magenta);
                    this.zdraws(g, "" + (j + 1), offx + x - 8 - dx - 16, y - 7, 2);
                    this.zdraws(g, "" + (j + 1), offx + x - 8 - dx - 16 - super.cbw, y - 7, 2);
                    this.zdraws(g, "" + (j + 1), offx + x - 8 - dx - 16 + super.cbw, y - 7, 2);
                    y += cr;
                }
                break;
            }
        }
        if (this.state == 0 || this.state == 2 || this.state == 5 || this.state == 4 || this.state == 6) {
            g.setColor(Color.lightGray);
            this.zdraws2(g, this.timestr, 16, super.cbh - 48, 2);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
        if (this.restartp) {
            this.state = 0;
            this.totalscore = 0;
            this.thisscore = 0;
            this.levelc = 1;
            super.offg.setColor(Color.black);
            super.offg.fillRect(0, 0, super.cbw, super.cbh);
            this.restartp = false;
            this.nlives = this.maxlives;
        }
        gv.drawImage(super.im, 0, 0, this);
    }
    
    public game3panel(final Applet a, final boolean loadsndsp, final int crypt, final boolean col256p, final boolean hqsoundp) {
        super(a);
        this.ran = new Random();
        this.maxlives = 3;
        this.nlives = this.maxlives;
        this.levelc = 1;
        this.nigorop = false;
        this.sndmixp = false;
        this.fgcol = Color.white;
        this.bgcol = Color.black;
        this.pyloncol = Color.orange;
        this.timecol = Color.green;
        this.winstep = 2;
        this.scoreindx = -100;
        this.scoreindy = -100;
        this.scoreindtexty = -100;
        this.webcolhexarr = new int[] { 16777215, 16777166, 16777116, 16777059, 16777009, 16776960, 16764671, 16764622, 16764572, 16764515, 16764465, 16764416, 16751871, 16751822, 16751772, 16751715, 16751665, 16751616, 16737279, 16737230, 16737180, 16737123, 16737073, 16737024, 16724479, 16724430, 16724380, 16724323, 16724273, 16724224, 16711935, 16711886, 16711836, 16711779, 16711729, 16711680, 13565951, 13565902, 13565852, 13565795, 13565745, 13565696, 13553407, 13553358, 13553308, 13553251, 13553201, 13553152, 13540607, 13540558, 13540508, 13540451, 13540401, 13540352, 13526015, 13525966, 13525916, 13525859, 13525809, 13525760, 13513215, 13513166, 13513116, 13513059, 13513009, 13512960, 13500671, 13500622, 13500572, 13500515, 13500465, 13500416, 10289151, 10289102, 10289052, 10288995, 10288945, 10288896, 10276607, 10276558, 10276508, 10276451, 10276401, 10276352, 10263807, 10263758, 10263708, 10263651, 10263601, 10263552, 10249215, 10249166, 10249116, 10249059, 10249009, 10248960, 10236415, 10236366, 10236316, 10236259, 10236209, 10236160, 10223871, 10223822, 10223772, 10223715, 10223665, 10223616, 6553599, 6553550, 6553500, 6553443, 6553393, 6553344, 6541055, 6541006, 6540956, 6540899, 6540849, 6540800, 6528255, 6528206, 6528156, 6528099, 6528049, 6528000, 6513663, 6513614, 6513564, 6513507, 6513457, 6513408, 6500863, 6500814, 6500764, 6500707, 6500657, 6500608, 6488319, 6488270, 6488220, 6488163, 6488113, 6488064, 3276799, 3276750, 3276700, 3276643, 3276593, 3276544, 3264255, 3264206, 3264156, 3264099, 3264049, 3264000, 3251455, 3251406, 3251356, 3251299, 3251249, 3251200, 3236863, 3236814, 3236764, 3236707, 3236657, 3236608, 3224063, 3224014, 3223964, 3223907, 3223857, 3223808, 3211519, 3211470, 3211420, 3211363, 3211313, 3211264, 65535, 65486, 65436, 65379, 65329, 65280, 52991, 52942, 52892, 52835, 52785, 52736, 40191, 40142, 40092, 40035, 39985, 39936, 25599, 25550, 25500, 25443, 25393, 25344, 12799, 12750, 12700, 12643, 12593, 12544, 255, 206, 156, 99, 49, 0 };
        this.webcol = new Color[216];
        this.webpinks = new int[] { 6, 12, 30, 24, 18, 19, 20, 32, 33, 13, 14, 25, 26, 7 };
        this.webblues = new int[] { 162, 163, 198, 199 };
        this.statejustchangedp = false;
        this.scorestr = "";
        this.xscr = new int[5];
        this.yscr = new int[5];
        this.r1 = new Rectangle();
        this.r2 = new Rectangle();
        this.r3 = new Rectangle();
        this.lastgp2track = -1;
        this.lastgp2height = -1;
        this.maxnt = 65;
        this.maxnm = 15;
        this.maxdt = 1000;
        this.taccelstart = -1L;
        this.tstartoff = -1L;
        this.lastcycstoppedp = false;
        this.f = new Font("System", 0, 12);
        this.butr = new Rectangle();
        this.scores = new int[10];
        this.levels = new int[10];
        this.names = new String[10];
        this.shisw = 65;
        this.shish = 12;
        this.jmimw = 52;
        this.jmimh = 10;
        this.jmarr = new char[] { '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0' };
        this.shischars = new char[] { '\n', '\u0001', 'O', '\u0001', '\u0086', '\u0001', 'v', '\u0001', '`', '\u0001', '!', ':', '\u0001', '\u0004', '\u0001', '\u0090', '\u0001', '\u00d0', '\u0001', 'U', '\u0001', '!', '\u0001', 'Y', '\u0001', 'x', '\u0001', '\r', '\u0003', '\u0001', '&', '\u0001', ';', '\u0001', '\u0006', '\u0001', '(', '\u0001', '9', '\u0001', '\u0003', '\u0006', '\u0001', '\u001f', '\u0001', 'd', '\u0001', ']', '\u0001', '\u001f', '\u0001', '7', '\u0001', 'P', '\u0001', 'R', '\u0001', 'R', '\u0001', 'S', '\u0001', 'V', '\u0001', '0', '\u0001', '\t', '\u0001', 'B', '\u0001', '\u0017', '\u0001', '\r', '\u0001', 'B', '\u0001', 'P', '\u0001', 'R', '\u0001', 'N', '\u0001', 'A', '\u0001', '\u0015', '\u0005', '\u0001', '\u001c', '\u0001', 'V', '\u0001', 'o', '\u0001', 'g', '\u0001', 'F', '\u0001', '\b', '\n', '\u0001', 'r', '\u0001', '\u00ee', '\u0001', '7', '\u0002', '\u0001', 'i', '\u0001', '\u00e1', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e0', '\u0001', '\u0013', '\u0001', '\u0097', '\u0001', '\u00cc', '\u0001', '\f', '\u0005', '\u0001', '?', '\u0001', '»', '\u0001', 'p', '\u0001', '<', '\u0001', '4', '\u0001', '\u00d6', '\u0001', '\u00c9', '\u0001', 'u', '\u0001', 'w', '\u0001', 'x', '\u0001', '~', '\u0001', 'D', '\u0001', '6', '\u0001', '\u00f5', '\u0001', 'T', '\u0001', '2', '\u0001', '\u00f6', '\u0001', '«', '\u0001', 's', '\u0001', '}', '\u0001', '\u0098', '\u0001', '¹', '\u0001', '`', '\u0003', '\u0001', 'M', '\u0001', '¹', '\u0001', '\u0087', '\u0001', 'Z', '\u0001', 'a', '\u0001', '\u009e', '\u0001', '\u00ad', '\u0001', '(', '\b', '\u0001', '\u001e', '\u0001', '\u00e7', '\u0001', '\u0093', '\u0003', '\u0001', 'u', '\u0001', '\u00f0', '\u0001', '+', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e6', '\u0001', '\u0011', '\u0001', '\u009a', '\u0001', '\u00d4', '\u0001', '\f', '\u0004', '\u0001', '\u0013', '\u0001', '\u00ce', '\u0001', '\u007f', '\u0002', '\u0001', '\u001b', '\u0001', '\u00e7', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'X', '\u0001', '5', '\u0001', '\u00ff', '\u0001', 'X', '\u0002', '\u0001', '\u0002', '\u0001', 'W', '\u0001', '\u00ec', '\u0001', 'V', '\u0001', '\0', '\u0001', ';', '\u0001', '\u00e1', '\u0001', 'Z', '\u0003', '\u0001', '\u0007', '\u0001', '¢', '\u0001', '\u00cb', '\u0001', '\u0013', '\u0007', '\u0001', 'k', '\u0001', '\u00fa', '\u0001', '8', '\u0003', '\u0001', 'r', '\u0001', '\u00ea', '\u0001', '%', '\u0003', '\u0001', '\u0089', '\u0001', '\u00e2', '\u0001', '\u0011', '\u0001', '\u0096', '\u0001', '\u00d1', '\u0001', '\f', '\u0004', '\u0001', 'v', '\u0001', '\u00eb', '\u0001', '\u001e', '\u0002', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0088', '\u0005', '\u0001', '6', '\u0001', '\u00fc', '\u0001', 'V', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '§', '\u0001', '\u00c9', '\u0001', '\f', '\u0001', '°', '\u0001', '\u00c9', '\u0005', '\u0001', '\'', '\u0001', '\u00f4', '\u0001', 'i', '\u0007', '\u0001', '¦', '\u0001', '\u00d1', '\u0001', '\u000b', '\u0003', '\u0001', 'n', '\u0001', '\u00f9', '\u0001', '\u009c', '\u0001', '\u0080', '\u0001', '\u0084', '\u0001', '\u0082', '\u0001', '\u00cd', '\u0001', '\u00da', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '³', '\u0001', '\u0001', '\u0002', '\u0001', '\u001c', '\u0001', '\u00dc', '\u0001', '\u00cb', '\u0001', '\u0082', '\u0001', '\u0084', '\u0001', '\u008c', '\u0001', 'B', '\u0001', '\0', '\u0001', '4', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '3', '\u0001', '\u00fe', '\u0001', '[', '\u0004', '\u0001', '\u007f', '\u0001', '\u00ec', '\u0001', '/', '\u0001', '\u00d3', '\u0001', '\u009e', '\u0005', '\u0001', '\u0010', '\u0001', '\u00d9', '\u0001', '\u009c', '\u0006', '\u0001', '\u000f', '\u0001', '\u00db', '\u0001', '¥', '\u0004', '\u0001', 'o', '\u0001', '\u00f3', '\u0001', '}', '\u0001', 'a', '\u0001', 'c', '\u0001', 'a', '\u0001', '¸', '\u0001', '\u00dc', '\u0001', '\u000f', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '8', '\u0001', '\u00fd', '\u0001', 'l', '\u0003', '\u0001', '\u001d', '\u0001', '\u00de', '\u0001', '¹', '\u0001', 'a', '\u0001', 'c', '\u0001', 'h', '\u0001', '1', '\u0001', '\0', '\u0001', '8', '\u0001', '\u00f8', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', '^', '\u0004', '\u0001', '~', '\u0001', '\u00ed', '\u0001', '5', '\u0001', '\u00d2', '\u0001', '\u0098', '\u0005', '\u0001', '\u000f', '\u0001', '\u00d5', '\u0001', '¢', '\u0006', '\u0001', 'U', '\u0001', '\u00fe', '\u0001', 'P', '\u0004', '\u0001', 'r', '\u0001', '\u00e8', '\u0001', ' ', '\u0003', '\u0001', '\u0086', '\u0001', '\u00e1', '\u0001', '\u0011', '\u0001', '\u0097', '\u0001', '\u00d1', '\u0001', '\f', '\u0003', '\u0001', '\u0083', '\u0001', '\u00e9', '\u0001', ' ', '\u0003', '\u0001', '\u001d', '\u0001', '\u00e2', '\u0001', '\u0084', '\u0005', '\u0001', '6', '\u0001', '\u00f7', '\u0001', 'W', '\u0001', '4', '\u0001', '\u00fc', '\u0001', ']', '\u0004', '\u0001', '©', '\u0001', '\u00ce', '\u0001', '\u0011', '\u0001', '¸', '\u0001', '½', '\u0005', '\u0001', ' ', '\u0001', '\u00ec', '\u0001', 'x', '\u0001', '\r', '\u0001', '\u0001', '\u0003', '\u0001', '\t', '\u0001', '\u00d2', '\u0001', '\u00c7', '\u0001', '\f', '\u0004', '\u0001', 's', '\u0001', '\u00ef', '\u0001', ',', '\u0003', '\u0001', '\u008d', '\u0001', '\u00e9', '\u0001', '\u0011', '\u0001', '\u0098', '\u0001', '\u00d4', '\u0001', '\u000b', '\u0002', '\u0001', '\u0016', '\u0001', '\u00df', '\u0001', '\u0086', '\u0004', '\u0001', '\u001d', '\u0001', '\u00e5', '\u0001', '\u0088', '\u0005', '\u0001', ':', '\u0001', '\u00fb', '\u0001', 'X', '\u0001', '4', '\u0001', '\u00ff', '\u0001', 'X', '\u0003', '\u0001', 'I', '\u0001', '\u00f6', '\u0001', 'k', '\u0001', '\0', '\u0001', 'S', '\u0001', '\u00e9', '\u0001', 'F', '\u0004', '\u0001', '\u0088', '\u0001', '\u00de', '\u0001', '\u001a', '\u0001', 'J', '\u0001', 'o', '\u0001', '\u001e', '\u0001', '\f', '\u0001', '!', '\u0001', '¨', '\u0001', '\u00dd', '\u0001', '/', '\u0005', '\u0001', 's', '\u0001', '\u00ed', '\u0001', ',', '\u0003', '\u0001', '\u0092', '\u0001', '\u00e7', '\u0001', '\u000e', '\u0001', '\u0097', '\u0001', '\u00cd', '\u0001', '<', '\u0001', '@', '\u0001', '3', '\u0001', '©', '\u0001', '°', '\u0001', '\u000e', '\u0004', '\u0001', '\u001c', '\u0001', '\u00e0', '\u0001', '\u00c5', '\u0001', 'd', '\u0001', 'g', '\u0001', 'g', '\u0001', 'l', '\u0001', '8', '\u0001', '5', '\u0001', '\u00f9', '\u0001', 'X', '\u0001', '3', '\u0001', '\u00fa', '\u0001', '¢', '\u0001', 'b', '\u0001', 'e', '\u0001', '\u0086', '\u0001', '\u00c8', '\u0001', '\u007f', '\u0001', '\u0003', '\u0001', '\0', '\u0001', '\u0003', '\u0001', 'j', '\u0001', '½', '\u0001', 'k', '\u0001', '@', '\u0001', 'I', '\u0001', '\u0088', '\u0001', '³', '\u0001', '=', '\u0001', '\0', '\u0001', '\u000e', '\u0001', 'U', '\u0001', '\u007f', '\u0001', '\u0087', '\u0001', '®', '\u0001', '£', '\u0001', '+', '\u0006', '\u0001', ')', '\u0001', 'U', '\u0001', '\u000e', '\u0003', '\u0001', '3', '\u0001', 'Q', '\u0001', '\u0006', '\u0001', '6', '\u0001', 'E', '\u0001', '\u001f', '\u0001', 'W', '\u0001', 'x', '\u0001', 'j', '\u0001', '\u000e', '\u0005', '\u0001', '\t', '\u0001', 'I', '\u0001', 'd', '\u0001', 'e', '\u0001', 'e', '\u0001', 'f', '\u0001', 'j', '\u0001', ':', '\u0001', '\u0011', '\u0001', 'Y', '\u0001', '!', '\u0001', '\u0010', '\u0001', 'V', '\u0001', 'e', '\u0001', 'd', '\u0001', 'i', '\u0001', 'a', '\u0001', '0', '\u0005', '\u0001', ',', '\u0001', 'e', '\u0001', 'w', '\u0001', 'r', '\u0001', '^', '\u0001', '\u0016', '\u0004', '\u0001', '\u0010', '\u0001', '\"', '\u0001', '\u001e', '\u0015', '\u0001', '\u0002', '&' };
        this.snds = new AudioClip[37];
        this.snds2 = new AudioClip[64];
        this.soundp = false;
        this.sndloadedp = false;
        this.newsoundp = true;
        this.sndsubset = new int[] { 18, 20, 21, 14, 13, 9, 8 };
        this.sndsubsetp = true;
        this.th = 5;
        this.restartp = false;
        this.ffchars = new char[] { 'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\0', '\0', '\u000e', 's', '¼', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '¼', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '¨', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\0', '\t', '\u00f2', '\u0007', '±', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '¢', '\0', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '£', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '¼', '\0', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '«', 'j', '$', '\u001c', '/', '¸', 'N', 'q', '\u001c', '\u00e0', '\0', '\0', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '¢', 'G', 'G', '\u00f1', '\u008b', ' ', '\u00f8', '¸', '\u008e', '$', 'b', 'O', '\u0080' };
        this.nigorop = col256p;
        this.sndmixp = hqsoundp;
        this.sp("flags set: 256colors is " + this.nigorop);
        this.sp("           hqsound is " + hqsoundp);
        if (this.nigorop) {
            this.buildwebcols();
        }
        this.dogameinits();
        this.topgamelist = super.app.getParameter("topgamers");
        if (this.topgamelist != null) {
            int i = 0;
            if (this.topgamelist.equals("")) {
                this.topgamelist = null;
            }
            else {
                final StringTokenizer st = new StringTokenizer(this.topgamelist, "*");
                while (st.hasMoreTokens()) {
                    final String s = st.nextToken();
                    final StringTokenizer st2 = new StringTokenizer(s, ",");
                    if (i >= 10) {
                        this.sp("gamer list overflow");
                        break;
                    }
                    this.names[i] = st2.nextToken();
                    this.scores[i] = Integer.parseInt(st2.nextToken().trim());
                    this.levels[i++] = Integer.parseInt(st2.nextToken().trim());
                }
            }
            while (i < 10) {
                this.scores[i] = 0;
                this.levels[i] = 0;
                this.names[i] = "open";
                ++i;
            }
        }
        this.cryptcode = crypt;
        this.tstart = System.currentTimeMillis();
        this.soundp = loadsndsp;
    }
    
    public void dovanityinits(final Graphics g) {
        this.initfonts();
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, this.bgcol, this.fgcol);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, this.blend(this.fgcol, this.bgcol, 0.25f), this.bgcol);
    }
    
    public int getscore() {
        int res = 0;
        for (int i = 0; i < 16; ++i) {
            if ((this.totalscore & 1 << i) != 0x0) {
                res |= 1 << i * 2;
            }
            if ((this.cryptcode & 1 << 15 - i) != 0x0) {
                res |= 1 << i * 2 + 1;
            }
        }
        String s = "";
        for (int j = 0; j < 32; ++j) {
            if ((res & 1 << 31 - j) != 0x0) {
                s = "1" + s;
            }
            else {
                s = "0" + s;
            }
        }
        return res;
    }
    
    public int getticket() {
        return this.cryptcode;
    }
    
    public int getlevel() {
        return this.levelc;
    }
    
    public void buildtimestr() {
        final Date d = new Date();
        this.hrs = d.getHours();
        this.mins = d.getMinutes();
        this.secs = d.getSeconds();
        final String c = (this.secs % 2 == 0) ? ":" : " ";
        this.curt = System.currentTimeMillis();
        if (this.hrs > 12) {
            this.hrs -= 12;
        }
        if (this.hrs == 0) {
            this.hrs = 12;
        }
        if (this.hrs < 10) {
            this.timestr = " " + this.hrs;
        }
        else {
            this.timestr = "" + this.hrs;
        }
        if (this.mins < 10) {
            this.timestr = this.timestr + c + "0" + this.mins + c;
        }
        else {
            this.timestr = this.timestr + c + this.mins + c;
        }
        if (this.secs < 10) {
            this.timestr = this.timestr + "0" + this.secs;
        }
        else {
            this.timestr += this.secs;
        }
        this.realsecs = this.secs;
    }
    
    public void setsoundp(final boolean fl) {
        this.soundp = fl;
    }
    
    public void togglesnd() {
        this.newsoundp = true;
        this.soundp = !this.soundp;
    }
    
    public AudioClip myloadsnd(final String s) {
        super.app.getAppletContext().showStatus("loading sound: " + s);
        return super.app.getAudioClip(super.app.getCodeBase(), s);
    }
    
    public boolean insndsubset(final int n) {
        for (int i = 0; i < this.sndsubset.length; ++i) {
            if (this.sndsubset[i] == n) {
                return true;
            }
        }
        return false;
    }
    
    public void loadsndsubset(final Graphics g) {
        int i = 0;
        final Rectangle r = new Rectangle(super.cbw / 4, super.cby + 16, super.cbw / 2, 16);
        final String adir = "aunotes4sm/";
        g.setColor(Color.darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        for (int j = 0; i < 12; ++i, ++j) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + (i + 1) + "a.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 12;
        for (int j = 0; i < 24; ++i, ++j) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + (j + 1) + "b.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 24;
        for (int j = 0; i < 37; ++i, ++j) {
            if (this.insndsubset(i)) {
                this.snds[i] = this.myloadsnd(adir + "x" + (j + 1) + ".au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 0;
        int k = 0;
        while (i < 13) {
            this.snds2[k++] = this.snds[i];
            this.snds2[k++] = this.snds[i + 4];
            this.snds2[k++] = this.snds[i + 7];
            this.snds2[k++] = this.snds[24 + i];
            ++i;
        }
        for (i = 11; i >= 0; --i) {
            this.snds2[k++] = this.snds[24 + i];
        }
        this.soundp = true;
        this.sndloadedp = true;
        super.app.getAppletContext().showStatus("All sounds loaded.");
    }
    
    public void loadsnds(final Graphics g) {
        if (this.sndsubsetp) {
            this.loadsndsubset(g);
            return;
        }
        int i = 0;
        final Rectangle r = new Rectangle(super.cbw / 4, super.cby + 16, super.cbw / 2, 16);
        final String adir = "aunotes4/";
        g.setColor(Color.darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        for (int j = 0; i < 12; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + (i + 1) + "a.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 12;
        for (int j = 0; i < 24; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + (j + 1) + "b.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 24;
        for (int j = 0; i < 37; ++i, ++j) {
            this.snds[i] = this.myloadsnd(adir + "x" + (j + 1) + ".au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
        }
        i = 0;
        int k = 0;
        while (i < 13) {
            this.snds2[k++] = this.snds[i];
            this.snds2[k++] = this.snds[i + 4];
            this.snds2[k++] = this.snds[i + 7];
            this.snds2[k++] = this.snds[24 + i];
            ++i;
        }
        for (i = 11; i >= 0; --i) {
            this.snds2[k++] = this.snds[24 + i];
        }
        this.soundp = true;
        this.sndloadedp = true;
        super.app.getAppletContext().showStatus("All sounds loaded.");
    }
    
    public Image makeim(final char[] arr, final int w, final int h, final Color fore, final Color back) {
        final Image im = this.createImage(w, h);
        final Graphics g = im.getGraphics();
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        for (int j = 0; j < this.jmimh; ++j) {
            for (int i = 0; i < this.jmimw; ++i, ++k) {
                if (arr[k] == '\u0001') {
                    g.drawLine(i, j, i, j);
                }
            }
        }
        return im;
    }
    
    public Image makeimV(final char[] arr, int w, int h, final Color fore, final Color back) {
        final Image im = this.createImage(h, w);
        final Graphics g = im.getGraphics();
        final int dum = w;
        w = h;
        h = dum;
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        for (int j = 0; j < this.jmimh; ++j) {
            for (int i = 0; i < this.jmimw; ++i, ++k) {
                if (arr[k] == '\u0001') {
                    g.drawLine(w - j, i, w - j, i);
                }
            }
        }
        return im;
    }
    
    public void dorestart() {
        this.restartp = true;
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public String convert_from_rlelikecompressed_eps(final char[] c) {
        final int len = c.length;
        String s = "";
        int i = 0;
        while (i != len) {
            final int nk = this.posbyte((byte)c[i++]);
            if (nk == 1) {
                final int v = this.posbyte((byte)c[i++]);
                if (v < 16) {
                    s += "0";
                }
                s += Integer.toHexString(v);
            }
            else {
                for (int k = 0; k < nk; ++k) {
                    s += "00";
                }
            }
        }
        return s;
    }
    
    public Image image_from_epsstr(final String shisstr, final int shisw, final int shish, final Color bc, final Color fc) {
        final Image im = this.createImage(shisw, shish);
        final Graphics sg = im.getGraphics();
        sg.setColor(bc);
        sg.fillRect(0, 0, shisw, shish);
        for (int k = 0; k < shisw * shish; ++k) {
            final int i = k % shisw;
            final int j = k / shisw;
            final int val = Integer.parseInt(shisstr.substring(k * 2, (k + 1) * 2), 16);
            sg.setColor(this.blend(fc, bc, val / 255.0f));
            sg.drawLine(i, j, i, j);
        }
        return im;
    }
    
    public int[] convert_from_compressedbitschars(final char[] c, final int ilen) {
        final byte[] b = new byte[c.length];
        for (int i = 0; i < c.length; ++i) {
            b[i] = (byte)c[i];
        }
        return this.convert_from_compressedbits(b, ilen);
    }
    
    public int[] convert_from_compressedbits(final byte[] b, final int ilen) {
        final int[] s = new int[ilen];
        final int blen = b.length;
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            final byte curb = b[i];
            for (k = 7; k >= 0; --k) {
                if ((curb & 1 << k) != 0x0) {
                    s[j] = 1;
                }
                else {
                    s[j] = 0;
                }
                if (++j >= ilen) {
                    break;
                }
            }
            ++i;
        }
        for (i = 0; i < ilen; ++i) {}
        return s;
    }
    
    public void initfonts() {
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
    }
    
    public void zdraws(final Graphics g, final String s, final int x, final int y, final int b) {
        for (int len = s.length(), i = 0; i < len; ++i) {
            this.zdrawc(g, x + 6 * b * i, y, s.charAt(i), b);
        }
    }
    
    public void zdraws2(final Graphics g, final String s, final int x, final int y, final int b) {
        for (int len = s.length(), i = 0; i < len; ++i) {
            this.zdrawc2(g, x + 6 * b * i, y, s.charAt(i), b);
        }
    }
    
    public void zdrawsV(final Graphics g, final String s, final int x, final int y, final int b) {
        for (int len = s.length(), i = 0; i < len; ++i) {
            this.zdrawcV(g, x, y - 6 * b * i, s.charAt(i), b);
        }
    }
    
    public void zdrawc2(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            int xx = x;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx + 1, yy);
                }
                xx += b;
                ++s;
            }
            yy += b;
            ss += 215;
        }
    }
    
    public void zdrawc(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            int xx = x;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.fillRect(xx, yy, b, b);
                }
                xx += b;
                ++s;
            }
            yy += b;
            ss += 215;
        }
    }
    
    public void zdrawcV(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            yy = y;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy -= b;
                ++s;
            }
            xx += b;
            ss += 215;
        }
    }
    
    static {
        game3panel.pys = new int[8];
        game3panel.pyas = new int[8];
        game3panel.pxbs = new int[8];
        game3panel.pxv = new int[4];
        game3panel.pyv = new int[4];
        game3panel.pgrid = new Point[12][8];
    }
}
