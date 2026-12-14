import java.util.Vector;
import java.util.Hashtable;
import java.awt.Graphics;
import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

class moritree extends tgo2custom
{
    int orgx;
    int orgy;
    int imw;
    int imh;
    final int mxpts = 256;
    final int mxjpts = 512;
    jpt[] jpts;
    static float[] vec4f;
    Random ran;
    int cbw;
    int cbh;
    pxg px;
    threedbuf2 tm;
    aim[][] am;
    int nams;
    int whichnam;
    aim[][][] ams;
    aim morim;
    aim jm;
    int[] bctr;
    int[][] bpts;
    int[] bcols;
    aim[] bams;
    node[] bans;
    String[][] keys;
    Graphics myg;
    int cbx;
    int cby;
    Hashtable ht;
    Vector allbn;
    Vector allgn;
    node basenode;
    node growthnode;
    int ylevelcutoff;
    long lastnt;
    boolean initp;
    int lastnam;
    long switchnamt;
    long switchnamdt;
    int lastmk;
    int lastnamswitchctr;
    
    static {
        moritree.vec4f = new float[4];
    }
    
    public void initskilift() {
        for (int i = 0; i < 512; ++i) {
            this.jpts[i] = new jpt();
            this.jpts[i].alivep = false;
        }
    }
    
    public int getskilift() {
        for (int i = 0; i < 512; ++i) {
            if (!this.jpts[i].alivep) {
                return i;
            }
        }
        return -1;
    }
    
    public boolean skilift(final aim im, final int x0, final int y0, final int x1, final long nt, final long ntmax) {
        final int j = this.getskilift();
        if (j == -1) {
            return false;
        }
        this.jpts[j].setv(im, x0, y0, x1, nt, ntmax);
        return true;
    }
    
    public void drawskilift(final long nt) {
        this.px.setgray(64);
        for (int i = 0; i < 512; ++i) {
            this.jpts[i].draw(nt);
        }
    }
    
    public int pir(final int n) {
        return (int)(this.ran.nextFloat() * n + 0.5f);
    }
    
    public int pir(final int n, final int nmin) {
        final int dn = n - nmin;
        return nmin + this.pir(dn);
    }
    
    public float pfr(final float n) {
        return this.ran.nextFloat() * n;
    }
    
    public float pfr(final float n, final float nmin) {
        final float dn = n - nmin;
        return nmin + dn;
    }
    
    public float npfr(final float n, final float nmin) {
        final float dn = n - nmin;
        if (this.ran.nextFloat() < 0.5f) {
            return dn + this.pfr(dn);
        }
        return -(dn + this.pfr(dn));
    }
    
    public float npfr(final float n) {
        return this.ran.nextFloat() * n * 2.0f - n;
    }
    
    public void closing(final float dt) {
        this.px.fade2black((int)(255.0f - dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }
    
    public moritree(final pxg _px, final Graphics gv, final int _cbw, final int _cbh) {
        this.jpts = new jpt[512];
        this.ran = new Random();
        this.nams = 0;
        this.bctr = new int[1];
        this.bpts = new int[256][3];
        this.bcols = new int[256];
        this.bams = new aim[256];
        this.bans = new node[256];
        this.keys = new String[][] { { "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "^" }, { "q", "w", "e", "r", "t", "y", "u", "i", "o", "p" }, { "a", "s", "d", "f", "g", "h", "j", "k", "l", ";", ":", "]" }, { "z", "x", "c", "v", "b", "n", "m", ",", ".", "/", "\\" } };
        this.ht = new Hashtable();
        this.allbn = new Vector();
        this.allgn = new Vector();
        this.ylevelcutoff = 0;
        this.initp = false;
        this.switchnamt = -1L;
        this.switchnamdt = 1000L;
        this.px = _px;
        this.myg = gv;
        this.cbx = _cbw / 2;
        this.cby = _cbh / 2;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.morim = new aim("ims/mori_w.gif");
        this.jm = new aim("ims/maedasm.gif");
        (this.ams = new aim[2][][])[this.nams++] = aimcluster.divvyxy("ims/kbd1c.gif", 12, 4);
        this.ams[this.nams++] = aimcluster.divvyxy("ims/kbd2c.gif", 12, 4);
        final aim[][][] ams = this.ams;
        final int whichnam = 0;
        this.whichnam = whichnam;
        this.am = ams[whichnam];
        int k = 0;
        for (int j = 0; j < this.keys.length; ++j) {
            for (int i = 0; i < this.keys[j].length; ++i) {
                this.ht.put(this.keys[j][i], new plop(this.am[i][j], this.keys[j][i], i, j, k++));
                final node n = new node(null, System.currentTimeMillis(), this.keys[j][i], this.am[i][j], (float)(-(3 - j) * 2 + i * 15 - 90), (float)(j * 8), (float)(j * 15 - 30), 0);
                n.secreti = i;
                n.secretj = j;
                this.allbn.addElement(n);
                this.allgn.addElement(n);
            }
        }
        this.imw = this.am[0][0].w;
        this.imh = this.am[0][0].h;
        this.tm = new threedbuf2(false);
        this.bctr[0] = 0;
        this.initskilift();
    }
    
    public void switchnam() {
        this.lastnam = this.whichnam;
        ++this.whichnam;
        this.whichnam %= this.nams;
        this.am = this.ams[this.whichnam];
        this.switchnamt = System.currentTimeMillis();
        this.lastnamswitchctr = 0;
    }
    
    public int dogrow(final String kstr, final long nt) {
        final plop p = this.ht.get(kstr);
        if (p != null) {
            for (int i = 0; i < 4; ++i) {
                final int kindex = p.kindex;
                if (this.growthnode.nlevel < 32) {
                    (this.growthnode = this.allgn.elementAt(kindex)).attach(nt, kstr, this.am[p.i][p.j]);
                    this.allgn.setElementAt(this.growthnode, kindex);
                }
            }
            return p.kindex;
        }
        return -1;
    }
    
    public void draw(final Graphics g, final int cbw, final int cbh, final int mx, final int my, final boolean mb, final int mk, final long nt) {
        final long birthdt = nt - super.t;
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
            this.tm.rotate3(0.0f, (float)Math.sin(nt % 6000L * 3.141592653589793 * 2.0 / 6000.0) * 45.0f, 0.0f);
            final int nbn = this.allbn.size();
            this.orgx = this.cbx;
            this.orgy = cbh - cbh / 6;
            for (int j = 0; j < nbn; ++j) {
                this.growthnode = this.allgn.elementAt(j);
                this.basenode = this.allbn.elementAt(j);
                this.bctr[0] = 0;
                this.basenode.tick(nt, this.bpts, this.bams, this.bcols, this.bans, this.bctr);
                if (j == 0) {
                    this.ylevelcutoff = this.basenode.py;
                }
                for (int i = 0; i < this.bctr[0]; ++i) {
                    final int x = this.bpts[i][0];
                    final int y = this.bpts[i][1];
                    if (hitkey == j) {
                        this.px.setgray(255);
                    }
                    else {
                        this.px.setgray(this.bcols[i]);
                    }
                    if (mb && mx > x - 3 && my > y - 3 && mx < x + this.imw + 3 && my < y + this.imh + 3) {
                        if (i == 0) {
                            hitkey = j;
                            this.dogrow(this.basenode.s, nt);
                            this.px.setgray(196);
                            this.bams[i].draw(this.px, x, y);
                        }
                        else if (y < this.ylevelcutoff - 16) {
                            this.bans[i].doexpire(nt);
                            this.px.setgray(63);
                            this.bams[i].draw(this.px, x, y);
                        }
                    }
                    else {
                        this.bams[i].draw(this.px, x, y);
                    }
                }
                this.basenode.cleanup(nt);
                this.allgn.setElementAt(this.growthnode, j);
            }
            this.tm.pop3();
            this.drawskilift(nt);
            if (birthdt < 2000L) {
                this.px.setgray(tg2.blend(255, 0, birthdt / 2000.0f));
            }
            else {
                this.px.setgray(255);
            }
            this.morim.draw(this.px, cbw - 100, cbh - 40);
            this.jm.draw(this.px, cbw - 9, 5);
            this.lastnt = nt;
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    class jpt
    {
        aim im;
        int x0;
        int y0;
        int x1;
        long birtht;
        boolean alivep;
        long dtmax;
        
        public jpt() {
        }
        
        public void setv(final aim _im, final int a, final int b, final int c, final long nt, final long _dtmax) {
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
        
        public void draw(final long nt) {
            if (!this.alivep) {
                return;
            }
            final long dt = nt - this.birtht;
            if (dt > this.dtmax) {
                this.freelift();
                return;
            }
            final int x = this.x0 + (int)(this.x1 * dt * dt / this.dtmax / this.dtmax);
            final int y = this.y0 + (int)(moritree.this.cbh * dt * dt / this.dtmax / this.dtmax);
            if (x < 0 || y < 0 || x > moritree.this.cbw || y > moritree.this.cbh) {
                this.freelift();
            }
            else {
                this.im.draw(moritree.this.px, x, y);
            }
        }
    }
    
    class plop
    {
        aim im;
        String s;
        int i;
        int j;
        int kindex;
        long t;
        
        public plop(final aim a, final String _s, final int _i, final int _j, final int _k) {
            this.im = a;
            this.s = _s;
            this.i = _i;
            this.j = _j;
            this.kindex = _k;
        }
        
        public void sett(final long _t) {
            this.t = _t;
        }
    }
    
    class node
    {
        String s;
        aim im;
        int nlevel;
        long diet;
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
        int growtht;
        node parent;
        long growthnodet;
        Vector v;
        boolean forceexpirep;
        
        public void anointgrowthnode(final long nt) {
            this.growthnodet = nt;
        }
        
        public void cleanup(final long nt) {
            int vs = this.v.size();
            int i = 0;
            while (i < vs) {
                final node n = this.v.elementAt(i);
                if (n.expirep(nt)) {
                    if (!moritree.this.skilift(n.im, n.px, n.py, (n.px - n.lastpx) * 10, nt, 2000 + moritree.this.pir(2000))) {
                        return;
                    }
                    n.cleanup(nt);
                    this.v.removeElementAt(i);
                    if (n == moritree.this.growthnode) {
                        (moritree.this.growthnode = this).anointgrowthnode(nt);
                    }
                    --vs;
                }
                else {
                    n.cleanup(nt);
                    ++i;
                }
            }
        }
        
        public node(final node _parent, final long _nt, final String _s, final aim _im, final float _x, final float _y, final float _z, final int _nlevel) {
            this.diet = -1L;
            this.growtht = 500;
            this.growthnodet = -1L;
            this.v = new Vector();
            this.forceexpirep = false;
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
        
        public void doexpire(final long nt) {
            if (this.parent != null) {
                this.forceexpirep = true;
                this.diet = nt;
                this.expt = 50L;
            }
            for (int vs = this.v.size(), i = 0; i < vs; ++i) {
                this.v.elementAt(i).doexpire(nt);
            }
        }
        
        public boolean expirep(final long nt) {
            return this.forceexpirep || (this.diet > 0L && nt - this.diet > this.expt);
        }
        
        public void tick(final long t, final int[][] pts, final aim[] pams, final int[] cols, final node[] bans, final int[] pptctr) {
            final int vs = this.v.size();
            final int ptctr = pptctr[0];
            final long dt = t - this.birtht;
            boolean drawp = true;
            moritree.this.tm.push3();
            if (dt > this.growtht) {
                moritree.this.tm.translate3(this.x, this.y, this.z);
                moritree.this.tm.getxyz(moritree.vec4f, this.x, this.y, this.z);
            }
            else if (dt < 0L) {
                drawp = false;
            }
            else {
                final float sc = dt / (float)this.growtht;
                moritree.this.tm.translate3(sc * this.x, sc * this.y, sc * this.z);
            }
            moritree.this.tm.getxyz(moritree.vec4f, 0.0f, 0.0f, 0.0f);
            if (ptctr >= pams.length) {
                System.out.println("exceeded max length");
                moritree.this.tm.pop3();
                return;
            }
            pams[ptctr] = this.im;
            this.lastpx = this.px;
            bans[ptctr] = this;
            final int[] array = pts[ptctr];
            final int n = 0;
            final int px = moritree.this.orgx + (int)(moritree.vec4f[0] + 0.5f);
            array[n] = px;
            this.px = px;
            final int[] array2 = pts[ptctr];
            final int n2 = 1;
            final int py = moritree.this.orgy + (int)(0.5f + moritree.vec4f[1]);
            array2[n2] = py;
            this.py = py;
            pts[ptctr][2] = (int)moritree.vec4f[2];
            if (this.parent == null) {
                cols[ptctr] = 255;
            }
            else if (this == moritree.this.growthnode) {
                final long gt = t - this.growthnodet;
                if (gt > 500L) {
                    if (this.diet > 0L) {
                        final long dht = t - this.diet - (this.expt - 500L);
                        if (dht < 500L) {
                            cols[ptctr] = 127 + (int)(128L * (500L - dht) / 500L);
                        }
                        else {
                            cols[ptctr] = 255;
                        }
                    }
                    else {
                        cols[ptctr] = 255;
                    }
                }
                else {
                    cols[ptctr] = 127 + (int)(128L * gt / 500L);
                }
            }
            else if (this.diet > 0L) {
                final long dht2 = t - this.diet - (this.expt - 500L);
                cols[ptctr] = 127;
                if (dht2 < 500L && dht2 > 0L) {
                    cols[ptctr] = 63 + (int)(64L * (500L - dht2) / 500L);
                }
                else {
                    cols[ptctr] = 127;
                }
            }
            else {
                cols[ptctr] = 127;
            }
            final int n3 = 0;
            ++pptctr[n3];
            for (int i = 0; i < vs; ++i) {
                final node nn = this.v.elementAt(i);
                nn.tick(t, pts, pams, cols, bans, pptctr);
            }
            if (vs == 0) {
                if (this.diet == -1L) {
                    this.diet = t;
                }
            }
            else {
                this.diet = -1L;
            }
            moritree.this.tm.pop3();
        }
        
        node attach(final long nt, final String _s, final aim _im) {
            final int vs = this.v.size();
            final long futurebirtht = nt;
            final long dt = nt - this.birtht;
            float fv = this.nlevel / 5.0f;
            if (fv > 1.0f) {
                fv = 1.0f;
            }
            final float mindef = 8.0f * fv + moritree.this.pfr(2.0f);
            final float maxdef = 16.0f * fv + moritree.this.pfr(4.0f);
            fv = (8 - this.nlevel) / 8.0f;
            if (fv < 0.0f) {
                fv = 0.0f;
            }
            final float mingrowth = 8.0f * fv + moritree.this.pfr(4.0f);
            final float maxgrowth = 16.0f * fv + moritree.this.pfr(8.0f);
            node nnode;
            if (vs == 0) {
                this.v.addElement(nnode = new node(this, futurebirtht, _s, _im, moritree.this.npfr(maxdef, mindef), -moritree.this.pfr(maxgrowth, mingrowth), moritree.this.npfr(maxdef, mindef), this.nlevel + 1));
            }
            else if (moritree.this.ran.nextFloat() > 0.6f) {
                final node nn = this.v.elementAt(moritree.this.pir(vs - 1));
                moritree.this.growthnode = nn.attach(nt, _s, _im);
                nnode = moritree.this.growthnode;
                nnode.anointgrowthnode(nt);
            }
            else {
                this.v.addElement(nnode = new node(this, futurebirtht, _s, _im, moritree.this.npfr(maxdef, mindef), -moritree.this.pfr(maxgrowth, mingrowth), moritree.this.npfr(maxdef, mindef), this.nlevel + 1));
            }
            return nnode;
        }
        
        public void doprint(final int nlev, final long nt) {
            final int vs = this.v.size();
            for (int i = 0; i < nlev; ++i) {
                System.out.print(" ");
            }
            System.out.println(String.valueOf(this.s) + ": " + this.x + ", " + this.y + ", " + this.z + " < " + vs + "> " + ((this.diet > 0L) ? (nt - this.diet) : this.diet) + " " + this.expirep(nt));
            for (int i = 0; i < vs; ++i) {
                final node nn = this.v.elementAt(i);
                nn.doprint(nlev + 1, nt);
            }
        }
    }
}
