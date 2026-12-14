#pragma once
#include "orchid.hpp"

namespace cyberorchid {

struct CalPanel {
    Orchid& ff;
    int dayone = 1;
    int cw = 0, ch = 0, cx = 0, cy = 0;
    int thismonth = 0, fs = 10, thismonthdays = 0, thisyear = 0, days = 0, dayselected = 0;
    Date seldate;
    Graphics* ga = nullptr;
    std::string caltitle;
    Date todaydate;

    Rectangle bounds() const { return {0, 0, 410, 178}; }

    void setCalendar(Date dt) {
    }

    CalPanel(Orchid& f, std::int64_t nt) : ff(f), seldate(f.senddate), todaydate(nt) {
        this->setMonthString(this->todaydate);
        this->setCalendar(this->todaydate);
        this->seldate = this->ff.senddate;
        Date d(nt);
        Date dd = Date(d.getYear(), 11, 1);
        if (dd.getDate() == 2) {
            this->dayone = 0;
        }
    }

    void setMonthString(Date dt) {
        std::string monthstring;
        this->thismonth = dt.getMonth();
        this->thismonthdays = this->getDaysPerMonth(this->thismonth);
        this->thisyear = dt.getYear();
        switch (this->thismonth) {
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
            }
        }
        std::string temp = (monthstring) + " ";
        this->caltitle = temp = (temp) + std::to_string(1900 + this->thisyear);
    }

    void incrementCalendar() {
        ++this->thismonth;
        if (this->thismonth > 12) {
            this->thismonth = 0;
            ++this->thisyear;
        }
        Date incDate = Date(this->thisyear, this->thismonth, this->dayone);
        this->setMonthString(incDate);
        this->setCalendar(incDate);
        this->mypaint(true);
    }

    void decrementCalendar() {
        --this->thismonth;
        if (this->thismonth < 0) {
            this->thismonth = 11;
            --this->thisyear;
        }
        Date decDate = Date(this->thisyear, this->thismonth, this->dayone);
        this->setMonthString(decDate);
        this->setCalendar(decDate);
        this->mypaint(true);
    }

    int getDaysPerMonth(int m) {
        switch (m) {
            case 0: {
                this->days = 31;
                break;
            }
            case 1: {
                int tempYear = 1900 + this->thisyear;
                if (tempYear % 4 == 0) {
                    if (tempYear % 100 == 0 && tempYear % 400 != 0) {
                        this->days = 28;
                        break;
                    }
                    this->days = 29;
                    break;
                }
                this->days = 28;
                break;
            }
            case 2: {
                this->days = 31;
                break;
            }
            case 3: {
                this->days = 30;
                break;
            }
            case 4: {
                this->days = 31;
                break;
            }
            case 5: {
                this->days = 30;
                break;
            }
            case 6: {
                this->days = 31;
                break;
            }
            case 7: {
                this->days = 31;
                break;
            }
            case 8: {
                this->days = 30;
                break;
            }
            case 9: {
                this->days = 31;
                break;
            }
            case 10: {
                this->days = 30;
                break;
            }
            case 11: {
                this->days = 31;
                break;
            }
            default: {
                this->days = 31;
            }
        }
        return this->days;
    }

    void mymouse(int x, int y, bool state) {
        bool curmo;
        bool bl = curmo = this->todaydate.getMonth() == this->thismonth && this->todaydate.getYear() == this->thisyear;
        if (x > this->cx && x < this->cx + 7 * this->cw && y > this->cy && y < this->cy + 6 * this->ch) {
            Date firstday = Date(this->thisyear, this->thismonth, this->dayone);
            int dayoffirst = firstday.getDay();
            int thismonthdays2 = this->thismonthdays;
            int i = (x - this->cx) / this->cw + (y - this->cy) / this->ch * 7;
            i -= dayoffirst;
            ++i;
            if (this->dayone == 0) {
                --i;
                --thismonthdays2;
            }
            if (i <= thismonthdays2 && i >= this->dayone && state) {
                Date d = Date(this->thisyear, this->thismonth, i);
                this->newselection(d);
            }
        } else if (x < this->cx && !curmo) {
            this->ga->setColor(Color::gray);
            int c = this->ch * 3 / 2;
            int a = this->cx - this->ch * 5 / 2;
            int b = this->cy + this->ch * 3 - this->ch * 3 / 2 / 2;
            this->ga->fillOval(a, b, c + 1, c + 1);
            int xs[4]{};
            int ys[4]{};
            int i = 0;
            xs[i] = a + c / 4 - 1;
            ys[i++] = b + c / 2;
            xs[i] = a + c - c / 4 - 1;
            ys[i++] = b + c / 4;
            xs[i] = xs[i - 1];
            ys[i++] = b + c - c / 4;
            xs[i] = xs[0];
            ys[i++] = ys[0];
            this->ga->setColor(Color::white);
            this->ga->fillPolygon(xs, ys, i);
            this->ga->setColor(Color::gray);
            this->ga->drawPolygon(xs, ys, i);
            if (!state) {
                this->decrementCalendar();
            }
        } else if (x > this->cx + 7 * this->cw) {
            int xs[4]{};
            int ys[4]{};
            this->ga->setColor(Color::gray);
            int c = this->ch * 3 / 2;
            int a = this->cx + this->cw * 7 + this->ch;
            int b = this->cy + this->ch * 3 - this->ch * 3 / 2 / 2;
            this->ga->fillOval(a, b, c + 1, c + 1);
            int i = 0;
            xs[i] = a + c - c / 4 + 1;
            ys[i++] = b + c / 2;
            xs[i] = a + c / 4 + 1;
            ys[i++] = b + c / 4;
            xs[i] = xs[i - 1];
            ys[i++] = b + c - c / 4;
            xs[i] = xs[0];
            ys[i++] = ys[0];
            this->ga->setColor(Color::white);
            this->ga->fillPolygon(xs, ys, i);
            this->ga->setColor(Color::gray);
            this->ga->drawPolygon(xs, ys, i);
            if (!state) {
                this->incrementCalendar();
            }
        }
    }

    bool handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                this->mymouse(e.x, e.y, true);
                break;
            }
            case 502: {
                this->mymouse(e.x, e.y, false);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    std::string daytostr(int i) {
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
        }
        return "?";
    }

    void paint(Graphics& g) {
        Rectangle r = this->bounds();
        this->ga = &g;
        this->mypaint(true);
    }

    void newselection(Date d) {
        Graphics& g = *this->ga;
        Date firstday = Date(this->thisyear, this->thismonth, this->dayone);
        int dayoffirst = firstday.getDay();
        Font f = Font("System", 0, this->fs);
        bool curmo = this->todaydate.getMonth() == this->thismonth && this->todaydate.getYear() == this->thisyear;
        int curd = this->todaydate.getDate();
        int dayspermonth = this->getDaysPerMonth(this->thismonth);
        bool drawselp = false;
        int oldseld = -1;
        if (curmo && d.getDate() < curd) {
            return;
        }
        if (this->seldate.millis != 0) {
            drawselp = this->seldate.getMonth() == d.getMonth();
            oldseld = this->seldate.getDate();
        }
        this->seldate = d;
        bool selmo = this->thismonth == this->seldate.getMonth() && this->thisyear == this->seldate.getYear();
        int seld = this->seldate.getDate();
        this->ff.senddate = this->seldate;
        int j = dayoffirst;
        int x = this->cx;
        int y = this->cy;
        x += j * this->cw;
        int myw = g.getFontMetrics().stringWidth("2");
        int i = 1;
        while (i < dayspermonth + 1) {
            if (j % 7 == 0 && j != 0) {
                y += this->ch;
                x = this->cx;
            }
            if (drawselp && i == oldseld || seld == i) {
                if (!curmo) {
                    if (selmo && i == seld) {
                        g.setColor(Color::red);
                        g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                        g.setColor(Color::white);
                        g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                    } else {
                        g.setColor(Color::white);
                        g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                        g.setColor(Color::black);
                        g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                    }
                } else if (i < curd) {
                    g.setColor(Color::white);
                    g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                    g.setColor(Color::lightGray);
                    g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                } else if (selmo && i == seld) {
                    g.setColor(Color::red);
                    g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                    g.setColor(Color::white);
                    g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                } else if (i == curd) {
                    g.setColor(Color::gray);
                    g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                    g.setColor(Color::white);
                    g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                } else {
                    g.setColor(Color::white);
                    g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                    g.setColor(Color::black);
                    g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
                }
            }
            x += this->cw;
            g.setColor(Color::black);
            ++i;
            ++j;
        }
    }

    void mypaint(bool redrawp) {
        int seld;
        bool selmo;
        Rectangle r = this->bounds();
        Graphics& g = *this->ga;
        this->cw = 32;
        this->ch = 16;
        int x = this->cw;
        int y = this->ch;
        if (redrawp) {
            g.setColor(Color::lightGray);
            g.fillRect(0, 0, r.width, r.height);
        }
        Date firstday = Date(this->thisyear, this->thismonth, this->dayone);
        int dayoffirst = firstday.getDay();
        bool curmo = this->todaydate.getMonth() == this->thismonth && this->todaydate.getYear() == this->thisyear;
        int curd = this->todaydate.getDate();
        int dayspermonth = this->getDaysPerMonth(this->thismonth);
        this->seldate = this->ff.senddate;
        if (this->seldate.millis != 0) {
            selmo = this->thismonth == this->seldate.getMonth() && this->thisyear == this->seldate.getYear();
            seld = this->seldate.getDate();
        } else {
            selmo = false;
            seld = -1;
        }
        g.setColor(Color::black);
        this->cx = (r.width - 7 * this->cw) / 2;
        this->cy = (r.height - 7 * this->ch) / 2;
        g.setColor(Color::white);
        g.fillRect(this->cx, this->cy, this->cw * 7, this->ch * 6);
        Font f = Font("System", 0, 12);
        g.setFont(f);
        g.setColor(Color::darkGray);
        g.drawString(this->caltitle, this->cx + (7 * this->cw - g.getFontMetrics().stringWidth(this->caltitle)) / 2 + 1, this->cy - 3 - this->ch * 3 / 4);
        f = Font("System", 0, this->fs);
        g.setFont(f);
        g.setColor(Color::gray);
        int i = 0;
        while (i < 7) {
            std::string s = this->daytostr(i);
            g.drawString(s, this->cx + 1 + i * this->cw + (this->cw - g.getFontMetrics().stringWidth(s)) / 2, this->cy - 3);
            ++i;
        }
        i = 0;
        while (i <= 7) {
            g.drawLine(this->cx + i * this->cw, this->cy, this->cx + i * this->cw, this->cy + 6 * this->ch);
            ++i;
        }
        int j = 0;
        while (j <= 6) {
            g.drawLine(this->cx, this->cy + this->ch * j, this->cx + 7 * this->cw, this->cy + this->ch * j);
            ++j;
        }
        g.setColor(Color::black);
        j = dayoffirst;
        x = this->cx;
        y = this->cy;
        x += j * this->cw;
        int myw = g.getFontMetrics().stringWidth("2");
        i = 1;
        while (i < dayspermonth + 1) {
            if (j % 7 == 0 && j != 0) {
                y += this->ch;
                x = this->cx;
            }
            if (selmo && i == seld) {
                g.setColor(Color::red);
                g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                g.setColor(Color::white);
                g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
            } else if (curmo && i < curd) {
                g.setColor(Color::lightGray);
                g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
            } else if (curmo && i == curd) {
                g.setColor(Color::gray);
                g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
                g.setColor(Color::white);
                g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
            } else {
                g.drawString(std::to_string(i), x + (i >= 10 ? (this->cw - myw * 2) / 2 : (this->cw - myw) / 2), y + this->ch - 3);
            }
            x += this->cw;
            g.setColor(Color::black);
            ++i;
            ++j;
        }
        x = this->cx;
        y = this->cy;
        j = dayoffirst;
        i = 0;
        while (i < j) {
            g.setColor(Color::lightGray);
            g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
            x += this->cw;
            ++i;
        }
        i = 1;
        while (i <= dayspermonth) {
            if (j % 7 == 0 && j != 0) {
                y += this->ch;
                x = this->cx;
            }
            x += this->cw;
            ++i;
            ++j;
        }
        i += dayoffirst;
        while (i <= 42) {
            if (j % 7 == 0) {
                y += this->ch;
                x = this->cx;
            }
            g.setColor(Color::lightGray);
            g.fillRect(x + 1, y + 1, this->cw - 1, this->ch - 1);
            x += this->cw;
            ++i;
            ++j;
        }
        g.setColor(Color::gray);
        int a = this->cx - this->ch * 5 / 2;
        int b = this->cy + this->ch * 3 - this->ch * 3 / 2 / 2;
        int c = this->ch * 3 / 2;
        g.drawOval(a, b, c, this->ch * 3 / 2);
        int xs[4]{};
        int ys[4]{};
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
            g.setColor(Color::lightGray);
        } else {
            g.setColor(Color::white);
        }
        g.fillPolygon(xs, ys, i);
        g.setColor(Color::gray);
        g.drawPolygon(xs, ys, i);
        g.setColor(Color::gray);
        a = this->cx + this->cw * 7 + this->ch;
        b = this->cy + this->ch * 3 - this->ch * 3 / 2 / 2;
        c = this->ch * 3 / 2;
        g.drawOval(a, b, c, this->ch * 3 / 2);
        i = 0;
        xs[i] = a + c - c / 4 + 1;
        ys[i++] = b + c / 2;
        xs[i] = a + c / 4 + 1;
        ys[i++] = b + c / 4;
        xs[i] = xs[i - 1];
        ys[i++] = b + c - c / 4;
        xs[i] = xs[0];
        ys[i++] = ys[0];
        g.setColor(Color::white);
        g.fillPolygon(xs, ys, i);
        g.setColor(Color::gray);
        g.drawPolygon(xs, ys, i);
    }
};

}
