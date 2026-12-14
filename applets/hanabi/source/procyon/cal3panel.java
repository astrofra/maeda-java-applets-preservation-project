import java.util.Date;
import java.awt.Graphics;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Image;
import java.awt.Font;
import java.util.Random;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

class cal3panel extends IdlePanel
{
    Applet app;
    public float[] ctab;
    public float[] stab;
    public Random ran;
    public hanabi[] ha;
    public Font[] fs;
    public int[] fh;
    public float[] ss;
    public float[] cs;
    Ctm ai;
    public int[] shisp;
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
    Color[] flamec;
    int flamen;
    Image im;
    Color sunc;
    Color satc;
    Color sun2c;
    Color sat2c;
    Rectangle shisr;
    
    public int iran(final int max) {
        return (int)(this.ran.nextFloat() * max + 0.5f);
    }
    
    public int iran2(final int max) {
        return max - (int)(this.ran.nextFloat() * max * 2.0f + 0.5f);
    }
    
    public boolean flip() {
        return this.ran.nextFloat() > 0.5f;
    }
    
    public cal3panel(final Applet a) {
        this.ctab = new float[101];
        this.stab = new float[101];
        this.ran = new Random();
        this.ha = new hanabi[7];
        this.fs = new Font[5];
        this.ss = new float[90];
        this.cs = new float[90];
        this.shisp = new int[] { 11, -15, 13, -15, 7, -13, 9, -13, 11, -13, 17, -13, 5, -11, 7, -11, 3, -9, 5, -9, 7, -9, 3, -7, 5, -7, 1, -5, 3, -5, 1, -3, 3, -3, 1, -1, 3, -1, -1, 1, 1, 1, -1, 3, 1, 3, -1, 5, 1, 5, -3, 7, -1, 7, -5, 9, -3, 9, -1, 9, -19, 11, -5, 11, -3, 11, -17, 13, -15, 13, -9, 13, -7, 13, -5, 13, -13, 15, -11, 15 };
        this.flamec = new Color[10];
        this.app = a;
        for (int i = 0; i < this.ctab.length; ++i) {
            this.ctab[this.ctab.length - 1 - i] = 1.0f - i * (float)i * i / (this.ctab.length * this.ctab.length * this.ctab.length);
            this.stab[this.ctab.length - 1 - i] = 1.0f - i * (float)i / (this.ctab.length * this.ctab.length);
        }
        for (int i = 0; i < this.ss.length; ++i) {
            this.ss[i] = (float)Math.sin(6.283185307179586 * i / this.ss.length);
            this.cs[i] = (float)Math.cos(6.283185307179586 * i / this.ss.length);
        }
        this.ai = new Ctm();
        this.buildflametable();
        final MediaTracker tracker = new MediaTracker(this);
        this.mimg = new Image[12];
        for (int i = 0; i < 12; ++i) {
            tracker.addImage(this.mimg[i] = this.app.getImage(this.app.getCodeBase(), "ims/m" + i + ".gif"), 0);
        }
        tracker.addImage(this.maedaim = this.app.getImage(this.app.getCodeBase(), "ims/maeda.gif"), 0);
        tracker.addImage(this.shisim = this.app.getImage(this.app.getCodeBase(), "ims/shiseido.gif"), 0);
        try {
            tracker.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading shisim");
            return;
        }
        this.mimgw = this.mimg[0].getWidth(this.app);
        this.mimgh = this.mimg[0].getHeight(this.app);
        this.maedaimw = this.maedaim.getWidth(this.app);
        this.maedaimh = this.maedaim.getHeight(this.app);
        this.shisimw = this.shisim.getWidth(this.app);
        this.shisimh = this.shisim.getHeight(this.app);
        this.start();
    }
    
    public void updatedate(final Graphics gv) {
        Date d = new Date();
        final Date curd = new Date();
        final Rectangle r = this.bounds();
        final Date dd = new Date(d.getYear(), 11, 1);
        boolean bugp = false;
        if (dd.getDate() == 2) {
            System.out.println("Registered strange bug");
            bugp = true;
        }
        final int dim = 32;
        System.out.println("today is: " + d.getMonth() + "." + d.getDate() + "." + d.getDay());
        if (d.getDay() > 0) {
            d = new Date(d.getYear(), d.getMonth(), (bugp ? -1 : 0) + d.getDate() - d.getDay());
        }
        final Date sd = d;
        this.curd_index = curd.getDay();
        this.curmo_index = curd.getMonth();
        for (int i = 0; i < this.ha.length; ++i) {
            d = new Date(sd.getYear(), sd.getMonth(), (bugp ? -1 : 0) + sd.getDate() + i);
            this.ha[i] = null;
            this.ha[i] = new hanabi(this, "" + d.getDate(), (r.width - dim * (this.ha.length - 1)) / 2 + i * dim, r.height - dim * 2, r, gv, i);
        }
    }
    
    public void buildhanabi(final Graphics gv) {
        this.bounds();
        int i = 0;
        this.fh = new int[this.fs.length];
        for (i = 0; i < this.fs.length; ++i) {
            this.fs[i] = new Font("Helvetica", 1, this.fh[i] = 9 + i * 3);
            this.fh[i] = (int)(this.fh[i] / 2.0f + 0.5f);
        }
        for (i = 0; i < this.fs.length; ++i) {
            gv.setColor(Color.black);
            gv.drawString("1234567890", 0, 0);
        }
        this.updatedate(gv);
    }
    
    public Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public void flicker(final Graphics g) {
        g.setColor(this.flamec[this.flamen]);
        ++this.flamen;
        if (this.flamen >= this.flamec.length) {
            this.flamen = 0;
        }
    }
    
    public void buildflametable() {
        for (int i = 0; i < this.flamec.length; ++i) {
            this.flamec[i] = this.blend(Color.yellow, Color.red, 0.9f - this.ran.nextFloat() / 3.0f);
        }
    }
    
    public void drawkrisflame(final Graphics g, final int xnot, final int ynot, final boolean mousep) {
        int xc = 12;
        int yc = 12;
        if (mousep) {
            xc = xc * 3 / 2;
            yc = yc * 3 / 2;
        }
        final int yc2 = yc / 2;
        final int yc3 = yc / 4;
        final int xc2 = xc / 4;
        final float scalex = 0.4f;
        final float scaley = 0.4f;
        final int dx = (int)(this.ran.nextFloat() * 2.0f);
        final int dy = (int)(this.ran.nextFloat() * 4.0f);
        this.flicker(g);
        this.ai.moveto((float)xnot, (float)ynot);
        this.ai.curveto((float)(xnot - xc2), (float)(ynot - yc3), (float)(xnot - xc2 + dx), (float)(ynot - yc2 + dy), (float)(xnot + dx), (float)(ynot - yc + dy));
        this.ai.curveto((float)(xnot + xc2 + dx), (float)(ynot - yc2 + dy), (float)(xnot + xc2), (float)(ynot - yc3), (float)xnot, (float)ynot);
        this.ai.push();
        this.ai.translate((float)xnot, (float)ynot);
        this.ai.scale(scalex, scaley);
        this.ai.curveto((float)(-xc2), (float)(-yc3), (float)(-xc2 + dx), (float)(-yc2 + dy), (float)dx, (float)(-yc + dy));
        this.ai.curveto((float)(xc2 + dx), (float)(-yc2 + dy), (float)xc2, (float)(-yc3), 0.0f, 0.0f);
        this.ai.pop();
        this.ai.fill(g);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final long t = System.currentTimeMillis();
        final Rectangle r = this.bounds();
        final Date d = new Date();
        if (d.getHours() == 23 && d.getMinutes() == 59 && d.getSeconds() > 30) {
            this.updatedate(gv);
        }
        if (this.im == null) {
            if (r.width <= 1) {
                return;
            }
            this.im = this.createImage(r.width, r.height);
            this.buildhanabi(gv);
            this.sunc = this.blend(Color.red, Color.black, 0.5f);
            this.satc = this.blend(Color.cyan, Color.black, 0.4f);
            this.sun2c = this.blend(this.sunc, Color.darkGray, 0.5f);
            this.sat2c = this.blend(this.satc, Color.darkGray, 0.5f);
            this.shisr = new Rectangle(16, 16, this.shisimw, this.shisimh + 8);
        }
        final Graphics g = this.im.getGraphics();
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
        g.drawImage(this.shisim, this.shisr.x, this.shisr.y, this);
        if (super.mx > r.width - this.maedaimw) {
            if (super.my > r.height - this.maedaimh - 4) {
                g.drawImage(this.maedaim, r.width - this.maedaimw, super.my - this.maedaimh - 16, this);
            }
            else {
                g.drawImage(this.maedaim, r.width - this.maedaimw, r.height - this.maedaimh, this);
            }
        }
        else {
            g.drawImage(this.maedaim, r.width - this.maedaimw, r.height - this.maedaimh, this);
        }
        g.drawImage(this.mimg[this.curmo_index], this.ha[this.curd_index].sensr.x + 2, this.ha[this.curd_index].sensr.y + 2, this);
        g.setColor(Color.darkGray);
        for (int i = 1; i < 6; ++i) {
            this.ha[i].drawsensr(g);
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
        for (int i = 0; i < this.ha.length; ++i) {
            if (this.ha[i].near(super.mx, super.my - 16)) {
                this.ha[i].fire(t, super.mbutton);
            }
            else {
                this.ha[i].unfire(t);
            }
            this.ha[i].draw(g, t);
        }
        if (!this.shisr.inside(super.mx, super.my - 2)) {
            this.drawkrisflame(g, super.mx, super.my - 2, super.mbutton);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
        gv.drawImage(this.im, 0, 0, this);
    }
}
