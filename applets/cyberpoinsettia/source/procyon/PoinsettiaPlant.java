import java.awt.image.ImageObserver;
import java.awt.Panel;
import java.awt.Image;
import java.awt.Graphics;
import java.util.Random;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class PoinsettiaPlant
{
    static final int maxnodes = 128;
    EdelNode[] ff;
    int palmx;
    int palmy;
    int sproutx;
    int sprouty;
    int nodedrag;
    int selnode;
    boolean prevrender;
    int cbw;
    int cbh;
    mycube cube;
    Color xmasgreen;
    Color xmasrg;
    int ndim;
    int ndim2;
    int ndimb;
    int hitres;
    int bnode;
    int anode;
    static final int nsnow = 150;
    static final int grassc = 50;
    int[] snowx;
    int[] snowy;
    int[] snowh;
    int[] snowv;
    static final int sncolmax = 10;
    int snind;
    Color[] sncol;
    Random ran;
    long lastfallt;
    long curt;
    
    public void clearnodes() {
        for (int i = 0; i < 128; ++i) {
            this.ff[i].inusep = false;
        }
        this.ff[0].inusep = true;
        this.ff[0].c = 'g';
        this.ff[0].n = 0;
        this.ff[0].y = this.sprouty;
        this.testnodes();
    }
    
    public PoinsettiaPlant(final int x, final int y, final int w, final int h, final Color col, final Color col2, final mycube cb) {
        this.ff = new EdelNode[128];
        this.nodedrag = -1;
        this.prevrender = false;
        this.ndim = 3;
        this.ndim2 = 6;
        this.ndimb = 8;
        this.hitres = -1;
        this.bnode = -1;
        this.anode = -1;
        this.snowx = new int[150];
        this.snowy = new int[150];
        this.snowh = new int[52];
        this.snowv = new int[52];
        this.sncol = new Color[10];
        this.ran = new Random();
        this.lastfallt = -1L;
        this.cbw = w;
        this.cbh = h;
        this.cube = cb;
        this.xmasgreen = col;
        this.xmasrg = col2;
        this.sproutx = x;
        this.sprouty = y;
        for (int i = 0; i < 128; ++i) {
            this.ff[i] = new EdelNode();
            this.ff[i].inusep = false;
        }
        this.ff[0].inusep = true;
        this.ff[0].c = 'g';
        this.ff[0].n = 0;
        this.ff[0].x = x;
        this.ff[0].y = y;
        this.snowinit(w, h);
        this.testnodes();
    }
    
    public void nodehittest(final int num, final int x, final int y) {
        final EdelNode en = this.ff[num];
        if (this.hitres != -1) {
            return;
        }
        for (int i = 0; i < en.n; ++i) {
            this.nodehittest(en.nodes[i], x, y);
        }
        if (x > en.x - this.ndimb && x < en.x + this.ndimb && y > en.y - this.ndimb && y < en.y + this.ndimb) {
            this.hitres = num;
        }
    }
    
    public int nodehittest(final int x, final int y) {
        this.hitres = -1;
        this.nodehittest(0, x, y);
        return this.hitres;
    }
    
    public void testnodes() {
    }
    
    public void drawnodesall(final Graphics g, final boolean mbutton, final int mx, final int my, final Image[] pims, final long curt, final Panel pan) {
        final Image pim = pims[0];
        final Image pim2 = pims[1];
        final Image pim3 = pims[2];
        final Image pim4 = pims[3];
        final int n = -1;
        this.bnode = n;
        this.anode = n;
        this.drawnodes(g, 0, mx, my);
        if (this.bnode >= 0) {
            final EdelNode en = this.ff[this.bnode];
            g.setColor(Color.gray);
            g.drawRect(en.x - this.ndim - 3, en.y - this.ndim - 3, this.ndim2 + 6, this.ndim2 + 6);
            g.drawImage(pim2, en.x + 8, en.y - 8, pan);
        }
        if (this.selnode == this.anode && this.anode >= 0) {
            final EdelNode en = this.ff[this.anode];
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
                }
                else {
                    g.fillRect(this.palmx + 16, this.palmy + 1, 16, 16);
                }
            }
            final int j = (mx - this.palmx) / 16;
            final boolean ycheck = my > this.palmy && my < this.palmy + 16;
            if (j >= 0 && j < 5 && mx > this.palmx && ycheck) {
                if (mbutton && j < 4 && !this.prevrender) {
                    g.setColor(Color.darkGray);
                    g.fillRect(this.palmx + 15 * j, this.palmy + 1, 16, 16);
                }
                if (j >= 3) {
                    if (mbutton) {
                        g.setColor(Color.lightGray);
                        g.drawRect(this.palmx + 45 + 8, this.palmy + 1, 15, 15);
                    }
                    else {
                        g.setColor(Color.gray);
                        g.fillRect(this.palmx + 45 + 8, this.palmy + 1, 16, 16);
                    }
                }
            }
            if (this.prevrender && mbutton) {
                if (curt % 300L > 150L) {
                    g.drawImage(pim3, this.palmx, this.palmy, pan);
                }
            }
            else {
                g.drawImage((en.n > 0) ? pim4 : pim, this.palmx, this.palmy, pan);
            }
            if (j >= 0 && j < 3 && mx > this.palmx && ycheck && !mbutton) {
                g.setColor(Color.white);
                g.drawRect(this.palmx + 15 * j, this.palmy + 1, 15, 15);
            }
        }
    }
    
    public void drawnodespickup(final Graphics g, final boolean mbutton, final int mx, final int my, final long curt, final Panel pan) {
        final int n = -1;
        this.bnode = n;
        this.anode = n;
        this.drawnodes(g, 0, mx, my);
    }
    
    public void snowinit(final int w, final int h) {
        for (int i = 0; i < 150; ++i) {
            this.snowx[i] = (int)(this.ran.nextFloat() * w);
            this.snowy[i] = (int)(this.ran.nextFloat() * h);
        }
        int i;
        for (i = 0; i < 50; ++i) {
            this.snowh[i] = h - 2;
            this.snowv[i] = i * w / 50;
        }
        this.snowv[i - 1] = this.cbw;
        this.snowh[i] = h;
        this.snowv[i++] = this.cbw;
        this.snowh[i] = h;
        this.snowv[i] = 0;
        for (i = 0; i < 10; ++i) {
            int val = 200 * i / 9 + 56;
            if (val < 0) {
                val = 0;
            }
            if (val > 255) {
                val = 255;
            }
            this.sncol[i] = new Color(val, val, val);
        }
    }
    
    public void snowfall(final Graphics g) {
        if (!this.prevrender) {
            return;
        }
        this.curt = System.currentTimeMillis();
        g.setColor(Color.white);
        this.snind = 0;
        if (this.curt - this.lastfallt > 100L) {
            this.lastfallt = this.curt;
            for (int i = 0; i < 150; ++i) {
                this.snind = i % 10;
                g.setColor(this.sncol[this.snind]);
                final int x = this.snowx[i];
                int y = this.snowy[i];
                if (++y > this.cbh) {
                    final int ind = x * 50 / this.cbw + 1;
                    if (ind < 50 && ind >= 0) {
                        final int[] snowh = this.snowh;
                        final int n = ind;
                        --snowh[n];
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
            }
        }
        else {
            for (int i = 0; i < 150; ++i) {
                final int x = this.snowx[i];
                final int y = this.snowy[i];
                this.snind = i % 10;
                g.setColor(this.sncol[this.snind]);
                g.drawLine(x - 3, y, x + 2, y);
                g.drawLine(x - 1, y - 2, x + 1, y + 2);
                g.drawLine(x - 1, y + 2, x + 1, y - 2);
            }
        }
        g.setColor(Color.white);
        g.fillPolygon(this.snowv, this.snowh, 52);
    }
    
    public void drawnodes(final Graphics g, final int num, final int mx, final int my) {
        final EdelNode en = this.ff[num];
        for (int i = 0; i < en.n; ++i) {
            final EdelNode f = this.ff[en.nodes[i]];
            g.setColor(this.xmasgreen);
            g.drawLine(en.x, en.y, f.x, f.y);
            this.drawnodes(g, en.nodes[i], mx, my);
        }
        g.setColor(this.xmasgreen);
        g.drawLine(this.sproutx, this.sprouty, this.sproutx, this.ff[0].y);
        g.setColor((en.c == 'r') ? Color.red : Color.green);
        if (this.prevrender) {
            if (en.n <= 1) {
                if (en.c == 'r') {
                    g.setColor(this.xmasrg);
                    this.cube.draw(g, en.x, en.y, 6, 6, en.vext);
                    g.setColor(Color.red);
                    this.cube.draw(g, en.x, en.y, 24, 24, en.vext);
                }
                else {
                    this.cube.draw(g, en.x, en.y, 24, 20, en.vext);
                }
            }
        }
        else if (en.n <= 1) {
            g.fillRect(en.x - this.ndim + 1, en.y - this.ndim + 1, this.ndim2 + 1 - 2, this.ndim2 + 1 - 2);
        }
        else {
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
    
    public void xlatenode(final int num, final int dx, final int dy) {
        final EdelNode en = this.ff[num];
        for (int i = 0; i < en.n; ++i) {
            this.xlatenode(en.nodes[i], dx, dy);
        }
        final EdelNode edelNode = en;
        edelNode.x += dx;
        final EdelNode edelNode2 = en;
        edelNode2.y += dy;
    }
    
    public void colornode(final int num, final char c) {
        final EdelNode en = this.ff[num];
        for (int i = 0; i < en.n; ++i) {
            this.colornode(en.nodes[i], c);
        }
        en.c = c;
    }
    
    public void killnode(final int num) {
        this.killnoderecur0(num);
    }
    
    public void killnoderecur0(final int num) {
        final EdelNode en = this.ff[num];
        for (int i = 0; i < en.n; ++i) {
            this.killnoderecur(en.nodes[i]);
        }
        en.n = 0;
    }
    
    public void killnoderecur(final int num) {
        final EdelNode en = this.ff[num];
        if (num == 0) {
            return;
        }
        for (int i = 0; i < en.n; ++i) {
            this.killnoderecur(en.nodes[i]);
        }
        en.inusep = false;
        en.n = 0;
    }
    
    public int getfreenode() {
        for (int i = 0; i < 128; ++i) {
            if (!this.ff[i].inusep) {
                return i;
            }
        }
        return -1;
    }
    
    public boolean grownode(final int num) {
        final EdelNode en = this.ff[num];
        if (en.n >= 3) {
            return false;
        }
        final int newx = en.x + (int)(56.0 * Math.cos((270 + (en.n - 1) * 30) * 3.141592653589793 / 180.0));
        final int newy = en.y + (int)(56.0 * Math.sin((270 + (en.n - 1) * 30) * 3.141592653589793 / 180.0));
        final int myn = this.getfreenode();
        if (myn == -1) {
            return false;
        }
        en.nodes[en.n++] = myn;
        final EdelNode f = this.ff[myn];
        f.inusep = true;
        f.n = 0;
        f.x = newx;
        f.y = newy;
        f.c = en.c;
        return true;
    }
}
