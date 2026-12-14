import java.awt.image.ImageObserver;
import java.awt.Event;
import java.awt.Panel;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.Font;
import java.util.Vector;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Hashtable;
import java.awt.Color;
import java.awt.Image;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

class PoinsettiaPickupPanel extends IdlePanel2
{
    Applet app;
    public boolean hexoutderivedp;
    CyberIOPoinsettia cio;
    Image shisims;
    Image maedaim;
    Image shisimsg;
    tg3 tg;
    Ctm ai;
    threed d3;
    Color xmasgreen;
    Hashtable ht;
    Rectangle envr;
    mycube cube;
    PoinsettiaPlant pp;
    myenvelope envtype;
    long loginid;
    long openingid;
    long mainid;
    TextField3 tfu;
    TextField3 tfp;
    String hexstr;
    Image im;
    Image im2;
    Graphics offg;
    Graphics offg2;
    int sproutx;
    int sprouty;
    long envid;
    float[] vs0;
    float[] vs1;
    boolean refreshp;
    boolean pickingupp;
    String errmsg;
    Vector tv;
    int tlead;
    int textx;
    int texty;
    Font myf;
    int lastmx;
    int lastmy;
    long curt;
    long lastid;
    
    public String str(String s) {
        if (this.ht == null) {
            (this.ht = new Hashtable()).put("done", "done");
            this.ht.put("submit", "submit");
            this.ht.put("back", "back");
            this.ht.put("init", "Enter text.");
            this.ht.put("sendto", "To:");
            this.ht.put("confirm", "SENDOK: The number above is your confirmation number.");
        }
        final String ms = this.app.getParameter(s);
        if (ms != null) {
            return ms;
        }
        s = this.ht.get(s);
        System.out.println("couldn't get string '" + s + "'");
        if (s != null) {
            return s;
        }
        return ":)";
    }
    
    public PoinsettiaPickupPanel(final Applet a) {
        this.hexoutderivedp = false;
        this.ai = new Ctm();
        this.d3 = new threed();
        this.xmasgreen = Ctm.blend(Color.black, Ctm.blend(Color.green, Color.blue, 0.8f), 0.2f);
        this.refreshp = false;
        this.pickingupp = false;
        this.errmsg = "";
        this.tlead = 15;
        this.myf = new Font("System", 0, 12);
        this.lastid = -1L;
        this.app = a;
        this.cio = new CyberIOPoinsettia(this.app);
        final MediaTracker mt = new MediaTracker(this.app);
        this.shisims = this.app.getImage(this.app.getCodeBase(), "shissmall.GIF");
        this.shisimsg = this.app.getImage(this.app.getCodeBase(), "shissmallg.GIF");
        mt.addImage(this.shisims, 0);
        mt.addImage(this.shisimsg, 0);
        try {
            mt.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading palette");
        }
        this.hexstr = this.str("hexdata");
        if (this.hexstr != null) {
            this.hexoutderivedp = true;
        }
    }
    
    public void paint(final Graphics g) {
        super.paint(g);
        final int gndh = super.cbh / 20;
        final int gndbot = super.cbh - gndh;
        this.sproutx = super.cbx - 1;
        this.sprouty = gndbot - 72;
        if (this.im == null && super.cbw > 0) {
            this.tg = new tg3(this.ai, g, this.app, this, "System");
            this.im = this.createImage(super.cbw, super.cbh);
            this.im2 = this.createImage(super.cbw, super.cbh);
            this.offg = this.im.getGraphics();
            this.offg2 = this.im2.getGraphics();
            g.setColor(this.xmasgreen);
            g.fillRect(0, 0, super.cbw, super.cbh);
            this.tg.addexttype(new my3(this.shisims));
            this.tg.addexttype(new mytriangle());
            this.tg.addexttype(this.cube = new mycube(this.d3));
            this.tg.addexttype(this.envtype = new myenvelope());
            this.pp = new PoinsettiaPlant(this.sproutx, this.sprouty, super.cbw, super.cbh, this.xmasgreen, Ctm.blend(this.xmasgreen, Color.yellow, 0.5f), this.cube);
            this.loginid = this.tg.newpage("login", Color.black);
            this.tg.mkexttype(0, 2000L, 1000L, Color.black, Color.white, super.cbx, 40, super.cbx, 40, 0, 0, 0, 60, null).setmotiontype(2);
            this.tg.mkimg(1000L, 2000L, Color.black, Color.black, super.cbw - 15, -62, super.cbw - 15, super.cbh - 62, "maeda.GIF").setmotiontype(4);
            final int w = 200;
            String login0;
            String passwd0;
            if (this.str("pickupuser") == null) {
                login0 = "orch0098";
                passwd0 = "04482593";
            }
            else {
                login0 = this.str("pickupuser");
                passwd0 = this.str("pickuppasswd");
            }
            if (!this.hexoutderivedp) {
                final int a;
                final int b;
                this.tfu = new TextField3(login0, a = super.cbx - w / 2 + 40, b = super.cby, w, this);
                this.tg.mkword(Color.white, a - 4, b + 4, "card id:", 2);
                this.tfp = new TextField3(passwd0, a, b + 32, w, this);
                this.tg.mkword(Color.white, a - 4, b + 4 + 32, "password:", 2);
                this.tfu.setnext(this.tfp);
                this.tfp.setnext(this.tfu);
                this.tfp.deselect();
                this.tg.setmotiontype(4);
                this.tg.mktext(1000L, 1000L, Color.black, Color.red, super.cbw, gndbot - 60, super.cbx, gndbot - 60, this.str("submit"), 1);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, super.cbx - 48, 0, super.cbx - 48, 0, super.cbx - 48, gndbot - 65, super.cbx - 48, gndbot - 65 + 29);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, super.cbx + 47, super.cbh, super.cbx + 47, super.cbh, super.cbx + 47, gndbot - 65, super.cbx + 47, gndbot - 65 + 29);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, 0, gndbot - 65, 0, gndbot - 65, super.cbx - 48, gndbot - 65, super.cbx + 47, gndbot - 65);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, super.cbw, gndbot - 65 + 29, super.cbw, gndbot - 65 + 29, super.cbx - 48, gndbot - 65 + 29, super.cbx + 47, gndbot - 65 + 29);
                this.tg.setmouserect(this.tg.mkrect(500L, 1000L, Color.black, Color.orange, super.cbx - 48, gndbot - 65, 96, 30, super.cbx - 48, gndbot - 65, 96, 30), "!opening");
            }
            else {
                this.cio.pickuphex(this.hexstr, this.pp.ff, 128);
                this.tg.settransition("login2opening");
            }
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            float[] vext = { (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), 0.0f, 0.0f };
            this.vs0 = vext;
            this.tg.mkexttype(2, 1500L, 500L, Color.black, Ctm.blend(Color.black, Color.red, 0.5f), super.cbx, super.cby, super.cbx, super.cby, 0, 40, 0, 80, vext);
            vext = new float[] { (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), 0.0f, 0.0f };
            this.vs1 = vext;
            this.tg.mkexttype(2, 1500L, 500L, Color.black, Ctm.blend(Color.black, this.xmasgreen, 0.5f), super.cbx, super.cby, super.cbx, super.cby, 0, 40, 0, 80, vext);
            if (this.hexoutderivedp) {
                this.tg.mkrect(6000L, 0L, Color.black, Color.black, 0, 0, 0, 0, 0, 0, 0, 0);
            }
            this.openingid = this.tg.newpage("opening", Color.black);
            this.tg.mkimg(1000L, 3500L, Color.black, Color.black, super.cbw - 15, 0, super.cbw - 15, -72, "maeda.GIF");
            this.tg.mkexttype(0, 3500L, 4500L, Color.white, Color.white, super.cbx, super.cby, super.cbx, super.cby, 0, 60, 0, 0, null).setdisappear(true).setmotiontype(7);
            for (int i = 0; i < 10; ++i) {
                vext = new float[] { (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), 0.0f, 0.0f };
                if (i == 0) {
                    vext = this.vs0;
                }
                else if (i == 1) {
                    vext = this.vs1;
                }
                this.tg.mkexttype(2, 5500L, 4500L, Color.red, this.xmasgreen, super.cbx, super.cby - 100 + 10 * i, super.cbx, super.cby, 0, 20 + i * 30, 0, 0, vext).setdisappear(true).setmotiontype(1);
            }
            this.tg.mkexttype(1, 5500L, 4500L, this.xmasgreen, Color.black, super.cbw / 2, -super.cbh, super.cbw / 2, super.cbh / 4, super.cbw * 2, super.cbh * 2, super.cbw / 2, super.cbh * 3 / 4, null).setmotiontype(7).setdisappear(true);
            this.tg.settransition("maintransit");
            this.mainid = this.tg.newpage("maintransit", Color.black);
            this.tg.mkexttype(0, 1000L, 800L, Color.black, Color.white, 53, 20, 53, 20, 0, 16, 0, 16, null).setappear(true).setmotiontype(7);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, super.cbw, 0, super.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this.envr = new Rectangle(super.cbx + 50 - 20, gndbot - 22, 40, 20);
            this.tg.mkexttype(3, 1000L, 600L, Color.black, Color.orange, super.cbx, super.cby, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, 0, 0, this.envr.width / 2, this.envr.height / 2, null).setmotiontype(2);
            this.tg.setmouserect(this.tg.mkimg(750L, 750L, Color.black, Color.black, super.cbw - 48 - super.cbw - 6, gndbot - 20 - 6, super.cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#login");
            for (int n = 50, i = 0; i < n; ++i) {
                int dy = 0;
                if (i == 30) {
                    dy = 2;
                }
                else if (i == 31) {
                    dy = 4;
                }
                else if (i == 32) {
                    dy = 6;
                }
                else if (i == 33) {
                    dy = 8;
                }
                this.tg.mkline(1200L, i * 20, Color.white, this.xmasgreen, i * super.cbw / n, gndbot + gndh, (i + 1) * super.cbw / n, super.cbh + gndh, (i + 1) * super.cbw / n, gndbot + dy, i * super.cbw / n, super.cbh);
            }
            this.tg.mkline(750L, 600L, Color.red, Color.yellow, this.sproutx, super.cby, this.sproutx, super.cby - 1, this.sproutx, super.cbh, this.sproutx, super.cbh + 1).setmotiontype(7).setdisappear(true);
            this.tg.mkline(1000L, 1350L, Color.yellow, this.xmasgreen, this.sproutx, super.cbh, this.sproutx, super.cbh + 1, this.sproutx, super.cbh, this.sproutx, this.sprouty).setmotiontype(5).setappear(true);
            this.tg.settransition("main");
            this.mainid = this.tg.autobuildstaticend("maintransit", "main", Color.black);
            this.tg.setmotiontype(4);
            this.envid = this.tg.newpage("message", Color.black);
            this.tg.mkexttype(0, Color.white, 53, 20, 0, 16, null);
            this.tg.mkexttype(3, Color.red, super.cbx, super.cby, this.envr.width / 2 * 9, this.envr.height / 2 * 9, null);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, super.cbw, 0, super.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, super.cby, 0, super.cby, "poinsett.GIF");
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, this.xmasgreen, this.xmasgreen, super.cbw - 24 - 6, gndbot - 20 - 6, super.cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#main");
            this.tg.mkrect(this.xmasgreen, 0, 0, super.cbw, super.cbh);
            this.tg.autobuildtransition("main", "message", 500L);
            if (this.hexoutderivedp) {
                this.tg.autobuildtransition("login", "opening", 1500L);
            }
            this.tg.setpage("login");
            this.start();
        }
    }
    
    public boolean keyDown(final Event ev, final int key) {
        super.keyDown(ev, key);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            if (this.tfu.activep) {
                this.tfu.keyDown(key);
            }
            else {
                this.tfp.keyDown(key);
            }
        }
        return true;
    }
    
    public void setmessage(final String s) {
        final int slen = s.length();
        String curs = "";
        this.tv = null;
        this.tv = new Vector();
        for (int i = 0; i < slen; ++i) {
            final char c;
            if ((c = s.charAt(i)) == '\n') {
                this.tv.addElement(curs);
                curs = "";
            }
            else {
                curs += c;
            }
        }
        if (!curs.equals("")) {
            this.tv.addElement(curs);
        }
        final Graphics g = this.getGraphics();
        g.setFont(this.myf);
        int maxw = 0;
        for (int i = 0; i < this.tv.size(); ++i) {
            final int len = g.getFontMetrics().stringWidth(this.tv.elementAt(i));
            if (len > maxw) {
                maxw = len;
            }
        }
        this.textx = 97;
        this.texty = 97;
    }
    
    public void rendermsg(final Graphics g) {
        final int x = this.textx;
        int y = this.texty + this.tlead;
        g.setFont(this.myf);
        for (int i = 0; i < this.tv.size(); ++i) {
            g.drawString(this.tv.elementAt(i), x, y);
            y += this.tlead;
        }
    }
    
    public void handlemsg(final String s1) {
        final String s2 = s1.substring(1);
        this.errmsg = "";
        this.pause();
        if (s1.startsWith("#")) {
            this.tg.transit2(s2);
            this.refreshp = true;
            this.unpause();
            return;
        }
        if (s1.startsWith(">")) {
            this.tg.setpage(s2);
            this.refreshp = true;
            this.unpause();
            return;
        }
        if (s1.startsWith("!")) {
            if (!this.pickingupp) {
                this.pp.clearnodes();
                this.pickingupp = true;
                this.cio.pickupCard(this.pp.ff, 128, this.tfu.getText(), this.tfp.getText());
            }
            this.unpause();
            return;
        }
        this.unpause();
    }
    
    public boolean mouseDrag(final Event ev, final int x, final int y) {
        super.mouseDrag(ev, x, y);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseDrag(x, y);
            this.tfp.mouseDrag(x, y);
        }
        return true;
    }
    
    public boolean mouseUp(final Event ev, final int x, final int y) {
        super.mouseUp(ev, x, y);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseUp(x, y);
            this.tfp.mouseUp(x, y);
        }
        return true;
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        super.mouseDown(ev, x, y);
        this.tg.checkmousedown(x, y);
        this.lastmx = x;
        this.lastmy = y;
        final String msg = this.tg.getmsg();
        if (msg != null) {
            this.handlemsg(msg);
            return true;
        }
        if (this.tg.curpage.id == this.mainid) {
            if (this.envr.inside(x, y)) {
                this.setmessage(this.cio.pickupmsg);
                this.tg.transit2("message");
            }
        }
        else if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseDown(x, y);
            this.tfp.mouseDown(x, y);
        }
        return true;
    }
    
    public void redraw(final Graphics g) {
        final long curid = this.tg.curpage.id;
        this.curt = System.currentTimeMillis();
        this.offg.setColor(Color.black);
        this.offg.fillRect(0, 0, super.cbw, super.cbh);
        if (curid == this.loginid) {
            this.tg.draw(this.offg, super.mx, super.my, this.curt, true);
            if (!this.hexoutderivedp) {
                this.tfu.paint(this.offg);
                this.tfp.paint(this.offg);
            }
            if (this.pickingupp) {
                final String m = this.cio.getmsg();
                if (this.cio.donep) {
                    if (this.cio.successp) {
                        this.handlemsg("#opening");
                    }
                    else {
                        this.errmsg = this.cio.getmsg();
                    }
                    this.pickingupp = false;
                }
                else {
                    this.offg.setColor(Color.orange);
                    this.offg.drawString(m, super.cbx - g.getFontMetrics().stringWidth(m) / 2, super.cbh * 3 / 4);
                }
            }
            else {
                final String m = this.errmsg;
                this.offg.setColor(Color.red);
                this.offg.drawString(m, super.cbx - g.getFontMetrics().stringWidth(m) / 2, super.cbh * 3 / 4);
            }
        }
        else if (curid == this.envid) {
            this.tg.draw(this.offg, super.mx, super.my, this.curt, true);
            this.offg.setColor(this.xmasgreen);
            this.offg.fillRect(0, 0, 100, 64);
            this.offg.drawImage(this.shisimsg, 0, 0, this);
            this.offg.setColor(Color.white);
            if (super.mbutton) {
                this.textx -= this.lastmx - super.mx;
                this.texty -= this.lastmy - super.my;
            }
            this.rendermsg(this.offg);
            this.lastmx = super.mx;
            this.lastmy = super.my;
        }
        else if (curid == this.mainid) {
            if (this.lastid != this.mainid) {
                this.offg2.setColor(Color.black);
                this.offg2.fillRect(0, 0, super.cbw, super.cbh);
                this.tg.draw(this.offg2, super.mx, super.my, this.curt, false);
            }
            this.offg.drawImage(this.im2, 0, 0, this);
            this.offg.drawImage(this.shisims, 0, 0, this);
            this.tg.drawjustmousercheck(this.offg, super.mx, super.my, this.curt);
            this.pp.snowfall(this.offg);
            if (this.curt % 1000L > 500L) {
                this.offg.setColor(Color.white);
                this.envtype.draw(this.offg, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, this.envr.width / 2, this.envr.height / 2, null);
            }
            this.pp.prevrender = true;
            this.pp.drawnodespickup(this.offg, super.mbutton, super.mx, super.my, this.curt, this);
        }
        else {
            this.tg.draw(this.offg, super.mx, super.my, this.curt, true);
        }
        this.lastid = curid;
        this.offg.setColor(Color.gray);
        this.offg.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
        g.drawImage(this.im, 0, 0, this);
    }
}
