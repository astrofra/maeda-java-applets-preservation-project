import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class moripaint extends tgo2custom
{
    pxg px;
    int cbw;
    int cbh;
    pxg gpx;
    int dim;
    int dim2;
    int dimm;
    aim mori;
    int dimj;
    int dimi;
    int[] buf;
    int[] bufcp;
    aim[][] tools;
    int fsel;
    int nfonts;
    int curcol;
    boolean initp;
    int ox;
    int oy;
    boolean lastmb;
    int startx;
    int starty;
    boolean draggingp;
    int lenh;
    int hc;
    int[] hxs;
    int[] hys;
    int type;
    int maintype;
    int lasthx;
    int lasthy;
    
    public void drawtools() {
        final int j = this.dimj;
        for (int i = 0; i < this.dimi / 2; ++i) {
            this.gpx.setgray(255);
            this.gpx.fillRect(1 + this.ox + i * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
            this.gpx.setgray(127);
            this.tools[i + 1][this.fsel].draw(this.gpx, 1 + this.ox + i * this.dim, 1 + this.oy + j * this.dimm);
        }
        if (this.type < 5) {
            this.gpx.invertRect(1 + this.ox + this.type * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        }
        if (this.curcol == 0) {
            this.gpx.invertRect(1 + this.ox + 6 * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        }
        else if (this.curcol == 1) {
            this.gpx.invertRect(1 + this.ox + 5 * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        }
    }
    
    public void initbackbuf() {
        this.gpx.setgray(255);
        this.gpx.fillRect(0, 0, this.cbw, this.cbh);
        this.gpx.setgray(191);
        this.ox = (this.cbw - this.dimi * this.dim) / 2;
        this.oy = (this.cbh - (this.dimj + 1) * this.dimm) / 2 + this.dim2;
        int j;
        for (j = 0; j < this.dimj; ++j) {
            for (int i = 0; i < this.dimi; ++i) {
                this.gpx.drawRect(this.ox + i * this.dim, this.oy + j * this.dimm, this.dim + 1, this.dim + 1);
            }
        }
        for (int i = 0; i < this.dimi / 2; ++i) {
            this.gpx.drawRect(this.ox + i * this.dim, this.oy + j * this.dimm, this.dim + 1, this.dim + 1);
        }
        this.gpx.setgray(0);
        this.gpx.drawRect(this.ox, this.oy - this.dim2, 20 * this.dim + 1, 20 * this.dimm + 1);
        this.drawtools();
        for (int i = 0; i < this.dimj * this.dimi; ++i) {
            this.buf[i] = 0;
        }
        this.mori.draw(this.gpx, this.cbw - this.mori.w - 5, this.cbh - this.mori.h - 5);
    }
    
    public moripaint(final pxg _px, final Graphics gv, final int _cbw, final int _cbh) {
        this.dimj = 20;
        this.dimi = 20;
        this.fsel = 0;
        this.nfonts = 2;
        this.curcol = 1;
        this.initp = false;
        this.lastmb = false;
        this.draggingp = false;
        this.lenh = 512;
        this.hc = 0;
        this.hxs = new int[this.lenh];
        this.hys = new int[this.lenh];
        this.type = 0;
        this.maintype = 0;
        this.lasthx = 0;
        this.lasthy = 0;
        this.px = _px;
        this.cbw = _cbw;
        this.cbh = _cbh;
        System.out.println("initng?");
        this.gpx = new pxg8(this.cbw, this.cbh, this.px.p);
        this.dim = 18;
        this.dimm = this.dim + this.dim / 2;
        this.dim2 = this.dim / 2;
        this.buf = new int[this.dimj * this.dimi];
        this.bufcp = new int[this.dimj * this.dimi];
        for (int i = 0; i < this.dimj * this.dimi; ++i) {
            this.buf[i] = 0;
        }
        this.mori = new aim("ims/mori_w2.gif");
        this.tools = aimcluster.divvyxy("ims/tools.gif", 22, 2);
        this.initbackbuf();
    }
    
    public void outline(final pxg cpx, final int x, final int y) {
        if (x >= 0 && y >= 0 && x < 20 && y < 20) {
            cpx.setgray((this.curcol == 1) ? 0 : 192);
            if (this.curcol == 1) {
                cpx.invertRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            }
            else {
                cpx.brightenRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            }
        }
    }
    
    public void plot(final pxg cpx, final int x, final int y) {
        if (x >= 0 && y >= 0 && x < 20 && y < 20) {
            if (this.curcol > 0) {
                cpx.setgray(255);
                cpx.fillRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                cpx.setgray(0);
                this.tools[0][this.fsel].draw(cpx, 1 + this.ox + x * this.dim, 1 + this.oy + y * this.dimm);
                this.buf[x + y * this.dimi] = this.curcol;
                if (this.draggingp) {
                    cpx.setgray(127);
                    cpx.drawRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                }
            }
            else {
                if (this.draggingp) {
                    cpx.setgray(127);
                    cpx.drawRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                }
                else {
                    cpx.setgray(255);
                    cpx.fillRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                }
                this.buf[x + y * this.dimi] = this.curcol;
            }
        }
    }
    
    public void clear(final pxg cpx, final int x, final int y) {
        if (x >= 0 && y >= 0 && x < 20 && y < 20) {
            cpx.setgray(255);
            cpx.fillRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            this.buf[x + y * this.dimi] = 0;
        }
    }
    
    public void line(final pxg cpx, final int ox1, final int oy1, final int ox2, final int oy2) {
        int sdx = 0;
        int sdy = 0;
        int incy = 0;
        int incx = 0;
        final boolean backwards = false;
        final boolean slopeDown = false;
        if (ox1 == ox2) {
            final int x = ox1;
            int y1;
            int y2;
            if (oy1 < oy2) {
                y1 = oy1;
                y2 = oy2;
            }
            else {
                y1 = oy2;
                y2 = oy1;
            }
            for (int y3 = y1; y3 <= y2; ++y3) {
                this.plot(cpx, x, y3);
            }
            return;
        }
        final float slope = (oy2 - oy1) / (float)(ox2 - ox1);
        int which;
        if (slope >= 0.0f && slope <= 1.0f) {
            which = 1;
        }
        else if (slope > 1.0f) {
            which = 2;
        }
        else if (slope < -1.0f) {
            which = 3;
        }
        else {
            which = 4;
        }
        int y1;
        int y2;
        int x2;
        int x3;
        if (((which == 1 || which == 2 || which == 4) && ox1 > ox2) || (which == 3 && ox1 < ox2)) {
            x2 = ox2;
            x3 = ox1;
            y1 = oy2;
            y2 = oy1;
        }
        else {
            x2 = ox1;
            y1 = oy1;
            x3 = ox2;
            y2 = oy2;
        }
        final int dx = x3 - x2;
        final int dy = y2 - y1;
        int d;
        int incrE;
        int incrNE;
        if (which == 1) {
            sdx = dx;
            d = 2 * dy - dx;
            incy = 1;
            incrE = 2 * dy;
            incrNE = 2 * (dy - dx);
        }
        else if (which == 2) {
            sdy = dy;
            d = 2 * dx - dy;
            incx = 1;
            incrE = 2 * dx;
            incrNE = 2 * (dx - dy);
        }
        else if (which == 3) {
            sdy = -dy;
            d = -2 * dx - dy;
            incx = -1;
            incrE = -2 * dx;
            incrNE = -2 * (dx + dy);
        }
        else {
            sdx = -dx;
            d = -2 * dy - dx;
            incy = -1;
            incrE = -2 * dy;
            incrNE = -2 * (dy + dx);
        }
        if (which == 1 || which == 4) {
            int twoV = 0;
            final float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            final float twoDX = 2 * sdx * invDenom;
            int x = x2;
            int y3 = y1;
            this.plot(cpx, x, y3);
            while (x < x3) {
                if (d < 0) {
                    twoV = d + dx;
                    d += incrE;
                    ++x;
                }
                else {
                    twoV = d - dx;
                    d += incrNE;
                    ++x;
                    y3 += incy;
                }
                final float scratch = twoV * invDenom;
                this.plot(cpx, x, y3);
            }
        }
        else {
            int twoV = 0;
            final float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            final float twoDX = 2 * sdy * invDenom;
            int x = x2;
            int y3 = y1;
            this.plot(cpx, x, y3);
            while (y3 < y2) {
                if (d < 0) {
                    twoV = d + dy;
                    d += incrE;
                    ++y3;
                }
                else {
                    twoV = d - dy;
                    d += incrNE;
                    ++y3;
                    x += incx;
                }
                final float scratch = twoV * invDenom;
                this.plot(cpx, x, y3);
            }
        }
    }
    
    public void seedfill(final pxg cpx, final int x, final int y) {
        if (x >= 0 && y >= 0 && x < this.dimi && y < this.dimj && this.buf[x + y * this.dimi] <= 0) {
            this.plot(cpx, x, y);
            this.seedfill(cpx, x + 1, y);
            this.seedfill(cpx, x, y + 1);
            this.seedfill(cpx, x - 1, y);
            this.seedfill(cpx, x, y - 1);
        }
    }
    
    public void circle(final pxg cpx, final int x, final int y, final int radius) {
        int r = 0;
        final float sc = 0.6666667f;
        final int r2 = radius * radius;
        float a = 0.0f;
        while (r <= radius) {
            a = (float)(int)((float)(r2 - r * r) + 0.5);
            a = (float)Math.pow(a, 0.5);
            final int p = 100 * r / 120;
            final int q = (int)(100.0f * a / 120.0f);
            this.plot(cpx, x + p, y + (int)(q * sc + 0.5f));
            this.plot(cpx, x + p, y - (int)(q * sc + 0.5f));
            this.plot(cpx, x - p, y + (int)(q * sc + 0.5f));
            this.plot(cpx, x - p, y - (int)(q * sc + 0.5f));
            this.plot(cpx, x + q, y + (int)(p * sc + 0.5f));
            this.plot(cpx, x + q, y - (int)(p * sc + 0.5f));
            this.plot(cpx, x - q, y + (int)(p * sc + 0.5f));
            this.plot(cpx, x - q, y - (int)(p * sc + 0.5f));
            ++r;
        }
    }
    
    public void draggedactiontype(final int type, final pxg cpx, final int hx, final int hy) {
        switch (type) {
            case 0: {
                this.plot(cpx, this.hxs[0], this.hys[0]);
                for (int i = 0; i < this.hc - 1; ++i) {
                    this.line(cpx, this.hxs[i], this.hys[i], this.hxs[i + 1], this.hys[i + 1]);
                }
                break;
            }
            case 1: {
                this.line(cpx, this.startx, this.starty, hx, hy);
                break;
            }
            case 3: {
                final int a = Math.min(hx, this.startx);
                final int b = Math.min(hy, this.starty);
                final int w = Math.abs(hx - this.startx);
                for (int h = Math.abs(hy - this.starty), i = 0; i <= h; ++i) {
                    this.line(cpx, a, b + i, a + w, b + i);
                }
                break;
            }
            case 2: {
                final int dx = hx - this.startx;
                final int dy = hy - this.starty;
                final double d = Math.sqrt(dx * dx + dy * dy);
                this.circle(cpx, this.startx, this.starty, (int)(d + 0.5));
                break;
            }
        }
    }
    
    public void draw(final Graphics g, final int cbw, final int cbh, final int mx, final int my, final boolean mb, final int mk, final long nt) {
        int hx = mx - this.ox;
        int hy = my - this.oy;
        hx /= this.dim;
        hy /= this.dimm;
        this.px.copyfrompxg(this.gpx);
        if (mb) {
            if (!this.lastmb) {
                this.draggingp = true;
                System.arraycopy(this.buf, 0, this.bufcp, 0, this.dimj * this.dimi);
                this.startx = hx;
                this.starty = hy;
                this.lasthx = hx;
                this.lasthy = hy;
                this.hc = 0;
                this.hxs[this.hc] = hx;
                this.hys[this.hc++] = hy;
                if (this.starty == this.dimj) {
                    this.maintype = this.type;
                    switch (hx) {
                        case 0:
                        case 1:
                        case 2:
                        case 3: {
                            this.type = hx;
                            this.drawtools();
                            break;
                        }
                        case 5: {
                            this.curcol = 1;
                            this.drawtools();
                            this.type = hx;
                            break;
                        }
                        case 6: {
                            this.curcol = 0;
                            this.drawtools();
                            this.type = hx;
                            break;
                        }
                        case 8:
                        case 9: {
                            this.gpx.invertRect(1 + this.ox + 8 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                            this.type = hx;
                            this.gpx.invertRect(1 + this.ox + 9 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                            break;
                        }
                    }
                }
                else {
                    this.plot(this.px, hx, hy);
                }
            }
            else {
                this.draggingp = true;
                if (this.hc < this.lenh && (this.hxs[this.hc - 1] != hx || this.hys[this.hc - 1] != hy)) {
                    this.hxs[this.hc] = hx;
                    this.hys[this.hc++] = hy;
                }
                if (this.type < 5) {
                    this.draggedactiontype(this.type, this.px, hx, hy);
                }
                this.lasthx = hx;
                this.lasthy = hy;
            }
        }
        else if (this.lastmb) {
            this.draggingp = false;
            if (this.hc < this.lenh && (this.hxs[this.hc - 1] != hx || this.hys[this.hc - 1] != hy)) {
                this.hxs[this.hc] = hx;
                this.hys[this.hc++] = hy;
            }
            if (this.type < 4) {
                System.arraycopy(this.bufcp, 0, this.buf, 0, this.dimj * this.dimi);
                this.draggedactiontype(this.type, this.gpx, hx, hy);
                this.draggedactiontype(this.type, this.px, hx, hy);
            }
            else {
                switch (this.type) {
                    case 8:
                    case 9: {
                        this.gpx.invertRect(1 + this.ox + 8 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                        this.gpx.invertRect(1 + this.ox + 9 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                        ++this.fsel;
                        this.fsel %= this.nfonts;
                        this.type = this.maintype;
                        this.drawtools();
                        break;
                    }
                }
                this.type = this.maintype;
            }
        }
        if (hx >= 0 && hx < this.dimi && hy >= 0 && hy < this.dimj) {
            if (this.draggingp && this.type > 0) {
                this.outline(this.px, this.startx, this.starty);
            }
            this.outline(this.px, hx, hy);
        }
        this.lastmb = mb;
        this.lasthx = hx;
        this.lasthy = hy;
    }
}
