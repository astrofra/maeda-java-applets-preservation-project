/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;

class CyberEraser
extends MyControl {
    public CyberEraser(Orchid ff) {
        super(ff);
        this.curval = 0.0f;
        this.title = "Erase All";
    }

    public void DrawLabel(Graphics gr, int x, int y, int w, int h) {
        Font f = new Font("System", 0, 9);
        gr.setColor(Color.white);
        gr.setFont(f);
        gr.drawString(this.title, x + w / 2 - gr.getFontMetrics().stringWidth(this.title) / 2, y + h - 5);
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, h);
        this.bds = new Rectangle(x, y, w, h);
        this.DrawLabel(gr, x, y, w, h);
    }

    public boolean MouseDown(Graphics gr, int x, int y) {
        gr.setColor(Color.lightGray);
        gr.fillRect(this.bds.x, this.bds.y, this.bds.width, this.bds.height);
        this.DrawLabel(gr, this.bds.x, this.bds.y, this.bds.width, this.bds.height);
        return false;
    }

    public boolean MouseUp(Graphics gr, int x, int y) {
        gr.setColor(Color.darkGray);
        gr.fillRect(this.bds.x, this.bds.y, this.bds.width, this.bds.height);
        this.DrawLabel(gr, this.bds.x, this.bds.y, this.bds.width, this.bds.height);
        if (this.f.fhcount != 0) {
            this.f.fhcount = 0;
            return true;
        }
        return false;
    }

    public boolean MouseMoved(Graphics gr, int x, int y) {
        return false;
    }
}

