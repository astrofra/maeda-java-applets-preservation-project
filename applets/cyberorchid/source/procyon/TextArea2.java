import java.awt.Dimension;
import java.awt.TextArea;

// 
// Decompiled by Procyon v0.6.0
// 

class TextArea2 extends TextArea
{
    int cbw;
    int cbh;
    int cbl;
    int cbt;
    
    public TextArea2(final String msg, final int a, final int b) {
        super(msg, a, b);
    }
    
    public Dimension preferredSize() {
        this.cbw = 300;
        this.cbh = (int)(this.cbw / 1.414f);
        this.cbl = (400 - this.cbw) / 2;
        this.cbt = (400 - this.cbh) / 2;
        return new Dimension(this.cbw, this.cbh);
    }
}
