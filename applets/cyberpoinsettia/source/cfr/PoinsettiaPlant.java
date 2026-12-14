/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.util.Random;

class PoinsettiaPlant {
    static final int maxnodes = 128;
    EdelNode[] ff = new EdelNode[128];
    int palmx;
    int palmy;
    int sproutx;
    int sprouty;
    int nodedrag = -1;
    int selnode;
    boolean prevrender = false;
    int cbw;
    int cbh;
    mycube cube;
    Color xmasgreen;
    Color xmasrg;
    int ndim = 3;
    int ndim2 = 6;
    int ndimb = 8;
    int hitres = -1;
    int bnode = -1;
    int anode = -1;
    static final int nsnow = 150;
    static final int grassc = 50;
    int[] snowx = new int[150];
    int[] snowy = new int[150];
    int[] snowh = new int[52];
    int[] snowv = new int[52];
    static final int sncolmax = 10;
    int snind;
    Color[] sncol = new Color[10];
    Random ran = new Random();
    long lastfallt = -1L;
    long curt;

    public void clearnodes() {
        int i = 0;
        while (i < 128) {
            this.ff[i].inusep = false;
            ++i;
        }
        this.ff[0].inusep = true;
        this.ff[0].c = (char)103;
        this.ff[0].n = 0;
        this.ff[0].y = this.sprouty;
        this.testnodes();
    }

    public PoinsettiaPlant(int x, int y, int w, int h, Color col, Color col2, mycube cb) {
        this.cbw = w;
        this.cbh = h;
        this.cube = cb;
        this.xmasgreen = col;
        this.xmasrg = col2;
        this.sproutx = x;
        this.sprouty = y;
        int i = 0;
        while (i < 128) {
            this.ff[i] = new EdelNode();
            this.ff[i].inusep = false;
            ++i;
        }
        this.ff[0].inusep = true;
        this.ff[0].c = (char)103;
        this.ff[0].n = 0;
        this.ff[0].x = x;
        this.ff[0].y = y;
        this.snowinit(w, h);
        this.testnodes();
    }

    public void nodehittest(int num, int x, int y) {
        EdelNode en = this.ff[num];
        if (this.hitres != -1) {
            return;
        }
        int i = 0;
        while (i < en.n) {
            this.nodehittest(en.nodes[i], x, y);
            ++i;
        }
        if (x > en.x - this.ndimb && x < en.x + this.ndimb && y > en.y - this.ndimb && y < en.y + this.ndimb) {
            this.hitres = num;
        }
    }

    public int nodehittest(int x, int y) {
        this.hitres = -1;
        this.nodehittest(0, x, y);
        return this.hitres;
    }

    public void testnodes() {
    }

    public void drawnodesall(Graphics g, boolean mbutton, int mx, int my, Image[] pims, long curt, Panel pan) {
        EdelNode en;
        Image pim = pims[0];
        Image pim2 = pims[1];
        Image pim3 = pims[2];
        Image pim4 = pims[3];
        this.bnode = -1;
        this.anode = -1;
        this.drawnodes(g, 0, mx, my);
        if (this.bnode >= 0) {
            en = this.ff[this.bnode];
            g.setColor(Color.gray);
            g.drawRect(en.x - this.ndim - 3, en.y - this.ndim - 3, this.ndim2 + 6, this.ndim2 + 6);
            g.drawImage(pim2, en.x + 8, en.y - 8, pan);
        }
        if (this.selnode == this.anode && this.anode >= 0) {
            boolean ycheck;
            en = this.ff[this.anode];
            if (!this.prevrender) {
                g.setColor(Color.white);
                g.drawRect(en.x - this.ndim - 1, en.y - this.ndim - 1, this.ndim2 + 2, this.ndim2 + 2);
            }
            this.palmx = en.x + 8;
            this.palmy = en.y - 8;
            g.setColor(Color.gray);
            if (!this.prevrender) {
                if (en.c == 'r') {
                    g.fillRect(this.palmx, this.palmy + 1, 16, 16);
                } else {
                    g.fillRect(this.palmx + 16, this.palmy + 1, 16, 16);
                }
            }
            int j = (mx - this.palmx) / 16;
            boolean bl = ycheck = my > this.palmy && my < this.palmy + 16;
            if (j >= 0 && j < 5 && mx > this.palmx && ycheck) {
                if (mbutton && j < 4 && !this.prevrender) {
                    g.setColor(Color.darkGray);
                    g.fillRect(this.palmx + 15 * j, this.palmy + 1, 16, 16);
                }
                if (j >= 3) {
                    if (mbutton) {
                        g.setColor(Color.lightGray);
                        g.drawRect(this.palmx + 45 + 8, this.palmy + 1, 15, 15);
                    } else {
                        g.setColor(Color.gray);
                        g.fillRect(this.palmx + 45 + 8, this.palmy + 1, 16, 16);
                    }
                }
            }
            if (this.prevrender && mbutton) {
                if (curt % 300L > 150L) {
                    g.drawImage(pim3, this.palmx, this.palmy, pan);
                }
            } else {
                g.drawImage(en.n > 0 ? pim4 : pim, this.palmx, this.palmy, pan);
            }
            if (j >= 0 && j < 3 && mx > this.palmx && ycheck && !mbutton) {
                g.setColor(Color.white);
                g.drawRect(this.palmx + 15 * j, this.palmy + 1, 15, 15);
            }
        }
    }

    public void drawnodespickup(Graphics g, boolean mbutton, int mx, int my, long curt, Panel pan) {
        this.bnode = -1;
        this.anode = -1;
        this.drawnodes(g, 0, mx, my);
    }

    public void snowinit(int w, int h) {
        int i = 0;
        while (i < 150) {
            this.snowx[i] = (int)(this.ran.nextFloat() * (float)w);
            this.snowy[i] = (int)(this.ran.nextFloat() * (float)h);
            ++i;
        }
        i = 0;
        while (i < 50) {
            this.snowh[i] = h - 2;
            this.snowv[i] = i * w / 50;
            ++i;
        }
        this.snowv[i - 1] = this.cbw;
        this.snowh[i] = h;
        this.snowv[i++] = this.cbw;
        this.snowh[i] = h;
        this.snowv[i] = 0;
        i = 0;
        while (i < 10) {
            int val = 200 * i / 9 + 56;
            if (val < 0) {
                val = 0;
            }
            if (val > 255) {
                val = 255;
            }
            this.sncol[i] = new Color(val, val, val);
            ++i;
        }
    }

    public void snowfall(Graphics g) {
        if (!this.prevrender) {
            return;
        }
        this.curt = System.currentTimeMillis();
        g.setColor(Color.white);
        this.snind = 0;
        if (this.curt - this.lastfallt > 100L) {
            this.lastfallt = this.curt;
            int i = 0;
            while (i < 150) {
                this.snind = i % 10;
                g.setColor(this.sncol[this.snind]);
                int x = this.snowx[i];
                int y = this.snowy[i];
                if (++y > this.cbh) {
                    int ind = x * 50 / this.cbw + 1;
                    if (ind < 50 && ind >= 0) {
                        int n = ind;
                        this.snowh[n] = this.snowh[n] - 1;
                        if (this.snowh[ind] < this.cbh - 12) {
                            this.snowh[ind] = this.cbh - 12;
                        }
                    }
                    y = (int)(-this.ran.nextFloat() * 32.0f);
                }
                g.drawLine(x - 3, y, x + 2, y);
                g.drawLine(x - 1, y - 2, x + 1, y + 2);
                g.drawLine(x - 1, y + 2, x + 1, y - 2);
                this.snowy[i] = y;
                ++i;
            }
        } else {
            int i = 0;
            while (i < 150) {
                int x = this.snowx[i];
                int y = this.snowy[i];
                this.snind = i % 10;
                g.setColor(this.sncol[this.snind]);
                g.drawLine(x - 3, y, x + 2, y);
                g.drawLine(x - 1, y - 2, x + 1, y + 2);
                g.drawLine(x - 1, y + 2, x + 1, y - 2);
                ++i;
            }
        }
        g.setColor(Color.white);
        g.fillPolygon(this.snowv, this.snowh, 52);
    }

    public void drawnodes(Graphics g, int num, int mx, int my) {
        EdelNode en = this.ff[num];
        int i = 0;
        while (i < en.n) {
            EdelNode f = this.ff[en.nodes[i]];
            g.setColor(this.xmasgreen);
            g.drawLine(en.x, en.y, f.x, f.y);
            this.drawnodes(g, en.nodes[i], mx, my);
            ++i;
        }
        g.setColor(this.xmasgreen);
        g.drawLine(this.sproutx, this.sprouty, this.sproutx, this.ff[0].y);
        g.setColor(en.c == 'r' ? Color.red : Color.green);
        if (this.prevrender) {
            if (en.n <= 1) {
                if (en.c == 'r') {
                    g.setColor(this.xmasrg);
                    this.cube.draw(g, en.x, en.y, 6, 6, en.vext);
                    g.setColor(Color.red);
                    this.cube.draw(g, en.x, en.y, 24, 24, en.vext);
                } else {
                    this.cube.draw(g, en.x, en.y, 24, 20, en.vext);
                }
            }
        } else if (en.n <= 1) {
            g.fillRect(en.x - this.ndim + 1, en.y - this.ndim + 1, this.ndim2 + 1 - 2, this.ndim2 + 1 - 2);
        } else {
            g.setColor(Color.gray);
            g.drawRect(en.x - this.ndim + 1, en.y - this.ndim + 1, this.ndim2 + 1 - 2 - 1, this.ndim2 + 1 - 2 - 1);
        }
        if (mx > en.x - this.ndimb && mx < en.x + this.ndimb && my > en.y - this.ndimb && my < en.y + this.ndimb && this.nodedrag == -1) {
            this.bnode = num;
        }
        if (this.selnode == num) {
            this.anode = num;
        }
    }

    public void xlatenode(int num, int dx, int dy) {
        EdelNode en = this.ff[num];
        int i = 0;
        while (i < en.n) {
            this.xlatenode(en.nodes[i], dx, dy);
            ++i;
        }
        en.x += dx;
        en.y += dy;
    }

    public void colornode(int num, char c) {
        EdelNode en = this.ff[num];
        int i = 0;
        while (i < en.n) {
            this.colornode(en.nodes[i], c);
            ++i;
        }
        en.c = c;
    }

    public void killnode(int num) {
        this.killnoderecur0(num);
    }

    public void killnoderecur0(int num) {
        EdelNode en = this.ff[num];
        int i = 0;
        while (i < en.n) {
            this.killnoderecur(en.nodes[i]);
            ++i;
        }
        en.n = 0;
    }

    public void killnoderecur(int num) {
        EdelNode en = this.ff[num];
        if (num == 0) {
            return;
        }
        int i = 0;
        while (i < en.n) {
            this.killnoderecur(en.nodes[i]);
            ++i;
        }
        en.inusep = false;
        en.n = 0;
    }

    public int getfreenode() {
        int i = 0;
        while (i < 128) {
            if (!this.ff[i].inusep) {
                return i;
            }
            ++i;
        }
        return -1;
    }

    public boolean grownode(int num) {
        EdelNode en = this.ff[num];
        if (en.n >= 3) {
            return false;
        }
        int newx = en.x + (int)(56.0 * Math.cos((double)(270 + (en.n - 1) * 30) * Math.PI / 180.0));
        int newy = en.y + (int)(56.0 * Math.sin((double)(270 + (en.n - 1) * 30) * Math.PI / 180.0));
        int myn = this.getfreenode();
        if (myn == -1) {
            return false;
        }
        en.nodes[en.n++] = myn;
        EdelNode f = this.ff[myn];
        f.inusep = true;
        f.n = 0;
        f.x = newx;
        f.y = newy;
        f.c = en.c;
        return true;
    }
}
