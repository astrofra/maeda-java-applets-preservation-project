#pragma once

#include "host.hpp"
#include "raster.hpp"

namespace fontpark {

constexpr double pi = 3.14159265358979323846;

// Only type 9 is installed by the FontPark pages of the Maeda Studio catalogue.
struct tgo2 {
    int type = 0;
    bool visiblep = false;
    bool onwaybackp = false;
    std::int64_t t = -1;
    std::int64_t localnt = 0;
    std::int64_t id = 0;

    virtual ~tgo2() = default;
    virtual void closing(float) {}
    void setid(std::int64_t id_) { id = id_; }
    void settype(int ty) { type = ty; }
    void rewind(std::int64_t nt) { t = nt; onwaybackp = false; }
    void doit(std::int64_t nt) { onwaybackp = false; t = nt; }
    void clock(std::int64_t nt) {
        this->visiblep = false;
        if (this->t < 0) return;
        this->localnt = nt;
        this->visiblep = true;
    }
};

struct tgo2custom : tgo2 {
    Graphics* myg = nullptr;
    virtual void draw(Graphics&, int cbw, int cbh, int mx, int my, bool mb, int mk, std::int64_t nt) = 0;
    virtual int inspect(int) const { return -1; }
};

struct tgpage {
    std::string name;
    Color bg;
    long id = 0;
    bool usetransitp = true;
    bool erasebackp = true;
    bool internalrefreshp = false;
    bool whenclosenotifyp = false;
    std::vector<tgo2custom*> curv;

    tgpage(std::string s, Color bgcolor) : name(std::move(s)), bg(bgcolor) {}
    void addElement(tgo2custom& e) { curv.push_back(&e); }
};

struct tg2 {
    int cbw, cbh;
    std::int64_t ids = 0, vids = 0;
    bool lastmb = false;
    tgpage* curpage = nullptr;
    std::vector<tgo2custom*>* curv = nullptr;
    std::unique_ptr<tgpage> main;

    tg2(int w, int h) : cbw(w), cbh(h) {}
    static int blend(int r, int r2, float per) { return (int)((float)r2 + (float)(r - r2) * per + 0.5f); }
    std::int64_t newpage(const std::string& name, Color bgcol) {
        this->main.reset(new tgpage(name, bgcol));
        this->curpage = this->main.get();
        this->curv = &this->curpage->curv;
        this->curpage->id = this->vids++;
        return this->vids - 1;
    }
    void setnoautotransit() { this->curpage->usetransitp = false; }
    void fire(std::int64_t nt) {
        for (auto* object : *this->curv) {
            object->rewind(nt);
            object->doit(nt);
        }
    }
    void setpage(const std::string& name, std::int64_t nt) {
        if (this->main->name != name) throw std::invalid_argument(name);
        this->curpage = this->main.get();
        this->curv = &this->curpage->curv;
        this->fire(nt);
    }
    tgo2custom& mkcustom(tgo2custom& tc) {
        tc.setid(this->ids++);
        tc.settype(9);
        this->curpage->addElement(tc);
        return tc;
    }
    void clock(std::int64_t nt) {
        for (auto* t : *this->curv) t->clock(nt);
    }
    void closing(float nt) {
        for (auto it = this->curv->rbegin(); it != this->curv->rend(); ++it) (*it)->closing(nt);
    }
    void draw(Graphics& g, int mx, int my, bool mb, int mk, std::int64_t nt) {
        this->clock(nt);
        int i = int(this->curv->size()) - 1;
        while (i >= 0) {
            tgo2custom* t = (*this->curv)[i];
            if (t->visiblep && t->type == 9) t->draw(g, this->cbw, this->cbh, mx, my, mb, mk, nt);
            --i;
        }
        this->lastmb = mb;
    }
};

class IdlePanel3 : public Artwork {
protected:
    const int cbw, cbh, cbx, cby;
    int mx = 0, my = 0, mk = 0;
    bool mbutton = false, dragp = false;

    IdlePanel3(int w, int h) : cbw(w), cbh(h), cbx(w / 2), cby(h / 2) {}
    void handleEvent(Event e, std::int64_t) override {
        switch (e.id) {
            case 501:
            case 506:
            case 502:
            case 503:
                this->dragp = e.id == 506;
                this->mbutton = e.id == 501 || e.id == 506;
                this->mx = e.x;
                this->my = e.y;
                break;
            case 401: this->mk = e.key; break;
            case 402: this->mk = 0; break;
        }
    }
};

class fparkpanel : public IdlePanel3 {
    std::string resources;
    Image im{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg;
    std::unique_ptr<tg2> tg;
    std::unique_ptr<pxg> px;
    std::unique_ptr<tgo2custom> tt;
    const int sleep;
    double nextUpdate = 0;
protected:
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    fparkpanel(int w, int h, int pace) : IdlePanel3(w, h), sleep(pace) {}
    virtual std::unique_ptr<tgo2custom> makeCustom(pxg& px, Graphics& gv,
                                                 const std::string& resources, std::int64_t nt) = 0;
    void resetPage() {
        this->tg.reset();
        this->tt.reset();
        this->px.reset();
        this->nextUpdate = 0;
    }
public:
    static img getim(const std::string& s) { return img(getImage(s)); }
    int myr(int p) { return (int)((float)p * ran.nextFloat() + 0.5f); }
    int mynpr(int p) { return (int)((float)(p * 2) * ran.nextFloat() - (float)p); }
    int myrw() { return (int)((float)(this->cbw * 2) * ran.nextFloat()) - this->cbw / 2; }
    int myrh() { return (int)((float)(this->cbh * 2) * ran.nextFloat()) - this->cbh / 2; }

    void init(const std::string& path) override { resources = path; }
    void setDeterministic(bool enabled) override { if (enabled) ran = Random(0); }
    void redraw(Graphics& gv, std::int64_t t) {
        if (!this->im) {
            this->im = createImage(this->cbw, this->cbh);
            this->offg.reset(new Graphics(Graphics::forImage(this->im, gv.typeface())));
        }
        Graphics& g = *this->offg;
        if (!this->tg) {
            this->px.reset(new pxg8(this->cbw, this->cbh));
            this->px->setrgb(128, 128, 128);
            this->px->fillRect(24, 64, 180, 30);
            this->tg.reset(new tg2(this->cbw, this->cbh));
            this->tg->newpage("main", Color::white);
            tgpage& mainpg = *this->tg->curpage;
            this->tt = makeCustom(*this->px, gv, this->resources, t);
            this->tg->mkcustom(*this->tt);
            this->tg->setnoautotransit();
            mainpg.internalrefreshp = true;
            mainpg.whenclosenotifyp = true;
            this->tg->setpage("main", t);
        }
        this->tt->myg = &gv;
        if (this->tg->curpage->erasebackp) {
            g.setColor(this->tg->curpage->bg);
            g.fillRect(0, 0, this->cbw, this->cbh);
        }
        this->tg->draw(g, this->mx, this->my, this->mbutton, this->mk, t);
        this->mk = 0;
        if (!this->tg->curpage->internalrefreshp) {
            g.finish();
            gv.drawImage(this->im, 0, 0, this);
        } else {
            this->px->draw(gv, 0, 0);
        }
    }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override {
        if (mono < nextUpdate) return false;
        redraw(graphics, wall);
        nextUpdate = mono + sleep;
        return true;
    }
    int inspect(int field) const override { return tt ? tt->inspect(field) : -1; }
};

template <typename Panel>
class TrivialApplet : public Artwork {
    Panel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return panel.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t time) override { static_cast<Artwork&>(panel).handleEvent(event, time); }
    void setDeterministic(bool enabled) override { panel.setDeterministic(enabled); }
    void command(int id) override { panel.command(id); }
    int inspect(int field) const override { return panel.inspect(field); }
};

}
