/*
 * Decompiled with CFR 0.152; desktop changes documented in documentation/fidelity.md.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Rectangle;
import java.util.Date;

public class cal1
extends DesktopApplet
implements Runnable {
    volatile Thread engine;
    Graphics cacheg;
    int cbl;
    int cbr;
    int cbt;
    int cbb;
    int cbw;
    int cbh;
    boolean paintcalledp = false;
    Image gw;
    long maxsc = 6220800L;
    int mx;
    int my;
    boolean mbutton = false;
    long TC;
    int ndays;
    int ddx = 6;
    int marg97x;
    int marg98y;
    int marg97y;
    int marg98x;
    long mmval;
    long mmvalfoc;
    long lastsctick = -1L;
    long lastsctick2 = -1L;
    long sccnt;
    double sccntval = 1.0;
    long sctickupdaterate = 100L;
    long transval;
    long maxdisp;
    int maxdisplayfontsize = 72;
    boolean i_am_a_macp = false;
    String[] stmo = new String[]{"JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"};
    int[] stmo_lens = new int[12];
    long[] dimo = new long[]{31L, 28L, 31L, 30L, 31L, 30L, 31L, 31L, 30L, 31L, 30L, 31L};
    String[] stdy = new String[31];
    int[] stdy_lens = new int[31];
    long[] dimc = new long[12];
    String[] sthr = new String[24];
    int[] sthr_lens = new int[24];
    String[] stmin = new String[60];
    int[] stmin_lens = new int[60];
    String[] stnum = new String[15];
    int[] stnum_lens = new int[15];
    String[] stsp = new String[4];
    int[] stsp_lens = new int[4];
    long elem_sec = 60L;
    long elem_min = 60L * this.elem_sec;
    long elem_hr = 60L * this.elem_min;
    long elem_day = 24L * this.elem_hr;
    long cursecval;
    long curminval;
    long curhrval;
    long curdyval;
    long curmoval;
    int dayfudge;
    String styearstart;
    String styearend;
    int styearstart_len = -1;
    int styearend_len = -1;
    boolean macpatchonp = true;
    long incs_persec = 20L;
    long maxsccnt = 1000L;
    int maxscum = 3;
    int[] steps = new int[]{150, 250, 350, 450};
    long[] stepscum = new long[4];
    boolean istep = false;
    Image shisim;
    int shisimw;
    int shisimh;
    int shisimdx;
    int shisimdy;
    Image maedaim;
    int maedaimw;
    int maedaimh;
    long basetypesize = 10L;
    long scn = 1L;
    long focusval;

    public void start() {
        if (this.engine == null) {
            this.engine = new Thread(this);
            this.engine.start();
            this.engine.setPriority(10);
        }
    }

    public void stop() {
        Thread thread = this.engine;
        this.engine = null;
        if (thread != null) {
            thread.interrupt();
        }
    }

    public void run() {
        Thread thread = Thread.currentThread();
        while (this.engine == thread) {
            try {
                java.awt.EventQueue.invokeAndWait(() -> {
                    if (this.engine != thread) {
                        return;
                    }
                    this.TC = System.currentTimeMillis();
                    if (this.paintcalledp) {
                        this.calccurvals();
                        this.redraw();
                    }
                });
                Thread.sleep(30L);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            }
            catch (java.lang.reflect.InvocationTargetException exception) {
                this.stop();
                throw new IllegalStateException("Calendar update failed", exception.getCause());
            }
        }
    }

    public void cachestrlens(Graphics graphics) {
        graphics.setFont(new Font("Helvetica", 0, this.maxdisplayfontsize));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        this.stsp[0] = "am";
        this.stsp[1] = "pm";
        this.stsp[2] = "HAPPY NEW YEAR";
        int n = 0;
        while (n < 3) {
            this.stsp_lens[n] = fontMetrics.stringWidth(this.stsp[n]);
            ++n;
        }
        n = 0;
        while (n < 12) {
            this.stmo_lens[n] = fontMetrics.stringWidth(this.stmo[n]);
            ++n;
        }
        n = 0;
        while (n < 31) {
            this.stdy[n] = "/" + (n + 1);
            this.stdy_lens[n] = fontMetrics.stringWidth(this.stdy[n]);
            ++n;
        }
        n = 0;
        while (n < 24) {
            this.sthr[n] = "" + n % 12;
            if (n % 12 == 0) {
                this.sthr[n] = "12";
            }
            this.sthr[n] = " " + this.sthr[n];
            this.sthr_lens[n] = fontMetrics.stringWidth(this.sthr[n]);
            ++n;
        }
        n = 0;
        while (n < 60) {
            this.stmin[n] = (n < 10 ? "0" : "") + n;
            this.stmin[n] = ":" + this.stmin[n];
            this.stmin_lens[n] = fontMetrics.stringWidth(this.stmin[n]);
            ++n;
        }
        n = 0;
        while (n < 15) {
            this.stnum[n] = "" + (n + 1);
            this.stnum_lens[n] = fontMetrics.stringWidth(this.stnum[n]);
            ++n;
        }
    }

    public void calccurvals() {
        Date date = new Date();
        this.curmoval = date.getMonth();
        this.curdyval = (long)(date.getDate() - this.dayfudge) + this.dimc[(int)this.curmoval] - 1L;
        this.curhrval = date.getHours();
        this.curminval = date.getMinutes();
        this.cursecval = date.getSeconds();
        this.curdyval *= this.elem_day;
        this.curhrval = this.curdyval + this.curhrval * this.elem_hr;
        this.curminval = this.curhrval + this.curminval * this.elem_min;
        this.cursecval = this.curminval + this.cursecval * this.elem_sec;
    }

    public void calcfeb() {
        int n;
        int n2;
        Date date = new Date();
        Date date2 = new Date(date.getYear(), 11, 1);
        if (date2.getDate() == 2) {
            System.out.println("Found mac date problem but am not compensating...");
            this.dayfudge = 0;
        }
        int n3 = (n2 = 1900 + (n = date.getYear())) % 4 == 0 ? (n2 % 100 == 0 && n2 % 400 != 0 ? 28 : 29) : 28;
        this.dimo[1] = n3;
        int n4 = 0;
        this.ndays = 0;
        while (n4 < 12) {
            this.ndays = (int)((long)this.ndays + this.dimo[n4]);
            ++n4;
        }
        long l = 0L;
        n4 = 0;
        while (n4 < 12) {
            this.dimc[n4] = l;
            l += this.dimo[n4];
            ++n4;
        }
        this.styearstart = "" + (1900 + n);
        this.styearend = "" + (1900 + n + 1);
        ++this.ndays;
        this.marg97y = (this.cbh - this.ndays) / 2;
        this.marg97x = this.cbw - this.ndays;
        this.marg97x = this.cbw - this.cbh + this.marg97y;
        this.marg98x = 0;
        this.marg98y = (this.cbh - this.ndays) / 2;
        this.maxdisp = this.elem_day * (long)(this.ndays - 1);
    }

    public void initpaints() {
        if (this.paintcalledp) {
            return;
        }
        this.paintcalledp = true;
        if (this.gw != null) {
            return;
        }
        this.cbl = 0;
        this.cbr = 460;
        this.cbw = 460;
        this.cbh = 400;
        this.cbt = 0;
        this.cbb = this.cbh;
        this.gw = this.createImage(this.cbw, this.cbh);
        this.calcfeb();
        Graphics graphics = this.gw.getGraphics();
        this.cachestrlens(graphics);
        graphics.dispose();
        this.lastsctick = -1L;
        long l = this.dimc[10];
        long l2 = this.elem_day;
        long l3 = (l * l2 - 10000000L) * this.maxsc / this.elem_day + 200L;
        System.out.println("Check sum is " + l3 + " versus an expected " + 1879123400);
        System.out.println("Mac patch is " + (this.macpatchonp ? "ON" : "OFF"));
        if (l3 == 1879123400L) {
            System.out.println("I am a windows machine, no need for patch.");
            return;
        }
        if (!this.macpatchonp) {
            System.out.println("I will pretend I'm a windows machine and live dangerously.");
            return;
        }
        System.out.println("I am a macOS machine; loading patch...");
        this.maxsc = 1728L;
        this.maxscum = 1;
        this.i_am_a_macp = true;
        System.out.println("Done.");
    }

    public long magicfun(long l) {
        long l2;
        int n;
        long l3;
        if (!this.istep) {
            l3 = 0L;
            n = 0;
            while (n < 4) {
                this.stepscum[n] = l3 += (long)this.steps[n];
                ++n;
            }
            this.maxsccnt = l3;
            this.istep = true;
        }
        l3 = 1L;
        long l4 = -1L;
        int n2 = 0;
        long l5 = 0L;
        n = 0;
        while (n < 4) {
            if (l < this.stepscum[n]) {
                l4 = l - l5;
                n2 = n;
                l3 = this.steps[n];
                break;
            }
            l5 = this.stepscum[n];
            ++n;
        }
        switch (n2) {
            case 0: {
                l2 = 71L * l4 / l3 + 1L;
                break;
            }
            case 1: {
                l2 = 1656L * l4 / l3 + 72L;
                break;
            }
            case 2: {
                l2 = 101952L * l4 / l3 + 1728L;
                break;
            }
            case 3: {
                l2 = 6117120L * l4 / l3 + 103680L;
                break;
            }
            default: {
                l2 = 6220800L;
            }
        }
        return l2;
    }

    public void redraw() {
        int n;
        int n2;
        long l;
        long l2;
        if (this.gw == null) {
            return;
        }
        if (this.mbutton) {
            if (this.sccnt == 0L) {
                this.focusval = this.mmval * this.elem_day;
                this.mmvalfoc = this.mmval;
            } else {
                l2 = this.focusval - this.mmvalfoc * this.elem_day / this.scn;
                this.focusval = l = this.mmval * this.elem_day / this.scn + l2;
                this.mmvalfoc = this.mmval;
            }
            l2 = this.TC - this.lastsctick;
            long l3 = this.incs_persec * l2 / 1000L;
            if (l3 >= 1L) {
                this.lastsctick += 1000L * l3 / this.incs_persec;
            } else {
                return;
            }
            this.sccnt += l3;
            this.scn = this.magicfun(this.sccnt);
            if (this.maxsccnt <= this.sccnt) {
                this.scn = this.maxsc;
                this.sccnt = this.maxsccnt;
            } else if (this.scn >= this.maxsc) {
                this.sccnt = this.stepscum[this.maxscum];
            }
        } else {
            if (this.sccnt <= 0L) {
                this.focusval = this.mmval * this.elem_day;
                this.mmvalfoc = this.mmval;
                this.sccnt = 0L;
            }
            if (this.lastsctick2 == -1L) {
                this.lastsctick2 = this.TC;
            } else {
                l2 = this.TC - this.lastsctick2;
                long l4 = this.incs_persec * l2 / 1000L;
                if (l4 >= 1L) {
                    this.lastsctick2 += 1000L * l4 / this.incs_persec;
                } else {
                    return;
                }
                this.sccnt -= l4;
                if (this.sccnt < 0L) {
                    this.sccnt = 0L;
                }
                this.scn = this.magicfun(this.sccnt);
            }
            if (this.sccnt < (long)this.steps[0]) {
                l2 = this.focusval - this.mmvalfoc * this.elem_day / this.scn;
                l = this.focusval - this.mmvalfoc * this.elem_day;
                if (l2 > 0L) {
                    if (l < 0L) {
                        this.focusval += l / (this.sccnt + 1L);
                        this.mmvalfoc = (this.focusval - l2) * this.scn / this.elem_day;
                    } else if (l > 0L) {
                        this.focusval += l / (this.sccnt + 1L);
                        this.mmvalfoc = (this.focusval - l2) * this.scn / this.elem_day;
                    }
                }
            }
        }
        Graphics graphics = this.gw.getGraphics();
        graphics.setColor(Color.black);
        graphics.fillRect(0, 0, this.cbw, this.cbh);
        graphics.drawImage(this.shisim, this.cbw - this.shisimw - this.shisimdx, this.cbh - this.shisimdy - this.shisimh, this);
        if (this.sccnt < 48L) {
            graphics.drawImage(this.maedaim, this.cbw - this.maedaimw - 2 + (int)this.sccnt, 14 - (int)this.sccnt, this);
        }
        graphics.setColor(Color.lightGray);
        graphics.setFont(new Font("Helvetica", 0, 15));
        graphics.drawString(this.scn + "X", 3, 16);
        if (this.scn >= this.maxsc) {
            graphics.drawString(" (MAX)", graphics.getFontMetrics().stringWidth(this.scn + "X") + 3, 16);
        }
        if ((n2 = this.mx) < this.marg97x - this.marg97y) {
            n2 = this.marg97x - this.marg97y;
        }
        if ((n = ((n2 -= this.marg97x + this.marg97y) + (this.cbh - this.my)) / 2) < 0) {
            n = 0;
            this.focusval -= this.elem_day / this.scn;
            System.out.println(this.TC + "adj ");
        }
        if (n >= this.ndays - 1) {
            n = this.ndays - 1;
            this.focusval += this.elem_day / this.scn;
            System.out.println(this.TC + "2adj ");
        }
        if (this.focusval < 0L) {
            this.focusval = 0L;
        }
        if (this.focusval > this.maxdisp) {
            this.focusval = this.maxdisp;
        }
        graphics.setColor(Color.red);
        graphics.drawLine(this.marg97x + n + this.ddx + 1, this.cbh - n - this.ddx + 1 - this.marg98y, this.marg97x + n - this.ddx + 1, this.cbh - (n - this.ddx) + 1 - this.marg98y);
        graphics.drawLine(n + this.ddx + 2 + this.marg97x, this.cbh - n - this.ddx + 1 - this.marg98y, n - this.ddx + 2 + this.marg97x, this.cbh - (n - this.ddx) + 1 - this.marg98y);
        graphics.drawLine(n + 1 + this.marg97x, this.cbh - n + 1 - this.marg98y, n + this.ddx + 1 + this.marg97x, this.cbh - n + 1 - this.marg98y);
        this.drawdisp(graphics);
        this.mmval = n;
        graphics.setColor(Color.white);
        graphics.setFont(new Font("Helvetica", 0, 12));
        if (this.styearstart_len < 0) {
            this.styearstart_len = graphics.getFontMetrics().stringWidth(this.styearstart);
            this.styearend_len = graphics.getFontMetrics().stringWidth(this.styearend);
        }
        graphics.drawString(this.styearstart, this.cbl + this.marg97x - this.styearstart_len, this.cbb - 4);
        graphics.drawString(this.styearend, this.cbr - this.styearend_len - this.marg98y, this.cbt + this.marg98y);
        graphics.dispose();
        this.repaint();
    }

    public String[][] getParameterInfo() {
        String[][] stringArray = new String[][]{{"macpatch", "string", "mp"}};
        return stringArray;
    }

    public void init() {
        super.init();
        String string = this.getParameter("macpatch");
        this.macpatchonp = string == null ? true : string.compareTo("true") == 0;
        this.shisim = this.getImage(this.getCodeBase(), "shiseido.gif");
        MediaTracker mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.shisim, 0);
        try {
            mediaTracker.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading shisim");
            return;
        }
        this.maedaim = this.getImage(this.getCodeBase(), "maeda.gif");
        mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.maedaim, 0);
        try {
            mediaTracker.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading maedaim");
            return;
        }
        this.maedaimw = this.maedaim.getWidth(this);
        this.maedaimh = this.maedaim.getHeight(this);
        this.shisimw = this.shisim.getWidth(this);
        this.shisimh = this.shisim.getHeight(this);
        this.shisimdx = 4;
        this.shisimdy = 3;
        this.initpaints();
        this.start();
    }

    public void drawrefline(Graphics graphics) {
        graphics.drawLine(this.cbl + this.marg97x, this.cbh - this.marg97y, this.cbr, 0);
    }

    public void drawtick(Graphics graphics, int n) {
        graphics.drawLine(this.marg97x + n, this.cbh - (this.marg97y + n), this.marg97x + n + 1, this.cbh - (this.marg97y + n));
    }

    public void drawdisp(Graphics graphics) {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        long l;
        int n7;
        long l2 = this.focusval - this.mmvalfoc * this.elem_day / this.scn;
        int n8 = this.maxdisplayfontsize;
        int n9 = 0;
        while (n9 < 11) {
            if (this.dimc[n9 + 1] * this.elem_day > l2) break;
            ++n9;
        }
        int n10 = n9;
        long l3 = this.dimc[n10] * this.elem_day;
        int n11 = (int)(this.elem_day * this.scn / this.elem_day);
        n9 = 0;
        while ((long)n9 < this.dimo[n10] - 1L) {
            if (((long)(n9 + 1) + this.dimc[n10]) * this.elem_day > l2) break;
            ++n9;
        }
        int n12 = n9;
        long l4 = (long)n12 * this.elem_day + l3;
        int n13 = (int)(this.elem_hr * this.scn / this.elem_day);
        long l5 = l4;
        while (l5 < l2) {
            l5 += this.elem_hr;
        }
        if ((l5 -= this.elem_hr) < 0L) {
            l5 = 0L;
        }
        int n14 = (int)(this.elem_min * this.scn / this.elem_day);
        long l6 = l5;
        while (l6 < l2) {
            l6 += this.elem_min;
        }
        if ((l6 -= this.elem_min) < 0L) {
            l6 = 0L;
        }
        int n15 = (int)(this.elem_sec * this.scn / this.elem_day);
        long l7 = l6;
        while (l7 < l2) {
            l7 += this.elem_sec;
        }
        if ((l7 -= this.elem_sec) < 0L) {
            l7 = 0L;
        }
        int n16 = n7 = Math.min(n15, n8);
        graphics.setFont(new Font("Helvetica", 0, n7));
        int n17 = n7 * 127 / n8 + 128;
        Color color = new Color(n17, n17, n17);
        graphics.setColor(color);
        if (n15 > 1 && !this.i_am_a_macp) {
            l = l7;
            while ((n6 = (int)((l - this.focusval) * this.scn / this.elem_day + this.mmvalfoc)) <= this.ndays) {
                if (l == this.cursecval) {
                    graphics.setColor(Color.red);
                }
                this.drawtick(graphics, n6);
                n9 = (int)(l / this.elem_sec % 60L);
                n5 = n6 + this.marg97x;
                n4 = n5 - this.stmin_lens[n9] * n7 / 72;
                n3 = this.cbh - (this.marg97y + n6);
                if (n16 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this.stmin[n9], n4, n3);
                }
                if (l == this.cursecval) {
                    graphics.setColor(color);
                }
                l += this.elem_sec;
                if (n6 < this.ndays) continue;
                break;
            }
        } else {
            this.drawrefline(graphics);
            n6 = (int)((this.cursecval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            graphics.setColor(Color.red);
            this.drawtick(graphics, n6);
        }
        int n18 = n7 = Math.min(n8, n14);
        graphics.setFont(new Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = new Color(n17, n17, n17);
        graphics.setColor(color);
        if (n14 > 1) {
            l = l6;
            while ((n6 = (int)((l - this.focusval) * this.scn / this.elem_day + this.mmvalfoc)) <= this.ndays) {
                this.drawtick(graphics, n6);
                n9 = (int)(l / this.elem_min % 60L);
                n2 = (int)(l / this.elem_hr % 24L);
                n = this.stmin_lens[n9] * n7 / 72 + this.stmin_lens[0] * n16 / 72;
                n5 = n6 + this.marg97x;
                n4 = n5 - n;
                n3 = this.cbh - (this.marg97y + n6);
                if (l == this.curminval) {
                    graphics.setColor(Color.red);
                }
                if (n18 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this.stmin[n9], n4, n3);
                    graphics.drawString(this.sthr[n2], n4 - this.sthr_lens[n2] * n7 / 72, n3);
                    graphics.drawString(this.stsp[n2 >= 12 ? 1 : 0], n5, n3);
                }
                if (l == this.curminval) {
                    graphics.setColor(color);
                }
                l += this.elem_min;
                if (n6 < this.ndays) continue;
                break;
            }
        } else {
            this.drawrefline(graphics);
            graphics.setColor(Color.red);
            n6 = (int)((this.curminval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            this.drawtick(graphics, n6);
        }
        int n19 = n7 = Math.min(n8, n13);
        graphics.setFont(new Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = new Color(n17, n17, n17);
        graphics.setColor(color);
        if (n13 > 1) {
            l = l5;
            while ((n6 = (int)((l - this.focusval) * this.scn / this.elem_day + this.mmvalfoc)) <= this.ndays) {
                this.drawtick(graphics, n6);
                n9 = (int)(l / this.elem_hr % 24L);
                n5 = n6 + this.marg97x;
                n = this.stmin_lens[0] * n18 / 72 + this.stmin_lens[0] * n16 / 72;
                n4 = n5 - this.sthr_lens[n9] * n7 / 72 - n;
                n3 = this.cbh - (this.marg97y + n6);
                if (l == this.curhrval) {
                    graphics.setColor(Color.red);
                }
                if (n19 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this.sthr[n9], n4, n3);
                }
                graphics.drawString(this.stsp[n9 >= 12 ? 1 : 0], n5, n3);
                if (l == this.curhrval) {
                    graphics.setColor(color);
                }
                l += this.elem_hr;
                if (n6 < this.ndays) continue;
                break;
            }
        } else {
            this.drawrefline(graphics);
            n6 = (int)((this.curhrval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            graphics.setColor(Color.red);
            this.drawtick(graphics, n6);
        }
        int n20 = n7 = Math.min(n8, n11);
        graphics.setFont(new Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = new Color(n17, n17, n17);
        graphics.setColor(color);
        n9 = n10;
        n2 = 0;
        l = this.elem_day * this.dimc[n9];
        while (l < l4) {
            l += this.elem_day;
            ++n2;
        }
        if (n11 > 1) {
            long l8 = l4;
            while ((n6 = (int)((l8 - this.focusval) * this.scn / this.elem_day + this.mmvalfoc)) <= this.ndays) {
                n3 = this.cbh - (this.marg97y + n6);
                if (l8 == this.curdyval) {
                    graphics.setColor(Color.red);
                }
                this.drawtick(graphics, n6);
                n = this.sthr_lens[0] * n19 / 72 + this.stmin_lens[0] * n18 / 72 + this.stmin_lens[0] * n16 / 72;
                int n21 = this.stnum_lens[n9] * n7 / 72;
                n4 = n6 + this.marg97x - this.stdy_lens[n2] * n7 / 72 - n;
                if (n20 < 5) {
                    graphics.drawLine(n6 + this.marg97x, n3, n4, n3);
                } else {
                    graphics.drawString(this.stdy[n2], n4, n3);
                }
                if (n2 > 0) {
                    graphics.drawString(this.stnum[n9], n4 - n21, n3);
                }
                if (l8 == this.curdyval) {
                    graphics.setColor(color);
                }
                l8 += this.elem_day;
                if ((long)(++n2) >= this.dimo[n9]) {
                    n2 = 0;
                    if (++n9 >= 12) break;
                }
                if (n6 < this.ndays) continue;
                break;
            }
        } else {
            this.drawrefline(graphics);
            graphics.setColor(Color.red);
            n6 = (int)((this.curdyval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            this.drawtick(graphics, n6);
        }
        n7 = Math.min(n8, 11 + (int)this.scn);
        graphics.setFont(new Font("Helvetica", 0, n7));
        color = Color.white;
        graphics.setColor(color);
        n9 = n10;
        while (n9 < 12) {
            n6 = (int)((this.dimc[n9] * this.elem_day - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            if (n6 > this.ndays) break;
            if ((long)n9 == this.curmoval) {
                graphics.setColor(Color.red);
            }
            this.drawtick(graphics, n6);
            n = this.stdy_lens[0] * n20 / 72 + this.sthr_lens[0] * n19 / 72 + this.stmin_lens[0] * n18 / 72 + this.stmin_lens[0] * n16 / 72;
            graphics.drawString(this.stmo[n9], n6 + this.marg97x - (this.stmo_lens[n9] * n7 / 72 + n), this.cbh - (this.marg97y + n6));
            if ((long)n9 == this.curmoval) {
                graphics.setColor(color);
            }
            ++n9;
        }
    }

    public void paint(Graphics graphics) {
        if (this.gw != null) {
            graphics.drawImage(this.gw, 0, 0, this);
        }
    }

    public boolean handleEvent(Event event) {
        switch (event.id) {
            case 503: 
            case 506: {
                this.mx = event.x;
                this.my = event.y;
                return true;
            }
            case 501: {
                if (this.lastsctick == -1L) {
                    this.lastsctick = System.currentTimeMillis();
                } else {
                    this.lastsctick2 = -1L;
                }
            }
            case 502: {
                if (event.id == 502) {
                    this.lastsctick = -1L;
                    this.lastsctick2 = -1L;
                }
                this.mx = event.x;
                this.my = event.y;
                boolean bl = this.mbutton = event.id == 501;
                if (event.id == 501) {
                    Rectangle rectangle = this.getBounds();
                    if (this.cbh != rectangle.height || this.cbw != rectangle.width) {
                        this.repaint();
                    }
                }
                return true;
            }
        }
        return super.handleEvent(event);
    }
}
