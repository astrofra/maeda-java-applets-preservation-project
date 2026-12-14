import java.awt.Rectangle;
import java.awt.Event;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.util.Date;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Image;
import java.awt.Graphics;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class cal1 extends Applet implements Runnable
{
    Thread engine;
    Graphics cacheg;
    int cbl;
    int cbr;
    int cbt;
    int cbb;
    int cbw;
    int cbh;
    boolean paintcalledp;
    Image gw;
    long maxsc;
    int mx;
    int my;
    boolean mbutton;
    long TC;
    int ndays;
    int ddx;
    int marg97x;
    int marg98y;
    int marg97y;
    int marg98x;
    long mmval;
    long mmvalfoc;
    long lastsctick;
    long lastsctick2;
    long sccnt;
    double sccntval;
    long sctickupdaterate;
    long transval;
    long maxdisp;
    int maxdisplayfontsize;
    boolean i_am_a_macp;
    String[] stmo;
    int[] stmo_lens;
    long[] dimo;
    String[] stdy;
    int[] stdy_lens;
    long[] dimc;
    String[] sthr;
    int[] sthr_lens;
    String[] stmin;
    int[] stmin_lens;
    String[] stnum;
    int[] stnum_lens;
    String[] stsp;
    int[] stsp_lens;
    long elem_sec;
    long elem_min;
    long elem_hr;
    long elem_day;
    long cursecval;
    long curminval;
    long curhrval;
    long curdyval;
    long curmoval;
    int dayfudge;
    String styearstart;
    String styearend;
    int styearstart_len;
    int styearend_len;
    boolean macpatchonp;
    long incs_persec;
    long maxsccnt;
    int maxscum;
    int[] steps;
    long[] stepscum;
    boolean istep;
    Image shisim;
    int shisimw;
    int shisimh;
    int shisimdx;
    int shisimdy;
    Image maedaim;
    int maedaimw;
    int maedaimh;
    long basetypesize;
    long scn;
    long focusval;
    
    public void start() {
        if (this.engine == null) {
            (this.engine = new Thread(this)).start();
            this.engine.setPriority(10);
        }
    }
    
    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }
    
    public void run() {
        while (true) {
            this.TC = System.currentTimeMillis();
            if (this.paintcalledp) {
                this.calccurvals();
                this.redraw();
            }
            try {
                Thread.sleep(30L);
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public void cachestrlens(final Graphics graphics) {
        graphics.setFont(new Font("Helvetica", 0, this.maxdisplayfontsize));
        final FontMetrics fontMetrics = graphics.getFontMetrics();
        this.stsp[0] = "am";
        this.stsp[1] = "pm";
        this.stsp[2] = "HAPPY NEW YEAR";
        for (int i = 0; i < 3; ++i) {
            this.stsp_lens[i] = fontMetrics.stringWidth(this.stsp[i]);
        }
        for (int j = 0; j < 12; ++j) {
            this.stmo_lens[j] = fontMetrics.stringWidth(this.stmo[j]);
        }
        for (int k = 0; k < 31; ++k) {
            this.stdy[k] = "/" + (k + 1);
            this.stdy_lens[k] = fontMetrics.stringWidth(this.stdy[k]);
        }
        for (int l = 0; l < 24; ++l) {
            this.sthr[l] = "" + l % 12;
            if (l % 12 == 0) {
                this.sthr[l] = "12";
            }
            this.sthr[l] = " " + this.sthr[l];
            this.sthr_lens[l] = fontMetrics.stringWidth(this.sthr[l]);
        }
        for (int m = 0; m < 60; ++m) {
            this.stmin[m] = ((m < 10) ? "0" : "") + m;
            this.stmin[m] = ":" + this.stmin[m];
            this.stmin_lens[m] = fontMetrics.stringWidth(this.stmin[m]);
        }
        for (int n = 0; n < 15; ++n) {
            this.stnum[n] = "" + (n + 1);
            this.stnum_lens[n] = fontMetrics.stringWidth(this.stnum[n]);
        }
    }
    
    public void calccurvals() {
        final Date date = new Date();
        this.curmoval = date.getMonth();
        this.curdyval = date.getDate() - this.dayfudge + this.dimc[(int)this.curmoval] - 1L;
        this.curhrval = date.getHours();
        this.curminval = date.getMinutes();
        this.cursecval = date.getSeconds();
        this.curdyval *= this.elem_day;
        this.curhrval = this.curdyval + this.curhrval * this.elem_hr;
        this.curminval = this.curhrval + this.curminval * this.elem_min;
        this.cursecval = this.curminval + this.cursecval * this.elem_sec;
    }
    
    public void calcfeb() {
        final Date date = new Date();
        if (new Date(date.getYear(), 11, 1).getDate() == 2) {
            System.out.println("Found mac date problem but am not compensating...");
            this.dayfudge = 0;
        }
        final int year = date.getYear();
        final int n = 1900 + year;
        int n2;
        if (n % 4 == 0) {
            if (n % 100 == 0 && n % 400 != 0) {
                n2 = 28;
            }
            else {
                n2 = 29;
            }
        }
        else {
            n2 = 28;
        }
        this.dimo[1] = n2;
        int i = 0;
        this.ndays = 0;
        while (i < 12) {
            this.ndays += (int)this.dimo[i];
            ++i;
        }
        long n3 = 0L;
        for (int j = 0; j < 12; ++j) {
            this.dimc[j] = n3;
            n3 += this.dimo[j];
        }
        this.styearstart = "" + (1900 + year);
        this.styearend = "" + (1900 + year + 1);
        ++this.ndays;
        this.marg97y = (this.cbh - this.ndays) / 2;
        this.marg97x = this.cbw - this.ndays;
        this.marg97x = this.cbw - this.cbh + this.marg97y;
        this.marg98x = 0;
        this.marg98y = (this.cbh - this.ndays) / 2;
        this.maxdisp = this.elem_day * (this.ndays - 1);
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
        this.cachestrlens(this.gw.getGraphics());
        this.lastsctick = -1L;
        final long lng = (this.dimc[10] * this.elem_day - 10000000L) * this.maxsc / this.elem_day + 200L;
        System.out.println("Check sum is " + lng + " versus an expected " + 1879123400);
        System.out.println("Mac patch is " + (this.macpatchonp ? "ON" : "OFF"));
        if (lng == 1879123400L) {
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
    
    public long magicfun(final long n) {
        if (!this.istep) {
            long maxsccnt = 0L;
            for (int i = 0; i < 4; ++i) {
                maxsccnt += this.steps[i];
                this.stepscum[i] = maxsccnt;
            }
            this.maxsccnt = maxsccnt;
            this.istep = true;
        }
        long n2 = 1L;
        long n3 = -1L;
        int n4 = 0;
        long n5 = 0L;
        for (int j = 0; j < 4; ++j) {
            if (n < this.stepscum[j]) {
                n3 = n - n5;
                n4 = j;
                n2 = this.steps[j];
                break;
            }
            n5 = this.stepscum[j];
        }
        long n6 = 0L;
        switch (n4) {
            case 0: {
                n6 = 71L * n3 / n2 + 1L;
                break;
            }
            case 1: {
                n6 = 1656L * n3 / n2 + 72L;
                break;
            }
            case 2: {
                n6 = 101952L * n3 / n2 + 1728L;
                break;
            }
            case 3: {
                n6 = 6117120L * n3 / n2 + 103680L;
                break;
            }
            default: {
                n6 = 6220800L;
                break;
            }
        }
        return n6;
    }
    
    public void redraw() {
        if (this.gw == null) {
            return;
        }
        if (this.cacheg == null) {
            return;
        }
        if (this.mbutton) {
            if (this.sccnt == 0L) {
                this.focusval = this.mmval * this.elem_day;
                this.mmvalfoc = this.mmval;
            }
            else {
                this.focusval = this.mmval * this.elem_day / this.scn + (this.focusval - this.mmvalfoc * this.elem_day / this.scn);
                this.mmvalfoc = this.mmval;
            }
            final long n = this.incs_persec * (this.TC - this.lastsctick) / 1000L;
            if (n < 1L) {
                return;
            }
            this.lastsctick += 1000L * n / this.incs_persec;
            this.sccnt += n;
            this.scn = this.magicfun(this.sccnt);
            if (this.maxsccnt <= this.sccnt) {
                this.scn = this.maxsc;
                this.sccnt = this.maxsccnt;
            }
            else if (this.scn >= this.maxsc) {
                this.sccnt = this.stepscum[this.maxscum];
            }
        }
        else {
            if (this.sccnt <= 0L) {
                this.focusval = this.mmval * this.elem_day;
                this.mmvalfoc = this.mmval;
                this.sccnt = 0L;
            }
            if (this.lastsctick2 == -1L) {
                this.lastsctick2 = this.TC;
            }
            else {
                final long n2 = this.incs_persec * (this.TC - this.lastsctick2) / 1000L;
                if (n2 < 1L) {
                    return;
                }
                this.lastsctick2 += 1000L * n2 / this.incs_persec;
                this.sccnt -= n2;
                if (this.sccnt < 0L) {
                    this.sccnt = 0L;
                }
                this.scn = this.magicfun(this.sccnt);
            }
            if (this.sccnt < this.steps[0]) {
                final long n3 = this.focusval - this.mmvalfoc * this.elem_day / this.scn;
                final long n4 = this.focusval - this.mmvalfoc * this.elem_day;
                if (n3 > 0L) {
                    if (n4 < 0L) {
                        this.focusval += n4 / (this.sccnt + 1L);
                        this.mmvalfoc = (this.focusval - n3) * this.scn / this.elem_day;
                    }
                    else if (n4 > 0L) {
                        this.focusval += n4 / (this.sccnt + 1L);
                        this.mmvalfoc = (this.focusval - n3) * this.scn / this.elem_day;
                    }
                }
            }
        }
        final Graphics graphics = this.gw.getGraphics();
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
        int mx = this.mx;
        if (mx < this.marg97x - this.marg97y) {
            mx = this.marg97x - this.marg97y;
        }
        int n5 = (mx - (this.marg97x + this.marg97y) + (this.cbh - this.my)) / 2;
        if (n5 < 0) {
            n5 = 0;
            this.focusval -= this.elem_day / this.scn;
            System.out.println(this.TC + "adj ");
        }
        if (n5 >= this.ndays - 1) {
            n5 = this.ndays - 1;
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
        graphics.drawLine(this.marg97x + n5 + this.ddx + 1, this.cbh - n5 - this.ddx + 1 - this.marg98y, this.marg97x + n5 - this.ddx + 1, this.cbh - (n5 - this.ddx) + 1 - this.marg98y);
        graphics.drawLine(n5 + this.ddx + 2 + this.marg97x, this.cbh - n5 - this.ddx + 1 - this.marg98y, n5 - this.ddx + 2 + this.marg97x, this.cbh - (n5 - this.ddx) + 1 - this.marg98y);
        graphics.drawLine(n5 + 1 + this.marg97x, this.cbh - n5 + 1 - this.marg98y, n5 + this.ddx + 1 + this.marg97x, this.cbh - n5 + 1 - this.marg98y);
        this.drawdisp(graphics);
        this.mmval = n5;
        graphics.setColor(Color.white);
        graphics.setFont(new Font("Helvetica", 0, 12));
        if (this.styearstart_len < 0) {
            this.styearstart_len = graphics.getFontMetrics().stringWidth(this.styearstart);
            this.styearend_len = graphics.getFontMetrics().stringWidth(this.styearend);
        }
        graphics.drawString(this.styearstart, this.cbl + this.marg97x - this.styearstart_len, this.cbb - 4);
        graphics.drawString(this.styearend, this.cbr - this.styearend_len - this.marg98y, this.cbt + this.marg98y);
        this.cacheg.drawImage(this.gw, 0, 0, this);
    }
    
    public String[][] getParameterInfo() {
        return new String[][] { { "macpatch", "string", "mp" } };
    }
    
    public void init() {
        super.init();
        final String parameter = this.getParameter("macpatch");
        if (parameter == null) {
            this.macpatchonp = true;
        }
        else {
            this.macpatchonp = (parameter.compareTo("true") == 0);
        }
        this.shisim = this.getImage(this.getCodeBase(), "shiseido.gif");
        final MediaTracker mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.shisim, 0);
        try {
            mediaTracker.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading shisim");
            return;
        }
        this.maedaim = this.getImage(this.getCodeBase(), "maeda.gif");
        final MediaTracker mediaTracker2 = new MediaTracker(this);
        mediaTracker2.addImage(this.maedaim, 0);
        try {
            mediaTracker2.waitForID(0);
        }
        catch (final InterruptedException ex2) {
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
    
    public void drawrefline(final Graphics graphics) {
        graphics.drawLine(this.cbl + this.marg97x, this.cbh - this.marg97y, this.cbr, 0);
    }
    
    public void drawtick(final Graphics graphics, final int n) {
        graphics.drawLine(this.marg97x + n, this.cbh - (this.marg97y + n), this.marg97x + n + 1, this.cbh - (this.marg97y + n));
    }
    
    public void drawdisp(final Graphics graphics) {
        final long n = this.focusval - this.mmvalfoc * this.elem_day / this.scn;
        final int maxdisplayfontsize = this.maxdisplayfontsize;
        int n2;
        for (n2 = 0; n2 < 11 && this.dimc[n2 + 1] * this.elem_day <= n; ++n2) {}
        final int n3 = n2;
        final long n4 = this.dimc[n3] * this.elem_day;
        final int b = (int)(this.elem_day * this.scn / this.elem_day);
        int n5;
        for (n5 = 0; n5 < this.dimo[n3] - 1L && (n5 + 1 + this.dimc[n3]) * this.elem_day <= n; ++n5) {}
        final long n6 = n5 * this.elem_day + n4;
        final int b2 = (int)(this.elem_hr * this.scn / this.elem_day);
        long n7;
        for (n7 = n6; n7 < n; n7 += this.elem_hr) {}
        long n8 = n7 - this.elem_hr;
        if (n8 < 0L) {
            n8 = 0L;
        }
        final int b3 = (int)(this.elem_min * this.scn / this.elem_day);
        long n9;
        for (n9 = n8; n9 < n; n9 += this.elem_min) {}
        long n10 = n9 - this.elem_min;
        if (n10 < 0L) {
            n10 = 0L;
        }
        final int a = (int)(this.elem_sec * this.scn / this.elem_day);
        long n11;
        for (n11 = n10; n11 < n; n11 += this.elem_sec) {}
        long n12 = n11 - this.elem_sec;
        if (n12 < 0L) {
            n12 = 0L;
        }
        final int min;
        final int size = min = Math.min(a, maxdisplayfontsize);
        graphics.setFont(new Font("Helvetica", 0, size));
        final int n13 = size * 127 / maxdisplayfontsize + 128;
        final Color color;
        graphics.setColor(color = new Color(n13, n13, n13));
        if (a > 1 && !this.i_am_a_macp) {
            long n14 = n12;
            int i;
            do {
                i = (int)((n14 - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
                if (i > this.ndays) {
                    break;
                }
                if (n14 == this.cursecval) {
                    graphics.setColor(Color.red);
                }
                this.drawtick(graphics, i);
                final int n15 = (int)(n14 / this.elem_sec % 60L);
                final int n16 = i + this.marg97x;
                final int n17 = n16 - this.stmin_lens[n15] * size / 72;
                final int n18 = this.cbh - (this.marg97y + i);
                if (min < 5) {
                    graphics.drawLine(n17, n18, n16, n18);
                }
                else {
                    graphics.drawString(this.stmin[n15], n17, n18);
                }
                if (n14 == this.cursecval) {
                    graphics.setColor(color);
                }
                n14 += this.elem_sec;
            } while (i < this.ndays);
        }
        else {
            this.drawrefline(graphics);
            final int n19 = (int)((this.cursecval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            graphics.setColor(Color.red);
            this.drawtick(graphics, n19);
        }
        final int min2;
        final int size2 = min2 = Math.min(maxdisplayfontsize, b3);
        graphics.setFont(new Font("Helvetica", 0, size2));
        final int n20 = size2 * 127 / maxdisplayfontsize + 128;
        final Color color2;
        graphics.setColor(color2 = new Color(n20, n20, n20));
        if (b3 > 1) {
            long n21 = n10;
            int j;
            do {
                j = (int)((n21 - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
                if (j > this.ndays) {
                    break;
                }
                this.drawtick(graphics, j);
                final int n22 = (int)(n21 / this.elem_min % 60L);
                final int n23 = (int)(n21 / this.elem_hr % 24L);
                final int n24 = this.stmin_lens[n22] * size2 / 72 + this.stmin_lens[0] * min / 72;
                final int n25 = j + this.marg97x;
                final int n26 = n25 - n24;
                final int n27 = this.cbh - (this.marg97y + j);
                if (n21 == this.curminval) {
                    graphics.setColor(Color.red);
                }
                if (min2 < 5) {
                    graphics.drawLine(n26, n27, n25, n27);
                }
                else {
                    graphics.drawString(this.stmin[n22], n26, n27);
                    graphics.drawString(this.sthr[n23], n26 - this.sthr_lens[n23] * size2 / 72, n27);
                    graphics.drawString(this.stsp[n23 >= 12], n25, n27);
                }
                if (n21 == this.curminval) {
                    graphics.setColor(color2);
                }
                n21 += this.elem_min;
            } while (j < this.ndays);
        }
        else {
            this.drawrefline(graphics);
            graphics.setColor(Color.red);
            this.drawtick(graphics, (int)((this.curminval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc));
        }
        final int min3;
        final int size3 = min3 = Math.min(maxdisplayfontsize, b2);
        graphics.setFont(new Font("Helvetica", 0, size3));
        final int n28 = size3 * 127 / maxdisplayfontsize + 128;
        final Color color3;
        graphics.setColor(color3 = new Color(n28, n28, n28));
        if (b2 > 1) {
            long n29 = n8;
            int k;
            do {
                k = (int)((n29 - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
                if (k > this.ndays) {
                    break;
                }
                this.drawtick(graphics, k);
                final int n30 = (int)(n29 / this.elem_hr % 24L);
                final int n31 = k + this.marg97x;
                final int n32 = n31 - this.sthr_lens[n30] * size3 / 72 - (this.stmin_lens[0] * min2 / 72 + this.stmin_lens[0] * min / 72);
                final int n33 = this.cbh - (this.marg97y + k);
                if (n29 == this.curhrval) {
                    graphics.setColor(Color.red);
                }
                if (min3 < 5) {
                    graphics.drawLine(n32, n33, n31, n33);
                }
                else {
                    graphics.drawString(this.sthr[n30], n32, n33);
                }
                graphics.drawString(this.stsp[n30 >= 12], n31, n33);
                if (n29 == this.curhrval) {
                    graphics.setColor(color3);
                }
                n29 += this.elem_hr;
            } while (k < this.ndays);
        }
        else {
            this.drawrefline(graphics);
            final int n34 = (int)((this.curhrval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            graphics.setColor(Color.red);
            this.drawtick(graphics, n34);
        }
        final int min4;
        final int size4 = min4 = Math.min(maxdisplayfontsize, b);
        graphics.setFont(new Font("Helvetica", 0, size4));
        final int n35 = size4 * 127 / maxdisplayfontsize + 128;
        final Color color4;
        graphics.setColor(color4 = new Color(n35, n35, n35));
        int n36 = n3;
        int n37 = 0;
        for (long n38 = this.elem_day * this.dimc[n36]; n38 < n6; n38 += this.elem_day, ++n37) {}
        if (b > 1) {
            long n39 = n6;
            int l;
            do {
                l = (int)((n39 - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
                if (l > this.ndays) {
                    break;
                }
                final int n40 = this.cbh - (this.marg97y + l);
                if (n39 == this.curdyval) {
                    graphics.setColor(Color.red);
                }
                this.drawtick(graphics, l);
                final int n41 = this.sthr_lens[0] * min3 / 72 + this.stmin_lens[0] * min2 / 72 + this.stmin_lens[0] * min / 72;
                final int n42 = this.stnum_lens[n36] * size4 / 72;
                final int n43 = l + this.marg97x - this.stdy_lens[n37] * size4 / 72 - n41;
                if (min4 < 5) {
                    graphics.drawLine(l + this.marg97x, n40, n43, n40);
                }
                else {
                    graphics.drawString(this.stdy[n37], n43, n40);
                }
                if (n37 > 0) {
                    graphics.drawString(this.stnum[n36], n43 - n42, n40);
                }
                if (n39 == this.curdyval) {
                    graphics.setColor(color4);
                }
                n39 += this.elem_day;
                if (++n37 < this.dimo[n36]) {
                    continue;
                }
                n37 = 0;
                if (++n36 < 12) {
                    continue;
                }
                break;
            } while (l < this.ndays);
        }
        else {
            this.drawrefline(graphics);
            graphics.setColor(Color.red);
            this.drawtick(graphics, (int)((this.curdyval - this.focusval) * this.scn / this.elem_day + this.mmvalfoc));
        }
        final int min5 = Math.min(maxdisplayfontsize, 11 + (int)this.scn);
        graphics.setFont(new Font("Helvetica", 0, min5));
        final Color white;
        graphics.setColor(white = Color.white);
        for (int n44 = n3; n44 < 12; ++n44) {
            final int n45 = (int)((this.dimc[n44] * this.elem_day - this.focusval) * this.scn / this.elem_day + this.mmvalfoc);
            if (n45 > this.ndays) {
                break;
            }
            if (n44 == this.curmoval) {
                graphics.setColor(Color.red);
            }
            this.drawtick(graphics, n45);
            graphics.drawString(this.stmo[n44], n45 + this.marg97x - (this.stmo_lens[n44] * min5 / 72 + (this.stdy_lens[0] * min4 / 72 + this.sthr_lens[0] * min3 / 72 + this.stmin_lens[0] * min2 / 72 + this.stmin_lens[0] * min / 72)), this.cbh - (this.marg97y + n45));
            if (n44 == this.curmoval) {
                graphics.setColor(white);
            }
        }
    }
    
    public void paint(final Graphics graphics) {
        this.cacheg = graphics.create();
    }
    
    public boolean handleEvent(final Event evt) {
        switch (evt.id) {
            case 503:
            case 506: {
                this.mx = evt.x;
                this.my = evt.y;
                return true;
            }
            case 501:
                Label_0090: {
                    if (this.lastsctick == -1L) {
                        this.lastsctick = System.currentTimeMillis();
                        break Label_0090;
                    }
                    this.lastsctick2 = -1L;
                    break Label_0090;
                }
            case 502: {
                if (evt.id == 502) {
                    this.lastsctick = -1L;
                    this.lastsctick2 = -1L;
                }
                this.mx = evt.x;
                this.my = evt.y;
                this.mbutton = (evt.id == 501);
                if (evt.id == 501) {
                    final Rectangle clipRect = this.cacheg.getClipRect();
                    if (this.cbh != clipRect.height || this.cbw != clipRect.width) {
                        this.repaint();
                    }
                }
                return true;
            }
            default: {
                return super.handleEvent(evt);
            }
        }
    }
    
    public cal1() {
        this.paintcalledp = false;
        this.maxsc = 6220800L;
        this.mbutton = false;
        this.ddx = 6;
        this.lastsctick = -1L;
        this.lastsctick2 = -1L;
        this.sccntval = 1.0;
        this.sctickupdaterate = 100L;
        this.maxdisplayfontsize = 72;
        this.i_am_a_macp = false;
        this.stmo = new String[] { "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER" };
        this.stmo_lens = new int[12];
        this.dimo = new long[] { 31L, 28L, 31L, 30L, 31L, 30L, 31L, 31L, 30L, 31L, 30L, 31L };
        this.stdy = new String[31];
        this.stdy_lens = new int[31];
        this.dimc = new long[12];
        this.sthr = new String[24];
        this.sthr_lens = new int[24];
        this.stmin = new String[60];
        this.stmin_lens = new int[60];
        this.stnum = new String[15];
        this.stnum_lens = new int[15];
        this.stsp = new String[4];
        this.stsp_lens = new int[4];
        this.elem_sec = 60L;
        this.elem_min = 60L * this.elem_sec;
        this.elem_hr = 60L * this.elem_min;
        this.elem_day = 24L * this.elem_hr;
        this.styearstart_len = -1;
        this.styearend_len = -1;
        this.macpatchonp = true;
        this.incs_persec = 20L;
        this.maxsccnt = 1000L;
        this.maxscum = 3;
        this.steps = new int[] { 150, 250, 350, 450 };
        this.stepscum = new long[4];
        this.istep = false;
        this.basetypesize = 10L;
        this.scn = 1L;
    }
}
