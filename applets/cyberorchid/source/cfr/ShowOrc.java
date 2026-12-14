/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;
import java.awt.Rectangle;
import java.util.Date;
import java.util.Vector;

class ShowOrc
extends Panel {
    Orchid ff;
    float scaling;
    int cbt;
    int cbl;
    int cbb;
    int cbr;
    int cbw = 0;
    int cbh;
    int cbt2;
    int cbh2;
    Graphics upg = null;
    Graphics dng;
    Graphics curg = null;
    Vector clists;
    Vector curv = null;
    MyControl activectl = null;
    boolean freehandp = false;
    private Image offim;
    long deltaT = 0L;

    public ShowOrc(Orchid f) {
        SliderBackColor huectl = new SliderBackColor(f);
        this.ff = f;
        SliderScale p1 = new SliderScale(f);
        SliderQuantity p2 = new SliderQuantity(f);
        this.offim = null;
        this.clists = new Vector();
        int i = 0;
        Vector<MyControl> v = new Vector<MyControl>();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderPlainScale(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderArrxQty(f));
        v.addElement(new SliderArryQty(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderCloudQty(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderRotQty(f));
        v.addElement(new SliderRotOrient(f));
        v.addElement(new SliderRotScale(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderBurstBaseScale(f));
        v.addElement(new SliderBurstMaxScale(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderRotBaseScale(f));
        v.addElement(new SliderRotMaxScale(f));
        this.clists.addElement(v);
        v = new Vector();
        ++i;
        v.addElement(huectl);
        v.addElement(new SliderFreehBaseScale(f));
        v.addElement(new SliderTreeWidth(f));
        v.addElement(new CyberEraser(f));
        this.clists.addElement(v);
    }

    public boolean handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                if (e.y < this.cbh) {
                    Rectangle ar = this.bounds();
                    if (this.ff.getVariation() != 7) break;
                    int i = this.ff.fhcount;
                    this.freehandp = true;
                    if (this.ff.fhcount < this.ff.fhxpts.length) {
                        float tmp = (float)e.x / (float)this.cbw;
                        this.ff.fhxpts[i] = 0.5f + (tmp - 0.5f) / this.ff.TreeWidthScale;
                        this.ff.fhypts[i] = (float)e.y / (float)this.cbh;
                        ++this.ff.fhcount;
                    }
                    Rectangle br = this.upg.getClipRect();
                    Rectangle b2r = this.dng.getClipRect();
                    if (br.height != this.cbh || b2r.height != this.cbh2) {
                        this.repaint();
                        break;
                    }
                    this.reshoworch();
                    break;
                }
                if (this.curg != null) {
                    Rectangle br = this.dng.getClipRect();
                    if (br.height != this.cbh2) {
                        this.repaint();
                    }
                }
                if (this.curv == null) break;
                int i = 0;
                while (i < this.curv.size()) {
                    if (((MyControl)this.curv.elementAt(i)).HitTest(e.x, e.y)) break;
                    ++i;
                }
                if (i >= this.curv.size()) break;
                this.activectl = (MyControl)this.curv.elementAt(i);
                if (!this.activectl.MouseDown(this.dng, e.x, e.y)) break;
                this.reshoworch();
                break;
            }
            case 506: {
                if (this.freehandp || this.activectl == null || !this.activectl.MouseMoved(this.dng, e.x, e.y)) break;
                this.reshoworch();
                break;
            }
            case 502: {
                if (this.freehandp) {
                    this.ff.fhdrawrecentp = true;
                    this.reshoworch();
                }
                if (this.activectl != null && this.activectl.MouseUp(this.dng, e.x, e.y)) {
                    this.reshoworch();
                }
                this.activectl = null;
                this.freehandp = false;
                break;
            }
        }
        return true;
    }

    public boolean displaymessedup() {
        Rectangle ar = this.upg.getClipRect();
        return ar.height != this.cbh;
    }

    public void reshoworchupdate() {
        Rectangle ar = this.upg.getClipRect();
        if (ar.height != this.cbh) {
            this.repaint();
        } else {
            this.reshoworch();
        }
    }

    public void reshoworch() {
        if (this.offim == null) {
            this.offim = this.createImage(this.cbw + 1, this.cbh);
        }
        Graphics og = this.offim.getGraphics();
        Graphics g2 = this.upg;
        Date dt1 = new Date();
        if (this.deltaT < 250L) {
            g2 = og;
        }
        this.ff.drawVariation(g2, this.ff.getVariation(), this.cbl, this.cbt, this.cbw + 1, this.cbh, 1.0f, false);
        Date dt2 = new Date();
        this.deltaT = dt2.getTime() - dt1.getTime();
        if (g2 == og) {
            this.upg.drawImage(this.offim, 0, 0, this);
        }
    }

    public void updatesliders() {
        Vector v;
        Rectangle r = this.bounds();
        this.dng.setColor(Color.gray);
        this.dng.fillRect(this.cbl, this.cbt2, this.cbw, this.cbh2);
        this.dng.setColor(Color.lightGray);
        this.dng.drawLine(this.cbl, this.cbt2, r.width + 1, this.cbt2);
        this.dng.setColor(Color.black);
        this.dng.drawLine(this.cbl, this.cbt2 + this.cbh2 - 1, this.cbw, this.cbt2 + this.cbh2 - 1);
        this.curv = v = (Vector)this.clists.elementAt(this.ff.getVariation() - 1);
        int i = 0;
        while (i < v.size()) {
            MyControl ctl = (MyControl)v.elementAt(i);
            int left = this.cbl + 16 + (this.cbw - 32) / 4;
            ctl.Draw(this.dng, left, this.cbt2 + 16 + 24 * i, this.cbl + this.cbw - 16 - left, 16);
            ++i;
        }
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        this.curg = g;
        this.cbw = r.width;
        this.cbh = (int)((float)this.cbw / 1.414f);
        this.cbl = 0;
        this.cbt = 0;
        this.cbt2 = this.cbt + this.cbh;
        this.cbh2 = r.height - this.cbh;
        if (this.upg != null) {
            this.upg.dispose();
        }
        if (this.dng != null) {
            this.dng.dispose();
        }
        this.upg = g.create();
        this.dng = g.create();
        this.upg.clipRect(this.cbl, this.cbt, this.cbw + 1, this.cbh);
        this.dng.clipRect(this.cbl, this.cbt2, this.cbw + 1, this.cbh2);
        this.reshoworch();
        this.updatesliders();
    }
}

