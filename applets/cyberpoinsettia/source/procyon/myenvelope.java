import java.awt.Graphics;

// 
// Decompiled by Procyon v0.6.0
// 

class myenvelope extends tg3ext
{
    public myenvelope() {
    }
    
    public void draw(final Graphics g, final int x1, final int y1, final int x2, final int y2, final float[] v) {
        super.ai.push();
        super.ai.translate((float)x1, (float)y1);
        super.ai.rotate(15.0f);
        super.ai.translate((float)(-x1), (float)(-y1));
        super.ai.moveto((float)(x1 - x2), (float)(y1 - y2));
        super.ai.lineto((float)(x1 - x2), (float)(y1 + y2));
        super.ai.lineto((float)(x1 + x2), (float)(y1 + y2));
        super.ai.lineto((float)(x1 + x2), (float)(y1 - y2));
        super.ai.lineto((float)(x1 - x2), (float)(y1 - y2));
        super.ai.lineto((float)(x1 - x2), (float)(y1 - y2));
        super.ai.lineto((float)x1, y1 + y2 * 0.25f);
        super.ai.lineto((float)(x1 + x2), (float)(y1 - y2));
        super.ai.stroke(g);
        super.ai.pop();
    }
}
