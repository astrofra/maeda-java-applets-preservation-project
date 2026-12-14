/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;

class moritree
extends tgo2custom {
    int cbw;
    int cbh;
    pxg px;
    threedbuf2 tm;
    float[] vbuf = new float[16];
    VirtualSphere vsph = new VirtualSphere();
    aim[][] am;
    aim[] labels;
    float[] txinf = new float[3];
    float[] txinftmp = new float[3];
    float[] txwp = new float[3];
    twrap tt;
    twrap tw = new twrap(this.txwp, false);
    aim morim;
    aim jm;
    float[] roll = new float[2];
    float[] rolltmp = new float[2];
    float[] lastrolltmp = new float[2];
    final int nms = 3;
    int[] rollbuf = new int[6];
    int mscc = 0;
    twrap tr = new twrap(this.roll);
    float[] lastms = new float[6];
    String[][] keys = new String[][]{{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "^"}, {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"}, {"a", "s", "d", "f", "g", "h", "j", "k", "l", ";", ":", "]"}, {"z", "x", "c", "v", "b", "n", "m", ",", ".", "/", "\\"}};
    Hashtable ht;
    String[] ky;
    aim[] im;
    double[] ths;
    float[][] vs;
    float[][] tmpvs;
    long[] kfree;
    float[][] tmpmx = new float[4][4];
    Hashtable kht = new Hashtable();
    Random ran = new Random();
    int[] text = new int[64];
    int textc = 0;
    int[] inds;
    Graphics myg;
    boolean initp = false;
    int lastmx;
    int lastmy;
    long lastnt;
    boolean lastmb = false;
    Point p = new Point();
    Point q = new Point();
    Point org = new Point();

    public void closing(float dt) {
        this.px.fade2black((int)(255.0f - dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }

    public moritree(pxg _px, Graphics gv, int _cbw, int _cbh) {
        int i;
        Vector<String> v1 = new Vector<String>();
        Vector<aim> v2 = new Vector<aim>();
        Vector<float[]> v3 = new Vector<float[]>();
        this.myg = gv;
        this.px = _px;
        this.cbw = _cbw;
        this.cbh = _cbh;
        this.labels = aimcluster.divvyy("ims/labels.gif", 6);
        this.tm = new threedbuf2(false);
        this.am = aimcluster.divvyxy("ims/kbd1b.gif", 12, 4);
        int k = 0;
        float spc = 1.5f;
        float ylev = (float)(-this.am[0][0].h * 2) * spc;
        float rad = 200.0f;
        this.ht = new Hashtable();
        int j = 0;
        while (j < this.keys.length) {
            rad = 200.0f * (float)Math.cos(6.30318 * (double)(((float)j - 1.5f) * 20.0f) / 360.0);
            i = 0;
            while (i < this.keys[j].length) {
                float[] f = new float[4];
                float xlev = (float)(i * this.am[0][0].w) * spc - (float)(this.keys[j].length * this.am[0][0].w) * spc / 2.0f;
                float zlev = (float)Math.sqrt(rad * rad - xlev * xlev);
                f[0] = xlev;
                f[1] = ylev;
                f[2] = i % 2 == 0 ? zlev : -zlev;
                f[3] = 0.0f;
                this.ht.put(this.keys[j][i], this.am[i][j]);
                v1.addElement(this.keys[j][i]);
                v2.addElement(this.am[i][j]);
                v3.addElement(f);
                this.kht.put(this.keys[j][i], new Integer(k++));
                ++i;
            }
            ylev += (float)this.am[0][0].h * spc;
            ++j;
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
        i = 0;
        while (i < v1.size()) {
            this.ky[i] = (String)v1.elementAt(i);
            this.im[i] = (aim)v2.elementAt(i);
            this.vs[i] = (float[])v3.elementAt(i);
            this.ths[i] = (double)this.ran.nextFloat() * 3.14 * 2.0;
            ++i;
        }
    }

    public void draw(Graphics g, int cbw, int cbh, int mx, int my, boolean mb, int mk, long nt) {
        Integer p;
        int j;
        int k;
        int i;
        long birthdt = nt - this.t;
        this.px.setgray(0);
        this.px.fillRect(0, 0, cbw, cbh);
        int cbx = cbw / 2;
        int cby = cbh / 2;
        if (!mb) {
            this.mscc = 0;
        }
        if (!this.initp) {
            this.lastmx = mx;
            this.lastmy = my;
            this.initp = true;
            this.lastnt = nt;
            this.txinf[0] = cbx;
            this.txinf[1] = cby;
            this.txinf[2] = cbx - 180;
            this.txwp[0] = 0.0f;
            this.txwp[1] = 0.0f;
        }
        if (mb) {
            if (this.mscc == 0) {
                i = 0;
                while (i < 6) {
                    this.rollbuf[i] = mx;
                    this.rollbuf[i + 1] = my;
                    i += 2;
                }
                ++this.mscc;
                this.lastrolltmp[1] = 0.0f;
                this.lastrolltmp[0] = 0.0f;
            } else {
                System.arraycopy(this.rollbuf, 2, this.rollbuf, 0, 4);
                this.rollbuf[4] = mx;
                this.rollbuf[5] = my;
            }
            this.rolltmp[1] = 0.0f;
            this.rolltmp[0] = 0.0f;
            i = 1;
            while (i < 3) {
                this.rolltmp[0] = this.rolltmp[0] + (float)(this.rollbuf[i * 2] - this.rollbuf[(i - 1) * 2]);
                this.rolltmp[1] = this.rolltmp[1] + (float)(this.rollbuf[i * 2 + 1] - this.rollbuf[(i - 1) * 2 + 1]);
                ++i;
            }
            this.org.y = 0;
            this.org.x = 0;
            this.p.x = (int)this.rolltmp[0];
            this.p.y = (int)this.rolltmp[1];
            this.q.y = 0;
            this.q.x = 0;
            this.vsph.vscalc(this.p, this.q, this.org, 100, this.tmpmx);
            k = 0;
            j = 0;
            while (j < 4) {
                i = 0;
                while (i < 4) {
                    this.vbuf[k] = this.tmpmx[i][j];
                    ++i;
                    ++k;
                }
                ++j;
            }
            this.tm.append3(this.vbuf);
            this.tr.purge();
            this.roll[1] = 0.0f;
            this.roll[0] = 0.0f;
        } else {
            this.tr.clock(nt);
            if (this.lastmb) {
                this.tr.add(new tpodblend(3000L, this.rolltmp, 2, true));
            } else if (!this.tr.emptyp) {
                this.org.y = 0;
                this.org.x = 0;
                this.p.x = (int)this.roll[0];
                this.p.y = (int)this.roll[1];
                this.q.y = 0;
                this.q.x = 0;
                this.vsph.vscalc(this.p, this.q, this.org, 100, this.tmpmx);
                k = 0;
                j = 0;
                while (j < 4) {
                    i = 0;
                    while (i < 4) {
                        this.vbuf[k] = this.tmpmx[i][j];
                        ++i;
                        ++k;
                    }
                    ++j;
                }
                this.tm.append3(this.vbuf);
            }
        }
        float rot = (float)(nt % 15000L * 255L) / 15000.0f;
        this.lastmx = mx;
        this.lastmy = my;
        rot = (float)(nt % 1500000L) * 255.0f / 1500000.0f;
        i = 0;
        while (i < this.ky.length) {
            float r = perlinnoise.noise((float)i * 255.0f / (float)(this.ky.length - 1), rot, 0.0f);
            float y = perlinnoise.noise((float)i * 255.0f / (float)(this.ky.length - 1), rot, 1.0f);
            r = (float)(cbw / 8) + (1.0f - (y + 1.0f) / 2.0f) * (float)cbw / 2.0f + (float)(cbw * 3 / 4) * r;
            y = (float)(cbh / 3) * y;
            double th = this.ths[i] + (double)(nt % 5000L) * 3.14 * 2.0 / 5000.0;
            double dth = (double)(nt - this.lastnt) * 0.5 / 30.0;
            int n = i;
            this.ths[n] = this.ths[n] + dth * (double)perlinnoise.noise((float)i * 255.0f / (float)(this.ky.length - 1), rot, 2.0f);
            th = this.ths[i];
            float x = (float)((double)r * Math.cos(th));
            float z = (float)((double)r * Math.sin(th));
            this.vs[i][0] = x;
            this.vs[i][1] = y;
            this.vs[i][2] = z;
            ++i;
        }
        this.tm.xformpts3(this.vs, this.tmpvs, this.inds);
        if (mk != 0 && (p = (Integer)this.kht.get(String.valueOf((char)mk))) != null) {
            int ind = p;
            this.kfree[ind] = System.currentTimeMillis();
            if (this.textc < this.text.length) {
                this.text[this.textc++] = ind;
            }
            i = 0;
            while (i < this.inds.length) {
                if (this.inds[i] == ind) break;
                ++i;
            }
        }
        this.px.setgray(255);
        float min = this.tmpvs[this.inds[0]][2];
        float rng = this.tmpvs[this.inds[this.ky.length - 1]][2] - min;
        boolean dx = false;
        boolean dy = false;
        if (birthdt < 2000L && birthdt < 0L) {
            birthdt = 0L;
        }
        i = 0;
        while (i < this.ky.length) {
            int ind = this.inds[i];
            float gv = (this.tmpvs[this.inds[i]][2] - min) / rng;
            long dt = nt - this.kfree[ind];
            if (birthdt < 2000L) {
                this.px.setgray(tg2.blend((int)(63.0f * gv), 0, (float)birthdt / 2000.0f));
            } else if (dt < 4000L) {
                if (dt < 1500L) {
                    this.px.setgray(255);
                } else {
                    this.px.setgray((int)(63.0f + (float)(192L * (2500L - (dt - 1500L))) * gv / 2500.0f));
                }
            } else {
                this.px.setgray((int)(63.0f * gv));
            }
            int kx = (int)(this.tmpvs[ind][0] + (float)cbx + 0.5f);
            int ky = (int)(this.tmpvs[ind][1] + (float)cby + 0.5f);
            this.im[ind].draw(this.px, kx, ky);
            if (dt < 4000L) {
                if (dt >= 1500L) {
                    this.px.setgray((int)(255L * (2500L - (dt -= 1500L)) / 2500L));
                }
                this.labels[0].draw(this.px, kx + 18, ky);
            }
            ++i;
        }
        if (birthdt < 2000L) {
            this.px.setgray(tg2.blend(255, 0, (float)birthdt / 2000.0f));
        } else {
            this.px.setgray(255);
        }
        this.morim.draw(this.px, cbw - 100, cbh - 40);
        this.jm.draw(this.px, cbw - 9, 5);
        this.lastnt = nt;
        this.lastmb = mb;
    }
}

