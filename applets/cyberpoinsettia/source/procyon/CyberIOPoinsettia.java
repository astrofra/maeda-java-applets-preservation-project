import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.StringTokenizer;
import java.util.Date;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class CyberIOPoinsettia implements Runnable
{
    public String mymsg;
    public long startt;
    Thread engine;
    boolean donep;
    public long sleep;
    boolean successp;
    boolean sendp;
    public byte[] mybytes;
    public int nbytes;
    public int growinc;
    Applet app;
    String myhome;
    int myport;
    String myqs;
    String mycgi;
    boolean debugp;
    EdelNode[] pickupnd;
    int pickupmaxnodes;
    public String pickupmsg;
    private final String ctype = "application/octet-stream";
    public int pickupdatalen;
    public byte[] pickupdata;
    
    public int fixbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public boolean pickuphex(final String hd, final EdelNode[] nd, final int maxnodes) {
        this.successp = false;
        this.nbytes = hd.length() / 2;
        if (this.mybytes != null) {
            this.mybytes = null;
        }
        this.mybytes = new byte[this.nbytes + 2];
        try {
            for (int i = 0, j = 0; i < this.nbytes; ++i, j += 2) {
                this.mybytes[i] = (byte)Integer.parseInt(hd.substring(j, j + 2), 16);
            }
        }
        catch (final Exception ex) {
            System.out.println("Unable to parse hex stream.");
            return false;
        }
        this.convertEdelnodesfrombytes(nd, maxnodes);
        this.pickupmsg = this.bytegetstring();
        return this.successp = true;
    }
    
    public void hexout() {
        String res = "";
        System.out.println("nbyte is: " + this.nbytes);
        for (int i = 0; i < this.nbytes; ++i) {
            final int a = this.fixbyte(this.mybytes[i]);
            final String s = Integer.toString(a, 16);
            res += ((s.length() == 1) ? ("0" + s) : s);
            if (res.length() > 80) {
                System.out.println(res);
                res = "";
            }
        }
        System.out.println(res);
    }
    
    public void pickupCard(final EdelNode[] nd, final int maxnodes, final String userid, final String passwd) {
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
        }
        else {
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
    
    public void submitCard(final EdelNode[] nd, final int n, final String sendto, final Date senddate, final String msg, final String userid, final String passwd) {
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
        }
        else {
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
    
    public void convertEdelnodes2bytes(final EdelNode[] nd, final int n) {
        int count = 0;
        for (int i = 0; i < n; ++i) {
            if (nd[i].inusep) {
                ++count;
            }
        }
        this.mybytes = new byte[64];
        this.nbytes = 0;
        this.byteaddshort((short)count);
        for (int i = 0; i < n; ++i) {
            final EdelNode e = nd[i];
            if (nd[i].inusep) {
                this.byteaddshort((short)i);
                this.byteaddshort((short)e.x);
                this.byteaddshort((short)e.y);
                this.byteaddshort((short)e.c);
                this.byteaddshort((short)e.n);
                for (int j = 0; j < e.n; ++j) {
                    this.byteaddshort((short)e.nodes[j]);
                }
            }
        }
    }
    
    public void convertEdelnodesfrombytes(final EdelNode[] nd, final int n) {
        int count = 0;
        for (int i = 0; i < n; ++i) {
            nd[i].inusep = false;
        }
        this.nbytes = 0;
        count = this.bytegetshort();
        System.out.println("nodes is: " + count);
        for (int j = 0; j < count; ++j) {
            final int i = this.bytegetshort();
            final EdelNode e = nd[i];
            e.inusep = true;
            e.x = this.bytegetshort();
            e.y = this.bytegetshort();
            e.c = (char)this.bytegetshort();
            e.n = this.bytegetshort();
            for (int k = 0; k < e.n; ++k) {
                e.nodes[k] = this.bytegetshort();
            }
        }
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
    
    public void byteaddstring(final String s) {
        this.byteaddshort((short)s.length());
        for (int i = 0; i < s.length(); ++i) {
            this.byteaddunichar(s.charAt(i));
        }
    }
    
    public String bytegetstring() {
        String s = "";
        for (int n = this.bytegetshort(), i = 0; i < n; ++i) {
            s += this.bytegetunichar();
        }
        return s;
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
    
    public boolean readclock() {
        this.successp = false;
        final String res = this.pickupcgi(this.mycgi, this.myhome, this.myport, this.myqs);
        if (res.charAt(0) == '*') {
            this.mybytes = this.pickupdata;
            this.nbytes = this.pickupdatalen;
            this.msg("Pickup OK");
            this.convertEdelnodesfrombytes(this.pickupnd, this.pickupmaxnodes);
            this.pickupmsg = this.bytegetstring();
            System.out.println("msg is: " + this.pickupmsg);
            this.successp = true;
        }
        else {
            this.successp = false;
            this.msg(res);
        }
        return true;
    }
    
    public boolean writeclock() {
        final String res = this.sendcgi(this.mycgi, this.myhome, this.myport, this.myqs, this.mybytes, this.nbytes);
        if (res.charAt(0) == '*') {
            this.successp = true;
            final StringTokenizer st = new StringTokenizer(res, "\n");
            st.nextToken();
            this.msg("Receipt = " + st.nextToken());
        }
        else {
            this.successp = false;
        }
        return true;
    }
    
    public void start() {
        (this.engine = new Thread(this)).start();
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
    
    public CyberIOPoinsettia(final Applet a) {
        this.mymsg = "";
        this.donep = false;
        this.sleep = 10L;
        this.successp = false;
        this.sendp = false;
        this.growinc = 512;
        this.debugp = true;
        this.pickupmsg = "nil";
        this.app = a;
    }
    
    public String getmsg() {
        return this.mymsg;
    }
    
    public void msg(final String s) {
        System.out.println(s);
        this.mymsg = s;
    }
    
    public String sendcgi(final String script, final String home, final int port, final String querystr, final byte[] data, final int datalength) {
        String receipt = "";
        String rdata = "";
        this.msg("Status: Connecting to " + home + " ...");
        Socket sock;
        try {
            sock = new Socket(home, port);
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = e + " (socket: Host: " + home + "\tPort: " + port + ")";
            this.msg("Error in instantiating socket.");
            System.out.println(rdata);
            return null;
        }
        OutputStream outp;
        InputStream inp;
        try {
            this.msg("Status: Opening socket i/o.");
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = e + " (getstream)";
            this.msg("Error in opening sockets i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex) {}
            return null;
        }
        DataOutputStream dataout;
        DataInputStream datain;
        try {
            this.msg("Status: Opening data i/o.");
            dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = e + " (Dstream)";
            this.msg("Error in opening data i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex2) {}
            return null;
        }
        try {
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
            String line;
            while ((line = datain.readLine()) != null) {
                if (body) {
                    receipt = receipt + line + "\n";
                }
                if (line.equals("")) {
                    body = true;
                }
            }
            this.msg("Done.");
        }
        catch (final Exception obj) {
            rdata = obj + " (write)";
            this.msg("Error -- unable to submit.");
            System.out.println("Error. Failure. " + rdata);
            try {
                sock.close();
            }
            catch (final IOException ex3) {}
            return null;
        }
        try {
            dataout.close();
            datain.close();
        }
        catch (final IOException ex4) {}
        try {
            sock.close();
        }
        catch (final IOException ex5) {}
        return receipt;
    }
    
    public String pickupcgi(final String script, final String home, final int port, final String querystr) {
        boolean res = false;
        final String sdata = "pickup";
        String receipt = "";
        String rdata = "";
        this.msg("Connecting to " + home + " ...");
        Socket sock;
        try {
            this.msg("Opening socket ...");
            sock = new Socket(home, port);
            this.msg("Done.");
        }
        catch (final Exception e) {
            rdata = e + " (socket: Host: " + home + "\tPort: " + port + ")";
            this.msg("Error opening socket.");
            System.out.println(rdata);
            return null;
        }
        OutputStream outp;
        InputStream inp;
        try {
            this.msg("Opening socket i/o ...");
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Done.");
        }
        catch (final Exception e) {
            rdata = e + " (getstream)";
            this.msg("Error opening socket i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex) {}
            return null;
        }
        DataOutputStream dataout;
        DataInputStream datain;
        try {
            this.msg("Opening data i/o ...");
            dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Done.");
        }
        catch (final Exception e) {
            rdata = e + " (Dstream)";
            this.msg("Error opening data i/o.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex2) {}
            return null;
        }
        try {
            this.msg("Posting request to server.");
            dataout.writeBytes("POST " + script + "?" + querystr + " HTTP/1.0\r\n");
            dataout.writeBytes("Content-type: application/octet-stream\r\n");
            dataout.writeBytes("Content-length: " + sdata.length() + "\r\n");
            dataout.writeBytes("\r\n");
            dataout.writeBytes(sdata);
            dataout.writeBytes("\r\n");
            this.msg("Starting read ...");
            String line;
            while ((line = datain.readLine()) != null) {
                if (line.equals("")) {
                    this.msg("Authenticating ...");
                    line = datain.readLine();
                    receipt += line;
                    if (line.charAt(0) != '*') {
                        this.msg("Access was denied.");
                        while ((line = datain.readLine()) != null) {
                            receipt += line;
                        }
                        res = false;
                        break;
                    }
                    this.msg("Access has been authorized.");
                    this.msg("Reading data now ...");
                    this.pickupdatalen = datain.readInt();
                    this.pickupdata = null;
                    this.pickupdata = new byte[this.pickupdatalen];
                    this.msg("Reading " + this.pickupdatalen + " bytes.");
                    datain.readFully(this.pickupdata, 0, this.pickupdatalen);
                    receipt = receipt + "Successfully read " + this.pickupdatalen + " bytes.";
                    res = true;
                    break;
                }
            }
        }
        catch (final Exception obj) {
            rdata = obj + " (write)";
            this.msg("Error in read.");
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex3) {}
            return null;
        }
        try {
            dataout.close();
            datain.close();
        }
        catch (final IOException ex4) {}
        try {
            sock.close();
        }
        catch (final IOException ex5) {}
        return receipt;
    }
}
