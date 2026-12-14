/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Font;
import java.awt.Graphics;

class tg3ext {
    Ctm ai;
    Graphics myg;
    Applet app;
    IdlePanel2 myp;
    public Font myf;

    public void init(Ctm iai, Applet iapp, IdlePanel2 imyp, Graphics imyg, Font imyf) {
        this.app = iapp;
        this.ai = iai;
        this.myp = imyp;
        this.myg = imyg;
        this.myf = imyf;
    }

    public void draw(Graphics g, int x1, int y1, int x2, int y2, float[] v) {
        g.drawLine(x1, y1, x2, y2);
    }

    tg3ext() {
    }
}
