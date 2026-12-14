import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

public class GsOT
{
    public Graphics g;
    public int mx;
    public int my;
    public boolean mb;
    
    public GsOT(final Graphics _g) {
        this.g = _g;
    }
    
    public void set(final int x, final int y, final boolean b) {
        this.mx = x;
        this.my = y;
        this.mb = b;
    }
}
