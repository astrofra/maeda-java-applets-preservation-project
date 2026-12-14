import java.awt.Event;
import java.awt.Button;
import java.awt.BorderLayout;
import java.awt.LayoutManager;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.TextArea;
import java.awt.Color;
import java.applet.Applet;
import java.awt.Panel;
import java.util.Hashtable;
import java.awt.Image;
import java.util.Random;

// 
// Decompiled by Procyon v0.6.0
// 

class PoinsettiaPanel extends IdlePanel2
{
    Random ran;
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
    boolean submittingp;
    Hashtable ht;
    TextField3 tf3;
    int palcmd;
    Panel pan;
    Applet app;
    tg3 tg;
    Ctm ai;
    threed d3;
    long openingid;
    long mainid;
    long envid;
    long submitid;
    long submittingid;
    long pickupid;
    boolean pickingupp;
    boolean pickupmodep;
    mycube cube;
    myenvelope envtype;
    String todefault;
    Color xmasgreen;
    int sproutx;
    int sprouty;
    boolean reqpanhide;
    boolean reqpanshow;
    boolean reqpan2hide;
    boolean cancelledp;
    String userid;
    String passwd;
    TextArea ta;
    Image[] pims;
    Image im;
    Image im2;
    Graphics offg;
    Graphics offg2;
    Rectangle envr;
    PoinsettiaPlant pp;
    boolean refreshp;
    boolean calupdatep;
    long curt;
    boolean mouseclickupp;
    boolean mouseclickdownp;
    int lastmx;
    int lastmy;
    long lastid;
    
    public String str(final int n) {
        final String s = this.app.getParameter("" + n);
        if (s == null) {
            System.out.println("couldn't get string '" + n + "'");
            return ":)";
        }
        return s;
    }
    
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
    
    public void initforsubmit() {
    }
    
    public PoinsettiaPanel(final Applet a, final String uid, final String pwd, final boolean sendp) {
        this.ran = new Random();
        this.submittingp = false;
        this.palcmd = -1;
        this.ai = new Ctm();
        this.d3 = new threed();
        this.openingid = -1L;
        this.mainid = -1L;
        this.envid = -1L;
        this.submitid = -1L;
        this.submittingid = -1L;
        this.pickupid = -1L;
        this.pickingupp = false;
        this.pickupmodep = false;
        this.todefault = "cocard_mgr@pd.shiseido.co.jp";
        this.xmasgreen = Ctm.blend(Color.black, Ctm.blend(Color.green, Color.blue, 0.8f), 0.2f);
        this.reqpanhide = false;
        this.reqpanshow = false;
        this.reqpan2hide = false;
        this.cancelledp = false;
        this.pims = new Image[5];
        this.refreshp = false;
        this.calupdatep = false;
        this.mouseclickupp = false;
        this.mouseclickdownp = false;
        this.lastid = -1L;
        this.userid = uid;
        this.passwd = pwd;
        this.app = a;
        this.pickupmodep = !sendp;
        this.cio = new CyberIOPoinsettia(this.app);
        final MediaTracker mt = new MediaTracker(this.app);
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
        catch (final InterruptedException ex) {
            System.out.println("problem loading palette");
        }
        if (sendp) {
            this.pimw = this.pim.getWidth(this.app);
            this.pimh = this.pim.getHeight(this.app);
        }
        this.setLayout(null);
        this.add(this.pan = new Panel());
        this.pan.reshape(64, 64, 252, 292);
        this.pan.setLayout(new BorderLayout());
        this.pan.add("Center", this.ta = new TextArea(this.str("init"), 400, 300));
        this.pan.add("North", new Button(this.str("done")));
        this.pan.hide();
    }
    
    public void paint(final Graphics g) {
        super.paint(g);
        this.refreshp = true;
        final int gndh = super.cbh / 20;
        final int gndbot = super.cbh - gndh;
        this.sproutx = super.cbx - 1;
        this.sprouty = gndbot - 72;
        if (this.im == null && super.cbw > 0) {
            this.tg = new tg3(this.ai, g, this.app, this, "System");
            this.im = this.createImage(super.cbw, super.cbh);
            this.im2 = this.createImage(super.cbw, super.cbh);
            this.cal = new CalendarPart(1, super.cbh * 3 / 7, super.cbw - 2, super.cbh / 3);
            this.offg = this.im.getGraphics();
            this.offg2 = this.im2.getGraphics();
            g.setColor(this.xmasgreen);
            g.fillRect(0, 0, super.cbw, super.cbh);
            this.tg.addexttype(new my3(this.shisims));
            this.tg.addexttype(new mytriangle());
            this.tg.addexttype(this.cube = new mycube(this.d3));
            this.tg.addexttype(this.envtype = new myenvelope());
            this.pp = new PoinsettiaPlant(this.sproutx, this.sprouty, super.cbw, super.cbh, this.xmasgreen, Ctm.blend(this.xmasgreen, Color.yellow, 0.5f), this.cube);
            this.openingid = this.tg.newpage("start", Color.black);
            float[] vs0 = null;
            float[] vs2 = null;
            this.tg.mkimg(1000L, 3500L, Color.black, Color.black, super.cbw - 17, 0, super.cbw - 17, -72, "maeda.GIF");
            this.tg.mkexttype(0, 3500L, 4500L, Color.white, Color.white, super.cbx, super.cby, super.cbx, super.cby, 0, 60, 0, 0, null).setdisappear(true).setmotiontype(7);
            for (int i = 0; i < 10; ++i) {
                final float[] vext = { (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), (float)(Math.random() * 3.141592653589793), 0.0f, 0.0f };
                if (i == 0) {
                    vs0 = vext;
                }
                if (i == 1) {
                    vs2 = vext;
                }
                this.tg.mkexttype(2, 5500L, 4500L, Color.red, this.xmasgreen, super.cbx, super.cby - 100 + 10 * i, super.cbx, super.cby, 0, 20 + i * 30, 0, 0, vext).setdisappear(true).setmotiontype(1);
            }
            this.tg.mkexttype(1, 5500L, 4500L, this.xmasgreen, Color.black, super.cbw / 2, -super.cbh, super.cbw / 2, super.cbh / 4, super.cbw * 2, super.cbh * 2, super.cbw / 2, super.cbh * 3 / 4, null).setmotiontype(7).setdisappear(true);
            this.tg.settransition("maintransit");
            this.mainid = this.tg.newpage("maintransit", Color.black);
            this.tg.mkexttype(0, 1000L, 800L, Color.black, Color.white, 53, 20, 53, 20, 0, 16, 0, 16, null).setappear(true).setmotiontype(7);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, super.cbw, 0, super.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 5, -30, 5, 30, "poinsett.GIF");
            this.envr = new Rectangle(super.cbx + 50 - 20, gndbot - 22, 40, 20);
            this.tg.mkexttype(3, 1000L, 600L, Color.black, Color.orange, super.cbx, super.cby, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2 + 2, 0, 0, this.envr.width / 2, this.envr.height / 2, null).setmotiontype(2);
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, Color.black, Color.black, super.cbw - 48 - super.cbw - 6, gndbot - 20 - 6, super.cbw - 48 - 6, gndbot - 20 - 6, "arrowl.GIF").setmotiontype(4), "#start");
            this.tg.setmouserect(this.tg.mkimg(750L, 1350L, Color.black, Color.black, super.cbw - 48 - super.cbw - 6, gndbot - 20 - 6, super.cbw - 24 - 6, gndbot - 20 - 6, "arrowr.GIF").setmotiontype(4), ">switchtocal");
            final int n = 50;
            for (int i = 0; i < n; ++i) {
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
            this.envid = this.tg.newpage("envelopeedit", Color.black);
            this.tg.mkexttype(0, Color.white, 53, 20, 0, 16, null);
            this.tg.mkexttype(3, Color.red, super.cbx, super.cby, this.envr.width / 2 * 9, this.envr.height / 2 * 9, null);
            this.tg.mkrect(this.xmasgreen, 0, 0, super.cbw, super.cbh);
            this.tg.autobuildtransition("main", "envelopeedit", 500L);
            this.tg.newpage("switchtocal", Color.black);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, super.cbw, 0, super.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this.tg.mkexttype(0, 1000L, 0L, Color.white, Color.white, 53, 20, super.cbx, 40, 0, 16, 0, 60, null);
            this.tg.mkexttype(3, 750L, 0L, Color.lightGray, Color.black, this.envr.x + this.envr.width / 2, this.envr.y + this.envr.height / 2, this.envr.x + this.envr.width / 2 - super.cbw, this.envr.y + this.envr.height / 2, this.envr.width / 2, this.envr.height / 2, this.envr.width / 2, this.envr.height / 2, null).setdisappear(true);
            this.tg.setmotiontype(4);
            this.tg.mktext(1000L, 0L, Color.black, Color.red, super.cbw, gndbot - 60, super.cbx, gndbot - 60, this.str("submit"), 1);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, super.cbx - 48, 0, super.cbx - 48, 0, super.cbx - 48, gndbot - 65, super.cbx - 48, gndbot - 65 + 29);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, super.cbx + 47, super.cbh, super.cbx + 47, super.cbh, super.cbx + 47, gndbot - 65, super.cbx + 47, gndbot - 65 + 29);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, 0, gndbot - 65, 0, gndbot - 65, super.cbx - 48, gndbot - 65, super.cbx + 47, gndbot - 65);
            this.tg.mkline(1300L, 100L, Color.black, this.xmasgreen, super.cbw, gndbot - 65 + 29, super.cbw, gndbot - 65 + 29, super.cbx - 48, gndbot - 65 + 29, super.cbx + 47, gndbot - 65 + 29);
            this.tg.setmouserect(this.tg.mkrect(100L, 0L, Color.black, Color.orange, super.cbx - 48, gndbot - 65, 96, 30, super.cbx - 48, gndbot - 65, 96, 30), "#submitting");
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, super.cbw - 48 - 6, gndbot - 20 - 6, super.cbw - 48 + 24 - 6, gndbot - 20 - 6, "arrowl.GIF"), "#main");
            for (int i = 0; i < n; ++i) {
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
                this.tg.mkline(500L, i * 20, this.xmasgreen, Color.black, (i + 1) * super.cbw / n, gndbot, i * super.cbw / n, super.cbh, (i + 1) * super.cbw / n - super.cbw, gndbot + dy, i * super.cbw / n - super.cbw, super.cbh).setdisappear(true);
            }
            final int x;
            final int y;
            final int w;
            this.tf3 = new TextField3(this.todefault, x = super.cbw / 2 - 140 + 16, y = super.cbh / 4, w = super.cbw - x - 64 + 32, this);
            this.tg.mkword(500L, 0L, Color.black, Color.white, super.cbw, y + 24 - 8 - 12, x - 5, y + 24 - 8 - 12, this.str("sendto"), 2);
            this.tg.mkrect(1000L, 500L, Color.black, Color.white, x, y, 0, 24, x, y, w, 24).setappear(true);
            this.tg.mkline(750L, 0L, Color.green, Color.black, this.sproutx, gndbot, this.sproutx, this.sprouty, this.sproutx - super.cbw, gndbot, this.sproutx - super.cbw, this.sprouty).setdisappear(true);
            this.tg.settransition("submit");
            this.submitid = this.tg.autobuildstaticend("switchtocal", "submit", Color.black);
            this.submittingid = this.tg.newpage("submitting", Color.black);
            this.tg.mkexttype(0, 1000L, 0L, Color.white, Color.white, super.cbx, 40, super.cbx, 40, 0, 60, 0, 60, null);
            this.tg.mkrect(Color.black, super.cbx - 48, gndbot - 65 + 15, 96, 0).setdisappear(true);
            this.tg.mkrect(Color.black, x, y, 0, 24).setdisappear(true);
            this.tg.mkrect(Color.black, -super.cbw, 0, super.cbw, super.cbh);
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, super.cbw, 0, super.cbw, 0, "maeda.GIF");
            this.tg.mkimg(1000L, 0L, Color.black, Color.black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            float[] vext = vs0;
            this.tg.mkexttype(2, 2000L, 300L, Color.black, Ctm.blend(Color.black, Color.red, 0.5f), super.cbx, super.cby, super.cbx, super.cby, 0, 40, 0, 80, vext);
            vext = vs2;
            this.tg.mkexttype(2, 2000L, 300L, Color.black, Ctm.blend(Color.black, this.xmasgreen, 0.5f), super.cbx, super.cby, super.cbx, super.cby, 0, 40, 0, 80, vext);
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, super.cbw - 48 - super.cbw, gndbot - 20 - 2, super.cbw - 48, gndbot - 20 - 2, "arrowl.GIF").setmotiontype(4), "#main");
            this.tg.setmouserect(this.tg.mkimg(750L, 0L, Color.black, Color.black, super.cbw - 48 - super.cbw, gndbot - 20 - 2, super.cbw - 24, gndbot - 20 - 2, "arrowr.GIF").setmotiontype(4), "!start");
            this.tg.setpage("start");
            this.start();
        }
    }
    
    public boolean keyDown(final Event ev, final int key) {
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.keyDown(key);
            return true;
        }
        return super.keyDown(ev, key);
    }
    
    public boolean action(final Event ev, final Object what) {
        if (ev.target instanceof Button) {
            final Button b = (Button)ev.target;
            if (b.getLabel().equals(this.str("submit"))) {
                this.reqpan2hide = true;
            }
            else if (b.getLabel().equals(this.str("done"))) {
                this.reqpanhide = true;
            }
            else if (b.getLabel().equals(this.str("back"))) {
                this.reqpan2hide = true;
                this.cancelledp = true;
            }
            return true;
        }
        return false;
    }
    
    public void handlemsg(final String s1) {
        final String s2 = s1.substring(1);
        this.pause();
        if (s2.equals("switchtocal")) {
            this.tf3.setText(this.todefault);
        }
        if (this.submittingp && !this.cio.donep) {
            this.cio.msg("Aborting");
            this.cio.stop();
        }
        final boolean b = false;
        this.pickingupp = b;
        this.submittingp = b;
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
            this.pp.clearnodes();
            this.tg.transit2(s2);
            this.refreshp = true;
            this.unpause();
            return;
        }
        this.unpause();
    }
    
    public boolean mouseUp(final Event ev, final int x, final int y) {
        this.pp.nodedrag = -1;
        this.palcmd = -1;
        this.mouseclickupp = true;
        this.pp.prevrender = false;
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseUp(x, y);
        }
        return true;
    }
    
    public boolean mouseDrag(final Event ev, final int x, final int y) {
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseDrag(x, y);
        }
        return true;
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        this.tg.checkmousedown(x, y);
        this.lastmx = x;
        this.lastmy = y;
        this.mouseclickdownp = true;
        final String msg = this.tg.getmsg();
        if (msg != null) {
            this.handlemsg(msg);
            return true;
        }
        if (this.tg.curpage.id == this.mainid) {
            if (this.envr.inside(x, y)) {
                this.tg.transit2("envelopeedit");
            }
            else if (x > this.pp.palmx && x < this.pp.palmx + this.pimw && y > this.pp.palmy && y < this.pp.palmy + this.pimh) {
                this.palcmd = (x - this.pp.palmx) / 16;
                if (this.palcmd >= 4) {
                    this.pp.prevrender = true;
                }
            }
            else {
                this.pp.selnode = -1;
                this.palcmd = -1;
                this.pp.palmx = 0;
                this.pp.palmy = 0;
                this.pp.nodedrag = this.pp.nodehittest(x, y);
            }
        }
        else if (this.tg.curpage.id == this.submitid) {
            this.tf3.mouseDown(x, y);
        }
        return true;
    }
    
    public void redraw(final Graphics g) {
        final long curid = this.tg.curpage.id;
        this.curt = System.currentTimeMillis();
        this.offg.setColor(Color.black);
        this.offg.fillRect(0, 0, super.cbw, super.cbh);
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
            this.tg.drawjustmousercheck(g, super.mx, super.my, this.curt);
            if (this.mouseclickdownp) {
                this.cal.mymouse(super.mx, super.my, true, g);
                this.mouseclickdownp = false;
                return;
            }
            if (this.mouseclickupp) {
                this.cal.mymouse(super.mx, super.my, false, g);
                this.mouseclickupp = false;
            }
        }
        else {
            if (curid == this.submittingid) {
                if (!this.submittingp) {
                    this.cio.submitCard(this.pp.ff, 128, this.tf3.getText(), this.cal.getDate(), this.ta.getText(), this.userid, this.passwd);
                    this.submittingp = true;
                }
                else {
                    String m = this.cio.getmsg();
                    this.tg.draw(this.offg, super.mx, super.my, this.curt, true);
                    if (this.cio.successp) {
                        this.offg.setColor(Color.green);
                        this.offg.drawString(m, super.cbx - g.getFontMetrics().stringWidth(m) / 2, super.cby);
                        m = this.str("confirm");
                        this.offg.drawString(m, super.cbx - g.getFontMetrics().stringWidth(m) / 2, super.cby + 16);
                    }
                    else {
                        this.offg.setColor(Color.orange);
                        this.offg.drawString(m, super.cbx - g.getFontMetrics().stringWidth(m) / 2, super.cby);
                    }
                }
                this.lastid = curid;
                this.offg.setColor(Color.gray);
                this.offg.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
                g.drawImage(this.im, 0, 0, this);
                return;
            }
            if (curid == this.mainid) {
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
                this.pp.prevrender = false;
                if (this.pp.nodedrag != -1) {
                    this.pp.selnode = this.pp.nodedrag;
                    if (this.pp.selnode > 0) {
                        this.pp.xlatenode(this.pp.selnode, super.mx - this.lastmx, super.my - this.lastmy);
                        this.lastmx = super.mx;
                        this.lastmy = super.my;
                    }
                    else {
                        final int dy = super.my - this.lastmy;
                        if (this.pp.ff[this.pp.selnode].y + dy < this.sprouty) {
                            this.pp.xlatenode(this.pp.selnode, 0, dy);
                            this.lastmx = super.mx;
                            this.lastmy = super.my;
                        }
                    }
                }
                if (super.mbutton && this.pp.selnode >= 0) {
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
                            }
                            else {
                                this.pp.killnode(this.pp.selnode);
                            }
                            this.palcmd = -1;
                            break;
                        }
                        default: {
                            if (this.palcmd >= 3) {
                                this.pp.prevrender = true;
                                break;
                            }
                            break;
                        }
                    }
                }
                this.pp.drawnodesall(this.offg, super.mbutton, super.mx, super.my, this.pims, this.curt, this);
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
}
