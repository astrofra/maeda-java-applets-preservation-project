/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.util.StringTokenizer;

class morigolf
extends tgo2custom {
    pxg px;
    int cbw;
    int cbh;
    aim mori;
    aim courseiconim;
    img csim;
    aim[] go;
    int cw;
    int ch;
    int scrollx = 0;
    int scrolly = 0;
    float[] vel = new float[2];
    float[] veltmp = new float[2];
    twrap tw = new twrap(this.vel);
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
    int curpl = -1;
    int lastfailedx;
    int lastfailedy;
    boolean lastfailedp = true;
    boolean gameoverp = false;
    pxg pxbig;
    boolean startgamep = false;
    int bumper = 32;
    int dscroll = 8;
    boolean lastmb = false;
    int startx;
    int starty;
    boolean draggingp = false;
    int marg = 8;
    int cballx;
    int cbally;
    int cscrollx;
    int cscrolly;
    long victoryt = 0L;
    float targscore;
    boolean inholep = false;
    int playnum = 0;
    int lastplayer = 0;
    int hitstrength = 0;
    long dragt;
    long lastbumpt;
    long enterresett = -1L;

    public void setnplayers(int n) {
        this.npls = n;
        this.pls = new player[this.npls];
        int i = 0;
        while (i < this.npls) {
            this.pls[i] = new player(0, i * 5, this.ballx, this.bally);
            ++i;
        }
        this.setplayer(0);
    }

    public void setgame(String file, int nplay, int _anax, int _anay, int plx, int ply) {
        if (this.csim == null) {
            this.csim = fparkpanel.getim(file);
            this.csim.rasterize(3);
        }
        this.ballx = plx;
        this.bally = ply;
        this.anax = _anax;
        this.anay = _anay;
        this.setnplayers(nplay);
    }

    public float fbtw(float x, float y, float a) {
        if (a < 0.0f) {
            return x;
        }
        if (a > 1.0f) {
            return y;
        }
        return a * (y - x) + x;
    }

    public int btw(int x, int y, float a) {
        return (int)(a * (float)(x - y) + (float)y + 0.5f);
    }

    public void setplayer(int n) {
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

    public void startgame(int _nplay) {
        String course = String.valueOf(IdlePanel3.app.getParameter("course")) + ".gif";
        String coursesm = String.valueOf(IdlePanel3.app.getParameter("course")) + "sm.gif";
        String hole = IdlePanel3.app.getParameter("hole");
        StringTokenizer st = new StringTokenizer(hole, ",");
        int hx = new Integer(st.nextToken());
        int hy = new Integer(st.nextToken());
        String player2 = IdlePanel3.app.getParameter("player");
        StringTokenizer st2 = new StringTokenizer(player2, ",");
        int plx = new Integer(st2.nextToken());
        int ply = new Integer(st2.nextToken());
        this.setgame(course, _nplay, hx, hy, plx, ply);
        this.cw = this.csim.w;
        this.ch = this.csim.h;
        if (this.pxbig == null) {
            this.pxbig = new pxg8(this.csim.w, this.csim.h, this.px.p);
            this.pxbig.setgray(255);
            this.pxbig.fillRect(0, 0, this.csim.w, this.csim.h);
            this.pxbig.setgray(0);
            this.pxbig.blt(this.csim, 0, 0, this.csim.w, this.csim.h, 0, 0);
        }
        this.tw = new twrap(this.vel);
        this.startgamep = true;
    }

    public morigolf(pxg _px, Graphics gv, int _cbw, int _cbh) {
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
        int np = (this.curpl + 1) % this.npls;
        this.setplayer(np);
    }

    public void draw(Graphics g, int cbw, int cbh, int mx, int my, boolean mb, int mk, long nt) {
        int i;
        int dsc = 36;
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
            int i2 = 0;
            while (i2 < 4) {
                this.px.setgray(0);
                if (mx > 16 + i2 * dsc && mx < 16 + (i2 + 1) * dsc && my < 32) {
                    hitn = i2;
                    insidep = true;
                    if (this.enterresett == -1L) {
                        this.enterresett = nt;
                    }
                    this.px.brightenRect(0, 0, cbw, cbh);
                    this.px.setgray(0);
                } else {
                    this.px.setgray(127);
                }
                this.go[i2 * 5].draw(this.px, 16 + i2 * dsc, 16);
                ++i2;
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
        int curgoind = this.pls[this.curpl].offset + 5 - 1;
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
                dscrollx = dscrollx > this.dscroll ? this.dscroll : dscrollx / 2;
                this.scrollx += dscrollx;
                bumperxp = true;
            }
            if (my < this.bumper) {
                dscrolly = this.bumper - my;
                dscrolly = dscrolly > this.dscroll ? this.dscroll : dscrolly / 2;
                this.scrolly += dscrolly;
                bumperyp = true;
            }
            if (mx > cbw - this.bumper) {
                dscrollx = mx - (cbw - this.bumper);
                dscrollx = dscrollx > this.dscroll ? this.dscroll : dscrollx / 2;
                this.scrollx -= dscrollx;
                bumperx2p = true;
            }
            if (my > cbh - this.bumper) {
                dscrolly = my - (cbw - this.bumper);
                dscrolly = dscrolly > this.dscroll ? this.dscroll : dscrolly / 2;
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
            } else if (this.draggingp) {
                this.px.setgray(127);
                mx = -this.scrollx + mx;
                my = -this.scrolly + my;
                i = 0;
                while (i < 10) {
                    this.px.setgray((int)((long)(i * 255 / 10) + nt % 255L) % 255);
                    int dx = mx - this.startx - this.dim / 2;
                    int dy = my - this.starty - this.dim / 2;
                    this.ballsm.draw(this.px, this.startx + this.scrollx + dx * i / 10, this.starty + this.scrolly + dy * i / 10);
                    ++i;
                }
                this.draggingp = true;
                this.cscrollx = this.scrollx;
                this.cscrolly = this.scrolly;
            }
        } else if (this.lastmb && this.draggingp) {
            this.draggingp = false;
            mx = -this.scrollx + mx;
            my = -this.scrolly + my;
            aimingp = true;
            this.vel[1] = 0.0f;
            this.vel[0] = 0.0f;
            this.veltmp[0] = this.startx - mx + this.dim / 2;
            this.veltmp[1] = this.starty - my + this.dim / 2;
            this.veltmp[0] = (int)((double)this.veltmp[0] * (0.8 + 0.4 * (double)this.hitstrength / 4.0) + 0.5);
            this.veltmp[1] = (int)((double)this.veltmp[1] * (0.8 + 0.4 * (double)this.hitstrength / 4.0) + 0.5);
            this.cscrollx = this.scrollx;
            this.cscrolly = this.scrolly;
            int tx = this.scrollx + this.ballx + (int)this.veltmp[0];
            int ty = this.scrolly + this.bally + (int)this.veltmp[1];
            ++this.pls[this.curpl].nstrokes;
            this.targscore = this.go[curgoind].predraw(this.pxbig, this.ballx + (int)this.veltmp[0], this.bally + (int)this.veltmp[1]);
            if (Math.sqrt((tx -= this.scrollx + this.anax) * tx + (ty -= this.scrolly + this.anay) * ty) < 12.0) {
                System.out.println("hit target");
                this.inholep = true;
                this.targscore = 1.0f;
                this.veltmp[0] = this.anax - this.ballx;
                this.veltmp[1] = this.anay - this.bally;
            } else {
                this.inholep = false;
            }
            this.tw.add(new tpodblend2((long)(1000.0 * Math.sqrt(this.veltmp[0] * this.veltmp[0] + this.veltmp[1] * this.veltmp[1]) / 100.0) + 300L, this.veltmp, 2, true));
        }
        this.tw.clock(nt);
        boolean cfr_ignored_0 = this.tw.expirehappenedp;
        if (!this.inholep) {
            if (nt % 800L > 600L) {
                this.px.setgray(127);
            } else {
                this.px.setgray(255);
            }
        } else {
            this.px.setgray(255);
        }
        this.ball.draw(this.px, this.scrollx + this.anax, this.scrolly + this.anay);
        if (this.npls > 1) {
            this.px.setgray(0);
            i = 0;
            while (i < this.npls) {
                if (i != this.curpl && i != this.lastplayer) {
                    this.go[this.pls[i].offset + 5 - 1].draw(this.px, this.scrollx + this.pls[i].x, this.scrolly + this.pls[i].y);
                }
                ++i;
            }
            if (!this.inholep) {
                i = this.lastplayer;
                long dt = nt - this.victoryt;
                if (dt < 800L) {
                    this.px.setgray((nt - this.victoryt) % 100L > 50L ? 255 : 0);
                } else {
                    this.px.setgray(0);
                }
                this.go[this.pls[i].offset + 5 - 1].draw(this.px, this.scrollx + this.pls[i].x, this.scrolly + this.pls[i].y);
                if (dt < 800L && this.lastfailedp) {
                    this.px.setgray(63);
                    this.go[this.pls[i].offset + 5 - 1].draw(this.px, this.scrollx + this.btw(this.pls[i].x, this.lastfailedx, (float)dt / 800.0f), this.scrolly + this.btw(this.pls[i].y, this.lastfailedy, (float)dt / 800.0f));
                }
            }
        }
        if (!this.tw.emptyp) {
            float cf = this.tw.curphase(nt);
            float v = cf * 2.0f - 1.0f;
            int offx = 0;
            int offy = 0;
            aimingp = true;
            if (this.targscore < 0.25f && cf > 0.75f) {
                this.px.setgray((int)((cf - 0.75f) * 255.0f / 0.25f));
            } else {
                this.px.setgray(0);
            }
            try {
                int ind = 4 - (int)((1.0f - v * v) * 5.0f);
                if (ind < 0) {
                    ind = 0;
                }
                this.cballx = this.ballx + (int)this.vel[0];
                this.cbally = this.bally + (int)this.vel[1];
                this.go[ind + this.pls[this.curpl].offset].draw(this.px, offx + this.scrollx + this.cballx, offy + this.scrolly + this.cbally);
            }
            catch (Exception e) {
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
        } else {
            this.px.setgray(0);
            i = this.curpl;
            if (this.draggingp) {
                this.hitstrength = (int)((nt - this.dragt) % 600L / 200L) % 5;
                this.go[this.pls[i].offset + 5 - 1 - this.hitstrength].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
            } else if (this.inholep) {
                this.px.setgray(127);
                this.go[this.pls[i].offset + (int)(4.0 * (1.0 + Math.sin(Math.PI * 2 * (double)((nt - this.victoryt) % 500L) / 500.0)) / 2.0)].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
            } else {
                this.px.setgray(255);
                this.ball.draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
                if (mx > this.scrollx + this.ballx - this.marg && mx < this.scrollx + this.ballx + this.dim + this.marg && my > this.scrolly + this.bally - this.marg && my < this.scrolly + this.bally + this.dim + this.marg) {
                    aimingp = true;
                    this.px.setgray(nt % 200L > 100L ? 127 : 0);
                } else {
                    this.px.setgray(nt % 500L > 250L ? 63 : 0);
                }
                this.go[this.pls[i].offset].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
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
                    ++this.pls[this.curpl].nstrokes;
                    this.pls[this.curpl].donep = true;
                    this.gameoverp = true;
                } else {
                    this.nextplayer();
                }
            } else {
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
        int pox = this.ballx;
        int poy = this.bally;
        dscrolly = 2;
        dscrollx = 2;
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
            i = 0;
            while (i < this.npls) {
                this.px.setgray(255);
                this.ball.draw(this.px, 16 + i * dsc, 16);
                if (i == this.curpl) {
                    this.px.setgray(64);
                } else {
                    this.px.setgray(191);
                }
                this.go[this.pls[i].offset + 1].draw(this.px, 16 + i * dsc, 16);
                if (i == this.curpl) {
                    String s = String.valueOf(this.pls[i].nstrokes);
                    int j = 0;
                    while (j < s.length()) {
                        this.nums[s.charAt(j) - 48].draw(this.px, 34 + i * dsc + j * 6, 21);
                        ++j;
                    }
                }
                ++i;
            }
        }
        this.lastmb = mb;
    }

    class player {
        int nstrokes;
        int offset;
        int x;
        int y;
        boolean donep = false;

        public player(int a, int b, int _x, int _y) {
            this.nstrokes = a;
            this.offset = b;
            this.x = _x;
            this.y = _y;
            this.donep = false;
        }
    }
}

