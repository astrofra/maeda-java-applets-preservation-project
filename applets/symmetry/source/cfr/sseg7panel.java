/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Vector;

public class sseg7panel
extends ggg99panel {
    Vector nv = new Vector();
    Image dirim;
    int dirw;
    int dirh;
    Applet app;
    Ctm ai = new Ctm();
    int scrollx = 0;
    int scrolly = 0;
    int marg3 = -300;

    public void readincached(Graphics g) {
        linepak l;
        int i;
        int n;
        DataInputStream ds;
        FileInputStream fs;
        int readc = 0;
        int x = 0;
        int y = 0;
        g.setColor(Color.gray);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.white);
        try {
            fs = new FileInputStream("dump.bin");
            ds = new DataInputStream(fs);
            n = ds.readInt();
            System.out.println(String.valueOf(n) + " >>>>>>>>>> FOUND");
            i = 0;
            while (i < n) {
                l = new linepak();
                l.readdata(ds);
                if (i % 250 == 0) {
                    g.drawString("READ " + i, x, y += 2);
                }
                this.nv.addElement(l);
                ++i;
            }
            fs.close();
            readc = i;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        y = 0;
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, this.cbw, this.cbh);
        System.out.println("sourcing new rots");
        try {
            fs = new FileInputStream("rots.bin");
            ds = new DataInputStream(fs);
            n = ds.readInt();
            if (n > readc) {
                n = readc;
            }
            g.setColor(Color.black);
            g.fillRect(0, 0, this.cbw, this.cbh);
            g.setColor(Color.white);
            i = 0;
            while (i < n) {
                l = (linepak)this.nv.elementAt(i);
                l.rot = ds.readInt();
                if (i % 250 == 0) {
                    g.drawString("READ ROT" + i, x, y += 2);
                }
                ++i;
            }
            fs.close();
            this.repaint();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public sseg7panel(Applet _app) {
        this.app = _app;
    }

    public void doinits(Graphics g) {
        this.readincached(g);
        g.setColor(Color.black);
        g.fillRect(0, 0, this.cbw, this.cbh);
        this.dirim = this.app.getImage(this.app.getDocumentBase(), "seg7b.JPG");
        g.setColor(Color.pink);
    }

    int dist(int x0, int y0, int x1, int y1) {
        int dx = x0 - x1;
        int dy = y0 - y1;
        return (int)Math.sqrt(dx * dx + dy * dy);
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        int ss = 0;
        int marg2 = 100;
        long curt = System.currentTimeMillis();
        this.dirw = this.dirim.getWidth(this);
        this.dirh = this.dirim.getHeight(this);
        if (this.mx > this.cbw - marg2) {
            ss = this.mx - (this.cbw - marg2);
            this.scrollx += ss / 2;
        }
        if (this.mx < marg2) {
            ss = marg2 - this.mx;
            this.scrollx -= ss / 2;
        }
        if (this.scrollx < this.marg3) {
            this.scrollx = this.marg3;
        }
        if (this.scrollx + this.cbw + this.marg3 > this.dirw) {
            this.scrollx = this.dirw - this.cbw - this.marg3;
        }
        this.scrolly = (this.cbh - this.dirh) / 2;
        g.setColor(Color.white);
        g.fillRect(0, 0, this.cbw, this.cbh);
        int ind = 0;
        g.drawImage(this.dirim, -this.scrollx, this.scrolly, this);
        if (this.dirw > 0) {
            float d = (float)this.dirw / 226.0f;
            float d2 = (float)this.dirh / 20.0f;
            int c = (int)((float)(this.mx + this.scrollx) / d);
            int r = (int)((float)(this.my - this.scrolly) / d2);
            int lastc = this.nv.size() - 1 - 4294;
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
            if ((ind = c + r * 226) >= this.nv.size()) {
                ind = this.nv.size() - 1;
                r = 19;
                c = lastc;
            }
            g.setColor(Color.gray);
            int x0 = (int)((float)c * d + 0.5f);
            int y0 = (int)((float)r * d + 0.5f);
            int x1 = (int)((float)(c + 1) * d + 0.5f);
            int y1 = (int)((float)(r + 1) * d + 0.5f);
            g.drawRect(x0 - this.scrollx, y0 + this.scrolly, x1 - x0, y1 - y0);
            linepak ln = (linepak)this.nv.elementAt(ind);
            if (ind % 2 == 1) {
                g.setColor(Color.red);
            } else {
                g.setColor(Color.blue);
            }
            this.ai.push();
            int npts = ln.npts;
            long tt = 50 * npts;
            long tmarg = this.dist(ln.xs[0], ln.ys[0], ln.xs[npts - 1], ln.ys[npts - 1]) * 5;
            long myt = curt % (tt + tmarg);
            if (myt < tt) {
                int iind = (int)(myt * (long)npts / tt);
                int xx0 = ln.xs[0];
                int yy0 = ln.ys[0];
                int tx = -ln.xs[iind];
                int ty = -ln.ys[iind];
                this.ai.translate(tx + this.mx, ty + this.my);
            } else {
                int xx0 = ln.xs[0];
                int yy0 = ln.ys[0];
                int xx1 = ln.xs[npts - 1];
                int yy1 = ln.ys[npts - 1];
                float ff = 1.0f - (float)(myt -= tt) / (float)tmarg;
                this.ai.translate((int)((float)xx0 - ff * (float)(xx1 - xx0)) + this.mx, (int)((float)yy0 - ff * (float)(yy1 - yy0)) + this.my);
            }
            ln.draw(g, this.ai);
            this.ai.pop();
        }
        gv.drawImage(this.im, 0, 0, this);
        this.lastmb = this.mbutton;
    }
}

