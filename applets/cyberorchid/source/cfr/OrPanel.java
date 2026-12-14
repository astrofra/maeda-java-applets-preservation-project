/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.Rectangle;

class OrPanel
extends Panel {
    Orchid ff;
    Graphics myg;
    boolean inhuep = false;
    boolean inshapep = false;
    Rectangle cachebds;
    float minshapeval = 0.3f;
    private Image offScreenImage = null;

    public OrPanel(Orchid f) {
        this.ff = f;
        this.myg = null;
    }

    public void paramschanged() {
        Rectangle r = this.bounds();
        if (this.offScreenImage == null) {
            this.offScreenImage = this.createImage(r.width - 16, r.height - 16);
        }
        Graphics offScreenGraphic = this.offScreenImage.getGraphics();
        offScreenGraphic.setColor(Color.black);
        offScreenGraphic.fillRect(0, 0, r.width - 16, r.height - 16);
        this.ff.drawCenteredVanilla(offScreenGraphic, 0, 0, r.width, r.height, 1.1f);
        this.myg.drawImage(this.offScreenImage, 0, 0, this);
    }

    public void shapechanging() {
        Rectangle r = this.bounds();
        this.myg.setColor(Color.black);
        this.myg.fillRect(0, 0, r.width - 16, r.height - 16);
        this.myg.setColor(Color.white);
        this.myg.setXORMode(Color.white);
        this.ff.drawCenteredVanillaSkeleton(this.myg, 0, 0, r.width, r.height, 1.1f);
        this.myg.setPaintMode();
    }

    public void huechanging() {
        Rectangle r = this.bounds();
        this.ff.drawCenteredVanillaStroke(this.myg, 0, 0, r.width, r.height, 1.1f);
    }

    public void dohuethumb(Graphics g, float v, boolean erasep) {
        int xval = (int)((float)(this.cachebds.width - 16 - 8) * v);
        if (erasep) {
            g.setColor(Color.darkGray);
            g.fillRect(xval + 1, this.cachebds.height - 16 + 1, 6, 6);
        } else {
            g.setColor(Color.white);
            g.fillOval(xval + 1, this.cachebds.height - 16 + 1, 6, 6);
            g.setColor(Color.gray);
            g.drawOval(xval + 1, this.cachebds.height - 16 + 1, 5, 5);
        }
    }

    public void drawhueslider(Graphics g) {
        float segs = 40.0f;
        g.setColor(Color.darkGray);
        g.fillRect(0, this.cachebds.height - 16, this.cachebds.width, 8);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * (this.cachebds.width - 16)) / segs);
            g.setColor(Color.getHSBColor((float)i / segs, 1.0f, 1.0f));
            g.fillRect(left, this.cachebds.height - 8, (int)((float)((i + 1) * (this.cachebds.width - 16)) / segs - (float)left), 8);
            this.dohuethumb(g, this.ff.myhue, false);
            ++i;
        }
    }

    public void doshapethumb(Graphics g, float v, boolean erasep) {
        int yval = (int)((float)(this.cachebds.height - 16 - 8) * (1.0f - (v - this.minshapeval) / (1.0f - this.minshapeval)));
        if (erasep) {
            g.setColor(Color.darkGray);
            g.fillRect(this.cachebds.width - 16, yval, 8, 8);
        } else {
            g.setColor(Color.white);
            g.fillOval(this.cachebds.width - 16 + 1, yval + 1, 6, 6);
            g.setColor(Color.gray);
            g.drawOval(this.cachebds.width - 16 + 1, yval + 1, 5, 5);
        }
    }

    public void drawshapeslider(Graphics g) {
        float segs = 7.0f;
        g.setColor(Color.gray);
        g.fillRect(this.cachebds.width - 8, 0, 8, this.cachebds.height);
        g.setColor(Color.darkGray);
        g.fillRect(this.cachebds.width - 16, 0, 8, this.cachebds.height);
        g.setColor(Color.white);
        int i = 0;
        while (i < (int)segs) {
            int top = (int)((float)(i * (this.cachebds.height - 16)) / segs);
            if (i == 0) {
                ++top;
            }
            g.fillRect(this.cachebds.width - 8 + i + 1, top, 8 - i, (int)((float)((i + 1) * (this.cachebds.height - 16)) / segs - (float)top));
            ++i;
        }
        this.doshapethumb(g, this.ff.myshape, false);
    }

    public void paint(Graphics g) {
        Rectangle r;
        this.cachebds = r = this.bounds();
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

    public boolean handleEvent(Event e) {
        Rectangle r;
        this.cachebds = r = this.bounds();
        switch (e.id) {
            case 501: {
                if (e.y > r.height - 16 - 8 && e.x < r.width - 16) {
                    this.inhuep = true;
                } else if (e.x > r.width - 16 - 8 && e.y < r.height - 16) {
                    this.inshapep = true;
                }
                if (this.inshapep || this.inhuep) {
                    Rectangle gr = this.myg.getClipRect();
                    if (gr.height != r.height) {
                        this.repaint();
                    }
                }
            }
            case 506: {
                if (this.inhuep) {
                    float val = (float)e.x / (float)(r.width - 16);
                    if (val < 0.0f) {
                        val = 0.0f;
                    }
                    if (val > 1.0f) {
                        val = 0.999999f;
                    }
                    if (this.ff.myhue == val) break;
                    this.dohuethumb(this.myg, this.ff.myhue, true);
                    this.ff.setHue(val);
                    this.dohuethumb(this.myg, this.ff.myhue, false);
                    this.paramschanged();
                    break;
                }
                if (!this.inshapep) break;
                float val = (float)(r.height - e.y - 16) * (1.0f - this.minshapeval) / (float)(r.height - 16) + this.minshapeval;
                if (val > 1.0f) {
                    val = 1.0f;
                }
                if (val < this.minshapeval) {
                    val = this.minshapeval;
                }
                if (this.ff.myshape == val) break;
                this.doshapethumb(this.myg, this.ff.myshape, true);
                this.ff.setShape(val);
                this.doshapethumb(this.myg, this.ff.myshape, false);
                this.paramschanged();
                break;
            }
            case 502: {
                if (this.inhuep || this.inshapep) {
                    this.paramschanged();
                }
                this.inshapep = false;
                this.inhuep = false;
                break;
            }
        }
        return true;
    }
}

