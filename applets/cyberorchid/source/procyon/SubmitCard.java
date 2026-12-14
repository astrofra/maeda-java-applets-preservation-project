import java.awt.Rectangle;
import java.awt.Graphics;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.awt.Container;
import java.awt.CardLayout;
import java.awt.Button;
import java.awt.Event;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class SubmitCard extends Panel
{
    Orchid ff;
    String s1;
    String s2;
    String s3;
    String s4;
    SubmitPanel spanel;
    SubmitForm sform;
    GraphicsCards cds;
    private final String ctype = "application/octet-stream";
    private String rdata;
    private String home;
    private int port;
    
    public SubmitCard(final Orchid f, final String myhome, final int myport, final GraphicsCards cc) {
        this.rdata = "";
        this.ff = f;
        this.cds = cc;
        this.setBackground(Color.darkGray);
        this.setLayout(new BorderLayout());
        this.add("Center", this.spanel = new SubmitPanel(f));
        this.add("North", this.sform = new SubmitForm(f));
        this.home = myhome;
        this.port = myport;
    }
    
    public boolean action(final Event e, final Object arg) {
        if (e.target instanceof Button) {
            final Button k = (Button)e.target;
            if ("Send".equals(k.getLabel())) {
                this.spanel.msg("Send feature disabled.");
            }
            else if ("Cancel".equals(k.getLabel())) {
                ((CardLayout)this.cds.getLayout()).show(this.cds, "send");
            }
        }
        return true;
    }
    
    public boolean dosubmit() {
        final String script = "/cgi-bin/yayoi/cyberorch/submit3";
        this.rdata = "";
        this.spanel.msg("Status: Connecting to " + this.home + " ...");
        Socket sock;
        try {
            sock = new Socket(this.home, this.port);
            this.spanel.msg("Status: Opened.");
        }
        catch (final Exception e) {
            this.rdata = String.valueOf(String.valueOf(e)) + " (socket: Host: " + this.home + "\tPort: " + this.port + ")";
            this.spanel.msg("Error in instantiating socket.");
            System.out.println(this.rdata);
            return false;
        }
        OutputStream outp;
        InputStream inp;
        try {
            this.spanel.msg("Status: Opening socket i/o.");
            outp = sock.getOutputStream();
            inp = sock.getInputStream();
            this.spanel.msg("Status: Opened.");
        }
        catch (final Exception e) {
            this.rdata = String.valueOf(String.valueOf(e)) + " (getstream)";
            this.spanel.msg("Error in opening sockets i/o.");
            System.out.println(this.rdata);
            try {
                sock.close();
            }
            catch (final IOException ex) {}
            return false;
        }
        DataOutputStream dataout;
        DataInputStream datain;
        try {
            this.spanel.msg("Status: Opening data i/o.");
            dataout = new DataOutputStream(outp);
            datain = new DataInputStream(inp);
            this.spanel.msg("Status: Opened.");
        }
        catch (final Exception e) {
            this.rdata = String.valueOf(String.valueOf(e)) + " (Dstream)";
            this.spanel.msg("Error in opening data i/o.");
            System.out.println(this.rdata);
            try {
                sock.close();
            }
            catch (final IOException ex2) {}
            return false;
        }
        try {
            this.spanel.msg("Status: Submitting data to server.");
            final String qs = this.ff.makeSubmitQS(this.sform.userid(), this.sform.passwd());
            dataout.writeBytes("POST " + script + "?" + qs + " HTTP/1.0\r\n");
            dataout.writeBytes("Content-type: application/octet-stream\r\n");
            final int totallen = this.ff.lenOrchidCore() + this.ff.lenOrchidMessage() + this.ff.lenOrchidVariation();
            dataout.writeBytes("Content-length: " + totallen + "\r\n");
            dataout.writeBytes("\r\n");
            this.ff.writeOrchidCore(dataout);
            this.ff.writeOrchidMessage(dataout);
            this.ff.writeOrchidVariation(dataout);
            dataout.writeBytes("\r\n");
            this.spanel.msg("Status: Submitted.");
            final boolean body = false;
            this.spanel.msg("Status: Authenticating ...");
            String line;
            while ((line = datain.readLine()) != null) {
                if (line.equals("")) {
                    line = datain.readLine();
                    if (line.charAt(0) != '*') {
                        System.out.println("Unsuccessful. " + line);
                        this.spanel.msg("Error: Could not authenticate.");
                        while ((line = datain.readLine()) != null) {
                            System.out.println(line);
                        }
                    }
                    else {
                        this.spanel.msg("Status: Authorization ok ... getting confirmation number.");
                        line = datain.readLine();
                        this.spanel.msg("The confirmation ID for your order is " + line + ".");
                        this.spanel.repaint();
                    }
                }
            }
        }
        catch (final Exception obj) {
            this.rdata = String.valueOf(String.valueOf(obj)) + " (write)";
            this.spanel.msg("Error -- unable to submit.");
            System.out.println("Error. Failure. " + this.rdata);
            try {
                sock.close();
            }
            catch (final IOException ex3) {}
            return false;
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
        return true;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
    }
}
