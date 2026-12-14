/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Date;

class orbit {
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
    double speed = 0.08726646259971647;
    int n;
    double dt;
    int ndays = 30;
    String monthstring;
    String daystring;
    int thismonth;
    int thisyear;
    int thisday;
    int mstrlen;

    double d2r(double d) {
        return d * Math.PI / 180.0;
    }

    void setdate() {
        Date date = new Date();
        Date date2 = new Date(date.getYear(), 11, 1);
        if (date2.getDate() == 2) {
            System.out.println("Mac Java bug in Date recognized.");
            this.dayoff = 0;
        }
        this.thisday = date.getDate() - this.dayoff;
        if (this.dayoff == 0) {
            System.out.println("No Autodate adjustment.");
        } else {
            System.out.println("Autodate adjustment.");
        }
        this.setMonthString(date);
        this.n = this.ndays;
    }

    private void setMonthString(Date date) {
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
            }
        }
        this.daystring = Integer.toString(this.thisday) + " " + Integer.toString(1900 + this.thisyear);
    }

    private int getDaysPerMonth(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 31;
                break;
            }
            case 1: {
                int n3 = 1900 + this.thisyear;
                if (n3 % 4 == 0) {
                    if (n3 % 100 == 0 && n3 % 400 != 0) {
                        n2 = 28;
                        break;
                    }
                    n2 = 29;
                    break;
                }
                n2 = 28;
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
            }
        }
        return n2;
    }

    public orbit(int n, int n2, int n3, int n4, double d, Rectangle rectangle, Applet applet, Font font) {
        this.h = (double)n + 0.5;
        this.k = (double)n2 + 0.5;
        this.lmaj = n3;
        this.lmin = n4;
        this.myf = font;
        this.alpha = new efloatsin(0.0f, (float)this.d2r(10.0), 15000);
        this.app = applet;
        this.setdate();
        this.dt = Math.PI * 2 / (double)this.n;
    }

    public void draw(Graphics graphics, boolean bl) {
        double d;
        double d2;
        double d3;
        double d4;
        new Date();
        long l = System.currentTimeMillis();
        l -= l / 7500L * 7500L;
        double d5 = this.startt = (double)l * Math.PI * 2.0 / 7500.0;
        double d6 = this.alpha.val();
        graphics.setFont(this.myf);
        double d7 = Math.sin(d6);
        double d8 = Math.cos(d6);
        if (bl) {
            graphics.setColor(Color.gray);
        }
        graphics.setColor(Color.white);
        double d9 = d5;
        int n = this.thisday;
        while (n <= this.n) {
            d4 = Math.sin(d5);
            d3 = Math.cos(d5);
            d2 = (double)this.lmaj * d3 * d8 - (double)this.lmin * d4 * d7 + this.h;
            d = (double)this.lmaj * d3 * d7 + (double)this.lmin * d4 * d8 + this.k;
            if (n == this.thisday) {
                graphics.setColor(Color.red);
                graphics.drawString(this.daystring, (int)d2, (int)d);
            } else {
                graphics.drawString(Integer.toString(n), (int)d2, (int)d);
            }
            if (n == this.thisday) {
                graphics.drawString(this.monthstring, (int)d2 - graphics.getFontMetrics().stringWidth(this.monthstring), (int)d);
            }
            if (n == this.thisday) {
                if (bl) {
                    graphics.setColor(Color.gray);
                } else {
                    graphics.setColor(Color.white);
                }
            }
            d5 += this.dt;
            ++n;
        }
        d5 = d9 - this.dt;
        if (bl) {
            graphics.setColor(Color.gray);
        } else {
            graphics.setColor(Color.white);
        }
        n = this.thisday - 1;
        while (n >= 1) {
            d4 = Math.sin(d5);
            d3 = Math.cos(d5);
            d2 = (double)this.lmaj * d3 * d8 - (double)this.lmin * d4 * d7 + this.h;
            d = (double)this.lmaj * d3 * d7 + (double)this.lmin * d4 * d8 + this.k;
            graphics.drawString(Integer.toString(n), (int)d2, (int)d);
            d5 -= this.dt;
            --n;
        }
    }
}
