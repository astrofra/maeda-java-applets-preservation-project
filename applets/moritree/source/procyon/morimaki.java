import java.util.Vector;
import java.awt.Graphics;
import java.util.Random;
import java.util.Hashtable;

// 
// Decompiled by Procyon v0.6.0
// 

class morimaki extends tgo2custom
{
    int cbw;
    int cbh;
    pxg px;
    threedbuf2 tm;
    float[] vbuf;
    VirtualSphere vsph;
    aim[][] am;
    aim[] labels;
    float[] txinf;
    float[] txinftmp;
    float[] txwp;
    twrap tt;
    twrap tw;
    aim morim;
    aim jm;
    float[] roll;
    float[] rolltmp;
    float[] lastrolltmp;
    final int nms = 3;
    int[] rollbuf;
    int mscc;
    twrap tr;
    float[] lastms;
    String[][] keys;
    Hashtable ht;
    String[] ky;
    aim[] im;
    double[] ths;
    float[][] vs;
    float[][] tmpvs;
    long[] kfree;
    float[][] tmpmx;
    Hashtable kht;
    Random ran;
    int[] text;
    int textc;
    int[] inds;
    Graphics myg;
    boolean initp;
    int lastmx;
    int lastmy;
    long lastnt;
    boolean lastmb;
    Point p;
    Point q;
    Point org;
    
    public void closing(final float dt) {
        this.px.fade2black((int)(255.0f - dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }
    
    public morimaki(final pxg _px, final Graphics gv, final int _cbw, final int _cbh) {
        this.vbuf = new float[16];
        this.vsph = new VirtualSphere();
        this.txinf = new float[3];
        this.txinftmp = new float[3];
        this.txwp = new float[3];
        this.tw = new twrap(this.txwp, false);
        this.roll = new float[2];
        this.rolltmp = new float[2];
        this.lastrolltmp = new float[2];
        this.rollbuf = new int[6];
        this.mscc = 0;
        this.tr = new twrap(this.roll);
        this.lastms = new float[6];
        this.keys = new String[][] { { "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "^" }, { "q", "w", "e", "r", "t", "y", "u", "i", "o", "p" }, { "a", "s", "d", "f", "g", "h", "j", "k", "l", ";", ":", "]" }, { "z", "x", "c", "v", "b", "n", "m", ",", ".", "/", "\\" } };
        this.tmpmx = new float[4][4];
        this.kht = new Hashtable();
        this.ran = new Random();
        this.text = new int[64];
        this.textc = 0;
        this.initp = false;
        this.lastmb = false;
        this.p = new Point();
        this.q = new Point();
        this.org = new Point();
        final Vector v1 = new Vector();
        final Vector v2 = new Vector();
        final Vector v3 = new Vector();
        this.myg = gv;
        this.px = _px;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.labels = aimcluster.divvyy("ims/labels.gif", 6);
        this.tm = new threedbuf2(false);
        this.am = aimcluster.divvyxy("ims/kbd1b.gif", 12, 4);
        int k = 0;
        final float spc = 1.5f;
        float ylev = -this.am[0][0].h * 2 * spc;
        float rad = 200.0f;
        this.ht = new Hashtable();
        for (int j = 0; j < this.keys.length; ++j) {
            rad = 200.0f * (float)Math.cos(6.30318 * ((j - 1.5f) * 20.0f) / 360.0);
            for (int i = 0; i < this.keys[j].length; ++i) {
                final float[] f = new float[4];
                final float xlev = i * this.am[0][0].w * spc - this.keys[j].length * this.am[0][0].w * spc / 2.0f;
                final float zlev = (float)Math.sqrt(rad * rad - xlev * xlev);
                f[0] = xlev;
                f[1] = ylev;
                f[2] = ((i % 2 == 0) ? zlev : (-zlev));
                f[3] = 0.0f;
                this.ht.put(this.keys[j][i], this.am[i][j]);
                v1.addElement(this.keys[j][i]);
                v2.addElement(this.am[i][j]);
                v3.addElement(f);
                this.kht.put(this.keys[j][i], new Integer(k++));
            }
            ylev += this.am[0][0].h * spc;
        }
        this.morim = new aim("ims/mori_w.gif");
        this.jm = new aim("ims/maedasm.gif");
        this.ky = new String[v1.size()];
        this.im = new aim[v1.size()];
        this.ths = new double[v1.size()];
        this.vs = new float[v1.size()][];
        this.tmpvs = new float[v1.size()][4];
        this.inds = new int[v1.size()];
        this.kfree = new long[v1.size()];
        for (int i = 0; i < v1.size(); ++i) {
            this.ky[i] = v1.elementAt(i);
            this.im[i] = v2.elementAt(i);
            this.vs[i] = v3.elementAt(i);
            this.ths[i] = this.ran.nextFloat() * 3.14 * 2.0;
        }
    }
    
    public void draw(final Graphics g, final int cbw, final int cbh, final int mx, final int my, final boolean mb, final int mk, final long nt) {
        long birthdt = nt - super.t;
        this.px.setgray(0);
        this.px.fillRect(0, 0, cbw, cbh);
        final int cbx = cbw / 2;
        final int cby = cbh / 2;
        if (!mb) {
            this.mscc = 0;
        }
        if (!this.initp) {
            this.lastmx = mx;
            this.lastmy = my;
            this.initp = true;
            this.lastnt = nt;
            this.txinf[0] = (float)cbx;
            this.txinf[1] = (float)cby;
            this.txinf[2] = (float)(cbx - 180);
            this.txwp[0] = 0.0f;
            this.txwp[1] = 0.0f;
        }
        if (mb) {
            if (this.mscc == 0) {
                for (int i = 0; i < 6; i += 2) {
                    this.rollbuf[i] = mx;
                    this.rollbuf[i + 1] = my;
                }
                ++this.mscc;
                this.lastrolltmp[0] = (this.lastrolltmp[1] = 0.0f);
            }
            else {
                System.arraycopy(this.rollbuf, 2, this.rollbuf, 0, 4);
                this.rollbuf[4] = mx;
                this.rollbuf[5] = my;
            }
            this.rolltmp[0] = (this.rolltmp[1] = 0.0f);
            for (int i = 1; i < 3; ++i) {
                final float[] rolltmp = this.rolltmp;
                final int n = 0;
                rolltmp[n] += this.rollbuf[i * 2] - this.rollbuf[(i - 1) * 2];
                final float[] rolltmp2 = this.rolltmp;
                final int n2 = 1;
                rolltmp2[n2] += this.rollbuf[i * 2 + 1] - this.rollbuf[(i - 1) * 2 + 1];
            }
            final Point org = this.org;
            final Point org2 = this.org;
            final int n3 = 0;
            org2.y = n3;
            org.x = n3;
            this.p.x = (int)this.rolltmp[0];
            this.p.y = (int)this.rolltmp[1];
            final Point q = this.q;
            final Point q2 = this.q;
            final int n4 = 0;
            q2.y = n4;
            q.x = n4;
            this.vsph.vscalc(this.p, this.q, this.org, 100, this.tmpmx);
            int k = 0;
            for (int j = 0; j < 4; ++j) {
                for (int i = 0; i < 4; ++i, ++k) {
                    this.vbuf[k] = this.tmpmx[i][j];
                }
            }
            this.tm.append3(this.vbuf);
            this.tr.purge();
            this.roll[0] = (this.roll[1] = 0.0f);
        }
        else {
            this.tr.clock(nt);
            if (this.lastmb) {
                this.tr.add(new tpodblend(3000L, this.rolltmp, 2, true));
            }
            else if (!this.tr.emptyp) {
                final Point org3 = this.org;
                final Point org4 = this.org;
                final int n5 = 0;
                org4.y = n5;
                org3.x = n5;
                this.p.x = (int)this.roll[0];
                this.p.y = (int)this.roll[1];
                final Point q3 = this.q;
                final Point q4 = this.q;
                final int n6 = 0;
                q4.y = n6;
                q3.x = n6;
                this.vsph.vscalc(this.p, this.q, this.org, 100, this.tmpmx);
                int k = 0;
                for (int j = 0; j < 4; ++j) {
                    for (int i = 0; i < 4; ++i, ++k) {
                        this.vbuf[k] = this.tmpmx[i][j];
                    }
                }
                this.tm.append3(this.vbuf);
            }
        }
        float rot = nt % 15000L * 255L / 15000.0f;
        this.lastmx = mx;
        this.lastmy = my;
        rot = nt % 1500000L * 255.0f / 1500000.0f;
        for (int i = 0; i < this.ky.length; ++i) {
            float r = perlinnoise.noise(i * 255.0f / (this.ky.length - 1), rot, 0.0f);
            float y = perlinnoise.noise(i * 255.0f / (this.ky.length - 1), rot, 1.0f);
            r = cbw / 8 + (1.0f - (y + 1.0f) / 2.0f) * cbw / 2.0f + cbw * 3 / 4 * r;
            y *= cbh / 3;
            double th = this.ths[i] + nt % 5000L * 3.14 * 2.0 / 5000.0;
            final double dth = (nt - this.lastnt) * 0.5 / 30.0;
            final double[] ths = this.ths;
            final int n7 = i;
            ths[n7] += dth * perlinnoise.noise(i * 255.0f / (this.ky.length - 1), rot, 2.0f);
            th = this.ths[i];
            final float x = (float)(r * Math.cos(th));
            final float z = (float)(r * Math.sin(th));
            this.vs[i][0] = x;
            this.vs[i][1] = y;
            this.vs[i][2] = z;
        }
        this.tm.xformpts3(this.vs, this.tmpvs, this.inds);
        if (mk != 0) {
            final Integer p = this.kht.get(String.valueOf((char)mk));
            if (p != null) {
                final int ind = p;
                this.kfree[ind] = System.currentTimeMillis();
                if (this.textc < this.text.length) {
                    this.text[this.textc++] = ind;
                }
                for (int i = 0; i < this.inds.length; ++i) {
                    if (this.inds[i] == ind) {
                        break;
                    }
                }
            }
        }
        this.px.setgray(255);
        final float min = this.tmpvs[this.inds[0]][2];
        final float rng = this.tmpvs[this.inds[this.ky.length - 1]][2] - min;
        final int dx = 0;
        final int dy = 0;
        if (birthdt < 2000L && birthdt < 0L) {
            birthdt = 0L;
        }
        for (int i = 0; i < this.ky.length; ++i) {
            final int ind2 = this.inds[i];
            final float gv = (this.tmpvs[this.inds[i]][2] - min) / rng;
            long dt = nt - this.kfree[ind2];
            if (birthdt < 2000L) {
                this.px.setgray(tg2.blend((int)(63.0f * gv), 0, birthdt / 2000.0f));
            }
            else if (dt < 4000L) {
                if (dt < 1500L) {
                    this.px.setgray(255);
                }
                else {
                    this.px.setgray((int)(63.0f + 192L * (2500L - (dt - 1500L)) * gv / 2500.0f));
                }
            }
            else {
                this.px.setgray((int)(63.0f * gv));
            }
            final aim aim = this.im[ind2];
            final pxg px = this.px;
            final int kx = (int)(this.tmpvs[ind2][0] + cbx + 0.5f);
            final int ky;
            aim.draw(px, kx, ky = (int)(this.tmpvs[ind2][1] + cby + 0.5f));
            if (dt < 4000L) {
                if (dt >= 1500L) {
                    dt -= 1500L;
                    this.px.setgray((int)(255L * (2500L - dt) / 2500L));
                }
                this.labels[0].draw(this.px, kx + 18, ky);
            }
        }
        if (birthdt < 2000L) {
            this.px.setgray(tg2.blend(255, 0, birthdt / 2000.0f));
        }
        else {
            this.px.setgray(255);
        }
        this.morim.draw(this.px, cbw - 100, cbh - 40);
        this.jm.draw(this.px, cbw - 9, 5);
        this.lastnt = nt;
        this.lastmb = mb;
    }
}
