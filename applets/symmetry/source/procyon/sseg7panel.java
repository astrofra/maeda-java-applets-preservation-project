import java.awt.image.ImageObserver;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class sseg7panel extends ggg99panel
{
    Vector nv;
    Image dirim;
    int dirw;
    int dirh;
    Applet app;
    Ctm ai;
    int scrollx;
    int scrolly;
    int marg3;
    
    public void readincached(final Graphics g) {
        int readc = 0;
        final int x = 0;
        int y = 0;
        g.setColor(Color.gray);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.white);
        try {
            final FileInputStream fs = new FileInputStream("dump.bin");
            final DataInputStream ds = new DataInputStream(fs);
            final int n = ds.readInt();
            System.out.println(String.valueOf(n) + " >>>>>>>>>> FOUND");
            int i;
            for (i = 0; i < n; ++i) {
                final linepak l = new linepak();
                l.readdata(ds);
                if (i % 250 == 0) {
                    final String string = "READ " + i;
                    final int n2 = x;
                    y += 2;
                    g.drawString(string, n2, y);
                }
                this.nv.addElement(l);
            }
            fs.close();
            readc = i;
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
        y = 0;
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, super.cbw, super.cbh);
        System.out.println("sourcing new rots");
        try {
            final FileInputStream in = new FileInputStream("rots.bin");
            final DataInputStream ds = new DataInputStream(in);
            int n = ds.readInt();
            if (n > readc) {
                n = readc;
            }
            g.setColor(Color.black);
            g.fillRect(0, 0, super.cbw, super.cbh);
            g.setColor(Color.white);
            for (int i = 0; i < n; ++i) {
                final linepak l = this.nv.elementAt(i);
                l.rot = ds.readInt();
                if (i % 250 == 0) {
                    final String string2 = "READ ROT" + i;
                    final int n3 = x;
                    y += 2;
                    g.drawString(string2, n3, y);
                }
            }
            in.close();
            this.repaint();
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    public sseg7panel(final Applet _app) {
        this.nv = new Vector();
        this.ai = new Ctm();
        this.scrollx = 0;
        this.scrolly = 0;
        this.marg3 = -300;
        this.app = _app;
    }
    
    public void doinits(final Graphics g) {
        this.readincached(g);
        g.setColor(Color.black);
        g.fillRect(0, 0, super.cbw, super.cbh);
        this.dirim = this.app.getImage(this.app.getDocumentBase(), "seg7b.JPG");
        g.setColor(Color.pink);
    }
    
    int dist(final int x0, final int y0, final int x1, final int y1) {
        final int dx = x0 - x1;
        final int dy = y0 - y1;
        return (int)Math.sqrt(dx * dx + dy * dy);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        int ss = 0;
        final int marg2 = 100;
        final long curt = System.currentTimeMillis();
        this.dirw = this.dirim.getWidth(this);
        this.dirh = this.dirim.getHeight(this);
        if (super.mx > super.cbw - marg2) {
            ss = super.mx - (super.cbw - marg2);
            this.scrollx += ss / 2;
        }
        if (super.mx < marg2) {
            ss = marg2 - super.mx;
            this.scrollx -= ss / 2;
        }
        if (this.scrollx < this.marg3) {
            this.scrollx = this.marg3;
        }
        if (this.scrollx + super.cbw + this.marg3 > this.dirw) {
            this.scrollx = this.dirw - super.cbw - this.marg3;
        }
        this.scrolly = (super.cbh - this.dirh) / 2;
        g.setColor(Color.white);
        g.fillRect(0, 0, super.cbw, super.cbh);
        int ind = 0;
        g.drawImage(this.dirim, -this.scrollx, this.scrolly, this);
        if (this.dirw > 0) {
            final float d = this.dirw / 226.0f;
            final float d2 = this.dirh / 20.0f;
            int c = (int)((super.mx + this.scrollx) / d);
            int r = (int)((super.my - this.scrolly) / d2);
            final int lastc = this.nv.size() - 1 - 4294;
            if (c < 0) {
                c = 0;
            }
            if (c > 225) {
                c = 225;
            }
            if (r < 0) {
                r = 0;
            }
            if (r > 19) {
                r = 19;
            }
            if (r == 19 && c > lastc) {
                r = 18;
            }
            ind = c + r * 226;
            if (ind >= this.nv.size()) {
                ind = this.nv.size() - 1;
                r = 19;
                c = lastc;
            }
            g.setColor(Color.gray);
            final int x0 = (int)(c * d + 0.5f);
            final int y0 = (int)(r * d + 0.5f);
            final int x2 = (int)((c + 1) * d + 0.5f);
            final int y2 = (int)((r + 1) * d + 0.5f);
            g.drawRect(x0 - this.scrollx, y0 + this.scrolly, x2 - x0, y2 - y0);
            final linepak ln = this.nv.elementAt(ind);
            if (ind % 2 == 1) {
                g.setColor(Color.red);
            }
            else {
                g.setColor(Color.blue);
            }
            this.ai.push();
            final int npts = ln.npts;
            final long tt = 50 * npts;
            final long tmarg = this.dist(ln.xs[0], ln.ys[0], ln.xs[npts - 1], ln.ys[npts - 1]) * 5;
            long myt = curt % (tt + tmarg);
            if (myt < tt) {
                final int iind = (int)(myt * npts / tt);
                final int xx0 = ln.xs[0];
                final int yy0 = ln.ys[0];
                final int tx = -ln.xs[iind];
                final int ty = -ln.ys[iind];
                this.ai.translate((float)(tx + super.mx), (float)(ty + super.my));
            }
            else {
                myt -= tt;
                final int xx2 = ln.xs[0];
                final int yy2 = ln.ys[0];
                final int xx3 = ln.xs[npts - 1];
                final int yy3 = ln.ys[npts - 1];
                final float ff = 1.0f - myt / (float)tmarg;
                this.ai.translate((float)((int)(xx2 - ff * (xx3 - xx2)) + super.mx), (float)((int)(yy2 - ff * (yy3 - yy2)) + super.my));
            }
            ln.draw(g, this.ai);
            this.ai.pop();
        }
        gv.drawImage(super.im, 0, 0, this);
        super.lastmb = super.mbutton;
    }
}
