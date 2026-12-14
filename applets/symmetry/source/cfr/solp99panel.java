/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;

public class solp99panel
extends ggg99panel {
    Vector nv = new Vector();
    Image oim;
    Image oimb;
    Applet app;
    Hashtable ht;
    int sqdim = 80;
    Ctm ai = new Ctm();
    Vector rv;
    int[] ows;
    int scrollx = 0;
    int scrolly = 0;
    boolean builtp = false;
    int grid = (int)solp99panel.mm2pt(200.0f);

    public void readincached(Graphics g) {
        linepak l;
        int i;
        int n;
        DataInputStream ds;
        FileInputStream fs;
        int y = 0;
        int x = 0;
        g.setColor(Color.pink);
        g.fillRect(0, 0, this.cbw, this.cbh);
        g.setColor(Color.black);
        String f = "olp99/segall.JPG";
        this.oim = this.app.getImage(this.app.getDocumentBase(), f);
        System.out.println("getimage: " + f);
        f = "olp99/segallblur.JPG";
        this.oimb = this.app.getImage(this.app.getDocumentBase(), f);
        System.out.println("getimage: " + f);
        int readc = 0;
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
                    g.drawString("READ" + i, x, y += 2);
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
        System.out.println("sourcing new rots");
        try {
            fs = new FileInputStream("rots.bin");
            ds = new DataInputStream(fs);
            n = ds.readInt();
            System.out.println("targ: " + n + " vs " + readc);
            if (n > readc) {
                n = readc;
            }
            i = 0;
            while (i < n) {
                l = (linepak)this.nv.elementAt(i);
                l.rot = ds.readInt();
                if (i % 250 == 0) {
                    g.drawString("ROT" + i, x, y += 2);
                }
                ++i;
            }
            fs.close();
            this.repaint();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        this.ht = new Hashtable();
        try {
            FileInputStream fi = new FileInputStream("tags.txt");
            ds = new DataInputStream(fi);
            int i2 = 0;
            while (i2 < this.nv.size()) {
                Integer oo;
                String s = ds.readLine();
                s = s.trim();
                StringTokenizer s1 = new StringTokenizer(s, ":");
                int ind = Integer.parseInt(s1.nextToken());
                String ns = s1.nextToken();
                ns = ns.trim();
                StringTokenizer s2 = new StringTokenizer(ns, "/");
                String in = s2.nextToken();
                StringTokenizer s3 = new StringTokenizer(in, "-");
                String v0 = s3.nextToken();
                String v1 = s3.nextToken();
                int r0 = v0.charAt(0) - 65;
                int r1 = v1.charAt(0) - 65;
                int c1 = 0;
                int c0 = 0;
                c0 = Integer.parseInt(v0.substring(1));
                c1 = Integer.parseInt(v1.substring(1));
                --c1;
                ind = i2;
                String id = String.valueOf(r0) + "," + --c0;
                Vector<Integer> vv = (Vector<Integer>)this.ht.get(id);
                if (vv == null) {
                    vv = new Vector<Integer>();
                }
                int j = 0;
                boolean foundp = false;
                while (j < vv.size()) {
                    oo = (Integer)vv.elementAt(j);
                    if (oo == ind) {
                        foundp = true;
                        break;
                    }
                    ++j;
                }
                if (!foundp) {
                    vv.addElement(new Integer(ind));
                }
                this.ht.put(id, vv);
                id = String.valueOf(r1) + "," + c1;
                vv = (Vector<Integer>)this.ht.get(id);
                if (vv == null) {
                    vv = new Vector<Integer>();
                }
                j = 0;
                foundp = false;
                while (j < vv.size()) {
                    oo = (Integer)vv.elementAt(j);
                    if (oo == ind) {
                        foundp = true;
                        break;
                    }
                    ++j;
                }
                if (!foundp) {
                    vv.addElement(new Integer(ind));
                }
                this.ht.put(id, vv);
                if (i2 % 250 == 0) {
                    g.drawString("TAG" + i2, x, y += 2);
                }
                ++i2;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void doinits(Graphics g) {
        this.readincached(g);
    }

    public solp99panel(Applet _app) {
        this.app = _app;
    }

    static float mm2pt(float p) {
        return p * 72.0f / 25.4f;
    }

    static int pt2mm(int p) {
        return (int)((double)p * 25.4 / 72.0 + 0.5);
    }

    public synchronized void redraw(Graphics gv) {
        int i;
        Graphics g = this.offg;
        float originsc = 0.1f;
        float framex = solp99panel.mm2pt(100.0f);
        float framey = solp99panel.mm2pt(130.0f);
        int oh = 64;
        int ow = 3504;
        int marg2 = 100;
        int ss = 0;
        if (this.mx > this.cbw - marg2) {
            ss = this.mx - (this.cbw - marg2);
            this.scrollx += ss / 2;
        }
        if (this.mx < marg2) {
            ss = marg2 - this.mx;
            this.scrollx -= ss / 2;
        }
        if (this.scrollx < 0) {
            this.scrollx = 0;
        }
        if (this.scrollx + this.cbw > ow) {
            this.scrollx = ow - this.cbw;
        }
        this.scrolly = (this.cbh - oh) / 2;
        g.setColor(Color.white);
        g.fillRect(0, 0, this.cbw, this.cbh);
        int oy = 0;
        int ox = 0;
        if (this.rv == null) {
            this.rv = new Vector();
            i = 0;
            while (i < this.nv.size()) {
                this.rv.addElement(new Rectangle());
                ++i;
            }
        }
        g.drawImage(this.mbutton ? this.oimb : this.oim, -this.scrollx, this.scrolly, this);
        i = 0;
        while (i < this.nv.size()) {
            linepak l = (linepak)this.nv.elementAt(i);
            l.selp = false;
            ++i;
        }
        int col = 0;
        int row = 0;
        int selcnt = 0;
        if (ow > 0) {
            float d = (float)ow / 330.0f;
            float d2 = (float)oh / 6.0f;
            int c = (int)((float)(this.mx + this.scrollx) / d);
            int r = (int)((float)(this.my - this.scrolly) / d2);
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
            Vector vv = (Vector)this.ht.get(String.valueOf(r) + "," + c);
            g.setColor(Color.gray);
            if (vv != null) {
                String sm = "";
                i = 0;
                while (i < vv.size()) {
                    linepak l = (linepak)this.nv.elementAt((Integer)vv.elementAt(i));
                    l.selp = true;
                    ++selcnt;
                    ++i;
                }
            }
            int x0 = (int)((float)c * d + 0.5f);
            int y0 = (int)((float)r * d + 0.5f);
            int x1 = (int)((float)(c + 1) * d + 0.5f);
            int y1 = (int)((float)(r + 1) * d + 0.5f);
            g.drawRect(x0 - this.scrollx, y0 + this.scrolly, x1 - x0, y1 - y0);
        }
        originsc = 0.5f;
        if (!this.builtp && this.mbutton) {
            i = 0;
            while (i < this.nv.size()) {
                linepak l = (linepak)this.nv.elementAt(i);
                Rectangle r = (Rectangle)this.rv.elementAt(i);
                g.setColor(Color.black);
                this.ai.push();
                this.ai.translate(ox, oy);
                this.ai.scale(originsc, originsc);
                if (i == 0) {
                    this.ai.translate(framex, framey);
                }
                this.ai.rotate(l.rot);
                r.reshape(ox, oy, 0, 0);
                if (i % 2 == 1) {
                    g.setColor(Color.red);
                } else {
                    g.setColor(Color.blue);
                }
                Point e = l.getend(this.ai);
                if (i % 200 == 0) {
                    System.out.println("render: " + i);
                }
                this.ai.pop();
                ox = e.x;
                oy = e.y;
                this.builtp = true;
                ++i;
            }
        }
        if (selcnt > 0) {
            long ddt = 500 * selcnt;
            long curt = System.currentTimeMillis();
            int ii = (int)(curt % ddt * (long)selcnt / ddt);
            this.ai.push();
            int nn = 0;
            if (this.mbutton) {
                i = 0;
                while (i < this.nv.size()) {
                    linepak l = (linepak)this.nv.elementAt(i);
                    Rectangle r = (Rectangle)this.rv.elementAt(i);
                    this.ai.push();
                    this.ai.translate((float)r.x - (float)this.grid * originsc * (float)col + 190.0f, (float)r.y - (float)this.grid * originsc * (float)row + 100.0f);
                    this.ai.scale(originsc, originsc);
                    if (i == 0) {
                        this.ai.translate(framex, framey);
                    }
                    this.ai.rotate(l.rot);
                    if (l.selp) {
                        if (nn != ii) {
                            g.setColor(Color.gray);
                            l.draw(g, this.ai);
                        } else {
                            if (i % 2 == 1) {
                                g.setColor(Color.red);
                            } else {
                                g.setColor(Color.blue);
                            }
                            l.draw(g, this.ai);
                            g.setColor(Color.white);
                            g.drawString(l.name, this.ai.x(0.0f, 0.0f) + 1, this.ai.y(0.0f, 0.0f) + 1);
                            g.setColor(Color.black);
                            g.drawString(l.name, this.ai.x(0.0f, 0.0f), this.ai.y(0.0f, 0.0f));
                        }
                        ++nn;
                    }
                    this.ai.pop();
                    ++i;
                }
            }
            this.ai.pop();
        }
        gv.drawImage(this.im, 0, 0, this);
        this.lastmb = this.mbutton;
    }
}

