import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Date;
import java.awt.Font;

// 
// Decompiled by Procyon v0.6.0
// 

class CalendarPart
{
    int dayone;
    int cw;
    int ch;
    int cx;
    int cy;
    int thismonth;
    int fs;
    Font f;
    int cs;
    int thismonthdays;
    int thisyear;
    int days;
    int dayselected;
    Date seldate;
    String caltitle;
    Date todaydate;
    Rectangle bds;
    
    public Rectangle bounds() {
        return new Rectangle(this.bds.x, this.bds.y, this.bds.width, this.bds.height);
    }
    
    private void setCalendar(final Date dt) {
    }
    
    public Date getDate() {
        return this.seldate;
    }
    
    public CalendarPart(final int x, final int y, final int w, final int h) {
        this.dayone = 1;
        this.cw = 30;
        this.ch = 16;
        this.fs = 10;
        this.f = new Font("System", 0, this.fs);
        this.cs = 5;
        this.todaydate = new Date();
        this.bds = new Rectangle(x, y, w, h);
        this.setMonthString(this.todaydate);
        this.seldate = new Date();
        final Date d = new Date();
        final Date dd = new Date(d.getYear(), 11, 1);
        if (dd.getDate() == 2) {
            this.dayone = 0;
        }
    }
    
    private void setMonthString(final Date dt) {
        this.thismonth = dt.getMonth();
        this.thismonthdays = this.getDaysPerMonth(this.thismonth);
        this.thisyear = dt.getYear();
        String monthstring = null;
        switch (this.thismonth) {
            case 0: {
                monthstring = "January";
                break;
            }
            case 1: {
                monthstring = "February";
                break;
            }
            case 2: {
                monthstring = "March";
                break;
            }
            case 3: {
                monthstring = "April";
                break;
            }
            case 4: {
                monthstring = "May";
                break;
            }
            case 5: {
                monthstring = "June";
                break;
            }
            case 6: {
                monthstring = "July";
                break;
            }
            case 7: {
                monthstring = "August";
                break;
            }
            case 8: {
                monthstring = "September";
                break;
            }
            case 9: {
                monthstring = "October";
                break;
            }
            case 10: {
                monthstring = "November";
                break;
            }
            case 11: {
                monthstring = "December";
                break;
            }
            default: {
                monthstring = "Month";
                break;
            }
        }
        String temp = monthstring + " ";
        temp += Integer.toString(1900 + this.thisyear);
        this.caltitle = temp;
    }
    
    private void incrementCalendar(final Graphics g) {
        ++this.thismonth;
        if (this.thismonth > 12) {
            this.thismonth = 0;
            ++this.thisyear;
        }
        final Date incDate = new Date(this.thisyear, this.thismonth, this.dayone);
        this.setMonthString(incDate);
        this.setCalendar(incDate);
        this.mypaint(true, g);
    }
    
    private void decrementCalendar(final Graphics g) {
        --this.thismonth;
        if (this.thismonth < 0) {
            this.thismonth = 11;
            --this.thisyear;
        }
        final Date decDate = new Date(this.thisyear, this.thismonth, this.dayone);
        this.setMonthString(decDate);
        this.setCalendar(decDate);
        this.mypaint(true, g);
    }
    
    private int getDaysPerMonth(final int m) {
        switch (m) {
            case 0: {
                this.days = 31;
                break;
            }
            case 1: {
                final int tempYear = 1900 + this.thisyear;
                if (tempYear % 4 != 0) {
                    this.days = 28;
                    break;
                }
                if (tempYear % 100 == 0 && tempYear % 400 != 0) {
                    this.days = 28;
                    break;
                }
                this.days = 29;
                break;
            }
            case 2: {
                this.days = 31;
                break;
            }
            case 3: {
                this.days = 30;
                break;
            }
            case 4: {
                this.days = 31;
                break;
            }
            case 5: {
                this.days = 30;
                break;
            }
            case 6: {
                this.days = 31;
                break;
            }
            case 7: {
                this.days = 31;
                break;
            }
            case 8: {
                this.days = 30;
                break;
            }
            case 9: {
                this.days = 31;
                break;
            }
            case 10: {
                this.days = 30;
                break;
            }
            case 11: {
                this.days = 31;
                break;
            }
            default: {
                this.days = 31;
                break;
            }
        }
        return this.days;
    }
    
    public void mymouse(final int x, final int y, final boolean state, final Graphics ga) {
        final boolean curmo = this.todaydate.getMonth() == this.thismonth && this.todaydate.getYear() == this.thisyear;
        if (x > this.cx && x < this.cx + 7 * this.cw && y > this.cy && y < this.cy + 6 * this.ch) {
            final Date firstday = new Date(this.thisyear, this.thismonth, this.dayone);
            final int dayoffirst = firstday.getDay();
            int thismonthdays2 = this.thismonthdays;
            int i = (x - this.cx) / this.cw + (y - this.cy) / this.ch * 7;
            i -= dayoffirst;
            ++i;
            if (this.dayone == 0) {
                --i;
                --thismonthdays2;
            }
            if (i <= thismonthdays2 && i >= this.dayone && state) {
                final Date d = new Date(this.thisyear, this.thismonth, i);
                this.newselection(d, ga);
            }
        }
        else if (x < this.cx && !curmo) {
            ga.setColor(Color.gray);
            final int c = this.ch * 3 / 2;
            final int a = this.cx - (this.cs + this.ch * 3 / 2);
            final int b = this.cy + this.ch * 3 - this.ch * 3 / 2 / 2;
            if (y > b && y < b + c) {
                ga.fillOval(a, b, c + 1, c + 1);
                final int[] xs = new int[4];
                final int[] ys = new int[4];
                int i = 0;
                xs[i] = a + c / 4 - 1;
                ys[i++] = b + c / 2;
                xs[i] = a + c - c / 4 - 1;
                ys[i++] = b + c / 4;
                xs[i] = xs[i - 1];
                ys[i++] = b + c - c / 4;
                xs[i] = xs[0];
                ys[i++] = ys[0];
                ga.setColor(Color.white);
                ga.fillPolygon(xs, ys, i);
                ga.setColor(Color.gray);
                ga.drawPolygon(xs, ys, i);
                if (!state) {
                    this.decrementCalendar(ga);
                }
            }
        }
        else if (x > this.cx + 7 * this.cw) {
            final int[] xs = new int[4];
            final int[] ys = new int[4];
            ga.setColor(Color.gray);
            final int c = this.ch * 3 / 2;
            final int a = this.cx + this.cw * 7 + this.cs;
            final int b = this.cy + this.ch * 3 - this.ch * 3 / 2 / 2;
            if (y > b && y < b + c) {
                ga.fillOval(a, b, c + 1, c + 1);
                int i = 0;
                xs[i] = a + c - c / 4 + 1;
                ys[i++] = b + c / 2;
                xs[i] = a + c / 4 + 1;
                ys[i++] = b + c / 4;
                xs[i] = xs[i - 1];
                ys[i++] = b + c - c / 4;
                xs[i] = xs[0];
                ys[i++] = ys[0];
                ga.setColor(Color.white);
                ga.fillPolygon(xs, ys, i);
                ga.setColor(Color.gray);
                ga.drawPolygon(xs, ys, i);
                if (!state) {
                    this.incrementCalendar(ga);
                }
            }
        }
    }
    
    private String daytostr(final int i) {
        switch (i) {
            case 0: {
                return "s";
            }
            case 1: {
                return "m";
            }
            case 2: {
                return "t";
            }
            case 3: {
                return "w";
            }
            case 4: {
                return "r";
            }
            case 5: {
                return "f";
            }
            case 6: {
                return "s";
            }
            default: {
                return "?";
            }
        }
    }
    
    public void paint(final Graphics g) {
        this.bounds();
        this.mypaint(true, g);
    }
    
    public void newselection(final Date d, final Graphics ga) {
        final Graphics g = ga;
        g.setFont(this.f);
        final Date firstday = new Date(this.thisyear, this.thismonth, this.dayone);
        final int dayoffirst = firstday.getDay();
        final boolean curmo = this.todaydate.getMonth() == this.thismonth && this.todaydate.getYear() == this.thisyear;
        final int curd = this.todaydate.getDate();
        final int dayspermonth = this.getDaysPerMonth(this.thismonth);
        boolean drawselp = false;
        int oldseld = -1;
        if (curmo && d.getDate() < curd) {
            return;
        }
        if (this.seldate != null) {
            drawselp = (this.seldate.getMonth() == d.getMonth());
            oldseld = this.seldate.getDate();
        }
        this.seldate = d;
        final boolean selmo = this.thismonth == this.seldate.getMonth() && this.thisyear == this.seldate.getYear();
        final int seld = this.seldate.getDate();
        int j = dayoffirst;
        int x = this.cx;
        int y = this.cy;
        x += j * this.cw;
        final int myw = g.getFontMetrics().stringWidth("2");
        for (int i = 1; i < dayspermonth + 1; ++i, ++j) {
            if (j % 7 == 0 && j != 0) {
                y += this.ch;
                x = this.cx;
            }
            if ((drawselp && i == oldseld) || seld == i) {
                if (!curmo) {
                    if (selmo && i == seld) {
                        g.setColor(Color.red);
                        g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                        g.setColor(Color.white);
                        g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                    }
                    else {
                        g.setColor(Color.white);
                        g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                        g.setColor(Color.black);
                        g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                    }
                }
                else if (i < curd) {
                    g.setColor(Color.white);
                    g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                    g.setColor(Color.lightGray);
                    g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                }
                else if (selmo && i == seld) {
                    g.setColor(Color.red);
                    g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                    g.setColor(Color.white);
                    g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                }
                else if (i == curd) {
                    g.setColor(Color.gray);
                    g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                    g.setColor(Color.white);
                    g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                }
                else {
                    g.setColor(Color.white);
                    g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                    g.setColor(Color.black);
                    g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
                }
            }
            x += this.cw;
            g.setColor(Color.black);
        }
    }
    
    public void mypaint(final boolean redrawp, final Graphics ga) {
        final Rectangle r = this.bounds();
        final Graphics g = ga;
        int x = this.cw;
        int y = this.ch;
        if (redrawp) {
            g.setColor(Color.black);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        final Date firstday = new Date(this.thisyear, this.thismonth, this.dayone);
        final int dayoffirst = firstday.getDay();
        final boolean curmo = this.todaydate.getMonth() == this.thismonth && this.todaydate.getYear() == this.thisyear;
        final int curd = this.todaydate.getDate();
        final int dayspermonth = this.getDaysPerMonth(this.thismonth);
        g.setFont(this.f);
        boolean selmo;
        int seld;
        if (this.seldate != null) {
            selmo = (this.thismonth == this.seldate.getMonth() && this.thisyear == this.seldate.getYear());
            seld = this.seldate.getDate();
        }
        else {
            selmo = false;
            seld = -1;
        }
        g.setColor(Color.white);
        this.cx = (r.width - 7 * this.cw) / 2 + r.x;
        this.cy = (r.height - 6 * this.ch) / 2 + r.y + this.ch / 2;
        g.setColor(Color.white);
        g.fillRect(this.cx, this.cy, this.cw * 7, this.ch * 6);
        Font f = new Font("System", 0, 12);
        g.setFont(f);
        g.setColor(Color.white);
        g.drawString(this.caltitle, this.cx + (7 * this.cw - g.getFontMetrics().stringWidth(this.caltitle)) / 2 + 1, this.cy - 3 - this.ch * 3 / 4);
        f = new Font("System", 0, this.fs);
        g.setFont(f);
        g.setColor(Color.gray);
        for (int i = 0; i < 7; ++i) {
            final String s = this.daytostr(i);
            g.drawString(s, this.cx + 1 + i * this.cw + (this.cw - g.getFontMetrics().stringWidth(s)) / 2, this.cy - 3);
        }
        for (int i = 0; i <= 7; ++i) {
            g.drawLine(this.cx + i * this.cw, this.cy, this.cx + i * this.cw, this.cy + 6 * this.ch);
        }
        for (int j = 0; j <= 6; ++j) {
            g.drawLine(this.cx, this.cy + this.ch * j, this.cx + 7 * this.cw, this.cy + this.ch * j);
        }
        g.setColor(Color.black);
        int j = dayoffirst;
        x = this.cx;
        y = this.cy;
        x += j * this.cw;
        final int myw = g.getFontMetrics().stringWidth("2");
        for (int i = 1; i < dayspermonth + 1; ++i, ++j) {
            if (j % 7 == 0 && j != 0) {
                y += this.ch;
                x = this.cx;
            }
            if (selmo && i == seld) {
                g.setColor(Color.red);
                g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                g.setColor(Color.white);
                g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
            }
            else if (curmo && i < curd) {
                g.setColor(Color.lightGray);
                g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
            }
            else if (curmo && i == curd) {
                g.setColor(Color.gray);
                g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
                g.setColor(Color.white);
                g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
            }
            else {
                g.drawString(Integer.toString(i), x + ((i >= 10) ? ((this.cw - myw * 2) / 2) : ((this.cw - myw) / 2)), y + this.ch - 3);
            }
            x += this.cw;
            g.setColor(Color.black);
        }
        x = this.cx;
        y = this.cy;
        j = dayoffirst;
        for (int i = 0; i < j; ++i) {
            g.setColor(Color.lightGray);
            g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
            x += this.cw;
        }
        int i;
        for (i = 1; i <= dayspermonth; ++i, ++j) {
            if (j % 7 == 0 && j != 0) {
                y += this.ch;
                x = this.cx;
            }
            x += this.cw;
        }
        for (i += dayoffirst; i <= 42; ++i, ++j) {
            if (j % 7 == 0) {
                y += this.ch;
                x = this.cx;
            }
            g.setColor(Color.lightGray);
            g.fillRect(x + 1, y + 1, this.cw - 1, this.ch - 1);
            x += this.cw;
        }
        g.setColor(Color.gray);
        int a;
        int b;
        int c;
        g.drawOval(a = this.cx - (this.cs + this.ch * 3 / 2), b = this.cy + this.ch * 3 - this.ch * 3 / 2 / 2, c = this.ch * 3 / 2, this.ch * 3 / 2);
        final int[] xs = new int[4];
        final int[] ys = new int[4];
        i = 0;
        xs[i] = a + c / 4 - 1;
        ys[i++] = b + c / 2;
        xs[i] = a + c - c / 4 - 1;
        ys[i++] = b + c / 4;
        xs[i] = xs[i - 1];
        ys[i++] = b + c - c / 4;
        xs[i] = xs[0];
        ys[i++] = ys[0];
        if (curmo) {
            g.setColor(Color.darkGray);
        }
        else {
            g.setColor(Color.white);
        }
        g.fillPolygon(xs, ys, i);
        g.setColor(Color.gray);
        g.drawPolygon(xs, ys, i);
        g.setColor(Color.gray);
        g.drawOval(a = this.cx + this.cw * 7 + this.cs, b = this.cy + this.ch * 3 - this.ch * 3 / 2 / 2, c = this.ch * 3 / 2, this.ch * 3 / 2);
        i = 0;
        xs[i] = a + c - c / 4 + 1;
        ys[i++] = b + c / 2;
        xs[i] = a + c / 4 + 1;
        ys[i++] = b + c / 4;
        xs[i] = xs[i - 1];
        ys[i++] = b + c - c / 4;
        xs[i] = xs[0];
        ys[i++] = ys[0];
        g.setColor(Color.white);
        g.fillPolygon(xs, ys, i);
        g.setColor(Color.gray);
        g.drawPolygon(xs, ys, i);
    }
}
