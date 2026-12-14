import java.awt.image.ImageObserver;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class TextField3
{
    String s;
    boolean activep;
    boolean refrp;
    Panel p;
    Image im;
    Graphics offg;
    int x;
    int y;
    int w;
    int h;
    Font f;
    TextField3 next;
    int selstart;
    int selend;
    int insert;
    int msselstart;
    
    public void setnext(final TextField3 tf) {
        this.next = tf;
    }
    
    public String getText() {
        return this.s;
    }
    
    public void deselect() {
        this.activep = false;
        this.insert = 0;
    }
    
    public void selectAll() {
        this.selstart = 0;
        this.selend = this.s.length();
        this.insert = this.selend;
        this.activep = true;
    }
    
    public void setText(final String ss) {
        this.s = ss;
        this.insert = ss.length();
        this.selectAll();
    }
    
    public TextField3(final String is, final int ix, final int iy, final int iw, final Panel pan) {
        this.activep = false;
        this.refrp = false;
        this.selstart = -1;
        this.selend = -1;
        this.h = 24;
        this.w = iw;
        this.x = ix;
        this.y = iy;
        this.f = new Font("System", 0, 12);
        this.refrp = true;
        this.p = pan;
        this.im = this.p.createImage(this.w, this.h);
        this.offg = this.im.getGraphics();
        this.setText(is);
    }
    
    public void paint(final Graphics g) {
        final boolean blinkp = System.currentTimeMillis() % 1000L > 500L;
        int selstart2 = this.selstart;
        int selend2 = this.selend;
        int insert2 = this.insert;
        if (this.selend != -1 && selend2 < selstart2) {
            final int a = selend2;
            selend2 = selstart2;
            selstart2 = a;
            insert2 = selend2;
        }
        this.offg.setColor(Color.white);
        this.offg.fillRect(1, 1, this.w - 2, this.h - 2);
        this.offg.setColor(Color.gray);
        this.offg.drawRect(0, 0, this.w - 1, this.h - 1);
        this.offg.setColor(Color.black);
        this.offg.setFont(this.f);
        int xx = 4;
        final int yy = this.h - 8;
        if (!this.activep) {
            this.offg.drawString(this.s, xx, yy);
            g.drawImage(this.im, this.x, this.y, this.p);
            return;
        }
        int selx0 = 0;
        int selx2 = 0;
        int i;
        for (i = 0; i < this.s.length(); ++i) {
            if (i == selstart2) {
                selx0 = xx;
            }
            if (i == selend2) {
                selx2 = xx;
            }
            final String c = this.s.substring(i, i + 1);
            this.offg.setColor(Color.black);
            this.offg.drawString(c, xx, yy);
            if (i == insert2 && selend2 == -1) {
                this.offg.drawLine(xx, yy + 1, xx + 2, yy + 3);
                this.offg.drawLine(xx, yy + 1, xx - 2, yy + 3);
                this.offg.drawLine(xx - 2, yy + 3, xx + 2, yy + 3);
                if (blinkp) {
                    this.offg.setColor(Color.gray);
                    this.offg.drawLine(xx, yy, xx, yy - 12);
                    this.offg.setColor(Color.black);
                }
            }
            xx += this.offg.getFontMetrics().stringWidth(c);
        }
        if (i == insert2) {
            if (i == selstart2) {
                selx0 = xx;
            }
            if (i == selend2) {
                selx2 = xx;
            }
            if (selend2 == -1) {
                this.offg.drawLine(xx, yy + 1, xx + 2, yy + 3);
                this.offg.drawLine(xx, yy + 1, xx - 2, yy + 3);
                this.offg.drawLine(xx - 2, yy + 3, xx + 2, yy + 3);
                if (blinkp) {
                    this.offg.setColor(Color.gray);
                    this.offg.drawLine(xx, yy, xx, yy - 12);
                    this.offg.setColor(Color.black);
                }
            }
        }
        if (selend2 != -1) {
            if (selx2 < selx0) {
                final int a2 = selx2;
                selx2 = selx0;
                selx0 = a2;
            }
            this.offg.setXORMode(Color.white);
            this.offg.fillRect(selx0, 2, selx2 - selx0, this.h - 4);
            this.offg.setPaintMode();
        }
        g.drawImage(this.im, this.x, this.y, this.p);
        this.refrp = false;
    }
    
    public void dodelete() {
        final int slen = this.s.length();
        if (this.selend != -1) {
            this.s = this.s.substring(0, this.selstart) + this.s.substring(this.selend, slen);
            this.insert = this.selstart;
            this.selstart = -1;
            this.selend = -1;
            return;
        }
        if (this.insert != 0) {
            if (this.insert == slen) {
                this.s = this.s.substring(0, slen - 1);
                --this.insert;
                return;
            }
            this.s = this.s.substring(0, this.insert - 1) + this.s.substring(this.insert + 1, slen);
            --this.insert;
        }
    }
    
    public void doinsert(final char key) {
        if (this.selend != -1) {
            this.dodelete();
        }
        final int slen = this.s.length();
        if (slen == 64) {
            return;
        }
        if (this.insert == 0) {
            this.s = key + this.s;
            ++this.insert;
            return;
        }
        if (this.insert == slen) {
            this.s += key;
            ++this.insert;
            return;
        }
        this.s = this.s.substring(0, this.insert) + key + this.s.substring(this.insert, slen);
        ++this.insert;
    }
    
    public void keyDown(final int key) {
        if (!this.activep) {
            return;
        }
        while (true) {
            switch (key) {
                case 9: {
                    if (this.next != null) {
                        this.deselect();
                        this.next.selectAll();
                    }
                    break Label_0193;
                }
                default: {
                    this.doinsert((char)key);
                    this.refrp = true;
                }
                case 10:
                case 13: {
                    this.selend = -1;
                    return;
                }
                case 1006: {
                    --this.insert;
                    if (this.insert < 0) {
                        this.insert = 0;
                    }
                    this.refrp = true;
                    continue;
                }
                case 1007: {
                    ++this.insert;
                    if (this.insert > this.s.length()) {
                        this.insert = this.s.length();
                    }
                    this.refrp = true;
                    continue;
                }
                case 8:
                case 127: {
                    this.dodelete();
                    this.refrp = true;
                    continue;
                }
            }
            break;
        }
    }
    
    public int getpt(final int mx, final int my) {
        int xx = 4 + this.x;
        int dist = 0;
        boolean foundp = false;
        int insert2 = 0;
        final int slen = this.s.length();
        if (mx > this.x && my > this.y && mx < this.x + this.w && my < this.y + this.h) {
            int i;
            for (i = 0; i < slen; ++i) {
                final String c = this.s.substring(i, i + 1);
                if (mx > xx) {
                    insert2 = i;
                    foundp = true;
                    dist = mx - xx;
                }
                if (foundp && xx - mx < dist) {
                    insert2 = i;
                }
                xx += this.offg.getFontMetrics().stringWidth(c);
            }
            if (foundp && xx - mx < dist) {
                insert2 = i;
            }
            return insert2;
        }
        if (my < this.y + 24 && mx < this.x) {
            return 0;
        }
        return slen;
    }
    
    public boolean mouseDown(final int mx, final int my) {
        this.selend = -1;
        if (mx > this.x && my > this.y && mx < this.x + this.w && my < this.y + this.h) {
            this.insert = this.getpt(mx, my);
            final int insert = this.insert;
            this.selstart = insert;
            this.msselstart = insert;
            return this.activep = true;
        }
        return this.activep = false;
    }
    
    public void adjsel() {
        if (this.selend != -1 && this.selend < this.selstart) {
            final int a = this.selend;
            this.selend = this.selstart;
            this.selstart = a;
            this.insert = this.selend;
        }
    }
    
    public void mouseDrag(final int mx, final int my) {
        if (!this.activep) {
            return;
        }
        this.selend = this.getpt(mx, my);
        if (this.selend == this.selstart) {
            this.selend = -1;
            this.insert = this.selstart;
            return;
        }
        this.insert = this.selend;
    }
    
    public void mouseUp(final int x, final int y) {
        if (!this.activep) {
            return;
        }
        this.adjsel();
    }
}
