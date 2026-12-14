// Java cal5, cal5panel and IdlePanel translated in recovered method order.
#include "host.hpp"
#include <cmath>
#include <iostream>
#include <vector>

namespace {
struct Point {
    int x, y;
    Point(int x=0, int y=0) : x(x), y(y) {}
};

class IdlePanel : public Artwork {
protected:
    bool engine = false;
    std::int64_t sleep = 20;
    int mx = 0, my = 0;
    bool mbutton = false;
    void start() { engine = true; }
    void setpace(std::int64_t pace) { sleep = pace; }
    void stop() { engine = false; }
    void hide() { stop(); }
    void show() { start(); }
    void handleEvent(Event event, std::int64_t) override {
        switch (event.id) {
            case 501:
            case 506:
            case 502:
            case 503:
                mbutton = event.id == 501 || event.id == 506;
                mx = event.x;
                my = event.y;
                break;
        }
    }
};

class cal5panel : public IdlePanel {
    Rectangle bounds() const { return {0, 0, 400, 400}; }
    std::int64_t clock() const { return fixed ? sample : currentTimeMillis(); }
    std::string resources;
    std::int64_t sample = 0;
    bool fixed = false;
    double nextUpdate = 0;
    Image im{nullptr, SDL_FreeSurface};
    int fsize{};
    std::string cstr[31]{};
    int mode{};
    Image maedaim{nullptr, SDL_FreeSurface};
    Image shisim{nullptr, SDL_FreeSurface};
    int maedaimw{};
    int maedaimh{};
    int shisimw{};
    int shisimh{};
    Font fn;
    Font fn2;
    Font fn3;
    Point mopt = Point(0, 0);
    Point mopt2 = Point(0, 0);
    int cal_curd{};
    int cal_curmo{};
    int cal_curyr{};
    int cal_todate{};
    int cal_startday{};
    int cal_bugfix{};
    int cal_ndays{};
    bool switchrequestp = false;
    std::int64_t switchstartt{};
    int ndaysv[12]{31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    Point offs[31]{};
    int js[31]{};
    int txoff[31]{};
    int txoff2[31]{};
    int txoff3[31]{};
    float djs[31]{};
    Point pos[31]{};
    Point pos2[31]{};
    Color cols[31]{};
    Color colch[31]{};
    Color colch2[31]{};
    bool showmonthp = true;
    bool winnavigatorp = false;
    int dmx = -999;
    int dmy = -999;
    int cycle{};
    std::int64_t cyclet{};
    int cycle2{};
    std::int64_t cyclet2{};
    int mlx{};
    int mly{};
    int MPTS = 10;
    int MSTRIDE{};
    int MAXMPTS{};
    std::vector<Point> mpts;
    std::int64_t mpttick = -999LL;
    std::int64_t wavedelay = 25LL;
    const int kdim = 32;
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    std::vector<Image> mimg;
    int mimgw{};
    int mimgh{};
    bool paintcalledp = false;
    std::unique_ptr<Graphics> gg;
    bool canyonreadyp = false;
    std::int64_t wavewait = -1LL;
    std::int64_t lastshift = -1LL;
    const std::int64_t KITECYCLE = 3000LL;
    bool transittingp = false;
    int transitmx{};
    int transitmy{};
    int di{};
    bool redp = false;

    Color blend(Color color, Color color2, float f) {
        int n;
        int n2;
        float f2 = color.getRed();
        float f3 = color.getGreen();
        float f4 = color.getBlue();
        float f5 = color2.getRed();
        float f6 = color2.getGreen();
        float f7 = color2.getBlue();
        int n3 = (int)(f2 * f + (1.0f - f) * f5);
        if (n3 < 0) {
            n3 = 0;
        }
        if (n3 > 255) {
            n3 = 255;
        }
        if ((n2 = (int)(f3 * f + (1.0f - f) * f6)) < 0) {
            n2 = 0;
        }
        if (n2 > 255) {
            n2 = 255;
        }
        if ((n = (int)(f4 * f + (1.0f - f) * f7)) < 0) {
            n = 0;
        }
        if (n > 255) {
            n = 255;
        }
        return Color(n3, n2, n);
    }

    int getDaysPerMonth(int n, int n2) {
        if (n == 1) {
            int n3 = 1900 + n2;
            int n4 = n3 % 4 == 0 ? (n3 % 100 == 0 && n3 % 400 != 0 ? 28 : 29) : 28;
            return n4;
        }
        return this->ndaysv[n];
    }

    void updatedate() {
        Date date(clock());
        Date date2(clock());
        this->bounds();
        Date date3(date.getYear(), 11, 1);
        bool bl = false;
        if (date3.getDate() == 2) {
            std::clog << "Registered strange bug" << '\n';
            bl = true;
            this->cal_bugfix = -1;
        }
        std::clog << "Announcement: Today is " << date.getMonth() << "." << date.getDate() << "." << date.getDay() << '\n';
        Date date4 = date;
        this->cal_curd = date2.getDay();
        this->cal_curmo = date2.getMonth();
        this->cal_todate = date2.getDate();
        date = Date(date2.getYear(), this->cal_curmo, this->cal_bugfix + 1);
        this->cal_startday = date.getDay();
        this->cal_curyr = date.getYear();
        this->cal_ndays = this->getDaysPerMonth(this->cal_curmo, this->cal_curyr);
        int n = this->cal_curd;
        int n2 = (this->cal_startday + this->cal_todate - 1) / 7;
        std::clog << "Did date setting" << '\n';
        int n3 = 0;
        int n4 = this->cal_startday;
        while (n3 < this->cal_ndays) {
            int n5 = n4 % 7;
            int n6 = n4 / 7;
            this->offs[n3] = Point((n - n5) * 32, (n2 - n6) * 32);
            ++n3;
            ++n4;
        }
        n3 = 0;
        while (n3 < this->cal_ndays) {
            float f = this->offs[n3].x / 32;
            float f2 = this->offs[n3].y / 32;
            f *= f;
            f2 *= f2;
            float f3 = (float)std::sqrt(f + f2);
            n4 = (int)f3;
            float f4 = f3 - (float)n4;
            this->js[n3] = n4;
            this->djs[n3] = f4;
            this->pos[n3] = Point(0, 0);
            this->pos2[n3] = Point(0, 0);
            this->cols[n3] = this->ran.nextFloat() > 0.5f ? this->blend(Color::orange, Color::red, this->ran.nextFloat()) : this->blend(Color::orange, Color::green, this->ran.nextFloat() * 0.5f + 0.5f);
            this->cstr[n3] = std::to_string(n3 + 1);
            ++n3;
        }
        n3 = 0;
        while (n3 < this->MAXMPTS) {
            this->mpts[n3] = Point(this->mx, this->my);
            ++n3;
        }
    }

    void load(const std::string& resources) {
        // Both legacy browser parameters are absent on the archived page.
        const bool bl = false;
        this->maedaim = getImage(resources + "ims/maeda.gif");
        this->shisim = getImage(resources + "ims/shiseido.gif");
        int n = 0;
        while (n < 12) {
            this->mimg.push_back(getImage(resources + "ims/m" + std::to_string(n) + ".gif"));
            ++n;
        }
        this->mimgw = this->mimg[0]->w;
        this->mimgh = this->mimg[0]->h;
        this->maedaimw = this->maedaim->w;
        this->maedaimh = this->maedaim->h;
        this->shisimw = this->shisim->w;
        this->shisimh = this->shisim->h;
        if (bl) {
            this->MSTRIDE = 3;
            this->wavedelay = 10LL;
        } else {
            this->MSTRIDE = 6;
            this->wavedelay = 25LL;
        }
        this->MAXMPTS = this->MSTRIDE * this->MPTS;
        this->mpts.resize(this->MAXMPTS);
        this->updatedate();
        this->start();
    }

    void buildfonts(Graphics& graphics) {
        this->fsize = 24;
        this->fn2 = this->fn = graphics.getFont();
        this->fn3 = this->fn;
        this->fn = Font("Helvetica", 1, this->fsize);
        this->fn2 = Font("Helvetica", 1, 18);
        this->fn3 = Font("Helvetica", 1, 12);
        graphics.setFont(this->fn);
        int n = 0;
        while (n < 31) {
            this->txoff[n] = graphics.getFontMetrics().stringWidth(std::to_string(n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color::black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this->fn2);
        n = 0;
        while (n < 31) {
            this->txoff2[n] = graphics.getFontMetrics().stringWidth(std::to_string(n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color::black);
        graphics.drawString("1234567890", 0, 0);
        graphics.setFont(this->fn3);
        n = 0;
        while (n < 31) {
            this->txoff3[n] = graphics.getFontMetrics().stringWidth(std::to_string(n + 1)) / 2;
            ++n;
        }
        graphics.setColor(Color::black);
        graphics.drawString("1234567890", 0, 0);
    }

    void paint(Graphics& graphics) {
        Rectangle rectangle = this->bounds();
        if (this->paintcalledp) {
            return;
        }
        std::clog << "Paint registered at " << clock() << '\n';
        if (!this->im && rectangle.width > 0) {
            graphics.setColor(Color::black);
            graphics.fillRect(0, 0, rectangle.width, rectangle.height);
            std::clog << "Creating font tables, images." << '\n';
            this->im = createImage(rectangle.width, rectangle.height);
            this->gg.reset(new Graphics(Graphics::forImage(this->im, graphics.typeface())));
            this->buildfonts(graphics);
        }
        this->paintcalledp = true;
    }

    void calccanyonposcols(Rectangle rectangle) {
        float f;
        float f2 = (float)this->my / (float)rectangle.height;
        int n = rectangle.width / 2;
        if (f2 < 0.0f) {
            f2 = 0.0f;
        }
        if (f2 > 1.0f) {
            f2 = 1.0f;
        }
        int n2 = this->cal_ndays - 1;
        int n3 = this->cal_ndays - this->cal_todate;
        while (n2 >= this->cal_todate) {
            f = (float)((n3 + this->cycle2) % this->cal_ndays) / (float)this->cal_ndays;
            this->colch2[n2] = Color();
            this->colch2[n2] = this->blend(this->blend(Color::blue, Color::cyan, f2), Color::white, f);
            this->pos2[n2].x = n - this->txoff[n2];
            this->pos2[n2].y = (rectangle.height - this->fsize - 40) * n2 / this->cal_ndays + this->fsize + 32;
            --n2;
            ++n3;
        }
        n2 = 0;
        n3 = this->cal_todate - 1;
        while (n2 < this->cal_todate) {
            f = (float)((n2 + this->cycle2) % this->cal_ndays) / (float)this->cal_ndays;
            this->colch2[n2] = Color();
            this->colch2[n2] = this->blend(this->blend(Color::blue, Color::cyan, f2), Color::white, f);
            this->pos2[n2].x = n - this->txoff[n2];
            this->pos2[n2].y = (rectangle.height - this->fsize - 40) * n2 / this->cal_ndays + this->fsize + 32;
            ++n2;
            --n3;
        }
        this->mopt2.x = n - this->mimgw / 2;
        this->mopt2.y = rectangle.height - 16;
        this->canyonreadyp = true;
    }

    void drawascanyon(Graphics& graphics, Rectangle rectangle) {
        int n;
        int n2 = std::abs(this->dmx) + 1;
        (void)std::abs(this->dmy);
        std::int64_t l = clock();
        bool bl = false;
        if (l - this->cyclet2 > this->wavedelay) {
            ++this->cycle2;
            bl = true;
            if (this->cycle2 > this->cal_ndays) {
                this->cycle2 = 0;
            }
            this->cyclet2 = l;
        }
        if (this->canyonreadyp) {
            n = this->cal_todate - 1;
            graphics.setColor(this->colch2[n]);
            graphics.setFont(this->fn);
            graphics.drawString(this->cstr[n], this->pos2[n].x, this->pos2[n].y);
        }
        graphics.setColor(Color::black);
        n = this->cal_todate - 1;
        graphics.fillRect(this->mopt2.x, this->mopt2.y, this->mimgw, this->mimgh);
        if (bl) {
            graphics.copyArea(n2, 0, rectangle.width / 2 - n2, rectangle.height, -n2, 0);
            graphics.copyArea(rectangle.width / 2, 0, rectangle.width / 2 - n2, rectangle.height, n2, 0);
        }
        graphics.drawImage(this->mimg[this->cal_curmo], this->mopt2.x, this->mopt2.y, this);
        this->drawdecals(graphics, rectangle);
        this->calccanyonposcols(rectangle);
        graphics.setFont(this->fn);
        n = 0;
        while (n < this->cal_todate - 1) {
            graphics.setFont(this->fn);
            graphics.setColor(this->colch2[n]);
            graphics.drawString(this->cstr[n], this->pos2[n].x, this->pos2[n].y);
            ++n;
        }
        n = this->cal_ndays - 1;
        while (n >= this->cal_todate) {
            graphics.setFont(this->fn);
            graphics.setColor(this->colch2[n]);
            graphics.drawString(this->cstr[n], this->pos2[n].x, this->pos2[n].y);
            --n;
        }
        graphics.setColor(Color::white);
        n = this->cal_todate - 1;
        graphics.drawString(this->cstr[n], this->pos2[n].x, this->pos2[n].y);
    }

    void transit(Graphics& graphics, bool bl, std::int64_t l) {
        Rectangle rectangle = this->bounds();
        Graphics& graphics2 = *this->gg;
        this->calckitepos(rectangle, false);
        Point* pointArray = bl ? this->pos : this->pos2;
        Point* pointArray2 = bl ? this->pos2 : this->pos;
        Color* colorArray = bl ? this->colch : this->colch2;
        Color* colorArray2 = bl ? this->colch2 : this->colch;
        Point point = bl ? this->mopt : this->mopt2;
        Point point2 = bl ? this->mopt2 : this->mopt;
        std::int64_t l2 = this->switchstartt;
        graphics2.setFont(this->fn);
        graphics2.setColor(Color::white);
        std::int64_t l3 = clock();
        if (l3 - l2 < l) {
            std::int64_t l4;
            std::int64_t l5;
            std::int64_t l6 = l3 - l2;
            graphics2.setColor(Color::black);
            graphics2.fillRect(0, 0, rectangle.width, rectangle.height);
            this->drawdecals(graphics2, rectangle);
            graphics2.setColor(Color::white);
            int n = 0;
            while (n < this->cal_ndays) {
                l5 = pointArray2[n].x - pointArray[n].x;
                l4 = pointArray2[n].y - pointArray[n].y;
                graphics2.setColor(this->blend(colorArray2[n], colorArray[n], (float)l6 / (float)l));
                if (n == this->cal_todate - 1) {
                    graphics2.setColor(Color::white);
                }
                graphics2.drawString(this->cstr[n], pointArray[n].x + (int)(l6 * l6 * l5 / l / l), pointArray[n].y + (int)(l6 * l6 * l4 / l / l));
                ++n;
            }
            l5 = point2.x - point.x;
            l4 = point2.y - point.y;
            graphics2.drawImage(this->mimg[this->cal_curmo], point.x + (int)(l6 * l6 * l5 / l / l), point.y + (int)(l6 * l6 * l4 / l / l), this);
            this->gg->finish();
            graphics.drawImage(this->im, 0, 0, this);
            return;
        }
        Graphics& graphics3 = *this->gg;
        graphics3.setColor(Color::black);
        graphics3.fillRect(0, 0, rectangle.width, rectangle.height);
        this->cyclet = this->switchstartt;
        this->cyclet2 = this->switchstartt;
        this->mpttick = -999LL;
        this->dmx = -999;
        this->transittingp = false;
    }

    void calckitepos(Rectangle rectangle, bool bl) {
        int n = 0;
        int n2 = 0;
        int n3 = this->cal_todate - 1;
        this->mopt.x = this->mx - this->txoff[n3] - this->mimgw - 3;
        this->mopt.y = this->my - this->mimgh + 2 - 1;
        n3 = 0;
        while (n3 < this->cal_ndays) {
            int n4 = this->js[n3];
            float f = this->djs[n3];
            float f2 = 1.0f - f;
            int n5 = n4 + 1;
            n = (int)((float)this->mpts[n4 *= this->MSTRIDE].x * f + (float)this->mpts[n5 *= this->MSTRIDE].x * f2) - this->offs[n3].x;
            n2 = (int)((float)this->mpts[n4].y * f + (float)this->mpts[n5].y * f2) - this->offs[n3].y;
            if (bl) {
                if (n < 0) {
                    n += rectangle.width;
                }
                if (n2 < 0) {
                    n2 += rectangle.height;
                }
                if (n > rectangle.width) {
                    n -= rectangle.width;
                }
                if (n2 > rectangle.height) {
                    n2 -= rectangle.height;
                }
            }
            this->pos[n3].x = n;
            this->pos[n3].y = n2;
            ++n3;
        }
    }

    void calckitejustcols() {
        std::int64_t l = clock();
        std::int64_t l2 = l - this->cyclet;
        float f = (float)l2 / 3000.0f;
        if (l2 > 3000LL) {
            ++this->cycle;
            if (this->cycle >= this->cal_ndays) {
                this->cycle = 0;
            }
            this->cyclet = l;
            f = 0.0f;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        if (f < 0.0f) {
            f = 0.0f;
        }
        int n = 0;
        while (n < this->cal_ndays) {
            this->colch[n] = Color();
            this->colch[n] = this->blend(this->cols[(this->cycle + n) % this->cal_ndays], this->cols[(this->cycle + n + 1) % this->cal_ndays], 1.0f - f);
            ++n;
        }
    }

    void calckiteposcols(Rectangle rectangle, bool bl) {
        this->calckitejustcols();
        this->calckitepos(rectangle, bl);
    }

    void dbg(const char* string) {
        if (!string) {
            this->di = 0;
        }
        std::clog << this->di << ": " << (string ? string : "null") << '\n';
        ++this->di;
    }

    void drawaskite(Graphics& graphics, Rectangle rectangle) {
        int n;
        int n2;
        int n3;
        float f;
        float f2;
        int n4;
        graphics.setColor(Color::black);
        graphics.fillRect(0, 0, rectangle.width, rectangle.height);
        this->drawdecals(graphics, rectangle);
        this->calckiteposcols(rectangle, true);
        graphics.setFont(this->fn3);
        int n5 = 0;
        while (n5 < this->cal_ndays) {
            n4 = this->js[n5];
            f2 = this->djs[n5];
            f = 1.0f - f2;
            n3 = n4 + 1;
            n4 = n4 * this->MSTRIDE + this->MSTRIDE * 2 / 3;
            n3 = n3 * this->MSTRIDE + this->MSTRIDE * 2 / 3;
            n2 = (int)((float)this->mpts[n4].x * f2 + (float)this->mpts[n3].x * f) - this->offs[n5].x - this->txoff3[n5];
            n = (int)((float)this->mpts[n4].y * f2 + (float)this->mpts[n3].y * f) - this->offs[n5].y;
            if (n2 < 0) {
                n2 += rectangle.width;
            }
            if (n < 0) {
                n += rectangle.height;
            }
            if (n2 > rectangle.width) {
                n2 -= rectangle.width;
            }
            if (n > rectangle.height) {
                n -= rectangle.height;
            }
            graphics.setColor(this->blend(this->colch[n5], Color::black, 0.33f));
            graphics.drawString(this->cstr[n5], n2, n);
            ++n5;
        }
        n5 = 0;
        while (n5 < this->cal_ndays) {
            n4 = this->js[n5];
            f2 = this->djs[n5];
            f = 1.0f - f2;
            n3 = n4 + 1;
            n4 = n4 * this->MSTRIDE + this->MSTRIDE / 3;
            n3 = n3 * this->MSTRIDE + this->MSTRIDE / 3;
            n2 = (int)((float)this->mpts[n4].x * f2 + (float)this->mpts[n3].x * f) - this->offs[n5].x - this->txoff2[n5];
            n = (int)((float)this->mpts[n4].y * f2 + (float)this->mpts[n3].y * f) - this->offs[n5].y;
            if (n2 < 0) {
                n2 += rectangle.width;
            }
            if (n < 0) {
                n += rectangle.height;
            }
            if (n2 > rectangle.width) {
                n2 -= rectangle.width;
            }
            if (n > rectangle.height) {
                n -= rectangle.height;
            }
            graphics.setColor(this->blend(this->colch[n5], Color::black, 0.66f));
            graphics.drawString(this->cstr[n5], n2, n);
            ++n5;
        }
        graphics.setFont(this->fn);
        n5 = 0;
        while (n5 < this->cal_todate - 1) {
            graphics.setColor(this->colch[n5]);
            graphics.drawString(this->cstr[n5], this->pos[n5].x - this->txoff[n5], this->pos[n5].y);
            ++n5;
        }
        n5 = this->cal_ndays - 1;
        while (n5 >= this->cal_todate - 1) {
            if (n5 == this->cal_todate - 1) {
                graphics.setColor(Color::white);
                graphics.drawString(this->cstr[n5], this->pos[n5].x - this->txoff[n5], this->pos[n5].y);
                graphics.drawImage(this->mimg[this->cal_curmo], this->mopt.x, this->mopt.y, this);
            } else {
                graphics.setColor(this->colch[n5]);
                graphics.drawString(this->cstr[n5], this->pos[n5].x - this->txoff[n5], this->pos[n5].y);
            }
            --n5;
        }
    }

    bool mouseDown(Event, int, int) {
        this->bounds();
        if (!this->transittingp) {
            this->switchrequestp = true;
            this->cyclet = this->switchstartt = clock();
            this->cyclet2 = this->switchstartt;
            this->mpttick = -999LL;
            ++this->mode;
            this->canyonreadyp = false;
            if (this->mode == 2) {
                this->mode = 0;
            }
        }
        return true;
    }

    void drawdecals(Graphics& graphics, Rectangle rectangle) {
        graphics.drawImage(this->shisim, 0, 0, this);
        graphics.drawImage(this->maedaim, rectangle.width - this->maedaimw + 6, rectangle.height - this->maedaimh - 2, this);
    }

    void redraw(Graphics& graphics) {
        int n;
        if (!this->paintcalledp) {
            return;
        }
        if (!this->im) {
            return;
        }
        if (this->redp) {
            std::clog << "Redraw fault." << '\n';
            return;
        }
        this->redp = true;
        Rectangle rectangle = this->bounds();
        Graphics& graphics2 = *this->gg;
        Date date(clock());
        if (date.getHours() == 23 && date.getMinutes() == 59 && date.getSeconds() > 30) {
            this->updatedate();
        }
        std::int64_t l = clock();
        if (this->switchrequestp) {
            this->switchrequestp = false;
            this->transittingp = true;
            this->calckiteposcols(rectangle, false);
            this->calccanyonposcols(rectangle);
            this->transitmx = this->mx;
            this->transitmy = this->my;
            std::clog << "Switch requested." << '\n';
        }
        if (l - this->mpttick > 30LL) {
            n = this->MAXMPTS - 1;
            while (n > 0) {
                this->mpts[n].x = this->mpts[n - 1].x;
                this->mpts[n].y = this->mpts[n - 1].y;
                --n;
            }
            this->mpts[0].x = this->mx;
            this->mpts[0].y = this->my;
            this->mpttick = l;
        }
        if (this->transittingp) {
            this->transit(graphics, this->mode == 1, 500LL);
            this->redp = false;
            return;
        }
        if (this->mpttick == -999LL) {
            n = 0;
            while (n < this->MAXMPTS) {
                this->mpts[n].x = this->mx;
                this->mpts[n].y = this->my;
                ++n;
            }
            this->mpttick = l;
        }
        if (this->dmx == -999) {
            this->dmy = 0;
            this->dmx = 0;
            this->mlx = this->mx;
            this->mly = this->my;
        }
        switch (this->mode) {
            case 0: {
                this->drawaskite(graphics2, rectangle);
                break;
            }
            case 1: {
                this->drawascanyon(graphics2, rectangle);
                break;
            }
            default: {
                this->drawaskite(graphics2, rectangle);
            }
        }
        graphics2.setColor(Color::darkGray);
        graphics2.drawRect(0, 0, rectangle.width - 1, rectangle.height - 1);
        this->gg->finish();
        graphics.drawImage(this->im, 0, 0, this);
        this->dmx = this->mx - this->mlx;
        this->dmy = this->my - this->mly;
        this->mlx = this->mx;
        this->mly = this->my;
        this->redp = false;
    }
public:
    void init(const std::string& directory) override { resources = directory; }
    bool run(Graphics& graphics, std::int64_t now, double monotonic) override {
        sample = now;
        if (!paintcalledp) {
            load(resources);
            paint(graphics);
        }
        if (!engine || monotonic < nextUpdate) return false;
        redraw(graphics);
        nextUpdate = monotonic + sleep;
        return true;
    }
    void handleEvent(Event event, std::int64_t now) override {
        sample = now;
        IdlePanel::handleEvent(event, now);
        if (event.id == 501 && paintcalledp) mouseDown(event, event.x, event.y);
    }
    void setDeterministic(bool enabled) override { fixed = enabled; }
    int inspect(int field) const override {
        switch (field) {
            case 0: return mode;
            case 1: return cal_curmo;
            case 2: return cal_todate;
            case 3: return cal_ndays;
            case 4: return transittingp;
            case 5: return cycle2;
            default: return -1;
        }
    }
};

class cal5 : public Artwork {
    cal5panel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& g, std::int64_t wall, double mono) override { return panel.run(g, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { panel.handleEvent(event, now); }
    void setDeterministic(bool enabled) override { panel.setDeterministic(enabled); }
    int inspect(int field) const override { return panel.inspect(field); }
};
}

AppletPage page() { return {"Calendar #5 — Umiaki", 400, 400, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new cal5); }
