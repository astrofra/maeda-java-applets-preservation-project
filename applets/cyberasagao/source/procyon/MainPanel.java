import java.awt.LayoutManager;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Component;
import java.awt.MediaTracker;
import java.applet.Applet;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;
import java.awt.TextField;
import java.awt.TextArea;
import java.util.Vector;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

public class MainPanel extends IdlePanel
{
    Color c;
    StatusPanel sp;
    Page curp;
    Vector v;
    public Garden gar;
    public String gotostr;
    public TextArea ta;
    public TextField tf;
    Random ran;
    boolean flip;
    String renderstr;
    Image maedaim;
    int maedaimw;
    int maedaimh;
    public MenuPanel menu;
    public Image maeda2im;
    public int maeda2imw;
    public int maeda2imh;
    boolean loadp;
    String[] nmv;
    WaitPage wp;
    public CyberAsagao ca;
    public Image im;
    public Image im2;
    
    public Page getpage(final String s) {
        Page foundp = null;
        for (int i = 0; i < this.v.size(); ++i) {
            final Page p = this.v.elementAt(i);
            if (p.name.equals(s)) {
                foundp = p;
            }
        }
        if (foundp == null) {
            final Graphics g = this.getGraphics();
            final Rectangle r = this.bounds();
            g.setColor(Color.darkGray);
            g.fillRect(0, 0, r.width, r.height);
            g.setColor(Color.white);
            g.drawString(this.ca.str(7), 16, 32);
            foundp = this.loadPage(s);
            return foundp;
        }
        return foundp;
    }
    
    public void rendermsg() {
        if (this.renderstr == null) {
            this.renderstr = this.ca.str("0.2");
        }
        final Graphics g = this.getGraphics();
        if (!this.flip) {
            g.setColor(Color.white);
        }
        else {
            g.setColor(Color.gray);
        }
        this.flip = !this.flip;
        g.drawString(this.renderstr, 16, 32);
    }
    
    public void gotopage(final String s) {
        final Page p = this.getpage(s);
        if (p.name.equals(s)) {
            if (p == this.curp) {
                return;
            }
            this.gotostr = s;
            if (this.curp.hastfs()) {
                System.out.println("************ hastfs");
                final Page pp = this.curp;
                final Rectangle r = this.bounds();
                final Graphics g = this.getGraphics();
                g.setColor(Color.black);
                g.fillRect(0, 0, r.width, r.height);
                this.flip = false;
                this.rendermsg();
                this.curp = p;
                pp.leavingfromcrucial();
                p.goingto();
                pp.leavingfrom();
            }
            else {
                final Page pp = this.curp;
                final Graphics g2 = this.getGraphics();
                final Rectangle r2 = this.bounds();
                g2.setColor(Color.black);
                g2.fillRect(0, 0, r2.width, r2.height);
                this.flip = false;
                this.rendermsg();
                (this.curp = p).goingto();
                pp.leavingfrom();
            }
        }
        this.sp.repaint();
    }
    
    public Page loadPage(final String name) {
        Page p = null;
        final StatusPanel s = this.sp;
        if (!this.loadp) {
            p = new LeafPage(this, s, "leaf", this.ca.str(2));
            this.v.addElement(p);
            p = new FlowerPage(this, s, "flower", this.ca.str(3));
            this.v.addElement(p);
            p = new PaintPage(this, s, "paint", this.ca.str(4));
            this.v.addElement(p);
            p = new TextPage(this, s, "text", this.ca.str(5));
            this.v.addElement(p);
            p = new SendPage(this, s, "send", this.ca.str(6));
            this.v.addElement(p);
            this.loadp = true;
        }
        for (int i = 0; i < this.v.size(); ++i) {
            final Page pp = this.v.elementAt(i);
            if (pp.name.equals(name)) {
                return pp;
            }
        }
        this.curp = this.wp;
        this.wp.redraw(this.getGraphics());
        if (p == null) {
            System.out.println("uh oh, couldn't find: " + name);
            return this.getpage("cover");
        }
        this.v.addElement(p);
        return p;
    }
    
    public String[] getNames() {
        return this.nmv;
    }
    
    public MainPanel(final StatusPanel s, final CyberAsagao app, final String userid, final String passwd) {
        this.c = Color.black;
        this.v = new Vector();
        this.ran = new Random();
        this.flip = false;
        this.loadp = false;
        this.nmv = new String[] { "cover", "leaf", "flower", "paint", "text", "send" };
        this.sp = s;
        this.ca = app;
        final String[] ss = { app.str("10.1"), app.str("10.2"), app.str("10.3") };
        this.gar = new Garden(":)", ss, app, userid, passwd);
        new CalendarPart(0, 0, 100, 100);
        this.wp = new WaitPage(this, s, "wait", "");
        this.curp = this.wp;
        this.curp = new CoverPage(this, s, "cover", this.ca.str(1));
        this.v.addElement(this.curp);
        this.curp.goingto();
        final MediaTracker tracker = new MediaTracker(app);
        this.maedaim = app.getImage(app.getCodeBase(), "maeda2.gif");
        this.maeda2im = app.getImage(app.getCodeBase(), "maeda.gif");
        tracker.addImage(this.maedaim, 0);
        tracker.addImage(this.maeda2im, 0);
        try {
            tracker.waitForID(0);
        }
        catch (final InterruptedException ex) {
            System.out.println("problem loading maedaim");
            return;
        }
        this.maedaimw = this.maedaim.getWidth(app);
        this.maedaimh = this.maedaim.getHeight(app);
        this.maeda2imw = this.maeda2im.getWidth(app);
        this.maeda2imh = this.maeda2im.getHeight(app);
        this.start();
    }
    
    public boolean keyDown(final Event ev, final int key) {
        if (key == 10 || key == 8) {
            this.curp.deleteinfo();
        }
        else if (key == 1006) {
            this.curp.deleteone();
        }
        return super.keyDown(ev, key);
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        this.curp.mousedown(x, y);
        return false;
    }
    
    public boolean mouseUp(final Event ev, final int x, final int y) {
        this.curp.mouseup(x, y);
        return false;
    }
    
    public synchronized void redraw(final Graphics gv) {
        try {
            final Rectangle r = this.bounds();
            if (this.im == null) {
                if (r.width < 0 || r.height < 0) {
                    return;
                }
                this.im = this.createImage(r.width, r.height);
                this.im2 = this.createImage(r.width, r.height);
            }
            final Graphics g = this.im.getGraphics();
            final boolean fixp = this.gar.lefdelp || this.gar.asadelp || this.gar.lefdel1p || this.gar.asadel1p;
            this.gar.setsize(r.width, r.height);
            this.curp.redraw(g);
            gv.drawImage(this.im, 0, 0, this);
            if (fixp) {
                final Color c = this.curp.statcol;
                this.curp.goingto();
                this.curp.statcol = c;
            }
        }
        catch (final Exception e) {
            System.out.println("caught exception: " + e.getMessage());
        }
    }
    
    public Dimension preferredSize() {
        return new Dimension(284, 421);
    }
    
    public Dimension minimumSize() {
        return new Dimension(284, 421);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (this.ta == null) {
            this.ta = new TextArea();
            this.setLayout(null);
            this.ta.reshape(r.x, r.y, r.width, r.height);
            this.ta.move(r.width, r.height);
            (this.tf = new TextField()).reshape(r.x + r.width / 3, r.height, r.width * 2 / 3, 24);
            this.tf.move(r.width, 0);
            this.add(this.ta);
            this.add(this.tf);
        }
        g.setColor(this.c);
        g.fillRect(0, 0, r.width, r.height);
        this.curp.redraw(g);
    }
    
    public boolean senddonep() {
        return this.gar.writedonep();
    }
    
    public void sendnow() {
        this.gar.trysendthread();
    }
    
    public void sendcancel() {
        this.gar.writecancel();
    }
}
