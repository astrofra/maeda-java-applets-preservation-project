#include "tg3.hpp"
#include "calendar.hpp"
#include "text-field.hpp"
#include "card-data.hpp"
#include "text-component.hpp"

#include <fstream>
#include <iterator>

namespace poinsettia {
namespace {

struct IdlePanel2 : Artwork {
    const int cbw, cbh, cbx, cby;
    int mx = 0, my = 0;
    bool mbutton = false, dragp = false;
    bool disableidlep = false;
    const int sleep = 10;
    std::string resources;
    double nextUpdate = 0;

    IdlePanel2(int w, int h) : cbw(w), cbh(h), cbx(w / 2 + 2), cby(h / 2) {}
    void init(const std::string& path) override {
        this->resources = path;
        this->setDeterministic(false);
    }
    void setDeterministic(bool enabled) override {
        sharedRandom = Random(enabled ? 0 : std::uint64_t(currentTimeMillis()));
    }
    void pause() { this->disableidlep = true; }
    void unpause() { this->disableidlep = false; }
    void start() { this->unpause(); }

    virtual void paint(Graphics& g) = 0;
    virtual void redraw(Graphics& g) = 0;
    virtual bool mouseDown(Event, int, int) { return false; }
    virtual bool mouseUp(Event, int, int) { return false; }
    virtual bool mouseDrag(Event, int, int) { return false; }
    virtual bool keyDown(Event, int) { return false; }
    bool advanceBeforeInput() const override { return true; }
    bool run(Graphics& g, std::int64_t wall, double mono) override {
        wallClock = wall;
        if (mono < this->nextUpdate) return false;
        this->paint(g);
        if (!this->disableidlep) this->redraw(g);
        this->nextUpdate = mono + this->sleep;
        return true;
    }
    void handleEvent(Event e, std::int64_t now) override {
        wallClock = now;
        switch (e.id) {
            case 501:
            case 502:
            case 503:
            case 506:
                this->dragp = e.id == 506;
                this->mbutton = e.id == 501 || e.id == 506;
                this->mx = e.x;
                this->my = e.y;
                break;
        }
        switch (e.id) {
            case 501: this->mouseDown(e, e.x, e.y); break;
            case 502: this->mouseUp(e, e.x, e.y); break;
            case 506: this->mouseDrag(e, e.x, e.y); break;
            case 401: this->keyDown(e, e.key); break;
        }
    }
};

struct CardSurfaces {
    Image im{nullptr, SDL_FreeSurface}, im2{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg, offg2;
    void create(int width, int height, Typeface* face) {
        this->im = createImage(width, height);
        this->im2 = createImage(width, height);
        this->offg.reset(new Graphics(Graphics::forImage(this->im, face)));
        this->offg2.reset(new Graphics(Graphics::forImage(this->im2, face)));
    }
};

class PoinsettiaPanel : public IdlePanel2, private CardSurfaces {
    Ctm ai;
    threed d3;
    std::unique_ptr<tg3> tg;
    std::unique_ptr<my3> logo;
    std::unique_ptr<mytriangle> triangle;
    std::unique_ptr<mycube> cube;
    std::unique_ptr<myenvelope> envtype;
    std::unique_ptr<PoinsettiaPlant> pp;
    Image shisims{nullptr, SDL_FreeSurface}, shisimsg{nullptr, SDL_FreeSurface};
    Color xmasgreen = Ctm::blend(Color::black, Ctm::blend(Color::green, Color::blue, 0.8f), 0.2f);
    int sproutx = 0, sprouty = 0, lastmx = 0, lastmy = 0;
    std::int64_t curt = 0, lastid = -1;
    std::int64_t openingid = -1, mainid = -1, envid = -1;
    Rectangle envr;
    bool refreshp = false;

    std::string str(const std::string& s) const {
        if (s == "init") return "Enter text.";
        if (s == "sendto") return "To:";
        if (s == "confirm") return "The number above is your confirmation number.";
        return s;
    }
    void loadLogo() {
        this->shisims = getImage(this->resources + "shissmall.GIF");
        std::ifstream greenLogo(this->resources + "shissmallg.GIF", std::ios::binary);
        if (greenLogo) this->shisimsg = getImage(this->resources + "shissmallg.GIF");
    }

    int countNodes() const {
        return int(std::count_if(std::begin(this->pp->ff), std::end(this->pp->ff),
                                 [](const EdelNode& node) { return node.inusep; }));
    }

    std::unique_ptr<CalendarPart> cal;
    std::unique_ptr<TextField3> tf3;
    std::vector<Image> pims;
    TextComponent ta{true};
    int pimw = 0, pimh = 0, palcmd = -1;
    std::int64_t submitid = -1, submittingid = -1;
    bool reqpanhide = false, calupdatep = false;
    bool mouseclickupp = false, mouseclickdownp = false;
    std::string todefault = "cocard_mgr@pd.shiseido.co.jp";
    Rectangle done{64, 64, 252, 29};

public:
    PoinsettiaPanel() : IdlePanel2(400, 420) {}

    void init(const std::string& path) override {
        IdlePanel2::init(path);
        this->loadLogo();
        for (const char* file : {"palettem3.GIF", "palettem3b.GIF", "palettem3c.GIF", "palettem3d.GIF"})
            this->pims.emplace_back(getImage(path + file));
        this->pimw = this->pims[0]->w;
        this->pimh = this->pims[0]->h;
        this->ta.setText(this->str("init"));
        this->ta.reshape(64, 93, 252, 263);
        this->ta.move(1000, 0);
    }

    void paint(Graphics& g) override {

        this->refreshp = true;
        int gndh = this->cbh / 20;
        int gndbot = this->cbh - gndh;
        this->sproutx = this->cbx - 1;
        this->sprouty = gndbot - 72;
        if (!this->im && this->cbw > 0) {
            int dy;
            std::vector<float> vext;
            this->create(this->cbw, this->cbh, g.typeface());
            this->tg.reset(new tg3(this->ai, *this->offg, this->resources, "System"));
            this->cal = std::unique_ptr<CalendarPart>(new CalendarPart(1, this->cbh * 3 / 7, this->cbw - 2, this->cbh / 3, wallClock));
            g.setColor(this->xmasgreen);
            g.fillRect(0, 0, this->cbw, this->cbh);
            this->logo.reset(new my3(this->shisims));
            this->tg->addexttype(this->logo.get());
            this->triangle.reset(new mytriangle());
            this->tg->addexttype(this->triangle.get());
            this->cube.reset(new mycube(this->d3));
            this->tg->addexttype(this->cube.get());
            this->envtype.reset(new myenvelope());
            this->tg->addexttype(this->envtype.get());
            this->pp.reset(new PoinsettiaPlant(this->sproutx, this->sprouty, this->cbw, this->cbh, this->xmasgreen, Ctm::blend(this->xmasgreen, Color::yellow, 0.5f), *this->cube));
            this->openingid = this->tg->newpage("start", Color::black);
            std::vector<float> vs0;
            std::vector<float> vs1;
            this->tg->mkimg(1000LL, 3500LL, Color::black, Color::black, this->cbw - 17, 0, this->cbw - 17, -72, "maeda.GIF");
            this->tg->mkexttype(0, 3500LL, 4500LL, Color::white, Color::white, this->cbx, this->cby, this->cbx, this->cby, 0, 60, 0, 0, {})->setdisappear(true)->setmotiontype(7);
            int i = 0;
            while (i < 10) {
                vext = std::vector<float>(5);
                vext[0] = (float)(sharedRandom.nextFloat() * pi);
                vext[1] = (float)(sharedRandom.nextFloat() * pi);
                vext[2] = (float)(sharedRandom.nextFloat() * pi);
                if (i == 0) {
                    vs0 = vext;
                }
                if (i == 1) {
                    vs1 = vext;
                }
                this->tg->mkexttype(2, 5500LL, 4500LL, Color::red, this->xmasgreen, this->cbx, this->cby - 100 + 10 * i, this->cbx, this->cby, 0, 20 + i * 30, 0, 0, vext)->setdisappear(true)->setmotiontype(1);
                ++i;
            }
            this->tg->mkexttype(1, 5500LL, 4500LL, this->xmasgreen, Color::black, this->cbw / 2, -this->cbh, this->cbw / 2, this->cbh / 4, this->cbw * 2, this->cbh * 2, this->cbw / 2, this->cbh * 3 / 4, {})->setmotiontype(7)->setdisappear(true);
            this->tg->settransition("maintransit");
            this->mainid = this->tg->newpage("maintransit", Color::black);
            this->tg->mkexttype(0, 1000LL, 800LL, Color::black, Color::white, 53, 20, 53, 20, 0, 16, 0, 16, {})->setappear(true)->setmotiontype(7);
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, this->cbw, 0, this->cbw, 0, "maeda.GIF");
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 5, -30, 5, 30, "poinsett.GIF");
            this->envr = Rectangle(this->cbx + 50 - 20, gndbot - 22, 40, 20);
            this->tg->mkexttype(3, 1000LL, 600LL, Color::black, Color::orange, this->cbx, this->cby, this->envr.x + this->envr.width / 2, this->envr.y + this->envr.height / 2 + 2, 0, 0, this->envr.width / 2, this->envr.height / 2, {})->setmotiontype(2);
            this->tg->setmouserect(this->tg->mkimg(750LL, 1350LL, Color::black, Color::black, this->cbw - 48 - this->cbw - 6, gndbot - 20 - 6, this->cbw - 48 - 6, gndbot - 20 - 6, "arrowl.GIF")->setmotiontype(4), "#start");
            this->tg->setmouserect(this->tg->mkimg(750LL, 1350LL, Color::black, Color::black, this->cbw - 48 - this->cbw - 6, gndbot - 20 - 6, this->cbw - 24 - 6, gndbot - 20 - 6, "arrowr.GIF")->setmotiontype(4), ">switchtocal");
            int n = 50;
            i = 0;
            while (i < n) {
                dy = 0;
                if (i == 30) {
                    dy = 2;
                } else if (i == 31) {
                    dy = 4;
                } else if (i == 32) {
                    dy = 6;
                } else if (i == 33) {
                    dy = 8;
                }
                this->tg->mkline(1200LL, i * 20, Color::white, this->xmasgreen, i * this->cbw / n, gndbot + gndh, (i + 1) * this->cbw / n, this->cbh + gndh, (i + 1) * this->cbw / n, gndbot + dy, i * this->cbw / n, this->cbh);
                ++i;
            }
            this->tg->mkline(750LL, 600LL, Color::red, Color::yellow, this->sproutx, this->cby, this->sproutx, this->cby - 1, this->sproutx, this->cbh, this->sproutx, this->cbh + 1)->setmotiontype(7)->setdisappear(true);
            this->tg->mkline(1000LL, 1350LL, Color::yellow, this->xmasgreen, this->sproutx, this->cbh, this->sproutx, this->cbh + 1, this->sproutx, this->cbh, this->sproutx, this->sprouty)->setmotiontype(5)->setappear(true);
            this->tg->settransition("main");
            this->mainid = this->tg->autobuildstaticend("maintransit", "main", Color::black);
            this->tg->setmotiontype(4);
            this->envid = this->tg->newpage("envelopeedit", Color::black);
            this->tg->mkexttype(0, Color::white, 53, 20, 0, 16, {});
            this->tg->mkexttype(3, Color::red, this->cbx, this->cby, this->envr.width / 2 * 9, this->envr.height / 2 * 9, {});
            this->tg->mkrect(this->xmasgreen, 0, 0, this->cbw, this->cbh);
            this->tg->autobuildtransition("main", "envelopeedit", 500LL);
            this->tg->newpage("switchtocal", Color::black);
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, this->cbw, 0, this->cbw, 0, "maeda.GIF");
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this->tg->mkexttype(0, 1000LL, 0LL, Color::white, Color::white, 53, 20, this->cbx, 40, 0, 16, 0, 60, {});
            this->tg->mkexttype(3, 750LL, 0LL, Color::lightGray, Color::black, this->envr.x + this->envr.width / 2, this->envr.y + this->envr.height / 2, this->envr.x + this->envr.width / 2 - this->cbw, this->envr.y + this->envr.height / 2, this->envr.width / 2, this->envr.height / 2, this->envr.width / 2, this->envr.height / 2, {})->setdisappear(true);
            this->tg->setmotiontype(4);
            this->tg->mktext(1000LL, 0LL, Color::black, Color::red, this->cbw, gndbot - 60, this->cbx, gndbot - 60, this->str("submit"), 1);
            this->tg->mkline(1300LL, 100LL, Color::black, this->xmasgreen, this->cbx - 48, 0, this->cbx - 48, 0, this->cbx - 48, gndbot - 65, this->cbx - 48, gndbot - 65 + 29);
            this->tg->mkline(1300LL, 100LL, Color::black, this->xmasgreen, this->cbx + 47, this->cbh, this->cbx + 47, this->cbh, this->cbx + 47, gndbot - 65, this->cbx + 47, gndbot - 65 + 29);
            this->tg->mkline(1300LL, 100LL, Color::black, this->xmasgreen, 0, gndbot - 65, 0, gndbot - 65, this->cbx - 48, gndbot - 65, this->cbx + 47, gndbot - 65);
            this->tg->mkline(1300LL, 100LL, Color::black, this->xmasgreen, this->cbw, gndbot - 65 + 29, this->cbw, gndbot - 65 + 29, this->cbx - 48, gndbot - 65 + 29, this->cbx + 47, gndbot - 65 + 29);
            this->tg->setmouserect(this->tg->mkrect(100LL, 0LL, Color::black, Color::orange, this->cbx - 48, gndbot - 65, 96, 30, this->cbx - 48, gndbot - 65, 96, 30), "#submitting");
            this->tg->setmouserect(this->tg->mkimg(750LL, 0LL, Color::black, Color::black, this->cbw - 48 - 6, gndbot - 20 - 6, this->cbw - 48 + 24 - 6, gndbot - 20 - 6, "arrowl.GIF"), "#main");
            i = 0;
            while (i < n) {
                dy = 0;
                if (i == 30) {
                    dy = 2;
                } else if (i == 31) {
                    dy = 4;
                } else if (i == 32) {
                    dy = 6;
                } else if (i == 33) {
                    dy = 8;
                }
                this->tg->mkline(500LL, i * 20, this->xmasgreen, Color::black, (i + 1) * this->cbw / n, gndbot, i * this->cbw / n, this->cbh, (i + 1) * this->cbw / n - this->cbw, gndbot + dy, i * this->cbw / n - this->cbw, this->cbh)->setdisappear(true);
                ++i;
            }
            int x = this->cbw / 2 - 140 + 16;
            int y = this->cbh / 4;
            int w = this->cbw - x - 64 + 32;
            this->tf3 = std::unique_ptr<TextField3>(new TextField3(this->todefault, x, y, w));
            this->tg->mkword(500LL, 0LL, Color::black, Color::white, this->cbw, y + 24 - 8 - 12, x - 5, y + 24 - 8 - 12, this->str("sendto"), 2);
            this->tg->mkrect(1000LL, 500LL, Color::black, Color::white, x, y, 0, 24, x, y, w, 24)->setappear(true);
            this->tg->mkline(750LL, 0LL, Color::green, Color::black, this->sproutx, gndbot, this->sproutx, this->sprouty, this->sproutx - this->cbw, gndbot, this->sproutx - this->cbw, this->sprouty)->setdisappear(true);
            this->tg->settransition("submit");
            this->submitid = this->tg->autobuildstaticend("switchtocal", "submit", Color::black);
            this->submittingid = this->tg->newpage("submitting", Color::black);
            this->tg->mkexttype(0, 1000LL, 0LL, Color::white, Color::white, this->cbx, 40, this->cbx, 40, 0, 60, 0, 60, {});
            this->tg->mkrect(Color::black, this->cbx - 48, gndbot - 65 + 15, 96, 0)->setdisappear(true);
            this->tg->mkrect(Color::black, x, y, 0, 24)->setdisappear(true);
            this->tg->mkrect(Color::black, -this->cbw, 0, this->cbw, this->cbh);
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, this->cbw, 0, this->cbw, 0, "maeda.GIF");
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            vext = vs0;
            this->tg->mkexttype(2, 2000LL, 300LL, Color::black, Ctm::blend(Color::black, Color::red, 0.5f), this->cbx, this->cby, this->cbx, this->cby, 0, 40, 0, 80, vext);
            vext = vs1;
            this->tg->mkexttype(2, 2000LL, 300LL, Color::black, Ctm::blend(Color::black, this->xmasgreen, 0.5f), this->cbx, this->cby, this->cbx, this->cby, 0, 40, 0, 80, vext);
            this->tg->setmouserect(this->tg->mkimg(750LL, 0LL, Color::black, Color::black, this->cbw - 48 - this->cbw, gndbot - 20 - 2, this->cbw - 48, gndbot - 20 - 2, "arrowl.GIF")->setmotiontype(4), "#main");
            this->tg->setmouserect(this->tg->mkimg(750LL, 0LL, Color::black, Color::black, this->cbw - 48 - this->cbw, gndbot - 20 - 2, this->cbw - 24, gndbot - 20 - 2, "arrowr.GIF")->setmotiontype(4), "!start");
            this->tg->setpage("start");
            this->start();
        }
    }

    bool mouseDown(Event ev, int x, int y) override {
        if (this->tg->curpage->id == this->envid && this->done.inside(x, y)) {
            this->reqpanhide = true;
            return true;
        }
        this->tg->checkmousedown(x, y);
        this->lastmx = x;
        this->lastmy = y;
        this->mouseclickdownp = true;
        std::string msg = this->tg->getmsg();
        if (!msg.empty()) {
            this->handlemsg(msg);
            return true;
        }
        if (this->tg->curpage->id == this->mainid) {
            if (this->envr.inside(x, y)) {
                this->tg->transit2("envelopeedit");
            } else if (x > this->pp->palmx && x < this->pp->palmx + this->pimw && y > this->pp->palmy && y < this->pp->palmy + this->pimh) {
                this->palcmd = (x - this->pp->palmx) / 16;
                if (this->palcmd >= 4) {
                    this->pp->prevrender = true;
                }
            } else {
                this->pp->selnode = -1;
                this->palcmd = -1;
                this->pp->palmx = 0;
                this->pp->palmy = 0;
                this->pp->nodedrag = this->pp->nodehittest(x, y);
            }
        } else if (this->tg->curpage->id == this->submitid) {
            this->tf3->mouseDown(x, y);
        }
        return true;
    }

    bool mouseUp(Event ev, int x, int y) override {
        this->pp->nodedrag = -1;
        this->palcmd = -1;
        this->mouseclickupp = true;
        this->pp->prevrender = false;
        if (this->tg->curpage->id == this->submitid) {
            this->tf3->mouseUp(x, y);
        }
        return true;
    }

    bool mouseDrag(Event ev, int x, int y) override {
        if (this->tg->curpage->id == this->submitid) {
            this->tf3->mouseDrag(x, y);
        }
        return true;
    }

    void redraw(Graphics& g) override {
        std::int64_t curid = this->tg->curpage->id;
        this->curt = wallClock;
        this->offg->setColor(Color::black);
        this->offg->fillRect(0, 0, this->cbw, this->cbh);
        if (this->reqpanhide) {
            this->reqpanhide = false;
            this->ta.blur();
            this->ta.move(1000, 0);
            this->tg->transit2("main");
            return;
        }
        if (curid == this->envid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
            this->offg->setColor(this->xmasgreen);
            this->offg->fillRect(0, 0, 100, 64);
            if (this->shisimsg) this->offg->drawImage(this->shisimsg, 0, 0, this);
            if (!this->ta.active) {
                this->ta.move(64, 93);
                this->ta.focusAtEnd();
            }
            this->offg->setColor(Color::gray);
            this->offg->fillRect(this->done.x, this->done.y, this->done.width, this->done.height);
            this->offg->setColor(Color::white);
            this->offg->drawString(this->str("done"), this->cbx - 12, 83);
            this->ta.draw(*this->offg);
            this->offg->finish();
            g.drawImage(this->im, 0, 0, this);
            return;
        }
        if (curid == this->submitid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
            this->tf3->paint(*this->offg);
            this->cal->paint(*this->offg);
            if (this->mouseclickdownp) this->cal->mymouse(this->mx, this->my, true, *this->offg);
            if (this->mouseclickupp) this->cal->mymouse(this->mx, this->my, false, *this->offg);
            this->mouseclickdownp = this->mouseclickupp = false;
        }
        if (curid == this->submittingid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
            this->offg->setColor(Color::orange);
            const std::string m = "Sending is disabled.";
            this->offg->drawString(m, this->cbx - g.getFontMetrics().stringWidth(m) / 2, this->cby);
        }
        if (curid == this->mainid) {
            if (this->lastid != this->mainid) {
                this->offg2->setColor(Color::black);
                this->offg2->fillRect(0, 0, this->cbw, this->cbh);
                this->tg->draw(*this->offg2, this->mx, this->my, this->curt, false);
            }
            this->offg2->finish();
            this->offg->drawImage(this->im2, 0, 0, this);
            this->offg->drawImage(this->shisims, 0, 0, this);
            this->tg->drawjustmousercheck(*this->offg, this->mx, this->my, this->curt);
            this->pp->snowfall(*this->offg);
            if (this->curt % 1000LL > 500LL) {
                this->offg->setColor(Color::white);
                this->envtype->draw(*this->offg, this->envr.x + this->envr.width / 2, this->envr.y + this->envr.height / 2 + 2, this->envr.width / 2, this->envr.height / 2, nullptr);
            }
            this->pp->prevrender = false;
            if (this->pp->nodedrag != -1) {
                this->pp->selnode = this->pp->nodedrag;
                if (this->pp->selnode > 0) {
                    this->pp->xlatenode(this->pp->selnode, this->mx - this->lastmx, this->my - this->lastmy);
                    this->lastmx = this->mx;
                    this->lastmy = this->my;
                } else {
                    int dy = this->my - this->lastmy;
                    if (this->pp->ff[this->pp->selnode].y + dy < this->sprouty) {
                        this->pp->xlatenode(this->pp->selnode, 0, dy);
                        this->lastmx = this->mx;
                        this->lastmy = this->my;
                    }
                }
            }
            if (this->mbutton && this->pp->selnode >= 0) {
                switch (this->palcmd) {
                    case 0: {
                        this->pp->colornode(this->pp->selnode, 'r');
                        break;
                    }
                    case 1: {
                        this->pp->colornode(this->pp->selnode, 'g');
                        break;
                    }
                    case 2: {
                        if (this->pp->ff[this->pp->selnode].n == 0) {
                            this->pp->grownode(this->pp->selnode);
                            this->pp->grownode(this->pp->selnode);
                            this->pp->grownode(this->pp->selnode);
                        } else {
                            this->pp->killnode(this->pp->selnode);
                        }
                        this->palcmd = -1;
                        break;
                    }
                    default: {
                        if (this->palcmd < 3) break;
                        this->pp->prevrender = true;
                        break;
                    }
                }
            }
            this->pp->drawnodesall(*this->offg, this->mbutton, this->mx, this->my, this->pims, this->curt, this);
        } else if (curid != this->submitid && curid != this->submittingid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
        }
        this->lastid = curid;
        this->offg->setColor(Color::gray);
        this->offg->drawRect(0, 0, this->cbw - 1, this->cbh - 1);
        this->offg->finish();
        g.drawImage(this->im, 0, 0, this);
    }

    void handlemsg(std::string s1) {
        std::string s = s1.substr(1);
        this->pause();
        SDL_StopTextInput();
        if (s == "switchtocal") {
            this->tf3->setText(this->todefault);
        }
        if (s1.front() == '#') {
            this->tg->transit2(s);
            this->refreshp = true;
            this->unpause();
            return;
        }
        if (s1.front() == '>') {
            this->tg->setpage(s);
            if (s == "switchtocal") SDL_StartTextInput();
            this->refreshp = true;
            this->unpause();
            return;
        }
        if (s1.front() == '!') {
            this->pp->clearnodes();
            this->tg->transit2(s);
            this->refreshp = true;
            this->unpause();
            return;
        }
        this->unpause();
    }


    bool keyDown(Event, int key) override {
        if (this->tg->curpage->id == this->submitid) {
            if (key == 10) this->handlemsg("#submitting");
            else if (key == 9 || key == 8 || key == 127 || key >= 1000) this->tf3->keyDown(key);
            return true;
        }
        if (this->tg->curpage->id == this->envid) this->ta.keyDown(key);
        return false;
    }
    void textInput(const char* item) override {
        if (!this->tg) return;
        if (this->tg->curpage->id == this->envid) this->ta.replace(item);
        else if (this->tg->curpage->id == this->submitid && this->tf3->activep)
            while (*item) this->tf3->doinsert(*item++);
    }
    int inspect(int field) const override {
        if (!this->tg) return -1;
        switch (field) {
            case 0: return int(this->tg->curpage->id);
            case 1: return int(this->mainid);
            case 2: return this->countNodes();
            case 3: return this->pp->selnode;
            case 4: return this->pp->palmx;
            case 5: return this->pp->palmy;
            case 6: return this->pp->ff[0].y;
            default: return -1;
        }
    }
};

class PoinsettiaPickupPanel : public IdlePanel2, private CardSurfaces {
    Ctm ai;
    threed d3;
    std::unique_ptr<tg3> tg;
    std::unique_ptr<my3> logo;
    std::unique_ptr<mytriangle> triangle;
    std::unique_ptr<mycube> cube;
    std::unique_ptr<myenvelope> envtype;
    std::unique_ptr<PoinsettiaPlant> pp;
    Image shisims{nullptr, SDL_FreeSurface}, shisimsg{nullptr, SDL_FreeSurface};
    Color xmasgreen = Ctm::blend(Color::black, Ctm::blend(Color::green, Color::blue, 0.8f), 0.2f);
    int sproutx = 0, sprouty = 0, lastmx = 0, lastmy = 0;
    std::int64_t curt = 0, lastid = -1;
    std::int64_t openingid = -1, mainid = -1, envid = -1;
    Rectangle envr;
    bool refreshp = false;

    std::string str(const std::string& s) const {
        if (s == "init") return "Enter text.";
        if (s == "sendto") return "To:";
        if (s == "confirm") return "The number above is your confirmation number.";
        return s;
    }
    void loadLogo() {
        this->shisims = getImage(this->resources + "shissmall.GIF");
        std::ifstream greenLogo(this->resources + "shissmallg.GIF", std::ios::binary);
        if (greenLogo) this->shisimsg = getImage(this->resources + "shissmallg.GIF");
    }

    int countNodes() const {
        return int(std::count_if(std::begin(this->pp->ff), std::end(this->pp->ff),
                                 [](const EdelNode& node) { return node.inusep; }));
    }

    bool hexoutderivedp = false;
    std::string hexstr;
    std::string errmsg;
    std::unique_ptr<TextField3> tfu, tfp;
    CyberIOPoinsettia cio;
    std::int64_t loginid = -1;
    std::vector<float> vs0, vs1;
    std::vector<std::string> tv;
    int tlead = 15, textx = 97, texty = 97;
    Font myf{"System", 0, 12};

public:
    PoinsettiaPickupPanel() : IdlePanel2(380, 420) {}

    void init(const std::string& path) override {
        IdlePanel2::init(path);
        this->loadLogo();
        std::ifstream input(path + "pickup.hex");
        if (input) {
            std::string word;
            while (input >> word) this->hexstr += word;
            this->hexoutderivedp = !this->hexstr.empty();
        }
    }

    void paint(Graphics& g) override {

        int gndh = this->cbh / 20;
        int gndbot = this->cbh - gndh;
        this->sproutx = this->cbx - 1;
        this->sprouty = gndbot - 72;
        if (!this->im && this->cbw > 0) {
            std::string passwd0;
            std::string login0;
            this->create(this->cbw, this->cbh, g.typeface());
            this->tg.reset(new tg3(this->ai, *this->offg, this->resources, "System"));
            g.setColor(this->xmasgreen);
            g.fillRect(0, 0, this->cbw, this->cbh);
            this->logo.reset(new my3(this->shisims));
            this->tg->addexttype(this->logo.get());
            this->triangle.reset(new mytriangle());
            this->tg->addexttype(this->triangle.get());
            this->cube.reset(new mycube(this->d3));
            this->tg->addexttype(this->cube.get());
            this->envtype.reset(new myenvelope());
            this->tg->addexttype(this->envtype.get());
            this->pp.reset(new PoinsettiaPlant(this->sproutx, this->sprouty, this->cbw, this->cbh, this->xmasgreen, Ctm::blend(this->xmasgreen, Color::yellow, 0.5f), *this->cube));
            this->loginid = this->tg->newpage("login", Color::black);
            this->tg->mkexttype(0, 2000LL, 1000LL, Color::black, Color::white, this->cbx, 40, this->cbx, 40, 0, 0, 0, 60, {})->setmotiontype(2);
            this->tg->mkimg(1000LL, 2000LL, Color::black, Color::black, this->cbw - 15, -62, this->cbw - 15, this->cbh - 62, "maeda.GIF")->setmotiontype(4);
            int w = 200;
            login0 = "orch0098";
            passwd0 = "04482593";
            if (this->hexoutderivedp && !this->cio.pickuphex(this->hexstr, this->pp->ff, 128)) {
                this->hexoutderivedp = false;
                this->errmsg = "Archived card data could not be read.";
            }
            if (!this->hexoutderivedp) {
                int a = this->cbx - w / 2 + 40;
                int b = this->cby;
                this->tfu.reset(new TextField3(login0, a, b, w));
                this->tg->mkword(Color::white, a - 4, b + 4, "card id:", 2);
                this->tfp.reset(new TextField3(passwd0, a, b + 32, w));
                this->tg->mkword(Color::white, a - 4, b + 4 + 32, "password:", 2);
                this->tfu->setnext(this->tfp.get());
                this->tfp->setnext(this->tfu.get());
                this->tfp->deselect();
                this->tg->setmotiontype(4);
                this->tg->mktext(1000LL, 1000LL, Color::black, Color::red, this->cbw, gndbot - 60, this->cbx, gndbot - 60, "login", 1);
                this->tg->mkline(1300LL, 1000LL, Color::black, this->xmasgreen, this->cbx - 48, 0, this->cbx - 48, 0, this->cbx - 48, gndbot - 65, this->cbx - 48, gndbot - 65 + 29);
                this->tg->mkline(1300LL, 1000LL, Color::black, this->xmasgreen, this->cbx + 47, this->cbh, this->cbx + 47, this->cbh, this->cbx + 47, gndbot - 65, this->cbx + 47, gndbot - 65 + 29);
                this->tg->mkline(1300LL, 1000LL, Color::black, this->xmasgreen, 0, gndbot - 65, 0, gndbot - 65, this->cbx - 48, gndbot - 65, this->cbx + 47, gndbot - 65);
                this->tg->mkline(1300LL, 1000LL, Color::black, this->xmasgreen, this->cbw, gndbot - 65 + 29, this->cbw, gndbot - 65 + 29, this->cbx - 48, gndbot - 65 + 29, this->cbx + 47, gndbot - 65 + 29);
                this->tg->setmouserect(this->tg->mkrect(500LL, 1000LL, Color::black, Color::orange, this->cbx - 48, gndbot - 65, 96, 30, this->cbx - 48, gndbot - 65, 96, 30), "!opening");
            } else {
                this->tg->settransition("login2opening");
            }
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            std::vector<float> vext(5);
            vext[0] = (float)(sharedRandom.nextFloat() * pi);
            vext[1] = (float)(sharedRandom.nextFloat() * pi);
            vext[2] = (float)(sharedRandom.nextFloat() * pi);
            this->vs0 = vext;
            this->tg->mkexttype(2, 1500LL, 500LL, Color::black, Ctm::blend(Color::black, Color::red, 0.5f), this->cbx, this->cby, this->cbx, this->cby, 0, 40, 0, 80, vext);
            vext = std::vector<float>(5);
            vext[0] = (float)(sharedRandom.nextFloat() * pi);
            vext[1] = (float)(sharedRandom.nextFloat() * pi);
            vext[2] = (float)(sharedRandom.nextFloat() * pi);
            this->vs1 = vext;
            this->tg->mkexttype(2, 1500LL, 500LL, Color::black, Ctm::blend(Color::black, this->xmasgreen, 0.5f), this->cbx, this->cby, this->cbx, this->cby, 0, 40, 0, 80, vext);
            if (this->hexoutderivedp) {
                this->tg->mkrect(6000LL, 0LL, Color::black, Color::black, 0, 0, 0, 0, 0, 0, 0, 0);
            }
            this->openingid = this->tg->newpage("opening", Color::black);
            this->tg->mkimg(1000LL, 3500LL, Color::black, Color::black, this->cbw - 15, 0, this->cbw - 15, -72, "maeda.GIF");
            this->tg->mkexttype(0, 3500LL, 4500LL, Color::white, Color::white, this->cbx, this->cby, this->cbx, this->cby, 0, 60, 0, 0, {})->setdisappear(true)->setmotiontype(7);
            int i = 0;
            while (i < 10) {
                vext = std::vector<float>(5);
                vext[0] = (float)(sharedRandom.nextFloat() * pi);
                vext[1] = (float)(sharedRandom.nextFloat() * pi);
                vext[2] = (float)(sharedRandom.nextFloat() * pi);
                if (i == 0) {
                    vext = this->vs0;
                } else if (i == 1) {
                    vext = this->vs1;
                }
                this->tg->mkexttype(2, 5500LL, 4500LL, Color::red, this->xmasgreen, this->cbx, this->cby - 100 + 10 * i, this->cbx, this->cby, 0, 20 + i * 30, 0, 0, vext)->setdisappear(true)->setmotiontype(1);
                ++i;
            }
            this->tg->mkexttype(1, 5500LL, 4500LL, this->xmasgreen, Color::black, this->cbw / 2, -this->cbh, this->cbw / 2, this->cbh / 4, this->cbw * 2, this->cbh * 2, this->cbw / 2, this->cbh * 3 / 4, {})->setmotiontype(7)->setdisappear(true);
            this->tg->settransition("maintransit");
            this->mainid = this->tg->newpage("maintransit", Color::black);
            this->tg->mkexttype(0, 1000LL, 800LL, Color::black, Color::white, 53, 20, 53, 20, 0, 16, 0, 16, {})->setappear(true)->setmotiontype(7);
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, this->cbw, 0, this->cbw, 0, "maeda.GIF");
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 0, gndbot - 20, 0, gndbot - 20, "poinsett.GIF");
            this->envr = Rectangle(this->cbx + 50 - 20, gndbot - 22, 40, 20);
            this->tg->mkexttype(3, 1000LL, 600LL, Color::black, Color::orange, this->cbx, this->cby, this->envr.x + this->envr.width / 2, this->envr.y + this->envr.height / 2 + 2, 0, 0, this->envr.width / 2, this->envr.height / 2, {})->setmotiontype(2);
            this->tg->setmouserect(this->tg->mkimg(750LL, 750LL, Color::black, Color::black, this->cbw - 48 - this->cbw - 6, gndbot - 20 - 6, this->cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF")->setmotiontype(4), "#login");
            int n = 50;
            i = 0;
            while (i < n) {
                int dy = 0;
                if (i == 30) {
                    dy = 2;
                } else if (i == 31) {
                    dy = 4;
                } else if (i == 32) {
                    dy = 6;
                } else if (i == 33) {
                    dy = 8;
                }
                this->tg->mkline(1200LL, i * 20, Color::white, this->xmasgreen, i * this->cbw / n, gndbot + gndh, (i + 1) * this->cbw / n, this->cbh + gndh, (i + 1) * this->cbw / n, gndbot + dy, i * this->cbw / n, this->cbh);
                ++i;
            }
            this->tg->mkline(750LL, 600LL, Color::red, Color::yellow, this->sproutx, this->cby, this->sproutx, this->cby - 1, this->sproutx, this->cbh, this->sproutx, this->cbh + 1)->setmotiontype(7)->setdisappear(true);
            this->tg->mkline(1000LL, 1350LL, Color::yellow, this->xmasgreen, this->sproutx, this->cbh, this->sproutx, this->cbh + 1, this->sproutx, this->cbh, this->sproutx, this->sprouty)->setmotiontype(5)->setappear(true);
            this->tg->settransition("main");
            this->mainid = this->tg->autobuildstaticend("maintransit", "main", Color::black);
            this->tg->setmotiontype(4);
            this->envid = this->tg->newpage("message", Color::black);
            this->tg->mkexttype(0, Color::white, 53, 20, 0, 16, {});
            this->tg->mkexttype(3, Color::red, this->cbx, this->cby, this->envr.width / 2 * 9, this->envr.height / 2 * 9, {});
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, this->cbw, 0, this->cbw, 0, "maeda.GIF");
            this->tg->mkimg(1000LL, 0LL, Color::black, Color::black, 0, this->cby, 0, this->cby, "poinsett.GIF");
            this->tg->setmouserect(this->tg->mkimg(750LL, 1350LL, this->xmasgreen, this->xmasgreen, this->cbw - 24 - 6, gndbot - 20 - 6, this->cbw - 24 - 6, gndbot - 20 - 6, "arrowl.GIF")->setmotiontype(4), "#main");
            this->tg->mkrect(this->xmasgreen, 0, 0, this->cbw, this->cbh);
            this->tg->autobuildtransition("main", "message", 500LL);
            if (this->hexoutderivedp) {
                this->tg->autobuildtransition("login", "opening", 1500LL);
            }
            this->tg->setpage("login");
            this->start();
        }
    }

    bool mouseDown(Event ev, int x, int y) override {

        this->tg->checkmousedown(x, y);
        this->lastmx = x;
        this->lastmy = y;
        std::string msg = this->tg->getmsg();
        if (!msg.empty()) {
            this->handlemsg(msg);
            return true;
        }
        if (this->tg->curpage->id == this->mainid) {
            if (this->envr.inside(x, y)) {
                this->setmessage(this->cio.pickupmsg);
                this->tg->transit2("message");
            }
        } else if (this->tg->curpage->id == this->loginid && !this->hexoutderivedp) {
            SDL_StartTextInput();
            this->tfu->mouseDown(x, y);
            this->tfp->mouseDown(x, y);
        }
        return true;
    }

    bool mouseUp(Event ev, int x, int y) override {

        if (this->tg->curpage->id == this->loginid && !this->hexoutderivedp) {
            this->tfu->mouseUp(x, y);
            this->tfp->mouseUp(x, y);
        }
        return true;
    }

    bool mouseDrag(Event ev, int x, int y) override {

        if (this->tg->curpage->id == this->loginid && !this->hexoutderivedp) {
            this->tfu->mouseDrag(x, y);
            this->tfp->mouseDrag(x, y);
        }
        return true;
    }

    void redraw(Graphics& g) override {
        std::int64_t curid = this->tg->curpage->id;
        this->curt = wallClock;
        this->offg->setColor(Color::black);
        this->offg->fillRect(0, 0, this->cbw, this->cbh);
        if (curid == this->loginid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
            if (!this->hexoutderivedp) {
                this->tfu->paint(*this->offg);
                this->tfp->paint(*this->offg);
            }
            this->offg->setColor(Color::red);
            this->offg->drawString(this->errmsg, this->cbx - g.getFontMetrics().stringWidth(this->errmsg) / 2, this->cbh * 3 / 4);
        } else if (curid == this->envid) {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
            this->offg->setColor(this->xmasgreen);
            this->offg->fillRect(0, 0, 100, 64);
            if (this->shisimsg) this->offg->drawImage(this->shisimsg, 0, 0, this);
            this->offg->setColor(Color::white);
            if (this->mbutton) {
                this->textx -= this->lastmx - this->mx;
                this->texty -= this->lastmy - this->my;
            }
            this->rendermsg(*this->offg);
            this->lastmx = this->mx;
            this->lastmy = this->my;
        } else if (curid == this->mainid) {
            if (this->lastid != this->mainid) {
                this->offg2->setColor(Color::black);
                this->offg2->fillRect(0, 0, this->cbw, this->cbh);
                this->tg->draw(*this->offg2, this->mx, this->my, this->curt, false);
            }
            this->offg2->finish();
            this->offg->drawImage(this->im2, 0, 0, this);
            this->offg->drawImage(this->shisims, 0, 0, this);
            this->tg->drawjustmousercheck(*this->offg, this->mx, this->my, this->curt);
            this->pp->snowfall(*this->offg);
            if (this->curt % 1000LL > 500LL) {
                this->offg->setColor(Color::white);
                this->envtype->draw(*this->offg, this->envr.x + this->envr.width / 2, this->envr.y + this->envr.height / 2 + 2, this->envr.width / 2, this->envr.height / 2, nullptr);
            }
            this->pp->prevrender = true;
            this->pp->drawnodespickup(*this->offg, this->mbutton, this->mx, this->my, this->curt, this);
        } else {
            this->tg->draw(*this->offg, this->mx, this->my, this->curt, true);
        }
        this->lastid = curid;
        this->offg->setColor(Color::gray);
        this->offg->drawRect(0, 0, this->cbw - 1, this->cbh - 1);
        this->offg->finish();
        g.drawImage(this->im, 0, 0, this);
    }

    void setmessage(std::string s) {
        int slen = int(s.size());
        std::string curs = "";
        this->tv.clear();
        int i = 0;
        while (i < slen) {
            char c = s[i];
            if (c == '\n') {
                this->tv.push_back(curs);
                curs = "";
            } else {
                curs = curs + c;
            }
            ++i;
        }
        if (!curs.empty()) {
            this->tv.push_back(curs);
        }
        Graphics& g = *this->offg;
        g.setFont(this->myf);
        int maxw = 0;
        i = 0;
        while (i < this->tv.size()) {
            int len = g.getFontMetrics().stringWidth(this->tv[i]);
            if (len > maxw) {
                maxw = len;
            }
            ++i;
        }
        this->textx = 97;
        this->texty = 97;
    }

    void rendermsg(Graphics& g) {
        int x = this->textx;
        int y = this->texty + this->tlead;
        g.setFont(this->myf);
        int i = 0;
        while (i < this->tv.size()) {
            g.drawString(this->tv[i], x, y);
            y += this->tlead;
            ++i;
        }
    }

    void handlemsg(std::string s1) {
        std::string s = s1.substr(1);
        this->errmsg = "";
        this->pause();
        if (s1.front() == '#') {
            this->tg->transit2(s);
            this->refreshp = true;
            this->unpause();
            return;
        }
        if (s1.front() == '>') {
            this->tg->setpage(s);
            this->refreshp = true;
            this->unpause();
            return;
        }
        if (s1.front() == '!') {
            this->errmsg = "The original card service is unavailable.";
            this->unpause();
            return;
        }
        this->unpause();
    }


    bool keyDown(Event, int key) override {
        if (this->tg->curpage->id != this->loginid || this->hexoutderivedp) return false;
        if (key == 10) this->handlemsg("!opening");
        else if (key == 9 || key == 8 || key == 127 || key >= 1000) {
            if (this->tfu->activep) this->tfu->keyDown(key);
            else this->tfp->keyDown(key);
        }
        return true;
    }
    void textInput(const char* item) override {
        if (!this->tg || this->tg->curpage->id != this->loginid || this->hexoutderivedp) return;
        TextField3& widget = this->tfu->activep ? *this->tfu : *this->tfp;
        if (widget.activep) while (*item) widget.doinsert(*item++);
    }
    int inspect(int field) const override {
        if (!this->tg) return -1;
        switch (field) {
            case 0: return int(this->tg->curpage->id);
            case 1: return int(this->mainid);
            case 2: return this->countNodes();
            case 3: return this->hexoutderivedp;
            case 4: return int(this->errmsg.size());
            default: return -1;
        }
    }
};

template <typename Panel>
struct PoinsettiaApplet : Artwork {
    Panel panel;
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& g, std::int64_t wall, double mono) override { return panel.run(g, wall, mono); }
    void handleEvent(Event e, std::int64_t wall) override { panel.handleEvent(e, wall); }
    void setDeterministic(bool enabled) override { panel.setDeterministic(enabled); }
    bool advanceBeforeInput() const override { return panel.advanceBeforeInput(); }
    void textInput(const char* item) override { panel.textInput(item); }
    int inspect(int field) const override { return panel.inspect(field); }
};

class Poinsettia : public PoinsettiaApplet<PoinsettiaPanel> {};
class PoinsettiaPickup : public PoinsettiaApplet<PoinsettiaPickupPanel> {};

}
}
