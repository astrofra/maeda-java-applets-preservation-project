import java.awt.Event;
import java.awt.Rectangle;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.util.Date;
import java.awt.Graphics;
import java.util.Random;
import java.awt.Color;
import java.awt.Point;
import java.awt.Font;
import java.awt.Image;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

class cal5panel extends IdlePanel
{
    Applet app;
    Image im;
    int fsize;
    String[] cstr;
    int mode;
    Image maedaim;
    Image shisim;
    int maedaimw;
    int maedaimh;
    int shisimw;
    int shisimh;
    Font fn;
    Font fn2;
    Font fn3;
    Point mopt;
    Point mopt2;
    int cal_curd;
    int cal_curmo;
    int cal_curyr;
    int cal_todate;
    int cal_startday;
    int cal_bugfix;
    int cal_ndays;
    boolean switchrequestp;
    long switchstartt;
    int[] ndaysv;
    Point[] offs;
    int[] js;
    int[] txoff;
    int[] txoff2;
    int[] txoff3;
    float[] djs;
    Point[] pos;
    Point[] pos2;
    Color[] cols;
    Color[] colch;
    Color[] colch2;
    boolean showmonthp;
    boolean winnavigatorp;
    int dmx;
    int dmy;
    int cycle;
    long cyclet;
    int cycle2;
    long cyclet2;
    int mlx;
    int mly;
    int MPTS;
    int MSTRIDE;
    int MAXMPTS;
    Point[] mpts;
    long mpttick;
    long wavedelay;
    final int kdim = 32;
    Random ran;
    Image[] mimg;
    int mimgw;
    int mimgh;
    boolean paintcalledp;
    Graphics gg;
    boolean canyonreadyp;
    long wavewait;
    long lastshift;
    final long KITECYCLE = 3000L;
    boolean transittingp;
    int transitmx;
    int transitmy;
    int di;
    boolean redp;
    
    public Color blend(final Color color, final Color color2, final float n) {
        final float n2 = (float)color.getRed();
        final float n3 = (float)color.getGreen();
        final float n4 = (float)color.getBlue();
        final float n5 = (float)color2.getRed();
        final float n6 = (float)color2.getGreen();
        final float n7 = (float)color2.getBlue();
        int r = (int)(n2 * n + (1.0f - n) * n5);
        if (r < 0) {
            r = 0;
        }
        if (r > 255) {
            r = 255;
        }
        int g = (int)(n3 * n + (1.0f - n) * n6);
        if (g < 0) {
            g = 0;
        }
        if (g > 255) {
            g = 255;
        }
        int b = (int)(n4 * n + (1.0f - n) * n7);
        if (b < 0) {
            b = 0;
        }
        if (b > 255) {
            b = 255;
        }
        return new Color(r, g, b);
    }
    
    private int getDaysPerMonth(final int n, final int n2) {
        if (n == 1) {
            final int n3 = 1900 + n2;
            int n4;
            if (n3 % 4 == 0) {
                if (n3 % 100 == 0 && n3 % 400 != 0) {
                    n4 = 28;
                }
                else {
                    n4 = 29;
                }
            }
            else {
                n4 = 28;
            }
            return n4;
        }
        return this.ndaysv[n];
    }
    
    public void updatedate() {
        final Date date = new Date();
        final Date date2 = new Date();
        this.bounds();
        if (new Date(date.getYear(), 11, 1).getDate() == 2) {
            System.out.println("Registered strange bug");
            this.cal_bugfix = -1;
        }
        System.out.println("Announcement: Today is " + date.getMonth() + "." + date.getDate() + "." + date.getDay());
        this.cal_curd = date2.getDay();
        this.cal_curmo = date2.getMonth();
        this.cal_todate = date2.getDate();
        final Date date3 = new Date(date2.getYear(), this.cal_curmo, this.cal_bugfix + 1);
        this.cal_startday = date3.getDay();
        this.cal_curyr = date3.getYear();
        this.cal_ndays = this.getDaysPerMonth(this.cal_curmo, this.cal_curyr);
        final int cal_curd = this.cal_curd;
        final int n = (this.cal_startday + this.cal_todate - 1) / 7;
        System.out.println("Did date setting");
        for (int i = 0, cal_startday = this.cal_startday; i < this.cal_ndays; ++i, ++cal_startday) {
            this.offs[i] = new Point((cal_curd - cal_startday % 7) * 32, (n - cal_startday / 7) * 32);
        }
        for (int j = 0; j < this.cal_ndays; ++j) {
            final float n2 = (float)(this.offs[j].x / 32);
            final float n3 = (float)(this.offs[j].y / 32);
            final float n4 = (float)Math.sqrt(n2 * n2 + n3 * n3);
            final int n5 = (int)n4;
            final float n6 = n4 - n5;
            this.js[j] = n5;
            this.djs[j] = n6;
            this.pos[j] = new Point(0, 0);
            this.pos2[j] = new Point(0, 0);
            if (this.ran.nextFloat() > 0.5f) {
                this.cols[j] = this.blend(Color.orange, Color.red, this.ran.nextFloat());
            }
            else {
                this.cols[j] = this.blend(Color.orange, Color.green, this.ran.nextFloat() * 0.5f + 0.5f);
            }
            this.cstr[j] = "" + (j + 1);
        }
        for (int k = 0; k < this.MAXMPTS; ++k) {
            this.mpts[k] = new Point(super.mx, super.my);
        }
    }
    
    public cal5panel(final Applet app) {
        this.mopt = new Point(0, 0);
        this.mopt2 = new Point(0, 0);
        this.switchrequestp = false;
        this.ndaysv = new int[] { 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31 };
        this.showmonthp = true;
        this.winnavigatorp = false;
        this.dmx = -999;
        this.dmy = -999;
        this.MPTS = 10;
        this.mpttick = -999L;
        this.wavedelay = 25L;
        this.ran = new Random();
        this.paintcalledp = false;
        this.canyonreadyp = false;
        this.wavewait = -1L;
        this.lastshift = -1L;
        this.transittingp = false;
        this.redp = false;
        this.offs = new Point[31];
        this.cstr = new String[31];
        this.js = new int[31];
        this.txoff = new int[31];
        this.txoff2 = new int[31];
        this.txoff3 = new int[31];
        this.djs = new float[31];
        this.pos = new Point[31];
        this.pos2 = new Point[31];
        this.cols = new Color[31];
        this.colch = new Color[31];
        this.colch2 = new Color[31];
        final boolean b = app.getParameter("macspeed") != null;
        this.winnavigatorp = (app.getParameter("winnavigator") != null);
        if (b) {
            System.out.println("Running with mac speedup.");
        }
        if (this.winnavigatorp) {
            System.out.println("Running with win navigator hack.");
        }
        this.app = app;
        final MediaTracker mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.maedaim = this.app.getImage(this.app.getCodeBase(), "ims/maeda.gif"), 0);
        mediaTracker.addImage(this.shisim = this.app.getImage(this.app.getCodeBase(), "ims/shiseido.gif"), 0);
        this.mimg = new Image[12];
        for (int i = 0; i < 12; ++i) {
            mediaTracker.addImage(this.mimg[i] = this.app.getImage(this.app.getCodeBase(), "ims/m" + i + ".gif"), 0);
        }
        try {
            mediaTracker.waitForID(0);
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
        if (b) {
            this.MSTRIDE = 3;
            this.wavedelay = 10L;
        }
        else {
            this.MSTRIDE = 6;
            this.wavedelay = 25L;
        }
        this.MAXMPTS = this.MSTRIDE * this.MPTS;
        this.mpts = new Point[this.MAXMPTS];
        System.out.println("Running as: " + (b ? "mac" : "pc"));
        System.out.println("Faster runtime chosen over accurate screen wrapping.");
        this.updatedate();
        this.start();
    }
    
    public void buildfonts(final Graphics graphics) {
        this.fsize = 24;
        this.fn = graphics.getFont();
        this.fn2 = this.fn;
        this.fn3 = this.fn;
        this.fn = new Font("Helvetica", 1, this.fsize);
        this.fn2 = new Font("Helvetica", 1, 18);
        this.fn3 = new Font("Helvetica", 1, 12);
        graphics.setFont(this.fn);
        for (int i = 0; i < 31; ++i) {
            this.txoff[i] = graphics.getFontMetrics().stringWidth("" + (i + 1)) / 2;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this.fn2);
        for (int j = 0; j < 31; ++j) {
            this.txoff2[j] = graphics.getFontMetrics().stringWidth("" + (j + 1)) / 2;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this.fn3);
        for (int k = 0; k < 31; ++k) {
            this.txoff3[k] = graphics.getFontMetrics().stringWidth("" + (k + 1)) / 2;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
    }
    
    public void paint(final Graphics g) {
        super.paint(g);
        final Rectangle bounds = this.bounds();
        if (this.paintcalledp) {
            return;
        }
        System.out.println("Paint registered at " + System.currentTimeMillis());
        if (this.im == null && bounds.width > 0) {
            g.setColor(Color.black);
            g.fillRect(0, 0, bounds.width, bounds.height);
            System.out.println("Creating font tables, images.");
            this.im = this.createImage(bounds.width, bounds.height);
            this.gg = this.im.getGraphics();
            this.buildfonts(g);
        }
        this.paintcalledp = true;
    }
    
    public void calccanyonposcols(final Rectangle rectangle) {
        float n = super.my / (float)rectangle.height;
        final int n2 = rectangle.width / 2;
        if (n < 0.0f) {
            n = 0.0f;
        }
        if (n > 1.0f) {
            n = 1.0f;
        }
        for (int i = this.cal_ndays - 1, n3 = this.cal_ndays - this.cal_todate; i >= this.cal_todate; --i, ++n3) {
            final float n4 = (n3 + this.cycle2) % this.cal_ndays / (float)this.cal_ndays;
            this.colch2[i] = null;
            this.colch2[i] = this.blend(this.blend(Color.blue, Color.cyan, n), Color.white, n4);
            this.pos2[i].x = n2 - this.txoff[i];
            this.pos2[i].y = (rectangle.height - this.fsize - 40) * i / this.cal_ndays + this.fsize + 32;
        }
        for (int j = 0, n5 = this.cal_todate - 1; j < this.cal_todate; ++j, --n5) {
            final float n6 = (j + this.cycle2) % this.cal_ndays / (float)this.cal_ndays;
            this.colch2[j] = null;
            this.colch2[j] = this.blend(this.blend(Color.blue, Color.cyan, n), Color.white, n6);
            this.pos2[j].x = n2 - this.txoff[j];
            this.pos2[j].y = (rectangle.height - this.fsize - 40) * j / this.cal_ndays + this.fsize + 32;
        }
        this.mopt2.x = n2 - this.mimgw / 2;
        this.mopt2.y = rectangle.height - 16;
        this.canyonreadyp = true;
    }
    
    public synchronized void drawascanyon(final Graphics graphics, final Rectangle rectangle) {
        final int n = Math.abs(this.dmx) + 1;
        Math.abs(this.dmy);
        final long currentTimeMillis = System.currentTimeMillis();
        int n2 = 0;
        if (currentTimeMillis - this.cyclet2 > this.wavedelay) {
            ++this.cycle2;
            n2 = 1;
            if (this.cycle2 > this.cal_ndays) {
                this.cycle2 = 0;
            }
            this.cyclet2 = currentTimeMillis;
        }
        if (this.canyonreadyp) {
            final int n3 = this.cal_todate - 1;
            graphics.setColor(this.colch2[n3]);
            graphics.setFont(this.fn);
            graphics.drawString(this.cstr[n3], this.pos2[n3].x, this.pos2[n3].y);
        }
        graphics.setColor(Color.black);
        final int n4 = this.cal_todate - 1;
        graphics.fillRect(this.mopt2.x, this.mopt2.y, this.mimgw, this.mimgh);
        if (n2 == 1) {
            graphics.copyArea(n, 0, rectangle.width / 2 - n, rectangle.height, -n, 0);
            graphics.copyArea(rectangle.width / 2, 0, rectangle.width / 2 - n, rectangle.height, n, 0);
        }
        graphics.drawImage(this.mimg[this.cal_curmo], this.mopt2.x, this.mopt2.y, this);
        this.drawdecals(graphics, rectangle);
        this.calccanyonposcols(rectangle);
        graphics.setFont(this.fn);
        for (int i = 0; i < this.cal_todate - 1; ++i) {
            graphics.setFont(this.fn);
            graphics.setColor(this.colch2[i]);
            graphics.drawString(this.cstr[i], this.pos2[i].x, this.pos2[i].y);
        }
        for (int j = this.cal_ndays - 1; j >= this.cal_todate; --j) {
            graphics.setFont(this.fn);
            graphics.setColor(this.colch2[j]);
            graphics.drawString(this.cstr[j], this.pos2[j].x, this.pos2[j].y);
        }
        graphics.setColor(Color.white);
        final int n5 = this.cal_todate - 1;
        graphics.drawString(this.cstr[n5], this.pos2[n5].x, this.pos2[n5].y);
    }
    
    public void transit(final Graphics graphics, final boolean b, final long n) {
        final Rectangle bounds = this.bounds();
        final Graphics gg = this.gg;
        this.calckitepos(bounds, false);
        final Point[] array = b ? this.pos : this.pos2;
        final Point[] array2 = b ? this.pos2 : this.pos;
        final Color[] array3 = b ? this.colch : this.colch2;
        final Color[] array4 = b ? this.colch2 : this.colch;
        final Point point = b ? this.mopt : this.mopt2;
        final Point point2 = b ? this.mopt2 : this.mopt;
        final long switchstartt = this.switchstartt;
        gg.setFont(this.fn);
        gg.setColor(Color.white);
        final long currentTimeMillis;
        if ((currentTimeMillis = System.currentTimeMillis()) - switchstartt < n) {
            final long n2 = currentTimeMillis - switchstartt;
            gg.setColor(Color.black);
            gg.fillRect(0, 0, bounds.width, bounds.height);
            this.drawdecals(gg, bounds);
            gg.setColor(Color.white);
            for (int i = 0; i < this.cal_ndays; ++i) {
                final long n3 = array2[i].x - array[i].x;
                final long n4 = array2[i].y - array[i].y;
                gg.setColor(this.blend(array4[i], array3[i], n2 / (float)n));
                if (i == this.cal_todate - 1) {
                    gg.setColor(Color.white);
                }
                gg.drawString(this.cstr[i], array[i].x + (int)(n2 * n2 * n3 / n / n), array[i].y + (int)(n2 * n2 * n4 / n / n));
            }
            gg.drawImage(this.mimg[this.cal_curmo], point.x + (int)(n2 * n2 * (point2.x - point.x) / n / n), point.y + (int)(n2 * n2 * (point2.y - point.y) / n / n), this);
            graphics.drawImage(this.im, 0, 0, this);
            return;
        }
        final Graphics gg2 = this.gg;
        gg2.setColor(Color.black);
        gg2.fillRect(0, 0, bounds.width, bounds.height);
        this.cyclet = this.switchstartt;
        this.cyclet2 = this.switchstartt;
        this.mpttick = -999L;
        this.dmx = -999;
        this.transittingp = false;
    }
    
    public void calckitepos(final Rectangle rectangle, final boolean b) {
        this.mopt.x = super.mx - this.txoff[this.cal_todate - 1] - this.mimgw - 3;
        this.mopt.y = super.my - this.mimgh + 2 - 1;
        for (int i = 0; i < this.cal_ndays; ++i) {
            final int n = this.js[i];
            final float n2 = this.djs[i];
            final float n3 = 1.0f - n2;
            final int n4 = n + 1;
            final int n5 = n * this.MSTRIDE;
            final int n6 = n4 * this.MSTRIDE;
            int x = (int)(this.mpts[n5].x * n2 + this.mpts[n6].x * n3) - this.offs[i].x;
            int y = (int)(this.mpts[n5].y * n2 + this.mpts[n6].y * n3) - this.offs[i].y;
            if (b) {
                if (x < 0) {
                    x += rectangle.width;
                }
                if (y < 0) {
                    y += rectangle.height;
                }
                if (x > rectangle.width) {
                    x -= rectangle.width;
                }
                if (y > rectangle.height) {
                    y -= rectangle.height;
                }
            }
            this.pos[i].x = x;
            this.pos[i].y = y;
        }
    }
    
    public void calckitejustcols() {
        final long currentTimeMillis = System.currentTimeMillis();
        final long n = currentTimeMillis - this.cyclet;
        float n2 = n / 3000.0f;
        if (n > 3000L) {
            ++this.cycle;
            if (this.cycle >= this.cal_ndays) {
                this.cycle = 0;
            }
            this.cyclet = currentTimeMillis;
            n2 = 0.0f;
        }
        if (n2 > 1.0f) {
            n2 = 1.0f;
        }
        if (n2 < 0.0f) {
            n2 = 0.0f;
        }
        for (int i = 0; i < this.cal_ndays; ++i) {
            this.colch[i] = null;
            this.colch[i] = this.blend(this.cols[(this.cycle + i) % this.cal_ndays], this.cols[(this.cycle + i + 1) % this.cal_ndays], 1.0f - n2);
        }
    }
    
    public void calckiteposcols(final Rectangle rectangle, final boolean b) {
        this.calckitejustcols();
        this.calckitepos(rectangle, b);
    }
    
    public void dbg(final String str) {
        if (str == null) {
            this.di = 0;
        }
        System.out.println(this.di + ": " + str);
        ++this.di;
    }
    
    public synchronized void drawaskite(final Graphics graphics, final Rectangle rectangle) {
        graphics.setColor(Color.black);
        graphics.fillRect(0, 0, rectangle.width, rectangle.height);
        this.drawdecals(graphics, rectangle);
        this.calckiteposcols(rectangle, true);
        graphics.setFont(this.fn3);
        for (int i = 0; i < this.cal_ndays; ++i) {
            final int n = this.js[i];
            final float n2 = this.djs[i];
            final float n3 = 1.0f - n2;
            final int n4 = n + 1;
            final int n5 = n * this.MSTRIDE + this.MSTRIDE * 2 / 3;
            final int n6 = n4 * this.MSTRIDE + this.MSTRIDE * 2 / 3;
            int n7 = (int)(this.mpts[n5].x * n2 + this.mpts[n6].x * n3) - this.offs[i].x - this.txoff3[i];
            int n8 = (int)(this.mpts[n5].y * n2 + this.mpts[n6].y * n3) - this.offs[i].y;
            if (n7 < 0) {
                n7 += rectangle.width;
            }
            if (n8 < 0) {
                n8 += rectangle.height;
            }
            if (n7 > rectangle.width) {
                n7 -= rectangle.width;
            }
            if (n8 > rectangle.height) {
                n8 -= rectangle.height;
            }
            graphics.setColor(this.blend(this.colch[i], Color.black, 0.33f));
            graphics.drawString(this.cstr[i], n7, n8);
        }
        for (int j = 0; j < this.cal_ndays; ++j) {
            final int n9 = this.js[j];
            final float n10 = this.djs[j];
            final float n11 = 1.0f - n10;
            final int n12 = n9 + 1;
            final int n13 = n9 * this.MSTRIDE + this.MSTRIDE / 3;
            final int n14 = n12 * this.MSTRIDE + this.MSTRIDE / 3;
            int n15 = (int)(this.mpts[n13].x * n10 + this.mpts[n14].x * n11) - this.offs[j].x - this.txoff2[j];
            int n16 = (int)(this.mpts[n13].y * n10 + this.mpts[n14].y * n11) - this.offs[j].y;
            if (n15 < 0) {
                n15 += rectangle.width;
            }
            if (n16 < 0) {
                n16 += rectangle.height;
            }
            if (n15 > rectangle.width) {
                n15 -= rectangle.width;
            }
            if (n16 > rectangle.height) {
                n16 -= rectangle.height;
            }
            graphics.setColor(this.blend(this.colch[j], Color.black, 0.66f));
            graphics.drawString(this.cstr[j], n15, n16);
        }
        graphics.setFont(this.fn);
        for (int k = 0; k < this.cal_todate - 1; ++k) {
            graphics.setColor(this.colch[k]);
            graphics.drawString(this.cstr[k], this.pos[k].x - this.txoff[k], this.pos[k].y);
        }
        for (int l = this.cal_ndays - 1; l >= this.cal_todate - 1; --l) {
            if (l == this.cal_todate - 1) {
                graphics.setColor(Color.white);
                graphics.drawString(this.cstr[l], this.pos[l].x - this.txoff[l], this.pos[l].y);
                graphics.drawImage(this.mimg[this.cal_curmo], this.mopt.x, this.mopt.y, this);
            }
            else {
                graphics.setColor(this.colch[l]);
                graphics.drawString(this.cstr[l], this.pos[l].x - this.txoff[l], this.pos[l].y);
            }
        }
    }
    
    public boolean mouseDown(final Event event, final int n, final int n2) {
        this.bounds();
        if (!this.transittingp) {
            this.switchrequestp = true;
            this.switchstartt = System.currentTimeMillis();
            this.cyclet = this.switchstartt;
            this.cyclet2 = this.switchstartt;
            this.mpttick = -999L;
            ++this.mode;
            this.canyonreadyp = false;
            if (this.mode == 2) {
                this.mode = 0;
            }
        }
        return true;
    }
    
    public void drawdecals(final Graphics graphics, final Rectangle rectangle) {
        graphics.drawImage(this.shisim, 0, 0, this);
        graphics.drawImage(this.maedaim, rectangle.width - this.maedaimw + 6, rectangle.height - this.maedaimh - 2, this);
    }
    
    public synchronized void redraw(final Graphics graphics) {
        if (!this.paintcalledp) {
            return;
        }
        if (this.im == null) {
            return;
        }
        if (this.redp) {
            System.out.println("Redraw fault.");
            return;
        }
        this.redp = true;
        final Rectangle bounds = this.bounds();
        final Graphics gg = this.gg;
        final Date date = new Date();
        if (date.getHours() == 23 && date.getMinutes() == 59 && date.getSeconds() > 30) {
            this.updatedate();
        }
        final long currentTimeMillis = System.currentTimeMillis();
        if (this.switchrequestp) {
            this.switchrequestp = false;
            this.transittingp = true;
            this.calckiteposcols(bounds, false);
            this.calccanyonposcols(bounds);
            this.transitmx = super.mx;
            this.transitmy = super.my;
            System.out.println("Switch requested.");
        }
        if (currentTimeMillis - this.mpttick > 30L) {
            for (int i = this.MAXMPTS - 1; i > 0; --i) {
                this.mpts[i].x = this.mpts[i - 1].x;
                this.mpts[i].y = this.mpts[i - 1].y;
            }
            this.mpts[0].x = super.mx;
            this.mpts[0].y = super.my;
            this.mpttick = currentTimeMillis;
        }
        if (this.transittingp) {
            this.transit(this.getGraphics(), this.mode == 1, 500L);
            this.redp = false;
            return;
        }
        if (this.mpttick == -999L) {
            for (int j = 0; j < this.MAXMPTS; ++j) {
                this.mpts[j].x = super.mx;
                this.mpts[j].y = super.my;
            }
            this.mpttick = currentTimeMillis;
        }
        if (this.dmx == -999) {
            final int n = 0;
            this.dmy = n;
            this.dmx = n;
            this.mlx = super.mx;
            this.mly = super.my;
        }
        switch (this.mode) {
            case 0: {
                this.drawaskite(gg, bounds);
                break;
            }
            case 1: {
                this.drawascanyon(gg, bounds);
                break;
            }
            default: {
                this.drawaskite(gg, bounds);
                break;
            }
        }
        gg.setColor(Color.darkGray);
        gg.drawRect(0, 0, bounds.width - 1, bounds.height - 1);
        graphics.drawImage(this.im, 0, 0, this);
        this.dmx = super.mx - this.mlx;
        this.dmy = super.my - this.mly;
        this.mlx = super.mx;
        this.mly = super.my;
        this.redp = false;
    }
}
