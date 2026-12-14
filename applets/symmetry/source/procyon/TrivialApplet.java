import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.BorderLayout;
import java.applet.Applet;

// 
// Decompiled by Procyon v0.6.0
// 

public class TrivialApplet extends Applet
{
    int[] bsize;
    
    public void init() {
        this.setLayout(new BorderLayout());
        this.add("Center", new ssymmetrypanel(this));
    }
    
    public String strbyte(final byte b) {
        String s = "";
        for (int i = 7; i >= 0; --i) {
            if ((b & 1 << i) > 0) {
                s = String.valueOf(s) + "1";
            }
            else {
                s = String.valueOf(s) + "0";
            }
        }
        return s;
    }
    
    public int posbyte(final byte b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }
    
    public TrivialApplet() {
        this.bsize = new int[] { 2, 4, 8, 12 };
    }
}
