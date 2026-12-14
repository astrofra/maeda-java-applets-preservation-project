/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Random;

class cal6panel
extends IdlePanel {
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
    boolean erase_requestp = false;
    String curdstr = "22";
    Image im;
    Image backim;
    Graphics offg;
    Graphics offgb;
    Random ran = new Random();
    long startt;
    double maxrad;
    int[] xb = new int[6];
    int[] yb = new int[6];
    int n = 6;
    Color bgcol = Color.black;
    int cx;
    int cy;
    Font myf;
    static final double pi2 = Math.PI * 2;
    double degcount;
    double degcur = -999.0;
    double lastdd;
    boolean erasingp = false;
    long eraset = -1L;
    static final long erasetlen = 500L;
    boolean erasedir = false;
    int newn;
    int bigr;
    double degorg;

    public cal6panel(Applet a) {
        this.app = a;
        MediaTracker tracker = new MediaTracker(this.app);
        this.mimg = new Image[12];
        int i = 0;
        while (i < 12) {
            this.mimg[i] = this.app.getImage(this.app.getCodeBase(), "ims/m" + i + ".GIF");
            tracker.addImage(this.mimg[i], 0);
            ++i;
        }
        this.maedaim = this.app.getImage(this.app.getCodeBase(), "ims/maedaX.GIF");
        tracker.addImage(this.maedaim, 0);
        this.shisim = this.app.getImage(this.app.getCodeBase(), "ims/shiseidoX.GIF");
        tracker.addImage(this.shisim, 0);
        try {
            tracker.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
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

    public boolean keyDown(Event ev, int key) {
        this.bounds();
        this.erase_requestp = true;
        this.newn = this.n;
        return true;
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

    public boolean mouseEnter(Event ev, int x, int y) {
        this.degcount = 0.0;
        this.degcur = -999.0;
        return super.mouseEnter(ev, x, y);
    }

    public boolean mouseExit(Event ev, int x, int y) {
        this.degcount = 0.0;
        this.degcur = -999.0;
        return super.mouseExit(ev, x, y);
    }

    public void redraw(Graphics gv) {
        int i;
        float val;
        double dtheta;
        int caxis;
        double thetaref;
        double mytheta;
        Rectangle r = this.bounds();
        long curt = System.currentTimeMillis();
        Date d = new Date();
        if (d.getHours() == 23 && d.getMinutes() == 59 && d.getSeconds() > 30) {
            this.updatedate();
        }
        if (this.im == null) {
            if (r.width > 0) {
                this.im = this.createImage(r.width, r.height);
                this.offg = this.im.getGraphics();
                this.offg.setColor(this.bgcol);
                this.offg.fillRect(0, 0, r.width, r.height);
                this.startt = curt;
                this.myf = new Font("Helvetica", 0, 18);
                this.requestFocus();
                this.backim = this.createImage(r.width, r.height);
                this.offgb = this.backim.getGraphics();
                this.offgb.setColor(this.bgcol);
                this.offgb.fillRect(0, 0, r.width, r.height);
                this.cy = this.cx = r.width / 2;
                this.maxrad = this.cx;
                this.bigr = (int)Math.sqrt(this.cx * this.cx + this.cy * this.cy) + 2;
            } else {
                return;
            }
        }
        Graphics g = this.offg;
        int ox = this.cx;
        int oy = this.cy;
        int dx = this.mx - this.cx;
        int dy = this.my - this.cy;
        double rad = Math.sqrt(dx * dx + dy * dy);
        double theta = Math.atan2(dy, dx) - this.degorg;
        if (theta < 0.0) {
            theta = Math.PI * 2 + theta;
        }
        if (theta < 0.0) {
            theta = Math.PI * 2 + theta;
        }
        if (this.erase_requestp) {
            if (!this.erasingp) {
                this.erasingp = true;
                this.eraset = curt;
            } else if (curt - this.eraset > 500L) {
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
        } else {
            double dd = 0.0;
            if (!(Math.abs(theta - this.degcur) > Math.PI)) {
                dd = theta - this.degcur;
            }
            this.degcount = dd * this.lastdd >= 0.0 ? (this.degcount += dd) : 0.0;
            this.degcur = theta;
            this.lastdd = dd;
        }
        if (Math.abs(this.degcount) >= Math.PI * 2) {
            if (this.degcount > Math.PI * 2) {
                this.degcount -= Math.PI * 2;
                this.newn = this.n + 1;
                if (this.newn <= 30) {
                    this.erase_requestp = true;
                    this.erasedir = true;
                }
            } else {
                this.degcount += Math.PI * 2;
                this.newn = this.n - 1;
                if (this.newn >= 1) {
                    this.erase_requestp = true;
                    this.erasedir = false;
                }
            }
        }
        if ((mytheta = theta - (thetaref = (double)(caxis = (int)(theta / (dtheta = Math.PI * 2 / (double)this.n) + 0.5)) * (Math.PI * 2) / (double)this.n)) < 0.0) {
            mytheta = -mytheta;
        }
        if ((val = (float)(rad / this.maxrad)) > 1.0f) {
            val = 1.0f;
        }
        if (val < 0.0f) {
            val = 0.0f;
        }
        if (this.mbutton) {
            val = 1.0f - val;
        }
        if (this.erasingp) {
            long dt = curt - this.eraset;
            long dur = 500L;
            dt = dur - dt;
            long top = dt * dt * dt;
            long bot = dur * dur * dur;
            float v = (float)top / (float)bot;
            if ((v = 1.0f - v) < 0.0f) {
                v = 0.0f;
            }
            if (v > 1.0f) {
                v = 1.0f;
            }
            int myr = (int)((float)this.bigr * v + 0.5f);
            if (this.n > 1) {
                i = 0;
                while (i < this.n) {
                    int darc = (this.erasedir ? -1 : 1) * (int)((double)(((float)(360 / (this.n - 1)) + 0.5f) * v) + this.degorg * Math.PI / 180.0);
                    int arc = (int)((float)i * 360.0f / (float)this.n + 0.5f);
                    this.offgb.setColor(Color.black);
                    this.offgb.fillArc(this.cx - myr, this.cy - myr, myr * 2, myr * 2, arc, darc);
                    this.offgb.setColor(this.blend(this.bgcol, Color.white, v));
                    this.offgb.fillArc(this.cx - myr, this.cy - myr, myr * 2, myr * 2, arc + darc, 1);
                    ++i;
                }
            } else {
                this.offgb.setColor(Color.black);
                this.offgb.fillRect(0, 0, r.width, r.height);
            }
        } else {
            Color col = this.blend(Color.white, Color.black, val);
            this.offgb.setColor(col);
            this.offgb.setColor(col);
            i = 0;
            while (i < this.n) {
                int x = ox + (int)(rad * Math.cos(dtheta * (double)i - mytheta + this.degorg));
                int y = oy + (int)(rad * Math.sin(dtheta * (double)i - mytheta + this.degorg));
                int x1 = x;
                int y1 = y;
                x = ox + (int)(rad * Math.cos(dtheta * (double)i + mytheta + this.degorg));
                y = oy + (int)(rad * Math.sin(dtheta * (double)i + mytheta + this.degorg));
                int x2 = x;
                int y2 = y;
                this.offgb.drawLine(x1, y1, x2, y2);
                ++i;
            }
        }
        g.drawImage(this.backim, 0, 0, this);
        double myt2 = (double)((curt - this.startt) % 10000L) / 10000.0;
        if (!this.erasingp) {
            double dstart = myt2 * Math.PI * 2.0;
            double rad2 = rad * 2.0;
            double rad0 = r.width / 2;
            double rad3 = 2.0 * Math.sqrt(rad0 * rad0 + rad0 * rad0);
            g.setColor(this.bgcol);
            dstart += dtheta / 2.0;
            i = 0;
            while (i < this.n) {
                int j = 0;
                double s = Math.sin(dstart + dtheta * (double)i);
                double c = Math.cos(dstart + dtheta * (double)i);
                this.xb[j] = ox + (int)(rad2 * c);
                this.yb[j++] = oy + (int)(rad2 * s);
                this.xb[j] = ox + (int)(rad3 * c);
                this.yb[j++] = oy + (int)(rad3 * s);
                s = Math.sin(dstart + dtheta * (double)(i + 1));
                c = Math.cos(dstart + dtheta * (double)(i + 1));
                this.xb[j] = ox + (int)(rad3 * c);
                this.yb[j++] = oy + (int)(rad3 * s);
                this.xb[j] = ox + (int)(rad2 * c);
                this.yb[j++] = oy + (int)(rad2 * s);
                this.xb[j] = this.xb[0];
                this.yb[j] = this.yb[0];
                g.fillPolygon(this.xb, this.yb, 4);
                ++i;
            }
        }
        g.setFont(this.myf);
        g.setColor(new Color(Color.HSBtoRGB((float)myt2, 1.0f, 1.0f)));
        g.drawString(this.curdstr, ox + (int)(rad * Math.cos(theta - myt2 * (Math.PI * 2) + this.degorg)), oy + (int)(rad * Math.sin(theta - myt2 * (Math.PI * 2) + this.degorg)));
        g.drawImage(this.shisim, 8, 8, this);
        g.setColor(Color.darkGray);
        g.drawImage(this.mimg[this.curmo_index], this.mx - this.mimgw - 2, this.my - this.mimgh, this);
        g.drawImage(this.maedaim, r.width - this.maedaimw + 2, r.height - this.maedaimh - 4, this);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
        gv.drawImage(this.im, 0, 0, this);
    }

    public void updatedate() {
        Date d = new Date();
        this.bounds();
        Date dd = new Date(d.getYear(), 11, 1);
        boolean bugp = false;
        if (dd.getDate() == 2) {
            System.out.println("Registered strange bug");
            bugp = true;
        }
        System.out.println("today is: " + d.getMonth() + "." + d.getDate() + "." + d.getDay());
        Date sd = d;
        this.curdt_index = sd.getDate();
        this.curmo_index = sd.getMonth();
        this.curdy_index = sd.getDay();
        this.curdstr = this.curdt_index + "";
        System.out.println("today is: " + this.curdt_index + "/" + this.curmo_index);
    }
}
