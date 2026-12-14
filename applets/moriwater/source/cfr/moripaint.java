/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class moripaint
extends tgo2custom {
    pxg px;
    int cbw;
    int cbh;
    pxg gpx;
    int dim;
    int dim2;
    int dimm;
    aim mori;
    int dimj = 20;
    int dimi = 20;
    int[] buf;
    int[] bufcp;
    aim[][] tools;
    int fsel = 0;
    int nfonts = 2;
    int curcol = 1;
    boolean initp = false;
    int ox;
    int oy;
    boolean lastmb = false;
    int startx;
    int starty;
    boolean draggingp = false;
    int lenh = 512;
    int hc = 0;
    int[] hxs = new int[this.lenh];
    int[] hys = new int[this.lenh];
    int type = 0;
    int maintype = 0;
    int lasthx = 0;
    int lasthy = 0;

    public void drawtools() {
        int j = this.dimj;
        int i = 0;
        while (i < this.dimi / 2) {
            this.gpx.setgray(255);
            this.gpx.fillRect(1 + this.ox + i * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
            this.gpx.setgray(127);
            this.tools[i + 1][this.fsel].draw(this.gpx, 1 + this.ox + i * this.dim, 1 + this.oy + j * this.dimm);
            ++i;
        }
        if (this.type < 5) {
            this.gpx.invertRect(1 + this.ox + this.type * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        }
        if (this.curcol == 0) {
            this.gpx.invertRect(1 + this.ox + 6 * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        } else if (this.curcol == 1) {
            this.gpx.invertRect(1 + this.ox + 5 * this.dim, 1 + this.oy + j * this.dimm, this.dim - 1, this.dim - 1);
        }
    }

    public void initbackbuf() {
        int i;
        this.gpx.setgray(255);
        this.gpx.fillRect(0, 0, this.cbw, this.cbh);
        this.gpx.setgray(191);
        this.ox = (this.cbw - this.dimi * this.dim) / 2;
        this.oy = (this.cbh - (this.dimj + 1) * this.dimm) / 2 + this.dim2;
        int j = 0;
        while (j < this.dimj) {
            i = 0;
            while (i < this.dimi) {
                this.gpx.drawRect(this.ox + i * this.dim, this.oy + j * this.dimm, this.dim + 1, this.dim + 1);
                ++i;
            }
            ++j;
        }
        i = 0;
        while (i < this.dimi / 2) {
            this.gpx.drawRect(this.ox + i * this.dim, this.oy + j * this.dimm, this.dim + 1, this.dim + 1);
            ++i;
        }
        this.gpx.setgray(0);
        this.gpx.drawRect(this.ox, this.oy - this.dim2, 20 * this.dim + 1, 20 * this.dimm + 1);
        this.drawtools();
        i = 0;
        while (i < this.dimj * this.dimi) {
            this.buf[i] = 0;
            ++i;
        }
        this.mori.draw(this.gpx, this.cbw - this.mori.w - 5, this.cbh - this.mori.h - 5);
    }

    public moripaint(pxg _px, Graphics gv, int _cbw, int _cbh) {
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
        int i = 0;
        while (i < this.dimj * this.dimi) {
            this.buf[i] = 0;
            ++i;
        }
        this.mori = new aim("ims/mori_w2.gif");
        this.tools = aimcluster.divvyxy("ims/tools.gif", 22, 2);
        this.initbackbuf();
    }

    public void outline(pxg cpx, int x, int y) {
        if (x >= 0 && y >= 0 && x < 20 && y < 20) {
            cpx.setgray(this.curcol == 1 ? 0 : 192);
            if (this.curcol == 1) {
                cpx.invertRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            } else {
                cpx.brightenRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            }
        }
    }

    public void plot(pxg cpx, int x, int y) {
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
            } else {
                if (this.draggingp) {
                    cpx.setgray(127);
                    cpx.drawRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                } else {
                    cpx.setgray(255);
                    cpx.fillRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
                }
                this.buf[x + y * this.dimi] = this.curcol;
            }
        }
    }

    public void clear(pxg cpx, int x, int y) {
        if (x >= 0 && y >= 0 && x < 20 && y < 20) {
            cpx.setgray(255);
            cpx.fillRect(this.ox + x * this.dim + 1, this.oy + y * this.dimm + 1, this.dim - 1, this.dim - 1);
            this.buf[x + y * this.dimi] = 0;
        }
    }

    public void line(pxg cpx, int ox1, int oy1, int ox2, int oy2) {
        int incrNE;
        int incrE;
        int d;
        int y2;
        int y1;
        int x2;
        int x1;
        int sdx = 0;
        int sdy = 0;
        int incy = 0;
        int incx = 0;
        boolean backwards = false;
        boolean slopeDown = false;
        if (ox1 == ox2) {
            int y22;
            int y12;
            int x = ox1;
            if (oy1 < oy2) {
                y12 = oy1;
                y22 = oy2;
            } else {
                y12 = oy2;
                y22 = oy1;
            }
            int y = y12;
            while (y <= y22) {
                this.plot(cpx, x, y);
                ++y;
            }
            return;
        }
        float slope = (float)(oy2 - oy1) / (float)(ox2 - ox1);
        int which = slope >= 0.0f && slope <= 1.0f ? 1 : (slope > 1.0f ? 2 : (slope < -1.0f ? 3 : 4));
        if ((which == 1 || which == 2 || which == 4) && ox1 > ox2 || which == 3 && ox1 < ox2) {
            x1 = ox2;
            x2 = ox1;
            y1 = oy2;
            y2 = oy1;
        } else {
            x1 = ox1;
            y1 = oy1;
            x2 = ox2;
            y2 = oy2;
        }
        int dx = x2 - x1;
        int dy = y2 - y1;
        if (which == 1) {
            sdx = dx;
            d = 2 * dy - dx;
            incy = 1;
            incrE = 2 * dy;
            incrNE = 2 * (dy - dx);
        } else if (which == 2) {
            sdy = dy;
            d = 2 * dx - dy;
            incx = 1;
            incrE = 2 * dx;
            incrNE = 2 * (dx - dy);
        } else if (which == 3) {
            sdy = -dy;
            d = -2 * dx - dy;
            incx = -1;
            incrE = -2 * dx;
            incrNE = -2 * (dx + dy);
        } else {
            sdx = -dx;
            d = -2 * dy - dx;
            incy = -1;
            incrE = -2 * dy;
            incrNE = -2 * (dy + dx);
        }
        if (which == 1 || which == 4) {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdx) * invDenom;
            int x = x1;
            int y = y1;
            this.plot(cpx, x, y);
            while (x < x2) {
                if (d < 0) {
                    twoV = d + dx;
                    d += incrE;
                    ++x;
                } else {
                    twoV = d - dx;
                    d += incrNE;
                    ++x;
                    y += incy;
                }
                float scratch = (float)twoV * invDenom;
                this.plot(cpx, x, y);
            }
        } else {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)Math.sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdy) * invDenom;
            int x = x1;
            int y = y1;
            this.plot(cpx, x, y);
            while (y < y2) {
                if (d < 0) {
                    twoV = d + dy;
                    d += incrE;
                    ++y;
                } else {
                    twoV = d - dy;
                    d += incrNE;
                    ++y;
                    x += incx;
                }
                float scratch = (float)twoV * invDenom;
                this.plot(cpx, x, y);
            }
        }
    }

    public void seedfill(pxg cpx, int x, int y) {
        if (x >= 0 && y >= 0 && x < this.dimi && y < this.dimj && this.buf[x + y * this.dimi] <= 0) {
            this.plot(cpx, x, y);
            this.seedfill(cpx, x + 1, y);
            this.seedfill(cpx, x, y + 1);
            this.seedfill(cpx, x - 1, y);
            this.seedfill(cpx, x, y - 1);
        }
    }

    public void circle(pxg cpx, int x, int y, int radius) {
        int r = 0;
        float sc = 0.6666667f;
        int r2 = radius * radius;
        float a = 0.0f;
        while (r <= radius) {
            a = (int)((double)(r2 - r * r) + 0.5);
            a = (float)Math.pow(a, 0.5);
            int p = 100 * r / 120;
            int q = (int)(100.0f * a / 120.0f);
            this.plot(cpx, x + p, y + (int)((float)q * sc + 0.5f));
            this.plot(cpx, x + p, y - (int)((float)q * sc + 0.5f));
            this.plot(cpx, x - p, y + (int)((float)q * sc + 0.5f));
            this.plot(cpx, x - p, y - (int)((float)q * sc + 0.5f));
            this.plot(cpx, x + q, y + (int)((float)p * sc + 0.5f));
            this.plot(cpx, x + q, y - (int)((float)p * sc + 0.5f));
            this.plot(cpx, x - q, y + (int)((float)p * sc + 0.5f));
            this.plot(cpx, x - q, y - (int)((float)p * sc + 0.5f));
            ++r;
        }
    }

    public void draggedactiontype(int type, pxg cpx, int hx, int hy) {
        switch (type) {
            case 0: {
                this.plot(cpx, this.hxs[0], this.hys[0]);
                int i = 0;
                while (i < this.hc - 1) {
                    this.line(cpx, this.hxs[i], this.hys[i], this.hxs[i + 1], this.hys[i + 1]);
                    ++i;
                }
                break;
            }
            case 1: {
                this.line(cpx, this.startx, this.starty, hx, hy);
                break;
            }
            case 3: {
                int a = Math.min(hx, this.startx);
                int b = Math.min(hy, this.starty);
                int w = Math.abs(hx - this.startx);
                int h = Math.abs(hy - this.starty);
                int i = 0;
                while (i <= h) {
                    this.line(cpx, a, b + i, a + w, b + i);
                    ++i;
                }
                break;
            }
            case 2: {
                int dx = hx - this.startx;
                int dy = hy - this.starty;
                double d = Math.sqrt(dx * dx + dy * dy);
                this.circle(cpx, this.startx, this.starty, (int)(d + 0.5));
                break;
            }
        }
    }

    /*
     * Unable to fully structure code
     */
    public void draw(Graphics g, int cbw, int cbh, int mx, int my, boolean mb, int mk, long nt) {
        block23: {
            block20: {
                block21: {
                    block22: {
                        hx = mx - this.ox;
                        hy = my - this.oy;
                        hx /= this.dim;
                        hy /= this.dimm;
                        this.px.copyfrompxg(this.gpx);
                        if (!mb) break block20;
                        if (this.lastmb) break block21;
                        this.draggingp = true;
                        System.arraycopy(this.buf, 0, this.bufcp, 0, this.dimj * this.dimi);
                        this.startx = hx;
                        this.starty = hy;
                        this.lasthx = hx;
                        this.lasthy = hy;
                        this.hc = 0;
                        this.hxs[this.hc] = hx;
                        this.hys[this.hc++] = hy;
                        if (this.starty != this.dimj) break block22;
                        this.maintype = this.type;
                        switch (hx) {
                            case 0: 
                            case 1: 
                            case 2: 
                            case 3: {
                                this.type = hx;
                                this.drawtools();
                                ** GOTO lbl74
                            }
                            case 5: {
                                this.curcol = 1;
                                this.drawtools();
                                this.type = hx;
                                ** GOTO lbl74
                            }
                            case 6: {
                                this.curcol = 0;
                                this.drawtools();
                                this.type = hx;
                                ** GOTO lbl74
                            }
                            case 8: 
                            case 9: {
                                this.gpx.invertRect(1 + this.ox + 8 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                                this.type = hx;
                                this.gpx.invertRect(1 + this.ox + 9 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                                ** GOTO lbl74
                            }
                            default: {
                                if (hx < 0) break block23;
                            }
                        }
                    }
                    this.plot(this.px, hx, hy);
                    ** GOTO lbl74
                }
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
                ** GOTO lbl74
            }
            if (this.lastmb) {
                this.draggingp = false;
                if (this.hc < this.lenh && (this.hxs[this.hc - 1] != hx || this.hys[this.hc - 1] != hy)) {
                    this.hxs[this.hc] = hx;
                    this.hys[this.hc++] = hy;
                }
                if (this.type < 4) {
                    System.arraycopy(this.bufcp, 0, this.buf, 0, this.dimj * this.dimi);
                    this.draggedactiontype(this.type, this.gpx, hx, hy);
                    this.draggedactiontype(this.type, this.px, hx, hy);
                } else {
                    switch (this.type) {
                        case 8: 
                        case 9: {
                            this.gpx.invertRect(1 + this.ox + 8 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                            this.gpx.invertRect(1 + this.ox + 9 * this.dim, 1 + this.oy + this.dimj * this.dimm, this.dim - 1, this.dim - 1);
                            ++this.fsel;
                            this.fsel %= this.nfonts;
                            this.type = this.maintype;
                            this.drawtools();
                        }
                    }
                    this.type = this.maintype;
                }
            }
lbl74:
            // 10 sources

            if (hx < 0) break block23;
            if (hx < this.dimi && hy >= 0 && hy < this.dimj) {
                if (this.draggingp && this.type > 0) {
                    this.outline(this.px, this.startx, this.starty);
                }
                this.outline(this.px, hx, hy);
            }
        }
        this.lastmb = mb;
        this.lasthx = hx;
        this.lasthy = hy;
    }
}

