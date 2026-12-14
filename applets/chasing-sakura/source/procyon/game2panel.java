import java.util.Date;
import java.applet.Applet;
import java.awt.image.ImageObserver;
import java.util.StringTokenizer;
import java.awt.Event;
import java.awt.Font;
import java.awt.Rectangle;
import java.applet.AudioClip;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

class game2panel extends IdlePanel3
{
    long curt;
    long tstart;
    Random ran;
    final int startgranularity = 18;
    int maxspeed;
    int[] dxtable;
    int[] dytable;
    int totalscore;
    int maxlives;
    int nlives;
    int thisscore;
    int levelc;
    boolean nigorop;
    boolean sndmixp;
    int winstep;
    Image backim;
    Image backimcp;
    Graphics backimcpg;
    Color[] pinks;
    final int sw = 5;
    final int sh = 7;
    int posc;
    int[] posarrx;
    int[] posarry;
    int[] postargx;
    int[] postargy;
    int[] posarrdeg;
    int[] postargdeg;
    Color[] posarrcol;
    Color[] postargcol;
    int possz;
    Color curscol;
    Color dkbabyblue;
    Color ltbabyblue;
    Color babyblue;
    boolean[] poshitp;
    long[] poshitt;
    Color[] poshitcol;
    boolean[] posdonep;
    int catchrad;
    long lastupdatet;
    int[] dx;
    int[] dy;
    int keyd;
    int[] sakurarr;
    float[] srs;
    double[] sang;
    float[] cos;
    float[] sin;
    boolean csinitp;
    Graphics backimg;
    int[] xs;
    int[] ys;
    String sakura;
    int[] sakurasong;
    int sakurasonglen;
    int[][] qsx;
    int[][] qsy;
    long gamestartt;
    int nhit;
    int scoreindx;
    int scoreindy;
    int scoreindtexty;
    final long timestep = 100L;
    AudioClip sp2snd;
    long sp2sndt;
    int granularity;
    int[] backrads;
    Color[] backcols;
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
    Rectangle butr;
    long statecht;
    boolean statejustchangedp;
    String scorestr;
    int scoreposx;
    Font f;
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
    boolean[] songf;
    long t_song;
    int[] song_done;
    int[] song_fail;
    int[] song_end;
    int[] song_sound;
    int[] mysong;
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
    
    public void parsesong() {
        int cnt = 0;
        final int[] v = { 0, 2, 3, 5, 7, 8, 10 };
        StringTokenizer st = new StringTokenizer(this.sakura, " ");
        while (st.hasMoreTokens()) {
            st.nextToken();
            ++cnt;
        }
        st = new StringTokenizer(this.sakura, " ");
        final int[] arr = new int[cnt];
        this.sakurasonglen = cnt;
        int i = 0;
        while (st.hasMoreTokens()) {
            final String s = st.nextToken();
            final int lev = Integer.parseInt("" + s.charAt(1));
            int num = v[s.charAt(0) - 'a'] + lev * 12;
            if (s.length() > 2) {
                ++num;
            }
            arr[i++] = num + 3;
        }
        this.sakurasong = arr;
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public void foo(final int[] a) {
        for (int i = 0; i < a.length; ++i) {
            this.sp(i + ":" + " " + a[i]);
        }
    }
    
    public void dolevelinits() {
        final int cutoff = 5;
        if (this.levelc < cutoff) {
            this.maxspeed = 10;
        }
        else {
            this.maxspeed = 10 + (int)((this.levelc + 1 - cutoff) * 1.5f + 0.5f);
        }
        final int spd = this.maxspeed;
        this.dxtable = new int[this.maxspeed * 2 + 2];
        this.dytable = new int[this.maxspeed * 2 + 2];
        final int lospd = (int)(spd * 0.25f + 0.5f);
        for (int i = 0; i < 120; ++i) {
            final int dxi = (int)(this.ran.nextFloat() * (spd - 1 - lospd) + 1.0f + lospd) * ((this.ran.nextFloat() > 0.5f) ? 1 : -1);
            final int dyi = (int)(this.ran.nextFloat() * (spd - 1 - lospd) + 1.0f + lospd) * ((this.ran.nextFloat() > 0.5f) ? 1 : -1);
            this.dx[i] = dxi;
            this.dy[i] = dyi;
        }
    }
    
    public Color gray(final float val) {
        final int g = (int)(val * 255.0f);
        final Color c = new Color(g, g, g);
        return c;
    }
    
    public void dogameinits() {
        final double[] angs = { 0.7853981633974483, 2.356194490192345, 3.9269908169872414, 5.497787143782138 };
        final int dim = 50;
        this.parsesong();
        final double rdim = Math.sqrt(2.0) * dim;
        for (int i = 0; i < 360; ++i) {
            final double off = 6.283185307179586 * i / 360.0;
            for (int j = 0; j < 4; ++j) {
                final double a = off + angs[j];
                final double x = rdim * Math.cos(a);
                final double y = rdim * Math.sin(a);
                this.qsx[i][j] = (int)(0.5 + x);
                this.qsy[i][j] = (int)(0.5 + y);
            }
        }
        for (int i = 0; i < 24; ++i) {
            if (this.nigorop) {
                this.pinks[i] = this.webcol[this.webpinks[i % this.webpinks.length]];
            }
            else {
                this.pinks[i] = this.blend(this.blend(Color.red, Color.pink, 0.25f), Color.white, this.ran.nextFloat() * 0.4f + 0.6f);
            }
        }
        double x = -2.0;
        double y = 2.0;
        int i = 0;
        while (i < 35) {
            if (this.sakurarr[i] == 1) {
                this.srs[i] = (float)Math.sqrt(x * x + y * y);
                this.sang[i] = Math.atan2(y, x);
            }
            ++i;
            ++x;
            if (i % 5 == 0) {
                ++y;
                x = -2.0;
            }
        }
    }
    
    public void drawrotrect(final Graphics g, final int x, final int y, final int sz, final int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        for (int i = 0; i < 4; ++i) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
        }
        g.fillPolygon(this.xs, this.ys, 4);
    }
    
    public void drawrotrectoutline(final Graphics g, final int x, final int y, final int sz, final int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i;
        for (i = 0; i < 4; ++i) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
        }
        this.xs[i] = this.xs[0];
        this.ys[i] = this.ys[0];
        g.drawPolygon(this.xs, this.ys, 5);
    }
    
    public void drawcurs2(final Graphics g, final int x, final int y, final int sz, final int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        for (int i = 0; i < 4; ++i) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
        }
        g.drawLine(this.xs[0], this.ys[0], this.xs[2], this.ys[2]);
        g.drawLine(this.xs[1], this.ys[1], this.xs[3], this.ys[3]);
    }
    
    public void drawcurs(final Graphics g, final int x, final int y, final int sz, final int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        for (int i = 0; i < 4; ++i) {
            this.xs[i] = this.qsx[n][i] * sz / 100 + x;
            this.ys[i] = this.qsy[n][i] * sz / 100 + y;
            g.drawLine(this.xs[i], this.ys[i], this.xs[i], this.ys[i]);
        }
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
    
    public void drawpets(final Graphics g, final int sz) {
        final long gamedt = this.curt - this.gamestartt;
        boolean hitp = false;
        int hitrot = 0;
        final long stepdt = this.curt - this.lastupdatet;
        final float sc = stepdt / 100.0f;
        for (int i = 0; i < this.maxspeed * 2 + 2; ++i) {
            final long sp = i - this.maxspeed;
            this.dxtable[i] = (int)(sp * stepdt / 100L);
            this.dytable[i] = (int)(sp * stepdt / 100L);
        }
        for (int i = 0; i < 120; ++i) {
            if (this.poshitp[i]) {
                final long dt = this.curt - this.poshitt[i];
                if (dt < 500L) {
                    this.backimg.setColor(this.blend(this.poshitcol[i], this.curscol, dt / 500.0f));
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                    this.posdonep[i] = false;
                }
                else if (!this.posdonep[i]) {
                    this.backimg.setColor(this.poshitcol[i]);
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                    this.posdonep[i] = true;
                }
            }
            else {
                this.posarrdeg[i] = (this.posarrdeg[i] + 4) % 360;
                int px = this.posarrx[i];
                int py = this.posarry[i];
                px += (int)(this.dx[i] * sc);
                if (px < 0) {
                    px += super.cbw;
                }
                if (px > super.cbw) {
                    px -= super.cbw;
                }
                py += (int)(this.dy[i] * sc);
                if (py < 0) {
                    py += super.cbh;
                }
                if (py > super.cbh) {
                    py -= super.cbh;
                }
                if (stepdt >= 100L) {
                    this.posarrx[i] = px;
                    this.posarry[i] = py;
                }
                if (px > super.mx - this.catchrad && px < super.mx + this.catchrad && py > super.my - this.catchrad && py < super.my + this.catchrad) {
                    this.poshitp[i] = true;
                    this.poshitt[i] = this.curt;
                    ++this.nhit;
                    hitrot = this.posarrdeg[i];
                    this.posarrx[i] = px;
                    this.posarry[i] = py;
                    hitp = true;
                    this.sndplay2(this.sakurasong[this.keyd++]);
                    if (this.keyd >= this.sakurasonglen) {
                        this.keyd = 0;
                    }
                    if (this.nigorop) {
                        this.backimg.setColor(this.poshitcol[i] = this.babyblue);
                    }
                    else {
                        this.backimg.setColor(this.poshitcol[i] = this.blend(this.babyblue, this.pinks[i % 24], 0.66f));
                    }
                    this.drawrotrect(this.backimg, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
                }
                g.setColor(this.pinks[i % 24]);
                this.drawrotrect(g, px, py, this.possz, this.posarrdeg[i]);
            }
        }
        if (stepdt >= 100L) {
            this.lastupdatet = this.curt;
        }
        if (hitp) {
            g.setColor(Color.white);
            this.drawrotrect(g, super.mx, super.my, this.possz, (int)(this.curt % 1000L * 360L / 1000L));
        }
        else {
            g.setColor(this.curscol);
            this.drawrotrect(g, super.mx, super.my, this.possz, (int)(this.curt % 1000L * 360L / 1000L));
        }
        g.setColor(Color.yellow);
        final long dt = this.curt - this.gamestartt;
        g.fillRect(this.scoreindx, this.scoreindy, 72 * this.nhit / 120, 8);
        if (dt < 500L) {
            g.setColor(this.blend(this.babyblue, Color.red, 1.0f - dt / 500.0f));
            g.drawRect(this.scoreindx, this.scoreindy, 72, 8);
        }
        else {
            g.setColor(Color.red);
            g.drawRect(this.scoreindx, this.scoreindy, 72, 8);
        }
        final int x = super.cbw - 90 + (int)(72L * gamedt / 60000L);
        this.zdraws(g, "" + (60L - gamedt / 1000L), x + 3, this.scoreindtexty, 2);
        g.drawLine(x, 10, x, 32);
    }
    
    public void buildpetalrot(final int x0, final int y0, int sz, final int deg) {
        final int xstart = -sz * 2;
        final double shift = deg * 3.141592653589793 / 180.0;
        this.catchrad = (int)((sz + 1) * 1.41 * 0.8 + 0.5);
        if (this.catchrad < 1) {
            this.catchrad = 1;
        }
        if (this.possz < 1) {
            this.possz = 0;
        }
        sz *= 2;
        this.possz = sz + 2;
        int i = 0;
        final int j = 0;
        while (i < 35) {
            if (this.sakurarr[i] == 1) {
                final int xn = (int)(this.srs[i] * (float)Math.cos(this.sang[i] + shift) * sz + 0.5f);
                final int yn = (int)(this.srs[i] * (float)Math.sin(this.sang[i] + shift) * sz + 0.5f);
                this.posarrx[this.posc] = xn + x0;
                this.posarry[this.posc] = yn + y0;
                this.poshitp[this.posc] = false;
                this.posarrdeg[this.posc++] = deg;
            }
            ++i;
        }
    }
    
    public void drawpetals(final Graphics g) {
        for (int i = 0; i < 120; ++i) {
            g.setColor(this.pinks[i % 24]);
            this.drawrotrect(g, this.posarrx[i], this.posarry[i], this.possz, this.posarrdeg[i]);
        }
    }
    
    public void servicebackim(final Graphics g) {
        g.setColor(this.babyblue);
        g.fillRect(0, 0, super.cbw, super.cbh);
        if (this.backimcp == null) {
            this.backimcp = this.createImage(super.cbw, super.cbh);
            this.backimcpg = this.backimcp.getGraphics();
        }
        this.backimcpg.drawImage(this.backim, 0, 0, this);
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
    
    public void buildbackimsetup() {
        int n = super.cbw / 2 / this.granularity + 1;
        final int div = super.cbh / 2 / this.granularity + 1;
        n = super.cbh / 2 / (div * 2);
        int startr = div + (n - 1) * div * 2;
        this.backrads = new int[n];
        this.backcols = new Color[n];
        for (int j = n - 1; j >= 0; --j) {
            if (this.nigorop) {
                this.backcols[j] = this.webcol[this.webblues[j % this.webblues.length]];
            }
            else {
                this.backcols[j] = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, this.ran.nextFloat() * 0.3f + 0.3f);
            }
            this.backrads[j] = startr;
            startr -= div * 2;
        }
        this.backcols[0] = this.babyblue;
    }
    
    public void renderbackim(final Graphics g) {
        this.buildbackimsetup();
        final int n = this.backrads.length;
        g.setColor(this.babyblue);
        g.fillRect(0, 0, super.cbw, super.cbh);
        for (int j = n - 1; j >= 0; --j) {
            g.setColor(this.backcols[j]);
            final int startr = this.backrads[j];
            g.fillOval(super.cbx - startr, super.cby - startr, startr * 2, startr * 2);
        }
        if (this.backimcp == null) {
            this.backimcp = this.createImage(super.cbw, super.cbh);
            this.backimcpg = this.backimcp.getGraphics();
        }
        g.drawImage(this.jmim, super.cbw - 16, super.cbh - 56, this);
        this.backimcpg.drawImage(this.backim, 0, 0, this);
    }
    
    public void statechange(final int st) {
        this.statecht = this.curt;
        this.state = st;
        this.statejustchangedp = true;
        this.lastupdatet = this.curt;
    }
    
    public void buildpetalpositions(final int cbx, final int cby, final int sz, final float radoff) {
        for (int i = 0; i < 5; ++i) {
            int deg = 360 * i / 5 + (int)(45.0 * Math.cos(radoff));
            deg %= 360;
            this.buildpetalrot(cbx, cby, sz, deg);
        }
    }
    
    public void warppetals(final Graphics g, long dt, final long warpdt) {
        dt = warpdt - dt;
        final long val1 = dt * dt;
        final long val2 = warpdt * warpdt;
        final float sc = 1.0f - dt * dt / (float)(warpdt * warpdt);
        for (int i = 0; i < 120; ++i) {
            g.setColor(this.blend(this.postargcol[i], this.posarrcol[i], sc));
            this.drawrotrect(g, this.posarrx[i] + (int)((-this.posarrx[i] + this.postargx[i]) * val1 / val2), this.posarry[i] + (int)((-this.posarry[i] + this.postargy[i]) * val1 / val2), this.possz, this.posarrdeg[i] + (int)((-this.posarrdeg[i] + this.postargdeg[i]) * val1 / val2));
        }
    }
    
    public void setscore(final int newscore) {
        this.totalscore = newscore;
        this.scorestr = this.totalscore + " L" + this.levelc;
        this.scoreposx = this.scoreindx - this.scorestr.length() * 12 - 5;
    }
    
    public void drawscore(final Graphics g) {
        g.setColor(Color.red);
        this.zdraws(g, this.scorestr, this.scoreposx, this.scoreindtexty, 2);
    }
    
    public void drawlives(final Graphics g) {
        final String s = this.nlives + " MORE";
        g.setColor(Color.green);
        this.zdraws(g, s, this.scoreindx + 8, this.scoreindtexty, 2);
    }
    
    public void drawgamefield(final Graphics g) {
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        final float radoff = (float)Math.cos(this.curt % 3000L * 3.141592653589793 / 3000.0);
        int sz = super.cbw / this.granularity / 2 + 1;
        final int ow = 50;
        final int oh = 21;
        if (sz < 1) {
            sz = 1;
        }
        if (super.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        this.buildtimestr();
        if (this.backim == null) {
            this.backim = this.createImage(super.cbw, super.cbh);
            this.dovanityinits(g);
            this.renderbackim(this.backimg = this.backim.getGraphics());
            this.scoreindx = super.cbw - 90;
            this.scoreindy = 10;
            this.scoreindtexty = this.scoreindy + 14;
        }
        g.drawImage(this.backim, 0, 0, this);
        g.drawImage(this.shisim, 8, 9, this);
        if (this.topgamelist != null) {
            this.state = 6;
        }
        this.posc = 0;
        final long warpdt = 1000L;
        final int dist = super.cbh / 2 + this.possz * 4;
        switch (this.state) {
            case 5: {
                final long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    for (int i = 0; i < 120; ++i) {
                        this.postargx[i] = this.posarrx[i];
                        this.postargy[i] = this.posarry[i];
                        this.postargdeg[i] = this.posarrdeg[i];
                        final double th = Math.atan2(this.posarry[i] - super.cby, this.posarrx[i] - super.cbx);
                        this.posarrx[i] = super.cbx + (int)(dist * Math.cos(th));
                        this.posarry[i] = super.cby + (int)(dist * Math.sin(th));
                        this.posarrdeg[i] = 0;
                        this.posarrcol[i] = this.poshitcol[i];
                        this.postargcol[i] = this.pinks[i % 24];
                    }
                    this.backimg.drawImage(this.backimcp, 0, 0, this);
                }
                if (dt < warpdt) {
                    final long warpdt2 = warpdt / 2L;
                    if (dt < warpdt2) {
                        final long dt2 = warpdt2 - dt;
                        final float sc = 1.0f - dt2 * dt2 / (float)(warpdt2 * warpdt2);
                        final int startr = (int)(this.backrads[this.backrads.length - 1] * sc + 0.5f);
                        this.backimg.setColor(this.babyblue);
                        this.backimg.fillOval(super.cbx - startr, super.cby - startr, startr * 2, startr * 2);
                    }
                    else {
                        this.backimg.setColor(this.babyblue);
                        final int startr2 = this.backrads[this.backrads.length - 1];
                        this.backimg.fillOval(super.cbx - startr2, super.cby - startr2, startr2 * 2, startr2 * 2);
                    }
                    this.warppetals(g, dt, warpdt);
                }
                else {
                    this.drawpetals(g);
                    this.granularity += this.winstep;
                    this.renderbackim(this.backimg);
                    this.statechange(4);
                }
                this.drawscore(g);
                break;
            }
            case 4: {
                final long dt = this.curt - this.statecht;
                if (this.statejustchangedp) {
                    this.statejustchangedp = false;
                    for (int i = 0; i < 120; ++i) {
                        this.postargx[i] = this.posarrx[i];
                        this.postargy[i] = this.posarry[i];
                        this.postargdeg[i] = this.posarrdeg[i];
                        if (this.poshitp[i]) {
                            this.posarrcol[i] = this.poshitcol[i];
                        }
                        else {
                            this.posarrcol[i] = this.pinks[i % 24];
                        }
                        this.postargcol[i] = this.pinks[i % 24];
                    }
                    this.buildpetalpositions(super.cbx, super.cby, sz, (float)(Math.cos((double)((this.statecht + warpdt) % 3000L)) * 3.141592653589793 / 3000.0));
                    this.backimg.drawImage(this.backimcp, 0, 0, this);
                }
                if (dt < warpdt) {
                    this.warppetals(g, dt, warpdt);
                }
                else if (this.nlives == 0) {
                    this.statechange(3);
                }
                else {
                    this.drawpetals(g);
                    this.statechange(2);
                }
                this.drawscore(g);
                break;
            }
            case 1: {
                this.drawpets(g, sz);
                this.statejustchangedp = false;
                if (this.nhit == 120) {
                    this.statechange(5);
                    this.thisscore = 60 - (int)((this.curt - this.gamestartt) / 1000L);
                    ++this.levelc;
                    this.setscore(this.totalscore + this.thisscore);
                }
                else if (this.curt - this.gamestartt >= 60000L) {
                    --this.nlives;
                    this.backimg.drawImage(this.backimcp, 0, 0, this);
                    this.statechange(4);
                }
                this.drawscore(g);
                break;
            }
            case 0: {
                this.statejustchangedp = false;
                this.buildpetalpositions(super.cbx, super.cby, sz, radoff);
                this.drawpetals(g);
                final float amt = this.curt % 1000L / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(this.dkbabyblue);
                }
                else {
                    g.setColor(this.babyblue);
                }
                this.butr.x = 13;
                this.butr.y = super.cbh - oh - 10;
                this.butr.width = ow;
                this.butr.height = oh - 1;
                g.fillRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
                if (this.butr.inside(super.mx, super.my)) {
                    if (this.nigorop) {
                        g.setColor(Color.white);
                    }
                    else {
                        g.setColor(Color.red);
                    }
                    g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
                    if (super.mbutton) {
                        this.statechange(1);
                        this.nhit = 0;
                        this.gamestartt = this.curt;
                        this.levelc = 1;
                        this.setscore(0);
                        this.nlives = 3;
                        this.dolevelinits();
                    }
                }
                else {
                    g.setColor(Color.white);
                }
                this.zdraws2(g, "START", this.butr.x + 11, this.butr.y + 6, 1);
                break;
            }
            case 2: {
                this.statejustchangedp = false;
                this.buildpetalpositions(super.cbx, super.cby, sz, radoff);
                this.drawpetals(g);
                final float amt = this.curt % 1000L / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(this.dkbabyblue);
                }
                else {
                    g.setColor(this.babyblue);
                }
                g.fillRoundRect(this.butr.x, this.butr.y, this.butr.width, this.butr.height, 8, 8);
                if (this.butr.inside(super.mx, super.my)) {
                    if (this.nigorop) {
                        g.setColor(Color.white);
                    }
                    else {
                        g.setColor(Color.red);
                    }
                    g.drawRoundRect(this.butr.x, this.butr.y, this.butr.width - 1, this.butr.height - 1, 8, 8);
                    if (super.mbutton) {
                        this.nhit = 0;
                        this.dolevelinits();
                        this.statechange(1);
                        this.gamestartt = this.curt;
                    }
                }
                else {
                    g.setColor(Color.white);
                }
                this.zdraws2(g, "CONT", this.butr.x + 11 + 2, this.butr.y + 6, 1);
                if (this.levelc > 1) {
                    this.drawscore(g);
                }
                this.drawlives(g);
                break;
            }
            case 3: {
                this.statejustchangedp = false;
                this.buildpetalpositions(super.cbx, super.cby, sz, radoff);
                this.drawpetals(g);
                this.drawscore(g);
                g.setColor(Color.red);
                if (this.curt % 1000L > 300L) {
                    this.zdraws(g, "GAME OVER", super.cbx - 55 + 2, super.cby - 5, 2);
                    break;
                }
                break;
            }
            case 6: {
                final int cr = super.cbh / 14;
                final int x = super.cbx;
                int y = (super.cbh - cr * 10) / 2;
                g.setFont(this.f);
                for (int i = 0; i < 10; ++i) {
                    final int offx = (this.secs - (9 - i) * 6) * super.cbw / 60;
                    this.fred(g);
                    final String s = "L" + this.levels[i] + " " + this.scores[i];
                    this.zdraws(g, s, offx + x, y - 7, 1);
                    this.zdraws(g, s, offx + x - super.cbw, y - 7, 1);
                    this.zdraws(g, s, offx + x + super.cbw, y - 7, 1);
                    g.setColor(Color.blue);
                    final int dx = g.getFontMetrics().stringWidth(this.names[i]);
                    g.drawString(this.names[i], offx + x - 8 - dx, y);
                    g.drawString(this.names[i], offx + x - 8 - dx - super.cbw, y);
                    g.drawString(this.names[i], offx + x - 8 - dx + super.cbw, y);
                    g.setColor(this.curscol);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16, y - 7, 2);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 - super.cbw, y - 7, 2);
                    this.zdraws(g, "" + (i + 1), offx + x - 8 - dx - 16 + super.cbw, y - 7, 2);
                    y += cr;
                }
                break;
            }
        }
        if (this.state == 0 || this.state == 2 || this.state == 5 || this.state == 4 || this.state == 6) {
            g.setColor(Color.white);
            this.zdrawsV(g, this.timestr, super.cbw - 40, super.cbh / 2, 4);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
        if (this.newsoundp) {
            this.newsoundp = false;
            if (!this.soundp) {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, super.cbw, super.cbh);
                return;
            }
            if (!this.sndloadedp) {
                gv.setColor(Color.white);
                gv.fillRect(0, 0, super.cbw, super.cbh);
                gv.setColor(Color.darkGray);
                gv.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
                final String s2 = "Loading sounds ...";
                gv.drawString(s2, super.cbx - gv.getFontMetrics().stringWidth(s2) / 2, super.cby);
                this.loadsnds(gv);
            }
            this.sp("sounds loaded");
            this.musicplay(this.song_sound);
        }
        this.musicservice2();
        if (this.restartp) {
            this.state = 0;
            this.totalscore = 0;
            this.thisscore = 0;
            this.levelc = 1;
            this.restartp = false;
            this.nlives = this.maxlives;
            this.renderbackim(this.backimg);
        }
        gv.drawImage(super.im, 0, 0, this);
    }
    
    public game2panel(final Applet a, final boolean loadsndsp, final int crypt, final boolean col256p, final boolean hqsoundp) {
        super(a);
        this.ran = new Random();
        this.maxspeed = 10;
        this.maxlives = 3;
        this.nlives = this.maxlives;
        this.levelc = 1;
        this.nigorop = false;
        this.sndmixp = false;
        this.winstep = 2;
        this.pinks = new Color[24];
        this.posarrx = new int[120];
        this.posarry = new int[120];
        this.postargx = new int[120];
        this.postargy = new int[120];
        this.posarrdeg = new int[120];
        this.postargdeg = new int[120];
        this.posarrcol = new Color[120];
        this.postargcol = new Color[120];
        this.poshitp = new boolean[120];
        this.poshitt = new long[120];
        this.poshitcol = new Color[120];
        this.posdonep = new boolean[120];
        this.dx = new int[120];
        this.dy = new int[120];
        this.sakurarr = new int[] { 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 0, 1, 0, 1, 0 };
        this.srs = new float[35];
        this.sang = new double[35];
        this.cos = new float[360];
        this.sin = new float[360];
        this.csinitp = false;
        this.xs = new int[5];
        this.ys = new int[5];
        this.sakura = "c1 c1 d1 c1 c1 d1 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 c1 d1 c1 c1 d1 d0 d0# g0 g0# c1 d1 c1 g0# g0";
        this.qsx = new int[360][4];
        this.qsy = new int[360][4];
        this.scoreindx = -100;
        this.scoreindy = -100;
        this.scoreindtexty = -100;
        this.granularity = 18;
        this.webcolhexarr = new int[] { 16777215, 16777166, 16777116, 16777059, 16777009, 16776960, 16764671, 16764622, 16764572, 16764515, 16764465, 16764416, 16751871, 16751822, 16751772, 16751715, 16751665, 16751616, 16737279, 16737230, 16737180, 16737123, 16737073, 16737024, 16724479, 16724430, 16724380, 16724323, 16724273, 16724224, 16711935, 16711886, 16711836, 16711779, 16711729, 16711680, 13565951, 13565902, 13565852, 13565795, 13565745, 13565696, 13553407, 13553358, 13553308, 13553251, 13553201, 13553152, 13540607, 13540558, 13540508, 13540451, 13540401, 13540352, 13526015, 13525966, 13525916, 13525859, 13525809, 13525760, 13513215, 13513166, 13513116, 13513059, 13513009, 13512960, 13500671, 13500622, 13500572, 13500515, 13500465, 13500416, 10289151, 10289102, 10289052, 10288995, 10288945, 10288896, 10276607, 10276558, 10276508, 10276451, 10276401, 10276352, 10263807, 10263758, 10263708, 10263651, 10263601, 10263552, 10249215, 10249166, 10249116, 10249059, 10249009, 10248960, 10236415, 10236366, 10236316, 10236259, 10236209, 10236160, 10223871, 10223822, 10223772, 10223715, 10223665, 10223616, 6553599, 6553550, 6553500, 6553443, 6553393, 6553344, 6541055, 6541006, 6540956, 6540899, 6540849, 6540800, 6528255, 6528206, 6528156, 6528099, 6528049, 6528000, 6513663, 6513614, 6513564, 6513507, 6513457, 6513408, 6500863, 6500814, 6500764, 6500707, 6500657, 6500608, 6488319, 6488270, 6488220, 6488163, 6488113, 6488064, 3276799, 3276750, 3276700, 3276643, 3276593, 3276544, 3264255, 3264206, 3264156, 3264099, 3264049, 3264000, 3251455, 3251406, 3251356, 3251299, 3251249, 3251200, 3236863, 3236814, 3236764, 3236707, 3236657, 3236608, 3224063, 3224014, 3223964, 3223907, 3223857, 3223808, 3211519, 3211470, 3211420, 3211363, 3211313, 3211264, 65535, 65486, 65436, 65379, 65329, 65280, 52991, 52942, 52892, 52835, 52785, 52736, 40191, 40142, 40092, 40035, 39985, 39936, 25599, 25550, 25500, 25443, 25393, 25344, 12799, 12750, 12700, 12643, 12593, 12544, 255, 206, 156, 99, 49, 0 };
        this.webcol = new Color[216];
        this.webpinks = new int[] { 6, 12, 30, 24, 18, 19, 20, 32, 33, 13, 14, 25, 26, 7 };
        this.webblues = new int[] { 162, 163, 198, 199 };
        this.butr = new Rectangle();
        this.statejustchangedp = false;
        this.scorestr = "";
        this.f = new Font("System", 0, 12);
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
        this.songf = new boolean[64];
        this.t_song = -1L;
        this.song_done = new int[] { 61, 61 };
        this.song_fail = new int[] { 2, 1, 0 };
        this.song_end = new int[] { 11, 7, 3 };
        this.song_sound = new int[] { 13, 9, 8 };
        this.restartp = false;
        this.ffchars = new char[] { 'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\0', '\0', '\u000e', 's', '¼', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '¼', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '¨', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\0', '\t', '\u00f2', '\u0007', '±', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '¢', '\0', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '£', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '¼', '\0', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '«', 'j', '$', '\u001c', '/', '¸', 'N', 'q', '\u001c', '\u00e0', '\0', '\0', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '¢', 'G', 'G', '\u00f1', '\u008b', ' ', '\u00f8', '¸', '\u008e', '$', 'b', 'O', '\u0080' };
        this.nigorop = col256p;
        this.sndmixp = hqsoundp;
        this.sp("flags set: 256colors is " + this.nigorop);
        this.sp("           hqsound is " + hqsoundp);
        if (this.nigorop) {
            this.buildwebcols();
            this.dkbabyblue = this.webcol[176];
            this.ltbabyblue = this.webcol[78];
            this.babyblue = this.webcol[162];
            this.curscol = this.webcol[11];
        }
        else {
            this.dkbabyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.6f);
            this.ltbabyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.4f);
            this.babyblue = this.blend(this.blend(Color.cyan, Color.blue, 0.5f), Color.white, 0.45f);
            this.curscol = Color.orange;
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
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.shisim = this.image_from_epsstr(this.convert_from_rlelikecompressed_eps(this.shischars), this.shisw, this.shish, this.babyblue, Color.white);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, this.blend(Color.white, this.babyblue, 0.33f), this.babyblue);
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
    
    public void drawdecals(final Graphics g) {
    }
    
    public void musicplay(final int[] song) {
        this.sp("playing music");
        for (int i = 0; i < this.songf.length; ++i) {
            this.songf[i] = false;
        }
        this.t_song = this.curt;
        this.mysong = song;
    }
    
    public void musicservice2() {
        final long dt = this.curt - this.t_song;
        if (this.t_song == -1L) {
            return;
        }
        if (dt < 500 * this.mysong.length) {
            final int n = (int)(dt / 500L);
            if (!this.songf[n] && this.soundp) {
                this.snds[this.mysong[n]].play();
                this.songf[n] = true;
            }
        }
        else {
            this.t_song = -1L;
        }
    }
    
    public void musicservice() {
        final long dt = this.curt - this.t_song;
        if (this.t_song == -1L) {
            return;
        }
        if (dt < 500 * this.mysong.length) {
            final int n = (int)(dt / 500L);
            if (!this.songf[n]) {
                this.doplay(this.mysong[n]);
                this.songf[n] = true;
            }
        }
        else {
            this.t_song = -1L;
        }
    }
    
    public void doplay(final int c) {
        if (this.soundp) {
            this.snds2[c].play();
        }
    }
    
    public void dorestart() {
        this.restartp = true;
    }
    
    public void drawgamerlist(final Graphics g) {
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
                    g.drawLine(xx, yy, xx, yy);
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
                    g.drawLine(xx, yy, xx + 1, yy);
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
}
