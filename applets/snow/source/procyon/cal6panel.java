import java.awt.Rectangle;
import java.util.Date;
import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.Font;
import java.awt.Color;
import java.util.Random;
import java.awt.Graphics;
import java.awt.Image;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

class cal6panel extends IdlePanel
{
    Applet app;
    long lastt;
    Image[] mimg;
    int mimgw;
    int mimgh;
    Image maedaim;
    Image shisim;
    int maedaimw;
    int maedaimh;
    int shisimw;
    int shisimh;
    int curdt_index;
    int curmo_index;
    int curdy_index;
    boolean erase_requestp;
    String curdstr;
    Image im;
    Image backim;
    Graphics offg;
    Graphics offgb;
    Random ran;
    long startt;
    double maxrad;
    int[] xb;
    int[] yb;
    int n;
    Color bgcol;
    int cx;
    int cy;
    Font myf;
    static final double pi2 = 6.283185307179586;
    double degcount;
    double degcur;
    double lastdd;
    boolean erasingp;
    long eraset;
    static final long erasetlen = 500L;
    boolean erasedir;
    int newn;
    int bigr;
    double degorg;
    
    public cal6panel(final Applet a) {
        this.erase_requestp = false;
        this.curdstr = "22";
        this.ran = new Random();
        this.xb = new int[6];
        this.yb = new int[6];
        this.n = 6;
        this.bgcol = Color.black;
        this.degcur = -999.0;
        this.erasingp = false;
        this.eraset = -1L;
        this.erasedir = false;
        this.app = a;
        final MediaTracker tracker = new MediaTracker(this.app);
        this.mimg = new Image[12];
        for (int i = 0; i < 12; ++i) {
            tracker.addImage(this.mimg[i] = this.app.getImage(this.app.getCodeBase(), "ims/m" + i + ".GIF"), 0);
        }
        tracker.addImage(this.maedaim = this.app.getImage(this.app.getCodeBase(), "ims/maedaX.GIF"), 0);
        tracker.addImage(this.shisim = this.app.getImage(this.app.getCodeBase(), "ims/shiseidoX.GIF"), 0);
        try {
            tracker.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading images");
            return;
        }
        this.mimgw = this.mimg[0].getWidth(this.app);
        this.mimgh = this.mimg[0].getHeight(this.app);
        this.maedaimw = this.maedaim.getWidth(this.app);
        this.maedaimh = this.maedaim.getHeight(this.app);
        this.shisimw = this.shisim.getWidth(this.app);
        this.shisimh = this.shisim.getHeight(this.app);
        this.start();
        this.lastt = System.currentTimeMillis();
        this.updatedate();
        this.start();
    }
    
    public boolean keyDown(final Event ev, final int key) {
        this.bounds();
        this.erase_requestp = true;
        this.newn = this.n;
        return true;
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
    
    public boolean mouseEnter(final Event ev, final int x, final int y) {
        this.degcount = 0.0;
        this.degcur = -999.0;
        return super.mouseEnter(ev, x, y);
    }
    
    public boolean mouseExit(final Event ev, final int x, final int y) {
        this.degcount = 0.0;
        this.degcur = -999.0;
        return super.mouseExit(ev, x, y);
    }
    
    public void redraw(final Graphics gv) {
        final Rectangle r = this.bounds();
        final long curt = System.currentTimeMillis();
        final Date d = new Date();
        if (d.getHours() == 23 && d.getMinutes() == 59 && d.getSeconds() > 30) {
            this.updatedate();
        }
        if (this.im == null) {
            if (r.width <= 0) {
                return;
            }
            this.im = this.createImage(r.width, r.height);
            (this.offg = this.im.getGraphics()).setColor(this.bgcol);
            this.offg.fillRect(0, 0, r.width, r.height);
            this.startt = curt;
            this.myf = new Font("Helvetica", 0, 18);
            this.requestFocus();
            this.backim = this.createImage(r.width, r.height);
            (this.offgb = this.backim.getGraphics()).setColor(this.bgcol);
            this.offgb.fillRect(0, 0, r.width, r.height);
            this.cx = r.width / 2;
            this.cy = this.cx;
            this.maxrad = this.cx;
            this.bigr = (int)Math.sqrt(this.cx * this.cx + this.cy * this.cy) + 2;
        }
        final Graphics g = this.offg;
        final int ox = this.cx;
        final int oy = this.cy;
        final int dx = super.mx - this.cx;
        final int dy = super.my - this.cy;
        final double rad = Math.sqrt(dx * dx + dy * dy);
        double theta = Math.atan2(dy, dx) - this.degorg;
        if (theta < 0.0) {
            theta += 6.283185307179586;
        }
        if (theta < 0.0) {
            theta += 6.283185307179586;
        }
        if (this.erase_requestp) {
            if (!this.erasingp) {
                this.erasingp = true;
                this.eraset = curt;
            }
            else if (curt - this.eraset > 500L) {
                this.erase_requestp = false;
                this.erasingp = false;
                this.degorg = theta;
                theta -= this.degorg;
                this.degcur = -999.0;
                this.n = this.newn;
            }
        }
        if (this.degcur == -999.0) {
            this.degcur = theta;
            this.degcount = 0.0;
            this.lastdd = 0.0;
        }
        else {
            double dd = 0.0;
            if (Math.abs(theta - this.degcur) <= 3.141592653589793) {
                dd = theta - this.degcur;
            }
            if (dd * this.lastdd >= 0.0) {
                this.degcount += dd;
            }
            else {
                this.degcount = 0.0;
            }
            this.degcur = theta;
            this.lastdd = dd;
        }
        if (Math.abs(this.degcount) >= 6.283185307179586) {
            if (this.degcount > 6.283185307179586) {
                this.degcount -= 6.283185307179586;
                this.newn = this.n + 1;
                if (this.newn <= 30) {
                    this.erase_requestp = true;
                    this.erasedir = true;
                }
            }
            else {
                this.degcount += 6.283185307179586;
                this.newn = this.n - 1;
                if (this.newn >= 1) {
                    this.erase_requestp = true;
                    this.erasedir = false;
                }
            }
        }
        final double dtheta = 6.283185307179586 / this.n;
        final int caxis = (int)(theta / dtheta + 0.5);
        final double thetaref = caxis * 6.283185307179586 / this.n;
        double mytheta = theta - thetaref;
        if (mytheta < 0.0) {
            mytheta = -mytheta;
        }
        float val = (float)(rad / this.maxrad);
        if (val > 1.0f) {
            val = 1.0f;
        }
        if (val < 0.0f) {
            val = 0.0f;
        }
        if (super.mbutton) {
            val = 1.0f - val;
        }
        if (this.erasingp) {
            long dt = curt - this.eraset;
            final long dur = 500L;
            dt = dur - dt;
            final long top = dt * dt * dt;
            final long bot = dur * dur * dur;
            float v = top / (float)bot;
            v = 1.0f - v;
            if (v < 0.0f) {
                v = 0.0f;
            }
            if (v > 1.0f) {
                v = 1.0f;
            }
            final int myr = (int)(this.bigr * v + 0.5f);
            if (this.n > 1) {
                for (int i = 0; i < this.n; ++i) {
                    final int darc = (this.erasedir ? -1 : 1) * (int)((360 / (this.n - 1) + 0.5f) * v + this.degorg * 3.141592653589793 / 180.0);
                    final int arc = (int)(i * 360.0f / this.n + 0.5f);
                    this.offgb.setColor(Color.black);
                    this.offgb.fillArc(this.cx - myr, this.cy - myr, myr * 2, myr * 2, arc, darc);
                    this.offgb.setColor(this.blend(this.bgcol, Color.white, v));
                    this.offgb.fillArc(this.cx - myr, this.cy - myr, myr * 2, myr * 2, arc + darc, 1);
                }
            }
            else {
                this.offgb.setColor(Color.black);
                this.offgb.fillRect(0, 0, r.width, r.height);
            }
        }
        else {
            final Color col = this.blend(Color.white, Color.black, val);
            this.offgb.setColor(col);
            this.offgb.setColor(col);
            for (int i = 0; i < this.n; ++i) {
                int x = ox + (int)(rad * Math.cos(dtheta * i - mytheta + this.degorg));
                int y = oy + (int)(rad * Math.sin(dtheta * i - mytheta + this.degorg));
                final int x2 = x;
                final int y2 = y;
                x = ox + (int)(rad * Math.cos(dtheta * i + mytheta + this.degorg));
                y = oy + (int)(rad * Math.sin(dtheta * i + mytheta + this.degorg));
                final int x3 = x;
                final int y3 = y;
                this.offgb.drawLine(x2, y2, x3, y3);
            }
        }
        g.drawImage(this.backim, 0, 0, this);
        final double myt2 = (curt - this.startt) % 10000L / 10000.0;
        if (!this.erasingp) {
            double dstart = myt2 * 3.141592653589793 * 2.0;
            final double rad2 = rad * 2.0;
            final double rad3 = r.width / 2;
            final double rad4 = 2.0 * Math.sqrt(rad3 * rad3 + rad3 * rad3);
            g.setColor(this.bgcol);
            dstart += dtheta / 2.0;
            for (int i = 0; i < this.n; ++i) {
                int j = 0;
                double s = Math.sin(dstart + dtheta * i);
                double c = Math.cos(dstart + dtheta * i);
                this.xb[j] = ox + (int)(rad2 * c);
                this.yb[j++] = oy + (int)(rad2 * s);
                this.xb[j] = ox + (int)(rad4 * c);
                this.yb[j++] = oy + (int)(rad4 * s);
                s = Math.sin(dstart + dtheta * (i + 1));
                c = Math.cos(dstart + dtheta * (i + 1));
                this.xb[j] = ox + (int)(rad4 * c);
                this.yb[j++] = oy + (int)(rad4 * s);
                this.xb[j] = ox + (int)(rad2 * c);
                this.yb[j++] = oy + (int)(rad2 * s);
                this.xb[j] = this.xb[0];
                this.yb[j] = this.yb[0];
                g.fillPolygon(this.xb, this.yb, 4);
            }
        }
        g.setFont(this.myf);
        g.setColor(new Color(Color.HSBtoRGB((float)myt2, 1.0f, 1.0f)));
        g.drawString(this.curdstr, ox + (int)(rad * Math.cos(theta - myt2 * 6.283185307179586 + this.degorg)), oy + (int)(rad * Math.sin(theta - myt2 * 6.283185307179586 + this.degorg)));
        g.drawImage(this.shisim, 8, 8, this);
        g.setColor(Color.darkGray);
        g.drawImage(this.mimg[this.curmo_index], super.mx - this.mimgw - 2, super.my - this.mimgh, this);
        g.drawImage(this.maedaim, r.width - this.maedaimw + 2, r.height - this.maedaimh - 4, this);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
        gv.drawImage(this.im, 0, 0, this);
    }
    
    public void updatedate() {
        final Date d = new Date();
        this.bounds();
        final Date dd = new Date(d.getYear(), 11, 1);
        boolean bugp = false;
        if (dd.getDate() == 2) {
            System.out.println("Registered strange bug");
            bugp = true;
        }
        System.out.println("today is: " + d.getMonth() + "." + d.getDate() + "." + d.getDay());
        final Date sd = d;
        this.curdt_index = sd.getDate();
        this.curmo_index = sd.getMonth();
        this.curdy_index = sd.getDay();
        this.curdstr = this.curdt_index + "";
        System.out.println("today is: " + this.curdt_index + "/" + this.curmo_index);
    }
}
