import java.awt.Rectangle;
import java.util.StringTokenizer;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class PrePanel extends Panel
{
    Orchid ff;
    int b;
    int i;
    int cw;
    int ch;
    int c;
    int h;
    int x;
    int y;
    
    public Dimension preferredSize() {
        return new Dimension(410, 130);
    }
    
    public Dimension minimumSize() {
        return new Dimension(410, 130);
    }
    
    public PrePanel(final Orchid f) {
        this.ff = f;
    }
    
    public void paint(Graphics g) {
        this.b = 40;
        this.i = 15;
        this.cw = 140;
        this.ch = 100;
        this.c = this.b + this.cw + 40;
        this.h = this.i;
        final Rectangle r = this.bounds();
        g.setColor(Color.darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color.black);
        g.drawRect(0, 0, r.width, r.height);
        Graphics gg = g.create();
        gg.clipRect(this.b, this.i, this.cw, this.ch);
        this.ff.drawVariation(gg, this.ff.getVariation(), this.b, this.i, this.cw, this.ch, 1.0f, false);
        g.setColor(Color.black);
        g.drawRect(this.b, this.i, this.cw, this.ch);
        gg = g.create();
        gg.setColor(Color.white);
        gg.clipRect(this.c, this.h, this.cw, this.ch);
        gg.fillRect(this.c, this.h, this.cw, this.ch);
        gg.setColor(Color.black);
        gg.drawRect(this.c, this.h, this.cw - 1, this.ch - 1);
        if (this.ff.msgTyp == 1) {
            this.ff.messageDrawStrokes(gg, this.c, this.h, this.cw, this.ch);
        }
        else if (this.ff.msgTyp == 0) {
            final Font f = new Font("System", 0, 10);
            final int x = this.c + 4;
            final int y = this.h + 12;
            final String msgstr = this.ff.getMessage();
            gg.setColor(Color.black);
            gg.setFont(f);
            StringTokenizer st;
            int line;
            int line_sp;
            for (st = new StringTokenizer(msgstr, "\n\r"), line = 0, line_sp = this.getFontMetrics(this.getFont()).getHeight() - 1; st.hasMoreTokens() && y + (line + 1) * line_sp < this.h + this.ch; ++line) {
                gg.drawString(st.nextToken(), x, y + line * line_sp);
            }
            if (st.hasMoreTokens()) {
                gg.drawString("...", x, y + line * line_sp);
            }
        }
        g = gg;
    }
}
