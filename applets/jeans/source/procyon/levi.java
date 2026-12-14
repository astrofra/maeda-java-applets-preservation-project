import java.awt.Event;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.awt.Label;
import java.awt.Image;
import java.awt.Color;
import java.util.Random;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class levi extends Applet
{
    Random ran;
    Color mycolor;
    Image redim;
    Image blueim;
    int iw;
    int ih;
    int myx;
    int myy;
    Label label1;
    
    public void init() {
        super.init();
        this.setLayout(null);
    }
    
    public Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public Color myb(final Color c, final boolean brighterp) {
        final float basetemperature = 0.6f;
        final float deviation = 0.2f;
        final float r = (float)c.getRed();
        final float g = (float)c.getBlue();
        final float b = (float)c.getGreen();
        final float b2;
        final float r2;
        final float g2 = r2 = (b2 = 0.0f);
        float per;
        if (brighterp) {
            per = basetemperature + (float)this.ran.nextGaussian() * deviation;
        }
        else {
            per = basetemperature - (float)this.ran.nextGaussian() * deviation;
        }
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public void dop(final Graphics g, final Color c, final int i, final int j, final boolean mutatep) {
        g.setColor(c);
        g.fillRect(i, j, 3, 3);
        g.setColor(this.myb(c, true));
        g.drawLine(i, j, i + 1, j);
        g.drawLine(i, j, i, j + 2);
        g.setColor(this.myb(c, false));
        g.drawLine(i + 2, j + 2, i + 2, j);
        g.drawLine(i + 2, j + 2, i + 1, j + 2);
    }
    
    public void dop2(final Graphics g, final Color c, final int i, final int j, final boolean mutatep) {
        g.setColor(this.blend(c, Color.white, 0.1f));
        g.fillRect(i, j, 3, 3);
        g.setColor(this.blend(c, Color.white, 0.5f));
        g.drawLine(i, j, i + 1, j);
        g.drawLine(i, j, i, j + 2);
        g.setColor(this.blend(c, Color.black, 0.5f));
        g.drawLine(i + 2, j + 2, i + 2, j);
        g.drawLine(i + 2, j + 2, i + 1, j + 2);
    }
    
    public void paint(final Graphics g) {
        final Rectangle bds = this.bounds();
        int k = 0;
        if (this.myx == -5) {
            this.myx = 0;
            this.myy = bds.height - 1;
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, bds.width, bds.height);
        g.setColor(Color.white);
        g.drawLine(0, this.myy, bds.width, this.myy);
        g.drawLine(this.myx, 0, this.myx, bds.height);
        for (int i = 0; i < bds.width; i += 3, ++k) {
            for (int j = 0; j < bds.height; j += 3) {
                if ((j + k) % 4 == 0) {
                    this.dop2(g, this.mycolor, i, j, true);
                }
                else {
                    final Color c = this.mycolor;
                    this.dop(g, c, i, j, true);
                }
            }
        }
        g.setColor(Color.white);
        g.drawLine(0, this.myy, bds.width, this.myy);
        g.drawLine(this.myx, 0, this.myx, bds.height);
        final float segs = 40.0f;
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * bds.width / segs);
            float hue = 1.0f - i / segs;
            if (hue > 0.999f) {
                hue = 0.999f;
            }
            g.setColor(Color.getHSBColor(hue, 1.0f, 1.0f));
            g.fillRect(left, bds.height - 3, (int)((i + 1) * bds.width / segs - left), 3);
        }
        g.setColor(Color.darkGray);
        g.drawRect(0, 0, bds.width - 1, bds.height - 1);
    }
    
    public boolean mouseDown(final Event evt, final int x, final int y) {
        final Rectangle bds = this.bounds();
        this.myx = x;
        this.myy = y;
        this.mycolor = Color.getHSBColor(x / (float)bds.width, 1.0f, y / (float)bds.height * 0.5f + 0.5f);
        this.repaint();
        return true;
    }
    
    public boolean handleEvent(final Event event) {
        return super.handleEvent(event);
    }
    
    public levi() {
        this.ran = new Random();
        this.mycolor = Color.red;
        this.myx = -5;
    }
}
