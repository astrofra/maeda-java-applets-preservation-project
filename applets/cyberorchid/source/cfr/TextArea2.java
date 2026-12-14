/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Dimension;
import java.awt.TextArea;

class TextArea2
extends TextArea {
    int cbw;
    int cbh;
    int cbl;
    int cbt;

    public TextArea2(String msg, int a, int b) {
        super(msg, a, b);
    }

    public Dimension preferredSize() {
        this.cbw = 300;
        this.cbh = (int)((float)this.cbw / 1.414f);
        this.cbl = (400 - this.cbw) / 2;
        this.cbt = (400 - this.cbh) / 2;
        return new Dimension(this.cbw, this.cbh);
    }
}

