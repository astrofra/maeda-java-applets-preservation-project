/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Graphics;
import java.util.Date;
import java.util.Random;
import java.util.StringTokenizer;
import java.util.Vector;

public class Garden
implements Runnable {
    Ctm ai;
    public Vector asa;
    public Vector lef;
    public MsgPaint pnt;
    public MsgText txt;
    String name;
    public Date senddate;
    public String sendto = "shiseido@pd.shiseido.co.jp";
    boolean lefdelp = false;
    boolean asadelp = false;
    boolean lefdel1p = false;
    boolean asadel1p = false;
    public String sendstr;
    public Visuals vis;
    public boolean successp = false;
    Thread engine;
    boolean donep = false;
    public long sleep = 10L;
    String errstr = "";
    CyberIO io;
    boolean sendp = false;
    public long startt;
    public byte[] mybytes;
    public int nbytes;
    public int growinc = 512;
    int bc;
    public String home;
    public int port;
    public String userid;
    public String passwd;
    public String[] ca_strs;
    public int gardenw;
    public int gardenh;
    public long sakut = 1000L;
    public long sakut2 = 1000L;
    Random ran = new Random();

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
        catch (Exception exception) {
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
        catch (Exception exception) {
            System.out.println("Msg: cannot thread pickup, doing non-threaded ...");
            return false;
        }
        return true;
    }

    public void start() throws Exception {
        this.engine = new Thread(this);
        this.engine.start();
        this.engine.setPriority(1);
        this.successp = false;
        this.donep = false;
        this.startt = System.currentTimeMillis();
        return;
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
        String qs = "e." + this.senddate.getYear() + "." + this.senddate.getMonth() + "." + this.senddate.getDate() + "." + this.userid + "." + this.passwd + "." + this.sendto;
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
            } else if (this.readclock()) {
                this.donep = true;
                this.stop();
            }
            try {
                Thread.sleep(this.sleep);
                continue;
            }
            catch (InterruptedException interruptedException) {
                this.donep = true;
                this.successp = false;
                this.stop();
                continue;
            }
            break;
        }
    }

    public void delete1asa() {
        this.asadel1p = true;
    }

    public void delete1leaf() {
        this.lefdel1p = true;
    }

    public void growbytes() {
        byte[] newbytes = new byte[this.mybytes.length + this.growinc];
        int i = 0;
        while (i < this.mybytes.length) {
            newbytes[i] = this.mybytes[i];
            ++i;
        }
        this.mybytes = newbytes;
        System.out.println("Grew byte buf to: " + this.mybytes.length);
    }

    public void checkstore(int sz) {
        if (this.nbytes + sz >= this.mybytes.length) {
            this.growbytes();
        }
    }

    public void byteaddshort(short a) {
        int sz = 2;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & 0xFF);
    }

    public short bytegetshort() {
        int sz = 2;
        short a = (short)(this.mybytes[this.nbytes] << 8 & 0xFF00 | this.mybytes[this.nbytes + 1] & 0xFF);
        this.nbytes += sz;
        return a;
    }

    public void byteaddunichar(char a) {
        int sz = 2;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & 0xFF);
    }

    public char bytegetunichar() {
        int sz = 2;
        char a = (char)(this.mybytes[this.nbytes] << 8 & 0xFF00 | this.mybytes[this.nbytes + 1] & 0xFF);
        this.nbytes += sz;
        return a;
    }

    public void sp(String s) {
        System.out.println(s);
    }

    public void byteaddint(int a) {
        int sz = 4;
        this.checkstore(sz);
        this.mybytes[this.nbytes++] = (byte)(a >> 24 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a >> 16 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a >> 8 & 0xFF);
        this.mybytes[this.nbytes++] = (byte)(a & 0xFF);
    }

    public int bytegetint() {
        int sz = 4;
        int a = this.mybytes[this.nbytes] << 24 & 0xFF000000 | this.mybytes[this.nbytes + 1] << 16 & 0xFF0000 | this.mybytes[this.nbytes + 2] << 8 & 0xFF00 | this.mybytes[this.nbytes + 3] & 0xFF;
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
        Object l;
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
        int i = 0;
        while (i < this.lef.size()) {
            l = (Leaf)this.lef.elementAt(i);
            this.byteaddshort((short)((Leaf)l).x);
            this.byteaddshort((short)((Leaf)l).y);
            this.byteaddshort((short)((Leaf)l).rad);
            this.byteaddint(((Leaf)l).color);
            this.byteaddshort((short)((Leaf)l).rot);
            ++i;
        }
        this.pb();
        this.byteaddint(this.asa.size() * 12);
        this.byteaddint(this.asa.size());
        i = 0;
        while (i < this.asa.size()) {
            l = (Asagao)this.asa.elementAt(i);
            this.byteaddshort((short)((Asagao)l).x);
            this.byteaddshort((short)((Asagao)l).y);
            this.byteaddshort((short)((Asagao)l).rad);
            this.byteaddint(((Asagao)l).color);
            this.byteaddshort((short)((Asagao)l).rot);
            ++i;
        }
        this.pb();
        this.byteaddint(this.pnt.nbuf * 2 + 8);
        this.byteaddint(this.pnt.nstrokes);
        this.byteaddint(this.pnt.nbuf);
        i = 0;
        while (i < this.pnt.nbuf) {
            this.byteaddshort(this.pnt.xs[i]);
            ++i;
        }
        this.pb();
        this.byteaddint(this.txt.str.length() * 2 + 4 + 4);
        this.byteaddint(this.txt.str.length());
        this.byteaddshort((short)this.txt.loc.x);
        this.byteaddshort((short)this.txt.loc.y);
        i = 0;
        while (i < this.txt.str.length()) {
            this.byteaddunichar(this.txt.str.charAt(i));
            ++i;
        }
        this.byteaddint(999);
    }

    public void convertfrombytes() {
        this.bytegetstart();
        Leaf l = new Leaf(0, 0, 0, 0, 0.0f);
        Asagao a = new Asagao(0, 0, 0, 0, 0.0f);
        this.pb();
        int len = this.bytegetint();
        this.gardenw = this.bytegetint();
        this.gardenh = this.bytegetint();
        this.pb();
        len = this.bytegetint();
        int nleaves = this.bytegetint();
        this.lef = null;
        this.lef = new Vector();
        int i = 0;
        while (i < nleaves) {
            l.x = this.bytegetshort();
            l.y = this.bytegetshort();
            l.rad = this.bytegetshort();
            l.color = this.bytegetint();
            l.rot = this.bytegetshort();
            this.addLeaf(l);
            ++i;
        }
        this.pb();
        len = this.bytegetint();
        int nasas = this.bytegetint();
        this.asa = null;
        this.asa = new Vector();
        i = 0;
        while (i < nasas) {
            a.x = this.bytegetshort();
            a.y = this.bytegetshort();
            a.rad = this.bytegetshort();
            a.color = this.bytegetint();
            a.rot = this.bytegetshort();
            this.addAsagao(a);
            ++i;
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
        i = 0;
        while (i < this.pnt.nbuf) {
            this.pnt.xs[i] = this.bytegetshort();
            ++i;
        }
        System.out.println("paint count: " + this.pnt.nbuf);
        this.pb();
        len = this.bytegetint();
        int slen = this.bytegetint();
        this.txt.loc.x = this.bytegetshort();
        this.txt.loc.y = this.bytegetshort();
        String mystr = "";
        i = 0;
        while (i < slen) {
            mystr = mystr + this.bytegetunichar();
            ++i;
        }
        this.txt.str = mystr;
        this.bytegetint();
    }

    public boolean readclock() {
        this.successp = false;
        if (this.io == null) {
            this.io = new CyberIO(this);
        }
        String res = this.io.pickupcgi("/cgi-bin/pickup3", this.home, this.port, this.getpickupqs());
        System.out.println(res);
        if (res.charAt(0) == '*') {
            this.mybytes = this.io.pickupdata;
            this.nbytes = this.io.pickupdatalen;
            this.errstr = "rendering...";
            System.out.println("**SUCCESS ***Converting from ...");
            this.convertfrombytes();
            System.out.println("Done.");
            this.successp = true;
        } else {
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
        String res = this.io.sendcgi("/cgi-bin/submit3", this.home, this.port, this.getsendqs(), this.mybytes, this.nbytes);
        if (res.charAt(0) == '*') {
            this.successp = true;
            StringTokenizer st = new StringTokenizer(res, "\n");
            st.nextToken();
            this.errstr = this.ca_strs[2] + st.nextToken();
        } else {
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

    public Garden(String nm, String[] strs, Applet app, String myuserid, String mypasswd) {
        this.ca_strs = strs;
        this.userid = myuserid;
        this.passwd = mypasswd;
        this.name = nm;
        this.asa = new Vector();
        this.lef = new Vector();
        this.pnt = new MsgPaint(512);
        this.txt = new MsgText("Hello");
        this.ai = new Ctm();
        this.ai.init();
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

    public void setsize(int w, int h) {
        this.gardenw = w;
        this.gardenh = h;
    }

    public void addAsagao(Asagao a) {
        this.asa.addElement(new Asagao(a.x, a.y, a.rad, a.color, a.rot));
    }

    public void addAsagao(int x, int y, int rad, int color, float rot) {
        this.asa.addElement(new Asagao(x, y, rad, color, rot));
    }

    public void addLeaf(Leaf a) {
        this.lef.addElement(new Leaf(a.x, a.y, a.rad, a.color, a.rot));
    }

    public void addLeaf(int x, int y, int rad, int color, float rot) {
        this.lef.addElement(new Leaf(x, y, rad, color, rot));
    }

    public void rendertext(Graphics g) {
        this.txt.draw(g);
    }

    public void renderpaint(Graphics g) {
        this.pnt.draw(g);
    }

    public void draw1Leaf(Graphics g, Leaf a) {
        boolean hqp;
        long ratio;
        long dt = System.currentTimeMillis() - a.birth;
        if (dt < 0L) {
            return;
        }
        long odt = dt;
        dt = this.sakut - dt;
        long top = dt * dt * dt;
        long bottom = this.sakut * this.sakut * this.sakut;
        if (odt > this.sakut) {
            a.donep = true;
            ratio = 100L;
        } else {
            ratio = 100L - 95L * top / bottom + 5L;
        }
        if (ratio > 100L) {
            ratio = 100L;
        }
        if (a.donep) {
            ratio = 100L;
        }
        if (hqp = a.donep) {
            this.vis.drawLeafHQ(g, a, ratio);
            return;
        }
        this.vis.drawLeafRough(g, a, ratio);
    }

    public void draw1Asagao(Graphics g, Asagao a) {
        boolean hqp;
        long ratio;
        long dt = System.currentTimeMillis() - a.birth;
        if (dt < 0L) {
            return;
        }
        long odt = dt;
        dt = this.sakut2 - dt;
        long top = dt * dt * dt;
        long bottom = this.sakut2 * this.sakut2 * this.sakut2;
        if (odt > this.sakut2) {
            a.donep = true;
            ratio = 100L;
        } else {
            ratio = 100L - 95L * top / bottom + 5L;
        }
        if (ratio > 100L) {
            ratio = 100L;
        }
        if (a.donep) {
            ratio = 100L;
        }
        if (hqp = a.donep) {
            this.vis.drawAsagaoHQ(g, a, ratio);
            return;
        }
        this.vis.drawAsagaoRough(g, a, ratio);
    }

    public void drawLeaves(Graphics g) {
        if (this.lefdelp) {
            this.lef = new Vector();
            this.lefdelp = false;
        }
        if (this.lefdel1p && this.lef.size() > 0) {
            this.lef.removeElementAt(this.lef.size() - 1);
            this.lefdel1p = false;
        }
        int i = 0;
        while (i < this.lef.size()) {
            Leaf l = (Leaf)this.lef.elementAt(i);
            l.donep = true;
            this.draw1Leaf(g, l);
            ++i;
        }
    }

    public void prepGrowth() {
        long t;
        long lastt = t = System.currentTimeMillis();
        this.pnt.strokei = 0;
        this.txt.strokei = 0;
        int i = 0;
        while (i < this.lef.size()) {
            Leaf l = (Leaf)this.lef.elementAt(i);
            l.birth = lastt += this.sakut / 2L;
            ++i;
        }
        lastt += this.sakut / 2L;
        i = 0;
        while (i < this.asa.size()) {
            Asagao a = (Asagao)this.asa.elementAt(i);
            a.birth = lastt += this.sakut / 2L;
            ++i;
        }
    }

    public boolean drawAllLeaves(Graphics g) {
        int cnt = 0;
        int i = 0;
        while (i < this.lef.size()) {
            Leaf l = (Leaf)this.lef.elementAt(i);
            if (!l.donep) {
                this.draw1Leaf(g, l);
            }
            if (l.donep) {
                ++cnt;
            }
            ++i;
        }
        return cnt == this.lef.size();
    }

    public void drawNewLeaves(Graphics g) {
        if (this.lefdelp) {
            this.lef = new Vector();
            this.lefdelp = false;
        }
        if (this.lefdel1p && this.lef.size() > 0) {
            this.lef.removeElementAt(this.lef.size() - 1);
            this.lefdel1p = false;
        }
        int i = 0;
        while (i < this.lef.size()) {
            Leaf l = (Leaf)this.lef.elementAt(i);
            if (!l.donep) {
                this.draw1Leaf(g, l);
            }
            ++i;
        }
    }

    public void drawAsagaos(Graphics g) {
        if (this.asadelp) {
            this.asa = new Vector();
            this.asadelp = false;
        }
        if (this.asadel1p && this.asa.size() > 0) {
            this.asa.removeElementAt(this.asa.size() - 1);
            this.asadel1p = false;
        }
        int i = 0;
        while (i < this.asa.size()) {
            Asagao a = (Asagao)this.asa.elementAt(i);
            a.donep = true;
            this.draw1Asagao(g, a);
            ++i;
        }
    }

    public boolean drawAllAsagaos(Graphics g) {
        int cnt = 0;
        int i = 0;
        while (i < this.asa.size()) {
            Asagao a = (Asagao)this.asa.elementAt(i);
            if (!a.donep) {
                this.draw1Asagao(g, a);
            }
            if (a.donep) {
                ++cnt;
            }
            ++i;
        }
        return cnt == this.asa.size();
    }

    public void drawNewAsagaos(Graphics g) {
        if (this.asadelp) {
            this.asa = new Vector();
            this.asadelp = false;
        }
        if (this.asadel1p && this.asa.size() > 0) {
            this.asa.removeElementAt(this.asa.size() - 1);
            this.asadel1p = false;
        }
        int i = 0;
        while (i < this.asa.size()) {
            Asagao a = (Asagao)this.asa.elementAt(i);
            if (!a.donep) {
                this.draw1Asagao(g, a);
            }
            ++i;
        }
    }
}
