/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;

public class TrivialApplet
extends Applet {
    int[] bsize = new int[]{2, 4, 8, 12};

    public void init() {
        this.setLayout(new BorderLayout());
        this.add("Center", new ssymmetrypanel(this));
    }

    public String strbyte(byte by) {
        String string = "";
        int n = 7;
        while (n >= 0) {
            string = (by & 1 << n) > 0 ? String.valueOf(string) + "1" : String.valueOf(string) + "0";
            --n;
        }
        return string;
    }

    public int posbyte(byte by) {
        if (by < 0) {
            return by + 256;
        }
        return by;
    }
}

