import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class mycube extends tg3ext
{
    threed d;
    int speed;
    float rota;
    float rotb;
    float rotc;
    
    public mycube(final threed a) {
        this.speed = (int)(Math.random() * 10.0) + 5;
        this.d = a;
    }
    
    public void draw(final Graphics g, final int x1, final int y1, final int x2, final int y2, final float[] v) {
        final float[][] pts = { { 1.0f, 1.0f, -1.0f, 1.0f }, { 1.0f, -1.0f, -1.0f, 1.0f }, { -1.0f, -1.0f, -1.0f, 1.0f }, { -1.0f, 1.0f, -1.0f, 1.0f }, { 1.0f, 1.0f, 1.0f, 1.0f }, { 1.0f, -1.0f, 1.0f, 1.0f }, { -1.0f, -1.0f, 1.0f, 1.0f }, { -1.0f, 1.0f, 1.0f, 1.0f } };
        final float[][] ptbuf = { { 1.0f, 1.0f, -1.0f, 1.0f }, { 1.0f, -1.0f, -1.0f, 1.0f }, { -1.0f, -1.0f, -1.0f, 1.0f }, { -1.0f, 1.0f, -1.0f, 1.0f }, { 1.0f, 1.0f, 1.0f, 1.0f }, { 1.0f, -1.0f, 1.0f, 1.0f }, { -1.0f, -1.0f, 1.0f, 1.0f }, { -1.0f, 1.0f, 1.0f, 1.0f } };
        final int[][] faces = { { 4, 0, 3, 2, 1 }, { 4, 4, 5, 6, 7 }, { 4, 0, 4, 7, 3 }, { 4, 3, 7, 6, 2 }, { 4, 2, 6, 5, 1 }, { 4, 1, 5, 4, 0 } };
        this.d.push();
        this.d.translate((float)x1, (float)y1, 0.0f);
        this.d.scale((float)y2, (float)y2, (float)y2);
        this.d.rotaterad(v[0], v[1], v[2]);
        final float rad = (float)(System.currentTimeMillis() % 10000L * 3.141592653589793 * 2.0) / 10000.0f;
        this.d.rotaterad(rad, 0.0f, 0.0f);
        this.d.xformpts(8, pts, ptbuf);
        this.d.outlinefaces(g, 6, faces, ptbuf);
        this.d.pop();
    }
}
