// Desktop adaptation of John Maeda’s archived hanabi.class; see documentation/analysis.md.
/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

class hanabi {
    float[] ctab;
    float[] stab;
    Rectangle bds;
    long birtht;
    String str;
    int cx;
    int cy;
    int hcrit;
    Random ran = new Random();
    Rectangle sensr;
    long totaldur;
    long actual_totaldur;
    Font[] fs;
    float[] cs;
    float[] ss;
    int def;
    int[] lens;
    int[] fh;
    cal3panel cp;
    int type;
    Color col1;
    Color col2;
    int maxf;
    int[] shis;
    long birthtrc = -1L;
    long[] phtlen;
    long[] pht;
    long[] phdt;
    int curph;
    int[] nphases = new int[]{2, 5, 1, 2, 1, 2, 1, 1, 1};
    float vx;
    float vy;
    int[] parx;
    float[] pary;
    Color[] flamec = new Color[10];
    int flamen;
    public long flamet = -1L;
    public boolean ignitep = false;
    public float radiussc = 1.0f;
    long recoverydur = 600L;
    int cury;

    public void inittype(int t) {
        int nph = 0;
        this.type = t;
        this.phtlen = null;
        this.phdt = null;
        this.pht = null;
        nph = t < 0 || t >= this.nphases.length ? 1 : this.nphases[t];
        this.pht = new long[nph];
        this.phdt = new long[nph];
        this.phtlen = new long[nph];
        int i = 0;
        switch (this.type) {
            case 0: {
                this.phtlen[i++] = 3000L;
                this.phtlen[i++] = 3000L;
                break;
            }
            case 1: {
                this.phtlen[i++] = 2000L;
                this.phtlen[i++] = 800L;
                break;
            }
            case 2: {
                this.phtlen[i] = 1500L;
                break;
            }
            case 3: {
                this.phtlen[i++] = 2000L;
                this.phtlen[i++] = 1000L;
                break;
            }
            case 4: {
                this.phtlen[i++] = 3000L;
                break;
            }
            case 5: {
                this.phtlen[i++] = 2000L;
                this.phtlen[i++] = 2000L;
                break;
            }
            case 6: {
                this.phtlen[i++] = 3000L;
                break;
            }
            default: {
                this.phtlen[0] = 3000L;
            }
        }
        this.totaldur = 0L;
        i = 0;
        while (i < this.pht.length) {
            this.pht[i] = this.totaldur;
            this.totaldur += this.phtlen[i];
            ++i;
        }
    }

    public void flicker(Graphics g) {
        g.setColor(this.flamec[this.flamen]);
        ++this.flamen;
        if (this.flamen >= this.flamec.length) {
            this.flamen = 0;
        }
    }

    public void buildflametable() {
        int i = 0;
        while (i < this.flamec.length) {
            this.flamec[i] = this.blend(Color.yellow, Color.red, 0.9f - this.ran.nextFloat() / 3.0f);
            ++i;
        }
    }

    public hanabi(cal3panel p, String s, int sx, int sy, Rectangle r, Graphics g, int tp) {
        this.type = tp;
        this.cp = p;
        this.shis = this.cp.shisp;
        this.ctab = p.ctab;
        this.stab = p.stab;
        this.birtht = -1L;
        this.str = s;
        this.cx = sx;
        this.cy = sy;
        this.bds = r;
        this.ran = p.ran;
        this.sensr = new Rectangle(sx - 16, sy - 16, 32, 32);
        this.fs = p.fs;
        this.fh = p.fh;
        this.maxf = this.fs.length - 1;
        this.ss = p.ss;
        this.cs = p.cs;
        this.def = this.fs.length - 1;
        this.lens = new int[this.fs.length];
        int i = 0;
        while (i < this.fs.length) {
            g.setFont(this.fs[i]);
            this.lens[i] = (int)((float)g.getFontMetrics().stringWidth(this.str) / 2.0f + 0.5f);
            ++i;
        }
        this.inittype(this.type);
        this.buildflametable();
    }

    public boolean near(int x, int y) {
        return this.sensr.contains(x, y);
    }

    public void unfire(long nt) {
        this.flamet = -1L;
    }

    public void phtcheck(long nt) {
        int i = 0;
        while (i < this.pht.length) {
            long t = nt - this.birtht;
            if (t >= this.pht[i] && t < this.phtlen[i] + this.pht[i]) {
                this.curph = i;
                this.phdt[i] = t - this.pht[i];
            }
            ++i;
        }
    }

    public void ignite(long nt) {
        this.birtht = nt;
        this.hcrit = (int)((float)this.bds.height * this.ran.nextFloat() / 4.0f + (float)(this.bds.height / 2));
        this.birthtrc = -1L;
        this.flamet = -1L;
        this.ignitep = false;
        this.actual_totaldur = this.totaldur;
        int i = 0;
        while (i < this.pht.length) {
            this.phdt[i] = -1L;
            ++i;
        }
        this.curph = -1;
        this.vy = this.cy;
        this.vx = (float)(this.bds.width / 2) - (float)this.bds.width * this.ran.nextFloat();
        int nparas = 15;
        this.parx = null;
        this.pary = null;
        this.parx = new int[nparas];
        this.pary = new float[nparas];
        int i2 = 0;
        while (i2 < nparas) {
            this.parx[i2] = 128 - this.cp.iran(256);
            this.pary[i2] = this.ran.nextFloat() * 0.25f + 1.0f;
            ++i2;
        }
        this.radiussc = this.ran.nextFloat() * 0.5f + 0.8f;
        this.col1 = Color.red;
        this.col2 = Color.green;
        switch (this.type) {
            case 0: {
                float hue = this.ran.nextFloat();
                this.col1 = new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f));
                hue += 0.1f;
                if (hue >= 1.0f) {
                    hue -= 1.0f;
                }
                this.col2 = new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f));
                return;
            }
            case 1: {
                this.col1 = Color.white;
                return;
            }
            case 3: {
                int a = this.ran.nextInt();
                this.col1 = new Color(a);
                this.col2 = new Color(~a);
                return;
            }
            case 4: {
                float hue = this.ran.nextFloat();
                this.col1 = new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f));
                this.col2 = this.blend(this.col1, Color.white, 0.25f);
                return;
            }
            case 5: {
                float hue = this.ran.nextFloat();
                this.col1 = new Color(Color.HSBtoRGB(hue, 1.0f, 1.0f));
                this.col2 = new Color(Color.HSBtoRGB(hue, 0.25f, 1.0f));
                return;
            }
        }
    }

    public void fire(long nt, boolean overridep) {
        if (this.birtht > 0L || this.birthtrc > 0L) {
            return;
        }
        if (this.birtht < 0L) {
            if (this.flamet < 0L) {
                this.flamet = nt;
                return;
            }
            if (nt - this.flamet < 500L && !overridep) {
                return;
            }
            this.ignitep = true;
        }
    }

    public void drawwaitingstate(Graphics g, long nt) {
        g.setFont(this.fs[this.def]);
        g.setColor(Color.white);
        if (this.flamet > 0L) {
            this.flicker(g);
        }
        g.drawString(this.str, this.cx - this.lens[this.def], this.cy + this.fh[this.def]);
    }

    public void drawrecoverystate(Graphics g, long nt) {
        if (nt - this.birthtrc > this.recoverydur) {
            this.birthtrc = -1L;
            return;
        }
        int v = (int)(255L - (nt - this.birthtrc) * 255L / this.recoverydur);
        long dt = nt - this.birthtrc;
        dt = dt * 255L / this.recoverydur;
        if ((v = 255 - v) > 255) {
            v = 255;
        }
        if (v < 0) {
            v = 0;
        }
        try {
            g.setColor(new Color(v, v, v));
            g.setFont(this.fs[this.def]);
            g.drawString(this.str, this.cx - this.lens[this.def], this.cy + this.fh[this.def]);
            return;
        }
        catch (Exception exception) {
            System.out.println("recovery error: " + v);
            return;
        }
    }

    public void drawrise(Graphics g, long nt, long len) {
        int ny;
        int nx = this.cx;
        this.cury = ny = this.cy - (int)((float)this.hcrit * this.ctab[(int)((nt - this.birtht) % len / (len / 100L)) % 100]);
        int fnum = this.def;
        g.setFont(this.fs[fnum]);
        g.drawString(this.str, nx - this.lens[fnum], ny + this.fh[fnum]);
    }

    public void draw5(Graphics g, long nt) {
        if (this.curph == 0) {
            int ny;
            g.setColor(this.blend(Color.green, Color.blue, this.ran.nextFloat()));
            long len = this.phtlen[0];
            int nx = this.cx;
            this.cury = ny = this.cy - (int)((float)this.hcrit * this.ctab[(int)(this.phdt[0] % len / (len / 100L))]);
            int fnum = this.def;
            g.setFont(this.fs[fnum]);
            g.drawString(this.str, nx - this.lens[fnum] + (int)(this.phdt[0] % 200L * 16L / 200L) * (this.phdt[0] / 200L % 2L == 0L ? -1 : 1), ny + this.fh[fnum]);
            return;
        }
        int ind = (int)(this.phdt[1] * 100L / this.phtlen[1]);
        float totalrad = this.ctab[ind] * 100.0f * this.radiussc;
        boolean dontdrawp = true;
        int dang = (int)(90L * this.phdt[1] / this.phtlen[1]);
        int nsteps = 10;
        int fnum = 2;
        g.setFont(this.fs[2]);
        int i = 0;
        while (i < nsteps) {
            int j = 1;
            while (j < 5) {
                float rad = (float)j * totalrad / 4.0f;
                dontdrawp = true;
                int ang = i * 90 / nsteps + dang * j;
                int x = this.cx - this.lens[fnum] + (int)(rad * this.cs[ang %= 90]);
                int y = this.cury + (int)(rad * this.ss[ang]);
                if (this.phdt[1] > this.phtlen[1] - 500L) {
                    boolean bl = dontdrawp = this.cp.iran(100) > 50;
                }
                if (dontdrawp) {
                    if (i % 2 == 0) {
                        g.setFont(this.fs[this.def]);
                        g.setColor(this.col1);
                    } else {
                        g.setColor(this.col2);
                        g.setFont(this.fs[0]);
                    }
                    g.drawString(this.str, x, y);
                }
                ++j;
            }
            ++i;
        }
    }

    // Procyon reconstruction, verified against original draw6 bytecode.
    public void draw6(final Graphics g, final long nt) {
        if (this.cp.flip()) {
            g.setColor(Color.gray);
        }
        else {
            g.setColor(Color.darkGray);
        }
        this.drawrise(g, nt, this.phtlen[0]);
        final int fnum = 1;
        if (this.curph == 0) {
            final int val = (int)(this.phdt[0] * 720L / this.phtlen[0]);
            final float fval = this.phdt[0] / (float)this.phtlen[0];
            final float radx = 100.0f * this.radiussc;
            final float rady = 20.0f * this.radiussc;
            g.setFont(this.fs[fnum]);
            for (int i = 0; i < 3; ++i) {
                if (this.phdt[0] > this.phtlen[0] - 500L) {
                    final float gval = -(float)(this.phdt[0] - this.phtlen[0]) / 500.0f;
                    switch (i) {
                        case 0: {
                            g.setColor(this.blend(Color.red, Color.black, gval));
                            break;
                        }
                        case 1: {
                            g.setColor(this.blend(Color.yellow, Color.black, gval));
                            break;
                        }
                        case 2: {
                            g.setColor(this.blend(Color.blue, Color.black, gval));
                            break;
                        }
                    }
                }
                else {
                    switch (i) {
                        case 0: {
                            g.setColor(Color.red);
                            break;
                        }
                        case 1: {
                            g.setColor(Color.yellow);
                            break;
                        }
                        case 2: {
                            g.setColor(Color.blue);
                            break;
                        }
                    }
                }
                g.drawString(this.str, this.cx - this.lens[fnum] + (int)(radx * fval * this.ss[(val + i * 90 / 3) % 90]), this.cury + (int)(rady * fval * this.cs[(val + i * 90 / 3) % 90]));
            }
        }
    }

    public void draw2(Graphics g, long nt) {
        long len = this.totaldur;
        int nx = this.cx;
        int val = (int)((nt - this.birtht) % len / (len / 100L) / 2L);
        int myy = (int)(this.vy * this.ctab[val] * 1.5f);
        int myx = this.cx + (int)(this.vx * this.ctab[val]);
        g.setColor(new Color(Color.HSBtoRGB((float)(this.phdt[0] % 500L) / 500.0f, 1.0f, 1.0f)));
        g.setFont(this.fs[this.def]);
        g.drawString(this.str, myx - this.lens[this.def], this.cy - myy);
    }

    public void draw4(Graphics g, long nt) {
        long len = this.totaldur;
        boolean dontdrawp = false;
        int i = 0;
        while (i < this.parx.length) {
            int val = (int)((nt - this.birtht) % len / (len / 200L));
            if (val >= 100) {
                val = 200 - val;
            }
            int x = this.cx + (int)((long)this.parx[i] * ((nt - this.birtht) % len) / len);
            int y = this.cy - (int)(this.pary[i] * (float)this.hcrit * this.stab[val]);
            if (this.phdt[0] < this.phtlen[0] - 500L) {
                boolean bl = dontdrawp = this.cp.iran(100) > 50;
            }
            if (dontdrawp) {
                g.setColor(this.blend(this.col1, this.col2, this.ran.nextFloat()));
                int fnum = this.cp.iran(this.def);
                g.setFont(this.fs[fnum]);
                g.drawString(this.str, x - this.lens[fnum], y);
            }
            ++i;
        }
    }

    public void draw3(Graphics g, long nt) {
        if (this.curph == 0) {
            g.setColor(this.blend(this.col1, this.col2, (float)(this.phdt[0] % 200L) / 200.0f));
            this.drawrise(g, nt, this.totaldur);
        }
        float dim = 10.0f * this.radiussc;
        if (this.curph == 1) {
            dim = (float)this.phdt[this.curph] * dim / (float)this.phtlen[this.curph];
            g.setFont(this.fs[0]);
            g.setColor(this.blend(this.col1, this.col2, this.ran.nextFloat()));
            int i = 0;
            while (i < this.shis.length) {
                int x = (int)((float)this.shis[i] * dim + 0.5f) + this.cp.iran(3);
                int y = (int)((float)this.shis[i + 1] * dim + 0.5f) + this.cp.iran(3);
                g.drawString(this.str, this.cx - x, this.cury - y);
                i += 2;
            }
        }
    }

    public void draw1(Graphics g, long nt) {
        long len = this.totaldur;
        int nsteps = 5;
        int hsteps = 3;
        int fnum = this.def - 1;
        nsteps = (int)((float)nsteps * this.radiussc);
        hsteps = (int)((float)hsteps * this.radiussc);
        if (this.curph == 1) {
            g.setColor(this.blend(this.col1, Color.black, 1.0f - (float)this.phdt[1] / (float)this.phtlen[1]));
        } else {
            g.setColor(this.col1);
        }
        this.drawrise(g, nt, len);
        int myy = this.cy - this.cury;
        int j = 0;
        while (j < nsteps) {
            int y = (j + 1) * (this.hcrit - 100) / nsteps + 100;
            if (myy > y) {
                if (this.curph == 1) {
                    g.setFont(this.fs[fnum]);
                    long cfr_ignored_0 = this.phdt[1] * 360L / this.phtlen[1];
                    float fval = (float)this.phdt[1] / (float)this.phtlen[1];
                    int ddy = (int)(fval * 4.0f);
                    g.setColor(this.blend(this.col1, Color.black, 1.0f - fval));
                    int totalrad = (int)(this.phdt[1] * (long)this.bds.width / 6L / this.phtlen[1]);
                    int k = -hsteps;
                    while (k < hsteps + 1) {
                        g.drawString(this.str, this.cx - this.lens[fnum] + k * totalrad, this.cy - y - (int)((float)(myy - y) * 0.05f) + this.fh[fnum] + ddy);
                        ++k;
                    }
                } else {
                    g.setColor(Color.white);
                    g.setFont(this.fs[this.def - 1]);
                    g.drawString(this.str, this.cx - this.lens[this.def - 1], this.cy - y - (int)((float)(myy - y) * 0.05f) + this.fh[this.def - 1] / 2);
                }
            }
            ++j;
        }
    }

    public Color blend(Color c, Color c2, float per) {
        int bn;
        int gn;
        float r = c.getRed();
        float g = c.getGreen();
        float b = c.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        if ((gn = (int)(g * per + (1.0f - per) * g2)) < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        if ((bn = (int)(b * per + (1.0f - per) * b2)) < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }

    public void draw0(Graphics g, long nt) {
        int i;
        float rad;
        long riset = this.phtlen[0];
        if (nt - this.birtht < riset) {
            this.drawrise(g, nt, riset + 200L);
            return;
        }
        int fnum = 0;
        float radtot = (int)(this.phdt[1] * 100L / this.phtlen[1]);
        radtot = 150.0f * this.radiussc * this.ctab[(int)radtot % 100];
        fnum = 0;
        g.setFont(this.fs[fnum]);
        int ang = 0;
        int strips = 20;
        g.setColor(this.col1);
        ang = 0;
        strips = 15;
        int j = 1;
        while (j < 4) {
            rad = (int)((0.5f + (float)j / 3.0f * 0.5f) * radtot);
            i = 0;
            while (i < strips) {
                ang %= 90;
                if (this.phdt[1] > this.phtlen[1] - 600L) {
                    g.setColor(this.blend(this.col1, Color.black, (1.0f - ((float)this.phdt[1] - (float)(this.phtlen[1] - 600L)) / 300.0f) * this.ran.nextFloat() * 0.5f + 0.5f));
                }
                g.drawString(this.str, this.cx - this.lens[fnum] - (int)(rad * this.cs[ang]) + this.cp.iran2(0), this.cury - (int)(rad * this.ss[ang]) + this.cp.iran2(0));
                ++i;
                ang += 90 / strips;
            }
            ++j;
        }
        g.setColor(Color.red);
        ang = 3;
        strips = 10;
        j = 1;
        while (j < 4) {
            rad = (float)j * radtot / 4.0f;
            i = 0;
            while (i < strips) {
                ang %= 90;
                if (this.phdt[1] > this.phtlen[1] - 500L) {
                    g.setColor(this.blend(this.col2, Color.black, (1.0f - ((float)this.phdt[1] - (float)(this.phtlen[1] - 500L)) / 300.0f) * this.ran.nextFloat() * 0.5f + 0.5f));
                }
                g.drawString(this.str, this.cx - this.lens[fnum] - (int)(rad * this.cs[ang]) + this.cp.iran2(8), this.cury - (int)(rad * this.ss[ang]) + this.cp.iran2(8));
                ++i;
                ang += 90 / strips;
            }
            ++j;
        }
    }

    public void sp(String s) {
        System.out.println(s);
    }

    public void drawsensr(Graphics g) {
        g.drawRect(this.sensr.x, this.sensr.y, this.sensr.width, this.sensr.height);
    }

    public void mutate() {
        this.inittype(this.cp.iran(6));
    }

    public void draw(Graphics g, long nt) {
        this.cp.iran(0);
        if (this.ignitep) {
            this.ignite(nt);
        }
        g.setFont(this.fs[this.def - 2]);
        if (this.birthtrc > 0L) {
            this.drawrecoverystate(g, nt);
        } else if (this.birtht > 0L && nt - this.birtht > this.totaldur - this.recoverydur / 2L) {
            this.birthtrc = nt; // Use the same monotonic frame clock as ignition.
        }
        if (this.birtht == -1L) {
            this.drawwaitingstate(g, nt);
            return;
        }
        if (nt - this.birtht > this.actual_totaldur) {
            this.birtht = -1L;
            this.mutate();
            return;
        }
        this.phtcheck(nt);
        switch (this.type) {
            case 0: {
                this.draw0(g, nt);
                return;
            }
            case 1: {
                this.draw1(g, nt);
                return;
            }
            case 2: {
                this.draw2(g, nt);
                return;
            }
            case 3: {
                this.draw3(g, nt);
                return;
            }
            case 4: {
                this.draw4(g, nt);
                return;
            }
            case 5: {
                this.draw5(g, nt);
                return;
            }
            case 6: {
                this.draw6(g, nt);
                return;
            }
        }
        this.drawrise(g, nt, this.totaldur);
    }
}
