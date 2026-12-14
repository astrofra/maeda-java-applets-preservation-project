// cal1 follows the inspected CFR and Java desktop reconstruction, in method order.
#include "host.hpp"
#include <algorithm>
#include <iostream>
#include <limits>

namespace {
int javaInt(std::int64_t value) {
    const auto bits = static_cast<std::uint32_t>(value);
    if (bits <= std::uint32_t(std::numeric_limits<int>::max())) return int(bits);
    return int(std::int64_t(bits) - (1LL << 32));
}

class cal1 : public Artwork {
    int cbl{};
    int cbr{};
    int cbt{};
    int cbb{};
    int cbw{};
    int cbh{};
    bool paintcalledp = false;
    bool gw = false;
    std::int64_t maxsc = 6220800LL;
    int mx{};
    int my{};
    bool mbutton = false;
    std::int64_t TC{};
    int ndays{};
    int ddx = 6;
    int marg97x{};
    int marg98y{};
    int marg97y{};
    int marg98x{};
    std::int64_t mmval{};
    std::int64_t mmvalfoc{};
    std::int64_t lastsctick = -1LL;
    std::int64_t lastsctick2 = -1LL;
    std::int64_t sccnt{};
    double sccntval = 1.0;
    std::int64_t sctickupdaterate = 100LL;
    std::int64_t transval{};
    std::int64_t maxdisp{};
    int maxdisplayfontsize = 72;
    bool i_am_a_macp = false;
    std::string stmo[12]{"JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"};
    int stmo_lens[12]{};
    std::int64_t dimo[12]{31LL, 28LL, 31LL, 30LL, 31LL, 30LL, 31LL, 31LL, 30LL, 31LL, 30LL, 31LL};
    std::string stdy[31]{};
    int stdy_lens[31]{};
    std::int64_t dimc[12]{};
    std::string sthr[24]{};
    int sthr_lens[24]{};
    std::string stmin[60]{};
    int stmin_lens[60]{};
    std::string stnum[15]{};
    int stnum_lens[15]{};
    std::string stsp[4]{};
    int stsp_lens[4]{};
    std::int64_t elem_sec = 60LL;
    std::int64_t elem_min = 60LL * elem_sec;
    std::int64_t elem_hr = 60LL * elem_min;
    std::int64_t elem_day = 24LL * elem_hr;
    std::int64_t cursecval{};
    std::int64_t curminval{};
    std::int64_t curhrval{};
    std::int64_t curdyval{};
    std::int64_t curmoval{};
    int dayfudge{};
    std::string styearstart{};
    std::string styearend{};
    int styearstart_len = -1;
    int styearend_len = -1;
    bool macpatchonp = true;
    std::int64_t incs_persec = 20LL;
    std::int64_t maxsccnt = 1000LL;
    int maxscum = 3;
    int steps[4]{150, 250, 350, 450};
    std::int64_t stepscum[4]{};
    bool istep = false;
    Image shisim{nullptr, SDL_FreeSurface};
    int shisimw{};
    int shisimh{};
    int shisimdx{};
    int shisimdy{};
    Image maedaim{nullptr, SDL_FreeSurface};
    int maedaimw{};
    int maedaimh{};
    std::int64_t basetypesize = 10LL;
    std::int64_t scn = 1LL;
    std::int64_t focusval{};

    void cachestrlens(Graphics& graphics) {
        graphics.setFont(Font("Helvetica", 0, this->maxdisplayfontsize));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        this->stsp[0] = "am";
        this->stsp[1] = "pm";
        this->stsp[2] = "HAPPY NEW YEAR";
        int n = 0;
        while (n < 3) {
            this->stsp_lens[n] = fontMetrics.stringWidth(this->stsp[n]);
            ++n;
        }
        n = 0;
        while (n < 12) {
            this->stmo_lens[n] = fontMetrics.stringWidth(this->stmo[n]);
            ++n;
        }
        n = 0;
        while (n < 31) {
            this->stdy[n] = "/" + std::to_string(n + 1);
            this->stdy_lens[n] = fontMetrics.stringWidth(this->stdy[n]);
            ++n;
        }
        n = 0;
        while (n < 24) {
            this->sthr[n] = std::to_string(n % 12);
            if (n % 12 == 0) {
                this->sthr[n] = "12";
            }
            this->sthr[n] = " " + this->sthr[n];
            this->sthr_lens[n] = fontMetrics.stringWidth(this->sthr[n]);
            ++n;
        }
        n = 0;
        while (n < 60) {
            this->stmin[n] = (n < 10 ? "0" : "") + std::to_string(n);
            this->stmin[n] = ":" + this->stmin[n];
            this->stmin_lens[n] = fontMetrics.stringWidth(this->stmin[n]);
            ++n;
        }
        n = 0;
        while (n < 15) {
            this->stnum[n] = std::to_string(n + 1);
            this->stnum_lens[n] = fontMetrics.stringWidth(this->stnum[n]);
            ++n;
        }
    }

    void calccurvals() {
        Date date(currentTimeMillisForArtwork());
        this->curmoval = date.getMonth();
        this->curdyval = (std::int64_t)(date.getDate() - this->dayfudge) + this->dimc[(int)this->curmoval] - 1LL;
        this->curhrval = date.getHours();
        this->curminval = date.getMinutes();
        this->cursecval = date.getSeconds();
        this->curdyval *= this->elem_day;
        this->curhrval = this->curdyval + this->curhrval * this->elem_hr;
        this->curminval = this->curhrval + this->curminval * this->elem_min;
        this->cursecval = this->curminval + this->cursecval * this->elem_sec;
    }

    void calcfeb() {
        int n;
        int n2;
        Date date(currentTimeMillisForArtwork());
        Date date2(date.getYear(), 11, 1);
        if (date2.getDate() == 2) {
            std::clog << "Found mac date problem but am not compensating..." << '\n';
            this->dayfudge = 0;
        }
        int n3 = (n2 = 1900 + (n = date.getYear())) % 4 == 0 ? (n2 % 100 == 0 && n2 % 400 != 0 ? 28 : 29) : 28;
        this->dimo[1] = n3;
        int n4 = 0;
        this->ndays = 0;
        while (n4 < 12) {
            this->ndays = (int)((std::int64_t)this->ndays + this->dimo[n4]);
            ++n4;
        }
        std::int64_t l = 0LL;
        n4 = 0;
        while (n4 < 12) {
            this->dimc[n4] = l;
            l += this->dimo[n4];
            ++n4;
        }
        this->styearstart = std::to_string(1900 + n);
        this->styearend = std::to_string(1900 + n + 1);
        ++this->ndays;
        this->marg97y = (this->cbh - this->ndays) / 2;
        this->marg97x = this->cbw - this->ndays;
        this->marg97x = this->cbw - this->cbh + this->marg97y;
        this->marg98x = 0;
        this->marg98y = (this->cbh - this->ndays) / 2;
        this->maxdisp = this->elem_day * (std::int64_t)(this->ndays - 1);
    }

    void initpaints(Graphics& graphics) {
        if (this->paintcalledp) {
            return;
        }
        this->paintcalledp = true;
        if (this->gw) {
            return;
        }
        this->cbl = 0;
        this->cbr = 460;
        this->cbw = 460;
        this->cbh = 400;
        this->cbt = 0;
        this->cbb = this->cbh;
        this->gw = true;
        this->calcfeb();
        this->cachestrlens(graphics);
        this->lastsctick = -1LL;
        std::int64_t l = this->dimc[10];
        std::int64_t l2 = this->elem_day;
        std::int64_t l3 = (l * l2 - 10000000LL) * this->maxsc / this->elem_day + 200LL;
        std::clog << "Check sum is " << l3 << " versus an expected " << 1879123400 << '\n';
        std::clog << "Mac patch is " << (this->macpatchonp ? "ON" : "OFF") << '\n';
        if (l3 == 1879123400LL) {
            std::clog << "I am a windows machine, no need for patch." << '\n';
            return;
        }
        if (!this->macpatchonp) {
            std::clog << "I will pretend I'm a windows machine and live dangerously." << '\n';
            return;
        }
        std::clog << "I am a macOS machine; loading patch..." << '\n';
        this->maxsc = 1728LL;
        this->maxscum = 1;
        this->i_am_a_macp = true;
        std::clog << "Done." << '\n';
    }

    std::int64_t magicfun(std::int64_t l) {
        std::int64_t l2;
        int n;
        std::int64_t l3;
        if (!this->istep) {
            l3 = 0LL;
            n = 0;
            while (n < 4) {
                this->stepscum[n] = l3 += (std::int64_t)this->steps[n];
                ++n;
            }
            this->maxsccnt = l3;
            this->istep = true;
        }
        l3 = 1LL;
        std::int64_t l4 = -1LL;
        int n2 = 0;
        std::int64_t l5 = 0LL;
        n = 0;
        while (n < 4) {
            if (l < this->stepscum[n]) {
                l4 = l - l5;
                n2 = n;
                l3 = this->steps[n];
                break;
            }
            l5 = this->stepscum[n];
            ++n;
        }
        switch (n2) {
            case 0: {
                l2 = 71LL * l4 / l3 + 1LL;
                break;
            }
            case 1: {
                l2 = 1656LL * l4 / l3 + 72LL;
                break;
            }
            case 2: {
                l2 = 101952LL * l4 / l3 + 1728LL;
                break;
            }
            case 3: {
                l2 = 6117120LL * l4 / l3 + 103680LL;
                break;
            }
            default: {
                l2 = 6220800LL;
            }
        }
        return l2;
    }

    bool redraw(Graphics& graphics) {
        int n;
        int n2;
        std::int64_t l;
        std::int64_t l2;
        if (!this->gw) {
            return false;
        }
        if (this->mbutton) {
            if (this->sccnt == 0LL) {
                this->focusval = this->mmval * this->elem_day;
                this->mmvalfoc = this->mmval;
            } else {
                l2 = this->focusval - this->mmvalfoc * this->elem_day / this->scn;
                this->focusval = l = this->mmval * this->elem_day / this->scn + l2;
                this->mmvalfoc = this->mmval;
            }
            l2 = this->TC - this->lastsctick;
            std::int64_t l3 = this->incs_persec * l2 / 1000LL;
            if (l3 >= 1LL) {
                this->lastsctick += 1000LL * l3 / this->incs_persec;
            } else {
                return false;
            }
            this->sccnt += l3;
            this->scn = this->magicfun(this->sccnt);
            if (this->maxsccnt <= this->sccnt) {
                this->scn = this->maxsc;
                this->sccnt = this->maxsccnt;
            } else if (this->scn >= this->maxsc) {
                this->sccnt = this->stepscum[this->maxscum];
            }
        } else {
            if (this->sccnt <= 0LL) {
                this->focusval = this->mmval * this->elem_day;
                this->mmvalfoc = this->mmval;
                this->sccnt = 0LL;
            }
            if (this->lastsctick2 == -1LL) {
                this->lastsctick2 = this->TC;
            } else {
                l2 = this->TC - this->lastsctick2;
                std::int64_t l4 = this->incs_persec * l2 / 1000LL;
                if (l4 >= 1LL) {
                    this->lastsctick2 += 1000LL * l4 / this->incs_persec;
                } else {
                    return false;
                }
                this->sccnt -= l4;
                if (this->sccnt < 0LL) {
                    this->sccnt = 0LL;
                }
                this->scn = this->magicfun(this->sccnt);
            }
            if (this->sccnt < (std::int64_t)this->steps[0]) {
                l2 = this->focusval - this->mmvalfoc * this->elem_day / this->scn;
                l = this->focusval - this->mmvalfoc * this->elem_day;
                if (l2 > 0LL) {
                    if (l < 0LL) {
                        this->focusval += l / (this->sccnt + 1LL);
                        this->mmvalfoc = (this->focusval - l2) * this->scn / this->elem_day;
                    } else if (l > 0LL) {
                        this->focusval += l / (this->sccnt + 1LL);
                        this->mmvalfoc = (this->focusval - l2) * this->scn / this->elem_day;
                    }
                }
            }
        }
        graphics.setColor(Color::black);
        graphics.fillRect(0, 0, this->cbw, this->cbh);
        graphics.drawImage(this->shisim, this->cbw - this->shisimw - this->shisimdx, this->cbh - this->shisimdy - this->shisimh, this);
        if (this->sccnt < 48LL) {
            graphics.drawImage(this->maedaim, this->cbw - this->maedaimw - 2 + (int)this->sccnt, 14 - (int)this->sccnt, this);
        }
        graphics.setColor(Color::lightGray);
        graphics.setFont(Font("Helvetica", 0, 15));
        graphics.drawString(std::to_string(this->scn) + "X", 3, 16);
        if (this->scn >= this->maxsc) {
            graphics.drawString(" (MAX)", graphics.getFontMetrics().stringWidth(std::to_string(this->scn) + "X") + 3, 16);
        }
        if ((n2 = this->mx) < this->marg97x - this->marg97y) {
            n2 = this->marg97x - this->marg97y;
        }
        if ((n = ((n2 -= this->marg97x + this->marg97y) + (this->cbh - this->my)) / 2) < 0) {
            n = 0;
            this->focusval -= this->elem_day / this->scn;
            std::clog << this->TC << "adj " << '\n';
        }
        if (n >= this->ndays - 1) {
            n = this->ndays - 1;
            this->focusval += this->elem_day / this->scn;
            std::clog << this->TC << "2adj " << '\n';
        }
        if (this->focusval < 0LL) {
            this->focusval = 0LL;
        }
        if (this->focusval > this->maxdisp) {
            this->focusval = this->maxdisp;
        }
        graphics.setColor(Color::red);
        graphics.drawLine(this->marg97x + n + this->ddx + 1, this->cbh - n - this->ddx + 1 - this->marg98y, this->marg97x + n - this->ddx + 1, this->cbh - (n - this->ddx) + 1 - this->marg98y);
        graphics.drawLine(n + this->ddx + 2 + this->marg97x, this->cbh - n - this->ddx + 1 - this->marg98y, n - this->ddx + 2 + this->marg97x, this->cbh - (n - this->ddx) + 1 - this->marg98y);
        graphics.drawLine(n + 1 + this->marg97x, this->cbh - n + 1 - this->marg98y, n + this->ddx + 1 + this->marg97x, this->cbh - n + 1 - this->marg98y);
        this->drawdisp(graphics);
        this->mmval = n;
        graphics.setColor(Color::white);
        graphics.setFont(Font("Helvetica", 0, 12));
        if (this->styearstart_len < 0) {
            this->styearstart_len = graphics.getFontMetrics().stringWidth(this->styearstart);
            this->styearend_len = graphics.getFontMetrics().stringWidth(this->styearend);
        }
        graphics.drawString(this->styearstart, this->cbl + this->marg97x - this->styearstart_len, this->cbb - 4);
        graphics.drawString(this->styearend, this->cbr - this->styearend_len - this->marg98y, this->cbt + this->marg98y);
        return true;
    }

    void drawrefline(Graphics& graphics) {
        graphics.drawLine(this->cbl + this->marg97x, this->cbh - this->marg97y, this->cbr, 0);
    }

    void drawtick(Graphics& graphics, int n) {
        graphics.drawLine(this->marg97x + n, this->cbh - (this->marg97y + n), this->marg97x + n + 1, this->cbh - (this->marg97y + n));
    }

    void drawdisp(Graphics& graphics) {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        std::int64_t l;
        int n7;
        std::int64_t l2 = this->focusval - this->mmvalfoc * this->elem_day / this->scn;
        int n8 = this->maxdisplayfontsize;
        int n9 = 0;
        while (n9 < 11) {
            if (this->dimc[n9 + 1] * this->elem_day > l2) break;
            ++n9;
        }
        int n10 = n9;
        std::int64_t l3 = this->dimc[n10] * this->elem_day;
        int n11 = (int)(this->elem_day * this->scn / this->elem_day);
        n9 = 0;
        while ((std::int64_t)n9 < this->dimo[n10] - 1LL) {
            if (((std::int64_t)(n9 + 1) + this->dimc[n10]) * this->elem_day > l2) break;
            ++n9;
        }
        int n12 = n9;
        std::int64_t l4 = (std::int64_t)n12 * this->elem_day + l3;
        int n13 = (int)(this->elem_hr * this->scn / this->elem_day);
        std::int64_t l5 = l4;
        while (l5 < l2) {
            l5 += this->elem_hr;
        }
        if ((l5 -= this->elem_hr) < 0LL) {
            l5 = 0LL;
        }
        int n14 = (int)(this->elem_min * this->scn / this->elem_day);
        std::int64_t l6 = l5;
        while (l6 < l2) {
            l6 += this->elem_min;
        }
        if ((l6 -= this->elem_min) < 0LL) {
            l6 = 0LL;
        }
        int n15 = (int)(this->elem_sec * this->scn / this->elem_day);
        std::int64_t l7 = l6;
        while (l7 < l2) {
            l7 += this->elem_sec;
        }
        if ((l7 -= this->elem_sec) < 0LL) {
            l7 = 0LL;
        }
        int n16 = n7 = std::min(n15, n8);
        graphics.setFont(Font("Helvetica", 0, n7));
        int n17 = n7 * 127 / n8 + 128;
        Color color = Color(n17, n17, n17);
        graphics.setColor(color);
        if (n15 > 1 && !this->i_am_a_macp) {
            l = l7;
            while ((n6 = javaInt((l - this->focusval) * this->scn / this->elem_day + this->mmvalfoc)) <= this->ndays) {
                if (l == this->cursecval) {
                    graphics.setColor(Color::red);
                }
                this->drawtick(graphics, n6);
                n9 = (int)(l / this->elem_sec % 60LL);
                n5 = n6 + this->marg97x;
                n4 = n5 - this->stmin_lens[n9] * n7 / 72;
                n3 = this->cbh - (this->marg97y + n6);
                if (n16 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this->stmin[n9], n4, n3);
                }
                if (l == this->cursecval) {
                    graphics.setColor(color);
                }
                l += this->elem_sec;
                if (n6 < this->ndays) continue;
                break;
            }
        } else {
            this->drawrefline(graphics);
            n6 = javaInt((this->cursecval - this->focusval) * this->scn / this->elem_day + this->mmvalfoc);
            graphics.setColor(Color::red);
            this->drawtick(graphics, n6);
        }
        int n18 = n7 = std::min(n8, n14);
        graphics.setFont(Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = Color(n17, n17, n17);
        graphics.setColor(color);
        if (n14 > 1) {
            l = l6;
            while ((n6 = javaInt((l - this->focusval) * this->scn / this->elem_day + this->mmvalfoc)) <= this->ndays) {
                this->drawtick(graphics, n6);
                n9 = (int)(l / this->elem_min % 60LL);
                n2 = (int)(l / this->elem_hr % 24LL);
                n = this->stmin_lens[n9] * n7 / 72 + this->stmin_lens[0] * n16 / 72;
                n5 = n6 + this->marg97x;
                n4 = n5 - n;
                n3 = this->cbh - (this->marg97y + n6);
                if (l == this->curminval) {
                    graphics.setColor(Color::red);
                }
                if (n18 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this->stmin[n9], n4, n3);
                    graphics.drawString(this->sthr[n2], n4 - this->sthr_lens[n2] * n7 / 72, n3);
                    graphics.drawString(this->stsp[n2 >= 12 ? 1 : 0], n5, n3);
                }
                if (l == this->curminval) {
                    graphics.setColor(color);
                }
                l += this->elem_min;
                if (n6 < this->ndays) continue;
                break;
            }
        } else {
            this->drawrefline(graphics);
            graphics.setColor(Color::red);
            n6 = javaInt((this->curminval - this->focusval) * this->scn / this->elem_day + this->mmvalfoc);
            this->drawtick(graphics, n6);
        }
        int n19 = n7 = std::min(n8, n13);
        graphics.setFont(Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = Color(n17, n17, n17);
        graphics.setColor(color);
        if (n13 > 1) {
            l = l5;
            while ((n6 = javaInt((l - this->focusval) * this->scn / this->elem_day + this->mmvalfoc)) <= this->ndays) {
                this->drawtick(graphics, n6);
                n9 = (int)(l / this->elem_hr % 24LL);
                n5 = n6 + this->marg97x;
                n = this->stmin_lens[0] * n18 / 72 + this->stmin_lens[0] * n16 / 72;
                n4 = n5 - this->sthr_lens[n9] * n7 / 72 - n;
                n3 = this->cbh - (this->marg97y + n6);
                if (l == this->curhrval) {
                    graphics.setColor(Color::red);
                }
                if (n19 < 5) {
                    graphics.drawLine(n4, n3, n5, n3);
                } else {
                    graphics.drawString(this->sthr[n9], n4, n3);
                }
                graphics.drawString(this->stsp[n9 >= 12 ? 1 : 0], n5, n3);
                if (l == this->curhrval) {
                    graphics.setColor(color);
                }
                l += this->elem_hr;
                if (n6 < this->ndays) continue;
                break;
            }
        } else {
            this->drawrefline(graphics);
            n6 = javaInt((this->curhrval - this->focusval) * this->scn / this->elem_day + this->mmvalfoc);
            graphics.setColor(Color::red);
            this->drawtick(graphics, n6);
        }
        int n20 = n7 = std::min(n8, n11);
        graphics.setFont(Font("Helvetica", 0, n7));
        n17 = n7 * 127 / n8 + 128;
        color = Color(n17, n17, n17);
        graphics.setColor(color);
        n9 = n10;
        n2 = 0;
        l = this->elem_day * this->dimc[n9];
        while (l < l4) {
            l += this->elem_day;
            ++n2;
        }
        if (n11 > 1) {
            std::int64_t l8 = l4;
            while ((n6 = javaInt((l8 - this->focusval) * this->scn / this->elem_day + this->mmvalfoc)) <= this->ndays) {
                n3 = this->cbh - (this->marg97y + n6);
                if (l8 == this->curdyval) {
                    graphics.setColor(Color::red);
                }
                this->drawtick(graphics, n6);
                n = this->sthr_lens[0] * n19 / 72 + this->stmin_lens[0] * n18 / 72 + this->stmin_lens[0] * n16 / 72;
                int n21 = this->stnum_lens[n9] * n7 / 72;
                n4 = n6 + this->marg97x - this->stdy_lens[n2] * n7 / 72 - n;
                if (n20 < 5) {
                    graphics.drawLine(n6 + this->marg97x, n3, n4, n3);
                } else {
                    graphics.drawString(this->stdy[n2], n4, n3);
                }
                if (n2 > 0) {
                    graphics.drawString(this->stnum[n9], n4 - n21, n3);
                }
                if (l8 == this->curdyval) {
                    graphics.setColor(color);
                }
                l8 += this->elem_day;
                if ((std::int64_t)(++n2) >= this->dimo[n9]) {
                    n2 = 0;
                    if (++n9 >= 12) break;
                }
                if (n6 < this->ndays) continue;
                break;
            }
        } else {
            this->drawrefline(graphics);
            graphics.setColor(Color::red);
            n6 = javaInt((this->curdyval - this->focusval) * this->scn / this->elem_day + this->mmvalfoc);
            this->drawtick(graphics, n6);
        }
        n7 = std::min(n8, 11 + (int)this->scn);
        graphics.setFont(Font("Helvetica", 0, n7));
        color = Color::white;
        graphics.setColor(color);
        n9 = n10;
        while (n9 < 12) {
            n6 = javaInt((this->dimc[n9] * this->elem_day - this->focusval) * this->scn / this->elem_day + this->mmvalfoc);
            if (n6 > this->ndays) break;
            if ((std::int64_t)n9 == this->curmoval) {
                graphics.setColor(Color::red);
            }
            this->drawtick(graphics, n6);
            n = this->stdy_lens[0] * n20 / 72 + this->sthr_lens[0] * n19 / 72 + this->stmin_lens[0] * n18 / 72 + this->stmin_lens[0] * n16 / 72;
            graphics.drawString(this->stmo[n9], n6 + this->marg97x - (this->stmo_lens[n9] * n7 / 72 + n), this->cbh - (this->marg97y + n6));
            if ((std::int64_t)n9 == this->curmoval) {
                graphics.setColor(color);
            }
            ++n9;
        }
    }

    bool engine = false;
    bool initialized = false;
    double nextUpdate = 0;
    std::int64_t wallTime = 0;

    std::int64_t currentTimeMillisForArtwork() const { return wallTime; }
    void start() { engine = true; }
    void stop() { engine = false; }

public:
    void init(const std::string& assets) override {
        // Original HTML parameter: macpatch=false. GIFs are synchronously decoded.
        macpatchonp = false;
        shisim = getImage(assets + "shiseido.gif");
        maedaim = getImage(assets + "maeda.gif");
        maedaimw = maedaim->w;
        maedaimh = maedaim->h;
        shisimw = shisim->w;
        shisimh = shisim->h;
        shisimdx = 4;
        shisimdy = 3;
        start();
    }

    bool run(Graphics& graphics, std::int64_t now, double monotonic) override {
        if (!engine || monotonic < nextUpdate) return false;
        wallTime = now;
        if (!initialized) {
            initpaints(graphics);
            initialized = true;
        }
        TC = currentTimeMillisForArtwork();
        calccurvals();
        const bool changed = redraw(graphics);
        nextUpdate = monotonic + 30;
        return changed;
    }

    void handleEvent(Event event, std::int64_t now) override {
        switch (event.id) {
            case 503:
            case 506:
                mx = event.x;
                my = event.y;
                return;
            case 501:
                if (lastsctick == -1) lastsctick = now;
                else lastsctick2 = -1;
                // The Java press falls through to the release handler.
            case 502:
                if (event.id == 502) {
                    lastsctick = -1;
                    lastsctick2 = -1;
                }
                mx = event.x;
                my = event.y;
                mbutton = event.id == 501;
                return;
        }
    }

    int inspect(int field) const override {
        switch (field) {
            case 0: return static_cast<int>(scn);
            case 1: return static_cast<int>(sccnt);
            case 2: return mbutton;
            case 3: return static_cast<int>(curmoval);
            case 4: return ndays;
            default: return -1;
        }
    }
};
}

AppletPage page() { return {"Calendar #2 — Line", 460, 400, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new cal1); }
