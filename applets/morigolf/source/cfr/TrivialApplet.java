/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.BorderLayout;
import java.awt.Graphics;

public class TrivialApplet
extends Applet {
    public void init() {
        this.setLayout(new BorderLayout());
        this.add("Center", new fparkpanel(this));
        System.out.println("poo");
    }

    public void paint(Graphics graphics) {
    }
}

