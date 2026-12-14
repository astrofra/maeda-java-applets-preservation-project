import java.util.StringTokenizer;
import java.awt.Graphics;
import java.awt.Point;
import java.io.FileInputStream;
import java.io.File;

// 
// Decompiled by Procyon v0.6.0
// 

public class celutil
{
    public String readfromfile(final String s) {
        try {
            final File ff = new File(s);
            final FileInputStream f = new FileInputStream(ff);
            final int fsize = (int)ff.length();
            final byte[] data = new byte[fsize];
            f.read(data, 0, fsize);
            final String ss = new String(data);
            System.out.println("read: " + s);
            return ss;
        }
        catch (final Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    int celgetnstrokes(final int[] b) {
        if (b == null) {
            return 0;
        }
        return b[0];
    }
    
    Point[] celgetnthstroke(final int n, final int[] b) {
        if (b == null) {
            return null;
        }
        int k = 0;
        Point[] ps = null;
        boolean capturep = false;
        final int i = 0;
        int j = 0;
        k = 1;
        int m = 0;
        for (j = 0; j < b[0]; ++j) {
            final int npts = b[k];
            final int cnt = npts * 2 + k + 1;
            if (j == n) {
                capturep = true;
                ps = new Point[npts];
                m = 0;
            }
            ++k;
            while (k < cnt) {
                final int newx = b[k];
                final int newy = b[k + 1];
                if (capturep) {
                    ps[m] = new Point(newx, newy);
                    ++m;
                }
                k += 2;
            }
            if (capturep) {
                return ps;
            }
        }
        return null;
    }
    
    public void celdrawstrokes(final Graphics g, final int[] b) {
        if (b == null) {
            return;
        }
        int k = 0;
        final int i = 0;
        int j = 0;
        k = 1;
        for (j = 0; j < b[0]; ++j) {
            final int npts = b[k];
            final int cnt = npts * 2 + k + 1;
            int lastx = b[k + 1];
            int lasty = b[k + 2];
            if (npts > 1) {
                k += 3;
            }
            else {
                ++k;
            }
            while (k < cnt) {
                final int newx = b[k];
                final int newy = b[k + 1];
                g.drawLine(lastx, lasty, newx, newy);
                lastx = newx;
                lasty = newy;
                k += 2;
            }
        }
    }
    
    public int[] celgetstrokes(final String fname) {
        final String n = this.readfromfile(fname);
        if (n == null) {
            return null;
        }
        StringTokenizer st = new StringTokenizer(n, "\n");
        int npts = 0;
        int nstrokes = 0;
        int i;
        int j = i = 0;
        while (st.hasMoreTokens()) {
            final String s = st.nextToken();
            final StringTokenizer st2 = new StringTokenizer(s, " ");
            while (st2.hasMoreTokens()) {
                final String vs = st2.nextToken();
                ++i;
                ++npts;
            }
            ++nstrokes;
            ++j;
            i = 0;
        }
        final int[] buf = new int[1 + nstrokes + npts];
        boolean xp = true;
        int k;
        j = (i = (k = 0));
        st = new StringTokenizer(n, "\n");
        if (nstrokes % 2 == 1) {
            System.out.println("odd strokes");
            return null;
        }
        nstrokes /= 2;
        System.out.println("nstrokes: " + nstrokes + "/npts: " + npts);
        buf[k++] = nstrokes;
        int kstart = 0;
        int pcnt = 0;
        while (st.hasMoreTokens()) {
            final String s = st.nextToken();
            final StringTokenizer st3 = new StringTokenizer(s, " ");
            if (j % 2 == 0) {
                kstart = k++;
                xp = true;
            }
            else {
                xp = false;
            }
            while (st3.hasMoreTokens()) {
                final String vs2 = st3.nextToken();
                final int v = Integer.parseInt(vs2);
                if (xp) {
                    buf[kstart + 1 + i * 2] = v;
                }
                else {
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
            }
            else {
                pcnt = i;
            }
            ++j;
            i = 0;
        }
        return buf;
    }
}
