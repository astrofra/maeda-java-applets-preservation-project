/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;
import java.awt.Point;
import java.io.File;
import java.io.FileInputStream;
import java.util.StringTokenizer;

public class celutil {
    public String readfromfile(String s) {
        try {
            File ff = new File(s);
            FileInputStream f = new FileInputStream(ff);
            int fsize = (int)ff.length();
            byte[] data = new byte[fsize];
            f.read(data, 0, fsize);
            String ss = new String(data);
            System.out.println("read: " + s);
            return ss;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void sp(String s) {
        System.out.println(s);
    }

    int celgetnstrokes(int[] b) {
        if (b == null) {
            return 0;
        }
        return b[0];
    }

    Point[] celgetnthstroke(int n, int[] b) {
        if (b == null) {
            return null;
        }
        int k = 0;
        Point[] ps = null;
        boolean capturep = false;
        boolean i = false;
        int j = 0;
        k = 1;
        int m = 0;
        j = 0;
        while (j < b[0]) {
            int npts = b[k];
            int cnt = npts * 2 + k + 1;
            if (j == n) {
                capturep = true;
                ps = new Point[npts];
                m = 0;
            }
            ++k;
            while (k < cnt) {
                int newx = b[k];
                int newy = b[k + 1];
                if (capturep) {
                    ps[m] = new Point(newx, newy);
                    ++m;
                }
                k += 2;
            }
            if (capturep) {
                return ps;
            }
            ++j;
        }
        return null;
    }

    public void celdrawstrokes(Graphics g, int[] b) {
        if (b == null) {
            return;
        }
        int k = 0;
        boolean i = false;
        int j = 0;
        k = 1;
        j = 0;
        while (j < b[0]) {
            int npts = b[k];
            int cnt = npts * 2 + k + 1;
            int lastx = b[k + 1];
            int lasty = b[k + 2];
            k = npts > 1 ? (k += 3) : ++k;
            while (k < cnt) {
                int newx = b[k];
                int newy = b[k + 1];
                g.drawLine(lastx, lasty, newx, newy);
                lastx = newx;
                lasty = newy;
                k += 2;
            }
            ++j;
        }
    }

    public int[] celgetstrokes(String fname) {
        String s;
        String n = this.readfromfile(fname);
        if (n == null) {
            return null;
        }
        StringTokenizer st = new StringTokenizer(n, "\n");
        int npts = 0;
        int nstrokes = 0;
        int j = 0;
        int i = 0;
        while (st.hasMoreTokens()) {
            s = st.nextToken();
            StringTokenizer st2 = new StringTokenizer(s, " ");
            while (st2.hasMoreTokens()) {
                String vs = st2.nextToken();
                ++i;
                ++npts;
            }
            ++nstrokes;
            ++j;
            i = 0;
        }
        int[] buf = new int[1 + nstrokes + npts];
        boolean xp = true;
        int k = 0;
        j = 0;
        i = 0;
        st = new StringTokenizer(n, "\n");
        if (nstrokes % 2 == 1) {
            System.out.println("odd strokes");
            return null;
        }
        System.out.println("nstrokes: " + (nstrokes /= 2) + "/npts: " + npts);
        buf[k++] = nstrokes;
        int kstart = 0;
        int pcnt = 0;
        while (st.hasMoreTokens()) {
            s = st.nextToken();
            StringTokenizer st2 = new StringTokenizer(s, " ");
            if (j % 2 == 0) {
                kstart = k++;
                xp = true;
            } else {
                xp = false;
            }
            while (st2.hasMoreTokens()) {
                String vs1 = st2.nextToken();
                int v = Integer.parseInt(vs1);
                if (xp) {
                    buf[kstart + 1 + i * 2] = v;
                } else {
                    if (i >= pcnt) {
                        System.out.println("inconsistency in stroke #" + j);
                        return null;
                    }
                    buf[kstart + 2 + i * 2] = v;
                }
                ++i;
                ++k;
            }
            if (!xp) {
                buf[kstart] = pcnt;
            } else {
                pcnt = i;
            }
            ++j;
            i = 0;
        }
        return buf;
    }
}

