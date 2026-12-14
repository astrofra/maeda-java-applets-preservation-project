import java.awt.Event;
import java.util.Date;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.util.Random;
import java.awt.Font;
import java.applet.Applet;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Vector;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class UniverseCal extends Panel implements Runnable
{
    Vector ov;
    Image im;
    Image sideim;
    int sidex;
    Graphics myg;
    Thread engine;
    Applet app;
    int fsize;
    Font myf;
    int ld;
    int sidew;
    int siddy;
    int sidexi;
    int sideyi;
    Image shisim;
    int shisimw;
    int shisimh;
    int shisimdx;
    int shisimdy;
    boolean tmovablep;
    boolean mdownkillp;
    boolean mdownwktimep;
    int jtmstrlen;
    String jtmstr;
    String[] jtms;
    String[] wks;
    boolean paintcalledp;
    int wktimex;
    eint[] jtmx;
    eint[] jtmy;
    Random ran;
    boolean recursivepaintcallp;
    int dx;
    int dy;
    long lastmvdrg;
    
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
            if (this.paintcalledp) {
                this.redraw();
            }
            try {
                Thread.sleep(50L);
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public UniverseCal(final Applet app) {
        this.fsize = 10;
        this.shisimw = 70;
        this.shisimh = 16;
        this.shisimdx = 8;
        this.shisimdy = 8;
        this.tmovablep = false;
        this.mdownkillp = false;
        this.mdownwktimep = false;
        this.jtmstr = "designed by john maeda";
        this.paintcalledp = false;
        this.recursivepaintcallp = false;
        this.app = app;
        this.ran = new Random();
        this.jtmstrlen = this.jtmstr.length();
        final String parameter = app.getParameter("fontsize");
        if (parameter == null) {
            this.fsize = 10;
        }
        else {
            this.fsize = Integer.valueOf(parameter);
        }
        this.myf = new Font("Helvetica", 0, this.fsize);
        this.ld = this.fsize + 1;
        this.siddy = 3 + this.fsize;
        this.shisim = app.getImage(app.getCodeBase(), "shiseido.gif");
        final MediaTracker mediaTracker = new MediaTracker(this);
        mediaTracker.addImage(this.shisim, 0);
        try {
            mediaTracker.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading shisim");
            return;
        }
        this.shisimw = this.shisim.getWidth(this);
        this.shisimh = this.shisim.getHeight(this);
        this.start();
    }
    
    public void doinits(final Graphics graphics) {
        final Rectangle bounds = this.bounds();
        graphics.setFont(this.myf);
        final int n = graphics.getFontMetrics().stringWidth("59") + 6;
        (this.ov = new Vector()).addElement(new orbit(bounds.width / 2, bounds.height / 2, 300, 100, 0.0, bounds, this.app, this.myf));
        final int height = this.ld * 60 + this.siddy;
        this.sideim = this.createImage(n, height);
        this.sidew = n;
        this.jtmx = new eint[this.jtmstr.length() + 1];
        this.jtmy = new eint[this.jtmstr.length() + 1];
        this.jtms = new String[this.jtmstr.length() + 1];
        (this.wks = new String[7])[0] = "S ";
        this.wks[1] = "M ";
        this.wks[2] = "T ";
        this.wks[3] = "W ";
        this.wks[4] = "T ";
        this.wks[5] = "F ";
        this.wks[6] = "S ";
        graphics.setFont(this.myf);
        int n2 = (bounds.width - graphics.getFontMetrics().stringWidth(this.jtmstr)) / 2 + 1;
        final int n3 = bounds.height / 2 + this.fsize / 2;
        int n4 = 800;
        int i;
        for (i = 0; i < this.jtmstr.length(); ++i) {
            this.jtmx[i] = new eint(0, n2, n4);
            this.jtmy[i] = new eint(0, n3, n4);
            this.jtms[i] = new Character(this.jtmstr.charAt(i)).toString();
            n2 += graphics.getFontMetrics().stringWidth(this.jtms[i]);
            n4 += 80;
        }
        n4 += 1500;
        this.jtmx[i] = new eint(0, 10, n4);
        this.jtmy[i] = new eint(0, 10, n4);
        this.jtmrewind();
        this.sidex = this.sidew;
        final Graphics graphics2 = this.sideim.getGraphics();
        graphics2.setFont(this.myf);
        this.sidexi = this.sidex;
        this.sideyi = this.siddy;
        graphics2.setColor(Color.darkGray);
        graphics2.fillRect(0, 0, n, height);
        graphics2.setColor(Color.gray);
        for (int j = 0, siddy = this.siddy; j < 60; ++j, siddy += this.ld) {
            graphics2.drawString((j < 10) ? ("0" + Integer.toString(j)) : Integer.toString(j), 3, siddy);
        }
        graphics2.drawString("59", 3, this.siddy - this.ld);
    }
    
    public void redraw() {
        if (this.im == null) {
            return;
        }
        final Rectangle bounds = this.bounds();
        final Graphics graphics = this.im.getGraphics();
        if (this.tmovablep) {
            graphics.setColor(Color.orange);
        }
        else {
            graphics.setColor(Color.black);
        }
        graphics.fillRect(0, 0, bounds.width, bounds.height);
        final Date date = new Date();
        final int seconds = date.getSeconds();
        final int minutes = date.getMinutes();
        int hours = date.getHours();
        final long time = date.getTime();
        final int n = (int)((time - time / 1000L * 1000L) * this.ld / 1000L);
        if (hours == 0 && minutes == 0 && seconds < 2) {
            for (int i = 0; i < this.ov.size(); ++i) {
                ((orbit)this.ov.elementAt(i)).setdate();
            }
        }
        graphics.drawImage(this.sideim, bounds.width - this.sidex, -this.ld * seconds - n + this.siddy - this.ld - 60 * this.ld, this);
        graphics.drawImage(this.sideim, bounds.width - this.sidex, -this.ld * seconds - n + this.siddy - this.ld, this);
        graphics.drawImage(this.sideim, bounds.width - this.sidex, 60 * this.ld - this.ld * seconds - n + this.siddy - this.ld, this);
        graphics.setColor(Color.red);
        graphics.setFont(this.myf);
        graphics.drawString((seconds < 10) ? ("0" + Integer.toString(seconds)) : Integer.toString(seconds), bounds.width - this.sidex + 3, this.siddy);
        if (hours >= 12) {
            hours -= 12;
        }
        final String string = ((hours == 0) ? 12 : hours) + ((minutes < 10) ? ":0" : ":") + minutes + ":";
        final int n2;
        graphics.drawString(string, n2 = bounds.width - this.sidex + 3 - graphics.getFontMetrics().stringWidth(string), this.siddy);
        final int wktimex = n2 - graphics.getFontMetrics().stringWidth("S M T W T F S  ");
        this.wktimex = wktimex;
        int n3 = wktimex;
        final int day = date.getDay();
        for (int j = 0; j < 7; ++j) {
            graphics.setColor(Color.gray);
            if (j == day) {
                graphics.setColor(Color.red);
            }
            graphics.drawString(this.wks[j], n3, this.siddy);
            n3 += graphics.getFontMetrics().stringWidth(this.wks[j]);
        }
        graphics.drawImage(this.shisim, this.shisimdx, bounds.height - this.shisimdy - this.shisimh, this);
        for (int k = 0; k < this.ov.size(); ++k) {
            ((orbit)this.ov.elementAt(k)).draw(graphics, this.mdownkillp && k > 0);
        }
        graphics.setColor(Color.white);
        graphics.drawRect(0, 0, bounds.width - 1, bounds.height - 1);
        if (!this.jtmx[this.jtmstrlen].donep) {
            this.dojtm(graphics);
        }
        this.myg.drawImage(this.im, 0, 0, this);
    }
    
    public void dojtm(final Graphics graphics) {
        for (int i = 0; i < this.jtmstrlen; ++i) {
            graphics.drawString(this.jtms[i], this.jtmx[i].val(), this.jtmy[i].val());
        }
        this.jtmx[this.jtmstrlen].val();
    }
    
    public void jtmrewind() {
        final Rectangle bounds = this.bounds();
        for (int i = 0; i < this.jtmstrlen + 1; ++i) {
            this.jtmx[i].a = (int)(this.ran.nextFloat() * bounds.width) * (((this.ran.nextInt() & 0x1) == 0x1) ? 1 : -1) + bounds.width / 2;
            this.jtmy[i].a = (int)(this.ran.nextFloat() * bounds.height) * (((this.ran.nextInt() & 0x1) == 0x1) ? 1 : -1) + bounds.height / 2;
            this.jtmx[i].rewind();
            this.jtmy[i].rewind();
        }
    }
    
    public void paint(final Graphics g) {
        final Rectangle bounds = this.bounds();
        super.paint(g);
        if (!this.recursivepaintcallp && this.myg != null) {
            final Rectangle clipRect = this.myg.getClipRect();
            if (clipRect.height != bounds.height || clipRect.width != bounds.width) {
                this.recursivepaintcallp = true;
                this.repaint();
                this.recursivepaintcallp = false;
            }
        }
        if (!this.paintcalledp) {
            this.doinits(g);
        }
        this.paintcalledp = true;
        if (this.im == null) {
            this.im = this.createImage(bounds.width, bounds.height);
        }
        if (this.myg != null) {
            this.myg.dispose();
        }
        this.myg = g.create();
    }
    
    public boolean handleEvent(final Event event) {
        final Rectangle bounds = this.bounds();
        switch (event.id) {
            case 402: {
                if (event.key == 27) {
                    this.tmovablep = !this.tmovablep;
                    break;
                }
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
                if (this.ov != null) {
                    for (int i = 0; i < this.ov.size(); ++i) {
                        final orbit orbit = this.ov.elementAt(i);
                        orbit.lmaj = (int)((event.x - orbit.h) * 1.5);
                        orbit.lmin = (int)((event.y - orbit.k) * 1.5);
                        orbit.a = event.x * 3.141592653589793 / bounds.width;
                    }
                    break;
                }
                break;
            }
            case 502: {
                if (this.mdownkillp) {
                    this.sidex = this.sidexi;
                    this.siddy = this.sideyi;
                    int size;
                    while ((size = this.ov.size()) > 1) {
                        this.ov.removeElementAt(size - 1);
                    }
                }
                this.mdownwktimep = false;
                this.mdownkillp = false;
                break;
            }
            case 501: {
                final Rectangle clipRect = this.myg.getClipRect();
                if (clipRect.height != bounds.height || clipRect.width != bounds.width) {
                    this.repaint();
                }
                this.dx = event.x;
                this.dy = event.y;
                if (event.x < this.shisimdx + this.shisimw && event.y > bounds.height - this.shisimh - this.shisimdy) {
                    this.mdownkillp = true;
                    for (int j = 0; j < this.jtmstr.length(); ++j) {
                        this.jtmrewind();
                    }
                    break;
                }
                if ((event.x > this.wktimex && event.x < bounds.width - this.sidex + this.sidew && event.y < this.siddy && event.y > this.siddy - this.ld) || (event.x > bounds.width - this.sidex && event.x < bounds.width - this.sidex + this.sidew && this.tmovablep)) {
                    this.mdownwktimep = true;
                    break;
                }
                this.ov.addElement(new orbit(this.dx, this.dy, 0, 0, 0.0, bounds, this.app, this.myf));
                break;
            }
        }
        return true;
    }
}
