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
import java.util.Hashtable;
import java.util.Vector;

class PoinsettiaPickupPanel
extends IdlePanel2 {
    Applet app;
    public boolean hexoutderivedp = false;
    CyberIOPoinsettia cio;
    Image shisims;
    Image maedaim;
    Image shisimsg;
    tg3 tg;
    Ctm ai = new Ctm();
    threed d3 = new threed();
    Color xmasgreen = Ctm.blend(Color.black, Ctm.blend(Color.green, Color.blue, 0.8f), 0.2f);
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
    boolean refreshp = false;
    boolean pickingupp = false;
    String errmsg = "";
    Vector tv;
    int tlead = 15;
    int textx;
    int texty;
    Font myf = new Font("System", 0, 12);
    int lastmx;
    int lastmy;
    long curt;
    long lastid = -1L;

    public String str(String s) {
        String ms;
        if (this.ht == null) {
            this.ht = new Hashtable();
            this.ht.put("done", "done");
            this.ht.put("submit", "submit");
            this.ht.put("back", "back");
            this.ht.put("init", "Enter text.");
            this.ht.put("sendto", "To:");
            this.ht.put("confirm", "SENDOK: The number above is your confirmation number.");
        }
        if ((ms = this.app.getParameter(s)) == null) {
            s = (String)this.ht.get(s);
            System.out.println("couldn't get string '" + s + "'");
            if (s != null) {
                return s;
            }
            return ":)";
        }
        return ms;
    }

    public PoinsettiaPickupPanel(Applet a) {
        this.app = a;
        this.cio = new CyberIOPoinsettia(this.app);
        MediaTracker mt = new MediaTracker(this.app);
        this.shisims = this.app.getImage(this.app.getCodeBase(), "shissmall.GIF");
        this.shisimsg = this.app.getImage(this.app.getCodeBase(), "shissmallg.GIF");
        mt.addImage(this.shisims, 0);
        mt.addImage(this.shisimsg, 0);
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading palette");
        }
        this.hexstr = this.str("hexdata");
        if (this.hexstr != null) {
            this.hexoutderivedp = true;
        }
    }

    public void paint(Graphics g) {
        super.paint(g);
        int gndh = this.cbh / 20;
        int gndbot = this.cbh - gndh;
        this.sproutx = this.cbx - 1;
        this.sprouty = gndbot - 72;
        if (this.im == null && this.cbw > 0) {
            String passwd0;
            String login0;
            this.tg = new tg3(this.ai, g, this.app, this, "System");
            this.im = this.createImage(this.cbw, this.cbh);
            this.im2 = this.createImage(this.cbw, this.cbh);
            this.offg = this.im.getGraphics();
            this.offg2 = this.im2.getGraphics();
            g.setColor(this.xmasgreen);
            g.fillRect(0, 0, this.cbw, this.cbh);
            this.tg.addexttype(new my3(this.shisims));
            this.tg.addexttype(new mytriangle());
            this.cube = new mycube(this.d3);
            this.tg.addexttype(this.cube);
            this.envtype = new myenvelope();
            this.tg.addexttype(this.envtype);
            this.pp = new PoinsettiaPlant(this.sproutx, this.sprouty, this.cbw, this.cbh, this.xmasgreen, Ctm.blend(this.xmasgreen, Color.yellow, 0.5f), this.cube);
            this.loginid = this.tg.newpage("login", Color.black);
            this.tg.mkexttype(0, 2000L, 1000L, Color.black, Color.white, this.cbx, 40, this.cbx, 40, 0, 0, 0, 60, null).setmotiontype(2);
            this.tg.mkimg(1000L, 2000L, Color.black, Color.black, this.cbw - 15, -62, this.cbw - 15, this.cbh - 62, "maeda.GIF").setmotiontype(4);
            int w = 200;
            if (this.str("pickupuser") == null) {
                login0 = "orch0098";
                passwd0 = "04482593";
            } else {
                login0 = this.str("pickupuser");
                passwd0 = this.str("pickuppasswd");
            }
            if (!this.hexoutderivedp) {
                int a = this.cbx - w / 2 + 40;
                int b = this.cby;
                this.tfu = new TextField3(login0, a, b, w, this);
                this.tg.mkword(Color.white, a - 4, b + 4, "card id:", 2);
                this.tfp = new TextField3(passwd0, a, b + 32, w, this);
                this.tg.mkword(Color.white, a - 4, b + 4 + 32, "password:", 2);
                this.tfu.setnext(this.tfp);
                this.tfp.setnext(this.tfu);
                this.tfp.deselect();
                this.tg.setmotiontype(4);
                this.tg.mktext(1000L, 1000L, Color.black, Color.red, this.cbw, gndbot - 60, this.cbx, gndbot - 60, this.str("submit"), 1);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, this.cbx - 48, 0, this.cbx - 48, 0, this.cbx - 48, gndbot - 65, this.cbx - 48, gndbot - 65 + 29);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, this.cbx + 47, this.cbh, this.cbx + 47, this.cbh, this.cbx + 47, gndbot - 65, this.cbx + 47, gndbot - 65 + 29);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, 0, gndbot - 65, 0, gndbot - 65, this.cbx - 48, gndbot - 65, this.cbx + 47, gndbot - 65);
                this.tg.mkline(1300L, 1000L, Color.black, this.xmasgreen, this.cbw, gndbot - 65 + 29, this.cbw, gndbot - 65 + 29, this.cbx - 48, gndbot - 65 + 29, this.cbx + 47, gndbot - 65 + 29);
                this.tg.setmouserect(this.tg.mkrect(500L, 1000L, Color.black, Color.orange, this.cbx - 48, gndbot - 65, 96, 30, this.cbx - 48, gndbot - 65, 96, 30), "!opening");
            } else {
                this.cio.pickuphex(this.hexstr, this.pp.ff, 128);
                this.tg.settransition("login2opening");
            }
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            float[] vext = new float[5];
            vext[0] = (float)(Math.random() * Math.PI);
            vext[1] = (float)(Math.random() * Math.PI);
            vext[2] = (float)(Math.random() * Math.PI);
            this.vs0 = vext;
            this.tg.mkexttype(2, 1500L, 500L, Color.black, Ctm.blend(Color.black, Color.red, 0.5f), this.cbx, this.cby, this.cbx, this.cby, 0, 40, 0, 80, vext);
            vext = new float[5];
            vext[0] = (float)(Math.random() * Math.PI);
            vext[1] = (float)(Math.random() * Math.PI);
            vext[2] = (float)(Math.random() * Math.PI);
            this.vs1 = vext;
            this.tg.mkexttype(2, 1500L, 500L, Color.black, Ctm.blend(Color.black, this.xmasgreen, 0.5f), this.cbx, this.cby, this.cbx, this.cby, 0, 40, 0, 80, vext);
            if (this.hexoutderivedp) {
                this.tg.mkrect(6000L, 0L, Color.black, Color.black, 0, 0, 0, 0, 0, 0, 0, 0);
            }
            this.openingid = this.tg.newpage("opening", Color.black);
            this.tg.mkimg(1000L, 3500L, Color.black, Color.black, this.cbw - 15, 0, this.cbw - 15, -72, "maeda.GIF");
            this.tg.mkexttype(0, 3500L, 4500L, Color.white, Color.white, this.cbx, this.cby, this.cbx, this.cby, 0, 60, 0, 0, null).setdisappear(true).setmotiontype(7);
            int i = 0;
            while (i < 10) {
                vext = new float[5];
                vext[0] = (float)(Math.random() * Math.PI);
                vext[1] = (float)(Math.random() * Math.PI);
                vext[2] = (float)(Math.random() * Math.PI);
                if (i == 0) {
                    vext = this.vs0;
                } else if (i == 1) {
                    vext = this.vs1;
                }
                this.tg.mkexttype(2, 5500L, 4500L, Color.red, this.xmasgreen, this.cbx, this.cby - 100 + 10 * i, this.cbx, this.cby, 0, 20 + i * 30, 0, 0, vext).setdisappear(true).setmotiontype(1);
                ++i;
            }
            this.tg.mkexttype(1, 5500L, 4500L, this.xmasgreen, Color.black, this.cbw / 2, -this.cbh, this.cbw / 2, this.cbh / 4, this.cbw * 2, this.cbh * 2, this.cbw / 2, this.cbh * 3 / 4, null).setmotiontype(7).setdisappear(true);
            this.tg.settransition("maintransit");
            this.mainid = this.tg.newpage("maintransit", Color.black);
            this.tg.mkexttype(0, 1000L, 800L, Color.black, Color.white, 53, 20, 53, 20, 0, 16, 0, 16, null).setappear(true).setmotiontype(7);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, this.cbw, 0, this.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this.envr = new Rectangle(this.cbx + 50 - 20, gndbot - 22, 40, 20);
            this.tg.mkexttype(3, 1000L, 600L, Color.black, Color.orange, this.cbx, this.cby, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, 0, 0, this.envr.width / 2, this.envr.height / 2, null).setmotiontype(2);
            this.tg.setmouserect(this.tg.mkimg(750L, 750L, Color.black, Color.black, this.cbw - 48 - this.cbw - 6, gndbot - 20 - 6, this.cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#login");
            int n = 50;
            i = 0;
            while (i < n) {
                int dy = 0;
                if (i == 30) {
                    dy = 2;
                } else if (i == 31) {
                    dy = 4;
                } else if (i == 32) {
                    dy = 6;
                } else if (i == 33) {
                    dy = 8;
                }
                this.tg.mkline(1200L, i * 20, Color.white, this.xmasgreen, i * this.cbw / n, gndbot + gndh, (i + 1) * this.cbw / n, this.cbh + gndh, (i + 1) * this.cbw / n, gndbot + dy, i * this.cbw / n, this.cbh);
                ++i;
            }
            this.tg.mkline(750L, 600L, Color.red, Color.yellow, this.sproutx, this.cby, this.sproutx, this.cby - 1, this.sproutx, this.cbh, this.sproutx, this.cbh + 1).setmotiontype(7).setdisappear(true);
            this.tg.mkline(1000L, 1350L, Color.yellow, this.xmasgreen, this.sproutx, this.cbh, this.sproutx, this.cbh + 1, this.sproutx, this.cbh, this.sproutx, this.sprouty).setmotiontype(5).setappear(true);
            this.tg.settransition("main");
            this.mainid = this.tg.autobuildstaticend("maintransit", "main", Color.black);
            this.tg.setmotiontype(4);
            this.envid = this.tg.newpage("message", Color.black);
            this.tg.mkexttype(0, Color.white, 53, 20, 0, 16, null);
            this.tg.mkexttype(3, Color.red, this.cbx, this.cby, this.envr.width / 2 * 9, this.envr.height / 2 * 9, null);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, this.cbw, 0, this.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, this.cby, 0, this.cby, "poinsett.GIF");
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, this.xmasgreen, this.xmasgreen, this.cbw - 24 - 6, gndbot - 20 - 6, this.cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#main");
            this.tg.mkrect(this.xmasgreen, 0, 0, this.cbw, this.cbh);
            this.tg.autobuildtransition("main", "message", 500L);
            if (this.hexoutderivedp) {
                this.tg.autobuildtransition("login", "opening", 1500L);
            }
            this.tg.setpage("login");
            this.start();
        }
    }

    public boolean keyDown(Event ev, int key) {
        super.keyDown(ev, key);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            if (this.tfu.activep) {
                this.tfu.keyDown(key);
            } else {
                this.tfp.keyDown(key);
            }
        }
        return true;
    }

    public void setmessage(String s) {
        int slen = s.length();
        String curs = "";
        this.tv = null;
        this.tv = new Vector();
        int i = 0;
        while (i < slen) {
            char c = s.charAt(i);
            if (c == '\n') {
                this.tv.addElement(curs);
                curs = "";
            } else {
                curs = curs + c;
            }
            ++i;
        }
        if (!curs.equals("")) {
            this.tv.addElement(curs);
        }
        Graphics g = this.getGraphics();
        g.setFont(this.myf);
        int maxw = 0;
        i = 0;
        while (i < this.tv.size()) {
            int len = g.getFontMetrics().stringWidth((String)this.tv.elementAt(i));
            if (len > maxw) {
                maxw = len;
            }
            ++i;
        }
        this.textx = 97;
        this.texty = 97;
    }

    public void rendermsg(Graphics g) {
        int x = this.textx;
        int y = this.texty + this.tlead;
        g.setFont(this.myf);
        int i = 0;
        while (i < this.tv.size()) {
            g.drawString((String)this.tv.elementAt(i), x, y);
            y += this.tlead;
            ++i;
        }
    }

    public void handlemsg(String s1) {
        String s = s1.substring(1);
        this.errmsg = "";
        this.pause();
        if (s1.startsWith("#")) {
            this.tg.transit2(s);
            this.refreshp = true;
            this.unpause();
            return;
        }
        if (s1.startsWith(">")) {
            this.tg.setpage(s);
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

    public boolean mouseDrag(Event ev, int x, int y) {
        super.mouseDrag(ev, x, y);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseDrag(x, y);
            this.tfp.mouseDrag(x, y);
        }
        return true;
    }

    public boolean mouseUp(Event ev, int x, int y) {
        super.mouseUp(ev, x, y);
        if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseUp(x, y);
            this.tfp.mouseUp(x, y);
        }
        return true;
    }

    public boolean mouseDown(Event ev, int x, int y) {
        super.mouseDown(ev, x, y);
        this.tg.checkmousedown(x, y);
        this.lastmx = x;
        this.lastmy = y;
        String msg = this.tg.getmsg();
        if (msg != null) {
            this.handlemsg(msg);
            return true;
        }
        if (this.tg.curpage.id == this.mainid) {
            if (this.envr.inside(x, y)) {
                this.setmessage(this.cio.pickupmsg);
                this.tg.transit2("message");
            }
        } else if (this.tg.curpage.id == this.loginid && !this.hexoutderivedp) {
            this.tfu.mouseDown(x, y);
            this.tfp.mouseDown(x, y);
        }
        return true;
    }

    public void redraw(Graphics g) {
        long curid = this.tg.curpage.id;
        this.curt = System.currentTimeMillis();
        this.offg.setColor(Color.black);
        this.offg.fillRect(0, 0, this.cbw, this.cbh);
        if (curid == this.loginid) {
            this.tg.draw(this.offg, this.mx, this.my, this.curt, true);
            if (!this.hexoutderivedp) {
                this.tfu.paint(this.offg);
                this.tfp.paint(this.offg);
            }
            if (this.pickingupp) {
                String m = this.cio.getmsg();
                if (this.cio.donep) {
                    if (this.cio.successp) {
                        this.handlemsg("#opening");
                    } else {
                        this.errmsg = this.cio.getmsg();
                    }
                    this.pickingupp = false;
                } else {
                    this.offg.setColor(Color.orange);
                    this.offg.drawString(m, this.cbx - g.getFontMetrics().stringWidth(m) / 2, this.cbh * 3 / 4);
                }
            } else {
                String m = this.errmsg;
                this.offg.setColor(Color.red);
                this.offg.drawString(m, this.cbx - g.getFontMetrics().stringWidth(m) / 2, this.cbh * 3 / 4);
            }
        } else if (curid == this.envid) {
            this.tg.draw(this.offg, this.mx, this.my, this.curt, true);
            this.offg.setColor(this.xmasgreen);
            this.offg.fillRect(0, 0, 100, 64);
            this.offg.drawImage(this.shisimsg, 0, 0, this);
            this.offg.setColor(Color.white);
            if (this.mbutton) {
                this.textx -= this.lastmx - this.mx;
                this.texty -= this.lastmy - this.my;
            }
            this.rendermsg(this.offg);
            this.lastmx = this.mx;
            this.lastmy = this.my;
        } else if (curid == this.mainid) {
            if (this.lastid != this.mainid) {
                this.offg2.setColor(Color.black);
                this.offg2.fillRect(0, 0, this.cbw, this.cbh);
                this.tg.draw(this.offg2, this.mx, this.my, this.curt, false);
            }
            this.offg.drawImage(this.im2, 0, 0, this);
            this.offg.drawImage(this.shisims, 0, 0, this);
            this.tg.drawjustmousercheck(this.offg, this.mx, this.my, this.curt);
            this.pp.snowfall(this.offg);
            if (this.curt % 1000L > 500L) {
                this.offg.setColor(Color.white);
                this.envtype.draw(this.offg, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, this.envr.width / 2, this.envr.height / 2, null);
            }
            this.pp.prevrender = true;
            this.pp.drawnodespickup(this.offg, this.mbutton, this.mx, this.my, this.curt, this);
        } else {
            this.tg.draw(this.offg, this.mx, this.my, this.curt, true);
        }
        this.lastid = curid;
        this.offg.setColor(Color.gray);
        this.offg.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        g.drawImage(this.im, 0, 0, this);
    }
}
