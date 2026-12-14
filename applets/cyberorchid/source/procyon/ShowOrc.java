import java.awt.Color;
import java.awt.image.ImageObserver;
import java.util.Date;
import java.awt.Rectangle;
import java.awt.Event;
import java.awt.Image;
import java.util.Vector;
import java.awt.Graphics;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class ShowOrc extends Panel
{
    Orchid ff;
    float scaling;
    int cbt;
    int cbl;
    int cbb;
    int cbr;
    int cbw;
    int cbh;
    int cbt2;
    int cbh2;
    Graphics upg;
    Graphics dng;
    Graphics curg;
    Vector clists;
    Vector curv;
    MyControl activectl;
    boolean freehandp;
    private Image offim;
    long deltaT;
    
    public ShowOrc(final Orchid f) {
        this.cbw = 0;
        this.upg = null;
        this.curg = null;
        this.curv = null;
        this.activectl = null;
        this.freehandp = false;
        this.deltaT = 0L;
        final MyControl huectl = new SliderBackColor(f);
        this.ff = f;
        final MyControl p1 = new SliderScale(f);
        final MyControl p2 = new SliderQuantity(f);
        this.offim = null;
        this.clists = new Vector();
        int i = 0;
        Vector v = new Vector();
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
    
    public boolean handleEvent(final Event e) {
        switch (e.id) {
            case 501: {
                if (e.y < this.cbh) {
                    final Rectangle ar = this.bounds();
                    if (this.ff.getVariation() != 7) {
                        break;
                    }
                    final int i = this.ff.fhcount;
                    this.freehandp = true;
                    if (this.ff.fhcount < this.ff.fhxpts.length) {
                        final float tmp = e.x / (float)this.cbw;
                        this.ff.fhxpts[i] = 0.5f + (tmp - 0.5f) / this.ff.TreeWidthScale;
                        this.ff.fhypts[i] = e.y / (float)this.cbh;
                        ++this.ff.fhcount;
                    }
                    final Rectangle br = this.upg.getClipRect();
                    final Rectangle b2r = this.dng.getClipRect();
                    if (br.height != this.cbh || b2r.height != this.cbh2) {
                        this.repaint();
                        break;
                    }
                    this.reshoworch();
                    break;
                }
                else {
                    if (this.curg != null) {
                        final Rectangle br2 = this.dng.getClipRect();
                        if (br2.height != this.cbh2) {
                            this.repaint();
                        }
                    }
                    if (this.curv == null) {
                        break;
                    }
                    int j;
                    for (j = 0; j < this.curv.size() && !this.curv.elementAt(j).HitTest(e.x, e.y); ++j) {}
                    if (j >= this.curv.size()) {
                        break;
                    }
                    this.activectl = this.curv.elementAt(j);
                    if (this.activectl.MouseDown(this.dng, e.x, e.y)) {
                        this.reshoworch();
                        break;
                    }
                    break;
                }
                break;
            }
            case 506: {
                if (!this.freehandp && this.activectl != null && this.activectl.MouseMoved(this.dng, e.x, e.y)) {
                    this.reshoworch();
                    break;
                }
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
        final Rectangle ar = this.upg.getClipRect();
        return ar.height != this.cbh;
    }
    
    public void reshoworchupdate() {
        final Rectangle ar = this.upg.getClipRect();
        if (ar.height != this.cbh) {
            this.repaint();
        }
        else {
            this.reshoworch();
        }
    }
    
    public void reshoworch() {
        if (this.offim == null) {
            this.offim = this.createImage(this.cbw + 1, this.cbh);
        }
        final Graphics og = this.offim.getGraphics();
        Graphics g2 = this.upg;
        final Date dt1 = new Date();
        if (this.deltaT < 250L) {
            g2 = og;
        }
        this.ff.drawVariation(g2, this.ff.getVariation(), this.cbl, this.cbt, this.cbw + 1, this.cbh, 1.0f, false);
        final Date dt2 = new Date();
        this.deltaT = dt2.getTime() - dt1.getTime();
        if (g2 == og) {
            this.upg.drawImage(this.offim, 0, 0, this);
        }
    }
    
    public void updatesliders() {
        final Rectangle r = this.bounds();
        this.dng.setColor(Color.gray);
        this.dng.fillRect(this.cbl, this.cbt2, this.cbw, this.cbh2);
        this.dng.setColor(Color.lightGray);
        this.dng.drawLine(this.cbl, this.cbt2, r.width + 1, this.cbt2);
        this.dng.setColor(Color.black);
        this.dng.drawLine(this.cbl, this.cbt2 + this.cbh2 - 1, this.cbw, this.cbt2 + this.cbh2 - 1);
        final Vector v = this.clists.elementAt(this.ff.getVariation() - 1);
        this.curv = v;
        for (int i = 0; i < v.size(); ++i) {
            final MyControl ctl = v.elementAt(i);
            final int left = this.cbl + 16 + (this.cbw - 32) / 4;
            ctl.Draw(this.dng, left, this.cbt2 + 16 + 24 * i, this.cbl + this.cbw - 16 - left, 16);
        }
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        this.curg = g;
        this.cbw = r.width;
        this.cbh = (int)(this.cbw / 1.414f);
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
