/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Polygon;

class Visuals {
    Ctm ai;
    int[] lf = new int[]{0, 0, 38, -23, 94, -23, 138, 3, 160, 50, 107, 65, 65, 59, 36, 37, 21, 31, 24, 46, 48, 94, 70, 175, 51, 249, 1, 298};
    int[] lf2 = new int[]{0, 0, -25, 0, -64, 4, -109, 20, -160, 50};
    int[] lf3 = new int[]{0, -1, 0, 49, 0, 111, 0, 194, 0, 293};

    public Visuals(Ctm a) {
        this.ai = a;
    }

    public void flower1(Graphics g, Asagao a, long ratio, boolean finalp) {
        double orient = (double)ratio * 2.0 * Math.PI / 100.0 + (double)a.rot;
        Color mycolor = new Color(a.color);
        g.setColor(mycolor);
        int rad = (int)((long)a.rad * ratio / 100L);
        g.fillOval(a.x - rad / 2, a.y - rad / 2, rad - 1, rad - 1);
        this.drawStar(g, a.x, a.y, rad / 2, orient, mycolor);
        float j = 0.6f;
        Color b = this.blend(mycolor, Color.black, 0.8f);
        int i = 10;
        while (i > (finalp ? 0 : 9)) {
            g.setColor(this.blend(mycolor, b, (float)i * 0.1f));
            this.drawArcs(g, a.x, a.y, rad / 2, i, 0.6f, orient);
            j += 0.04f;
            --i;
        }
        if (finalp) {
            g.setColor(this.blend(mycolor, b, 0.5f));
            g.drawOval(a.x - rad / 2, a.y - rad / 2, rad - 2, rad - 2);
        }
    }

    public void drawStar(Graphics g, int xcenter, int ycenter, int radius, double orient, Color mycolor) {
        double angle = 0.6283185307179586;
        double[] exes = new double[]{(double)radius * Math.cos(orient + 10.0 * angle), (double)radius * Math.cos(orient + angle), (double)radius * Math.cos(orient + 2.0 * angle), (double)radius * Math.cos(orient + 3.0 * angle), (double)radius * Math.cos(orient + 4.0 * angle), (double)radius * Math.cos(orient + 5.0 * angle), (double)radius * Math.cos(orient + 6.0 * angle), (double)radius * Math.cos(orient + 7.0 * angle), (double)radius * Math.cos(orient + 8.0 * angle), (double)radius * Math.cos(orient + 9.0 * angle), (double)radius * Math.cos(orient + 10.0 * angle)};
        double[] whys = new double[]{(double)radius * Math.sin(orient + 10.0 * angle), (double)radius * Math.sin(orient + angle), (double)radius * Math.sin(orient + 2.0 * angle), (double)radius * Math.sin(orient + 3.0 * angle), (double)radius * Math.sin(orient + 4.0 * angle), (double)radius * Math.sin(orient + 5.0 * angle), (double)radius * Math.sin(orient + 6.0 * angle), (double)radius * Math.sin(orient + 7.0 * angle), (double)radius * Math.sin(orient + 8.0 * angle), (double)radius * Math.sin(orient + 9.0 * angle), (double)radius * Math.sin(orient + 10.0 * angle)};
        int pts = exes.length;
        int[] xs = new int[pts];
        int[] ys = new int[pts];
        float scale = 0.375f;
        int j = 10;
        while (j > 0) {
            g.setColor(this.blend(mycolor, Color.white, (float)j * 0.1f));
            int i = 0;
            while (i < pts) {
                boolean oddp = i % 2 == 1;
                xs[i] = (int)((double)xcenter + exes[i] * (double)(oddp ? scale : 1.0f));
                ys[i] = (int)((double)ycenter + whys[i] * (double)(oddp ? scale : 1.0f));
                ++i;
            }
            scale -= 0.04f;
            Polygon poly = new Polygon(xs, ys, pts);
            g.fillPolygon(poly);
            --j;
        }
    }

    public void drawArcs(Graphics g, int xcenter, int ycenter, int radius, int step, float scale, double orient) {
        double angle0 = 0.6283185307179586;
        double delta = Math.PI / 180;
        int i = 0;
        while (i < 5) {
            double angle = (double)(2 * i + 1) * angle0;
            int[] exes = new int[]{xcenter + (int)((double)radius * Math.cos(orient + angle + (double)step * delta)), xcenter + (int)((double)((float)radius * scale) * Math.cos(orient + angle)), xcenter + (int)((double)radius * Math.cos(orient + angle + (double)(step - 1) * delta))};
            int[] whys = new int[]{ycenter + (int)((double)radius * Math.sin(orient + angle + (double)step * delta)), ycenter + (int)((double)((float)radius * scale) * Math.sin(orient + angle)), ycenter + (int)((double)radius * Math.sin(orient + angle + (double)(step - 1) * delta))};
            int pts = exes.length;
            Polygon poly = new Polygon(exes, whys, pts);
            g.fillPolygon(poly);
            int[] exes2 = new int[]{xcenter + (int)((double)radius * Math.cos(orient + angle - (double)step * delta)), xcenter + (int)((double)((float)radius * scale) * Math.cos(orient + angle)), xcenter + (int)((double)radius * Math.cos(orient + angle - (double)(step - 1) * delta))};
            int[] whys2 = new int[]{ycenter + (int)((double)radius * Math.sin(orient + angle - (double)step * delta)), ycenter + (int)((double)((float)radius * scale) * Math.sin(orient + angle)), ycenter + (int)((double)radius * Math.sin(orient + angle - (double)(step - 1) * delta))};
            int pts2 = exes2.length;
            Polygon poly2 = new Polygon(exes2, whys2, pts2);
            g.fillPolygon(poly2);
            ++i;
        }
    }

    public Color blend(Color c1, Color c2, float per) {
        float r1 = c1.getRed();
        float g1 = c1.getGreen();
        float b1 = c1.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r1 * per + (1.0f - per) * r2);
        int gn = (int)(g1 * per + (1.0f - per) * g2);
        int bn = (int)(b1 * per + (1.0f - per) * b2);
        return new Color(rn, gn, bn);
    }

    public void mydrawleaf(Graphics g, Leaf a, long ratio, boolean finalp) {
        this.ai.push();
        this.ai.translate(a.x, a.y);
        float sc = (float)ratio / 700.0f * (float)a.rad / 100.0f;
        this.ai.scale(sc, sc);
        this.ai.rotate(a.rot - (float)ratio * 15.0f / 100.0f);
        int i = 0;
        while (i < this.lf.length) {
            if (i == 0) {
                this.ai.moveto(this.lf[i], this.lf[i + 1]);
            } else {
                this.ai.lineto(this.lf[i], this.lf[i + 1]);
            }
            i += 2;
        }
        i = this.lf.length - 2;
        while (i >= 0) {
            this.ai.lineto(-this.lf[i], this.lf[i + 1]);
            i -= 2;
        }
        Color c = new Color(a.color);
        g.setColor(c);
        if (finalp) {
            this.ai.strokeandfill(g, c.darker(), c);
        } else {
            this.ai.fill(g);
        }
        g.setColor(c.darker());
        i = 0;
        while (i < this.lf2.length) {
            if (i == 0) {
                this.ai.moveto(this.lf2[i], this.lf2[i + 1]);
            } else {
                this.ai.lineto(this.lf2[i], this.lf2[i + 1]);
            }
            i += 2;
        }
        this.ai.stroke(g);
        i = 0;
        while (i < this.lf2.length) {
            if (i == 0) {
                this.ai.moveto(-this.lf2[i], this.lf2[i + 1]);
            } else {
                this.ai.lineto(-this.lf2[i], this.lf2[i + 1]);
            }
            i += 2;
        }
        this.ai.stroke(g);
        i = 0;
        while (i < this.lf3.length) {
            if (i == 0) {
                this.ai.moveto(this.lf3[i], this.lf3[i + 1]);
            } else {
                this.ai.lineto(this.lf3[i], this.lf3[i + 1]);
            }
            i += 2;
        }
        this.ai.stroke(g);
        this.ai.pop();
    }

    public void drawLeafHQ(Graphics g, Leaf a, long ratio) {
        this.mydrawleaf(g, a, ratio, true);
    }

    public void drawAsagaoHQ(Graphics g, Asagao a, long ratio) {
        this.flower1(g, a, ratio, true);
    }

    public void drawLeafRough(Graphics g, Leaf a, long ratio) {
        this.mydrawleaf(g, a, ratio, false);
    }

    public void drawAsagaoRough(Graphics g, Asagao a, long ratio) {
        this.flower1(g, a, ratio, false);
    }
}
