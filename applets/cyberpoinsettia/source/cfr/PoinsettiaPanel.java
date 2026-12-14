/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Panel;
import java.awt.Rectangle;
import java.awt.TextArea;
import java.util.Hashtable;
import java.util.Random;

class PoinsettiaPanel
extends IdlePanel2 {
    Random ran = new Random();
    Image pim;
    Image pim2;
    Image pim3;
    Image pim4;
    int pimw;
    int pimh;
    Image shisims;
    Image shisimsg;
    CyberIOPoinsettia cio;
    CalendarPart cal;
    boolean submittingp = false;
    Hashtable ht;
    TextField3 tf3;
    int palcmd = -1;
    Panel pan;
    Applet app;
    tg3 tg;
    Ctm ai = new Ctm();
    threed d3 = new threed();
    long openingid = -1L;
    long mainid = -1L;
    long envid = -1L;
    long submitid = -1L;
    long submittingid = -1L;
    long pickupid = -1L;
    boolean pickingupp = false;
    boolean pickupmodep = false;
    mycube cube;
    myenvelope envtype;
    String todefault = "cocard_mgr@pd.shiseido.co.jp";
    Color xmasgreen = Ctm.blend(Color.black, Ctm.blend(Color.green, Color.blue, 0.8f), 0.2f);
    int sproutx;
    int sprouty;
    boolean reqpanhide = false;
    boolean reqpanshow = false;
    boolean reqpan2hide = false;
    boolean cancelledp = false;
    String userid;
    String passwd;
    TextArea ta;
    Image[] pims = new Image[5];
    Image im;
    Image im2;
    Graphics offg;
    Graphics offg2;
    Rectangle envr;
    PoinsettiaPlant pp;
    boolean refreshp = false;
    boolean calupdatep = false;
    long curt;
    boolean mouseclickupp = false;
    boolean mouseclickdownp = false;
    int lastmx;
    int lastmy;
    long lastid = -1L;

    public String str(int n) {
        String s = this.app.getParameter("" + n);
        if (s == null) {
            System.out.println("couldn't get string '" + n + "'");
            return ":)";
        }
        return s;
    }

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

    public void initforsubmit() {
    }

    public PoinsettiaPanel(Applet a, String uid, String pwd, boolean sendp) {
        this.userid = uid;
        this.passwd = pwd;
        this.app = a;
        this.pickupmodep = !sendp;
        this.cio = new CyberIOPoinsettia(this.app);
        MediaTracker mt = new MediaTracker(this.app);
        if (sendp) {
            this.pim = this.app.getImage(this.app.getCodeBase(), "palettem3.GIF");
            this.pim2 = this.app.getImage(this.app.getCodeBase(), "palettem3b.GIF");
            this.pim3 = this.app.getImage(this.app.getCodeBase(), "palettem3c.GIF");
            this.pim4 = this.app.getImage(this.app.getCodeBase(), "palettem3d.GIF");
            this.pims[0] = this.pim;
            this.pims[1] = this.pim2;
            this.pims[2] = this.pim3;
            this.pims[3] = this.pim4;
        }
        this.shisims = this.app.getImage(this.app.getCodeBase(), "shissmall.GIF");
        this.shisimsg = this.app.getImage(this.app.getCodeBase(), "shissmallg.GIF");
        if (sendp) {
            mt.addImage(this.pim, 0);
            mt.addImage(this.pim2, 0);
            mt.addImage(this.pim3, 0);
            mt.addImage(this.pim4, 0);
            mt.addImage(this.shisims, 0);
            mt.addImage(this.shisimsg, 0);
        }
        try {
            mt.waitForID(0);
        }
        catch (InterruptedException interruptedException) {
            System.out.println("problem loading palette");
        }
        if (sendp) {
            this.pimw = this.pim.getWidth(this.app);
            this.pimh = this.pim.getHeight(this.app);
        }
        this.setLayout(null);
        this.pan = new Panel();
        this.add(this.pan);
        this.pan.reshape(64, 64, 252, 292);
        this.pan.setLayout(new BorderLayout());
        this.ta = new TextArea(this.str("init"), 400, 300);
        this.pan.add("Center", this.ta);
        this.pan.add("North", new Button(this.str("done")));
        this.pan.hide();
    }

    public void paint(Graphics g) {
        super.paint(g);
        this.refreshp = true;
        int gndh = this.cbh / 20;
        int gndbot = this.cbh - gndh;
        this.sproutx = this.cbx - 1;
        this.sprouty = gndbot - 72;
        if (this.im == null && this.cbw > 0) {
            int dy;
            float[] vext;
            this.tg = new tg3(this.ai, g, this.app, this, "System");
            this.im = this.createImage(this.cbw, this.cbh);
            this.im2 = this.createImage(this.cbw, this.cbh);
            this.cal = new CalendarPart(1, this.cbh * 3 / 7, this.cbw - 2, this.cbh / 3);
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
            this.openingid = this.tg.newpage("start", Color.black);
            float[] vs0 = null;
            float[] vs1 = null;
            this.tg.mkimg(1000L, 3500L, Color.black, Color.black, this.cbw - 17, 0, this.cbw - 17, -72, "maeda.GIF");
            this.tg.mkexttype(0, 3500L, 4500L, Color.white, Color.white, this.cbx, this.cby, this.cbx, this.cby, 0, 60, 0, 0, null).setdisappear(true).setmotiontype(7);
            int i = 0;
            while (i < 10) {
                vext = new float[5];
                vext[0] = (float)(Math.random() * Math.PI);
                vext[1] = (float)(Math.random() * Math.PI);
                vext[2] = (float)(Math.random() * Math.PI);
                if (i == 0) {
                    vs0 = vext;
                }
                if (i == 1) {
                    vs1 = vext;
                }
                this.tg.mkexttype(2, 5500L, 4500L, Color.red, this.xmasgreen, this.cbx, this.cby - 100 + 10 * i, this.cbx, this.cby, 0, 20 + i * 30, 0, 0, vext).setdisappear(true).setmotiontype(1);
                ++i;
            }
            this.tg.mkexttype(1, 5500L, 4500L, this.xmasgreen, Color.black, this.cbw / 2, -this.cbh, this.cbw / 2, this.cbh / 4, this.cbw * 2, this.cbh * 2, this.cbw / 2, this.cbh * 3 / 4, null).setmotiontype(7).setdisappear(true);
            this.tg.settransition("maintransit");
            this.mainid = this.tg.newpage("maintransit", Color.black);
            this.tg.mkexttype(0, 1000L, 800L, Color.black, Color.white, 53, 20, 53, 20, 0, 16, 0, 16, null).setappear(true).setmotiontype(7);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, this.cbw, 0, this.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 5, -30, 5, 30, "poinsett.GIF");
            this.envr = new Rectangle(this.cbx + 50 - 20, gndbot - 22, 40, 20);
            this.tg.mkexttype(3, 1000L, 600L, Color.black, Color.orange, this.cbx, this.cby, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, 0, 0, this.envr.width / 2, this.envr.height / 2, null).setmotiontype(2);
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, Color.black, Color.black, this.cbw - 48 - this.cbw - 6, gndbot - 20 - 6, this.cbw - 48 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#start");
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, Color.black, Color.black, this.cbw - 48 - this.cbw - 6, gndbot - 20 - 6, this.cbw - 24 - 6, gndbot - 20 - 6, "arrowr.GIF").setmotiontype(4), ">switchtocal");
            int n = 50;
            i = 0;
            while (i < n) {
                dy = 0;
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
            this.envid = this.tg.newpage("envelopeedit", Color.black);
            this.tg.mkexttype(0, Color.white, 53, 20, 0, 16, null);
            this.tg.mkexttype(3, Color.red, this.cbx, this.cby, this.envr.width / 2 * 9, this.envr.height / 2 * 9, null);
            this.tg.mkrect(this.xmasgreen, 0, 0, this.cbw, this.cbh);
            this.tg.autobuildtransition("main", "envelopeedit", 500L);
            this.tg.newpage("switchtocal", Color.black);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, this.cbw, 0, this.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this.tg.mkexttype(0, 1000L, 0L, Color.white, Color.white, 53, 20, this.cbx, 40, 0, 16, 0, 60, null);
            this.tg.mkexttype(3, 750L, 0L, Color.lightGray, Color.black, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2, this.envr.x + this.envr.width / 2 - this.cbw, this.envr.y + this.envr.height / 2, this.envr.width / 2, this.envr.height / 2, this.envr.width / 2, this.envr.height / 2, null).setdisappear(true);
            this.tg.setmotiontype(4);
            this.tg.mktext(1000L, 0L, Color.black, Color.red, this.cbw, gndbot - 60, this.cbx, gndbot - 60, this.str("submit"), 1);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, this.cbx - 48, 0, this.cbx - 48, 0, this.cbx - 48, gndbot - 65, this.cbx - 48, gndbot - 65 + 29);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, this.cbx + 47, this.cbh, this.cbx + 47, this.cbh, this.cbx + 47, gndbot - 65, this.cbx + 47, gndbot - 65 + 29);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, 0, gndbot - 65, 0, gndbot - 65, this.cbx - 48, gndbot - 65, this.cbx + 47, gndbot - 65);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, this.cbw, gndbot - 65 + 29, this.cbw, gndbot - 65 + 29, this.cbx - 48, gndbot - 65 + 29, this.cbx + 47, gndbot - 65 + 29);
            this.tg.setmouserect(this.tg.mkrect(100L, 0L, Color.black, Color.orange, this.cbx - 48, gndbot - 65, 96, 30, this.cbx - 48, gndbot - 65, 96, 30), "#submitting");
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, this.cbw - 48 - 6, gndbot - 20 - 6, this.cbw - 48 + 24 - 6, gndbot - 20 - 6, "arrowl.GIF"), "#main");
            i = 0;
            while (i < n) {
                dy = 0;
                if (i == 30) {
                    dy = 2;
                } else if (i == 31) {
                    dy = 4;
                } else if (i == 32) {
                    dy = 6;
                } else if (i == 33) {
                    dy = 8;
                }
                this.tg.mkline(500L, i * 20, this.xmasgreen, Color.black, (i + 1) * this.cbw / n, gndbot, i * this.cbw / n, this.cbh, (i + 1) * this.cbw / n - this.cbw, gndbot + dy, i * this.cbw / n - this.cbw, this.cbh).setdisappear(true);
                ++i;
            }
            int x = this.cbw / 2 - 140 + 16;
            int y = this.cbh / 4;
            int w = this.cbw - x - 64 + 32;
            this.tf3 = new TextField3(this.todefault, x, y, w, this);
            this.tg.mkword(500L, 0L, Color.black, Color.white, this.cbw, y + 24 - 8 - 12, x - 5, y + 24 - 8 - 12, this.str("sendto"), 2);
            this.tg.mkrect(1000L, 500L, Color.black, Color.white, x, y, 0, 24, x, y, w, 24).setappear(true);
            this.tg.mkline(750L, 0L, Color.green, Color.black, this.sproutx, gndbot, this.sproutx, this.sprouty, this.sproutx - this.cbw, gndbot, this.sproutx - this.cbw, this.sprouty).setdisappear(true);
            this.tg.settransition("submit");
            this.submitid = this.tg.autobuildstaticend("switchtocal", "submit", Color.black);
            this.submittingid = this.tg.newpage("submitting", Color.black);
            this.tg.mkexttype(0, 1000L, 0L, Color.white, Color.white, this.cbx, 40, this.cbx, 40, 0, 60, 0, 60, null);
            this.tg.mkrect(Color.black, this.cbx - 48, gndbot - 65 + 15, 96, 0).setdisappear(true);
            this.tg.mkrect(Color.black, x, y, 0, 24).setdisappear(true);
            this.tg.mkrect(Color.black, -this.cbw, 0, this.cbw, this.cbh);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, this.cbw, 0, this.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            vext = vs0;
            this.tg.mkexttype(2, 2000L, 300L, Color.black, Ctm.blend(Color.black, Color.red, 0.5f), this.cbx, this.cby, this.cbx, this.cby, 0, 40, 0, 80, vext);
            vext = vs1;
            this.tg.mkexttype(2, 2000L, 300L, Color.black, Ctm.blend(Color.black, this.xmasgreen, 0.5f), this.cbx, this.cby, this.cbx, this.cby, 0, 40, 0, 80, vext);
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, this.cbw - 48 - this.cbw, gndbot - 20 - 2, this.cbw - 48, gndbot - 20 - 2, "arrowl.GIF").setmotiontype(4), "#main");
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, this.cbw - 48 - this.cbw, gndbot - 20 - 2, this.cbw - 24, gndbot - 20 - 2, "arrowr.GIF").setmotiontype(4), "!start");
            this.tg.setpage("start");
            this.start();
        }
    }

    public boolean keyDown(Event ev, int key) {
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.keyDown(key);
            return true;
        }
        return super.keyDown(ev, key);
    }

    public boolean action(Event ev, Object what) {
        if (ev.target instanceof Button) {
            Button b = (Button)ev.target;
            if (b.getLabel().equals(this.str("submit"))) {
                this.reqpan2hide = true;
            } else if (b.getLabel().equals(this.str("done"))) {
                this.reqpanhide = true;
            } else if (b.getLabel().equals(this.str("back"))) {
                this.reqpan2hide = true;
                this.cancelledp = true;
            }
            return true;
        }
        return false;
    }

    public void handlemsg(String s1) {
        String s = s1.substring(1);
        this.pause();
        if (s.equals("switchtocal")) {
            this.tf3.setText(this.todefault);
        }
        if (this.submittingp && !this.cio.donep) {
            this.cio.msg("Aborting");
            this.cio.stop();
        }
        this.pickingupp = false;
        this.submittingp = false;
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
            this.pp.clearnodes();
            this.tg.transit2(s);
            this.refreshp = true;
            this.unpause();
            return;
        }
        this.unpause();
    }

    public boolean mouseUp(Event ev, int x, int y) {
        this.pp.nodedrag = -1;
        this.palcmd = -1;
        this.mouseclickupp = true;
        this.pp.prevrender = false;
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseUp(x, y);
        }
        return true;
    }

    public boolean mouseDrag(Event ev, int x, int y) {
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseDrag(x, y);
        }
        return true;
    }

    public boolean mouseDown(Event ev, int x, int y) {
        this.tg.checkmousedown(x, y);
        this.lastmx = x;
        this.lastmy = y;
        this.mouseclickdownp = true;
        String msg = this.tg.getmsg();
        if (msg != null) {
            this.handlemsg(msg);
            return true;
        }
        if (this.tg.curpage.id == this.mainid) {
            if (this.envr.inside(x, y)) {
                this.tg.transit2("envelopeedit");
            } else if (x > this.pp.palmx && x < this.pp.palmx + this.pimw && y > this.pp.palmy && y < this.pp.palmy + this.pimh) {
                this.palcmd = (x - this.pp.palmx) / 16;
                if (this.palcmd >= 4) {
                    this.pp.prevrender = true;
                }
            } else {
                this.pp.selnode = -1;
                this.palcmd = -1;
                this.pp.palmx = 0;
                this.pp.palmy = 0;
                this.pp.nodedrag = this.pp.nodehittest(x, y);
            }
        } else if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseDown(x, y);
        }
        return true;
    }

    public void redraw(Graphics g) {
        long curid = this.tg.curpage.id;
        this.curt = System.currentTimeMillis();
        this.offg.setColor(Color.black);
        this.offg.fillRect(0, 0, this.cbw, this.cbh);
        if (this.reqpanhide) {
            this.reqpanhide = false;
            this.pan.hide();
            this.tg.transit2("main");
            return;
        }
        if (curid == this.envid) {
            if (!this.pan.isVisible()) {
                g.setColor(this.xmasgreen);
                g.fillRect(0, 0, 100, 64);
                g.drawImage(this.shisimsg, 0, 0, this);
                this.pan.show();
            }
            return;
        }
        if (curid == this.submitid) {
            this.tf3.paint(g);
            if (this.refreshp) {
                this.cal.paint(g);
            }
            this.refreshp = false;
            if (this.calupdatep) {
                this.cal.mypaint(false, g);
            }
            this.tg.drawjustmousercheck(g, this.mx, this.my, this.curt);
            if (this.mouseclickdownp) {
                this.cal.mymouse(this.mx, this.my, true, g);
                this.mouseclickdownp = false;
                return;
            }
            if (this.mouseclickupp) {
                this.cal.mymouse(this.mx, this.my, false, g);
                this.mouseclickupp = false;
            }
            return;
        }
        if (curid == this.submittingid) {
            if (!this.submittingp) {
                this.cio.submitCard(this.pp.ff, 128, this.tf3.getText(), this.cal.getDate(), this.ta.getText(), this.userid, this.passwd);
                this.submittingp = true;
            } else {
                String m = this.cio.getmsg();
                this.tg.draw(this.offg, this.mx, this.my, this.curt, true);
                if (this.cio.successp) {
                    this.offg.setColor(Color.green);
                    this.offg.drawString(m, this.cbx - g.getFontMetrics().stringWidth(m) / 2, this.cby);
                    m = this.str("confirm");
                    this.offg.drawString(m, this.cbx - g.getFontMetrics().stringWidth(m) / 2, this.cby + 16);
                } else {
                    this.offg.setColor(Color.orange);
                    this.offg.drawString(m, this.cbx - g.getFontMetrics().stringWidth(m) / 2, this.cby);
                }
            }
            this.lastid = curid;
            this.offg.setColor(Color.gray);
            this.offg.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
            g.drawImage(this.im, 0, 0, this);
            return;
        }
        if (curid == this.mainid) {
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
            this.pp.prevrender = false;
            if (this.pp.nodedrag != -1) {
                this.pp.selnode = this.pp.nodedrag;
                if (this.pp.selnode > 0) {
                    this.pp.xlatenode(this.pp.selnode, this.mx - this.lastmx, this.my - this.lastmy);
                    this.lastmx = this.mx;
                    this.lastmy = this.my;
                } else {
                    int dy = this.my - this.lastmy;
                    if (this.pp.ff[this.pp.selnode].y + dy < this.sprouty) {
                        this.pp.xlatenode(this.pp.selnode, 0, dy);
                        this.lastmx = this.mx;
                        this.lastmy = this.my;
                    }
                }
            }
            if (this.mbutton && this.pp.selnode >= 0) {
                switch (this.palcmd) {
                    case 0: {
                        this.pp.colornode(this.pp.selnode, 'r');
                        break;
                    }
                    case 1: {
                        this.pp.colornode(this.pp.selnode, 'g');
                        break;
                    }
                    case 2: {
                        if (this.pp.ff[this.pp.selnode].n == 0) {
                            this.pp.grownode(this.pp.selnode);
                            this.pp.grownode(this.pp.selnode);
                            this.pp.grownode(this.pp.selnode);
                        } else {
                            this.pp.killnode(this.pp.selnode);
                        }
                        this.palcmd = -1;
                        break;
                    }
                    default: {
                        if (this.palcmd < 3) break;
                        this.pp.prevrender = true;
                        break;
                    }
                }
            }
            this.pp.drawnodesall(this.offg, this.mbutton, this.mx, this.my, this.pims, this.curt, this);
        } else {
            this.tg.draw(this.offg, this.mx, this.my, this.curt, true);
        }
        this.lastid = curid;
        this.offg.setColor(Color.gray);
        this.offg.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        g.drawImage(this.im, 0, 0, this);
    }
}
