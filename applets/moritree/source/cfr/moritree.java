/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;

class moritree
extends tgo2custom {
    int orgx;
    int orgy;
    int imw;
    int imh;
    final int mxpts = 256;
    final int mxjpts = 512;
    jpt[] jpts = new jpt[512];
    static float[] vec4f = new float[4];
    Random ran = new Random();
    int cbw;
    int cbh;
    pxg px;
    threedbuf2 tm;
    aim[][] am;
    int nams = 0;
    int whichnam;
    aim[][][] ams;
    aim morim;
    aim jm;
    int[] bctr = new int[1];
    int[][] bpts = new int[256][3];
    int[] bcols = new int[256];
    aim[] bams = new aim[256];
    node[] bans = new node[256];
    String[][] keys = new String[][]{{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "^"}, {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"}, {"a", "s", "d", "f", "g", "h", "j", "k", "l", ";", ":", "]"}, {"z", "x", "c", "v", "b", "n", "m", ",", ".", "/", "\\"}};
    Graphics myg;
    int cbx;
    int cby;
    Hashtable ht = new Hashtable();
    Vector allbn = new Vector();
    Vector allgn = new Vector();
    node basenode;
    node growthnode;
    int ylevelcutoff = 0;
    long lastnt;
    boolean initp = false;
    int lastnam;
    long switchnamt = -1L;
    long switchnamdt = 1000L;
    int lastmk;
    int lastnamswitchctr;

    public void initskilift() {
        int i = 0;
        while (i < 512) {
            this.jpts[i] = new jpt();
            this.jpts[i].alivep = false;
            ++i;
        }
    }

    public int getskilift() {
        int i = 0;
        while (i < 512) {
            if (!this.jpts[i].alivep) {
                return i;
            }
            ++i;
        }
        return -1;
    }

    public boolean skilift(aim im, int x0, int y0, int x1, long nt, long ntmax) {
        int j = this.getskilift();
        if (j == -1) {
            return false;
        }
        this.jpts[j].setv(im, x0, y0, x1, nt, ntmax);
        return true;
    }

    public void drawskilift(long nt) {
        this.px.setgray(64);
        int i = 0;
        while (i < 512) {
            this.jpts[i].draw(nt);
            ++i;
        }
    }

    public int pir(int n) {
        return (int)(this.ran.nextFloat() * (float)n + 0.5f);
    }

    public int pir(int n, int nmin) {
        int dn = n - nmin;
        return nmin + this.pir(dn);
    }

    public float pfr(float n) {
        return this.ran.nextFloat() * n;
    }

    public float pfr(float n, float nmin) {
        float dn = n - nmin;
        return nmin + dn;
    }

    public float npfr(float n, float nmin) {
        float dn = n - nmin;
        if (this.ran.nextFloat() < 0.5f) {
            return dn + this.pfr(dn);
        }
        return -(dn + this.pfr(dn));
    }

    public float npfr(float n) {
        return this.ran.nextFloat() * n * 2.0f - n;
    }

    public void closing(float dt) {
        this.px.fade2black((int)(255.0f - dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }

    public moritree(pxg _px, Graphics gv, int _cbw, int _cbh) {
        this.px = _px;
        this.myg = gv;
        this.cbx = _cbw / 2;
        this.cby = _cbh / 2;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.morim = new aim("ims/mori_w.gif");
        this.jm = new aim("ims/maedasm.gif");
        this.ams = new aim[2][][];
        this.ams[this.nams++] = aimcluster.divvyxy("ims/kbd1c.gif", 12, 4);
        this.ams[this.nams++] = aimcluster.divvyxy("ims/kbd2c.gif", 12, 4);
        this.whichnam = 0;
        this.am = this.ams[0];
        int k = 0;
        int j = 0;
        while (j < this.keys.length) {
            int i = 0;
            while (i < this.keys[j].length) {
                this.ht.put(this.keys[j][i], new plop(this.am[i][j], this.keys[j][i], i, j, k++));
                node n = new node(null, System.currentTimeMillis(), this.keys[j][i], this.am[i][j], -(3 - j) * 2 + i * 15 - 90, j * 8, j * 15 - 30, 0);
                n.secreti = i++;
                n.secretj = j;
                this.allbn.addElement(n);
                this.allgn.addElement(n);
            }
            ++j;
        }
        this.imw = this.am[0][0].w;
        this.imh = this.am[0][0].h;
        this.tm = new threedbuf2(false);
        this.bctr[0] = 0;
        this.initskilift();
    }

    public void switchnam() {
        this.lastnam = this.whichnam++;
        this.whichnam %= this.nams;
        this.am = this.ams[this.whichnam];
        this.switchnamt = System.currentTimeMillis();
        this.lastnamswitchctr = 0;
    }

    public int dogrow(String kstr, long nt) {
        plop p = (plop)this.ht.get(kstr);
        if (p != null) {
            int i = 0;
            while (i < 4) {
                int kindex = p.kindex;
                if (this.growthnode.nlevel < 32) {
                    this.growthnode = (node)this.allgn.elementAt(kindex);
                    this.growthnode.attach(nt, kstr, this.am[p.i][p.j]);
                    this.allgn.setElementAt(this.growthnode, kindex);
                }
                ++i;
            }
            return p.kindex;
        }
        return -1;
    }

    public void draw(Graphics g, int cbw, int cbh, int mx, int my, boolean mb, int mk, long nt) {
        long birthdt = nt - this.t;
        try {
            this.px.setgray(0);
            this.px.fillRect(0, 0, cbw, cbh);
            if (this.lastmk != mk && mk == 32) {
                this.switchnam();
                System.out.println("nam switched");
            }
            this.lastmk = mk;
            this.px.setgray(255);
            int hitkey = this.dogrow(String.valueOf((char)mk), nt);
            this.tm.push3();
            this.tm.rotate3(0.0f, (float)Math.sin((double)(nt % 6000L) * Math.PI * 2.0 / 6000.0) * 45.0f, 0.0f);
            int nbn = this.allbn.size();
            this.orgx = this.cbx;
            this.orgy = cbh - cbh / 6;
            int j = 0;
            while (j < nbn) {
                this.growthnode = (node)this.allgn.elementAt(j);
                this.basenode = (node)this.allbn.elementAt(j);
                this.bctr[0] = 0;
                this.basenode.tick(nt, this.bpts, this.bams, this.bcols, this.bans, this.bctr);
                if (j == 0) {
                    this.ylevelcutoff = this.basenode.py;
                }
                int i = 0;
                while (i < this.bctr[0]) {
                    int x = this.bpts[i][0];
                    int y = this.bpts[i][1];
                    if (hitkey == j) {
                        this.px.setgray(255);
                    } else {
                        this.px.setgray(this.bcols[i]);
                    }
                    if (mb && mx > x - 3 && my > y - 3 && mx < x + this.imw + 3 && my < y + this.imh + 3) {
                        if (i == 0) {
                            hitkey = j;
                            this.dogrow(this.basenode.s, nt);
                            this.px.setgray(196);
                            this.bams[i].draw(this.px, x, y);
                        } else if (y < this.ylevelcutoff - 16) {
                            this.bans[i].doexpire(nt);
                            this.px.setgray(63);
                            this.bams[i].draw(this.px, x, y);
                        }
                    } else {
                        this.bams[i].draw(this.px, x, y);
                    }
                    ++i;
                }
                this.basenode.cleanup(nt);
                this.allgn.setElementAt(this.growthnode, j);
                ++j;
            }
            this.tm.pop3();
            this.drawskilift(nt);
            if (birthdt < 2000L) {
                this.px.setgray(tg2.blend(255, 0, (float)birthdt / 2000.0f));
            } else {
                this.px.setgray(255);
            }
            this.morim.draw(this.px, cbw - 100, cbh - 40);
            this.jm.draw(this.px, cbw - 9, 5);
            this.lastnt = nt;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    class jpt {
        aim im;
        int x0;
        int y0;
        int x1;
        long birtht;
        boolean alivep;
        long dtmax;

        public void setv(aim _im, int a, int b, int c, long nt, long _dtmax) {
            this.im = _im;
            this.x0 = a;
            this.y0 = b;
            this.x1 = c;
            this.dtmax = _dtmax;
            this.birtht = nt;
            this.alivep = true;
        }

        public void freelift() {
            this.alivep = false;
        }

        public void draw(long nt) {
            if (!this.alivep) {
                return;
            }
            long dt = nt - this.birtht;
            if (dt > this.dtmax) {
                this.freelift();
                return;
            }
            int x = this.x0 + (int)((long)this.x1 * dt * dt / this.dtmax / this.dtmax);
            int y = this.y0 + (int)((long)moritree.this.cbh * dt * dt / this.dtmax / this.dtmax);
            if (x < 0 || y < 0 || x > moritree.this.cbw || y > moritree.this.cbh) {
                this.freelift();
            } else {
                this.im.draw(moritree.this.px, x, y);
            }
        }
    }

    class plop {
        aim im;
        String s;
        int i;
        int j;
        int kindex;
        long t;

        public plop(aim a, String _s, int _i, int _j, int _k) {
            this.im = a;
            this.s = _s;
            this.i = _i;
            this.j = _j;
            this.kindex = _k;
        }

        public void sett(long _t) {
            this.t = _t;
        }
    }

    class node {
        String s;
        aim im;
        int nlevel;
        long diet = -1L;
        long expt;
        float x;
        float y;
        float z;
        int px;
        int py;
        int lastpx;
        int secreti;
        int secretj;
        long birtht;
        int growtht = 500;
        node parent;
        long growthnodet = -1L;
        Vector v = new Vector();
        boolean forceexpirep = false;

        public void anointgrowthnode(long nt) {
            this.growthnodet = nt;
        }

        public void cleanup(long nt) {
            int vs = this.v.size();
            int i = 0;
            while (i < vs) {
                node n = (node)this.v.elementAt(i);
                if (n.expirep(nt)) {
                    if (moritree.this.skilift(n.im, n.px, n.py, (n.px - n.lastpx) * 10, nt, 2000 + moritree.this.pir(2000))) {
                        n.cleanup(nt);
                        this.v.removeElementAt(i);
                        if (n == moritree.this.growthnode) {
                            moritree.this.growthnode = this;
                            this.anointgrowthnode(nt);
                        }
                        --vs;
                        continue;
                    }
                    return;
                }
                n.cleanup(nt);
                ++i;
            }
        }

        public node(node _parent, long _nt, String _s, aim _im, float _x, float _y, float _z, int _nlevel) {
            this.parent = _parent;
            this.x = _x;
            this.y = _y;
            this.z = _z;
            this.s = _s;
            this.im = _im;
            this.birtht = _nt;
            this.nlevel = _nlevel;
            this.expt = 3000 + moritree.this.pir(3000);
        }

        public void doexpire(long nt) {
            if (this.parent != null) {
                this.forceexpirep = true;
                this.diet = nt;
                this.expt = 50L;
            }
            int vs = this.v.size();
            int i = 0;
            while (i < vs) {
                ((node)this.v.elementAt(i)).doexpire(nt);
                ++i;
            }
        }

        public boolean expirep(long nt) {
            if (this.forceexpirep) {
                return true;
            }
            if (this.diet > 0L) {
                return nt - this.diet > this.expt;
            }
            return false;
        }

        public void tick(long t, int[][] pts, aim[] pams, int[] cols, node[] bans, int[] pptctr) {
            int vs = this.v.size();
            int ptctr = pptctr[0];
            long dt = t - this.birtht;
            boolean drawp = true;
            moritree.this.tm.push3();
            if (dt > (long)this.growtht) {
                moritree.this.tm.translate3(this.x, this.y, this.z);
                moritree.this.tm.getxyz(vec4f, this.x, this.y, this.z);
            } else if (dt < 0L) {
                drawp = false;
            } else {
                float sc = (float)dt / (float)this.growtht;
                moritree.this.tm.translate3(sc * this.x, sc * this.y, sc * this.z);
            }
            moritree.this.tm.getxyz(vec4f, 0.0f, 0.0f, 0.0f);
            if (ptctr >= pams.length) {
                System.out.println("exceeded max length");
                moritree.this.tm.pop3();
                return;
            }
            pams[ptctr] = this.im;
            this.lastpx = this.px;
            bans[ptctr] = this;
            int n = moritree.this.orgx + (int)(vec4f[0] + 0.5f);
            pts[ptctr][0] = n;
            this.px = n;
            int n2 = moritree.this.orgy + (int)(0.5f + vec4f[1]);
            pts[ptctr][1] = n2;
            this.py = n2;
            pts[ptctr][2] = (int)vec4f[2];
            if (this.parent == null) {
                cols[ptctr] = 255;
            } else if (this == moritree.this.growthnode) {
                long dht;
                long gt = t - this.growthnodet;
                cols[ptctr] = gt > 500L ? (this.diet > 0L ? ((dht = t - this.diet - (this.expt - 500L)) < 500L ? 127 + (int)(128L * (500L - dht) / 500L) : 255) : 255) : 127 + (int)(128L * gt / 500L);
            } else if (this.diet > 0L) {
                long dht = t - this.diet - (this.expt - 500L);
                cols[ptctr] = 127;
                cols[ptctr] = dht < 500L && dht > 0L ? 63 + (int)(64L * (500L - dht) / 500L) : 127;
            } else {
                cols[ptctr] = 127;
            }
            pptctr[0] = pptctr[0] + 1;
            int i = 0;
            while (i < vs) {
                node nn = (node)this.v.elementAt(i);
                nn.tick(t, pts, pams, cols, bans, pptctr);
                ++i;
            }
            if (vs == 0) {
                if (this.diet == -1L) {
                    this.diet = t;
                }
            } else {
                this.diet = -1L;
            }
            moritree.this.tm.pop3();
        }

        node attach(long nt, String _s, aim _im) {
            node nnode;
            int vs = this.v.size();
            long futurebirtht = nt;
            long dt = nt - this.birtht;
            float fv = (float)this.nlevel / 5.0f;
            if (fv > 1.0f) {
                fv = 1.0f;
            }
            float mindef = 8.0f * fv + moritree.this.pfr(2.0f);
            float maxdef = 16.0f * fv + moritree.this.pfr(4.0f);
            fv = (float)(8 - this.nlevel) / 8.0f;
            if (fv < 0.0f) {
                fv = 0.0f;
            }
            float mingrowth = 8.0f * fv + moritree.this.pfr(4.0f);
            float maxgrowth = 16.0f * fv + moritree.this.pfr(8.0f);
            if (vs == 0) {
                nnode = new node(this, futurebirtht, _s, _im, moritree.this.npfr(maxdef, mindef), -moritree.this.pfr(maxgrowth, mingrowth), moritree.this.npfr(maxdef, mindef), this.nlevel + 1);
                this.v.addElement(nnode);
            } else if (moritree.this.ran.nextFloat() > 0.6f) {
                node nn = (node)this.v.elementAt(moritree.this.pir(vs - 1));
                nnode = moritree.this.growthnode = nn.attach(nt, _s, _im);
                nnode.anointgrowthnode(nt);
            } else {
                nnode = new node(this, futurebirtht, _s, _im, moritree.this.npfr(maxdef, mindef), -moritree.this.pfr(maxgrowth, mingrowth), moritree.this.npfr(maxdef, mindef), this.nlevel + 1);
                this.v.addElement(nnode);
            }
            return nnode;
        }

        public void doprint(int nlev, long nt) {
            int vs = this.v.size();
            int i = 0;
            while (i < nlev) {
                System.out.print(" ");
                ++i;
            }
            System.out.println(String.valueOf(this.s) + ": " + this.x + ", " + this.y + ", " + this.z + " < " + vs + "> " + (this.diet > 0L ? nt - this.diet : this.diet) + " " + this.expirep(nt));
            i = 0;
            while (i < vs) {
                node nn = (node)this.v.elementAt(i);
                nn.doprint(nlev + 1, nt);
                ++i;
            }
        }
    }
}

