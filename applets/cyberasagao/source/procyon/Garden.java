import java.awt.Graphics;
import java.applet.Applet;
import java.util.StringTokenizer;
import java.util.Random;
import java.util.Date;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class Garden implements Runnable
{
    Ctm ai;
    public Vector asa;
    public Vector lef;
    public MsgPaint pnt;
    public MsgText txt;
    String name;
    public Date senddate;
    public String sendto;
    boolean lefdelp;
    boolean asadelp;
    boolean lefdel1p;
    boolean asadel1p;
    public String sendstr;
    public Visuals vis;
    public boolean successp;
    Thread engine;
    boolean donep;
    public long sleep;
    String errstr;
    CyberIO io;
    boolean sendp;
    public long startt;
    public byte[] mybytes;
    public int nbytes;
    public int growinc;
    int bc;
    public String home;
    public int port;
    public String userid;
    public String passwd;
    public String[] ca_strs;
    public int gardenw;
    public int gardenh;
    public long sakut;
    public long sakut2;
    Random ran;
    
    public void asadelete() {
        this.asadelp = true;
    }
    
    public void lefdelete() {
        this.lefdelp = true;
    }
    
    public String getwritemsgs() {
        return this.errstr;
    }
    
    public boolean trysendthread() {
        this.sendp = true;
        try {
            this.start();
        }
        catch (final Exception ex) {
            System.out.println("Msg: cannot thread write, doing non-threaded ...");
            return false;
        }
        return true;
    }
    
    public boolean trypickupthread() {
        this.sendp = false;
        try {
            this.start();
        }
        catch (final Exception ex) {
            System.out.println("Msg: cannot thread pickup, doing non-threaded ...");
            return false;
        }
        return true;
    }
    
    public void start() throws Exception {
        try {
            (this.engine = new Thread(this)).start();
            this.engine.setPriority(1);
            this.successp = false;
            this.donep = false;
            this.startt = System.currentTimeMillis();
        }
        catch (final Exception e) {
            throw e;
        }
    }
    
    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }
    
    public boolean writedonep() {
        return this.donep;
    }
    
    public String getsendqs() {
        final String qs = "e." + this.senddate.getYear() + "." + this.senddate.getMonth() + "." + this.senddate.getDate() + "." + this.userid + "." + this.passwd + "." + this.sendto;
        return qs;
    }
    
    public String getpickupqs() {
        return this.userid + "." + this.passwd;
    }
    
    public void run() {
        while (true) {
            if (this.sendp) {
                if (this.writeclock()) {
                    this.donep = true;
                    this.stop();
                }
            }
            else if (this.readclock()) {
                this.donep = true;
                this.stop();
            }
            try {
                Thread.sleep(this.sleep);
            }
            catch (final InterruptedException ex) {
                this.donep = true;
                this.successp = false;
                this.stop();
            }
        }
    }
    
    public void delete1asa() {
        this.asadel1p = true;
    }
    
    public void delete1leaf() {
        this.lefdel1p = true;
    }
    
    public void growbytes() {
        final byte[] newbytes = new byte[this.mybytes.length + this.growinc];
        for (int i = 0; i < this.mybytes.length; ++i) {
            newbytes[i] = this.mybytes[i];
        }
        this.mybytes = newbytes;
        System.out.println("Grew byte buf to: " + this.mybytes.length);
    }
    
    public void checkstore(final int sz) {
        if (this.nbytes + sz >= this.mybytes.length) {
            this.growbytes();
        }
    }
    
    public void byteaddshort(final short a) {
        final int sz = 2;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & 0xFF);
    }
    
    public short bytegetshort() {
        final int sz = 2;
        final short a = (short)((this.mybytes[this.nbytes] << 8 & 0xFF00) | (this.mybytes[this.nbytes + 1] & 0xFF));
        this.nbytes += sz;
        return a;
    }
    
    public void byteaddunichar(final char a) {
        final int sz = 2;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & '\u00ff');
    }
    
    public char bytegetunichar() {
        final int sz = 2;
        final char a = (char)((this.mybytes[this.nbytes] << 8 & 0xFF00) | (this.mybytes[this.nbytes + 1] & 0xFF));
        this.nbytes += sz;
        return a;
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public void byteaddint(final int a) {
        final int sz = 4;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 24 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a >> 16 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & 0xFF);
    }
    
    public int bytegetint() {
        final int sz = 4;
        final int a = (this.mybytes[this.nbytes] << 24 & 0xFF000000) | (this.mybytes[this.nbytes + 1] << 16 & 0xFF0000) | (this.mybytes[this.nbytes + 2] << 8 & 0xFF00) | (this.mybytes[this.nbytes + 3] & 0xFF);
        this.nbytes += sz;
        return a;
    }
    
    public void pb() {
        ++this.bc;
    }
    
    public void byteaddstart() {
        this.nbytes = 0;
        this.bc = 0;
    }
    
    public void bytegetstart() {
        this.nbytes = 0;
        this.bc = 0;
    }
    
    public void convert2bytes() {
        if (this.mybytes == null) {
            this.mybytes = new byte[this.growinc];
        }
        this.byteaddstart();
        this.pb();
        this.byteaddint(8);
        this.byteaddint(this.gardenw);
        this.byteaddint(this.gardenh);
        this.pb();
        this.byteaddint(this.lef.size() * 12);
        this.byteaddint(this.lef.size());
        for (int i = 0; i < this.lef.size(); ++i) {
            final Leaf l = this.lef.elementAt(i);
            this.byteaddshort((short)l.x);
            this.byteaddshort((short)l.y);
            this.byteaddshort((short)l.rad);
            this.byteaddint(l.color);
            this.byteaddshort((short)l.rot);
        }
        this.pb();
        this.byteaddint(this.asa.size() * 12);
        this.byteaddint(this.asa.size());
        for (int i = 0; i < this.asa.size(); ++i) {
            final Asagao j = this.asa.elementAt(i);
            this.byteaddshort((short)j.x);
            this.byteaddshort((short)j.y);
            this.byteaddshort((short)j.rad);
            this.byteaddint(j.color);
            this.byteaddshort((short)j.rot);
        }
        this.pb();
        this.byteaddint(this.pnt.nbuf * 2 + 8);
        this.byteaddint(this.pnt.nstrokes);
        this.byteaddint(this.pnt.nbuf);
        for (int i = 0; i < this.pnt.nbuf; ++i) {
            this.byteaddshort(this.pnt.xs[i]);
        }
        this.pb();
        this.byteaddint(this.txt.str.length() * 2 + 4 + 4);
        this.byteaddint(this.txt.str.length());
        this.byteaddshort((short)this.txt.loc.x);
        this.byteaddshort((short)this.txt.loc.y);
        for (int i = 0; i < this.txt.str.length(); ++i) {
            this.byteaddunichar(this.txt.str.charAt(i));
        }
        this.byteaddint(999);
    }
    
    public void convertfrombytes() {
        this.bytegetstart();
        final Leaf l = new Leaf(0, 0, 0, 0, 0.0f);
        final Asagao a = new Asagao(0, 0, 0, 0, 0.0f);
        this.pb();
        int len = this.bytegetint();
        this.gardenw = this.bytegetint();
        this.gardenh = this.bytegetint();
        this.pb();
        len = this.bytegetint();
        final int nleaves = this.bytegetint();
        this.lef = null;
        this.lef = new Vector();
        for (int i = 0; i < nleaves; ++i) {
            l.x = this.bytegetshort();
            l.y = this.bytegetshort();
            l.rad = this.bytegetshort();
            l.color = this.bytegetint();
            l.rot = this.bytegetshort();
            this.addLeaf(l);
        }
        this.pb();
        len = this.bytegetint();
        final int nasas = this.bytegetint();
        this.asa = null;
        this.asa = new Vector();
        for (int i = 0; i < nasas; ++i) {
            a.x = this.bytegetshort();
            a.y = this.bytegetshort();
            a.rad = this.bytegetshort();
            a.color = this.bytegetint();
            a.rot = this.bytegetshort();
            this.addAsagao(a);
        }
        this.pb();
        len = this.bytegetint();
        this.pnt.nstrokes = this.bytegetint();
        System.out.println(this.pnt.nstrokes);
        this.pnt.nbuf = this.bytegetint();
        if (this.pnt.xs.length < this.pnt.nbuf) {
            this.pnt.xs = null;
            this.pnt.xs = new short[this.pnt.nbuf + 1];
            System.out.println("Growing xs buf to accomodate large paint stroke buffer to " + this.pnt.nbuf);
        }
        for (int i = 0; i < this.pnt.nbuf; ++i) {
            this.pnt.xs[i] = this.bytegetshort();
        }
        System.out.println("paint count: " + this.pnt.nbuf);
        this.pb();
        len = this.bytegetint();
        final int slen = this.bytegetint();
        this.txt.loc.x = this.bytegetshort();
        this.txt.loc.y = this.bytegetshort();
        String mystr = "";
        for (int i = 0; i < slen; ++i) {
            mystr += this.bytegetunichar();
        }
        this.txt.str = mystr;
        this.bytegetint();
    }
    
    public boolean readclock() {
        this.successp = false;
        if (this.io == null) {
            this.io = new CyberIO(this);
        }
        final String res = this.io.pickupcgi("/cgi-bin/pickup3", this.home, this.port, this.getpickupqs());
        System.out.println(res);
        if (res.charAt(0) == '*') {
            this.mybytes = this.io.pickupdata;
            this.nbytes = this.io.pickupdatalen;
            this.errstr = "rendering...";
            System.out.println("**SUCCESS ***Converting from ...");
            this.convertfrombytes();
            System.out.println("Done.");
            this.successp = true;
        }
        else {
            this.successp = false;
            this.errstr = "Unable to pickup.";
        }
        this.io = null;
        return true;
    }
    
    public boolean writeclock() {
        if (this.io == null) {
            this.io = new CyberIO(this);
        }
        System.out.println("Compressing to binary...");
        this.convert2bytes();
        System.out.println("Done in " + this.nbytes + " bytes.");
        final String res = this.io.sendcgi("/cgi-bin/submit3", this.home, this.port, this.getsendqs(), this.mybytes, this.nbytes);
        if (res.charAt(0) == '*') {
            this.successp = true;
            final StringTokenizer st = new StringTokenizer(res, "\n");
            st.nextToken();
            this.errstr = this.ca_strs[2] + st.nextToken();
        }
        else {
            this.successp = false;
            this.errstr = this.ca_strs[1];
        }
        this.io = null;
        return true;
    }
    
    public void writecancel() {
        this.errstr = this.ca_strs[0];
        this.stop();
        this.successp = false;
        this.donep = true;
    }
    
    public Garden(final String nm, final String[] strs, final Applet app, final String myuserid, final String mypasswd) {
        this.sendto = "shiseido@pd.shiseido.co.jp";
        this.lefdelp = false;
        this.asadelp = false;
        this.lefdel1p = false;
        this.asadel1p = false;
        this.successp = false;
        this.donep = false;
        this.sleep = 10L;
        this.errstr = "";
        this.sendp = false;
        this.growinc = 512;
        this.sakut = 1000L;
        this.sakut2 = 1000L;
        this.ran = new Random();
        this.ca_strs = strs;
        this.userid = myuserid;
        this.passwd = mypasswd;
        this.name = nm;
        this.asa = new Vector();
        this.lef = new Vector();
        this.pnt = new MsgPaint(512);
        this.txt = new MsgText("Hello");
        (this.ai = new Ctm()).init();
        this.vis = new Visuals(this.ai);
        System.out.println("Garden " + this.name + " instantiated.");
        this.home = app.getDocumentBase().getHost();
        this.port = app.getDocumentBase().getPort();
        if (this.home.equals("")) {
            System.out.println("Error: no home");
            this.home = "172.16.1.10";
            this.port = 80;
        }
        if (this.port == -1) {
            this.port = 80;
        }
    }
    
    public void setsize(final int w, final int h) {
        this.gardenw = w;
        this.gardenh = h;
    }
    
    public void addAsagao(final Asagao a) {
        this.asa.addElement(new Asagao(a.x, a.y, a.rad, a.color, a.rot));
    }
    
    public void addAsagao(final int x, final int y, final int rad, final int color, final float rot) {
        this.asa.addElement(new Asagao(x, y, rad, color, rot));
    }
    
    public void addLeaf(final Leaf a) {
        this.lef.addElement(new Leaf(a.x, a.y, a.rad, a.color, a.rot));
    }
    
    public void addLeaf(final int x, final int y, final int rad, final int color, final float rot) {
        this.lef.addElement(new Leaf(x, y, rad, color, rot));
    }
    
    public void rendertext(final Graphics g) {
        this.txt.draw(g);
    }
    
    public void renderpaint(final Graphics g) {
        this.pnt.draw(g);
    }
    
    public void draw1Leaf(final Graphics g, final Leaf a) {
        long dt = System.currentTimeMillis() - a.birth;
        if (dt < 0L) {
            return;
        }
        final long odt = dt;
        dt = this.sakut - dt;
        final long top = dt * dt * dt;
        final long bottom = this.sakut * this.sakut * this.sakut;
        long ratio;
        if (odt > this.sakut) {
            a.donep = true;
            ratio = 100L;
        }
        else {
            ratio = 100L - 95L * top / bottom + 5L;
        }
        if (ratio > 100L) {
            ratio = 100L;
        }
        if (a.donep) {
            ratio = 100L;
        }
        final boolean hqp = a.donep;
        if (hqp) {
            this.vis.drawLeafHQ(g, a, ratio);
            return;
        }
        this.vis.drawLeafRough(g, a, ratio);
    }
    
    public void draw1Asagao(final Graphics g, final Asagao a) {
        long dt = System.currentTimeMillis() - a.birth;
        if (dt < 0L) {
            return;
        }
        final long odt = dt;
        dt = this.sakut2 - dt;
        final long top = dt * dt * dt;
        final long bottom = this.sakut2 * this.sakut2 * this.sakut2;
        long ratio;
        if (odt > this.sakut2) {
            a.donep = true;
            ratio = 100L;
        }
        else {
            ratio = 100L - 95L * top / bottom + 5L;
        }
        if (ratio > 100L) {
            ratio = 100L;
        }
        if (a.donep) {
            ratio = 100L;
        }
        final boolean hqp = a.donep;
        if (hqp) {
            this.vis.drawAsagaoHQ(g, a, ratio);
            return;
        }
        this.vis.drawAsagaoRough(g, a, ratio);
    }
    
    public void drawLeaves(final Graphics g) {
        if (this.lefdelp) {
            this.lef = new Vector();
            this.lefdelp = false;
        }
        if (this.lefdel1p && this.lef.size() > 0) {
            this.lef.removeElementAt(this.lef.size() - 1);
            this.lefdel1p = false;
        }
        for (int i = 0; i < this.lef.size(); ++i) {
            final Leaf l = this.lef.elementAt(i);
            l.donep = true;
            this.draw1Leaf(g, l);
        }
    }
    
    public void prepGrowth() {
        long lastt;
        final long t = lastt = System.currentTimeMillis();
        this.pnt.strokei = 0;
        this.txt.strokei = 0;
        for (int i = 0; i < this.lef.size(); ++i) {
            final Leaf l = this.lef.elementAt(i);
            lastt += this.sakut / 2L;
            l.birth = lastt;
        }
        lastt += this.sakut / 2L;
        for (int i = 0; i < this.asa.size(); ++i) {
            final Asagao a = this.asa.elementAt(i);
            lastt += this.sakut / 2L;
            a.birth = lastt;
        }
    }
    
    public boolean drawAllLeaves(final Graphics g) {
        int cnt = 0;
        for (int i = 0; i < this.lef.size(); ++i) {
            final Leaf l = this.lef.elementAt(i);
            if (!l.donep) {
                this.draw1Leaf(g, l);
            }
            if (l.donep) {
                ++cnt;
            }
        }
        return cnt == this.lef.size();
    }
    
    public void drawNewLeaves(final Graphics g) {
        if (this.lefdelp) {
            this.lef = new Vector();
            this.lefdelp = false;
        }
        if (this.lefdel1p && this.lef.size() > 0) {
            this.lef.removeElementAt(this.lef.size() - 1);
            this.lefdel1p = false;
        }
        for (int i = 0; i < this.lef.size(); ++i) {
            final Leaf l = this.lef.elementAt(i);
            if (!l.donep) {
                this.draw1Leaf(g, l);
            }
        }
    }
    
    public void drawAsagaos(final Graphics g) {
        if (this.asadelp) {
            this.asa = new Vector();
            this.asadelp = false;
        }
        if (this.asadel1p && this.asa.size() > 0) {
            this.asa.removeElementAt(this.asa.size() - 1);
            this.asadel1p = false;
        }
        for (int i = 0; i < this.asa.size(); ++i) {
            final Asagao a = this.asa.elementAt(i);
            a.donep = true;
            this.draw1Asagao(g, a);
        }
    }
    
    public boolean drawAllAsagaos(final Graphics g) {
        int cnt = 0;
        for (int i = 0; i < this.asa.size(); ++i) {
            final Asagao a = this.asa.elementAt(i);
            if (!a.donep) {
                this.draw1Asagao(g, a);
            }
            if (a.donep) {
                ++cnt;
            }
        }
        return cnt == this.asa.size();
    }
    
    public void drawNewAsagaos(final Graphics g) {
        if (this.asadelp) {
            this.asa = new Vector();
            this.asadelp = false;
        }
        if (this.asadel1p && this.asa.size() > 0) {
            this.asa.removeElementAt(this.asa.size() - 1);
            this.asadel1p = false;
        }
        for (int i = 0; i < this.asa.size(); ++i) {
            final Asagao a = this.asa.elementAt(i);
            if (!a.donep) {
                this.draw1Asagao(g, a);
            }
        }
    }
}
