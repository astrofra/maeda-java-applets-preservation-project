/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;

public class moriwater
extends tgo2custom {
    Vector v = new Vector();
    int ylev = 0;
    int tylev = 0;
    long tylevt = 0L;
    long lastmb;
    Hashtable imght = new Hashtable();
    pxg px;
    int dimx = 7;
    int dimy = 6;
    aim jm;
    aim mori;
    int[] sizetab;
    aim[] labels;
    Graphics myg;
    long fallt = 0L;
    static Color skyblue = new Color(0, 96, 255);
    int indc = 0;
    int nextszsm;
    int nextszbig;
    int nextind = 0;
    int nextszsmind = 0;
    int nextszbigind = 1;
    int[] sin200off;

    public moriwater(pxg _px, Graphics gv, int cbw, int cbh) {
        int i;
        this.tylev = this.ylev = IdlePanel3.onepanel.cbh / 2;
        this.lastmb = 0L;
        this.px = _px;
        int cby = cbh / 2;
        int nsteps = 0;
        int step = 0;
        this.myg = gv;
        this.mori = new aim("waterims/mori_w2.gif");
        this.labels = aimcluster.divvyy("waterims/labels.gif", this.dimy);
        String parmtag = "sizes";
        try {
            String s2 = IdlePanel3.app.getParameter(parmtag);
            StringTokenizer st = new StringTokenizer(s2, ",");
            int n = st.countTokens();
            this.sizetab = new int[n];
            i = 0;
            while (i < n) {
                this.sizetab[i] = Integer.valueOf(st.nextToken());
                ++i;
            }
            nsteps = n;
        }
        catch (Exception exception) {
            System.out.println("ERROR: ** could not parse " + parmtag);
        }
        gv.setColor(Color.white);
        gv.fillRect(0, 0, cbw, cbh);
        gv.setColor(Color.black);
        gv.drawLine(0, cby, cbw, cby);
        String s = "";
        parmtag = "copyright";
        try {
            s = IdlePanel3.app.getParameter(parmtag);
        }
        catch (Exception exception) {
            System.out.println("ERROR: ** could not parse " + parmtag);
        }
        gv.drawString(s, cbw / 2 - gv.getFontMetrics().stringWidth(s) / 2, cbh - 16);
        i = 0;
        while (i < cbw) {
            int gr = i * 255 / cbw;
            gv.setColor(new Color(gr, gr, gr));
            gv.drawLine(i, cby + 2, i, cby - 2);
            ++i;
        }
        this.jm = new aim("waterims/maedasm.gif");
        gv.setColor(Color.black);
        step = 0;
        while (step < nsteps) {
            this.imght.put(String.valueOf(this.sizetab[step]), aimcluster.divvyxy("waterims/im" + this.sizetab[step] + ".gif", this.dimx, this.dimy));
            gv.drawLine(0, cby + 2, step * cbw / nsteps, cby + 2);
            gv.drawLine(0, cby - 2, step * cbw / nsteps, cby - 2);
            gv.drawLine(step * cbw / nsteps, cby - 4, step * cbw / nsteps, cby + 4);
            ++step;
        }
    }

    public void closing(float dt) {
        this.px.fade2white((int)(dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }

    public void draw(Graphics g2, int cbw, int cbh, int mx, int my, boolean mb, int mk, long nt) {
        int ydraw;
        droplet d;
        int j;
        int y = 0;
        int cbx = cbw / 2;
        int cby = cbh / 2;
        float ntseed = (float)(nt % 255000L) / 1000.0f;
        if (this.sin200off == null) {
            this.sin200off = new int[200];
            j = 0;
            while (j < 200) {
                this.sin200off[j] = (int)(6.0 * Math.sin(Math.PI * (double)j / 200.0));
                ++j;
            }
        }
        this.nextszsm = this.sizetab[this.nextszsmind];
        this.nextszbig = this.sizetab[this.nextszbigind];
        this.px.setgray(255);
        this.px.fillRect(0, 0, cbw, cbh);
        if (mb && nt - this.lastmb > 200L && my < this.ylev + this.nextszsm) {
            int szsm = this.nextszsm;
            int ind = this.nextind;
            int szbig = this.nextszbig;
            boolean donep = false;
            int i = 0;
            while (i < this.sizetab.length - 1) {
                if (fparkpanel.myr(100) < 40) {
                    this.nextszsmind = i;
                    this.nextszbigind = i + 1;
                    donep = true;
                    break;
                }
                ++i;
            }
            if (!donep) {
                this.nextszsmind = 0;
                this.nextszbigind = this.sizetab.length - 1;
            }
            this.indc += fparkpanel.myr(this.dimx) + fparkpanel.myr(this.dimx);
            this.nextind = this.indc % (this.dimx * this.dimy);
            aim imsm = ((aim[][])this.imght.get(String.valueOf(szsm)))[ind % this.dimx][ind / this.dimx];
            aim imbg = ((aim[][])this.imght.get(String.valueOf(szbig)))[ind % this.dimx][ind / this.dimx];
            droplet d2 = new droplet(mx - szsm / 2 - 4, my - szsm / 2 - 4, nt, imsm, imbg, szsm);
            this.v.addElement(d2);
            this.lastmb = nt;
            this.tylev += d2.size * d2.size / 100;
            if (my > this.ylev + d2.wb) {
                d2.fallspeed = 1 + fparkpanel.myr(3);
                d2.phase = 2;
            } else if (my < this.ylev - d2.ws) {
                d2.phase = 0;
            } else {
                d2.floatt = nt;
                d2.y = my;
                d2.phase = 1;
            }
        }
        y = (int)((double)(16.0f * perlinnoise.noise(ntseed, 0.0f)) + 0.5);
        int x2 = 0;
        int x1 = 0;
        int n = this.v.size();
        if (nt - this.tylevt > 100L && this.tylev != this.ylev) {
            this.ylev = this.ylev < this.tylev ? (this.ylev += 2) : (this.ylev -= 2);
            this.tylevt = nt;
        }
        y = this.ylev + y;
        long dt = nt - this.t;
        if (dt < 2000L) {
            this.px.setgray(tg2.blend(100, 255, (float)dt / 2000.0f));
            this.px.fillRect(0, 0, cbw, y);
            this.px.setgray(tg2.blend(0, 255, (float)dt / 2000.0f));
            this.mori.draw(this.px, cbw - this.mori.w - 4, cbh - this.mori.h - 4);
        } else {
            this.px.setgray(100);
            this.px.fillRect(0, 0, cbw, y);
            this.px.setgray(0);
            this.mori.draw(this.px, cbw - this.mori.w - 4, cbh - this.mori.h - 4);
        }
        this.px.setgray(255);
        this.jm.draw(this.px, cbw - 9, 5);
        this.px.setClip(0, 0, cbw, y);
        this.px.setgray(0);
        if (nt - this.fallt > 40L) {
            int i = 0;
            while (i < n) {
                d = (droplet)this.v.elementAt(i);
                if (d.phase == 0) {
                    d.y += d.ws + d.uc;
                    ++d.uc;
                    if (d.y > y && d.y < y + d.fwb) {
                        d.floatt = nt;
                        d.y = y;
                        d.phase = 1;
                        j = 0;
                        while (j < n) {
                            droplet d2 = (droplet)this.v.elementAt(i);
                            if (j != i && Math.abs(d2.x - d.x) < 8) {
                                d2.x += fparkpanel.mynpr(8);
                            }
                            ++j;
                        }
                    }
                } else if (d.phase == 2) {
                    d.y += d.wb / 2 + d.fallspeed;
                }
                if (d.phase == 1 && nt - d.floatt > (long)(3000 + fparkpanel.myr(5000))) {
                    d.fallspeed = 1 + fparkpanel.myr(d.wb / 2);
                    d.phase = 2;
                }
                ++i;
            }
            this.fallt = nt;
        }
        int i = 0;
        while (i < this.v.size()) {
            d = (droplet)this.v.elementAt(i);
            if (d.y - d.wb > cbh) {
                this.v.removeElementAt(i);
                --i;
                this.tylev -= d.size * d.size / 100;
            }
            ++i;
        }
        n = this.v.size();
        this.px.setgray(255);
        i = 0;
        while (i < n) {
            d = (droplet)this.v.elementAt(i);
            boolean y2 = false;
            if (d.phase == 1) {
                d.y = y - (int)((double)((float)d.ws * perlinnoise.noise(ntseed, i)) + 0.5);
            }
            if ((ydraw = d.y - d.ws) - d.fws < y) {
                long dt2 = nt - d.floatt;
                int myx = -d.ws + x1 + d.x;
                int dy = 0;
                if (dt2 < 200L) {
                    dy = this.sin200off[(int)dt2];
                }
                d.imsml.draw(this.px, myx, ydraw + dy);
            }
            ++i;
        }
        this.px.setClip(0, y, cbw, cbh - y);
        this.px.setgray(0);
        i = 0;
        while (i < n) {
            d = (droplet)this.v.elementAt(i);
            boolean y3 = false;
            if (d.phase == 1) {
                d.y = y - (int)((double)((float)d.wb * perlinnoise.noise(ntseed, i)) + 0.5);
            }
            if ((ydraw = d.y - d.wb) > y - d.fwb) {
                long dt2 = nt - d.floatt;
                int dy = 0;
                if (dt2 < 200L) {
                    dy = this.sin200off[(int)dt2];
                }
                d.imbig.draw(this.px, -d.wb + x2 + d.x + (int)((double)((float)d.wb * perlinnoise.noise(i, ntseed)) + 0.5), ydraw + dy);
            }
            ++i;
        }
        this.px.setClip(0, 0, cbw, cbh);
        if (my < this.ylev + this.nextszsm) {
            aim imsm = ((aim[][])this.imght.get(String.valueOf(this.nextszsm)))[this.nextind % this.dimx][this.nextind / this.dimx];
            if (nt % 400L > 250L) {
                this.px.setgray(192);
            } else {
                this.px.setgray(255);
            }
            imsm.draw(this.px, mx - this.nextszsm, my - this.nextszsm);
            this.px.setgray(255);
            this.labels[this.nextind / this.dimx].draw(this.px, mx + 4, my - this.labels[this.nextind / this.dimx].h - 2);
        }
        this.px.setgray(32);
        this.px.drawRect(0, 0, cbw, cbh);
    }
}

