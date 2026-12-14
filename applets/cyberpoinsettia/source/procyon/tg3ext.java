import java.awt.Font;
import java.applet.Applet;
import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class tg3ext
{
    Ctm ai;
    Graphics myg;
    Applet app;
    IdlePanel2 myp;
    public Font myf;
    
    public void init(final Ctm iai, final Applet iapp, final IdlePanel2 imyp, final Graphics imyg, final Font imyf) {
        this.app = iapp;
        this.ai = iai;
        this.myp = imyp;
        this.myg = imyg;
        this.myf = imyf;
    }
    
    public void draw(final Graphics g, final int x1, final int y1, final int x2, final int y2, final float[] v) {
        g.drawLine(x1, y1, x2, y2);
    }
}
