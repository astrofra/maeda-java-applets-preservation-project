/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;

class MyControl {
    Rectangle bds;
    Orchid f;
    float curval;
    String title;

    public MyControl(Orchid ff) {
        this.f = ff;
        this.title = "Unknown:";
    }

    public void DrawLabel(Graphics gr, int x, int y, int w, int h) {
        Font f = new Font("System", 0, 9);
        gr.setColor(Color.white);
        gr.setFont(f);
        gr.drawString(this.title, x - gr.getFontMetrics().stringWidth(this.title) - 4, y + h - 5);
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
    }

    public float calcval(int x, int y) {
        float v = (float)(x - this.bds.x) / (float)this.bds.width;
        if (v < 0.0f) {
            v = 0.0f;
        }
        if (v > 1.0f) {
            v = 1.0f;
        }
        return v;
    }

    public boolean HitTest(int x, int y) {
        return x >= this.bds.x - 4 && x - this.bds.x < this.bds.width + 4 && y >= this.bds.y - 8 && y - this.bds.y < this.bds.height + 2;
    }

    public void dochange(Graphics gr, float val) {
    }

    public boolean MouseDown(Graphics gr, int x, int y) {
        float newval = this.calcval(x, y);
        if (newval != this.curval) {
            this.drawthumb(gr, this.curval, true);
            this.curval = newval;
            this.drawthumb(gr, this.curval, false);
            this.dochange(gr, this.curval);
            return true;
        }
        return false;
    }

    public boolean MouseMoved(Graphics gr, int x, int y) {
        float newval = this.calcval(x, y);
        if (newval != this.curval) {
            this.drawthumb(gr, this.curval, true);
            this.curval = newval;
            this.drawthumb(gr, this.curval, false);
            this.dochange(gr, this.curval);
            return true;
        }
        return false;
    }

    public boolean MouseUp(Graphics gr, int x, int y) {
        return false;
    }

    public void drawthumb(Graphics g, float val, boolean erasep) {
        int xval = (int)((float)(this.bds.width - 8) * val) + this.bds.x;
        if (erasep) {
            g.setColor(Color.darkGray);
            g.fillRect(xval, this.bds.y, 8, 8);
        } else {
            g.setColor(Color.white);
            g.fillOval(xval + 1, this.bds.y + 1, 6, 6);
            g.setColor(Color.gray);
            g.drawOval(xval + 1, this.bds.y + 1, 5, 5);
        }
    }
}

