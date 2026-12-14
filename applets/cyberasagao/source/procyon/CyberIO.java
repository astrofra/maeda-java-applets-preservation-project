import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

// 
// Decompiled by Procyon v0.6.0
// 

public class CyberIO
{
    Garden gar;
    private final String ctype = "application/octet-stream";
    public int pickupdatalen;
    public byte[] pickupdata;
    
    public CyberIO(final Garden ga) {
        this.gar = ga;
    }
    
    public void msg(final String s) {
        System.out.println(s);
        this.gar.sendstr = s;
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
        System.out.println("receipt is: " + receipt);
        if (res) {
            return receipt;
        }
        return null;
    }
}
