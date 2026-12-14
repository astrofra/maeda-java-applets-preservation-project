/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.Rectangle;

class MsgPanel
extends Panel
implements Runnable {
    public String s = "";
    Thread engine = null;
    boolean flip = false;
    boolean needsdrawp = true;

    public MsgPanel(String a) {
        this.s = a;
        this.start();
    }

    public String getText() {
        return this.s;
    }

    public void setText(String a) {
        this.s = a;
        this.needsdrawp = true;
        System.out.println(a);
    }

    public void start() {
        if (this.engine == null) {
            this.engine = new Thread(this);
            this.engine.start();
            this.engine.setPriority(10);
        }
    }

    public void stop() {
        System.out.println("stopped\n");
        if (this.engine != null && this.engine.isAlive()) {
            this.engine.stop();
            this.engine = null;
        }
    }

    public void run() {
        while (true) {
            if (this.needsdrawp) {
                this.repaint();
            }
            try {
                Thread.sleep(100L);
                continue;
            }
            catch (InterruptedException interruptedException) {
                this.stop();
                continue;
            }
            break;
        }
    }

    public Dimension preferredSize() {
        return new Dimension(410, 30);
    }

    public Dimension minimumSize() {
        return new Dimension(410, 30);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.white);
        g.setFont(new Font("System", 0, 10));
        this.needsdrawp = false;
        g.drawString(this.s, 6, 20);
    }
}

