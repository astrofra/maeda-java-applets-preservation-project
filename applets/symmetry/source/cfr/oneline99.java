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
import java.util.StringTokenizer;
import java.util.Vector;

public class oneline99 {
    int npts = 0;
    int[] xpts = new int[1];
    int[] ypts = new int[1];
    onelinecoder olc = new onelinecoder(this);
    String hostname;
    int hostport;
    String hostcgipath = "";
    String msgstr;
    boolean cancelp = false;
    boolean successp = false;
    String pickupcmd = "olget.pl";
    String pickupqs = "yrmon=1999_6&det=48";
    String pickupres = "";
    public int pickupdatalen = 0;
    public byte[] pickupdata;
    boolean pickupbinaryp = true;
    Vector dired;
    String ctype = "application/octet-stream";
    public int sendid;
    public int sendlen;
    public int index_num;
    Applet app;

    public linepak dogetnthline(int n) {
        int i = 0;
        while (i < this.dired.size()) {
            folder f = (folder)this.dired.elementAt(i);
            if (f.start <= n && f.end >= n) {
                return this.dogetline(f.yr, f.mon, n);
            }
            ++i;
        }
        return null;
    }

    public linepak dogetline(int yr, int mon, int entry) {
        this.successp = false;
        this.cancelp = false;
        this.pickupbinaryp = true;
        String res = this.pickupcgi("olget.pl", "yrmon=" + yr + "_" + mon + "&det=" + entry);
        System.out.println("res is: " + res);
        if (res != null) {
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
        return null;
    }

    public int dodired() {
        this.successp = false;
        this.cancelp = false;
        this.pickupbinaryp = false;
        String res = this.pickupcgi("olget.pl", "index=true");
        if (res != null) {
            this.pickupres = res;
            StringTokenizer st = new StringTokenizer(this.getpickupreceipt());
            int lastnum = Integer.parseInt(st.nextToken()) - 1;
            this.dired = new Vector();
            int lastind = 0;
            String s = st.nextToken();
            while (st.hasMoreTokens()) {
                int yr = Integer.parseInt(st.nextToken());
                int mon = Integer.parseInt(st.nextToken());
                String fname = String.valueOf(yr) + "_" + mon;
                int curind = Integer.parseInt(st.nextToken());
                folder fol = new folder(fname, lastind, curind, yr, mon);
                this.dired.addElement(fol);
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

    public void msg(String s) {
        this.msgstr = s;
    }

    public synchronized String getmsg() {
        return this.msgstr;
    }

    public void sp(String s) {
        System.out.println(s);
    }

    public void allocbufs() {
        int startbuf = 16;
        this.xpts = new int[startbuf];
        this.ypts = new int[startbuf];
    }

    public String pickupcgi(String script, String querystr) {
        DataInputStream datain;
        DataOutputStream dataout;
        InputStream inp;
        OutputStream outp;
        Socket sock;
        String home = this.hostname;
        int port = this.hostport;
        boolean res = false;
        String sdata = "pickup";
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
        try {
            this.msg("Opening socket ...");
            sock = new Socket(home, port);
            this.msg("Done.");
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
            this.msg("Error opening socket.");
            System.out.println(rdata);
            return null;
        }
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
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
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
            if (this.cancelp) {
                this.msg("Cancelling");
                return "";
            }
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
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
            boolean body = false;
            this.msg("Starting read ...");
            while ((line = datain.readLine()) != null) {
                if (this.cancelp) {
                    this.msg("Cancelling");
                    return "";
                }
                if (!line.equals("")) continue;
                this.msg("Authenticating ...");
                line = datain.readLine();
                if (line.charAt(0) != '*') {
                    this.msg("Access was denied.");
                    while ((line = datain.readLine()) != null) {
                        receipt = String.valueOf(receipt) + line + "\n";
                    }
                    res = false;
                } else {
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
                    } else {
                        receipt = "";
                        while ((line = datain.readLine()) != null) {
                            receipt = String.valueOf(receipt) + line + "\n";
                        }
                    }
                    res = true;
                }
                break;
            }
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (write)";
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
        return res ? receipt : null;
    }

    public int measurelength(int[] xs, int[] ys, int xyi) {
        long tdx = 0L;
        long tdy = 0L;
        int dy = 0;
        int dx = 0;
        double td = 0.0;
        int i = 0;
        while (i < xyi - 1) {
            dx = xs[i + 1] - xs[i];
            dy = ys[i + 1] - ys[i];
            td += Math.sqrt(dx * dx + dy * dy);
            ++i;
        }
        return (int)(td + 0.5);
    }

    public int dosend(String name, int[] xpts, int[] ypts, int npts) {
        this.successp = false;
        boolean errorp = false;
        byte[] myb = this.olc.encode(xpts, ypts, npts);
        int nbytes = this.olc.nbytes;
        int plen = this.measurelength(xpts, ypts, npts);
        String qs = "name=" + name + "&pixlen=" + plen + "&";
        String res = this.sendcgi("olupload.pl", qs, myb, nbytes);
        this.msg(res);
        if (res != null) {
            if (res.startsWith("*")) {
                StringTokenizer st = new StringTokenizer(res.substring(1), "\n");
                String so = st.nextToken();
                int lineid = Integer.parseInt(so);
                String s = st.nextToken();
                int linelen = Integer.parseInt(s);
                this.sendid = lineid;
                this.sendlen = linelen;
                this.msg("Your ID number is " + lineid + ". " + "The line is now " + linelen + " pixels long.");
                this.index_num = this.sendid;
                return this.index_num;
            }
            this.msg("Error: " + res);
            errorp = true;
            return -1;
        }
        return -1;
    }

    public oneline99() {
    }

    public oneline99(String s, Applet myapp) {
        boolean debugp = false;
        this.app = myapp;
        System.out.println("**** ONELINE INSTANTIATED");
        this.hostname = myapp.getDocumentBase().getHost();
        this.hostport = myapp.getDocumentBase().getPort();
        this.hostcgipath = "/CGI/";
        debugp = this.hostname.equals("");
        System.out.println("debugp " + debugp);
        debugp = false;
        String foo = myapp.getParameter("connectinfo");
        String connhost = "oneline.dnp-sp.co.jp";
        String connname = "210.140.12.36";
        if (foo != null) {
            StringTokenizer st = new StringTokenizer(foo, " ");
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

    public String sendcgi(String script, String querystr, byte[] data, int datalength) {
        DataInputStream datain;
        DataOutputStream dataout;
        InputStream inp;
        OutputStream outp;
        Socket sock;
        String receipt = "";
        String rdata = "";
        String home = this.hostname;
        int port = this.hostport;
        script = String.valueOf(this.hostcgipath) + script;
        System.out.println("Query is: " + querystr + ", script is: " + script);
        this.msg("Status: Connecting to " + home + " ...");
        try {
            sock = new Socket(home, port);
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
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
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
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
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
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
            String submitstr = "POST " + script + "?" + querystr + " HTTP/1.0\r\n";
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
            while ((line = datain.readLine()) != null) {
                if (body) {
                    receipt = String.valueOf(receipt) + line + "\n";
                }
                if (!line.equals("")) continue;
                body = true;
            }
            this.msg("Done.");
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (write)";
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

    public boolean firewallcheckp() {
        DataInputStream datain;
        InputStream inp;
        OutputStream outp;
        Socket sock;
        String home = this.hostname;
        String rdata = "";
        int port = this.hostport;
        this.msg("*Commencing firewall connection test to " + home + " on port " + port);
        this.msg("*Cleared test if next message is 'OK'.");
        try {
            sock = new Socket(home, port);
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + home + "\tPort: " + port + ")";
            System.out.println(rdata);
            return false;
        }
        try {
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return false;
        }
        try {
            DataOutputStream dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.msg("Status: Opened.");
        }
        catch (Exception e) {
            rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
            System.out.println(rdata);
            try {
                sock.close();
            }
            catch (IOException iOException) {}
            return false;
        }
        try {
            datain.close();
            sock.close();
        }
        catch (Exception exception) {
            return false;
        }
        this.msg("OK.");
        return true;
    }
}

