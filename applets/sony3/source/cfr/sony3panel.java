/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.MemoryImageSource;
import java.util.Random;

class sony3panel
extends IdlePanel4 {
    Ctm ai = new Ctm();
    Image sonyim;
    Image sonyim20;
    int sonyimw = 200;
    int sonyimh = 40;
    Color flashc;
    int[][] sony36by10 = new int[][]{{36, 10}, {-36, 0, -999}, {-36, 0, -999}, {36, 0, 0, 0, 32, 74, 74, 34, 11, 7, 0, 0, 8, 60, 80, 59, 7, 0, 3, 20, 13, 2, 0, 5, 19, 14, 16, 13, 17, 12, 12, 1, 13, 13, 21, 3, 0, -999}, {36, 0, 3, 122, 203, 145, 143, 169, 213, 61, 0, 71, 207, 185, 151, 193, 208, 57, 14, 162, 229, 192, 33, 20, 173, 216, 116, 88, 201, 232, 157, 0, 138, 231, 155, 17, 0, -999}, {34, 0, 16, 255, 192, 79, 56, 44, 136, 43, 31, 248, 182, 6, 0, 12, 196, 232, 13, 37, 239, 251, 221, 43, 53, 208, 12, 3, 54, 237, 211, 41, 189, 150, 8, -2, 0, -999}, {5, 0, 3, 121, 227, 252, -2, 255, 5, 186, 33, 80, 255, 91, -3, 0, 11, 96, 255, 60, 28, 202, 71, 229, 231, 121, 201, 8, -2, 0, 4, 62, 240, 238, 162, -4, 0, -999}, {12, 0, 5, 127, 50, 36, 69, 116, 255, 141, 40, 255, 151, -3, 0, 11, 161, 250, 23, 25, 212, 0, 40, 215, 255, 212, 7, -3, 0, 3, 135, 255, 6, -4, 0, -999}, {26, 0, 4, 205, 194, 116, 95, 124, 225, 77, 0, 118, 231, 148, 109, 159, 233, 103, 6, 137, 229, 112, 0, 28, 197, 212, 7, -2, 0, 5, 51, 186, 248, 116, 6, -3, 0, -999}, {8, 0, 2, 47, 37, 100, 123, 104, 25, -3, 0, 15, 35, 118, 135, 113, 31, 0, 5, 55, 48, 53, 2, 0, 9, 37, 2, -2, 0, 5, 26, 53, 44, 54, 3, -3, 0, -999}, {-36, 0, -999}};
    boolean initp = false;
    int state;
    int tagx;
    int tagy;
    int tagw;
    int tagh;
    int taghomex;
    int taghomey;
    Image backim;
    Rectangle tagr;
    int bx;
    int by;
    int br;
    long curt;
    int lastbr;
    Random ran = new Random();
    Font f = new Font("Helvetica", 0, 24);
    Font f2 = new Font("Helvetica", 0, 12);
    final int dim = 4;
    Color sonyred = this.blend(Color.black, Color.red, 0.5f);
    Color sonyred2 = this.blend(Color.black, Color.red, 0.25f);
    Color sonyred3 = this.blend(Color.white, this.blend(Color.black, Color.red, 0.25f), 0.25f);
    Color sonyred4 = this.blend(this.sonyred3, Color.white, 0.75f);
    Color sonyred5 = this.blend(this.sonyred3, Color.black, 0.75f);
    Color[] hcols = new Color[]{Color.red, Color.green, Color.blue, Color.yellow, Color.cyan, Color.magenta, Color.pink, Color.orange};
    int hc;
    String sony = "Sony";
    String on = "on";
    String line = "line";
    String thanks = "THANKS FOR 3 YEARS";
    final int dm = 284;
    int[][] pr = new int[][]{{0, 1488, 2560, 1, 1488, 0, 1, 284, 0, 1, 284, 2560, 1, 1488, 2560, 10}, {-1}};
    int[][] p0 = new int[][]{{0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10}, {0, 394, 1772, 1, 394, 788, 1, 591, 788, 1, 591, 1772, 1, 394, 1772, 10}, {0, 1182, 1969, 1, 1182, 1772, 1, 591, 1772, 1, 591, 1969, 1, 1182, 1969, 10}, {0, 1378, 788, 1, 1378, 1772, 1, 1182, 1772, 1, 1182, 788, 1, 1378, 788, 10}, {-1}};
    int[][] p1 = new int[][]{{0, 1182, 1378, 1, 1182, 1772, 1, 985, 1772, 1, 985, 591, 1, 394, 591, 1, 394, 788, 1, 788, 788, 1, 788, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 1, 1378, 1378, 1, 1182, 1378, 10}, {-1}};
    int[][] p2 = new int[][]{{0, 1378, 1969, 1, 1378, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 10}, {0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10}, {0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10}, {0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10}, {0, 788, 1575, 1, 788, 1772, 1, 591, 1772, 1, 591, 1575, 1, 788, 1575, 10}, {0, 985, 1378, 1, 985, 1575, 1, 788, 1575, 1, 788, 1378, 1, 985, 1378, 10}, {0, 1182, 1182, 1, 1182, 1378, 1, 985, 1378, 1, 985, 1182, 1, 1182, 1182, 10}, {-1}};
    int[][] p3 = new int[][]{{0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10}, {0, 1182, 591, 1, 1182, 788, 1, 591, 788, 1, 591, 591, 1, 1182, 591, 10}, {0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10}, {0, 1378, 1772, 1, 1378, 1378, 1, 1182, 1378, 1, 1182, 1772, 1, 1378, 1772, 10}, {0, 591, 1969, 1, 591, 1772, 1, 1182, 1772, 1, 1182, 1969, 1, 591, 1969, 10}, {0, 394, 1575, 1, 394, 1772, 1, 591, 1772, 1, 591, 1575, 1, 394, 1575, 10}, {0, 788, 1182, 1, 788, 1378, 1, 1182, 1378, 1, 1182, 1182, 1, 788, 1182, 10}, {-1}};
    float tagsc = 0.02f;
    int ux;
    int uy;
    int ax;
    int ay;
    int ar;
    float at;
    int arbegin;
    int dragoff;
    int px;
    int py;
    float arstretch = 1.0f;
    Color[] gray10;
    Graphics bg;
    boolean dragp = false;
    int dragx;
    int dragy;
    long dragstartt;
    int dragstrx;
    int dragstry;
    final int fdg = 4;
    boolean nextsh = false;
    long sht;
    long birtht = -1L;
    boolean homep = true;
    boolean returnhomep = false;
    int jmimw = 52;
    int jmimh = 10;
    char[] jmarr = new char[]{'\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000'};
    Image jmim;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    char[] ffchars = new char[]{'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\u0000', '\u0000', '\u000e', 's', '\u00bc', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '\u00bc', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '\u00a8', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\u0000', '\t', '\u00f2', '\u0007', '\u00b1', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '\u00a2', '\u0000', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '\u00a3', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '\u00bc', '\u0000', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '\u00ab', 'j', '$', '\u001c', '/', '\u00b8', 'N', 'q', '\u001c', '\u00e0', '\u0000', '\u0000', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '\u00a2', 'G', 'G', '\u00f1', '\u008b', '\u00a0', '\u00f8', '\u00b8', '\u008e', '$', 'b', 'O', '\u0080'};
    final int ww = 215;
    final int hh = 7;

    public Image decodejmrle1(int[][] arr) {
        int w = arr[0][0];
        int h = arr[0][1];
        int[] buf = new int[w * h];
        int i = 0;
        while (i < w * h) {
            buf[i] = Color.blue.getRGB();
            ++i;
        }
        int j = 0;
        while (j < h) {
            int k = 0;
            int[] a = arr[j + 1];
            int n = a[k];
            int x = 0;
            while (a[k] != -999) {
                int val;
                long b;
                n = a[k];
                if (n < 0) {
                    b = a[k + 1];
                    val = (int)(0xFFFFFFFFFF000000L | b | b << 8 | b << 16);
                    n = -n;
                    ++k;
                    i = 0;
                    while (i < n) {
                        buf[x + j * w] = val;
                        ++x;
                        ++i;
                    }
                    ++k;
                    continue;
                }
                ++k;
                i = 0;
                while (i < n) {
                    b = a[k];
                    buf[x + j * w] = val = (int)(0xFFFFFFFFFF000000L | b | b << 8 | b << 16);
                    ++k;
                    ++x;
                    ++i;
                }
            }
            ++j;
        }
        this.sp("Manufactured image: " + w + " by " + h);
        return this.createImage(new MemoryImageSource(w, h, buf, 0, w));
    }

    public void drawsony(Graphics g, float extsc) {
        float sc = 0.1875f;
        sc *= extsc;
        g.drawImage(this.sonyim, (this.cbw - this.sonyimw) / 2, (this.cbh - this.sonyimh) / 2, this);
    }

    public void rendervec(Graphics g, int[] p) {
        int j = 0;
        boolean done = false;
        while (!done) {
            int cmd = p[j++];
            switch (cmd) {
                case 0: {
                    this.ai.moveto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 1: {
                    this.ai.lineto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 2: {
                    this.ai.curveto(p[j], p[j + 1], p[j + 2], p[j + 3], p[j + 4], p[j + 5]);
                    j += 6;
                    break;
                }
                case 3: {
                    g.setColor(new Color(p[j], p[j], p[j]));
                    done = true;
                    break;
                }
                case 8: {
                    this.ai.fill(g);
                    break;
                }
                case 9: {
                    this.ai.stroke(g);
                    break;
                }
                case 10: {
                    this.ai.fill(g);
                    done = true;
                    break;
                }
                case 11: {
                    this.ai.stroke(g);
                    done = true;
                    break;
                }
            }
        }
    }

    public sony3panel(Applet a) {
        super(a);
    }

    public void circ(Graphics g, int x, int y, int r) {
        g.fillArc(x - r, y - r, 2 * r, 2 * r, 0, 90);
    }

    public void readyrot(double ang) {
        Math.sin(ang);
        Math.cos(ang);
    }

    public void drawball(Graphics g) {
        g.setFont(this.f);
        switch (this.state) {
            case 0: {
                g.setColor(Color.black);
                return;
            }
            case 1: {
                Color bk = Color.black;
                int brc = this.br;
                long dt = this.curt - this.sht;
                this.calcval1(dt, 750L, 2);
                if (dt > 750L) {
                    brc = this.br + (int)((1.0f - this.arstretch) * 32.0f);
                }
                float v2 = 1.0f - (float)this.calcval1(dt, 750L, 4);
                if (dt < 750L) {
                    g.setColor(this.blend(bk, this.sonyred2, v2));
                } else {
                    g.setColor(this.blend(this.sonyred2, Color.black, 1.0f + (1.0f - this.arstretch)));
                }
                g.fillOval(this.bx - brc, this.by - brc, brc << 1, brc << 1);
                this.lastbr = brc;
                return;
            }
            case 2: {
                long dt = this.curt - this.sht;
                int br2 = dt < 300L ? this.lastbr + (int)((double)(this.br - this.lastbr) * this.calcval1(dt, 300L, 2) + 0.5) : this.br;
                int cx = this.bx - br2;
                int cy = this.by - br2;
                int cr = br2 << 1;
                g.setColor(Color.red);
                int i = 0;
                while (i < 5) {
                    g.setColor(this.blend(this.sonyred, Color.red, 1.0f - (float)i / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                    ++i;
                }
                i = 5;
                while (i < 10) {
                    g.setColor(this.blend(Color.red, Color.white, 1.0f - (float)(i - 5) / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                    ++i;
                }
                int dx = this.bx - g.getFontMetrics().stringWidth(this.on) / 2;
                g.setColor(this.blend(this.sonyred, Color.white, 0.75f));
                g.drawString(this.on, dx + 2, this.by + 6 + 2);
                g.setColor(Color.white);
                g.drawString(this.on, dx, this.by + 6 + (int)((this.arstretch - 1.0f) * 3.0f * 6.0f));
                g.setColor(this.blend(Color.white, Color.black, 1.0f - (this.arstretch - 1.0f) * 3.0f));
                float vl = (float)this.calcval1(dt, 500L, 4);
                dx = dt < 500L ? (int)((float)(this.cbw / 2) * (1.0f - vl)) : 0;
                g.drawString(this.sony, this.bx - this.br - g.getFontMetrics().stringWidth(this.sony) - dx, this.by + 6);
                g.drawString(this.line, this.bx + this.br + dx, this.by + 6);
                return;
            }
            case 3: {
                int cr;
                int cy;
                int cx;
                int br2;
                int i;
                float v2;
                long dt = this.curt - this.sht;
                long in = 300L;
                long wtdt = dt - in / 2L * 14L;
                float v1 = (float)this.calcval1(wtdt, in * 2L, 3);
                int diff = this.cbh * 2 / 3;
                float v8 = v1;
                int br3 = this.br;
                g.setColor(Color.lightGray);
                long tv = wtdt - in * 5L - in * 5L;
                if (tv > in) {
                    if ((tv - in + 700L) % 1000L > 700L) {
                        g.setColor(Color.lightGray);
                        this.flashc = Color.lightGray;
                    } else {
                        this.flashc = Color.green;
                        g.setColor(this.flashc);
                    }
                    this.zdrawsV2(g, this.thanks, this.cbx + 6, 20, 2);
                } else {
                    int dy = (int)(5.0 * this.calcval2(tv, in, 3));
                    this.zdrawsV2(g, this.thanks, this.cbx + 6, 20 - (int)(320.0 * (1.0 - this.calcval1(wtdt - in * 5L, in * 5L, 5))) - dy, 2);
                }
                if (v1 > 0.0f) {
                    int off = (int)(26.0f * v1 + 0.5f);
                    br3 = this.br + (int)((float)(this.br * 3) * v1 + 0.5f);
                    int br31 = br3 << 1;
                    int deg1 = (int)(70.0f * v1 + 0.5f);
                    int br3v1 = (int)((float)br3 * v1 + 0.5f);
                    g.setColor(this.blend(this.sonyred, Color.lightGray, 1.0f - v1));
                    g.fillArc(this.bx - br3 - br3v1, this.by - br3 - br3v1 - off, br31, br31, 90 - deg1, 180);
                    g.fillArc(this.bx - br3 + br3v1, this.by - br3 - br3v1 - off, br31, br31, 270 + deg1, 180);
                } else {
                    g.setColor(this.sonyred);
                    v2 = 0.0f;
                    i = 0;
                    br2 = (int)((float)(this.br * 2 / 3) + (1.0f - v2) * (float)this.br / 3.0f);
                    cx = this.bx - br2;
                    cy = this.by - br2;
                    cr = br2 << 1;
                    g.fillOval(cx + i, cy + i + (int)((float)(this.cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                }
                i = 1;
                while (i < 5) {
                    v2 = (float)this.calcval1(dt - (long)(9 - i) * in / 2L, in + (long)i * in, 4);
                    br2 = (int)((float)(this.br * 2 / 3) + (1.0f - v2) * (float)this.br / 3.0f);
                    cx = this.bx - br2;
                    cy = this.by - br2;
                    cr = br2 << 1;
                    g.setColor(this.blend(this.sonyred, Color.red, 1.0f - (float)i / 5.0f));
                    g.fillOval(cx + i + (i % 2 == 0 ? -1 : 1) * (int)(136.0 * this.calcval2(dt - (long)(9 - i) * in / 2L, in + (long)i * in, 1)), cy + i + (int)((float)(this.cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                    ++i;
                }
                i = 5;
                while (i < 10) {
                    v2 = (float)this.calcval1(dt - (long)(9 - i) * in / 2L, in + (long)i * in, 4);
                    br2 = (int)((float)(this.br * 2 / 3) + (1.0f - v2) * (float)this.br / 3.0f);
                    cx = this.bx - br2;
                    cy = this.by - br2;
                    cr = br2 << 1;
                    g.setColor(this.blend(Color.red, Color.white, 1.0f - (float)(i - 5) / 5.0f));
                    g.fillOval(cx + i + (i % 2 == 0 ? -1 : 1) * (int)(136.0 * this.calcval2(dt - (long)(9 - i) * in / 2L, in + (long)i * in, 1)), cy + i + (int)((float)(this.cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                    ++i;
                }
                g.setColor(Color.white);
                v1 = (float)this.calcval1(dt, 600L, 4);
                g.setColor(this.blend(Color.white, Color.black, 1.0f - v1));
                g.drawString(this.on, this.bx - g.getFontMetrics().stringWidth(this.on) / 2, this.by + 6 - (int)((float)(this.cbh / 3) * v1));
                g.setFont(this.f2);
                g.setColor(this.blend(this.sonyred, Color.white, 0.75f));
                int dx = this.bx - g.getFontMetrics().stringWidth(this.on) / 2;
                g.drawString(this.on, dx - 1 + 2, this.by + (diff += (int)(48.0 * (1.0 - this.calcval1(dt - 14L * in / 2L, in * 2L, 4)))) + 3 + 2);
                g.setColor(Color.white);
                g.drawString(this.on, dx - 1, this.by + diff + 3);
                g.drawString(this.sony, this.bx - this.br * 2 / 3 - g.getFontMetrics().stringWidth(this.sony) - 1, this.by + diff + 3);
                g.drawString(this.line, this.bx + this.br * 2 / 3 - 1, this.by + diff + 3);
                if (!(v8 > 0.4f)) break;
                i = 0;
                while (i <= 10) {
                    int rx = (int)(((double)this.ran.nextFloat() - 0.5) * 220.0);
                    int ry = (int)(((double)this.ran.nextFloat() - 0.5) * 20.0);
                    this.bg.setColor(this.hcols[this.hc % 7]);
                    ++this.hc;
                    if (this.hc > 7) {
                        this.hc = 0;
                    }
                    this.bg.fillRect(this.cbx + rx, ry + 16, 1, 1);
                    ++i;
                }
                this.bg.copyArea(0, 0, this.cbw, this.cbh + 16, (int)((this.ran.nextFloat() - 0.5f) * 2.0f), 3);
            }
        }
    }

    public void drawtag2(Graphics g, float ang, int dist, float stretch, boolean highlp) {
        int i;
        float sc = this.tagsc;
        double th = (double)(ang + 90.0f) * Math.PI / 180.0;
        float s = (float)Math.sin(th);
        float c = (float)Math.cos(th);
        int r = dist + (int)(this.tagsc * 2560.0f / 2.0f);
        if (this.gray10 == null) {
            this.gray10 = new Color[10];
            i = 0;
            while (i < 10) {
                int v = 255 - 255 * i / 10;
                this.gray10[i] = new Color(v, v, v);
                ++i;
            }
        }
        this.px = this.ax + (int)((float)r * c);
        this.py = this.ay + (int)((float)r * s);
        this.ai.push();
        this.ai.translate(this.ax, this.ay);
        this.ai.rotate(ang);
        this.ai.translate(0.0f, dist);
        g.setColor(Color.white);
        i = 0;
        while (i < 7) {
            g.setColor(this.gray10[i + 3]);
            this.ai.moveto(0.0f, -i * dist / 7);
            this.ai.lineto(0.0f, -dist * (i + 1) / 7);
            this.ai.stroke(g);
            ++i;
        }
        this.ai.scale(sc * (2.0f - stretch), sc * stretch);
        this.ai.translate(-886.0f, 0.0f);
        if (highlp) {
            g.setColor(Color.green);
        } else {
            g.setColor(Color.white);
        }
        this.rendervec(g, this.pr[0]);
        g.setColor(Color.black);
        switch (this.state) {
            case 0: {
                i = 0;
                while (i < 4) {
                    this.rendervec(g, this.p0[i]);
                    ++i;
                }
                break;
            }
            case 1: {
                i = 0;
                while (i < 1) {
                    this.rendervec(g, this.p1[i]);
                    ++i;
                }
                break;
            }
            case 2: {
                i = 0;
                while (i < 7) {
                    this.rendervec(g, this.p2[i]);
                    ++i;
                }
                break;
            }
            case 3: {
                i = 0;
                while (i < 7) {
                    this.rendervec(g, this.p3[i]);
                    ++i;
                }
                break;
            }
        }
        this.ai.pop();
        this.tagr.reshape(this.px - 16, this.py - 32, 32, 64);
    }

    public void drawtag(Graphics g, boolean highlp, float str) {
        this.drawtag2(g, this.at, this.ar, str, highlp);
    }

    public synchronized void redraw(Graphics gv) {
        Graphics g = this.offg;
        if (this.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        if (!this.initp) {
            gv.setColor(Color.darkGray);
            gv.fillRect(0, 0, this.cbw, this.cbh);
            gv.setColor(Color.lightGray);
            gv.drawString("Loading ...", 8, 12);
            this.sonyim = this.decodejmrle1(this.sony36by10);
            this.backim = this.createImage(this.cbw, this.cbh + 16);
            this.bg = this.backim.getGraphics();
            this.bg.setColor(Color.black);
            this.bg.fillRect(0, 0, this.cbw, this.cbh + 16);
            this.flashc = null;
            this.initp = true;
            this.dovanityinits(g);
            this.tagw = 24;
            this.tagh = 48;
            this.tagx = this.cbx - this.tagw / 2;
            this.tagy = this.cby + (int)((float)this.cbh * 0.2f);
            this.bx = this.cbx;
            this.by = this.cbh / 4;
            this.br = 20;
            this.taghomex = this.tagx;
            this.taghomey = this.tagy;
            this.tagr = new Rectangle(this.tagx - 4, this.tagy - 4, this.tagw + 8, this.tagh + 8);
            this.birtht = this.curt;
            this.ax = this.cbx;
            this.ay = this.cbh / 4;
            this.bx = this.ax;
            this.by = this.ay;
            this.ar = this.arbegin = (int)((float)this.cbh * 0.4f);
            this.at = 0.0f;
        }
        if (this.state != 3) {
            g.setColor(Color.black);
            g.fillRect(0, 0, this.cbw, this.cbh);
        } else {
            g.drawImage(this.backim, 0, -8, this);
        }
        this.drawsony(g, 0.2f);
        if (this.returnhomep) {
            this.drawtag(g, false, this.arstretch);
            this.at /= 2.0f;
            this.ar = (this.ar - this.arbegin) / 2 + this.arbegin;
            this.arstretch = (float)(this.ar - this.arbegin) / 500.0f + 1.0f;
            if (this.ar - this.arbegin < 2 && this.at < 2.0f) {
                this.homep = true;
                this.ar = this.arbegin;
                this.at = 0.0f;
                this.arstretch = 1.0f;
                this.returnhomep = false;
            }
        } else if (this.dragp) {
            this.homep = false;
            if (this.ar - this.arbegin > 90 && !this.homep) {
                ++this.state;
                this.returnhomep = true;
                if (this.state > 3) {
                    this.state = 0;
                }
                if (this.state == 3) {
                    this.bg.setColor(Color.black);
                    this.bg.fillRect(0, 0, this.cbw, this.cbh + 16);
                    this.flashc = null;
                }
                this.dragp = false;
                this.dragstartt = this.curt;
                this.sht = this.curt;
            }
            if (!this.mbutton) {
                this.dragp = false;
                this.drawtag(g, false, 1.0f);
                this.dragstartt = this.curt;
                this.returnhomep = true;
            } else {
                int dx = this.mx - this.ax;
                int dy = this.my - this.ay;
                this.tagx += dx;
                this.tagy += dy;
                this.dragx = this.mx;
                this.dragy = this.my;
                this.at = -((float)(Math.atan2(dx, dy) * 180.0 / Math.PI));
                this.ar = (int)Math.sqrt(dx * dx + dy * dy) - this.dragoff / 5;
                if (this.ar < this.arbegin) {
                    this.ar = this.arbegin;
                }
                this.arstretch = (float)(this.ar - this.arbegin) / 500.0f + 1.0f;
                this.drawtag(g, true, this.arstretch);
            }
        } else if (this.tagr.inside(this.mx, this.my)) {
            this.drawtag(g, true, this.arstretch);
            if (this.mbutton) {
                this.dragx = this.mx;
                this.dragy = this.my;
                this.dragp = true;
                this.dragoff = this.my - this.ay;
            }
        } else {
            this.drawtag(g, false, this.arstretch);
        }
        this.drawball(g);
        g.drawImage(this.jmim, this.cbw - this.jmimh - 5, this.cbh - this.jmimw - 6, this);
        g.setColor(Color.gray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        gv.drawImage(this.im, 0, 0, this);
    }

    public void dovanityinits(Graphics g) {
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, Color.gray, Color.black);
    }

    public Image makeimV(char[] arr, int w, int h, Color fore, Color back) {
        Image im = this.createImage(h, w);
        Graphics g = im.getGraphics();
        int dum = w;
        w = h;
        h = dum;
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        int j = 0;
        while (j < this.jmimh) {
            int i = 0;
            while (i < this.jmimw) {
                if (arr[k] == '\u0001') {
                    g.drawLine(w - j, i, w - j, i);
                }
                ++i;
                ++k;
            }
            ++j;
        }
        return im;
    }

    public int[] convert_from_compressedbitschars(char[] c, int ilen) {
        byte[] b = new byte[c.length];
        int i = 0;
        while (i < c.length) {
            b[i] = (byte)c[i];
            ++i;
        }
        return this.convert_from_compressedbits(b, ilen);
    }

    public int[] convert_from_compressedbits(byte[] b, int ilen) {
        int[] s = new int[ilen];
        int blen = b.length;
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            byte curb = b[i];
            k = 7;
            while (k >= 0) {
                s[j] = (curb & 1 << k) != 0 ? 1 : 0;
                if (++j >= ilen) break;
                --k;
            }
            ++i;
        }
        i = 0;
        while (i < ilen) {
            ++i;
        }
        return s;
    }

    public void zdrawsV2(Graphics g, String s, int x, int y, int b) {
        int len = s.length();
        int i = 0;
        while (i < len) {
            this.zdrawcV2(g, x, y + 6 * b * i, s.charAt(i), b);
            ++i;
        }
    }

    public void zdrawc2(Graphics g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    public void zdrawcV2(Graphics g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            yy = y;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy += b;
                ++s;
                ++i;
            }
            xx -= b;
            ss += 215;
            ++j;
        }
    }
}
