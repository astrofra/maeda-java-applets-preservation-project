import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class morigolf extends tgo2custom
{
    pxg px;
    int cbw;
    int cbh;
    aim mori;
    img csim;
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
    aim[][] tool;
    aim jm;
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
    
    public morigolf(final pxg _px, final Graphics gv, final int _cbw, final int _cbh) {
        this.scrollx = 0;
        this.scrolly = 0;
        this.vel = new float[2];
        this.veltmp = new float[2];
        this.tw = new twrap(this.vel);
        this.ballx = 200;
        this.bally = 80;
        this.anax = 100;
        this.anay = 80;
        this.bumper = 32;
        this.dscroll = 8;
        this.lastmb = false;
        this.draggingp = false;
        this.marg = 5;
        this.victoryt = 0L;
        this.px = _px;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.mori = new aim("ims/mori_w2.gif");
        this.jm = new aim("ims/maedasm.gif");
        (this.csim = fparkpanel.getim("ims/golfkan.gif")).rasterize(3);
        this.tool = aimcluster.divvyxy("ims/golfset.gif", 2, 2);
        this.dim = this.tool[0][0].w;
        this.cw = this.csim.w;
        this.ch = this.csim.h;
    }
    
    public void draw(final Graphics g, final int cbw, final int cbh, int mx, int my, final boolean mb, final int mk, final long nt) {
        if (this.tw.emptyp) {
            if (mx < this.bumper) {
                this.scrollx += this.dscroll;
            }
            if (my < this.bumper) {
                this.scrolly += this.dscroll;
            }
            if (mx > cbw - this.bumper) {
                this.scrollx -= this.dscroll;
            }
            if (my > cbh - this.bumper) {
                this.scrolly -= this.dscroll;
            }
            if (this.scrollx > 0) {
                this.scrollx = 0;
            }
            if (this.scrolly > 0) {
                this.scrolly = 0;
            }
            if (this.scrollx + this.csim.w < cbw) {
                this.scrollx = cbw - this.csim.w;
            }
            if (this.scrolly + this.csim.h < cbh) {
                this.scrolly = cbh - this.csim.h;
            }
        }
        this.px.setgray(127);
        this.px.fillRect(0, 0, cbw, cbh);
        this.px.blt(this.csim, 0, 0, 512, 512, this.scrollx, this.scrolly);
        mx += -this.scrollx;
        my += -this.scrolly;
        if (mb) {
            if (!this.lastmb) {
                if (mx > this.ballx - this.marg && mx < this.ballx + this.dim + this.marg && my > this.bally - this.marg && my < this.bally + this.dim + this.marg) {
                    mx = this.ballx;
                    my = this.bally;
                    this.startx = mx;
                    this.starty = my;
                    this.cscrollx = this.scrollx;
                    this.cscrolly = this.scrolly;
                    this.draggingp = true;
                }
            }
            else if (this.draggingp) {
                this.px.setgray(127);
                for (int i = 0; i < 10; ++i) {
                    this.px.setgray((int)(i * 255 / 10 + nt % 255L) % 255);
                    final int dx = mx - this.startx;
                    final int dy = my - this.starty;
                    this.tool[0][0].draw(this.px, this.startx + this.scrollx + dx * i / 10, this.starty + this.scrolly + dy * i / 10);
                }
                this.draggingp = true;
                this.cscrollx = this.scrollx;
                this.cscrolly = this.scrolly;
            }
        }
        else if (this.lastmb) {
            this.draggingp = false;
            this.vel[0] = (this.vel[1] = 0.0f);
            this.veltmp[0] = (float)(this.startx - mx);
            this.veltmp[1] = (float)(this.starty - my);
            this.cscrollx = this.scrollx;
            this.cscrolly = this.scrolly;
            this.tw.add(new tpodblend2((long)(1000.0 * Math.sqrt(this.veltmp[0] * this.veltmp[0] + this.veltmp[1] * this.veltmp[1]) / 100.0), this.veltmp, 2, true));
        }
        else if (mx > this.ballx - this.marg && mx < this.ballx + this.dim + this.marg && my > this.bally - this.marg && my < this.bally + this.dim + this.marg) {
            this.px.setgray((nt % 200L > 100L) ? 63 : 190);
            this.px.drawRect(this.scrollx + this.ballx, this.scrolly + this.bally, this.dim, this.dim);
        }
        this.tw.clock(nt);
        if (!this.tw.emptyp) {
            this.px.setgray(0);
            final aim aim = this.tool[0][0];
            final pxg px = this.px;
            final int scrollx = this.scrollx;
            final int cballx = this.ballx + (int)this.vel[0];
            this.cballx = cballx;
            aim.draw(px, scrollx + cballx, this.scrolly + (this.cbally = this.bally + (int)this.vel[1]));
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
            if (nt - this.victoryt < 400L) {
                this.px.setgray(((nt - this.victoryt) % 100L > 50L) ? 255 : 0);
            }
            else {
                this.px.setgray(0);
            }
            this.tool[0][0].draw(this.px, this.scrollx + this.ballx, this.scrolly + this.bally);
        }
        if (this.tw.expirehappenedp) {
            this.cballx += this.dim / 2;
            this.cbally += this.dim / 2;
            if (this.cballx >= this.dim / 4 && this.cbally >= this.dim / 4 && this.cballx + this.dim / 4 < this.csim.w && this.cbally + this.dim / 4 < this.csim.h && ((0xFF & this.csim.bsbyte[this.cballx + this.cbally * this.csim.w]) < 190 || (0xFF & this.csim.bsbyte[this.cballx - this.dim / 4 + this.cbally * this.csim.w]) < 190 || (0xFF & this.csim.bsbyte[this.cballx + this.dim / 4 + this.cbally * this.csim.w]) < 190 || (0xFF & this.csim.bsbyte[this.cballx + (this.cbally + this.dim / 4) * this.csim.w]) < 190 || (0xFF & this.csim.bsbyte[this.cballx + (this.cbally - this.dim / 4) * this.csim.w]) < 190)) {
                this.ballx = this.cballx - this.dim / 2;
                this.bally = this.cbally - this.dim / 2;
                this.victoryt = nt;
            }
        }
        if (nt % 800L > 600L) {
            this.px.setgray(127);
        }
        else {
            this.px.setgray(255);
        }
        this.tool[1][0].draw(this.px, this.scrollx + this.anax, this.scrolly + this.anay);
        this.px.setgray(0);
        this.mori.draw(this.px, cbw - this.mori.w - 5, cbh - this.mori.h - 5);
        this.jm.draw(this.px, cbw - this.jm.w - 2, 2);
        this.lastmb = mb;
    }
}
