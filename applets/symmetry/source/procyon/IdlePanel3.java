import java.awt.Event;
import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

public class IdlePanel3 extends Panel implements Runnable
{
    Thread engine;
    boolean macp;
    boolean dragp;
    public long sleep;
    boolean pausep;
    boolean disableidlep;
    public static final int LINEAR = 1;
    public static final int SLOWDOWN_XSQ = 2;
    public static final int FASTUP_XSQ = 3;
    public static final int SLOWER_SLOWDOWN_XSQ = 4;
    public static final int FASTER_FASTUP_XSQ = 5;
    Image im;
    Graphics offg;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    Rectangle cb;
    public int mx;
    public int my;
    public boolean mbutton;
    
    public double calcval1(long dt, final long idur, final int imotiontype) {
        boolean tostartp = false;
        double top = 0.0;
        double bot = 0.0;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                tostartp = true;
                break;
            }
            case 3: {
                top = (double)(dt * dt);
                bot = (double)(idur * idur);
                break;
            }
            case 4: {
                dt = idur - dt;
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                tostartp = true;
                break;
            }
            case 5: {
                top = (double)(dt * dt * dt);
                bot = (double)(idur * idur * idur);
                break;
            }
            default: {
                top = (double)dt;
                bot = (double)idur;
                break;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }
    
    public IdlePanel3() {
        this.engine = null;
        this.macp = false;
        this.dragp = false;
        this.sleep = 10L;
        this.pausep = false;
        this.disableidlep = false;
        this.im = null;
        this.mbutton = false;
    }
    
    public void fr(final Graphics g, final Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
    }
    
    public void frr(final Graphics g, final Rectangle r) {
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }
    
    public void pr(final Graphics g, final Rectangle r) {
        g.fillRect(r.x, r.y, r.width, r.height);
    }
    
    public void prr(final Graphics g, final Rectangle r) {
        g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }
    
    public void br(final Graphics g, final Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
        g.drawLine(r.x, r.y, r.x + r.width, r.y + r.height);
        g.drawLine(r.x, r.y + r.height, r.x + r.width, r.y);
    }
    
    Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public void fb(final Graphics g) {
        g.setColor(Color.black);
    }
    
    public void fw(final Graphics g) {
        g.setColor(Color.white);
    }
    
    public void fgr(final Graphics g) {
        g.setColor(Color.gray);
    }
    
    public void fred(final Graphics g) {
        g.setColor(Color.red);
    }
    
    public void fgrn(final Graphics g) {
        g.setColor(Color.green);
    }
    
    public void fcyn(final Graphics g) {
        g.setColor(Color.cyan);
    }
    
    public void fdkgr(final Graphics g) {
        g.setColor(Color.darkGray);
    }
    
    public void fltgr(final Graphics g) {
        g.setColor(Color.lightGray);
    }
    
    public void sp(final String s) {
        System.out.println(s);