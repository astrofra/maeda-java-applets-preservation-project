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
import java.awt.Panel;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Random;
import java.util.Vector;

class UniverseCal
extends Panel
implements Runnable {
    Vector ov;
    Image im;
    Image sideim;
    int sidex;
    Graphics myg;
    Thread engine;
    Applet app;
    int fsize = 10;
    Font myf;
    int ld;
    int sidew;
    int siddy;
    int sidexi;
    int sideyi;
    Image shisim;
    int shisimw = 70;
    int shisimh = 16;
    int shisimdx = 8;
    int shisimdy = 8;
    boolean tmovablep = false;
    boolean mdownkillp = false;
    boolean mdownwktimep = false;
    int jtmstrlen;
    String jtmstr = "designed by john maeda";
    String[] jtms;
    String[] wks;
    boolean paintcalledp = false;
    int wktimex;
    eint[] jtmx;
    eint[] jtmy;
    Random ran;
    boolean recursivepaintcallp = false;
    int dx;
    int dy;
    long lastmvdrg;

    public void start() {
        if (this.engine == null) {
            this.engine = new Thread(this);
            this.engine.start();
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
            if (this.paintcalledp) {
                this.redraw();
            }
            try {
                Thread.sleep(50L);
                continue;
            }
            catch (InterruptedException interruptedException) {
                this.stop();
                continue;
            }
            break;
        }
    }

    public UniverseCal(Applet applet) {
        this.app = applet;
        this.ran = new Random();
        this.jtmstrlen = this.jtmstr.length();
        String string = applet.getParameter("fontsize");
        this.fsize = string == null ? 10 : Integer.valueOf(string);
        this.myf = new Font("Helvetica", 0, this.fsize);
        this.ld = this.fsize + 1;
        this.siddy = 3 + this.fsize;
        this.shisim = applet.getImage(applet.getCodeBase(), "shiseido.gif");
        MediaTracker mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.shisim, 0);
        try {
            mediaTracker.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading shisim");
            return;
        }
        this.shisimw = this.shisim.getWidth(this);
        this.shisimh = this.shisim.getHeight(this);
        this.start();
    }

    public void doinits(Graphics graphics) {
        Rectangle rectangle = this.bounds();
        graphics.setFont(this.myf);
        int n = graphics.getFontMetrics().stringWidth("59") + 6;
        this.ov = new Vector();
        orbit orbit2 = new orbit(rectangle.width / 2, rectangle.height / 2, 300, 100, 0.0, rectangle, this.app, this.myf);
        this.ov.addElement(orbit2);
        int n2 = this.ld * 60 + this.siddy;
        this.sideim = this.createImage(n, n2);
        this.sidew = n;
        this.jtmx = new eint[this.jtmstr.length() + 1];
        this.jtmy = new eint[this.jtmstr.length() + 1];
        this.jtms = new String[this.jtmstr.length() + 1];
        this.wks = new String[7];
        this.wks[0] = "S ";
        this.wks[1] = "M ";
        this.wks[2] = "T ";
        this.wks[3] = "W ";
        this.wks[4] = "T ";
        this.wks[5] = "F ";
        this.wks[6] = "S ";
        graphics.setFont(this.myf);
        int n3 = (rectangle.width - graphics.getFontMetrics().stringWidth(this.jtmstr)) / 2 + 1;
        int n4 = rectangle.height / 2 + this.fsize / 2;
        int n5 = 800;
        int n6 = 0;
        while (n6 < this.jtmstr.length()) {
            this.jtmx[n6] = new eint(0, n3, n5);
            this.jtmy[n6] = new eint(0, n4, n5);
            this.jtms[n6] = new Character(this.jtmstr.charAt(n6)).toString();
            n3 += graphics.getFontMetrics().stringWidth(this.jtms[n6]);
            n5 += 80;
            ++n6;
        }
        this.jtmx[n6] = new eint(0, 10, n5 += 1500);
        this.jtmy[n6] = new eint(0, 10, n5);
        this.jtmrewind();
        this.sidex = this.sidew;
        Graphics graphics2 = this.sideim.getGraphics();
        graphics2.setFont(this.myf);
        this.sidexi = this.sidex;
        this.sideyi = this.siddy;
        graphics2.setColor(Color.darkGray);
        graphics2.fillRect(0, 0, n, n2);
        graphics2.setColor(Color.gray);
        n6 = 0;
        n4 = this.siddy;
        while (n6 < 60) {
            graphics2.drawString(n6 < 10 ? "0" + Integer.toString(n6) : Integer.toString(n6), 3, n4);
            ++n6;
            n4 += this.ld;
        }
        graphics2.drawString("59", 3, this.siddy - this.ld);
    }

    public void redraw() {
        if (this.im == null) {
            return;
        }
        Rectangle rectangle = this.bounds();
        Graphics graphics = this.im.getGraphics();
        if (this.tmovablep) {
            graphics.setColor(Color.orange);
        } else {
            graphics.setColor(Color.black);
        }
        graphics.fillRect(0, 0, rectangle.width, rectangle.height);
        Date date = new Date();
        int n = date.getSeconds();
        int n2 = date.getMinutes();
        int n3 = date.getHours();
        long l = date.getTime();
        l -= l / 1000L * 1000L;
        int n4 = (int)(l * (long)this.ld / 1000L);
        if (n3 == 0 && n2 == 0 && n < 2) {
            int n5 = 0;
            while (n5 < this.ov.size()) {
                orbit orbit2 = (orbit)this.ov.elementAt(n5);
                orbit2.setdate();
                ++n5;
            }
        }
        graphics.drawImage(this.sideim, rectangle.width - this.sidex, -this.ld * n - n4 + this.siddy - this.ld - 60 * this.ld, this);
        graphics.drawImage(this.sideim, rectangle.width - this.sidex, -this.ld * n - n4 + this.siddy - this.ld, this);
        graphics.drawImage(this.sideim, rectangle.width - this.sidex, 60 * this.ld - this.ld * n - n4 + this.siddy - this.ld, this);
        graphics.setColor(Color.red);
        graphics.setFont(this.myf);
        graphics.drawString(n < 10 ? "0" + Integer.toString(n) : Integer.toString(n), rectangle.width - this.sidex + 3, this.siddy);
        if (n3 >= 12) {
            n3 -= 12;
        }
        String string = (n3 == 0 ? 12 : n3) + (n2 < 10 ? ":0" : ":") + n2 + ":";
        int n6 = rectangle.width - this.sidex + 3 - graphics.getFontMetrics().stringWidth(string);
        graphics.drawString(string, n6, this.siddy);
        int n7 = this.wktimex = n6 - graphics.getFontMetrics().stringWidth("S M T W T F S  ");
        int n8 = date.getDay();
        n = 0;
        while (n < 7) {
            graphics.setColor(Color.gray);
            if (n == n8) {
                graphics.setColor(Color.red);
            }
            graphics.drawString(this.wks[n], n7, this.siddy);
            n7 += graphics.getFontMetrics().stringWidth(this.wks[n]);
            ++n;
        }
        graphics.drawImage(this.shisim, this.shisimdx, rectangle.height - this.shisimdy - this.shisimh, this);
        n = 0;
        while (n < this.ov.size()) {
            orbit orbit3 = (orbit)this.ov.elementAt(n);
            orbit3.draw(graphics, this.mdownkillp && n > 0);
            ++n;
        }
        graphics.setColor(Color.white);
        graphics.drawRect(0, 0, rectangle.width - 1, rectangle.height - 1);
        if (!this.jtmx[this.jtmstrlen].donep) {
            this.dojtm(graphics);
        }
        this.myg.drawImage(this.im, 0, 0, this);
    }

    public void dojtm(Graphics graphics) {
        int n = 0;
        while (n < this.jtmstrlen) {
            graphics.drawString(this.jtms[n], this.jtmx[n].val(), this.jtmy[n].val());
            ++n;
        }
        n = this.jtmx[this.jtmstrlen].val();
    }

    public void jtmrewind() {
        Rectangle rectangle = this.bounds();
        int n = 0;
        while (n < this.jtmstrlen + 1) {
            this.jtmx[n].a = (int)(this.ran.nextFloat() * (float)rectangle.width) * ((this.ran.nextInt() & 1) == 1 ? 1 : -1) + rectangle.width / 2;
            this.jtmy[n].a = (int)(this.ran.nextFloat() * (float)rectangle.height) * ((this.ran.nextInt() & 1) == 1 ? 1 : -1) + rectangle.height / 2;
            this.jtmx[n].rewind();
            this.jtmy[n].rewind();
            ++n;
        }
    }

    public void paint(Graphics graphics) {
        Rectangle rectangle = this.bounds();
        super.paint(graphics);
        if (!this.recursivepaintcallp && this.myg != null) {
            Rectangle rectangle2 = this.myg.getClipRect();
            if (rectangle2.height != rectangle.height || rectangle2.width != rectangle.width) {
                this.recursivepaintcallp = true;
                this.repaint();
                this.recursivepaintcallp = false;
            }
        }
        if (!this.paintcalledp) {
            this.doinits(graphics);
        }
        this.paintcalledp = true;
        if (this.im == null) {
            this.im = this.createImage(rectangle.width, rectangle.height);
        }
        if (this.myg != null) {
            this.myg.dispose();
        }
        this.myg = graphics.create();
    }

    public boolean handleEvent(Event event) {
        Rectangle rectangle = this.bounds();
        switch (event.id) {
            case 402: {
                if (event.key != 27) break;
                this.tmovablep = !this.tmovablep;
                break;
            }
            case 503: 
            case 506: {
                if (this.mdownwktimep) {
                    this.sidex -= event.x - this.dx;
                    this.siddy += event.y - this.dy;
                    this.dx = event.x;
                    this.dy = event.y;
                }
                if (this.ov == null) break;
                int n = 0;
                while (n < this.ov.size()) {
                    orbit orbit2 = (orbit)this.ov.elementAt(n);
                    orbit2.lmaj = (int)(((double)event.x - orbit2.h) * 1.5);
                    orbit2.lmin = (int)(((double)event.y - orbit2.k) * 1.5);
                    orbit2.a = (double)event.x * Math.PI / (double)rectangle.width;
                    ++n;
                }
                break;
            }
            case 502: {
                if (this.mdownkillp) {
                    int n;
                    this.sidex = this.sidexi;
                    this.siddy = this.sideyi;
                    while ((n = this.ov.size()) > 1) {
                        this.ov.removeElementAt(n - 1);
                    }
                }
                this.mdownwktimep = false;
                this.mdownkillp = false;
                break;
            }
            case 501: {
                Rectangle rectangle2 = this.myg.getClipRect();
                if (rectangle2.height != rectangle.height || rectangle2.width != rectangle.width) {
                    this.repaint();
                }
                this.dx = event.x;
                this.dy = event.y;
                if (event.x < this.shisimdx + this.shisimw && event.y > rectangle.height - this.shisimh - this.shisimdy) {
                    this.mdownkillp = true;
                    int n = 0;
                    while (n < this.jtmstr.length()) {
                        this.jtmrewind();
                        ++n;
                    }
                    break;
                }
                if (event.x > this.wktimex && event.x < rectangle.width - this.sidex + this.sidew && event.y < this.siddy && event.y > this.siddy - this.ld || event.x > rectangle.width - this.sidex && event.x < rectangle.width - this.sidex + this.sidew && this.tmovablep) {
                    this.mdownwktimep = true;
                    break;
                }
                this.ov.addElement(new orbit(this.dx, this.dy, 0, 0, 0.0, rectangle, this.app, this.myf));
            }
        }
        return true;
    }
}
