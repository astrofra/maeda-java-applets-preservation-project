// Desktop adaptation of John Maeda’s cal3panel.class; see documentation/analysis.md.
/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Random;

public class cal3panel
extends IdlePanel {
    private final java.util.function.Supplier<java.time.LocalDate> dates;
    private java.time.LocalDate displayedDate;
    public float[] ctab = new float[101];
    public float[] stab = new float[101];
    public Random ran = new Random();
    public hanabi[] ha = new hanabi[7];
    public Font[] fs = new Font[5];
    public int[] fh;
    public float[] ss = new float[90];
    public float[] cs = new float[90];
    Ctm ai;
    public int[] shisp = new int[]{11, -15, 13, -15, 7, -13, 9, -13, 11, -13, 17, -13, 5, -11, 7, -11, 3, -9, 5, -9, 7, -9, 3, -7, 5, -7, 1, -5, 3, -5, 1, -3, 3, -3, 1, -1, 3, -1, -1, 1, 1, 1, -1, 3, 1, 3, -1, 5, 1, 5, -3, 7, -1, 7, -5, 9, -3, 9, -1, 9, -19, 11, -5, 11, -3, 11, -17, 13, -15, 13, -9, 13, -7, 13, -5, 13, -13, 15, -11, 15};
    int curd_index;
    int curmo_index;
    Image[] mimg;
    int mimgw;
    int mimgh;
    Image maedaim;
    Image shisim;
    int maedaimw;
    int maedaimh;
    int shisimw;
    int shisimh;
    Color[] flamec = new Color[10];
    int flamen;
    Image im;
    Color sunc;
    Color satc;
    Color sun2c;
    Color sat2c;
    Rectangle shisr;

    public int iran(int max) {
        return (int)(this.ran.nextFloat() * (float)max + 0.5f);
    }

    public int iran2(int max) {
        return max - (int)(this.ran.nextFloat() * (float)max * 2.0f + 0.5f);
    }

    public boolean flip() {
        return this.ran.nextFloat() > 0.5f;
    }

    public cal3panel(Random random, java.util.function.Supplier<java.time.LocalDate> dates) {
        this.ran = random;
        this.dates = dates;
        int i = 0;
        while (i < this.ctab.length) {
            this.ctab[this.ctab.length - 1 - i] = 1.0f - (float)i * (float)i * (float)i / (float)(this.ctab.length * this.ctab.length * this.ctab.length);
            this.stab[this.ctab.length - 1 - i] = 1.0f - (float)i * (float)i / (float)(this.ctab.length * this.ctab.length);
            ++i;
        }
        i = 0;
        while (i < this.ss.length) {
            this.ss[i] = (float)Math.sin(Math.PI * 2 * (double)i / (double)this.ss.length);
            this.cs[i] = (float)Math.cos(Math.PI * 2 * (double)i / (double)this.ss.length);
            ++i;
        }
        this.ai = new Ctm();
        this.buildflametable();
        this.mimg = new Image[12];
        for (i = 0; i < 12; i++) {
            this.mimg[i] = Assets.load("ims/m" + i + ".gif");
        }
        this.maedaim = Assets.load("ims/maeda.gif");
        this.shisim = Assets.load("ims/shiseido.gif");
        this.mimgw = this.mimg[0].getWidth(null);
        this.mimgh = this.mimg[0].getHeight(null);
        this.maedaimw = this.maedaim.getWidth(null);
        this.maedaimh = this.maedaim.getHeight(null);
        this.shisimw = this.shisim.getWidth(null);
        this.shisimh = this.shisim.getHeight(null);
    }

    public void updatedate(Graphics gv) {
        java.time.LocalDate today = this.dates.get();
        this.displayedDate = today;
        this.curd_index = today.getDayOfWeek().getValue() % 7;
        this.curmo_index = today.getMonthValue() - 1;
        java.time.LocalDate sunday = today.minusDays(this.curd_index);
        Rectangle r = new Rectangle(0, 0, WIDTH, HEIGHT);
        int dim = 32;
        for (int i = 0; i < this.ha.length; i++) {
            this.ha[i] = new hanabi(this, "" + sunday.plusDays(i).getDayOfMonth(),
                (r.width - dim * (this.ha.length - 1)) / 2 + i * dim,
                r.height - dim * 2, r, gv, i);
        }
    }

    @Override
    protected void inputCleared() {
        for (hanabi firework : this.ha) {
            if (firework != null) firework.unfire(0);
        }
    }

    @Override
    protected void pointerPressed(long time) {
        // A very short click must survive release before the next timer tick.
        for (hanabi firework : this.ha) {
            if (firework != null && firework.near(this.mx, this.my - 16)) {
                firework.fire(time, true);
                firework.fire(time, true);
            }
        }
    }

    public void buildhanabi(Graphics gv) {
        int i = 0;
        this.fh = new int[this.fs.length];
        i = 0;
        while (i < this.fs.length) {
            this.fh[i] = 9 + i * 3;
            this.fs[i] = new Font("Helvetica", 1, this.fh[i]);
            this.fh[i] = (int)((float)this.fh[i] / 2.0f + 0.5f);
            ++i;
        }
        i = 0;
        while (i < this.fs.length) {
            gv.setColor(Color.black);
            gv.drawString("1234567890", 0, 0);
            ++i;
        }
        this.updatedate(gv);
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

    public void drawkrisflame(Graphics g, int xnot, int ynot, boolean mousep) {
        int xc = 12;
        int yc = 12;
        if (mousep) {
            xc = xc * 3 / 2;
            yc = yc * 3 / 2;
        }
        int yc2 = yc / 2;
        int yc4 = yc / 4;
        int xc4 = xc / 4;
        float scalex = 0.4f;
        float scaley = 0.4f;
        int dx = (int)(this.ran.nextFloat() * 2.0f);
        int dy = (int)(this.ran.nextFloat() * 4.0f);
        this.flicker(g);
        this.ai.moveto(xnot, ynot);
        this.ai.curveto(xnot - xc4, ynot - yc4, xnot - xc4 + dx, ynot - yc2 + dy, xnot + dx, ynot - yc + dy);
        this.ai.curveto(xnot + xc4 + dx, ynot - yc2 + dy, xnot + xc4, ynot - yc4, xnot, ynot);
        this.ai.push();
        this.ai.translate(xnot, ynot);
        this.ai.scale(scalex, scaley);
        this.ai.curveto(-xc4, -yc4, -xc4 + dx, -yc2 + dy, dx, -yc + dy);
        this.ai.curveto(xc4 + dx, -yc2 + dy, xc4, -yc4, 0.0f, 0.0f);
        this.ai.pop();
        this.ai.fill(g);
    }

    public void redraw(Graphics gv, long t) {
        Rectangle r = new Rectangle(0, 0, WIDTH, HEIGHT);
        if (this.im == null) {
            if (r.width > 1) {
                this.im = new java.awt.image.BufferedImage(r.width, r.height, java.awt.image.BufferedImage.TYPE_INT_RGB);
                this.buildhanabi(gv);
                this.sunc = this.blend(Color.red, Color.black, 0.5f);
                this.satc = this.blend(Color.cyan, Color.black, 0.4f);
                this.sun2c = this.blend(this.sunc, Color.darkGray, 0.5f);
                this.sat2c = this.blend(this.satc, Color.darkGray, 0.5f);
                this.shisr = new Rectangle(16, 16, this.shisimw, this.shisimh + 8);
            } else {
                return;
            }
        }
        if (!this.dates.get().equals(this.displayedDate)) {
            this.updatedate(gv);
        }
        Graphics g = this.im.getGraphics();
        try {
            g.setColor(Color.black);
            g.fillRect(0, 0, r.width, r.height);
            g.drawImage(this.shisim, this.shisr.x, this.shisr.y, this);
            if (this.mx > r.width - this.maedaimw) {
                if (this.my > r.height - this.maedaimh - 4) {
                    g.drawImage(this.maedaim, r.width - this.maedaimw, this.my - this.maedaimh - 16, this);
                } else {
                    g.drawImage(this.maedaim, r.width - this.maedaimw, r.height - this.maedaimh, this);
                }
            } else {
                g.drawImage(this.maedaim, r.width - this.maedaimw, r.height - this.maedaimh, this);
            }
            g.drawImage(this.mimg[this.curmo_index], this.ha[this.curd_index].sensr.x + 2, this.ha[this.curd_index].sensr.y + 2, this);
            g.setColor(Color.darkGray);
            int i = 1;
            while (i < 6) {
                this.ha[i].drawsensr(g);
                ++i;
            }
            g.setColor(this.sunc);
            this.ha[0].drawsensr(g);
            g.setColor(this.satc);
            this.ha[6].drawsensr(g);
            g.setColor(this.sun2c);
            g.drawLine(this.ha[1].sensr.x, this.ha[1].sensr.y, this.ha[1].sensr.x, this.ha[1].sensr.y + this.ha[1].sensr.height);
            g.setColor(this.sat2c);
            g.drawLine(this.ha[6].sensr.x, this.ha[6].sensr.y, this.ha[6].sensr.x, this.ha[6].sensr.y + this.ha[6].sensr.height);
            g.setColor(Color.darkGray);
            i = 0;
            while (i < this.ha.length) {
                if (this.ha[i].near(this.mx, this.my - 16)) {
                    this.ha[i].fire(t, this.mbutton);
                } else {
                    this.ha[i].unfire(t);
                }
                this.ha[i].draw(g, t);
                ++i;
            }
            if (!this.shisr.contains(this.mx, this.my - 2)) {
                this.drawkrisflame(g, this.mx, this.my - 2, this.mbutton);
            }
            g.setColor(Color.darkGray);
            g.drawRect(0, 0, r.width - 1, r.height - 1);
            gv.drawImage(this.im, 0, 0, this);
        } finally {
            g.dispose();
        }
    }
}
