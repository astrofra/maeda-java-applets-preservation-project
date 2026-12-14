/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Graphics;

public class GsOT {
    public Graphics g;
    public int mx;
    public int my;
    public boolean mb;

    public GsOT(Graphics _g) {
        this.g = _g;
    }

    public void set(int x, int y, boolean b) {
        this.mx = x;
        this.my = y;
        this.mb = b;
    }
}

