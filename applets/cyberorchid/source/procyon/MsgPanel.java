import java.awt.Rectangle;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class MsgPanel extends Panel implements Runnable
{
    public String s;
    Thread engine;
    boolean flip;
    boolean needsdrawp;
    
    public MsgPanel(final String a) {
        this.s = "";
        this.engine = null;
        this.flip = false;
        this.needsdrawp = true;
        this.s = a;
        this.start();
    }
    
    public String getText() {
        return this.s;
    }
    
    public void setText(final String a) {
        this.s = a;
        this.needsdrawp = true;
        System.out.println(a);
    }
    
    public void start() {
        if (this.engine == null) {
            (this.engine = new Thread(this)).start();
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
            }
            catch (final InterruptedException ex) {
                this.stop();
            }
        }
    }
    
    public Dimension preferredSize() {
        return new Dimension(410, 30);
    }
    
    public Dimension minimumSize() {
        return new Dimension(410, 30);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.white);
        g.setFont(new Font("System", 0, 10));
        this.needsdrawp = false;
        g.drawString(this.s, 6, 20);
    }
}
