import java.awt.Polygon;
import java.awt.Color;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class Visuals
{
    Ctm ai;
    int[] lf;
    int[] lf2;
    int[] lf3;
    
    public Visuals(final Ctm a) {
        this.lf = new int[] { 0, 0, 38, -23, 94, -23, 138, 3, 160, 50, 107, 65, 65, 59, 36, 37, 21, 31, 24, 46, 48, 94, 70, 175, 51, 249, 1, 298 };
        this.lf2 = new int[] { 0, 0, -25, 0, -64, 4, -109, 20, -160, 50 };
        this.lf3 = new int[] { 0, -1, 0, 49, 0, 111, 0, 194, 0, 293 };
        this.ai = a;
    }
    
    public void flower1(final Graphics g, final Asagao a, final long ratio, final boolean finalp) {
        final double orient = ratio * 2.0 * 3.141592653589793 / 100.0 + a.rot;
        final Color mycolor = new Color(a.color);
        g.setColor(mycolor);
        final int rad = (int)(a.rad * ratio / 100L);
        g.fillOval(a.x - rad / 2, a.y - rad / 2, rad - 1, rad - 1);
        this.drawStar(g, a.x, a.y, rad / 2, orient, mycolor);
        float j = 0.6f;
        final Color b = this.blend(mycolor, Color.black, 0.8f);
        for (int i = 10; i > (finalp ? 0 : 9); --i) {
            g.setColor(this.blend(mycolor, b, i * 0.1f));
            this.drawArcs(g, a.x, a.y, rad / 2, i, 0.6f, orient);
            j += 0.04f;
        }
        if (finalp) {
            g.setColor(this.blend(mycolor, b, 0.5f));
            g.drawOval(a.x - rad / 2, a.y - rad / 2, rad - 2, rad - 2);
        }
    }
    
    public void drawStar(final Graphics g, final int xcenter, final int ycenter, final int radius, final double orient, final Color mycolor) {
        final double angle = 0.6283185307179586;
        final double[] exes = { radius * Math.cos(orient + 10.0 * angle), radius * Math.cos(orient + angle), radius * Math.cos(orient + 2.0 * angle), radius * Math.cos(orient + 3.0 * angle), radius * Math.cos(orient + 4.0 * angle), radius * Math.cos(orient + 5.0 * angle), radius * Math.cos(orient + 6.0 * angle), radius * Math.cos(orient + 7.0 * angle), radius * Math.cos(orient + 8.0 * angle), radius * Math.cos(orient + 9.0 * angle), radius * Math.cos(orient + 10.0 * angle) };
        final double[] whys = { radius * Math.sin(orient + 10.0 * angle), radius * Math.sin(orient + angle), radius * Math.sin(orient + 2.0 * angle), radius * Math.sin(orient + 3.0 * angle), radius * Math.sin(orient + 4.0 * angle), radius * Math.sin(orient + 5.0 * angle), radius * Math.sin(orient + 6.0 * angle), radius * Math.sin(orient + 7.0 * angle), radius * Math.sin(orient + 8.0 * angle), radius * Math.sin(orient + 9.0 * angle), radius * Math.sin(orient + 10.0 * angle) };
        final int pts = exes.length;
        final int[] xs = new int[pts];
        final int[] ys = new int[pts];
        float scale = 0.375f;
        for (int j = 10; j > 0; --j) {
            g.setColor(this.blend(mycolor, Color.white, j * 0.1f));
            for (int i = 0; i < pts; ++i) {
                final boolean oddp = i % 2 == 1;
                xs[i] = (int)(xcenter + exes[i] * (oddp ? scale : 1.0f));
                ys[i] = (int)(ycenter + whys[i] * (oddp ? scale : 1.0f));
            }
            scale -= 0.04f;
            final Polygon poly = new Polygon(xs, ys, pts);
            g.fillPolygon(poly);
        }
    }
    
    public void drawArcs(final Graphics g, final int xcenter, final int ycenter, final int radius, final int step, final float scale, final double orient) {
        final double angle0 = 0.6283185307179586;
        final double delta = 0.017453292519943295;
        for (int i = 0; i < 5; ++i) {
            final double angle2 = (2 * i + 1) * angle0;
            final int[] exes = { xcenter + (int)(radius * Math.cos(orient + angle2 + step * delta)), xcenter + (int)(radius * scale * Math.cos(orient + angle2)), xcenter + (int)(radius * Math.cos(orient + angle2 + (step - 1) * delta)) };
            final int[] whys = { ycenter + (int)(radius * Math.sin(orient + angle2 + step * delta)), ycenter + (int)(radius * scale * Math.sin(orient + angle2)), ycenter + (int)(radius * Math.sin(orient + angle2 + (step - 1) * delta)) };
            final int pts = exes.length;
            final Polygon poly = new Polygon(exes, whys, pts);
            g.fillPolygon(poly);
            final int[] exes2 = { xcenter + (int)(radius * Math.cos(orient + angle2 - step * delta)), xcenter + (int)(radius * scale * Math.cos(orient + angle2)), xcenter + (int)(radius * Math.cos(orient + angle2 - (step - 1) * delta)) };
            final int[] whys2 = { ycenter + (int)(radius * Math.sin(orient + angle2 - step * delta)), ycenter + (int)(radius * scale * Math.sin(orient + angle2)), ycenter + (int)(radius * Math.sin(orient + angle2 - (step - 1) * delta)) };
            final int pts2 = exes2.length;
            final Polygon poly2 = new Polygon(exes2, whys2, pts2);
            g.fillPolygon(poly2);
        }
    }
    
    public Color blend(final Color c1, final Color c2, final float per) {
        final float r1 = (float)c1.getRed();
        final float g1 = (float)c1.getGreen();
        final float b1 = (float)c1.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        final int rn = (int)(r1 * per + (1.0f - per) * r2);
        final int gn = (int)(g1 * per + (1.0f - per) * g2);
        final int bn = (int)(b1 * per + (1.0f - per) * b2);
        return new Color(rn, gn, bn);
    }
    
    public void mydrawleaf(final Graphics g, final Leaf a, final long ratio, final boolean finalp) {
        this.ai.push();
        this.ai.translate((float)a.x, (float)a.y);
        final float sc = ratio / 700.0f * a.rad / 100.0f;
        this.ai.scale(sc, sc);
        this.ai.rotate(a.rot - ratio * 15.0f / 100.0f);
        for (int i = 0; i < this.lf.length; i += 2) {
            if (i == 0) {
                this.ai.moveto((float)this.lf[i], (float)this.lf[i + 1]);
            }
            else {
                this.ai.lineto((float)this.lf[i], (float)this.lf[i + 1]);
            }
        }
        for (int i = this.lf.length - 2; i >= 0; i -= 2) {
            this.ai.lineto((float)(-this.lf[i]), (float)this.lf[i + 1]);
        }
        final Color c = new Color(a.color);
        g.setColor(c);
        if (finalp) {
            this.ai.strokeandfill(g, c.darker(), c);
        }
        else {
            this.ai.fill(g);
        }
        g.setColor(c.darker());
        for (int i = 0; i < this.lf2.length; i += 2) {
            if (i == 0) {
                this.ai.moveto((float)this.lf2[i], (float)this.lf2[i + 1]);
            }
            else {
                this.ai.lineto((float)this.lf2[i], (float)this.lf2[i + 1]);
            }
        }
        this.ai.stroke(g);
        for (int i = 0; i < this.lf2.length; i += 2) {
            if (i == 0) {
                this.ai.moveto((float)(-this.lf2[i]), (float)this.lf2[i + 1]);
            }
            else {
                this.ai.lineto((float)(-this.lf2[i]), (float)this.lf2[i + 1]);
            }
        }
        this.ai.stroke(g);
        for (int i = 0; i < this.lf3.length; i += 2) {
            if (i == 0) {
                this.ai.moveto((float)this.lf3[i], (float)this.lf3[i + 1]);
            }
            else {
                this.ai.lineto((float)this.lf3[i], (float)this.lf3[i + 1]);
            }
        }
        this.ai.stroke(g);
        this.ai.pop();
    }
    
    public void drawLeafHQ(final Graphics g, final Leaf a, final long ratio) {
        this.mydrawleaf(g, a, ratio, true);
    }
    
    public void drawAsagaoHQ(final Graphics g, final Asagao a, final long ratio) {
        this.flower1(g, a, ratio, true);
    }
    
    public void drawLeafRough(final Graphics g, final Leaf a, final long ratio) {
        this.mydrawleaf(g, a, ratio, false);
    }
    
    public void drawAsagaoRough(final Graphics g, final Asagao a, final long ratio) {
        this.flower1(g, a, ratio, false);
    }
}
