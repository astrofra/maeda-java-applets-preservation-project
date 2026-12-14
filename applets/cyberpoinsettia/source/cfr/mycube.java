/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

class mycube
extends tg3ext {
    threed d;
    int speed = (int)(Math.random() * 10.0) + 5;
    float rota;
    float rotb;
    float rotc;

    public mycube(threed a) {
        this.d = a;
    }

    public void draw(Graphics g, int x1, int y1, int x2, int y2, float[] v) {
        float[][] pts = new float[][]{{1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f, 1.0f}, {1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f, 1.0f}};
        float[][] ptbuf = new float[][]{{1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f, 1.0f}, {1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f, 1.0f}};
        int[][] faces = new int[][]{{4, 0, 3, 2, 1}, {4, 4, 5, 6, 7}, {4, 0, 4, 7, 3}, {4, 3, 7, 6, 2}, {4, 2, 6, 5, 1}, {4, 1, 5, 4, 0}};
        this.d.push();
        this.d.translate(x1, y1, 0.0f);
        this.d.scale(y2, y2, y2);
        this.d.rotaterad(v[0], v[1], v[2]);
        float rad = (float)((double)(System.currentTimeMillis() % 10000L) * Math.PI * 2.0) / 10000.0f;
        this.d.rotaterad(rad, 0.0f, 0.0f);
        this.d.xformpts(8, pts, ptbuf);
        this.d.outlinefaces(g, 6, faces, ptbuf);
        this.d.pop();
    }
}
