import java.applet.Applet;
import java.awt.image.ImageObserver;
import java.awt.image.ImageProducer;
import java.awt.image.MemoryImageSource;
import java.awt.Graphics;
import java.awt.Font;
import java.util.Random;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

class sony3panel extends IdlePanel4
{
    Ctm ai;
    Image sonyim;
    Image sonyim20;
    int sonyimw;
    int sonyimh;
    Color flashc;
    int[][] sony36by10;
    boolean initp;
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
    Random ran;
    Font f;
    Font f2;
    final int dim = 4;
    Color sonyred;
    Color sonyred2;
    Color sonyred3;
    Color sonyred4;
    Color sonyred5;
    Color[] hcols;
    int hc;
    String sony;
    String on;
    String line;
    String thanks;
    final int dm = 284;
    int[][] pr;
    int[][] p0;
    int[][] p1;
    int[][] p2;
    int[][] p3;
    float tagsc;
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
    float arstretch;
    Color[] gray10;
    Graphics bg;
    boolean dragp;
    int dragx;
    int dragy;
    long dragstartt;
    int dragstrx;
    int dragstry;
    final int fdg = 4;
    boolean nextsh;
    long sht;
    long birtht;
    boolean homep;
    boolean returnhomep;
    int jmimw;
    int jmimh;
    char[] jmarr;
    Image jmim;
    int[] ff;
    final int ffw = 215;
    final int ffh = 7;
    char[] ffchars;
    final int ww = 215;
    final int hh = 7;
    
    public Image decodejmrle1(final int[][] arr) {
        final int w = arr[0][0];
        final int h = arr[0][1];
        final int[] buf = new int[w * h];
        for (int i = 0; i < w * h; ++i) {
            buf[i] = Color.blue.getRGB();
        }
        for (int j = 0; j < h; ++j) {
            int k = 0;
            final int[] a = arr[j + 1];
            int n = a[k];
            int x = 0;
            while (a[k] != -999) {
                n = a[k];
                if (n < 0) {
                    final long b = a[k + 1];
                    final int val = (int)(0xFFFFFFFFFF000000L | b | b << 8 | b << 16);
                    n = -n;
                    ++k;
                    for (int i = 0; i < n; ++i) {
                        buf[x + j * w] = val;
                        ++x;
                    }
                    ++k;
                }
                else {
                    ++k;
                    for (int i = 0; i < n; ++i) {
                        final long b = a[k];
                        final int val = (int)(0xFFFFFFFFFF000000L | b | b << 8 | b << 16);
                        buf[x + j * w] = val;
                        ++k;
                        ++x;
                    }
                }
            }
        }
        this.sp("Manufactured image: " + w + " by " + h);
        return this.createImage(new MemoryImageSource(w, h, buf, 0, w));
    }
    
    public void drawsony(final Graphics g, final float extsc) {
        float sc = 0.1875f;
        sc *= extsc;
        g.drawImage(this.sonyim, (super.cbw - this.sonyimw) / 2, (super.cbh - this.sonyimh) / 2, this);
    }
    
    public void rendervec(final Graphics g, final int[] p) {
        int j = 0;
        boolean done = false;
        while (!done) {
            final int cmd = p[j++];
            switch (cmd) {
                default: {
                    continue;
                }
                case 0: {
                    this.ai.moveto((float)p[j], (float)p[j + 1]);
                    j += 2;
                    continue;
                }
                case 1: {
                    this.ai.lineto((float)p[j], (float)p[j + 1]);
                    j += 2;
                    continue;
                }
                case 2: {
                    this.ai.curveto((float)p[j], (float)p[j + 1], (float)p[j + 2], (float)p[j + 3], (float)p[j + 4], (float)p[j + 5]);
                    j += 6;
                    continue;
                }
                case 3: {
                    g.setColor(new Color(p[j], p[j], p[j]));
                    done = true;
                    continue;
                }
                case 8: {
                    this.ai.fill(g);
                    continue;
                }
                case 9: {
                    this.ai.stroke(g);
                    continue;
                }
                case 10: {
                    this.ai.fill(g);
                    done = true;
                    continue;
                }
                case 11: {
                    this.ai.stroke(g);
                    done = true;
                    continue;
                }
            }
        }
    }
    
    public sony3panel(final Applet a) {
        super(a);
        this.ai = new Ctm();
        this.sonyimw = 200;
        this.sonyimh = 40;
        this.sony36by10 = new int[][] { { 36, 10 }, { -36, 0, -999 }, { -36, 0, -999 }, { 36, 0, 0, 0, 32, 74, 74, 34, 11, 7, 0, 0, 8, 60, 80, 59, 7, 0, 3, 20, 13, 2, 0, 5, 19, 14, 16, 13, 17, 12, 12, 1, 13, 13, 21, 3, 0, -999 }, { 36, 0, 3, 122, 203, 145, 143, 169, 213, 61, 0, 71, 207, 185, 151, 193, 208, 57, 14, 162, 229, 192, 33, 20, 173, 216, 116, 88, 201, 232, 157, 0, 138, 231, 155, 17, 0, -999 }, { 34, 0, 16, 255, 192, 79, 56, 44, 136, 43, 31, 248, 182, 6, 0, 12, 196, 232, 13, 37, 239, 251, 221, 43, 53, 208, 12, 3, 54, 237, 211, 41, 189, 150, 8, -2, 0, -999 }, { 5, 0, 3, 121, 227, 252, -2, 255, 5, 186, 33, 80, 255, 91, -3, 0, 11, 96, 255, 60, 28, 202, 71, 229, 231, 121, 201, 8, -2, 0, 4, 62, 240, 238, 162, -4, 0, -999 }, { 12, 0, 5, 127, 50, 36, 69, 116, 255, 141, 40, 255, 151, -3, 0, 11, 161, 250, 23, 25, 212, 0, 40, 215, 255, 212, 7, -3, 0, 3, 135, 255, 6, -4, 0, -999 }, { 26, 0, 4, 205, 194, 116, 95, 124, 225, 77, 0, 118, 231, 148, 109, 159, 233, 103, 6, 137, 229, 112, 0, 28, 197, 212, 7, -2, 0, 5, 51, 186, 248, 116, 6, -3, 0, -999 }, { 8, 0, 2, 47, 37, 100, 123, 104, 25, -3, 0, 15, 35, 118, 135, 113, 31, 0, 5, 55, 48, 53, 2, 0, 9, 37, 2, -2, 0, 5, 26, 53, 44, 54, 3, -3, 0, -999 }, { -36, 0, -999 } };
        this.initp = false;
        this.ran = new Random();
        this.f = new Font("Helvetica", 0, 24);
        this.f2 = new Font("Helvetica", 0, 12);
        this.sonyred = this.blend(Color.black, Color.red, 0.5f);
        this.sonyred2 = this.blend(Color.black, Color.red, 0.25f);
        this.sonyred3 = this.blend(Color.white, this.blend(Color.black, Color.red, 0.25f), 0.25f);
        this.sonyred4 = this.blend(this.sonyred3, Color.white, 0.75f);
        this.sonyred5 = this.blend(this.sonyred3, Color.black, 0.75f);
        this.hcols = new Color[] { Color.red, Color.green, Color.blue, Color.yellow, Color.cyan, Color.magenta, Color.pink, Color.orange };
        this.sony = "Sony";
        this.on = "on";
        this.line = "line";
        this.thanks = "THANKS FOR 3 YEARS";
        this.pr = new int[][] { { 0, 1488, 2560, 1, 1488, 0, 1, 284, 0, 1, 284, 2560, 1, 1488, 2560, 10 }, { -1 } };
        this.p0 = new int[][] { { 0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10 }, { 0, 394, 1772, 1, 394, 788, 1, 591, 788, 1, 591, 1772, 1, 394, 1772, 10 }, { 0, 1182, 1969, 1, 1182, 1772, 1, 591, 1772, 1, 591, 1969, 1, 1182, 1969, 10 }, { 0, 1378, 788, 1, 1378, 1772, 1, 1182, 1772, 1, 1182, 788, 1, 1378, 788, 10 }, { -1 } };
        this.p1 = new int[][] { { 0, 1182, 1378, 1, 1182, 1772, 1, 985, 1772, 1, 985, 591, 1, 394, 591, 1, 394, 788, 1, 788, 788, 1, 788, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 1, 1378, 1378, 1, 1182, 1378, 10 }, { -1 } };
        this.p2 = new int[][] { { 0, 1378, 1969, 1, 1378, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 10 }, { 0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10 }, { 0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10 }, { 0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10 }, { 0, 788, 1575, 1, 788, 1772, 1, 591, 1772, 1, 591, 1575, 1, 788, 1575, 10 }, { 0, 985, 1378, 1, 985, 1575, 1, 788, 1575, 1, 788, 1378, 1, 985, 1378, 10 }, { 0, 1182, 1182, 1, 1182, 1378, 1, 985, 1378, 1, 985, 1182, 1, 1182, 1182, 10 }, { -1 } };
        this.p3 = new int[][] { { 0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10 }, { 0, 1182, 591, 1, 1182, 788, 1, 591, 788, 1, 591, 591, 1, 1182, 591, 10 }, { 0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10 }, { 0, 1378, 1772, 1, 1378, 1378, 1, 1182, 1378, 1, 1182, 1772, 1, 1378, 1772, 10 }, { 0, 591, 1969, 1, 591, 1772, 1, 1182, 1772, 1, 1182, 1969, 1, 591, 1969, 10 }, { 0, 394, 1575, 1, 394, 1772, 1, 591, 1772, 1, 591, 1575, 1, 394, 1575, 10 }, { 0, 788, 1182, 1, 788, 1378, 1, 1182, 1378, 1, 1182, 1182, 1, 788, 1182, 10 }, { -1 } };
        this.tagsc = 0.02f;
        this.arstretch = 1.0f;
        this.dragp = false;
        this.nextsh = false;
        this.birtht = -1L;
        this.homep = true;
        this.returnhomep = false;
        this.jmimw = 52;
        this.jmimh = 10;
        this.jmarr = new char[] { '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0' };
        this.ffchars = new char[] { 'p', '\u009c', '\u00e1', '}', '\u00df', 's', '\u0080', '\0', '\0', '\u000e', 's', '¼', '\u00ef', '\u007f', '\u00ee', '\u0089', '\u0003', '\u0018', 'F', '.', '\u00f3', '¼', '\u00ef', '\u00c6', '1', '\u008c', '\u007f', '\u0013', 'F', '&', '\u0084', '\u0003', '\u0018', '\u0090', '\u0082', '\u0002', '#', '\u0018', '\u00c6', '1', '\u0084', '#', '\u0012', '\u0006', 'P', '\u00de', 'c', '\u0018', '\u00c6', '$', '\u008c', 'b', '¨', '\u0086', '\"', '\b', 'U', '\u00ef', '\u0006', '1', '\0', '\t', '\u00f2', '\u0007', '±', '\u008c', '#', '\b', 'B', '$', '\r', '!', 'Z', '\u00c6', '1', '\u008c', '\t', '\u0018', '\u00c4', '\u0091', '\u0014', 'D', '#', 'H', '1', '\u0013', '¢', '\0', ' ', '\u0002', '\u0015', '\u007f', '\u00e8', 'G', '\u00de', '\u009f', '\u00c8', '\u001c', 'B', '3', '\u008f', '£', '\u00e7', '\u0012', '1', '\u0089', '\u0014', 'H', '\u0088', '\u0081', '\u00f8', 'b', 'H', '¼', '\0', '\'', '\u00c8', 'O', 'F', '0', '\u008c', '!', '\u0018', '\u0092', '4', '\u0084', 'c', '\u0018', 'F', '!', '$', 'c', 'R', '\u0011', '\u0011', '\u0012', '\"', '(', '\u00c4', '\u0091', '\t', '\b', ' ', ' ', '\u0010', '\u008c', 'c', '\u0018', 'B', '1', '$', 'e', '\b', '\u00c6', '0', '\u009c', 'b', 'H', '«', 'j', '$', '\u001c', '/', '¸', 'N', 'q', '\u001c', '\u00e0', '\0', '\0', '\u0001', '\u001d', '\u001f', ';', '\u00df', '\u0083', '¢', 'G', 'G', '\u00f1', '\u008b', ' ', '\u00f8', '¸', '\u008e', '$', 'b', 'O', '\u0080' };
    }
    
    public void circ(final Graphics g, final int x, final int y, final int r) {
        g.fillArc(x - r, y - r, 2 * r, 2 * r, 0, 90);
    }
    
    public void readyrot(final double ang) {
        Math.sin(ang);
        Math.cos(ang);
    }
    
    public void drawball(final Graphics g) {
        g.setFont(this.f);
        switch (this.state) {
            case 0: {
                g.setColor(Color.black);
                return;
            }
            case 1: {
                final Color bk = Color.black;
                int brc = this.br;
                final long dt = this.curt - this.sht;
                this.calcval1(dt, 750L, 2);
                if (dt > 750L) {
                    brc = this.br + (int)((1.0f - this.arstretch) * 32.0f);
                }
                final float v2 = 1.0f - (float)this.calcval1(dt, 750L, 4);
                if (dt < 750L) {
                    g.setColor(this.blend(bk, this.sonyred2, v2));
                }
                else {
                    g.setColor(this.blend(this.sonyred2, Color.black, 1.0f + (1.0f - this.arstretch)));
                }
                g.fillOval(this.bx - brc, this.by - brc, brc << 1, brc << 1);
                this.lastbr = brc;
                return;
            }
            case 2: {
                final long dt2 = this.curt - this.sht;
                int br2;
                if (dt2 < 300L) {
                    br2 = this.lastbr + (int)((this.br - this.lastbr) * this.calcval1(dt2, 300L, 2) + 0.5);
                }
                else {
                    br2 = this.br;
                }
                final int cx = this.bx - br2;
                final int cy = this.by - br2;
                final int cr = br2 << 1;
                g.setColor(Color.red);
                for (int i = 0; i < 5; ++i) {
                    g.setColor(this.blend(this.sonyred, Color.red, 1.0f - i / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                }
                for (int i = 5; i < 10; ++i) {
                    g.setColor(this.blend(Color.red, Color.white, 1.0f - (i - 5) / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                }
                int dx = this.bx - g.getFontMetrics().stringWidth(this.on) / 2;
                g.setColor(this.blend(this.sonyred, Color.white, 0.75f));
                g.drawString(this.on, dx + 2, this.by + 6 + 2);
                g.setColor(Color.white);
                g.drawString(this.on, dx, this.by + 6 + (int)((this.arstretch - 1.0f) * 3.0f * 6.0f));
                g.setColor(this.blend(Color.white, Color.black, 1.0f - (this.arstretch - 1.0f) * 3.0f));
                final float vl = (float)this.calcval1(dt2, 500L, 4);
                if (dt2 < 500L) {
                    dx = (int)(super.cbw / 2 * (1.0f - vl));
                }
                else {
                    dx = 0;
                }
                g.drawString(this.sony, this.bx - this.br - g.getFontMetrics().stringWidth(this.sony) - dx, this.by + 6);
                g.drawString(this.line, this.bx + this.br + dx, this.by + 6);
                return;
            }
            case 3: {
                final long dt2 = this.curt - this.sht;
                final long in = 300L;
                final long wtdt = dt2 - in / 2L * 14L;
                float v3 = (float)this.calcval1(wtdt, in * 2L, 3);
                int diff = super.cbh * 2 / 3;
                final float v4 = v3;
                int br3 = this.br;
                g.setColor(Color.lightGray);
                final long tv = wtdt - in * 5L - in * 5L;
                if (tv > in) {
                    if ((tv - in + 700L) % 1000L > 700L) {
                        g.setColor(Color.lightGray);
                        this.flashc = Color.lightGray;
                    }
                    else {
                        g.setColor(this.flashc = Color.green);
                    }
                    this.zdrawsV2(g, this.thanks, super.cbx + 6, 20, 2);
                }
                else {
                    final int dy = (int)(5.0 * this.calcval2(tv, in, 3));
                    this.zdrawsV2(g, this.thanks, super.cbx + 6, 20 - (int)(320.0 * (1.0 - this.calcval1(wtdt - in * 5L, in * 5L, 5))) - dy, 2);
                }
                if (v3 > 0.0f) {
                    final int off = (int)(26.0f * v3 + 0.5f);
                    br3 = this.br + (int)(this.br * 3 * v3 + 0.5f);
                    final int br4 = br3 << 1;
                    final int deg1 = (int)(70.0f * v3 + 0.5f);
                    final int br3v1 = (int)(br3 * v3 + 0.5f);
                    g.setColor(this.blend(this.sonyred, Color.lightGray, 1.0f - v3));
                    g.fillArc(this.bx - br3 - br3v1, this.by - br3 - br3v1 - off, br4, br4, 90 - deg1, 180);
                    g.fillArc(this.bx - br3 + br3v1, this.by - br3 - br3v1 - off, br4, br4, 270 + deg1, 180);
                }
                else {
                    g.setColor(this.sonyred);
                    final float v5 = 0.0f;
                    final int i = 0;
                    final int br5 = (int)(this.br * 2 / 3 + (1.0f - v5) * this.br / 3.0f);
                    final int cx2 = this.bx - br5;
                    final int cy2 = this.by - br5;
                    final int cr2 = br5 << 1;
                    g.fillOval(cx2 + i, cy2 + i + (int)(super.cbh * 2 / 3 * v5), cr2 - i * 4, cr2 - i * 4);
                }
                for (int i = 1; i < 5; ++i) {
                    final float v5 = (float)this.calcval1(dt2 - (9 - i) * in / 2L, in + i * in, 4);
                    final int br5 = (int)(this.br * 2 / 3 + (1.0f - v5) * this.br / 3.0f);
                    final int cx2 = this.bx - br5;
                    final int cy2 = this.by - br5;
                    final int cr2 = br5 << 1;
                    g.setColor(this.blend(this.sonyred, Color.red, 1.0f - i / 5.0f));
                    g.fillOval(cx2 + i + ((i % 2 == 0) ? -1 : 1) * (int)(136.0 * this.calcval2(dt2 - (9 - i) * in / 2L, in + i * in, 1)), cy2 + i + (int)(super.cbh * 2 / 3 * v5), cr2 - i * 4, cr2 - i * 4);
                }
                for (int i = 5; i < 10; ++i) {
                    final float v5 = (float)this.calcval1(dt2 - (9 - i) * in / 2L, in + i * in, 4);
                    final int br5 = (int)(this.br * 2 / 3 + (1.0f - v5) * this.br / 3.0f);
                    final int cx2 = this.bx - br5;
                    final int cy2 = this.by - br5;
                    final int cr2 = br5 << 1;
                    g.setColor(this.blend(Color.red, Color.white, 1.0f - (i - 5) / 5.0f));
                    g.fillOval(cx2 + i + ((i % 2 == 0) ? -1 : 1) * (int)(136.0 * this.calcval2(dt2 - (9 - i) * in / 2L, in + i * in, 1)), cy2 + i + (int)(super.cbh * 2 / 3 * v5), cr2 - i * 4, cr2 - i * 4);
                }
                g.setColor(Color.white);
                v3 = (float)this.calcval1(dt2, 600L, 4);
                g.setColor(this.blend(Color.white, Color.black, 1.0f - v3));
                g.drawString(this.on, this.bx - g.getFontMetrics().stringWidth(this.on) / 2, this.by + 6 - (int)(super.cbh / 3 * v3));
                g.setFont(this.f2);
                diff += (int)(48.0 * (1.0 - this.calcval1(dt2 - 14L * in / 2L, in * 2L, 4)));
                g.setColor(this.blend(this.sonyred, Color.white, 0.75f));
                final int dx2 = this.bx - g.getFontMetrics().stringWidth(this.on) / 2;
                g.drawString(this.on, dx2 - 1 + 2, this.by + diff + 3 + 2);
                g.setColor(Color.white);
                g.drawString(this.on, dx2 - 1, this.by + diff + 3);
                g.drawString(this.sony, this.bx - this.br * 2 / 3 - g.getFontMetrics().stringWidth(this.sony) - 1, this.by + diff + 3);
                g.drawString(this.line, this.bx + this.br * 2 / 3 - 1, this.by + diff + 3);
                if (v4 > 0.4f) {
                    for (int i = 0; i <= 10; ++i) {
                        final int rx = (int)((this.ran.nextFloat() - 0.5) * 220.0);
                        final int ry = (int)((this.ran.nextFloat() - 0.5) * 20.0);
                        this.bg.setColor(this.hcols[this.hc % 7]);
                        ++this.hc;
                        if (this.hc > 7) {
                            this.hc = 0;
                        }
                        this.bg.fillRect(super.cbx + rx, ry + 16, 1, 1);
                    }
                    this.bg.copyArea(0, 0, super.cbw, super.cbh + 16, (int)((this.ran.nextFloat() - 0.5f) * 2.0f), 3);
                    break;
                }
                break;
            }
        }
    }
    
    public void drawtag2(final Graphics g, final float ang, final int dist, final float stretch, final boolean highlp) {
        final float sc = this.tagsc;
        final double th = (ang + 90.0f) * 3.141592653589793 / 180.0;
        final float s = (float)Math.sin(th);
        final float c = (float)Math.cos(th);
        final int r = dist + (int)(this.tagsc * 2560.0f / 2.0f);
        if (this.gray10 == null) {
            this.gray10 = new Color[10];
            for (int i = 0; i < 10; ++i) {
                final int v = 255 - 255 * i / 10;
                this.gray10[i] = new Color(v, v, v);
            }
        }
        this.px = this.ax + (int)(r * c);
        this.py = this.ay + (int)(r * s);
        this.ai.push();
        this.ai.translate((float)this.ax, (float)this.ay);
        this.ai.rotate(ang);
        this.ai.translate(0.0f, (float)dist);
        g.setColor(Color.white);
        for (int i = 0; i < 7; ++i) {
            g.setColor(this.gray10[i + 3]);
            this.ai.moveto(0.0f, (float)(-i * dist / 7));
            this.ai.lineto(0.0f, (float)(-dist * (i + 1) / 7));
            this.ai.stroke(g);
        }
        this.ai.scale(sc * (2.0f - stretch), sc * stretch);
        this.ai.translate(-886.0f, 0.0f);
        if (highlp) {
            g.setColor(Color.green);
        }
        else {
            g.setColor(Color.white);
        }
        this.rendervec(g, this.pr[0]);
        g.setColor(Color.black);
        switch (this.state) {
            case 0: {
                for (int i = 0; i < 4; ++i) {
                    this.rendervec(g, this.p0[i]);
                }
                break;
            }
            case 1: {
                for (int i = 0; i < 1; ++i) {
                    this.rendervec(g, this.p1[i]);
                }
                break;
            }
            case 2: {
                for (int i = 0; i < 7; ++i) {
                    this.rendervec(g, this.p2[i]);
                }
                break;
            }
            case 3: {
                for (int i = 0; i < 7; ++i) {
                    this.rendervec(g, this.p3[i]);
                }
                break;
            }
        }
        this.ai.pop();
        this.tagr.reshape(this.px - 16, this.py - 32, 32, 64);
    }
    
    public void drawtag(final Graphics g, final boolean highlp, final float str) {
        this.drawtag2(g, this.at, this.ar, str, highlp);
    }
    
    public synchronized void redraw(final Graphics gv) {
        final Graphics g = super.offg;
        if (super.offg == null) {
            return;
        }
        this.curt = System.currentTimeMillis();
        if (!this.initp) {
            gv.setColor(Color.darkGray);
            gv.fillRect(0, 0, super.cbw, super.cbh);
            gv.setColor(Color.lightGray);
            gv.drawString("Loading ...", 8, 12);
            this.sonyim = this.decodejmrle1(this.sony36by10);
            this.backim = this.createImage(super.cbw, super.cbh + 16);
            (this.bg = this.backim.getGraphics()).setColor(Color.black);
            this.bg.fillRect(0, 0, super.cbw, super.cbh + 16);
            this.flashc = null;
            this.initp = true;
            this.dovanityinits(g);
            this.tagw = 24;
            this.tagh = 48;
            this.tagx = super.cbx - this.tagw / 2;
            this.tagy = super.cby + (int)(super.cbh * 0.2f);
            this.bx = super.cbx;
            this.by = super.cbh / 4;
            this.br = 20;
            this.taghomex = this.tagx;
            this.taghomey = this.tagy;
            this.tagr = new Rectangle(this.tagx - 4, this.tagy - 4, this.tagw + 8, this.tagh + 8);
            this.birtht = this.curt;
            this.ax = super.cbx;
            this.ay = super.cbh / 4;
            this.bx = this.ax;
            this.by = this.ay;
            final int n = (int)(super.cbh * 0.4f);
            this.arbegin = n;
            this.ar = n;
            this.at = 0.0f;
        }
        if (this.state != 3) {
            g.setColor(Color.black);
            g.fillRect(0, 0, super.cbw, super.cbh);
        }
        else {
            g.drawImage(this.backim, 0, -8, this);
        }
        this.drawsony(g, 0.2f);
        if (this.returnhomep) {
            this.drawtag(g, false, this.arstretch);
            this.at /= 2.0f;
            this.ar = (this.ar - this.arbegin) / 2 + this.arbegin;
            this.arstretch = (this.ar - this.arbegin) / 500.0f + 1.0f;
            if (this.ar - this.arbegin < 2 && this.at < 2.0f) {
                this.homep = true;
                this.ar = this.arbegin;
                this.at = 0.0f;
                this.arstretch = 1.0f;
                this.returnhomep = false;
            }
        }
        else if (this.dragp) {
            this.homep = false;
            if (this.ar - this.arbegin > 90 && !this.homep) {
                ++this.state;
                this.returnhomep = true;
                if (this.state > 3) {
                    this.state = 0;
                }
                if (this.state == 3) {
                    this.bg.setColor(Color.black);
                    this.bg.fillRect(0, 0, super.cbw, super.cbh + 16);
                    this.flashc = null;
                }
                this.dragp = false;
                this.dragstartt = this.curt;
                this.sht = this.curt;
            }
            if (!super.mbutton) {
                this.drawtag(g, this.dragp = false, 1.0f);
                this.dragstartt = this.curt;
                this.returnhomep = true;
            }
            else {
                final int dx = super.mx - this.ax;
                final int dy = super.my - this.ay;
                this.tagx += dx;
                this.tagy += dy;
                this.dragx = super.mx;
                this.dragy = super.my;
                this.at = -(float)(Math.atan2(dx, dy) * 180.0 / 3.141592653589793);
                this.ar = (int)Math.sqrt(dx * dx + dy * dy) - this.dragoff / 5;
                if (this.ar < this.arbegin) {
                    this.ar = this.arbegin;
                }
                this.drawtag(g, true, this.arstretch = (this.ar - this.arbegin) / 500.0f + 1.0f);
            }
        }
        else if (this.tagr.inside(super.mx, super.my)) {
            this.drawtag(g, true, this.arstretch);
            if (super.mbutton) {
                this.dragx = super.mx;
                this.dragy = super.my;
                this.dragp = true;
                this.dragoff = super.my - this.ay;
            }
        }
        else {
            this.drawtag(g, false, this.arstretch);
        }
        this.drawball(g);
        g.drawImage(this.jmim, super.cbw - this.jmimh - 5, super.cbh - this.jmimw - 6, this);
        g.setColor(Color.gray);
        g.drawRect(0, 0, super.cbw - 1, super.cbh - 1);
        gv.drawImage(super.im, 0, 0, this);
    }
    
    public void dovanityinits(final Graphics g) {
        this.ff = this.convert_from_compressedbitschars(this.ffchars, 1505);
        this.jmim = this.makeimV(this.jmarr, this.jmimw, this.jmimh, Color.gray, Color.black);
    }
    
    public Image makeimV(final char[] arr, int w, int h, final Color fore, final Color back) {
        final Image im = this.createImage(h, w);
        final Graphics g = im.getGraphics();
        final int dum = w;
        w = h;
        h = dum;
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        for (int j = 0; j < this.jmimh; ++j) {
            for (int i = 0; i < this.jmimw; ++i, ++k) {
                if (arr[k] == '\u0001') {
                    g.drawLine(w - j, i, w - j, i);
                }
            }
        }
        return im;
    }
    
    public int[] convert_from_compressedbitschars(final char[] c, final int ilen) {
        final byte[] b = new byte[c.length];
        for (int i = 0; i < c.length; ++i) {
            b[i] = (byte)c[i];
        }
        return this.convert_from_compressedbits(b, ilen);
    }
    
    public int[] convert_from_compressedbits(final byte[] b, final int ilen) {
        final int[] s = new int[ilen];
        final int blen = b.length;
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            final byte curb = b[i];
            for (k = 7; k >= 0; --k) {
                if ((curb & 1 << k) != 0x0) {
                    s[j] = 1;
                }
                else {
                    s[j] = 0;
                }
                if (++j >= ilen) {
                    break;
                }
            }
            ++i;
        }
        for (i = 0; i < ilen; ++i) {}
        return s;
    }
    
    public void zdrawsV2(final Graphics g, final String s, final int x, final int y, final int b) {
        for (int len = s.length(), i = 0; i < len; ++i) {
            this.zdrawcV2(g, x, y + 6 * b * i, s.charAt(i), b);
        }
    }
    
    public void zdrawc2(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            int xx = x;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy);
                }
                xx += b;
                ++s;
            }
            yy += b;
            ss += 215;
        }
    }
    
    public void zdrawcV2(final Graphics g, final int x, final int y, final char c, final int b) {
        int ss;
        int s = ss = (c - '0') * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        for (int j = 0; j < 7; ++j) {
            yy = y;
            s = ss;
            for (int i = 0; i < 5; ++i) {
                if (this.ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy += b;
                ++s;
            }
            xx -= b;
            ss += 215;
        }
    }
}
