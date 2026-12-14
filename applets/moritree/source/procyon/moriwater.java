import java.util.StringTokenizer;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Hashtable;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class moriwater extends tgo2custom
{
    Vector v;
    int ylev;
    int tylev;
    long tylevt;
    long lastmb;
    Hashtable imght;
    pxg px;
    int dimx;
    int dimy;
    aim jm;
    aim mori;
    int[] sizetab;
    aim[] labels;
    Graphics myg;
    long fallt;
    static Color skyblue;
    int indc;
    int nextszsm;
    int nextszbig;
    int nextind;
    int nextszsmind;
    int nextszbigind;
    int[] sin200off;
    
    static {
        moriwater.skyblue = new Color(0, 96, 255);
    }
    
    public moriwater(final pxg _px, final Graphics gv, final int cbw, final int cbh) {
        this.v = new Vector();
        this.ylev = 0;
        this.tylev = 0;
        this.tylevt = 0L;
        this.imght = new Hashtable();
        this.dimx = 7;
        this.dimy = 6;
        this.fallt = 0L;
        this.indc = 0;
        this.nextind = 0;
        this.nextszsmind = 0;
        this.nextszbigind = 1;
        this.ylev = IdlePanel3.onepanel.cbh / 2;
        this.tylev = this.ylev;
        this.lastmb = 0L;
        this.px = _px;
        final int cby = cbh / 2;
        int nsteps = 0;
        int step = 0;
        this.myg = gv;
        this.mori = new aim("waterims/mori_w2.gif");
        this.labels = aimcluster.divvyy("waterims/labels.gif", this.dimy);
        String parmtag = "sizes";
        try {
            final String s2 = IdlePanel3.app.getParameter(parmtag);
            final StringTokenizer st = new StringTokenizer(s2, ",");
            final int n;
            this.sizetab = new int[n = st.countTokens()];
            for (int i = 0; i < n; ++i) {
                this.sizetab[i] = Integer.valueOf(st.nextToken());
            }
            nsteps = n;
        }
        catch (final Exception ex) {
            System.out.println("ERROR: ** could not parse " + parmtag);
        }
        gv.setColor(Color.white);
        gv.fillRect(0, 0, cbw, cbh);
        gv.setColor(Color.black);
        gv.drawLine(0, cby, cbw, cby);
        String s3 = "";
        parmtag = "copyright";
        try {
            s3 = IdlePanel3.app.getParameter(parmtag);
        }
        catch (final Exception ex2) {
            System.out.println("ERROR: ** could not parse " + parmtag);
        }
        gv.drawString(s3, cbw / 2 - gv.getFontMetrics().stringWidth(s3) / 2, cbh - 16);
        for (int i = 0; i < cbw; ++i) {
            final int gr = i * 255 / cbw;
            gv.setColor(new Color(gr, gr, gr));
            gv.drawLine(i, cby + 2, i, cby - 2);
        }
        this.jm = new aim("waterims/maedasm.gif");
        gv.setColor(Color.black);
        for (step = 0; step < nsteps; ++step) {
            this.imght.put(String.valueOf(this.sizetab[step]), aimcluster.divvyxy("waterims/im" + this.sizetab[step] + ".gif", this.dimx, this.dimy));
            gv.drawLine(0, cby + 2, step * cbw / nsteps, cby + 2);
            gv.drawLine(0, cby - 2, step * cbw / nsteps, cby - 2);
            gv.drawLine(step * cbw / nsteps, cby - 4, step * cbw / nsteps, cby + 4);
        }
    }
    
    public void closing(final float dt) {
        this.px.fade2white((int)(dt * 255.0f));
        this.px.draw(this.myg, 0, 0);
    }
    
    public void draw(final Graphics g2, final int cbw, final int cbh, final int mx, final int my, final boolean mb, final int mk, final long nt) {
        int y = 0;
        final int cbx = cbw / 2;
        final int cby = cbh / 2;
        final float ntseed = nt % 255000L / 1000.0f;
        if (this.sin200off == null) {
            this.sin200off = new int[200];
            for (int j = 0; j < 200; ++j) {
                this.sin200off[j] = (int)(6.0 * Math.sin(3.141592653589793 * j / 200.0));
            }
        }
        this.nextszsm = this.sizetab[this.nextszsmind];
        this.nextszbig = this.sizetab[this.nextszbigind];
        this.px.setgray(255);
        this.px.fillRect(0, 0, cbw, cbh);
        if (mb && nt - this.lastmb > 200L && my < this.ylev + this.nextszsm) {
            final int szsm = this.nextszsm;
            final int ind = this.nextind;
            final int szbig = this.nextszbig;
            boolean donep = false;
            for (int i = 0; i < this.sizetab.length - 1; ++i) {
                if (fparkpanel.myr(100) < 40) {
                    this.nextszsmind = i;
                    this.nextszbigind = i + 1;
                    donep = true;
                    break;
                }
            }
            if (!donep) {
                this.nextszsmind = 0;
                this.nextszbigind = this.sizetab.length - 1;
            }
            this.indc += fparkpanel.myr(this.dimx) + fparkpanel.myr(this.dimx);
            this.nextind = this.indc % (this.dimx * this.dimy);
            final aim imsm = ((aim[][])this.imght.get(String.valueOf(szsm)))[ind % this.dimx][ind / this.dimx];
            final aim imbg = ((aim[][])this.imght.get(String.valueOf(szbig)))[ind % this.dimx][ind / this.dimx];
            final droplet d;
            this.v.addElement(d = new droplet(mx - szsm / 2 - 4, my - szsm / 2 - 4, nt, imsm, imbg, szsm));
            this.lastmb = nt;
            this.tylev += d.size * d.size / 100;
            if (my > this.ylev + d.wb) {
                d.fallspeed = 1 + fparkpanel.myr(3);
                d.phase = 2;
            }
            else if (my < this.ylev - d.ws) {
                d.phase = 0;
            }
            else {
                d.floatt = nt;
                d.y = my;
                d.phase = 1;
            }
        }
        y = (int)(16.0f * perlinnoise.noise(ntseed, 0.0f) + 0.5);
        final int x3;
        final int x2 = x3 = 0;
        int n = this.v.size();
        if (nt - this.tylevt > 100L && this.tylev != this.ylev) {
            if (this.ylev < this.tylev) {
                this.ylev += 2;
            }
            else {
                this.ylev -= 2;
            }
            this.tylevt = nt;
        }
        y += this.ylev;
        final long dt = nt - super.t;
        if (dt < 2000L) {
            this.px.setgray(tg2.blend(100, 255, dt / 2000.0f));
            this.px.fillRect(0, 0, cbw, y);
            this.px.setgray(tg2.blend(0, 255, dt / 2000.0f));
            this.mori.draw(this.px, cbw - this.mori.w - 4, cbh - this.mori.h - 4);
        }
        else {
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
            for (int k = 0; k < n; ++k) {
                final droplet d2 = this.v.elementAt(k);
                if (d2.phase == 0) {
                    final droplet droplet = d2;
                    droplet.y += d2.ws + d2.uc;
                    final droplet droplet2 = d2;
                    ++droplet2.uc;
                    if (d2.y > y && d2.y < y + d2.fwb) {
                        d2.floatt = nt;
                        d2.y = y;
                        d2.phase = 1;
                        for (int j = 0; j < n; ++j) {
                            final droplet d3 = this.v.elementAt(k);
                            if (j != k && Math.abs(d3.x - d2.x) < 8) {
                                final droplet droplet3 = d3;
                                droplet3.x += fparkpanel.mynpr(8);
                            }
                        }
                    }
                }
                else if (d2.phase == 2) {
                    final droplet droplet4 = d2;
                    droplet4.y += d2.wb / 2 + d2.fallspeed;
                }
                if (d2.phase == 1 && nt - d2.floatt > 3000 + fparkpanel.myr(5000)) {
                    d2.fallspeed = 1 + fparkpanel.myr(d2.wb / 2);
                    d2.phase = 2;
                }
            }
            this.fallt = nt;
        }
        for (int k = 0; k < this.v.size(); ++k) {
            final droplet d2 = this.v.elementAt(k);
            if (d2.y - d2.wb > cbh) {
                this.v.removeElementAt(k);
                --k;
                this.tylev -= d2.size * d2.size / 100;
            }
        }
        n = this.v.size();
        this.px.setgray(255);
        for (int k = 0; k < n; ++k) {
            final droplet d2 = this.v.elementAt(k);
            final int y2 = 0;
            if (d2.phase == 1) {
                d2.y = y - (int)(d2.ws * perlinnoise.noise(ntseed, (float)k) + 0.5);
            }
            final int ydraw = d2.y - d2.ws;
            if (ydraw - d2.fws < y) {
                final long dt2 = nt - d2.floatt;
                final int myx = -d2.ws + x3 + d2.x;
                int dy = 0;
                if (dt2 < 200L) {
                    dy = this.sin200off[(int)dt2];
                }
                d2.imsml.draw(this.px, myx, ydraw + dy);
            }
        }
        this.px.setClip(0, y, cbw, cbh - y);
        this.px.setgray(0);
        for (int k = 0; k < n; ++k) {
            final droplet d2 = this.v.elementAt(k);
            final int y3 = 0;
            if (d2.phase == 1) {
                d2.y = y - (int)(d2.wb * perlinnoise.noise(ntseed, (float)k) + 0.5);
            }
            final int ydraw = d2.y - d2.wb;
            if (ydraw > y - d2.fwb) {
                final long dt2 = nt - d2.floatt;
                int dy2 = 0;
                if (dt2 < 200L) {
                    dy2 = this.sin200off[(int)dt2];
                }
                d2.imbig.draw(this.px, -d2.wb + x2 + d2.x + (int)(d2.wb * perlinnoise.noise((float)k, ntseed) + 0.5), ydraw + dy2);
            }
        }
        this.px.setClip(0, 0, cbw, cbh);
        if (my < this.ylev + this.nextszsm) {
            final aim imsm2 = ((aim[][])this.imght.get(String.valueOf(this.nextszsm)))[this.nextind % this.dimx][this.nextind / this.dimx];
            if (nt % 400L > 250L) {
                this.px.setgray(192);
            }
            else {
                this.px.setgray(255);
            }
            imsm2.draw(this.px, mx - this.nextszsm, my - this.nextszsm);
            this.px.setgray(255);
            this.labels[this.nextind / this.dimx].draw(this.px, mx + 4, my - this.labels[this.nextind / this.dimx].h - 2);
        }
        this.px.setgray(32);
        this.px.drawRect(0, 0, cbw, cbh);
    }
}
