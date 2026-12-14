import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class OrPanel extends Panel
{
    Orchid ff;
    Graphics myg;
    boolean inhuep;
    boolean inshapep;
    Rectangle cachebds;
    float minshapeval;
    private Image offScreenImage;
    
    public OrPanel(final Orchid f) {
        this.inhuep = false;
        this.inshapep = false;
        this.minshapeval = 0.3f;
        this.offScreenImage = null;
        this.ff = f;
        this.myg = null;
    }
    
    public void paramschanged() {
        final Rectangle r = this.bounds();
        if (this.offScreenImage == null) {
            this.offScreenImage = this.createImage(r.width - 16, r.height - 16);
        }
        final Graphics offScreenGraphic = this.offScreenImage.getGraphics();
        offScreenGraphic.setColor(Color.black);
        offScreenGraphic.fillRect(0, 0, r.width - 16, r.height - 16);
        this.ff.drawCenteredVanilla(offScreenGraphic, 0, 0, r.width, r.height, 1.1f);
        this.myg.drawImage(this.offScreenImage, 0, 0, this);
    }
    
    public void shapechanging() {
        final Rectangle r = this.bounds();
        this.myg.setColor(Color.black);
        this.myg.fillRect(0, 0, r.width - 16, r.height - 16);
        this.myg.setColor(Color.white);
        this.myg.setXORMode(Color.white);
        this.ff.drawCenteredVanillaSkeleton(this.myg, 0, 0, r.width, r.height, 1.1f);
        this.myg.setPaintMode();
    }
    
    public void huechanging() {
        final Rectangle r = this.bounds();
        this.ff.drawCenteredVanillaStroke(this.myg, 0, 0, r.width, r.height, 1.1f);
    }
    
    public void dohuethumb(final Graphics g, final float v, final boolean erasep) {
        final int xval = (int)((this.cachebds.width - 16 - 8) * v);
        if (erasep) {
            g.setColor(Color.darkGray);
            g.fillRect(xval + 1, this.cachebds.height - 16 + 1, 6, 6);
        }
        else {
            g.setColor(Color.white);
            g.fillOval(xval + 1, this.cachebds.height - 16 + 1, 6, 6);
            g.setColor(Color.gray);
            g.drawOval(xval + 1, this.cachebds.height - 16 + 1, 5, 5);
        }
    }
    
    public void drawhueslider(final Graphics g) {
        final float segs = 40.0f;
        g.setColor(Color.darkGray);
        g.fillRect(0, this.cachebds.height - 16, this.cachebds.width, 8);
        for (int i = 0; i < (int)segs; ++i) {
            final int left = (int)(i * (this.cachebds.width - 16) / segs);
            g.setColor(Color.getHSBColor(i / segs, 1.0f, 1.0f));
            g.fillRect(left, this.cachebds.height - 8, (int)((i + 1) * (this.cachebds.width - 16) / segs - left), 8);
            this.dohuethumb(g, this.ff.myhue, false);
        }
    }
    
    public void doshapethumb(final Graphics g, final float v, final boolean erasep) {
        final int yval = (int)((this.cachebds.height - 16 - 8) * (1.0f - (v - this.minshapeval) / (1.0f - this.minshapeval)));
        if (erasep) {
            g.setColor(Color.darkGray);
            g.fillRect(this.cachebds.width - 16, yval, 8, 8);
        }
        else {
            g.setColor(Color.white);
            g.fillOval(this.cachebds.width - 16 + 1, yval + 1, 6, 6);
            g.setColor(Color.gray);
            g.drawOval(this.cachebds.width - 16 + 1, yval + 1, 5, 5);
        }
    }
    
    public void drawshapeslider(final Graphics g) {
        final float segs = 7.0f;
        g.setColor(Color.gray);
        g.fillRect(this.cachebds.width - 8, 0, 8, this.cachebds.height);
        g.setColor(Color.darkGray);
        g.fillRect(this.cachebds.width - 16, 0, 8, this.cachebds.height);
        g.setColor(Color.white);
        for (int i = 0; i < (int)segs; ++i) {
            int top = (int)(i * (this.cachebds.height - 16) / segs);
            if (i == 0) {
                ++top;
            }
            g.fillRect(this.cachebds.width - 8 + i + 1, top, 8 - i, (int)((i + 1) * (this.cachebds.height - 16) / segs - top));
        }
        this.doshapethumb(g, this.ff.myshape, false);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        this.cachebds = r;
        if (this.myg != null) {
            this.myg.dispose();
        }
        this.myg = g.create();
        this.drawhueslider(g);
        this.drawshapeslider(g);
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width - 16, r.height - 16);
        this.ff.drawCenteredVanilla(g, 0, 0, r.width, r.height, 1.1f);
        g.setColor(Color.black);
        g.fillRect(r.width - 16, r.height - 16, 17, 17);
    }
    
    public boolean handleEvent(final Event e) {
        final Rectangle r = this.bounds();
        this.cachebds = r;
        final Rectangle gr;
        switch (e.id) {
            case 501:
                Label_0166: {
                    if (e.y > r.height - 16 - 8 && e.x < r.width - 16) {
                        this.inhuep = true;
                    }
                    else if (e.x > r.width - 16 - 8 && e.y < r.height - 16) {
                        this.inshapep = true;
                    }
                    if (!this.inshapep && !this.inhuep) {
                        break Label_0166;
                    }
                    gr = this.myg.getClipRect();
                    if (gr.height != r.height) {
                        this.repaint();
                    }
                    break Label_0166;
                }
            case 506: {
                if (this.inhuep) {
                    float val = e.x / (float)(r.width - 16);
                    if (val < 0.0f) {
                        val = 0.0f;
                    }
                    if (val > 1.0f) {
                        val = 0.999999f;
                    }
                    if (this.ff.myhue != val) {
                        this.dohuethumb(this.myg, this.ff.myhue, true);
                        this.ff.setHue(val);
                        this.dohuethumb(this.myg, this.ff.myhue, false);
                        this.paramschanged();
                        break;
                    }
                    break;
                }
                else {
                    if (!this.inshapep) {
                        break;
                    }
                    float val = (r.height - e.y - 16) * (1.0f - this.minshapeval) / (r.height - 16) + this.minshapeval;
                    if (val > 1.0f) {
                        val = 1.0f;
                    }
                    if (val < this.minshapeval) {
                        val = this.minshapeval;
                    }
                    if (this.ff.myshape != val) {
                        this.doshapethumb(this.myg, this.ff.myshape, true);
                        this.ff.setShape(val);
                        this.doshapethumb(this.myg, this.ff.myshape, false);
                        this.paramschanged();
                        break;
                    }
                    break;
                }
                break;
            }
            case 502: {
                if (this.inhuep || this.inshapep) {
                    this.paramschanged();
                }
                final boolean b = false;
                this.inshapep = b;
                this.inhuep = b;
                break;
            }
        }
        return true;
    }
}
