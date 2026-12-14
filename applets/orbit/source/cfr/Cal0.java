/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Event;
import java.awt.Graphics;

public class Cal0
extends Applet {
    public String[][] getParameterInfo() {
        String[][] stringArray = new String[][]{{"fontsize", "string", "fs"}};
        return stringArray;
    }

    public void init() {
        super.init();
        this.setLayout(new BorderLayout());
        this.add("Center", new UniverseCal(this));
    }

    public void paint(Graphics graphics) {
    }

    public boolean handleEvent(Event event) {
        return super.handleEvent(event);
    }
}
