/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Graphics;

public class cal5
extends Applet {
    public String[][] getParameterInfo() {
        String[][] stringArray = new String[][]{{"macspeed", "string", "fs"}, {"winnavigator", "string", "fs"}};
        return stringArray;
    }

    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new cal5panel(this));
    }

    public void paint(Graphics graphics) {
    }
}
