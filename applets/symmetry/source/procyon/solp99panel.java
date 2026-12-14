import java.awt.Point;
import java.awt.image.ImageObserver;
import java.awt.Rectangle;
import java.util.StringTokenizer;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Hashtable;
import java.applet.Applet;
import java.awt.Image;
import java.util.Vector;

// 
// Decompiled by Procyon v0.6.0
// 

public class solp99panel extends ggg99panel
{
    Vector nv;
    Image oim;
    Image oimb;
    Applet app;
    Hashtable ht;
    int sqdim;
    Ctm ai;
    Vector rv;
    int[] ows;
    int scrollx;
    int scrolly;
    boolean builtp;
    int grid;
    
    public void readincached(final Graphics g) {
        final int x;
        int y = x = 0;
        g.setColor(Color.pink);
        g.fillRect(0, 0, super.cbw, super.cbh);
        g.setColor(Color.black);
        String f = "olp99/segall.JPG";
        this.oim = this.app.getImage(this.app.getDocumentBase(), f);
        System.out.println("getimage: " + f);
        f = "olp99/segallblur.JPG";
        this.oimb = this.app.getImage(this.app.getDocumentBase(), f);
        System.out.println("getimage: " + f);
        int readc = 0;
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
                    final String string = "READ" + i;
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
        System.out.println("sourcing new rots");
        try {
            final FileInputStream in2 = new FileInputStream("rots.bin");
            final DataInputStream ds = new DataInputStream(in2);
            int n = ds.readInt();
            System.out.println("targ: " + n + " vs " + readc);
            if (n > readc) {
                n = readc;
            }
            for (int i = 0; i < n; ++i) {
                final linepak l = this.nv.elementAt(i);
                l.rot = ds.readInt();
                if (i % 250 == 0) {
                    final String string2 = "ROT" + i;
                    final int n3 = x;
                    y += 2;
                    g.drawString(string2, n3, y);
                }
            }
            in2.close();
            this.repaint();
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
        this.ht = new Hashtable();
        try {
            final DataInputStream ds = new DataInputStream(new FileInputStream("tags.txt"));
            for (int j = 0; j < this.nv.size(); ++j) {
                String s = ds.readLine();
                s = s.trim();
                final StringTokenizer s2 = new StringTokenizer(s, ":");
                int ind = Integer.parseInt(s2.nextToken());
                String ns = s2.nextToken();
                ns = ns.trim();
                final StringTokenizer s3 = new StringTokenizer(ns, "/");
                final String in = s3.nextToken();
                final StringTokenizer s4 = new StringTokenizer(in, "-");
                final String v0 = s4.nextToken();
                final String v2 = s4.nextToken();
                final int r0 = v0.charAt(0) - 'A';
                final int r2 = v2.charAt(0) - 'A';
                int c2;
                int c1 = c2 = 0;
                c2 = Integer.parseInt(v0.substring(1));
                c1 = Integer.parseInt(v2.substring(1));
                --c2;
                --c1;
                ind = j;
                String id = String.valueOf(r0) + "," + c2;
                Vector vv = this.ht.get(id);
                if (vv == null) {
                    vv = new Vector();
                }
                int k = 0;
                boolean foundp = false;
                while (k < vv.size()) {
                    final Integer oo = vv.elementAt(k);
                    if (oo == ind) {
                        foundp = true;
                        break;
                    }
                    ++k;
                }
                if (!foundp) {
                    vv.addElement(new Integer(ind));
                }
                this.ht.put(id, vv);
                id = String.valueOf(r2) + "," + c1;
                vv = this.ht.get(id);
                if (vv == null) {
                    vv = new Vector();
                }
                k = 0;
                foundp = false;
                while (k < vv.size()) {
                    final Integer oo = vv.elementAt(k);
                    if (oo == ind) {
                        foundp = true;
                        break;
                    }
                    ++k;
                }
                if (!foundp) {
                    vv.addElement(new Integer(ind));
                }
                this.ht.put(id, vv);
                if (j % 250 == 0) {
                    final String string3 = "TAG" + j;
                    final int n4 = x;
                    y += 2;
                    g.drawString(string3, n4, y);
                }
            }
        }
        catch (final Exception e) {
            e.printStackTrace();
        }
    }
    
    public void doinits(final Graphics g) {
        this.readincached(g);
    }
    
    public solp99panel(final Applet _app) {
        this.nv = new Vector();
        this.sqdim = 80;
        this.ai = new Ctm();
        this.scrollx = 0;
        this.scrolly = 0;
        this.builtp = false;
        this.grid = (int)mm2pt(200.0f);
        this.app = _app;
    }
    
    static float mm2pt(final float p) {
        return p * 72.0f / 25.4f;
    }
    
    static int pt2mm(final int p) {
        return (int)(p * 25.4 / 72.0 + 0.5);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        float originsc = 0.1f;
        final float framex = mm2pt(100.0f);
        final float framey = mm2pt(130.0f);
        final int oh = 64;
        final int ow = 3504;
        final int marg2 = 100;
        int ss = 0;
        if (super.mx > super.cbw - marg2) {
            ss = super.mx - (super.cbw - marg2);
            this.scrollx += ss / 2;
        }
        if (super.mx < marg2) {
            ss = marg2 - super.mx;
            this.scrollx -= ss / 2;
        }
        if (this.scrollx < 0) {
            this.scrollx = 0;
        }
        if (this.scrollx + super.cbw > ow) {
            this.scrollx = ow - super.cbw;
        }
        this.scrolly = (super.cbh - oh) / 2;
        g.setColor(Color.white);
        g.fillRect(0, 0, super.cbw, super.cbh);
        int ox;
        int oy = ox = 0;
        if (this.rv == null) {
            this.rv = new Vector();
            for (int i = 0; i < this.nv.size(); ++i) {
                this.rv.addElement(new Rectangle());
            }
        }
        g.drawImage(super.mbutton ? this.oimb : this.oim, -this.scrollx, this.scrolly, this);
        for (int i = 0; i < this.nv.size(); ++i) {
            final linepak l = this.nv.elementAt(i);
            l.selp = false;
        }
        int col = 0;
        int row = 0;
        int selcnt = 0;
        if (ow > 0) {
            final float d = ow / 330.0f;
            final float d2 = oh / 6.0f;
            int c = (int)((super.mx + this.scrollx) / d);
            int r = (int)((super.my - this.scrolly) / d2);
            if (c < 0) {
                c = 0;
            }
            if (c > 329) {
                c = 329;
            }
            if (r < 0) {
                r = 0;
            }
            if (r > 5) {
                r = 5;
            }
            col = c;
            row = r;
            final Vector vv = this.ht.get(String.valueOf(r) + "," + c);
            g.setColor(Color.gray);
            if (vv != null) {
                final String sm = "";
                for (int i = 0; i < vv.size(); ++i) {
                    final linepak j = this.nv.elementAt(vv.elementAt(i));
                    j.selp = true;
                    ++selcnt;
                }
            }
            final int x0 = (int)(c * d + 0.5f);
            final int y0 = (int)(r * d + 0.5f);
            final int x2 = (int)((c + 1) * d + 0.5f);
            final int y2 = (int)((r + 1) * d + 0.5f);
            g.drawRect(x0 - this.scrollx, y0 + this.scrolly, x2 - x0, y2 - y0);
        }
        originsc = 0.5f;
        if (!this.builtp && super.mbutton) {
            for (int i = 0; i < this.nv.size(); ++i) {
                final linepak k = this.nv.elementAt(i);
                final Rectangle r2 = this.rv.elementAt(i);
                g.setColor(Color.black);
                this.ai.push();
                this.ai.translate((float)ox, (float)oy);
                this.ai.scale(originsc, originsc);
                if (i == 0) {
                    this.ai.translate(framex, framey);
                }
                this.ai.rotate((float)k.rot);
                r2.reshape(ox, oy, 0, 0);
                if (i % 2 == 1) {
                    g.setColor(Color.red);
                }
                else {
                    g.setColor(Color.blue);
                }
                final Point e = k.getend(this.ai);
                if (i % 200 == 0) {
                    System.out.println("render: " + i);
                }
                this.ai.pop();
                ox = e.x;
                oy = e.y;
                this.builtp = true;
            }
        }
        if (selcnt > 0) {
            final long ddt = 500 * selcnt;
            final long curt = System.currentTimeMillis();
            final int ii = (int)(curt % ddt * selcnt / ddt);
            this.ai.push();
            int nn = 0;
            if (super.mbutton) {
                for (int i = 0; i < this.nv.size(); ++i) {
                    final linepak j = this.nv.elementAt(i);
                    final Rectangle r3 = this.rv.elementAt(i);
                    this.ai.push();
                    this.ai.translate(r3.x - this.grid * originsc * col + 190.0f, r3.y - this.grid * originsc * row + 100.0f);
                    this.ai.scale(originsc, originsc);
                    if (i == 0) {
                        this.ai.translate(framex, framey);
                    }
                    this.ai.rotate((float)j.rot);
                    if (j.selp) {
                        if (nn != ii) {
                            g.setColor(Color.gray);
                            j.draw(g, this.ai);
                        }
                        else {
                            if (i % 2 == 1) {
                                g.setColor(Color.red);
                            }
                            else {
                                g.setColor(Color.blue);
                            }
                            j.draw(g, this.ai);
                            g.setColor(Color.white);
                            g.drawString(j.name, this.ai.x(0.0f, 0.0f) + 1, this.ai.y(0.0f, 0.0f) + 1);
                            g.setColor(Color.black);
                            g.drawString(j.name, this.ai.x(0.0f, 0.0f), this.ai.y(0.0f, 0.0f));
                        }
                        ++nn;
                    }
                    this.ai.pop();
                }
            }
            this.ai.pop();
        }
        gv.drawImage(super.im, 0, 0, this);
        super.lastmb = super.mbutton;
    }
}
