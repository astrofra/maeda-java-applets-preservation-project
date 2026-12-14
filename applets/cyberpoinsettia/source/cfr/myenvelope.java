/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class myenvelope
extends tg3ext {
    public void draw(Graphics g, int x1, int y1, int x2, int y2, float[] v) {
        this.ai.push();
        this.ai.translate(x1, y1);
        this.ai.rotate(15.0f);
        this.ai.translate(-x1, -y1);
        this.ai.moveto(x1 - x2, y1 - y2);
        this.ai.lineto(x1 - x2, y1 + y2);
        this.ai.lineto(x1 + x2, y1 + y2);
        this.ai.lineto(x1 + x2, y1 - y2);
        this.ai.lineto(x1 - x2, y1 - y2);
        this.ai.lineto(x1 - x2, y1 - y2);
        this.ai.lineto(x1, (float)y1 + (float)y2 * 0.25f);
        this.ai.lineto(x1 + x2, y1 - y2);
        this.ai.stroke(g);
        this.ai.pop();
    }
}
