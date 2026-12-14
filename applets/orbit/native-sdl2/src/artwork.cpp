// Four Java classes retain their recovered clock and drawing call order.
#include "host.hpp"
#include <cmath>
#include <iostream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;

// A supplied clock is used for deterministic comparisons. The live host lets
// each recovered clock read occur at its original call site.
struct Clock {
    std::int64_t now = 0;
    bool fixed = false;
    std::int64_t operator()() const { return fixed ? now : currentTimeMillis(); }
};

struct efloatsin {
    const Clock& clock;
    std::int64_t t = -1LL;
    std::int64_t dur;
    float a;
    float b;

    efloatsin(const Clock& clock, float f, float f2, int n) : clock(clock) {
        this->a = f;
        this->b = f2;
        this->dur = n;
    }

    float val() {
        if (this->t == -1LL) {
            this->t = clock();
            return this->a;
        }
        std::int64_t l = clock();
        std::int64_t l2 = l - this->t;
        double d = (double)l2 * 2.0 * pi / (double)this->dur;
        return (float)((double)(this->b - this->a) * std::sin(d) + 0.0) + this->a;
    }
};

struct eint {
    const Clock& clock;
    std::int64_t t = -1LL;
    std::int64_t dur;
    bool donep = false;
    int a;
    int b;

    void rewind() {
        this->t = -1LL;
        this->donep = false;
    }

    eint(const Clock& clock, int n, int n2, int n3) : clock(clock) {
        this->a = n;
        this->b = n2;
        this->dur = n3;
    }

    int val() {
        if (this->t == -1LL) {
            this->t = clock();
            return this->a;
        }
        std::int64_t l = clock();
        if (l - this->t >= this->dur) {
            this->donep = true;
            return this->b;
        }
        return (int)((l - this->t) * (std::int64_t)(this->b - this->a) / this->dur) + this->a;
    }
};

struct orbit {
    const Clock& clock;
    double h{};
    double k{};
    double a;
    double startt;
    Rectangle bds;
    Font myf{"Helvetica", 0, 10};
    int lmaj{};
    int lmin{};
    efloatsin alpha;
    int dayoff{};
    const std::int64_t cyclet = 7500LL;
    double speed = 0.08726646259971647;
    int n{};
    double dt{};
    int ndays = 30;
    std::string monthstring;
    std::string daystring;
    int thismonth{};
    int thisyear{};
    int thisday{};
    int mstrlen{};

    double d2r(double d) {
        return d * pi / 180.0;
    }

    void setdate() {
        Date date(clock());
        Date date2(date.getYear(), 11, 1);
        if (date2.getDate() == 2) {
            std::clog << "Mac Java bug in Date recognized." << '\n';
            this->dayoff = 0;
        }
        this->thisday = date.getDate() - this->dayoff;
        if (this->dayoff == 0) {
            std::clog << "No Autodate adjustment." << '\n';
        } else {
            std::clog << "Autodate adjustment." << '\n';
        }
        this->setMonthString(date);
        this->n = this->ndays;
    }

    void setMonthString(Date date) {
        this->thismonth = date.getMonth();
        this->ndays = this->getDaysPerMonth(this->thismonth);
        this->thisyear = date.getYear();
        switch (this->thismonth) {
            case 0: {
                this->monthstring = "jan ";
                break;
            }
            case 1: {
                this->monthstring = "feb ";
                break;
            }
            case 2: {
                this->monthstring = "mar ";
                break;
            }
            case 3: {
                this->monthstring = "apr ";
                break;
            }
            case 4: {
                this->monthstring = "may ";
                break;
            }
            case 5: {
                this->monthstring = "jun ";
                break;
            }
            case 6: {
                this->monthstring = "jul ";
                break;
            }
            case 7: {
                this->monthstring = "aug ";
                break;
            }
            case 8: {
                this->monthstring = "sep ";
                break;
            }
            case 9: {
                this->monthstring = "oct ";
                break;
            }
            case 10: {
                this->monthstring = "nov ";
                break;
            }
            case 11: {
                this->monthstring = "dec ";
                break;
            }
            default: {
                this->monthstring = "Month ";
            }
        }
        this->daystring = std::to_string(this->thisday) + " " + std::to_string(1900 + this->thisyear);
    }

    int getDaysPerMonth(int n) {
        int n2;
        switch (n) {
            case 0: {
                n2 = 31;
                break;
            }
            case 1: {
                int n3 = 1900 + this->thisyear;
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

    orbit(int n, int n2, int n3, int n4, double d, Rectangle rectangle, const Clock& clock, Font font)
        : clock(clock), alpha(clock, 0.0f, (float)this->d2r(10.0), 15000) {
        this->h = (double)n + 0.5;
        this->k = (double)n2 + 0.5;
        this->lmaj = n3;
        this->lmin = n4;
        this->myf = font;
        this->setdate();
        this->dt = pi * 2 / (double)this->n;
    }

    void draw(Graphics& graphics, bool bl) {
        double d;
        double d2;
        double d3;
        double d4;
        (void)Date(clock());
        std::int64_t l = clock();
        l -= l / 7500LL * 7500LL;
        double d5 = this->startt = (double)l * pi * 2.0 / 7500.0;
        double d6 = this->alpha.val();
        graphics.setFont(this->myf);
        double d7 = std::sin(d6);
        double d8 = std::cos(d6);
        if (bl) {
            graphics.setColor(Color::gray);
        }
        graphics.setColor(Color::white);
        double d9 = d5;
        int n = this->thisday;
        while (n <= this->n) {
            d4 = std::sin(d5);
            d3 = std::cos(d5);
            d2 = (double)this->lmaj * d3 * d8 - (double)this->lmin * d4 * d7 + this->h;
            d = (double)this->lmaj * d3 * d7 + (double)this->lmin * d4 * d8 + this->k;
            if (n == this->thisday) {
                graphics.setColor(Color::red);
                graphics.drawString(this->daystring, (int)d2, (int)d);
            } else {
                graphics.drawString(std::to_string(n), (int)d2, (int)d);
            }
            if (n == this->thisday) {
                graphics.drawString(this->monthstring, (int)d2 - graphics.getFontMetrics().stringWidth(this->monthstring), (int)d);
            }
            if (n == this->thisday) {
                if (bl) {
                    graphics.setColor(Color::gray);
                } else {
                    graphics.setColor(Color::white);
                }
            }
            d5 += this->dt;
            ++n;
        }
        d5 = d9 - this->dt;
        if (bl) {
            graphics.setColor(Color::gray);
        } else {
            graphics.setColor(Color::white);
        }
        n = this->thisday - 1;
        while (n >= 1) {
            d4 = std::sin(d5);
            d3 = std::cos(d5);
            d2 = (double)this->lmaj * d3 * d8 - (double)this->lmin * d4 * d7 + this->h;
            d = (double)this->lmaj * d3 * d7 + (double)this->lmin * d4 * d8 + this->k;
            graphics.drawString(std::to_string(n), (int)d2, (int)d);
            d5 -= this->dt;
            --n;
        }
    }
};

class UniverseCal {
    const Clock& clock;
    Rectangle bounds() const { return {0, 0, 400, 300}; }
    std::vector<orbit> ov;
    bool im = false;
    Image sideim{nullptr, SDL_FreeSurface};
    int sidex{};
    bool engine = false;
    int fsize = 10;
    Font myf{"Helvetica", 0, 10};
    int ld{};
    int sidew{};
    int siddy{};
    int sidexi{};
    int sideyi{};
    Image shisim{nullptr, SDL_FreeSurface};
    int shisimw = 70;
    int shisimh = 16;
    int shisimdx = 8;
    int shisimdy = 8;
    bool tmovablep = false;
    bool mdownkillp = false;
    bool mdownwktimep = false;
    int jtmstrlen{};
    std::string jtmstr = "designed by john maeda";
    std::vector<std::string> jtms;
    std::vector<std::string> wks;
    bool paintcalledp = false;
    int wktimex{};
    std::vector<eint> jtmx;
    std::vector<eint> jtmy;
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    bool recursivepaintcallp = false;
    int dx{};
    int dy{};
    std::int64_t lastmvdrg{};

public:
    UniverseCal(const Clock& clock, const std::string& resources) : clock(clock) {
        jtmstrlen = static_cast<int>(jtmstr.size());
        myf = Font("Helvetica", 0, fsize);
        ld = fsize + 1;
        siddy = 3 + fsize;
        shisim = getImage(resources + "shiseido.gif");
        shisimw = shisim->w;
        shisimh = shisim->h;
        start();
    }

    void start() { engine = true; }
    void stop() { engine = false; }
    bool run(Graphics& graphics, double monotonic) {
        if (!engine || monotonic < nextUpdate) return false;
        paint(graphics);
        redraw(graphics);
        nextUpdate = monotonic + 50;
        return true;
    }

    void paint(Graphics& graphics) {
        if (!paintcalledp) doinits(graphics);
        paintcalledp = true;
        im = true;
    }

    int inspect(int field) const {
        if (field == 0) return static_cast<int>(ov.size());
        if (field == 1) return sidex;
        if (field == 2) return siddy;
        if (field == 3 && !ov.empty()) return ov.front().thismonth;
        if (field == 4 && !ov.empty()) return ov.front().lmaj;
        return -1;
    }
private:
    double nextUpdate = 0;
    void doinits(Graphics& graphics) {
        Rectangle rectangle = this->bounds();
        graphics.setFont(this->myf);
        int n = graphics.getFontMetrics().stringWidth("59") + 6;
        this->ov.emplace_back(rectangle.width / 2, rectangle.height / 2, 300, 100, 0.0, rectangle, clock, this->myf);
        int n2 = this->ld * 60 + this->siddy;
        this->sideim = createImage(n, n2);
        this->sidew = n;
        this->jtmx.reserve(this->jtmstr.size() + 1);
        this->jtmy.reserve(this->jtmstr.size() + 1);
        this->jtms.resize(this->jtmstr.size() + 1);
        this->wks.resize(7);
        this->wks[0] = "S ";
        this->wks[1] = "M ";
        this->wks[2] = "T ";
        this->wks[3] = "W ";
        this->wks[4] = "T ";
        this->wks[5] = "F ";
        this->wks[6] = "S ";
        graphics.setFont(this->myf);
        int n3 = (rectangle.width - graphics.getFontMetrics().stringWidth(this->jtmstr)) / 2 + 1;
        int n4 = rectangle.height / 2 + this->fsize / 2;
        int n5 = 800;
        int n6 = 0;
        while (n6 < this->jtmstrlen) {
            this->jtmx.emplace_back(clock, 0, n3, n5);
            this->jtmy.emplace_back(clock, 0, n4, n5);
            this->jtms[n6] = std::string(1, this->jtmstr[n6]);
            n3 += graphics.getFontMetrics().stringWidth(this->jtms[n6]);
            n5 += 80;
            ++n6;
        }
        this->jtmx.emplace_back(clock, 0, 10, n5 += 1500);
        this->jtmy.emplace_back(clock, 0, 10, n5);
        this->jtmrewind();
        this->sidex = this->sidew;
        Graphics graphics2 = Graphics::forImage(this->sideim, graphics.typeface());
        graphics2.setFont(this->myf);
        this->sidexi = this->sidex;
        this->sideyi = this->siddy;
        graphics2.setColor(Color::darkGray);
        graphics2.fillRect(0, 0, n, n2);
        graphics2.setColor(Color::gray);
        n6 = 0;
        n4 = this->siddy;
        while (n6 < 60) {
            graphics2.drawString(n6 < 10 ? "0" + std::to_string(n6) : std::to_string(n6), 3, n4);
            ++n6;
            n4 += this->ld;
        }
        graphics2.drawString("59", 3, this->siddy - this->ld);
    }

    void redraw(Graphics& graphics) {
        if (!this->im) {
            return;
        }
        Rectangle rectangle = this->bounds();
        if (this->tmovablep) {
            graphics.setColor(Color::orange);
        } else {
            graphics.setColor(Color::black);
        }
        graphics.fillRect(0, 0, rectangle.width, rectangle.height);
        Date date(clock());
        int n = date.getSeconds();
        int n2 = date.getMinutes();
        int n3 = date.getHours();
        std::int64_t l = date.getTime();
        l -= l / 1000LL * 1000LL;
        int n4 = (int)(l * (std::int64_t)this->ld / 1000LL);
        if (n3 == 0 && n2 == 0 && n < 2) {
            int n5 = 0;
            while (n5 < this->ov.size()) {
                orbit& orbit2 = this->ov[n5];
                orbit2.setdate();
                ++n5;
            }
        }
        graphics.drawImage(this->sideim, rectangle.width - this->sidex, -this->ld * n - n4 + this->siddy - this->ld - 60 * this->ld, this);
        graphics.drawImage(this->sideim, rectangle.width - this->sidex, -this->ld * n - n4 + this->siddy - this->ld, this);
        graphics.drawImage(this->sideim, rectangle.width - this->sidex, 60 * this->ld - this->ld * n - n4 + this->siddy - this->ld, this);
        graphics.setColor(Color::red);
        graphics.setFont(this->myf);
        graphics.drawString(n < 10 ? "0" + std::to_string(n) : std::to_string(n), rectangle.width - this->sidex + 3, this->siddy);
        if (n3 >= 12) {
            n3 -= 12;
        }
        std::string string = std::to_string(n3 == 0 ? 12 : n3) + (n2 < 10 ? ":0" : ":") + std::to_string(n2) + ":";
        int n6 = rectangle.width - this->sidex + 3 - graphics.getFontMetrics().stringWidth(string);
        graphics.drawString(string, n6, this->siddy);
        int n7 = this->wktimex = n6 - graphics.getFontMetrics().stringWidth("S M T W T F S  ");
        int n8 = date.getDay();
        n = 0;
        while (n < 7) {
            graphics.setColor(Color::gray);
            if (n == n8) {
                graphics.setColor(Color::red);
            }
            graphics.drawString(this->wks[n], n7, this->siddy);
            n7 += graphics.getFontMetrics().stringWidth(this->wks[n]);
            ++n;
        }
        graphics.drawImage(this->shisim, this->shisimdx, rectangle.height - this->shisimdy - this->shisimh, this);
        n = 0;
        while (n < this->ov.size()) {
            orbit& orbit3 = this->ov[n];
            orbit3.draw(graphics, this->mdownkillp && n > 0);
            ++n;
        }
        graphics.setColor(Color::white);
        graphics.drawRect(0, 0, rectangle.width - 1, rectangle.height - 1);
        if (!this->jtmx[this->jtmstrlen].donep) {
            this->dojtm(graphics);
        }
    }

    void dojtm(Graphics& graphics) {
        int n = 0;
        while (n < this->jtmstrlen) {
            graphics.drawString(this->jtms[n], this->jtmx[n].val(), this->jtmy[n].val());
            ++n;
        }
        n = this->jtmx[this->jtmstrlen].val();
    }

    void jtmrewind() {
        Rectangle rectangle = this->bounds();
        int n = 0;
        while (n < this->jtmstrlen + 1) {
            this->jtmx[n].a = (int)(this->ran.nextFloat() * (float)rectangle.width) * ((this->ran.nextInt() & 1) == 1 ? 1 : -1) + rectangle.width / 2;
            this->jtmy[n].a = (int)(this->ran.nextFloat() * (float)rectangle.height) * ((this->ran.nextInt() & 1) == 1 ? 1 : -1) + rectangle.height / 2;
            this->jtmx[n].rewind();
            this->jtmy[n].rewind();
            ++n;
        }
    }

public:
    bool handleEvent(Event event) {
        Rectangle rectangle = this->bounds();
        switch (event.id) {
            case 402: {
                if (event.key != 27) break;
                this->tmovablep = !this->tmovablep;
                break;
            }
            case 503:
            case 506: {
                if (this->mdownwktimep) {
                    this->sidex -= event.x - this->dx;
                    this->siddy += event.y - this->dy;
                    this->dx = event.x;
                    this->dy = event.y;
                }
                if (this->ov.empty()) break;
                int n = 0;
                while (n < this->ov.size()) {
                    orbit& orbit2 = this->ov[n];
                    orbit2.lmaj = (int)(((double)event.x - orbit2.h) * 1.5);
                    orbit2.lmin = (int)(((double)event.y - orbit2.k) * 1.5);
                    orbit2.a = (double)event.x * pi / (double)rectangle.width;
                    ++n;
                }
                break;
            }
            case 502: {
                if (this->mdownkillp) {
                    int n;
                    this->sidex = this->sidexi;
                    this->siddy = this->sideyi;
                    while ((n = this->ov.size()) > 1) {
                        this->ov.pop_back();
                    }
                }
                this->mdownwktimep = false;
                this->mdownkillp = false;
                break;
            }
            case 501: {
                this->dx = event.x;
                this->dy = event.y;
                if (event.x < this->shisimdx + this->shisimw && event.y > rectangle.height - this->shisimh - this->shisimdy) {
                    this->mdownkillp = true;
                    int n = 0;
                    while (n < this->jtmstrlen) {
                        this->jtmrewind();
                        ++n;
                    }
                    break;
                }
                if (event.x > this->wktimex && event.x < rectangle.width - this->sidex + this->sidew && event.y < this->siddy && event.y > this->siddy - this->ld || event.x > rectangle.width - this->sidex && event.x < rectangle.width - this->sidex + this->sidew && this->tmovablep) {
                    this->mdownwktimep = true;
                    break;
                }
                this->ov.emplace_back(this->dx, this->dy, 0, 0, 0.0, rectangle, clock, this->myf);
            }
        }
        return true;
    }
};

class Cal0 : public Artwork {
    Clock clock;
    std::unique_ptr<UniverseCal> panel;
public:
    void init(const std::string& resources) override {
        panel.reset(new UniverseCal(clock, resources));
    }
    bool run(Graphics& graphics, std::int64_t now, double monotonic) override {
        clock.now = now;

        return panel->run(graphics, monotonic);
    }
    void handleEvent(Event event, std::int64_t now) override {
        if (panel) {
            clock.now = now;
            panel->handleEvent(event);
        }
    }
    void setDeterministic(bool enabled) override { clock.fixed = enabled; }
    int inspect(int field) const override { return panel ? panel->inspect(field) : -1; }
};
}

AppletPage page() { return {"Calendar #1 — Orbit", 400, 300, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new Cal0); }
