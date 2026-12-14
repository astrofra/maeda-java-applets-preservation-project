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
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Random;

class cal5panel
extends IdlePanel {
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
    Point mopt = new Point(0, 0);
    Point mopt2 = new Point(0, 0);
    int cal_curd;
    int cal_curmo;
    int cal_curyr;
    int cal_todate;
    int cal_startday;
    int cal_bugfix;
    int cal_ndays;
    boolean switchrequestp = false;
    long switchstartt;
    int[] ndaysv = new int[]{31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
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
    boolean showmonthp = true;
    boolean winnavigatorp = false;
    int dmx = -999;
    int dmy = -999;
    int cycle;
    long cyclet;
    int cycle2;
    long cyclet2;
    int mlx;
    int mly;
    int MPTS = 10;
    int MSTRIDE;
    int MAXMPTS;
    Point[] mpts;
    long mpttick = -999L;
    long wavedelay = 25L;
    final int kdim = 32;
    Random ran = new Random();
    Image[] mimg;
    int mimgw;
    int mimgh;
    boolean paintcalledp = false;
    Graphics gg;
    boolean canyonreadyp = false;
    long wavewait = -1L;
    long lastshift = -1L;
    final long KITECYCLE = 3000L;
    boolean transittingp = false;
    int transitmx;
    int transitmy;
    int di;
    boolean redp = false;

    public Color blend(Color color, Color color2, float f) {
        int n;
        int n2;
        float f2 = color.getRed();
        float f3 = color.getGreen();
        float f4 = color.getBlue();
        float f5 = color2.getRed();
        float f6 = color2.getGreen();
        float f7 = color2.getBlue();
        int n3 = (int)(f2 * f + (1.0f - f) * f5);
        if (n3 < 0) {
            n3 = 0;
        }
        if (n3 > 255) {
            n3 = 255;
        }
        if ((n2 = (int)(f3 * f + (1.0f - f) * f6)) < 0) {
            n2 = 0;
        }
        if (n2 > 255) {
            n2 = 255;
        }
        if ((n = (int)(f4 * f + (1.0f - f) * f7)) < 0) {
            n = 0;
        }
        if (n > 255) {
            n = 255;
        }
        return new Color(n3, n2, n);
    }

    private int getDaysPerMonth(int n, int n2) {
        if (n == 1) {
            int n3 = 1900 + n2;
            int n4 = n3 % 4 == 0 ? (n3 % 100 == 0 && n3 % 400 != 0 ? 28 : 29) : 28;
            return n4;
        }
        return this.ndaysv[n];
    }

    public void updatedate() {
        Date date = new Date();
        Date date2 = new Date();
        this.bounds();
        Date date3 = new Date(date.getYear(), 11, 1);
        boolean bl = false;
        if (date3.getDate() == 2) {
            System.out.println("Registered strange bug");
            bl = true;
            this.cal_bugfix = -1;
        }
        System.out.println("Announcement: Today is " + date.getMonth() + "." + date.getDate() + "." + date.getDay());
        Date date4 = date;
        this.cal_curd = date2.getDay();
        this.cal_curmo = date2.getMonth();
        this.cal_todate = date2.getDate();
        date = new Date(date2.getYear(), this.cal_curmo, this.cal_bugfix + 1);
        this.cal_startday = date.getDay();
        this.cal_curyr = date.getYear();
        this.cal_ndays = this.getDaysPerMonth(this.cal_curmo, this.cal_curyr);
        int n = this.cal_curd;
        int n2 = (this.cal_startday + this.cal_todate - 1) / 7;
        System.out.println("Did date setting");
        int n3 = 0;
        int n4 = this.cal_startday;
        while (n3 < this.cal_ndays) {
            int n5 = n4 % 7;
            int n6 = n4 / 7;
            this.offs[n3] = new Point((n - n5) * 32, (n2 - n6) * 32);
            ++n3;
            ++n4;
        }
        n3 = 0;
        while (n3 < this.cal_ndays) {
            float f = this.offs[n3].x / 32;
            float f2 = this.offs[n3].y / 32;
            f *= f;
            f2 *= f2;
            float f3 = (float)Math.sqrt(f + f2);
            n4 = (int)f3;
            float f4 = f3 - (float)n4;
            this.js[n3] = n4;
            this.djs[n3] = f4;
            this.pos[n3] = new Point(0, 0);
            this.pos2[n3] = new Point(0, 0);
            this.cols[n3] = this.ran.nextFloat() > 0.5f ? this.blend(Color.orange, Color.red, this.ran.nextFloat()) : this.blend(Color.orange, Color.green, this.ran.nextFloat() * 0.5f + 0.5f);
            this.cstr[n3] = "" + (n3 + 1);
            ++n3;
        }
        n3 = 0;
        while (n3 < this.MAXMPTS) {
            this.mpts[n3] = new Point(this.mx, this.my);
            ++n3;
        }
    }

    public cal5panel(Applet applet) {
        boolean bl = false;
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
        String string = applet.getParameter("macspeed");
        bl = string != null;
        String string2 = applet.getParameter("winnavigator");
        boolean bl2 = this.winnavigatorp = string2 != null;
        if (bl) {
            System.out.println("Running with mac speedup.");
        }
        if (this.winnavigatorp) {
            System.out.println("Running with win navigator hack.");
        }
        this.app = applet;
        MediaTracker mediaTracker = new MediaTracker(this);
        this.maedaim = this.app.getImage(this.app.getCodeBase(), "ims/maeda.gif");
        mediaTracker.addImage(this.maedaim, 0);
        this.shisim = this.app.getImage(this.app.getCodeBase(), "ims/shiseido.gif");
        mediaTracker.addImage(this.shisim, 0);
        this.mimg = new Image[12];
        int n = 0;
        while (n < 12) {
            this.mimg[n] = this.app.getImage(this.app.getCodeBase(), "ims/m" + n + ".gif");
            mediaTracker.addImage(this.mimg[n], 0);
            ++n;
        }
        try {
            mediaTracker.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading shisim");
            return;
        }
        this.mimgw = this.mimg[0].getWidth(this.app);
        this.mimgh = this.mimg[0].getHeight(this.app);
        this.maedaimw = this.maedaim.getWidth(this.app);
        this.maedaimh = this.maedaim.getHeight(this.app);
        this.shisimw = this.shisim.getWidth(this.app);
        this.shisimh = this.shisim.getHeight(this.app);
        if (bl) {
            this.MSTRIDE = 3;
            this.wavedelay = 10L;
        } else {
            this.MSTRIDE = 6;
            this.wavedelay = 25L;
        }
        this.MAXMPTS = this.MSTRIDE * this.MPTS;
        this.mpts = new Point[this.MAXMPTS];
        System.out.println("Running as: " + (bl ? "mac" : "pc"));
        System.out.println("Faster runtime chosen over accurate screen wrapping.");
        this.updatedate();
        this.start();
    }

    public void buildfonts(Graphics graphics) {
        this.fsize = 24;
        this.fn2 = this.fn = graphics.getFont();
        this.fn3 = this.fn;
        this.fn = new Font("Helvetica", 1, this.fsize);
        this.fn2 = new Font("Helvetica", 1, 18);
        this.fn3 = new Font("Helvetica", 1, 12);
        graphics.setFont(this.fn);
        int n = 0;
        while (n < 31) {
            this.txoff[n] = graphics.getFontMetrics().stringWidth("" + (n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this.fn2);
        n = 0;
        while (n < 31) {
            this.txoff2[n] = graphics.getFontMetrics().stringWidth("" + (n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this.fn3);
        n = 0;
        while (n < 31) {
            this.txoff3[n] = graphics.getFontMetrics().stringWidth("" + (n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color.black);
        graphics.drawString("1234567890", 0, 0);
    }

    public void paint(Graphics graphics) {
        super.paint(graphics);
        Rectangle rectangle = this.bounds();
        if (this.paintcalledp) {
            return;
        }
        System.out.println("Paint registered at " + System.currentTimeMillis());
        if (this.im == null && rectangle.width > 0) {
            graphics.setColor(Color.black);
            graphics.fillRect(0, 0, rectangle.width, rectangle.height);
            System.out.println("Creating font tables, images.");
            this.im = this.createImage(rectangle.width, rectangle.height);
            this.gg = this.im.getGraphics();
            this.buildfonts(graphics);
        }
        this.paintcalledp = true;
    }

    public void calccanyonposcols(Rectangle rectangle) {
        float f;
        float f2 = (float)this.my / (float)rectangle.height;
        int n = rectangle.width / 2;
        if (f2 < 0.0f) {
            f2 = 0.0f;
        }
        if (f2 > 1.0f) {
            f2 = 1.0f;
        }
        int n2 = this.cal_ndays - 1;
        int n3 = this.cal_ndays - this.cal_todate;
        while (n2 >= this.cal_todate) {
            f = (float)((n3 + this.cycle2) % this.cal_ndays) / (float)this.cal_ndays;
            this.colch2[n2] = null;
            this.colch2[n2] = this.blend(this.blend(Color.blue, Color.cyan, f2), Color.white, f);
            this.pos2[n2].x = n - this.txoff[n2];
            this.pos2[n2].y = (rectangle.height - this.fsize - 40) * n2 / this.cal_ndays + this.fsize + 32;
            --n2;
            ++n3;
        }
        n2 = 0;
        n3 = this.cal_todate - 1;
        while (n2 < this.cal_todate) {
            f = (float)((n2 + this.cycle2) % this.cal_ndays) / (float)this.cal_ndays;
            this.colch2[n2] = null;
            this.colch2[n2] = this.blend(this.blend(Color.blue, Color.cyan, f2), Color.white, f);
            this.pos2[n2].x = n - this.txoff[n2];
            this.pos2[n2].y = (rectangle.height - this.fsize - 40) * n2 / this.cal_ndays + this.fsize + 32;
            ++n2;
            --n3;
        }
        this.mopt2.x = n - this.mimgw / 2;
        this.mopt2.y = rectangle.height - 16;
        this.canyonreadyp = true;
    }

    public synchronized void drawascanyon(Graphics graphics, Rectangle rectangle) {
        int n;
        int n2 = Math.abs(this.dmx) + 1;
        Math.abs(this.dmy);
        long l = System.currentTimeMillis();
        boolean bl = false;
        if (l - this.cyclet2 > this.wavedelay) {
            ++this.cycle2;
            bl = true;
            if (this.cycle2 > this.cal_ndays) {
                this.cycle2 = 0;
            }
            this.cyclet2 = l;
        }
        if (this.canyonreadyp) {
            n = this.cal_todate - 1;
            graphics.setColor(this.colch2[n]);
            graphics.setFont(this.fn);
            graphics.drawString(this.cstr[n], this.pos2[n].x, this.pos2[n].y);
        }
        graphics.setColor(Color.black);
        n = this.cal_todate - 1;
        graphics.fillRect(this.mopt2.x, this.mopt2.y, this.mimgw, this.mimgh);
        if (bl) {
            graphics.copyArea(n2, 0, rectangle.width / 2 - n2, rectangle.height, -n2, 0);
            graphics.copyArea(rectangle.width / 2, 0, rectangle.width / 2 - n2, rectangle.height, n2, 0);
        }
        graphics.drawImage(this.mimg[this.cal_curmo], this.mopt2.x, this.mopt2.y, this);
        this.drawdecals(graphics, rectangle);
        this.calccanyonposcols(rectangle);
        graphics.setFont(this.fn);
        n = 0;
        while (n < this.cal_todate - 1) {
            graphics.setFont(this.fn);
            graphics.setColor(this.colch2[n]);
            graphics.drawString(this.cstr[n], this.pos2[n].x, this.pos2[n].y);
            ++n;
        }
        n = this.cal_ndays - 1;
        while (n >= this.cal_todate) {
            graphics.setFont(this.fn);
            graphics.setColor(this.colch2[n]);
            graphics.drawString(this.cstr[n], this.pos2[n].x, this.pos2[n].y);
            --n;
        }
        graphics.setColor(Color.white);
        n = this.cal_todate - 1;
        graphics.drawString(this.cstr[n], this.pos2[n].x, this.pos2[n].y);
    }

    public void transit(Graphics graphics, boolean bl, long l) {
        Rectangle rectangle = this.bounds();
        Graphics graphics2 = this.gg;
        this.calckitepos(rectangle, false);
        Point[] pointArray = bl ? this.pos : this.pos2;
        Point[] pointArray2 = bl ? this.pos2 : this.pos;
        Color[] colorArray = bl ? this.colch : this.colch2;
        Color[] colorArray2 = bl ? this.colch2 : this.colch;
        Point point = bl ? this.mopt : this.mopt2;
        Point point2 = bl ? this.mopt2 : this.mopt;
        long l2 = this.switchstartt;
        graphics2.setFont(this.fn);
        graphics2.setColor(Color.white);
        long l3 = System.currentTimeMillis();
        if (l3 - l2 < l) {
            long l4;
            long l5;
            long l6 = l3 - l2;
            graphics2.setColor(Color.black);
            graphics2.fillRect(0, 0, rectangle.width, rectangle.height);
            this.drawdecals(graphics2, rectangle);
            graphics2.setColor(Color.white);
            int n = 0;
            while (n < this.cal_ndays) {
                l5 = pointArray2[n].x - pointArray[n].x;
                l4 = pointArray2[n].y - pointArray[n].y;
                graphics2.setColor(this.blend(colorArray2[n], colorArray[n], (float)l6 / (float)l));
                if (n == this.cal_todate - 1) {
                    graphics2.setColor(Color.white);
                }
                graphics2.drawString(this.cstr[n], pointArray[n].x + (int)(l6 * l6 * l5 / l / l), pointArray[n].y + (int)(l6 * l6 * l4 / l / l));
                ++n;
            }
            l5 = point2.x - point.x;
            l4 = point2.y - point.y;
            graphics2.drawImage(this.mimg[this.cal_curmo], point.x + (int)(l6 * l6 * l5 / l / l), point.y + (int)(l6 * l6 * l4 / l / l), this);
            graphics.drawImage(this.im, 0, 0, this);
            return;
        }
        Graphics graphics3 = this.gg;
        graphics3.setColor(Color.black);
        graphics3.fillRect(0, 0, rectangle.width, rectangle.height);
        this.cyclet = this.switchstartt;
        this.cyclet2 = this.switchstartt;
        this.mpttick = -999L;
        this.dmx = -999;
        this.transittingp = false;
    }

    public void calckitepos(Rectangle rectangle, boolean bl) {
        int n = 0;
        int n2 = 0;
        int n3 = this.cal_todate - 1;
        this.mopt.x = this.mx - this.txoff[n3] - this.mimgw - 3;
        this.mopt.y = this.my - this.mimgh + 2 - 1;
        n3 = 0;
        while (n3 < this.cal_ndays) {
            int n4 = this.js[n3];
            float f = this.djs[n3];
            float f2 = 1.0f - f;
            int n5 = n4 + 1;
            n = (int)((float)this.mpts[n4 *= this.MSTRIDE].x * f + (float)this.mpts[n5 *= this.MSTRIDE].x * f2) - this.offs[n3].x;
            n2 = (int)((float)this.mpts[n4].y * f + (float)this.mpts[n5].y * f2) - this.offs[n3].y;
            if (bl) {
                if (n < 0) {
                    n += rectangle.width;
                }
                if (n2 < 0) {
                    n2 += rectangle.height;
                }
                if (n > rectangle.width) {
                    n -= rectangle.width;
                }
                if (n2 > rectangle.height) {
                    n2 -= rectangle.height;
                }
            }
            this.pos[n3].x = n;
            this.pos[n3].y = n2;
            ++n3;
        }
    }

    public void calckitejustcols() {
        long l = System.currentTimeMillis();
        long l2 = l - this.cyclet;
        float f = (float)l2 / 3000.0f;
        if (l2 > 3000L) {
            ++this.cycle;
            if (this.cycle >= this.cal_ndays) {
                this.cycle = 0;
            }
            this.cyclet = l;
            f = 0.0f;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        if (f < 0.0f) {
            f = 0.0f;
        }
        int n = 0;
        while (n < this.cal_ndays) {
            this.colch[n] = null;
            this.colch[n] = this.blend(this.cols[(this.cycle + n) % this.cal_ndays], this.cols[(this.cycle + n + 1) % this.cal_ndays], 1.0f - f);
            ++n;
        }
    }

    public void calckiteposcols(Rectangle rectangle, boolean bl) {
        this.calckitejustcols();
        this.calckitepos(rectangle, bl);
    }

    public void dbg(String string) {
        if (string == null) {
            this.di = 0;
        }
        System.out.println(this.di + ": " + string);
        ++this.di;
    }

    public synchronized void drawaskite(Graphics graphics, Rectangle rectangle) {
        int n;
        int n2;
        int n3;
        float f;
        float f2;
        int n4;
        graphics.setColor(Color.black);
        graphics.fillRect(0, 0, rectangle.width, rectangle.height);
        this.drawdecals(graphics, rectangle);
        this.calckiteposcols(rectangle, true);
        graphics.setFont(this.fn3);
        int n5 = 0;
        while (n5 < this.cal_ndays) {
            n4 = this.js[n5];
            f2 = this.djs[n5];
            f = 1.0f - f2;
            n3 = n4 + 1;
            n4 = n4 * this.MSTRIDE + this.MSTRIDE * 2 / 3;
            n3 = n3 * this.MSTRIDE + this.MSTRIDE * 2 / 3;
            n2 = (int)((float)this.mpts[n4].x * f2 + (float)this.mpts[n3].x * f) - this.offs[n5].x - this.txoff3[n5];
            n = (int)((float)this.mpts[n4].y * f2 + (float)this.mpts[n3].y * f) - this.offs[n5].y;
            if (n2 < 0) {
                n2 += rectangle.width;
            }
            if (n < 0) {
                n += rectangle.height;
            }
            if (n2 > rectangle.width) {
                n2 -= rectangle.width;
            }
            if (n > rectangle.height) {
                n -= rectangle.height;
            }
            graphics.setColor(this.blend(this.colch[n5], Color.black, 0.33f));
            graphics.drawString(this.cstr[n5], n2, n);
            ++n5;
        }
        n5 = 0;
        while (n5 < this.cal_ndays) {
            n4 = this.js[n5];
            f2 = this.djs[n5];
            f = 1.0f - f2;
            n3 = n4 + 1;
            n4 = n4 * this.MSTRIDE + this.MSTRIDE / 3;
            n3 = n3 * this.MSTRIDE + this.MSTRIDE / 3;
            n2 = (int)((float)this.mpts[n4].x * f2 + (float)this.mpts[n3].x * f) - this.offs[n5].x - this.txoff2[n5];
            n = (int)((float)this.mpts[n4].y * f2 + (float)this.mpts[n3].y * f) - this.offs[n5].y;
            if (n2 < 0) {
                n2 += rectangle.width;
            }
            if (n < 0) {
                n += rectangle.height;
            }
            if (n2 > rectangle.width) {
                n2 -= rectangle.width;
            }
            if (n > rectangle.height) {
                n -= rectangle.height;
            }
            graphics.setColor(this.blend(this.colch[n5], Color.black, 0.66f));
            graphics.drawString(this.cstr[n5], n2, n);
            ++n5;
        }
        graphics.setFont(this.fn);
        n5 = 0;
        while (n5 < this.cal_todate - 1) {
            graphics.setColor(this.colch[n5]);
            graphics.drawString(this.cstr[n5], this.pos[n5].x - this.txoff[n5], this.pos[n5].y);
            ++n5;
        }
        n5 = this.cal_ndays - 1;
        while (n5 >= this.cal_todate - 1) {
            if (n5 == this.cal_todate - 1) {
                graphics.setColor(Color.white);
                graphics.drawString(this.cstr[n5], this.pos[n5].x - this.txoff[n5], this.pos[n5].y);
                graphics.drawImage(this.mimg[this.cal_curmo], this.mopt.x, this.mopt.y, this);
            } else {
                graphics.setColor(this.colch[n5]);
                graphics.drawString(this.cstr[n5], this.pos[n5].x - this.txoff[n5], this.pos[n5].y);
            }
            --n5;
        }
    }

    public boolean mouseDown(Event event, int n, int n2) {
        this.bounds();
        if (!this.transittingp) {
            this.switchrequestp = true;
            this.cyclet = this.switchstartt = System.currentTimeMillis();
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

    public void drawdecals(Graphics graphics, Rectangle rectangle) {
        graphics.drawImage(this.shisim, 0, 0, this);
        graphics.drawImage(this.maedaim, rectangle.width - this.maedaimw + 6, rectangle.height - this.maedaimh - 2, this);
    }

    public synchronized void redraw(Graphics graphics) {
        int n;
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
        Rectangle rectangle = this.bounds();
        Graphics graphics2 = this.gg;
        Date date = new Date();
        if (date.getHours() == 23 && date.getMinutes() == 59 && date.getSeconds() > 30) {
            this.updatedate();
        }
        long l = System.currentTimeMillis();
        if (this.switchrequestp) {
            this.switchrequestp = false;
            this.transittingp = true;
            this.calckiteposcols(rectangle, false);
            this.calccanyonposcols(rectangle);
            this.transitmx = this.mx;
            this.transitmy = this.my;
            System.out.println("Switch requested.");
        }
        if (l - this.mpttick > 30L) {
            n = this.MAXMPTS - 1;
            while (n > 0) {
                this.mpts[n].x = this.mpts[n - 1].x;
                this.mpts[n].y = this.mpts[n - 1].y;
                --n;
            }
            this.mpts[0].x = this.mx;
            this.mpts[0].y = this.my;
            this.mpttick = l;
        }
        if (this.transittingp) {
            this.transit(this.getGraphics(), this.mode == 1, 500L);
            this.redp = false;
            return;
        }
        if (this.mpttick == -999L) {
            n = 0;
            while (n < this.MAXMPTS) {
                this.mpts[n].x = this.mx;
                this.mpts[n].y = this.my;
                ++n;
            }
            this.mpttick = l;
        }
        if (this.dmx == -999) {
            this.dmy = 0;
            this.dmx = 0;
            this.mlx = this.mx;
            this.mly = this.my;
        }
        switch (this.mode) {
            case 0: {
                this.drawaskite(graphics2, rectangle);
                break;
            }
            case 1: {
                this.drawascanyon(graphics2, rectangle);
                break;
            }
            default: {
                this.drawaskite(graphics2, rectangle);
            }
        }
        graphics2.setColor(Color.darkGray);
        graphics2.drawRect(0, 0, rectangle.width - 1, rectangle.height - 1);
        graphics.drawImage(this.im, 0, 0, this);
        this.dmx = this.mx - this.mlx;
        this.dmy = this.my - this.mly;
        this.mlx = this.mx;
        this.mly = this.my;
        this.redp = false;
    }
}
