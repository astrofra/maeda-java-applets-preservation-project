import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.StringTokenizer;
import java.applet.Applet;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class oneline99
{
    int npts;
    int[] xpts;
    int[] ypts;
    onelinecoder olc;
    String hostname;
    int hostport;
    String hostcgipath;
    String msgstr;
    boolean cancelp;
    boolean successp;
    String pickupcmd;
    String pickupqs;
    String pickupres;
    public int pickupdatalen;
    public byte[] pickupdata;
    boolean pickupbinaryp;
    Vector dired;
    String ctype;
    public int sendid;
    public int sendlen;
    public int index_num;
    Applet app;
    
    public linepak dogetnthline(final int n) {
        for (int i = 0; i < this.dired.size(); ++i) {
            final folder f = this.dired.elementAt(i);
            if (f.start <= n && f.end >= n) {
                return this.dogetline(f.yr, f.mon, n);
            }
        }
        return null;
    }
    
    public linepak dogetline(final int yr, final int mon, final int entry) {
        this.successp = false;
        this.cancelp = false;
        this.pickupbinaryp = true;
        final String res = this.pickupcgi("olget.pl", "yrmon=" + yr + "_" + mon + "&det=" + entry);
        System.out.println("res is: " + res);
        if (res == null) {
            return null;
        }
        this.pickupres = res;
        if (this.pickupbinaryp) {
            this.olc.nbytes = this.pickupdatalen;
            this.olc.bs = this.pickupdata;
            this.sp("*decoding*");
            this.npts = this.olc.decode(this.pickupdata);
            this.xpts = this.olc.xs;
            this.ypts = this.olc.ys;
            return new linepak(this.olc.newxs(), this.olc.newys(), this.olc.numxy());
        }
        return null;
    }
    
    public int dodired() {
        this.successp = false;
        this.cancelp = false;
        this.pickupbinaryp = false;
        final String res = this.pickupcgi("olget.pl", "index=true");
        if (res != null) {
            this.pickupres = res;
            final StringTokenizer st = new StringTokenizer(this.getpickupreceipt());
            final int lastnum = Integer.parseInt(st.nextToken()) - 1;
            this.dired = new Vector();
            int lastind = 0;
            final String s = st.nextToken();
            while (st.hasMoreTokens()) {
                final int yr = Integer.parseInt(st.nextToken());
                final int mon = Integer.parseInt(st.nextToken());
                final String fname = String.valueOf(yr) + "_" + mon;
                final int curind = Integer.parseInt(st.nextToken());
                final folder fol;
                this.dired.addElement(fol = new folder(fname, lastind, curind, yr, mon));
                lastind = curind + 1;
                fol.print();
            }
            System.out.println("Index is resident.");
            return lastind;
        }
        return 0;
    }
    
    public String getpickupreceipt() {
        return this.pickupres;
    }
    
    public void msg(final String s) {
        this.msgstr = s;
    }
    
    public synchronized String getmsg() {
        return this.msgstr;
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public void allocbufs() {
        final int startbuf = 16;
        this.xpts = new int[startbuf];
        this.ypts = new int[startbuf];
    }
    
    public String pickupcgi(String script, final String querystr) {
        final String home = this.hostname;
        final int port = this.hostport;
        boolean res = false;
        final String sdata = "pickup";
        String receipt = "";
        String rdata = "";
        script = String.valueOf(this.hostcgipath) + script;
        System.out.println("qs is: " + querystr);
        System.out.println("script is: " + script);
        if (this.cancelp) {
            this.msg("Cancelling");
            return "";
        }
        this.msg("Connecting to " + home + " ...");
        Socket sock;
        try {
            this.msg("Opening socket ...");
            sock = new Socket(home, port);
            this.msg("Done.");
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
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
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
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
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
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
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
            dataout.writeBytes("POST " + script + "?" + querystr + " HTTP/1.0\r\n");
            dataout.writeBytes("Content-type: " + this.ctype + "\r\n");
            dataout.writeBytes("Content-length: " + sdata.length() + "\r\n");
            dataout.writeBytes("\r\n");
            dataout.writeBytes(sdata);
            dataout.writeBytes("\r\n");
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
            final boolean body = false;
            this.msg("Starting read ...");
            String line;
            while ((line = datain.readLine()) != null) {
                if (this.cancelp) {
                    this.msg("Cancelling");
                    return "";
                }
                if (!line.equals("")) {
                    continue;
                }
                this.msg("Authenticating ...");
                line = datain.readLine();
                if (line.charAt(0) != '*') {
                    this.msg("Access was denied.");
                    while ((line = datain.readLine()) != null) {
                        receipt = String.valueOf(receipt) + line + "\n";
                    }
                    res = false;
                    break;
                }
                this.msg("Access has been authorized with ." + line);
                this.msg("Reading data now ... mode: " + (this.pickupbinaryp ? "b" : "a"));
                if (this.pickupbinaryp) {
                    this.pickupdatalen = datain.readInt();
                    this.pickupdata = null;
                    this.pickupdata = new byte[this.pickupdatalen];
                    this.msg("Reading " + this.pickupdatalen + " bytes.");
                    datain.readFully(this.pickupdata, 0, this.pickupdatalen);
                    receipt = String.valueOf(receipt) + "Successfully read " + this.pickupdatalen + " bytes.";
                    this.msg(receipt);
                }
                else {
                    receipt = "";
                    while ((line = datain.readLine()) != null) {
                        receipt = String.valueOf(receipt) + line + "\n";
                    }
                }
                res = true;
                break;
            }
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (write)";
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
        return res ? receipt : null;
    }
    
    public int measurelength(final int[] xs, final int[] ys, final int xyi) {
        final long tdx = 0L;
        final long tdy = 0L;
        int dy = 0;
        int dx = 0;
        double td = 0.0;
        for (int i = 0; i < xyi - 1; ++i) {
            dx = xs[i + 1] - xs[i];
            dy = ys[i + 1] - ys[i];
            td += Math.sqrt(dx * dx + dy * dy);
        }
        return (int)(td + 0.5);
    }
    
    public int dosend(final String name, final int[] xpts, final int[] ypts, final int npts) {
        this.successp = false;
        boolean errorp = false;
        final byte[] myb = this.olc.encode(xpts, ypts, npts);
        final int nbytes = this.olc.nbytes;
        final int plen = this.measurelength(xpts, ypts, npts);
        final String qs = "name=" + name + "&pixlen=" + plen + "&";
        final String res = this.sendcgi("olupload.pl", qs, myb, nbytes);
        this.msg(res);
        if (res == null) {
            return -1;
        }
        if (res.startsWith("*")) {
            final StringTokenizer st = new StringTokenizer(res.substring(1), "\n");
            final String so = st.nextToken();
            final int lineid = Integer.parseInt(so);
            final String s = st.nextToken();
            final int linelen = Integer.parseInt(s);
            this.sendid = lineid;
            this.sendlen = linelen;
            this.msg("Your ID number is " + lineid + ". " + "The line is now " + linelen + " pixels long.");
            return this.index_num = this.sendid;
        }
        this.msg("Error: " + res);
        errorp = true;
        return -1;
    }
    
    public oneline99() {
        this.npts = 0;
        this.xpts = new int[1];
        this.ypts = new int[1];
        this.olc = new onelinecoder(this);
        this.hostcgipath = "";
        this.cancelp = false;
        this.successp = false;
        this.pickupcmd = "olget.pl";
        this.pickupqs = "yrmon=1999_6&det=48";
        this.pickupres = "";
        this.pickupdatalen = 0;
        this.pickupbinaryp = true;
        this.ctype = "application/octet-stream";
    }
    
    public oneline99(final String s, final Applet myapp) {
        this.npts = 0;
        this.xpts = new int[1];
        this.ypts = new int[1];
        this.olc = new onelinecoder(this);
        this.hostcgipath = "";
        this.cancelp = false;
        this.successp = false;
        this.pickupcmd = "olget.pl";
        this.pickupqs = "yrmon=1999_6&det=48";
        this.pickupres = "";
        this.pickupdatalen = 0;
        this.pickupbinaryp = true;
        this.ctype = "application/octet-stream";
        boolean debugp = false;
        this.app = myapp;
        System.out.println("**** ONELINE INSTANTIATED");
        this.hostname = myapp.getDocumentBase().getHost();
        this.hostport = myapp.getDocumentBase().getPort();
        this.hostcgipath = "/CGI/";
        debugp = this.hostname.equals("");
        System.out.println("debugp " + debugp);
        debugp = false;
        final String foo = myapp.getParameter("connectinfo");
        String connhost = "oneline.dnp-sp.co.jp";
        String connname = "210.140.12.36";
        if (foo != null) {
            final StringTokenizer st = new StringTokenizer(foo, " ");
            connhost = st.nextToken();
            connname = st.nextToken();
            System.out.println("newconnslipped in: " + connhost + "@" + connname);
        }
        this.hostname = "210.140.12.36";
        this.hostport = 80;
        this.hostcgipath = "/CGI/";
        System.out.println("HARDWIRED: conn confirmed as: " + connhost + "@" + connname);
        if (debugp || this.hostport == -1) {
            this.msg("**Error cannot open host");
            System.out.println("**Error: using debug settings for host");
            this.hostname = "192.168.1.252";
            this.hostport = 80;
            this.hostcgipath = "/CGI/";
        }
        System.out.println("[" + s + "]" + "host info is : (" + this.hostname + ") on [" + this.hostport + "]");
        this.allocbufs();
        this.app = myapp;
    }
    
    public String sendcgi(String script, final String querystr, final byte[] data, final int datalength) {
        String receipt = "";
        String rdata = "";
        final String home = this.hostname;
        final int port = this.hostport;
        script = String.valueOf(this.hostcgipath) + script;
        System.out.println("Query is: " + querystr + ", script is: " + script);
        this.msg("Status: Connecting to " + home + " ...");
        Socket sock;
        try {
            sock = new Socket(home, port);
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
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
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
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
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex2) {}
            return null;
        }
        try {
            this.msg("Status: Submitting data to server.");
            final String submitstr = "POST " + script + "?" + querystr + " HTTP/1.0\r\n";
            this.msg("Writing out " + datalength + " bytes.");
            dataout.writeBytes(submitstr);
            dataout.writeBytes("Content-type: " + this.ctype + "\r\n");
            dataout.writeBytes("Content-length: " + (datalength + 4) + "\r\n");
            System.out.println("contentlen is " + (datalength + 4));
            dataout.writeBytes("\r\n");
            dataout.writeInt(datalength);
            dataout.write(data, 0, datalength);
            dataout.writeBytes("\r\n");
            this.msg("OK.");
            boolean body = false;
            this.msg("Retrieving receipt ...");
            String line;
            while ((line = datain.readLine()) != null) {
                if (body) {
                    receipt = String.valueOf(receipt) + line + "\n";
                }
                if (line.equals("")) {
                    body = true;
                }
            }
            this.msg("Done.");
        }
        catch (final Exception obj) {
            rdata = String.valueOf(String.valueOf(obj)) + " (write)";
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
    
    public boolean firewallcheckp() {
        final String home = this.hostname;
        String rdata = "";
        final int port = this.hostport;
        this.msg("*Commencing firewall connection test to " + home + " on port " + port);
        this.msg("*Cleared test if next message is 'OK'.");
        Socket sock;
        try {
            sock = new Socket(home, port);
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
            System.out.println(rdata);
            return false;
        }
        OutputStream outp;
        InputStream inp;
        try {
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex) {}
            return false;
        }
        DataInputStream datain;
        try {
            final DataOutputStream dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Status: Opened.");
        }
        catch (final Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (final IOException ex2) {}
            return false;
        }
        try {
            datain.close();
            sock.close();
        }
        catch (final Exception ex3) {
            return false;
        }
        this.msg("OK.");
        return true;
    }
}
