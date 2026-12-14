import java.applet.Applet;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;

/** Executes the unchanged archived classes; JDK 21, no restored game dependency. */
@SuppressWarnings("removal")
public final class AnalysisFigureOracle {
    static final class Parameters extends Applet {
        @Override public String getParameter(String name) { return null; }
    }
    static final class Legacy extends game2panel {
        ArrayList<Integer> recording;
        Legacy() {
            super(new Parameters(), false, 0, true, true);
            cbw = 300; cbh = 400; cbx = 150; cby = 200;
            ff = convert_from_compressedbitschars(ffchars, 1505);
            backimg = new BufferedImage(300, 400, BufferedImage.TYPE_INT_RGB).getGraphics();
            dxtable = new int[22]; dytable = new int[22];
        }
        @Override public void sp(String s) { }
        @Override public void drawrotrect(Graphics g, int x, int y, int size, int deg) {
            if (recording != null) {
                recording.add(x); recording.add(y); recording.add(deg);
            } else {
                super.drawrotrect(g, x, y, size, deg);
            }
        }
    }
    static void emit(String name, Object value) { System.out.println(name + "=" + value); }
    static void color(ArrayList<Integer> out, Color c) {
        out.add(c.getRed()); out.add(c.getGreen()); out.add(c.getBlue());
    }
    static void prepareMove(Legacy p, int x, int y, int step, int mx, int my) {
        Arrays.fill(p.poshitp, true); Arrays.fill(p.posdonep, true);
        Arrays.fill(p.poshitt, -1000);
        p.poshitp[0] = false;
        p.posarrx[0] = x; p.posarry[0] = y; p.posarrdeg[0] = 358;
        p.dx[0] = 9; p.dy[0] = -5; p.possz = 20;
        p.curt = step; p.lastupdatet = 0; p.gamestartt = 0;
        p.mx = mx; p.my = my; p.catchrad = 11; p.nhit = 0; p.keyd = 0;
    }
    public static void main(String[] args) {
        Legacy p = new Legacy();
        long seed = Long.parseLong(args[0]);
        Graphics g = new BufferedImage(300, 400, BufferedImage.TYPE_INT_RGB).getGraphics();
        emit("song", Arrays.toString(p.sakurasong));
        emit("font", Arrays.toString(p.ff));
        ArrayList<Integer> out = new ArrayList<>();
        for (int size : new int[]{9, 6}) {
            for (float angle : new float[]{0, 1, (float)(Math.cos(1000) * Math.PI / 3000)}) {
                p.posc = 0; p.buildpetalpositions(150, 200, size, angle);
                for (int i = 0; i < 120; i++) {
                    out.add(p.posarrx[i]); out.add(p.posarry[i]); out.add(p.posarrdeg[i]);
                }
            }
        }
        emit("flowers", out);
        out = new ArrayList<>();
        for (int size : new int[]{5, 20}) {
            for (int angle = 0; angle < 360; angle++) {
                p.drawrotrect(g, 150, 200, size, angle);
                for (int i = 0; i < 4; i++) { out.add(p.xs[i]); out.add(p.ys[i]); }
            }
        }
        emit("vertices", out);
        p.posc = 0; p.buildpetalpositions(150, 200, 9, 0);
        java.util.Random rng = new java.util.Random(seed + 1);
        for (int i = 0; i < 120; i++) {
            p.postargx[i] = (int)(rng.nextFloat() * 300f);
            p.postargy[i] = (int)(rng.nextFloat() * 400f);
            p.postargdeg[i] = (int)(rng.nextFloat() * 360f);
            p.postargcol[i] = p.posarrcol[i] = p.pinks[i % 24];
        }
        p.recording = new ArrayList<>();
        for (int t : new int[]{0, 1, 250, 500, 999, 1000}) p.warppetals(g, t, 1000);
        emit("warps", p.recording); p.recording = null;
        out = new ArrayList<>();
        for (int t : new int[]{0, 10, 125, 250, 375, 499, 500})
            color(out, p.blend(p.babyblue, p.curscol, (float)t / 500f));
        emit("fade", out);
        p.buildbackimsetup();
        emit("radii", Arrays.toString(p.backrads));
        out = new ArrayList<>(); for (Color c : p.backcols) color(out, c);
        emit("ring_colors", out);
        p.nigorop = false; p.ran.setSeed(seed); p.dogameinits();
        out = new ArrayList<>(); for (Color c : p.pinks) color(out, c);
        emit("random_pinks", out);
        p.nigorop = true;
        out = new ArrayList<>();
        for (int[] state : new int[][]{{291, 2, 100}, {292, 3, 100}, {2, 0, 150}, {270, 300, 350}}) {
            prepareMove(p, state[0], state[1], state[2], -1000, -1000);
            p.drawpets(g, 9);
            out.add(p.posarrx[0]); out.add(p.posarry[0]); out.add(p.posarrdeg[0]);
        }
        emit("moves", out);
        out = new ArrayList<>();
        // After motion the particle is (159,195); strict catch box excludes x=170.
        for (int mx : new int[]{159, 169, 170}) {
            prepareMove(p, 150, 200, 100, mx, 195);
            p.drawpets(g, 9);
            out.add(p.poshitp[0] ? 1 : 0); out.add(p.nhit); out.add(p.keyd);
        }
        emit("captures", out);
        for (int mode = 0; mode < 3; mode++) {
            BufferedImage raster = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            Graphics fg = raster.getGraphics(); fg.setColor(Color.WHITE);
            if (mode == 0) p.zdrawc(fg, 20, 60, '6', 4);
            if (mode == 1) p.zdrawc2(fg, 20, 60, '6', 4);
            if (mode == 2) p.zdrawcV(fg, 20, 60, '6', 4);
            out = new ArrayList<>();
            for (int y = 0; y < 100; y++) for (int x = 0; x < 100; x++)
                if ((raster.getRGB(x, y) & 0xFFFFFF) != 0) { out.add(x); out.add(y); }
            emit("glyph_" + mode, out); fg.dispose();
        }
        g.dispose(); p.backimg.dispose();
    }
}
