import java.awt.Graphics;
import java.util.StringTokenizer;

// 
// Decompiled by Procyon v0.6.0
// 

class morigolf extends tgo2custom
{
    pxg px;
    int cbw;
    int cbh;
    aim mori;
    aim courseiconim;
    img csim;
    aim[] go;
    int cw;
    int ch;
    int scrollx;
    int scrolly;
    float[] vel;
    float[] veltmp;
    twrap tw;
    int ballx;
    int bally;
    int anax;
    int anay;
    int dim;
    aim jm;
    aim[] nums;
    aim ball;
    aim ballsm;
    player[] pls;
    int npls;
    int curpl;
    int lastfailedx;
    int lastfailedy;
    boolean lastfailedp;
    boolean gameoverp;
    pxg pxbig;
    boolean startgamep;
    int bumper;
    int dscroll;
    boolean lastmb;
    int startx;
    int starty;
    boolean draggingp;
    int marg;
    int cballx;
    int cbally;
    int cscrollx;
    int cscrolly;
    long victoryt;
    float targscore;
    boolean inholep;
    int playnum;
    int lastplayer;
    int hitstrength;
    long dragt;
    long lastbumpt;
    long enterresett;
    
    public void setnplayers(final int n) {
        this.npls = n;
        this.pls = new player[this.npls];
        for (int i = 0; i < this.npls; ++i) {
            this.pls[i] = new player(0, i * 5, this.ballx, this.bally);
        }
        this.setplayer(0);
    }
    
    public void setgame(final String file, final int nplay, final int _anax, final int _anay, final int plx, final int ply) {
        if (this.csim == null) {
            (this.csim = fparkpanel.getim(file)).rasterize(3);
        }
        this.ballx = plx;
        this.bally = ply;
        this.anax = _anax;
        this.anay = _anay;
        this.setnplayers(nplay);
    }
    
    public float fbtw(final float x, final float y, final float a) {
        if (a < 0.0f) {
            return x;
        }
        if (a > 1.0f) {
            return y;
        }
        return a * (y - x) + x;
    }
    
    public int btw(final int x, final int y, final float a) {
        return (int)(a * (x - y) + y + 0.5f);
    }
    
    public void setplayer(final int n) {
        if (this.curpl == n) {
            return;
        }
        if (this.curpl >= 0) {
            this.pls[this.curpl].x = this.ballx;
            this.pls[this.curpl].y = this.bally;
        }
        this.curpl = n;
        this.ballx = this.pls[n].x;
        this.bally = this.pls[n].y;
    }
    
    public void startgame(final int _nplay) {
        final String course = String.valueOf(IdlePanel3.app.getParameter("course")) + ".gif";
        final String coursesm = String.valueOf(IdlePanel3.app.getParameter("course")) + "sm.gif";
        final String hole = IdlePanel3.app.getParameter("hole");
        final StringTokenizer st = new StringTokenizer(hole, ",");
        final int hx = new Integer(st.nextToken());
        final int hy = new Integer(st.nextToken());
        final String player = IdlePanel3.app.getParameter("player");
        final StringTokenizer st2 = new StringTokenizer(player, ",");
        final int plx = new Integer(st2.nextToken());
        final int ply = new Integer(st2.nextToken());
        this.setgame(course, _nplay, hx, hy, plx, ply);
        this.cw = this.csim.w;
        this.ch = this.csim.h;
        if (this.pxbig == null) {
            (this.pxbig = new pxg8(this.csim.w, this.csim.h, this.px.p)).setgray(255);
            this.pxbig.fillRect(0, 0, this.csim.w, this.csim.h);
            this.pxbig.setgray(0);
            this.pxbig.blt(this.csim, 0, 0, this.csim.w, this.csim.h, 0, 0);
        }
        this.tw = new twrap(this.vel);
        this.startgamep = true;
    }
    
    public morigolf(final pxg _px, final Graphics gv, final int _cbw, final int _cbh) {
        this.scrollx = 0;
        this.scrolly = 0;
        this.vel = new float[2];
        this.veltmp = new float[2];
        this.tw = new twrap(this.vel);
        this.curpl = -1;
        this.lastfailedp = true;
        this.gameoverp = false;
        this.startgamep = false;
        this.bumper = 32;
        this.dscroll = 8;
        this.lastmb = false;
        this.draggingp = false;
        this.marg = 8;
        this.victoryt = 0L;
        this.inholep = false;
        this.playnum = 0;
        this.lastplayer = 0;
        this.hitstrength = 0;
        this.enterresett = -1L;
        this.px = _px;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.mori = new aim("golfims/mori_w2.gif");
        this.jm = new aim("golfims/maedasm.gif");
        this.ball = new aim("golfims/ball.gif");
        this.ballsm = new aim("golfims/ballsm.gif");
        this.nums = aimcluster.divvyx("golfims/nums.gif", 10);
        this.go = aimcluster.divvyx("golfims/balls.gif", 30);
        this.dim = this.ball.w;
    }
    
    public void nextplayer() {
        final int np = (this.curpl + 1) % this.npls;
        this.setplayer(np);
    }
    
    public void draw(final Graphics g, final int cbw, final int cbh, int mx, int my, final boolean mb, final int mk, final long nt) {
        final int dsc = 36;
        if (!this.startgamep) {
            int hitn = -1;
            boolean insidep = false;
            this.px.setgray(255);
            this.px.fillRect(0, 0, cbw, cbh);
            if (this.courseiconim == null) {
                this.courseiconim = new aim(String.valueOf(IdlePanel3.app.getParameter("course")) + "sm.gif");
            }
            this.px.setgray(127);
            this.mori.draw(this.px, cbw - this.mori.w - 5, cbh - this.mori.h - 5);
            this.jm.draw(this.px, cbw - this.jm.w - 2, 2);
            this.px.setgray(0);
            this.courseiconim.draw(this.px, cbw / 2 - this.courseiconim.w / 2, cbh / 2 - this.courseiconim.h / 2);
            for (int i = 0; i < 4; ++i) {
                this.px.setgray(0);
                if (mx > 16 + i * dsc && mx < 16 + (i + 1) * dsc && my < 32) {
                    hitn = i;
                    insidep = true;
                    if (this.enterresett == -1L) {
                        this.enterresett = nt;
                    }
                    this.px.brightenRect(0, 0, cbw, cbh);
                    this.px.setgray(0);
                }
                else {
                    this.px.setgray(127);
                }
                this.go[i * 5].draw(this.px, 16 + i * dsc, 16);
            }
            if (!insidep) {
                this.enterresett = -1L;
            }
            if (!this.lastmb && mb && hitn >= 0) {
                this.px.setgray(255);
                this.courseiconim.draw(this.px, cbw / 2 - this.courseiconim.w / 2, cbh / 2 - this.courseiconim.h / 2);
                this.px.draw(IdlePanel3.onepanel.getGraphics(), 0, 0);
                this.startgame(hitn + 1);
            }
            return;
        }
        final int curgoind = this.pls[this.curpl].offset + 5 - 1;
        int dscrollx = 0;
        int dscrolly = 0;
        boolean bumperxp = false;
        boolean bumperyp = false;
        boolean bumperx2p = false;
        boolean bumpery2p = false;
        boolean aimingp = false;
        if (this.tw.emptyp && nt - this.lastbumpt > 30L) {
            this.lastbumpt = nt;
            if (mx < this.bumper) {
                dscrollx = this.bumper - mx;
                dscrollx = ((dscrollx > this.dscroll) ? this.dscroll : (dscrollx / 2));
                this.scrollx += dscrollx;
                bumperxp = true;
            }
            if (my < this.bumper) {
                dscrolly = this.bumper - my;
                dscrolly = ((dscrolly > this.dscroll) ? this.dscroll : (dscrolly / 2));
                this.scrolly += dscrolly;
                bumperyp = true;
            }
            if (mx > cbw - this.bumper) {
                dscrollx = mx - (cbw - this.bumper);
                dscrollx = ((dscrollx > this.dscroll) ? this.dscroll : (dscrollx / 2));
                this.scrollx -= dscrollx;
                bumperx2p = true;
            }
            if (my > cbh - this.bumper) {
                dscrolly = my - (cbw - this.bumper);
                dscrolly = ((dscrolly > this.dscroll) ? this.dscroll : (dscrolly / 2));
                this.scrolly -= dscrolly;
                bumpery2p = true;
            }
            if (this.scrollx > 0) {
                bumperxp = false;
                this.scrollx = 0;
            }
            if (this.scrolly > 0) {
                bumperyp = false;
                this.scrolly = 0;
            }
            if (this.scrollx + this.csim.w < cbw) {
                bumperx2p = false;
                this.scrollx = cbw - this.csim.w;
            }
            if (this.scrolly + this.csim.h < cbh) {
                bumpery2p = false;
                this.scrolly = cbh - this.csim.h;
            }
        }
        this.px.fillRect(0, 0, cbw, cbh);
        this.px.blt(this.csim, 0, 0, this.csim.w, this.csim.h, this.scrollx, this.scrolly);
        if (mb) {
            aimingp = true;
            if (!this.lastmb) {
                if (mx > this.scrollx + this.ballx - this.marg && mx < this.scrollx + this.ballx + this.dim + this.marg && my > this.scrolly + this.bally - this.marg && my < this.scrolly + this.bally + this.dim + this.marg) {
                    mx = this.ballx;
                    my = this.bally;
                    this.startx = mx;
                    this.starty = my;
                    this.cscrollx = this.scrollx;
                    this.cscrolly = this.scrolly;
                    this.draggingp = true;
                    this.dragt = nt;
                }
            }
            else if (this.draggingp) {
                this.px.setgray(127);
                mx += -this.scrollx;
                my += -this.scrolly;
                for (int j = 0; j < 10; ++j) {
                    this.px.setgray((int)(j * 255 / 10 + nt % 255L) % 255);
                    final int dx = mx - this.startx - this.dim / 2;
                    final int dy = my - this.starty - this.dim / 2;
                    this.ballsm.draw(this.px, this.startx + this.scrollx + dx * j / 10, this.starty + this.scrolly + dy * j / 10);
                }
                this.draggingp = true;
                this.cscrollx = this.scrollx;
                this.cscrolly = this.scrolly;
            }
        }
        else if (this.lastmb && this.draggingp) {
            this.draggingp = false;
            mx += -this.scrollx;
            my += -this.scrolly;
            aimingp = true;
            this.vel[0] = (this.vel[1] = 0.0f);
            this.veltmp[0] = (float)(this.startx - mx + this.dim / 2);
            this.veltmp[1] = (float)(this.starty - my + this.dim / 2);
            this.veltmp[0] = (float)(int)(this.veltmp[0] * (0.8 + 0.4 * (float)this.hitstrength / 4.0) + 0.5);
            this.veltmp[1] = (float)(int)(this.veltmp[1] * (0.8 + 0.4 * (float)this.hitstrength / 4.0) + 0.5);
            this.cscrollx = this.scrollx;
            this.cscrolly = this.scrolly;
            int tx = this.scrollx + this.ballx + (int)this.veltmp[0];
            int ty = this.scrolly + this.bally + (int)this.veltmp[1];
            final player player = this.pls[this.curpl];
            ++player.nstrokes;
            this.targscore = this.go[curgoind].predraw(this.pxbig, this.ballx + (int)this.veltmp[0], this.bally + (int)this.veltmp[1]);
            tx -= this.scrollx + this.anax;
            ty -= this.scrolly + this.anay;
            if (Math.sqrt(tx * tx + ty * ty) < 12.0) {
                System.out.println("hit target");
                this.inholep = true;
                this.targscore = 1.0f;
                this.veltmp[0] = (float)(this.anax - this.ballx);
                this.veltmp[1] = (float)(this.anay - this.bally);
            }
            else {
                this.inholep = false;
            }
            this.tw.add(new tpodblend2((long)(1000.0 * Math.sqrt(this.veltmp[0] * this.veltmp[0] + this.veltmp[1] * this.veltmp[1]) / 100.0) + 300L, this.veltmp, 2, true));
        }
        this.tw.clock(nt);
        final boolean expirehappenedp = this.tw.expirehappenedp;
        if (!this.inholep) {
            if (nt % 800L > 600L) {
                this.px.setgray(127);
            }
            else {
                this.px.setgray(255);
            }
        }
        else {
            this.px.setgray(255);
        }
        this.ball.draw(this.px, this.scrollx + this.anax, this.scrolly + this.anay);
        if (this.npls > 1) {
            this.px.setgray(0);
            for (int j = 0; j < this.npls; ++j) {
                if (j != this.curpl && j != this.lastplayer) {
                    this.go[this.pls[j].offset + 5 - 1].draw(this.px, this.scrollx + this.pls[j].x, this.scrolly + this.pls[j].y);
                }
            }
            if (!this.inholep) {
                final int j = this.lastplayer;
                final long dt;
                if ((dt = nt - this.victoryt) < 800L) {
                    this.px.setgray(((nt - this.victoryt) % 100L > 50L) ? 255 : 0);
                }
                else {
                    this.px.setgray(0);
                }
                this.go[this.pls[j].offset + 5 - 1].draw(this.px, this.scrollx + this.pls[j].x, this.scrolly + this.pls[j].y);
                if (dt < 800L && this.lastfailedp) {
                    this.px.setgray(63);
                    this.go[this.pls[j].offset + 5 - 1].draw(this.px, this.scrollx + this.btw(this.pls[j].x, this.lastfailedx, dt / 800.0f), this.scrolly + this.btw(this.pls[j].y, this.lastfailedy, dt / 800.0f));
                }
            }
        }
        if (!this.tw.emptyp) {
            final float cf = this.tw.curphase(nt);
            final float v = cf * 2.0f - 1.0f;
            final int offx = 0;
            final int offy = 0;
            aimingp = true;
            if (this.targscore < 0.25f && cf > 0.75f) {
                this.px.setgray((int)((cf - 0.75f) * 255.0f / 0.25f));
            }
            else {
                this.px.setgray(0);
            }
            try {
                int ind = 4 - (int)((1.0f - v * v) * 5.0f);
                if (ind < 0) {
                    ind = 0;
                }
                final aim aim = this.go[ind + this.pls[this.curpl].offset];
                final pxg px = this.px;
                final int n = offx + this.scrollx;
                final int cballx = this.ballx + (int)this.vel[0];
                this.cballx = cballx;
                aim.draw(px, n + cballx, offy + this.scrolly + (this.cbally = this.bally + (int)this.vel[1]));
            }
            catch (final Exception e) {
                e.printStackTrace();
            }
            if (this.cballx + this.scrollx + this.dim > cbw) {
                this.scrollx -= this.dim * 4;
            }
            if (this.cbally + this.scrolly + this.dim > cbh) {
                this.scrolly -= this.dim * 4;
            }
            if (this.cballx + this.scrollx < 0) {
                this.scrollx += this.dim * 4;
            }
            if (this.cbally + this.scrolly < 0) {
                this.scrolly += this.dim * 4;
            }
        }
        else {
            this.px.setgray(0);
            final int j = this.curpl;
            if (this.draggingp) {
                this.hitstrength = (int)((nt - this.dragt) % 600L / 200L) % 5;
                this.go[this.pls[j].offset + 5 - 1 - this.hitstrength].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
            }
            else if (this.inholep) {
                this.px.setgray(127);
                this.go[this.pls[j].offset + (int)(4.0 * (1.0 + Math.sin(6.283185307179586 * ((nt - this.victoryt) % 500L) / 500.0)) / 2.0)].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
            }
            else {
                this.px.setgray(255);
                this.ball.draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
                if (mx > this.scrollx + this.ballx - this.marg && mx < this.scrollx + this.ballx + this.dim + this.marg && my > this.scrolly + this.bally - this.marg && my < this.scrolly + this.bally + this.dim + this.marg) {
                    aimingp = true;
                    this.px.setgray((nt % 200L > 100L) ? 127 : 0);
                }
                else {
                    this.px.setgray((nt % 500L > 250L) ? 63 : 0);
                }
                this.go[this.pls[j].offset].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
            }
        }
        if (this.tw.expirehappenedp) {
            if (this.targscore > 0.65f) {
                this.lastfailedp = false;
                this.ballx += (int)this.vel[0];
                this.bally += (int)this.vel[1];
                this.victoryt = nt;
                this.lastplayer = this.curpl;
                if (this.inholep) {
                    this.pls[this.curpl].x = this.ballx;
                    this.pls[this.curpl].y = this.bally;
                    final player player2 = this.pls[this.curpl];
                    ++player2.nstrokes;
                    this.pls[this.curpl].donep = true;
                    this.gameoverp = true;
                }
                else {
                    this.nextplayer();
                }
            }
            else {
                this.lastfailedp = true;
                this.victoryt = nt;
                this.lastplayer = this.curpl;
                this.nextplayer();
                this.lastfailedx = this.cballx;
                this.lastfailedy = this.cbally;
            }
        }
        if (this.gameoverp && mx < this.npls * dsc + 16 + 32 && my < 32) {
            this.px.brightenRect(0, 0, cbw, cbh);
            if (this.lastmb && !mb) {
                this.gameoverp = false;
                this.startgamep = false;
                this.inholep = false;
                this.lastfailedp = true;
                this.victoryt = 0L;
                this.lastplayer = 0;
            }
        }
        final int pox = this.ballx;
        final int poy = this.bally;
        dscrolly = (dscrollx = 2);
        if (!this.draggingp && nt % 800L > 400L) {
            if (pox < -this.scrollx) {
                this.px.brightenRect(0, 0, dscrollx, cbh);
            }
            if (poy < -this.scrolly) {
                this.px.brightenRect(0, 0, cbw, dscrolly);
            }
            if (pox > cbw - this.scrollx) {
                this.px.brightenRect(cbw - dscrollx, 0, dscrollx, cbh);
            }
            if (poy > cbh - this.scrolly) {
                this.px.brightenRect(0, cbh - dscrolly, cbw, dscrolly);
            }
        }
        this.px.setgray(0);
        this.mori.draw(this.px, cbw - this.mori.w - 5, cbh - this.mori.h - 5);
        this.jm.draw(this.px, cbw - this.jm.w - 2, 2);
        if (!aimingp) {
            for (int j = 0; j < this.npls; ++j) {
                this.px.setgray(255);
                this.ball.draw(this.px, 16 + j * dsc, 16);
                if (j == this.curpl) {
                    this.px.setgray(64);
                }
                else {
                    this.px.setgray(191);
                }
                this.go[this.pls[j].offset + 1].draw(this.px, 16 + j * dsc, 16);
                if (j == this.curpl) {
                    final String s = String.valueOf(this.pls[j].nstrokes);
                    for (int k = 0; k < s.length(); ++k) {
                        this.nums[s.charAt(k) - '0'].draw(this.px, 34 + j * dsc + k * 6, 21);
                    }
                }
            }
        }
        this.lastmb = mb;
    }
    
    class player
    {
        int nstrokes;
        int offset;
        int x;
        int y;
        boolean donep;
        
        public player(final int a, final int b, final int _x, final int _y) {
            this.donep = false;
            this.nstrokes = a;
            this.offset = b;
            this.x = _x;
            this.y = _y;
            this.donep = false;
        }
    }
}
