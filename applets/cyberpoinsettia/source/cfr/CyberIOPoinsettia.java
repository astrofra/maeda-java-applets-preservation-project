/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Date;
import java.util.StringTokenizer;

public class CyberIOPoinsettia
implements Runnable {
    public String mymsg = "";
    public long startt;
    Thread engine;
    boolean donep = false;
    public long sleep = 10L;
    boolean successp = false;
    boolean sendp = false;
    public byte[] mybytes;
    public int nbytes;
    public int growinc = 512;
    Applet app;
    String myhome;
    int myport;
    String myqs;
    String mycgi;
    boolean debugp = true;
    EdelNode[] pickupnd;
    int pickupmaxnodes;
    public String pickupmsg = "nil";
    private final String ctype = "application/octet-stream";
    public int pickupdatalen;
    public byte[] pickupdata;

    public int fixbyte(byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    public boolean pickuphex(String hd, EdelNode[] nd, int maxnodes) {
        this.successp = false;
        this.nbytes = hd.length() / 2;
        if (this.mybytes != null) {
            this.mybytes = null;
        }
        this.mybytes = new byte[this.nbytes + 2];
        try {
            int i = 0;
            int j = 0;
            while (i < this.nbytes) {
                this.mybytes[i] = (byte)Integer.parseInt(hd.substring(j, j + 2), 16);
                ++i;
                j += 2;
            }
        }
        catch (Exception exception) {
            System.out.println("Unable to parse hex stream.");
            return false;
        }
        this.convertEdelnodesfrombytes(nd, maxnodes);
        this.pickupmsg = this.bytegetstring();
        this.successp = true;
        return true;
    }

    public void hexout() {
        String res = "";
        System.out.println("nbyte is: " + this.nbytes);
        int i = 0;
        while (i < this.nbytes) {
            int a = this.fixbyte(this.mybytes[i]);
            String s = Integer.toString(a, 16);
            if ((res = res + (s.length() == 1 ? "0" + s : s)).length() > 80) {
                System.out.println(res);
                res = "";
            }
            ++i;
        }
        System.out.println(res);
    }

    public void pickupCard(EdelNode[] nd, int maxnodes, String userid, String passwd) {
        this.pickupnd = nd;
        this.pickupmaxnodes = maxnodes;
        if (this.debugp) {
            this.hexout();
            this.myqs = userid + "." + passwd;
            this.myhome = this.app.getDocumentBase().getHost();
            this.myport = this.app.getDocumentBase().getPort();
            if (this.myhome.equals("")) {
                System.out.println("Error: no home/default to debug host");
                this.myhome = "192.168.1.253";
                this.myport = 80;
            }
            if (this.myport == -1) {
                this.myport = 80;
            }
            this.mycgi = "/cgi-bin/pickup3";
        } else {
            this.myqs = userid + "." + passwd;
            this.myhome = this.app.getCodeBase().getHost();
            this.myport = this.app.getCodeBase().getPort();
            if (this.myhome.equals("")) {
                System.out.println("Error: no home/default to debug host");
                this.myhome = "192.168.1.253";
                this.myport = 80;
            }
            if (this.myport == -1) {
                this.myport = 80;
            }
            this.mycgi = "/cgi-bin/s9707coc/pickup_pst.cgi";
        }
        this.sendp = false;
        this.donep = false;
        this.successp = false;
        this.start();
    }

    public void submitCard(EdelNode[] nd, int n, String sendto, Date senddate, String msg, String userid, String passwd) {
        this.convertEdelnodes2bytes(nd, n);
        this.byteaddstring(msg);
        if (this.debugp) {
            this.hexout();
            this.myqs = "e." + senddate.getYear() + "." + senddate.getMonth() + "." + senddate.getDate() + "." + userid + "." + passwd + "." + sendto;
            this.msg("Initiating submit of " + this.nbytes + " bytes.");
            this.myhome = this.app.getDocumentBase().getHost();
            this.myport = this.app.getDocumentBase().getPort();
            if (this.myhome.equals("")) {
                System.out.println("Error: no home/default to debug host");
                this.myhome = "192.168.1.253";
                this.myport = 80;
            }
            if (this.myport == -1) {
                this.myport = 80;
            }
            this.mycgi = "/cgi-bin/submit3";
        } else {
            this.myqs = "e." + senddate.getYear() + "." + senddate.getMonth() + "." + senddate.getDate() + "." + userid + "." + sendto;
            this.msg("Initiating submit of " + this.nbytes + " bytes.");
            this.myhome = this.app.getCodeBase().getHost();
            this.myport = this.app.getCodeBase().getPort();
            if (this.myhome.equals("")) {
                System.out.println("Error: no home/default to debug host");
                this.myhome = "192.168.1.253";
                this.myport = 80;
            }
            if (this.myport == -1) {
                this.myport = 80;
            }
            this.mycgi = "/cgi-bin/s9707coc/submit_pst.cgi";
        }
        this.msg("*submit initiated*");
        this.sendp = true;
        this.donep = false;
        this.successp = false;
        this.start();
    }

    public void convertEdelnodes2bytes(EdelNode[] nd, int n) {
        int count = 0;
        int i = 0;
        while (i < n) {
            if (nd[i].inusep) {
                ++count;
            }
            ++i;
        }
        this.mybytes = new byte[64];
        this.nbytes = 0;
        this.byteaddshort((short)count);
        i = 0;
        while (i < n) {
            EdelNode e = nd[i];
            if (nd[i].inusep) {
                this.byteaddshort((short)i);
                this.byteaddshort((short)e.x);
                this.byteaddshort((short)e.y);
                this.byteaddshort((short)e.c);
                this.byteaddshort((short)e.n);
                int j = 0;
                while (j < e.n) {
                    this.byteaddshort((short)e.nodes[j]);
                    ++j;
                }
            }
            ++i;
        }
    }

    public void convertEdelnodesfrombytes(EdelNode[] nd, int n) {
        int count = 0;
        int i = 0;
        while (i < n) {
            nd[i].inusep = false;
            ++i;
        }
        this.nbytes = 0;
        count = this.bytegetshort();
        System.out.println("nodes is: " + count);
        int j = 0;
        while (j < count) {
            i = this.bytegetshort();
            EdelNode e = nd[i];
            e.inusep = true;
            e.x = this.bytegetshort();
            e.y = this.bytegetshort();
            e.c = (char)this.bytegetshort();
            e.n = this.bytegetshort();
            int k = 0;
            while (k < e.n) {
                e.nodes[k] = this.bytegetshort();
                ++k;
            }
            ++j;
        }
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

    public void byteaddstring(String s) {
        this.byteaddshort((short)s.length());
        int i = 0;
        while (i < s.length()) {
            this.byteaddunichar(s.charAt(i));
            ++i;
        }
    }

    public String bytegetstring() {
        String s = "";
        int n = this.bytegetshort();
        int i = 0;
        while (i < n) {
            s = s + this.bytegetunichar();
            ++i;
        }
        return s;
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

    public boolean readclock() {
        this.successp = false;
        String res = this.pickupcgi(this.mycgi, this.myhome, this.myport, this.myqs);
        if (res.charAt(0) == '*') {
            this.mybytes = this.pickupdata;
            this.nbytes = this.pickupdatalen;
            this.msg("Pickup OK");
            this.convertEdelnodesfrombytes(this.pickupnd, this.pickupmaxnodes);
            this.pickupmsg = this.bytegetstring();
            System.out.println("msg is: " + this.pickupmsg);
            this.successp = true;
        } else {
            this.successp = false;
            this.msg(res);
        }
        return true;
    }

    public boolean writeclock() {
        String res = this.sendcgi(this.mycgi, this.myhome, this.myport, this.myqs, this.mybytes, this.nbytes);
        if (res.charAt(0) == '*') {
            this.successp = true;
            StringTokenizer st = new StringTokenizer(res, "\n");
            st.nextToken();
            this.msg("Receipt = " + st.nextToken());
        } else {
            this.successp = false;
        }
        return true;
    }

    public void start() {
        this.engine = new Thread(this);
        this.engine.start();
        this.engine.setPriority(1);
        this.successp = false;
        this.donep = false;
        this.startt = System.currentTimeMillis();
    }

    public void stop() {
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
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

    public CyberIOPoinsettia(Applet a) {
        this.app = a;
    }

    public String getmsg() {
        return this.mymsg;
    }

    public void msg(String s) {
        System.out.println(s);
        this.mymsg = s;
    }

    public String sendcgi(String script, String home, int port, String querystr, byte[] data, int datalength) {
        DataInputStream datain;
        DataOutputStream dataout;
        InputStream inp;
        OutputStream outp;
        Socket sock;
        String receipt = "";
        String rdata = "";
        this.msg("Status: Connecting to " + home + " ...");
        try {
            sock = new Socket(home, port);
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = e + " (socket: Host: " + home + "\tPort: " + port + ")";
            this.msg("Error in instantiating socket.");
            System.out.println(rdata);
            return null;
        }
        try {
            this.msg("Status: Opening socket i/o.");
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = e + " (getstream)";
            this.msg("Error in opening sockets i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            this.msg("Status: Opening data i/o.");
            dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = e + " (Dstream)";
            this.msg("Error in opening data i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            String line;
            this.msg("Status: Submitting data to server.");
            dataout.writeBytes("POST " + script + "?" + querystr + " HTTP/1.0\r\n");
            dataout.writeBytes("Content-type: application/octet-stream\r\n");
            dataout.writeBytes("Content-length: " + (datalength + 4) + "\r\n");
            dataout.writeBytes("\r\n");
            dataout.writeInt(datalength);
            dataout.write(data, 0, datalength);
            dataout.writeBytes("\r\n");
            boolean body = false;
            this.msg("Retrieving receipt ...");
            while ((line = datain.readLine()) != null) {
                if (body) {
                    receipt = receipt + line + "\n";
                }
                if (!line.equals("")) continue;
                body = true;
            }
            this.msg("Done.");
        }
        catch (Exception e) {
            rdata = e + " (write)";
            this.msg("Error -- unable to submit.");
            System.out.println("Error. Failure. " + rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            dataout.close();
            datain.close();
        }
        catch (IOException iOException) {}
        try {
            sock.close();
        }
        catch (IOException iOException) {}
        return receipt;
    }

    public String pickupcgi(String script, String home, int port, String querystr) {
        DataInputStream datain;
        DataOutputStream dataout;
        InputStream inp;
        OutputStream outp;
        Socket sock;
        boolean res = false;
        String sdata = "pickup";
        String receipt = "";
        String rdata = "";
        this.msg("Connecting to " + home + " ...");
        try {
            this.msg("Opening socket ...");
            sock = new Socket(home, port);
            this.msg("Done.");
        }
        catch (Exception e) {
            rdata = e + " (socket: Host: " + home + "\tPort: " + port + ")";
            this.msg("Error opening socket.");
            System.out.println(rdata);
            return null;
        }
        try {
            this.msg("Opening socket i/o ...");
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Done.");
        }
        catch (Exception e) {
            rdata = e + " (getstream)";
            this.msg("Error opening socket i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            this.msg("Opening data i/o ...");
            dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Done.");
        }
        catch (Exception e) {
            rdata = e + " (Dstream)";
            this.msg("Error opening data i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            String line;
            this.msg("Posting request to server.");
            dataout.writeBytes("POST " + script + "?" + querystr + " HTTP/1.0\r\n");
            dataout.writeBytes("Content-type: application/octet-stream\r\n");
            dataout.writeBytes("Content-length: " + sdata.length() + "\r\n");
            dataout.writeBytes("\r\n");
            dataout.writeBytes(sdata);
            dataout.writeBytes("\r\n");
            this.msg("Starting read ...");
            while ((line = datain.readLine()) != null) {
                if (!line.equals("")) continue;
                this.msg("Authenticating ...");
                line = datain.readLine();
                receipt = receipt + line;
                if (line.charAt(0) != '*') {
                    this.msg("Access was denied.");
                    while ((line = datain.readLine()) != null) {
                        receipt = receipt + line;
                    }
                    res = false;
                } else {
                    this.msg("Access has been authorized.");
                    this.msg("Reading data now ...");
                    this.pickupdatalen = datain.readInt();
                    this.pickupdata = null;
                    this.pickupdata = new byte[this.pickupdatalen];
                    this.msg("Reading " + this.pickupdatalen + " bytes.");
                    datain.readFully(this.pickupdata, 0, this.pickupdatalen);
                    receipt = receipt + "Successfully read " + this.pickupdatalen + " bytes.";
                    res = true;
                }
                break;
            }
        }
        catch (Exception e) {
            rdata = e + " (write)";
            this.msg("Error in read.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return null;
        }
        try {
            dataout.close();
            datain.close();
        }
        catch (IOException iOException) {}
        try {
            sock.close();
        }
        catch (IOException iOException) {}
        return receipt;
    }
}
