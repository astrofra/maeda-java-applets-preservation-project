import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Button;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class SubmitForm extends Panel
{
    Orchid ff;
    Button okButton;
    Button cancelButton;
    
    public Dimension minimumSize() {
        return new Dimension(404, 264);
    }
    
    public Dimension preferredSize() {
        return new Dimension(404, 264);
    }
    
    public String userid() {
        return this.ff.userid;
    }
    
    public String passwd() {
        return this.ff.passwd;
    }
    
    public SubmitForm(final Orchid f) {
        this.ff = f;
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        final int sw = 40;
        final int sh = 48;
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(new Color(255, 255, 230));
        g.fillRect(32, 32, r.width - 64, r.height - 64);
        g.setColor(Color.darkGray);
        g.drawRect(32, 32, r.width - 64, r.height - 64);
        g.setColor(Color.black);
        g.drawLine(33, r.height - 64 + 33, r.width - 64 + 32 + 1, r.height - 64 + 33);
        g.drawLine(r.width - 64 + 32 + 1, r.height - 64 + 33, r.width - 64 + 32 + 1, 33);
        g.setColor(Color.darkGray);
        g.drawRect(32, 32, r.width - 64, r.height - 64);
        g.setColor(Color.white);
        g.fillRect(r.width - 32 - 8 - sw - 4, 36, sw + 8, sh + 8);
        g.setColor(Color.lightGray);
        g.drawRect(r.width - 32 - 8 - sw - 4, 36, sw + 8, sh + 8);
        final Graphics gg = g.create();
        gg.clipRect(r.width - 32 - 8 - sw, 40, sw, sh);
        final float hh = this.ff.relorchscale;
        this.ff.relorchscale = 0.35f;
        this.ff.drawVariation(gg, 1, r.width - 32 - 8 - sw, 40, sw, sh, 0.1f, false);
        this.ff.relorchscale = hh;
        g.setColor(Color.darkGray);
        g.drawRect(r.width - 32 - 8 - sw, 40, sw, sh);
        g.setFont(new Font("System", 0, 12));
        final String tostr = "To:  ";
        final String delstr = "Deliver by:  ";
        final int x = r.width / 2 - g.getFontMetrics().stringWidth(this.ff.getAddressee()) / 2 + 8;
        int y = r.height / 2;
        g.setFont(new Font("System", 1, 12));
        g.drawString(tostr, x - g.getFontMetrics().stringWidth(tostr), y);
        g.setFont(new Font("System", 0, 12));
        g.drawString(this.ff.getAddressee(), x, y);
        y += 15;
        g.setFont(new Font("System", 1, 12));
        g.drawString(delstr, x - g.getFontMetrics().stringWidth(delstr), y);
        g.setFont(new Font("System", 0, 12));
        g.drawString(this.ff.getSendDate(), x, y);
    }
    
    public Insets insets() {
        return new Insets(10, 10, 10, 20);
    }
}
