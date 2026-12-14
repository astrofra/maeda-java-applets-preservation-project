/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class mytriangle
extends tg3ext {
    public void draw(Graphics g, int x1, int y1, int x2, int y2, float[] v) {
        this.ai.push();
        this.ai.moveto(x1, y1);
        this.ai.lineto(x2, y2);
        this.ai.lineto(x1 - (x2 - x1), y2);
        this.ai.fill(g);
        this.ai.pop();
    }
}
