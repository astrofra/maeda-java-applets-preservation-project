import java.awt.Color;
import java.awt.Graphics;
import java.util.Date;
import java.awt.Font;
import java.applet.Applet;
import java.awt.Rectangle;

// 
// Decompiled by Procyon v0.6.0
// 

class orbit
{
    double h;
    double k;
    public double a;
    public double startt;
    Rectangle bds;
    Applet app;
    Font myf;
    int lmaj;
    int lmin;
    efloatsin alpha;
    int dayoff;
    final long cyclet = 7500L;
    double speed;
    int n;
    double dt;
    int ndays;
    String monthstring;
    String daystring;
    int thismonth;
    int thisyear;
    int thisday;
    int mstrlen;
    
    double d2r(final double n) {
        return n * 3.141592653589793 / 180.0;
    }
    
    void setdate() {
        final Date monthString = new Date();
        if (new Date(monthString.getYear(), 11, 1).getDate() == 2) {
            System.out.println("Mac Java bug in Date recognized.");
            this.dayoff = 0;
        }
        this.thisday = monthString.getDate() - this.dayoff;
        if (this.dayoff == 0) {
            System.out.println("No Autodate adjustment.");
        }
        else {
            System.out.println("Autodate adjustment.");
        }
        this.setMonthString(monthString);
        this.n = this.ndays;
    }
    
    private void setMonthString(final Date date) {
        this.thismonth = date.getMonth();
        this.ndays = this.getDaysPerMonth(this.thismonth);
        this.thisyear = date.getYear();
        switch (this.thismonth) {
            case 0: {
                this.monthstring = "jan ";
                break;
            }
            case 1: {
                this.monthstring = "feb ";
                break;
            }
            case 2: {
                this.monthstring = "mar ";
                break;
            }
            case 3: {
                this.monthstring = "apr ";
                break;
            }
            case 4: {
                this.monthstring = "may ";
                break;
            }
            case 5: {
                this.monthstring = "jun ";
                break;
            }
            case 6: {
                this.monthstring = "jul ";
                break;
            }
            case 7: {
                this.monthstring = "aug ";
                break;
            }
            case 8: {
                this.monthstring = "sep ";
                break;
            }
            case 9: {
                this.monthstring = "oct ";
                break;
            }
            case 10: {
                this.monthstring = "nov ";
                break;
            }
            case 11: {
                this.monthstring = "dec ";
                break;
            }
            default: {
                this.monthstring = "Month ";
                break;
            }
        }
        this.daystring = Integer.toString(this.thisday) + " " + Integer.toString(1900 + this.thisyear);
    }
    
    private int getDaysPerMonth(final int n) {
        int n2 = 0;
        switch (n) {
            case 0: {
                n2 = 31;
                break;
            }
            case 1: {
                final int n3 = 1900 + this.thisyear;
                if (n3 % 4 != 0) {
                    n2 = 28;
                    break;
                }
                if (n3 % 100 == 0 && n3 % 400 != 0) {
                    n2 = 28;
                    break;
                }
                n2 = 29;
                break;
            }
            case 2: {
                n2 = 31;
                break;
            }
            case 3: {
                n2 = 30;
                break;
            }
            case 4: {
                n2 = 31;
                break;
            }
            case 5: {
                n2 = 30;
                break;
            }
            case 6: {
                n2 = 31;
                break;
            }
            case 7: {
                n2 = 31;
                break;
            }
            case 8: {
                n2 = 30;
                break;
            }
            case 9: {
                n2 = 31;
                break;
            }
            case 10: {
                n2 = 30;
                break;
            }
            case 11: {
                n2 = 31;
                break;
            }
            default: {
                n2 = 31;
                break;
            }
        }
        return n2;
    }
    
    public orbit(final int n, final int n2, final int lmaj, final int lmin, final double n3, final Rectangle rectangle, final Applet app, final Font myf) {
        this.speed = 0.08726646259971647;
        this.ndays = 30;
        this.h = n + 0.5;
        this.k = n2 + 0.5;
        this.lmaj = lmaj;
        this.lmin = lmin;
        this.myf = myf;
        this.alpha = new efloatsin(0.0f, (float)this.d2r(10.0), 15000);
        this.app = app;
        this.setdate();
        this.dt = 6.283185307179586 / this.n;
    }
    
    public void draw(final Graphics graphics, final boolean b) {
        new Date();
        final long currentTimeMillis = System.currentTimeMillis();
        this.startt = (currentTimeMillis - currentTimeMillis / 7500L * 7500L) * 3.141592653589793 * 2.0 / 7500.0;
        double startt = this.startt;
        final double n = this.alpha.val();
        graphics.setFont(this.myf);
        final double sin = Math.sin(n);
        final double cos = Math.cos(n);
        if (b) {
            graphics.setColor(Color.gray);
        }
        graphics.setColor(Color.white);
        final double n2 = startt;
        for (int i = this.thisday; i <= this.n; ++i) {
            final double sin2 = Math.sin(startt);
            final double cos2 = Math.cos(startt);
            final double n3 = this.lmaj * cos2 * cos - this.lmin * sin2 * sin + this.h;
            final double n4 = this.lmaj * cos2 * sin + this.lmin * sin2 * cos + this.k;
            if (i == this.thisday) {
                graphics.setColor(Color.red);
                graphics.drawString(this.daystring, (int)n3, (int)n4);
            }
            else {
                graphics.drawString(Integer.toString(i), (int)n3, (int)n4);
            }
            if (i == this.thisday) {
                graphics.drawString(this.monthstring, (int)n3 - graphics.getFontMetrics().stringWidth(this.monthstring), (int)n4);
            }
            if (i == this.thisday) {
                if (b) {
                    graphics.setColor(Color.gray);
                }
                else {
                    graphics.setColor(Color.white);
                }
            }
            startt += this.dt;
        }
        double n5 = n2 - this.dt;
        if (b) {
            graphics.setColor(Color.gray);
        }
        else {
            graphics.setColor(Color.white);
        }
        for (int j = this.thisday - 1; j >= 1; --j) {
            final double sin3 = Math.sin(n5);
            final double cos3 = Math.cos(n5);
            graphics.drawString(Integer.toString(j), (int)(this.lmaj * cos3 * cos - this.lmin * sin3 * sin + this.h), (int)(this.lmaj * cos3 * sin + this.lmin * sin3 * cos + this.k));
            n5 -= this.dt;
        }
    }
}
