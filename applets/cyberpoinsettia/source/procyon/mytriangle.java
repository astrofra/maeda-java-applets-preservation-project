import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class mytriangle extends tg3ext
{
    public mytriangle() {
    }
    
    public void draw(final Graphics g, final int x1, final int y1, final int x2, final int y2, final float[] v) {
        super.ai.push();
        super.ai.moveto((float)x1, (float)y1);
        super.ai.lineto((float)x2, (float)y2);
        super.ai.lineto((float)(x1 - (x2 - x1)), (float)y2);
        super.ai.fill(g);
        super.ai.pop();
    }
}
