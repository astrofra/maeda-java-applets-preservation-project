#pragma once
#include "plant.hpp"

#include <map>
#include <sstream>

namespace poinsettia {

struct tgo2 {
    int type = 0;
    const int n = 7;
    enum { JCENTER = 1, JLEFT = 0, JRIGHT = 2,
           LINEAR = 1, SLOWDOWN_XSQ = 2, FASTUP_XSQ = 3, SLOWER_SLOWDOWN_XSQ = 4,
           FASTER_FASTUP_XSQ = 5, FASTEST_FASTUP_XSQ = 6, SLOWEST_SLOWDOWN_XSQ = 7,
           TERMINAL = 0, REWIND = 1, ROUNDTRIP = 2, SINGLEROUNDTRIP = 3, CYCLE_TERMINAL = 4 };
    int justify = 0, motiontype = 5, endtype = 0;
    const Image* im = nullptr;
    std::vector<float> vext;
    bool fontprimedp = false;
    Font myf{"System", 0, 12};
    std::string str;
    bool disappearp = false, appearp = false, visiblep = false, staticp = false;
    std::int64_t localnt = 0, dur0 = 0, trig0 = 0, mask = 0;
    int vs[7]{}, ve[7]{}, vc[7]{};
    bool mouserectp = false, mouserectp0 = false, mouserect0 = false;
    std::string mousemsg;
    Color mouseoncol = Color::lightGray, mouseoffcol = Color::darkGray;
    std::int64_t dur = 0, trig = 0, dt = 0;
    bool firedp = false;
    std::int64_t t = -1, trigcycle = 0, tcycle = -1;
    bool onwaybackp = false;
    std::string s;
    const Image* i = nullptr;
    int parentid = 0;
    std::int64_t id = 0;
    float tscale = 1.0f;

    void sp(std::string s) {
        log(s);
    }

    void printinfo() {
        std::string s = "...";
        switch (this->type) {
            case 0: {
                s = s + "line";
                break;
            }
            case 1: {
                s = s + "rect";
                break;
            }
            case 2: {
                s = s + "word";
                break;
            }
            case 3: {
                s = s + "text";
                break;
            }
            case 4: {
                s = s + "img";
                break;
            }
            default: {
                s = s + "unknown";
            }
        }
        s = s + " " + std::to_string(this->dur) + ", " + std::to_string(this->trig);
        this->sp(s);
    }

    int tlength() {
        return (int)(this->dur + this->trig);
    }

    tgo2* createfrom(const tgo2* t, std::int64_t newid) {
        int i = 0;
        while (i < 7) {
            this->vs[i] = t->vs[i];
            this->ve[i] = t->ve[i];
            this->vc[i] = t->vc[i];
            ++i;
        }
        this->id = newid;
        this->mask = t->mask;
        this->fontprimedp = false;
        this->str = t->str;
        this->im = t->im;
        this->dur0 = t->dur0;
        this->trig0 = t->trig0;
        this->dur = t->dur;
        this->trig = t->trig;
        this->vext = t->vext;
        this->motiontype = t->motiontype;
        this->endtype = t->endtype;
        this->type = t->type;
        this->justify = t->justify;
        this->myf = t->myf;
        this->mouserectp = false;
        return this;
    }

    void initmouserect(bool state) {
        this->mouserectp = state;
        this->mouserectp0 = true;
        this->mouserect0 = state;
    }

    void setmsg(std::string s) {
        this->mousemsg = s;
    }

    void settype(int ty) {
        this->type = ty;
    }

    void semirewind() {
        this->t = wallClock;
        this->onwaybackp = false;
    }

    void rewind() {
        this->t = wallClock;
        this->onwaybackp = false;
        this->dur = this->dur0;
        this->trig = this->trig0;
        if (this->mouserectp0) {
            this->mouserectp = this->mouserect0;
            if (!this->mouserect0) {
                this->staticp = true;
                this->setcol1(this->mouseoffcol);
                this->setcol2(this->mouseoffcol);
            }
        }
    }

    void setdur(std::int64_t d) {
        this->dur = this->dur0 = d;
    }

    void settrig(std::int64_t d) {
        this->trig = this->trig0 = d;
    }

    void settext(std::string s) {
        this->str = s;
    }

    void setfont(Font f) {
        this->myf = f;
    }

    tgo2* setdisappear(bool d) {
        this->disappearp = d;
        return this;
    }

    tgo2* seteph() {
        this->setappear(true);
        this->setdisappear(true);
        return this;
    }

    tgo2* setstaticend() {
        this->setstatic();
        this->setpos1(this->getpos2());
        this->setpos3(this->getpos4());
        this->setcol1(this->getcol2());
        this->dur = 100LL;
        this->trig = 0LL;
        this->fontprimedp = false;
        this->visiblep = true;
        return this;
    }

    tgo2* setstatic() {
        this->staticp = true;
        this->visiblep = true;
        return this;
    }

    tgo2* setappear(bool d) {
        this->appearp = d;
        return this;
    }

    void roundtrip() {
        int i = 0;
        while (i < 7) {
            this->vc[i] = this->ve[i];
            this->ve[i] = this->vs[i];
            this->vs[i] = this->vc[i];
            ++i;
        }
        this->t = wallClock;
        this->onwaybackp = !this->onwaybackp;
    }

    void setcolor(Graphics& g) {
        g.setColor(Color(this->vc[2], this->vc[3], this->vc[4]));
    }

    tgo2* setmotiontype(int typ) {
        this->motiontype = typ;
        return this;
    }

    void setendtype(int nn) {
        this->endtype = nn;
    }

    void doit() {
        this->onwaybackp = false;
        this->t = wallClock;
    }

    void doit(std::int64_t mydur) {
        this->doit(mydur, 0LL);
    }

    void doit(std::int64_t mydur, std::int64_t mytrig) {
        this->doit();
        this->setdur(mydur);
        this->settrig(mytrig);
    }

    bool finishedp() {
        if (this->t == -1LL) {
            return false;
        }
        return this->endtype == 0 && this->localnt - (this->t + this->trig) >= this->dur;
    }

    void settscale(float f) {
        this->tscale = f;
        this->settimes(this->dur, this->trig);
    }

    tgo2* settimes(std::int64_t a, std::int64_t b) {
        a = (std::int64_t)((double)a * (double)this->tscale);
        b = (std::int64_t)((double)b * (double)this->tscale);
        this->setdur(a);
        this->settrig(b);
        return this;
    }

    void setpos1(int x, int y) {
        this->vs[0] = x;
        this->vs[1] = y;
        this->mask |= 1LL;
        this->vc[0] = x;
        this->vc[1] = y;
    }

    void setpos2(int x, int y) {
        this->ve[0] = x;
        this->ve[1] = y;
        this->mask |= 2LL;
    }

    void setcol1(Color c1) {
        this->vc[2] = this->vs[2] = c1.getRed();
        this->vc[3] = this->vs[3] = c1.getGreen();
        this->vc[4] = this->vs[4] = c1.getBlue();
    }

    void setcol2(Color c2) {
        this->ve[2] = c2.getRed();
        this->ve[3] = c2.getGreen();
        this->ve[4] = c2.getBlue();
        this->mask |= 0LL;
    }

    Color getcol1() {
        return Color(this->vs[2], this->vs[3], this->vs[4]);
    }

    Rectangle getbounds0() {
        return Rectangle(this->vs[0], this->vs[1], this->vs[5] - this->vs[0], this->vs[6] - this->vs[1]);
    }

    Color getcol2() {
        return Color(this->ve[2], this->ve[3], this->ve[4]);
    }

    Point getpos1() {
        return Point(this->vs[0], this->vs[1]);
    }

    Point getpos2() {
        return Point(this->ve[0], this->ve[1]);
    }

    void myon() {
        if (!this->mouserectp) {
            this->mouserectp = true;
            this->setcol1(this->mouseoffcol);
            this->setcol2(this->mouseoncol);
            this->setmotiontype(4);
            this->staticp = false;
            this->doit();
        }
    }

    static double calcval1(std::int64_t dt, std::int64_t idur, int imotiontype) {
        double bot;
        double top;
        bool tostartp = false;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = dt * dt;
                bot = idur * idur;
                tostartp = true;
                break;
            }
            case 3: {
                top = dt * dt;
                bot = idur * idur;
                break;
            }
            case 4: {
                dt = idur - dt;
                top = dt * dt * dt;
                bot = idur * idur * idur;
                tostartp = true;
                break;
            }
            case 5: {
                top = dt * dt * dt;
                bot = idur * idur * idur;
                break;
            }
            default: {
                top = dt;
                bot = idur;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }

    void myoff() {
        if (this->mouserectp) {
            this->mouserectp = false;
            this->setcol1(this->mouseoncol);
            this->setcol2(this->mouseoffcol);
            this->setmotiontype(4);
            this->staticp = false;
            this->doit();
        }
    }

    void on() {
        this->myon();
    }

    void off() {
        this->myoff();
    }

    Point getpos3() {
        return Point(this->vs[5], this->vs[6]);
    }

    Point getpos4() {
        return Point(this->ve[5], this->ve[6]);
    }

    void setcol(Color c1, Color c2) {
        this->setcol1(c1);
        this->setcol2(c2);
    }

    void setpos1(Point pt) {
        this->setpos1(pt.x, pt.y);
    }

    void setpos2(Point pt) {
        this->setpos2(pt.x, pt.y);
    }

    void setpos3(Point pt) {
        this->setpos3(pt.x, pt.y);
    }

    void setpos4(Point pt) {
        this->setpos4(pt.x, pt.y);
    }

    void setpos3(int x, int y) {
        this->vs[5] = x;
        this->vs[6] = y;
        this->mask |= 0x32LL;
        this->vc[5] = x;
        this->vc[6] = y;
    }

    void setpos4(int x, int y) {
        this->ve[5] = x;
        this->ve[6] = y;
        this->mask |= 0x64LL;
    }

    void setid(std::int64_t md) {
        this->id = md;
    }

    void clock(std::int64_t nt) {
        std::int64_t bot;
        std::int64_t top;
        if (this->staticp) {
            return;
        }
        this->visiblep = false;
        if (this->t < 0LL) {
            return;
        }
        std::int64_t dt = nt - this->t;
        this->localnt = nt;
        this->visiblep = true;
        if (dt < this->trig) {
            dt = this->trig;
            int i = 0;
            while (i < 7) {
                this->vc[i] = this->vs[i];
                ++i;
            }
            if (this->appearp) {
                this->visiblep = false;
            }
            return;
        }
        if ((dt -= this->trig) >= this->dur) {
            dt = this->dur;
            int i = 0;
            while (i < 7) {
                this->vc[i] = this->ve[i];
                ++i;
            }
            if (this->disappearp) {
                this->visiblep = false;
            }
            switch (this->endtype) {
                case 2: {
                    this->roundtrip();
                    return;
                }
                case 1: {
                    this->rewind();
                    return;
                }
                case 4: {
                    this->tcycle = -1LL;
                    this->t = -1LL;
                    return;
                }
                case 3: {
                    if (this->onwaybackp) {
                        this->roundtrip();
                        this->t = -1LL;
                        return;
                    }
                    log("singleround return");
                    this->roundtrip();
                    this->onwaybackp = true;
                    this->trig = 0LL;
                    return;
                }
            }
            return;
        }
        bool tostartp = false;
        switch (this->motiontype) {
            case 2: {
                dt = this->dur - dt;
                top = dt * dt;
                bot = this->dur * this->dur;
                tostartp = true;
                break;
            }
            case 3: {
                top = dt * dt;
                bot = this->dur * this->dur;
                break;
            }
            case 4: {
                dt = this->dur - dt;
                top = dt * dt * dt;
                bot = this->dur * this->dur * this->dur;
                tostartp = true;
                break;
            }
            case 7: {
                dt = this->dur - dt;
                top = dt * dt * dt * dt;
                bot = this->dur * this->dur * this->dur * dt;
                tostartp = true;
                break;
            }
            case 5: {
                top = dt * dt * dt;
                bot = this->dur * this->dur * this->dur;
                break;
            }
            case 6: {
                top = dt * dt * dt * dt;
                bot = this->dur * this->dur * this->dur * this->dur;
                break;
            }
            default: {
                top = dt;
                bot = this->dur;
            }
        }
        if (tostartp) {
            int i = 0;
            while (i < 7) {
                this->vc[i] = (int)(top * (std::int64_t)(this->vs[i] - this->ve[i]) / bot + (std::int64_t)this->ve[i]);
                ++i;
            }
            return;
        }
        int i = 0;
        while (i < 7) {
            this->vc[i] = (int)(top * (std::int64_t)(this->ve[i] - this->vs[i]) / bot + (std::int64_t)this->vs[i]);
            ++i;
        }
    }
};

struct tgpage {
    std::string name;
    std::int64_t id = 0;
    tgo2* curhighl = nullptr;
    bool transitionp = false;
    std::string transittarg;
    tgo2* longest = nullptr;
    Color bg;
    std::vector<tgo2*> curv;

    tgpage(std::string s, Color bgcolor) : name(std::move(s)), bg(bgcolor) {}
    tgo2* addElement(tgo2* e) {
        if (!this->longest) this->longest = e;
        else if (this->longest->tlength() < e->tlength()) this->longest = e;
        this->curv.push_back(e);
        return e;
    }
    void settransition(const std::string& targ) {
        this->transitionp = true;
        this->transittarg = targ;
    }
};

struct tg3 {
    tgpage* curpage = nullptr;
    std::map<std::string, std::unique_ptr<tgpage>> vh;
    std::vector<tgpage*> pagev;
    std::vector<tgo2*>* curv = nullptr;
    std::vector<std::unique_ptr<tgo2>> objects;
    std::map<std::string, Image> images;
    std::int64_t vids = 0, ids = 0;
    enum { line = 0, rect = 1, word = 2, text = 3, img = 4, frect = 5, cntword = 6, olpword = 7, ext = 8 };
    std::int64_t lastt = 0;
    tg3ext* exts[16]{};
    int extcount = 0;
    Ctm& ai;
    Graphics& myg;
    std::string resources;
    const int myfsize = 12;
    Font myf;
    bool mouseronp = true;
    tgpage* cloakpage = nullptr;
    std::vector<tgo2*>* cloakcurv = nullptr;
    std::int64_t transitt = 650;
    int antc = 0, antd = 1;
    Rectangle lastr;
    bool lastrp = false;
    int mtype = 5, etype = 0;

    tg3(Ctm& aictm, Graphics& g, std::string assets, const char* fontname)
        : ai(aictm), myg(g), resources(std::move(assets)), myf(fontname, 0, 12) {
        this->sp("*************** ............. Hello from tg3.");
        this->sp("Copyright 1997, MAEDASTUDIO LLC. All Rights Reserved.");
    }

    tgo2* newObject() {
        this->objects.emplace_back(new tgo2());
        return this->objects.back().get();
    }

    const Image& getimg(const std::string& file) {
        auto existing = this->images.find(file);
        if (existing != this->images.end()) return existing->second;
        return this->images.emplace(file, getImage(this->resources + file)).first->second;
    }

    void sp(std::string s) {
        log(s);
    }

    void mouseroff() {
        this->mouseronp = false;
    }

    void mouseron() {
        this->mouseronp = true;
    }

    int addexttype(tg3ext* ext) {
        this->exts[this->extcount] = ext;
        ext->init(this->ai, this->myg, this->myf);
        ++this->extcount;
        log("extension at : " + std::to_string(this->extcount - 1));
        return this->extcount - 1;
    }

    std::int64_t newpage(std::string name, Color bgcol) {
        this->vh[name].reset(new tgpage(name, bgcol));
        this->curpage = this->vh[name].get();
        this->curv = &this->curpage->curv;
        this->pagev.push_back(this->curpage);
        this->curpage->id = this->vids++;
        return this->vids - 1LL;
    }

    std::int64_t cloaknewpage(std::string name, Color bgcol) {
        this->cloakpage = this->curpage;
        this->cloakcurv = this->curv;
        this->vh[name].reset(new tgpage(name, bgcol));
        this->curpage = this->vh[name].get();
        this->curv = &this->curpage->curv;
        this->pagev.push_back(this->curpage);
        this->curpage->id = this->vids++;
        return this->vids - 1LL;
    }

    void endcloak() {
        this->curpage = this->cloakpage;
        this->curv = this->cloakcurv;
    }

    bool is(std::string s) {
        return this->curpage->name == s;
    }

    void settransition(std::string s) {
        this->curpage->settransition(s);
    }

    void switch2page(std::string name) {
        this->setpage(name);
    }

    std::string getmsg() {
        if (this->curpage->curhighl != nullptr) {
            return this->curpage->curhighl->mousemsg;
        }
        return {};
    }

    bool pageexistsp(std::string n) {
        return this->getpage(n) != nullptr;
    }

    tgpage* getpage(std::string name) {
        auto found = this->vh.find(name);
        return found == this->vh.end() ? nullptr : found->second.get();
    }

    void setpage(std::string name) {
        tgpage* page = this->getpage(name);
        if (!page) throw std::invalid_argument("Unknown Poinsettia page: " + name);
        this->curpage = page;
        this->curv = &this->curpage->curv;
        this->fire();
    }

    void transit2(std::string toname) {
        std::string s1 = this->curpage->name;
        if (s1 == toname) {
            this->sp("already here!: " + toname);
            return;
        }
        if (this->getpage(toname) == nullptr) {
            this->sp("no such page exists: " + toname);
            return;
        }
        if (this->getpage(s1 + "2" + toname) != nullptr) {
            this->switch2page(s1 + "2" + toname);
            return;
        }
        this->autobuildtransition(s1, toname, this->transitt);
        this->switch2page(s1 + "2" + toname);
    }

    tgo2* isthereanything1(const std::vector<tgo2*>& v, std::vector<bool>& res) {
        int i = 0;
        while (i < v.size()) {
            tgo2* t = v[i];
            if (!t->disappearp && !res[i]) {
                res[i] = true;
                return t;
            }
            ++i;
        }
        return nullptr;
    }

    tgo2* isthereanything2(const std::vector<tgo2*>& v, std::vector<bool>& res) {
        int i = 0;
        while (i < v.size()) {
            tgo2* t = v[i];
            if (!t->appearp && !res[i]) {
                res[i] = true;
                return t;
            }
            ++i;
        }
        return nullptr;
    }

    tgo2* istherea(const std::vector<tgo2*>& v, int type, std::vector<bool>& res, tgo2* t1) {
        int i = 0;
        while (i < v.size()) {
            tgo2* t = v[i];
            if (!t->appearp && !res[i] && t->type == type) {
                if (type == 2) {
                    if (t->str == t1->str) {
                        res[i] = true;
                        return t;
                    }
                } else {
                    res[i] = true;
                    return t;
                }
            }
            ++i;
        }
        return nullptr;
    }

    Color blend(Color c, Color c2, float per) {
        int bn;
        int gn;
        float r = c.getRed();
        float g = c.getGreen();
        float b = c.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        if ((gn = (int)(g * per + (1.0f - per) * g2)) < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        if ((bn = (int)(b * per + (1.0f - per) * b2)) < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return Color(rn, gn, bn);
    }

    Point midpt(Point p1, Point p2) {
        return Point((p1.x + p2.x) / 2, (p1.y + p2.y) / 2);
    }

    void autocrafttransitdifftype(tgo2* t1, tgo2* t2, std::int64_t dur) {
        Point p2;
        Point p4;
        Color c2;
        tgo2* t3 = this->newObject();
        if (t2 == nullptr) {
            p2 = t1->getpos2();
            p4 = t1->getpos4();
            c2 = this->curpage->bg;
        } else if (t1 == nullptr) {
            p2 = t2->getpos1();
            p4 = t2->getpos3();
            c2 = this->curpage->bg;
        } else {
            p2 = this->midpt(t1->getpos2(), t2->getpos1());
            p4 = this->midpt(t1->getpos4(), t2->getpos3());
            c2 = this->blend(t1->getcol2(), t2->getcol1(), 0.5f);
        }
        if (t1 != nullptr) {
            t3->createfrom(t1, this->ids++);
            t3->settimes(dur / 2LL, 0LL);
            t3->setdisappear(true);
            t3->setmotiontype(1);
            t3->setpos1(t1->getpos2());
            t3->setpos2(p2);
            t3->setpos3(t1->getpos4());
            t3->setpos4(p4);
            t3->setcol1(t1->getcol2());
            t3->setcol2(c2);
            t3->vext = t1->vext;
            if (t2 == nullptr) {
                t3->fontprimedp = true;
            }
            this->curpage->addElement(t3);
        }
        if (t2 != nullptr) {
            t3->createfrom(t2, this->ids++);
            t3->settimes(dur / 2LL, dur / 2LL);
            t3->setappear(true);
            t3->setmotiontype(1);
            t3->setpos2(t2->getpos1());
            t3->setpos1(p2);
            t3->setpos4(t2->getpos3());
            t3->setpos3(p4);
            t3->setcol1(c2);
            t3->setcol2(t2->getcol1());
            t3->vext = t2->vext;
            t3->fontprimedp = t2->fontprimedp;
            this->curpage->addElement(t3);
        }
    }

    void autocrafttransitsametype(tgo2* t1, tgo2* t2, std::int64_t dur) {
        tgo2* t3 = this->newObject();
        t3->createfrom(t2, this->ids++);
        t3->settimes(dur, 0LL);
        t3->setmotiontype(2);
        if (t1->type == 2) {
            if (!t1->fontprimedp) {
                this->calctextbds(this->myg, t1);
            }
            if (!t2->fontprimedp) {
                this->calctextbds(this->myg, t2);
            }
        }
        t3->setpos1(t1->getpos2());
        t3->setpos2(t2->getpos1());
        t3->setpos3(t1->getpos4());
        t3->setpos4(t2->getpos3());
        t3->setcol1(t1->getcol2());
        t3->setcol2(t2->getcol1());
        t3->fontprimedp = t1->fontprimedp;
        t3->vext = t1->vext;
        this->curpage->addElement(t3);
    }

    void listpagestats() {
        log("(((((((((( page stats ))))))))))");
        int j = 0;
        while (j < this->pagev.size()) {
            tgpage* p = this->pagev[j];
            this->sp(p->name + ":: " + std::to_string(p->curv.size()) + "objs.");
            int i = 0;
            while (i < p->curv.size()) {
                tgo2* t = p->curv[i];
                t->printinfo();
                ++i;
            }
            ++j;
        }
    }

    std::int64_t autobuildstaticend(std::string src, std::string dest, Color bg) {
        std::int64_t pgid = this->newpage(dest, bg);
        tgpage* sv = this->getpage(src);
        const auto& v = sv->curv;
        int i = 0;
        while (i < v.size()) {
            tgo2* tg1 = v[i];
            if (!tg1->disappearp) {
                tgo2* tg2 = this->newObject();
                this->curv->push_back(tg2->createfrom(tg1, this->ids++));
                tg2->setstaticend();
                tg2->mouserectp = tg1->mouserectp;
                tg2->mousemsg = tg1->mousemsg;
            }
            ++i;
        }
        return pgid;
    }

    std::int64_t autobuildtransition(std::string s1, std::string s2, std::int64_t dur) {
        tgo2* tg2;
        tgo2* tg1;
        tgpage* t1 = this->getpage(s1);
        tgpage* t2 = this->getpage(s2);
        const auto& v1 = t1->curv;
        const auto& v2 = t2->curv;
        std::vector<bool> r1(v1.size());
        std::vector<bool> r2(v2.size());
        int i = 0;
        while (i < v1.size()) {
            r1[i] = false;
            ++i;
        }
        i = 0;
        while (i < v2.size()) {
            r2[i] = false;
            ++i;
        }
        std::int64_t pgid = this->newpage(s1 + "2" + s2, this->blend(t1->bg, t2->bg, 0.5f));
        i = 0;
        while (i < v1.size()) {
            tg1 = v1[i];
            if (!tg1->disappearp && (tg2 = this->istherea(v2, tg1->type, r2, tg1)) != nullptr) {
                this->autocrafttransitsametype(tg1, tg2, dur);
                r1[i] = true;
            }
            ++i;
        }
        this->curpage->settransition(s2);
        i = 0;
        while (i < v1.size()) {
            tg1 = v1[i];
            if (!tg1->disappearp && !r1[i]) {
                this->autocrafttransitdifftype(tg1, nullptr, dur);
                r1[i] = true;
            }
            ++i;
        }
        i = 0;
        while (i < v2.size()) {
            tg2 = v2[i];
            if (!tg2->appearp && !r2[i]) {
                this->autocrafttransitdifftype(nullptr, tg2, dur);
                r2[i] = true;
            }
            ++i;
        }
        return pgid;
    }

    void printtags() {
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            log(t->mousemsg);
            ++i;
        }
    }

    tgo2* gettagged(std::string s) {
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            if (t->mousemsg == s) {
                return t;
            }
            ++i;
        }
        return nullptr;
    }

    void fire() {
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            t->rewind();
            t->doit();
            ++i;
        }
    }

    void clock(std::int64_t nt) {
        bool exitedp = false;
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            if (this->curpage->transitionp && i == 0 && this->curpage->longest && this->curpage->longest->finishedp()) {
                exitedp = true;
                break;
            }
            t->clock(nt);
            ++i;
        }
        if (exitedp) {
            this->switch2page(this->curpage->transittarg);
            int i2 = 0;
            while (i2 < int(this->curv->size())) {
                tgo2* t = (*this->curv)[i2];
                t->clock(nt);
                ++i2;
            }
        }
    }

    void calctextbds(Graphics& g, tgo2* t) {
        g.setFont(t->myf);
        int h = 16;
        int w = g.getFontMetrics().stringWidth(t->str) + 4;
        t->ve[5] = t->vc[5] = w + 4;
        t->vs[5] = t->vc[5];
        t->ve[6] = t->vc[6] = h + 4;
        t->vs[6] = t->vc[6];
        t->fontprimedp = true;
        switch (t->justify) {
            case 1: {
                t->vc[0] = t->vs[0] = t->vs[0] - w / 2;
                t->ve[0] = t->ve[0] - w / 2;
                return;
            }
            case 2: {
                t->vc[0] = t->vs[0] = t->vs[0] - w;
                t->ve[0] = t->ve[0] - w;
                return;
            }
        }
    }

    void mydrawtext(Graphics& g, std::string w, int wx, int wy, int mode) {
        std::istringstream st(w);
        int y = wy;
        int x = wx;
        FontMetrics fm = g.getFontMetrics();
        std::string s;
        while (std::getline(st, s, '$')) {
            if (s.empty()) continue;
            switch (mode) {
                case 0: {
                    x = wx;
                    break;
                }
                case 2: {
                    x = wx - fm.stringWidth(s);
                    break;
                }
                case 1: {
                    x = wx - fm.stringWidth(s) / 2;
                    break;
                }
                default: {
                    x = wx;
                }
            }
            g.drawString(s, x, y);
            y += 16;
        }
    }

    void checkmousedown(int mx, int my) {
        tgo2* lastcurhighl = this->curpage->curhighl;
        this->curpage->curhighl = nullptr;
        int i = int(this->curv->size()) - 1;
        while (i >= 0) {
            tgo2* t = (*this->curv)[i];
            if (t->visiblep) {
                bool bl = t->type == 2 && !t->fontprimedp;
                int x1 = t->vc[0];
                int y1 = t->vc[1];
                int x2 = t->vc[5];
                int y2 = t->vc[6];
                switch (t->type) {
                    case 2: {
                        x2 += x1;
                        y2 += y1;
                        break;
                    }
                }
                if (t->mouserectp) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t->mouserectp && this->curpage->curhighl == nullptr && this->mouseronp) {
                    this->curpage->curhighl = t;
                    if (lastcurhighl != t) {
                        this->antc = 0;
                    }
                }
            }
            --i;
        }
        if (!this->mouseronp) {
            this->curpage->curhighl = nullptr;
        }
    }

    void draw(Graphics& g, int mx, int my, std::int64_t nt, bool mouserdrawp) {
        tgo2* lastcurhighl = this->curpage->curhighl;
        this->clock(nt);
        this->curpage->curhighl = nullptr;
        int i = int(this->curv->size()) - 1;
        while (i >= 0) {
            tgo2* t = (*this->curv)[i];
            if (t->visiblep) {
                if (t->type == 2 && !t->fontprimedp) {
                    this->calctextbds(g, t);
                    t->clock(nt);
                }
                int x1 = t->vc[0];
                int y1 = t->vc[1];
                int x2 = t->vc[5];
                int y2 = t->vc[6];
                switch (t->type) {
                    case 0: {
                        t->setcolor(g);
                        g.drawLine(x1, y1, x2, y2);
                        break;
                    }
                    case 1: {
                        t->setcolor(g);
                        g.fillRect(x1, y1, x2 - x1, y2 - y1);
                        break;
                    }
                    case 5: {
                        t->setcolor(g);
                        g.drawRect(x1, y1, x2 - x1 - 1, y2 - y1 - 1);
                        break;
                    }
                    case 2: {
                        t->setcolor(g);
                        g.drawString(t->str, x1 + 4, y1 + 12 + 2);
                        break;
                    }
                    case 3: {
                        t->setcolor(g);
                        this->mydrawtext(g, t->str, x1, y1 + 12 + 2, t->justify);
                        break;
                    }
                    case 6: {
                        t->setcolor(g);
                        t->str = std::to_string(t->vc[5]);
                        this->mydrawtext(g, t->str, x1, y1 + 12 + 2, t->justify);
                        break;
                    }
                    case 4: {
                        t->setcolor(g);
                        if (t->im) g.drawImage(*t->im, x1, y1, this);
                        g.drawRect(x1, y1, x2, y2);
                        break;
                    }
                    default: {
                        int dim = t->type - 8;
                        if (t->type < 8 || dim >= this->extcount) break;
                        t->setcolor(g);
                        this->exts[dim]->draw(g, x1, y1, x2, y2, t->vext.data());
                    }
                }
                if (t->mouserectp && t->type == 4) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t->mouserectp && this->curpage->curhighl == nullptr && this->mouseronp) {
                    this->curpage->curhighl = t;
                    if (lastcurhighl != t) {
                        this->antc = 0;
                    }
                    if (nt - this->lastt > 100LL) {
                        ++this->antc;
                        this->lastt = nt;
                    }
                    if (this->antc == 5) {
                        this->antc = 0;
                    }
                    int gr = 255 - 255 * this->antc / 4;
                    g.setColor(Color(gr, gr, gr));
                    if (mouserdrawp) {
                        g.drawRect(x1 - this->antc - 1, y1 - this->antc - 1, x2 - x1 + this->antc * 2 + 1, y2 - y1 + this->antc * 2 + 1);
                    }
                }
            }
            --i;
        }
        if (!this->mouseronp) {
            this->curpage->curhighl = nullptr;
        }
    }

    void drawjustmousercheck(Graphics& g, int mx, int my, std::int64_t nt) {
        tgo2* lastcurhighl = this->curpage->curhighl;
        if (this->lastrp) {
            g.setColor(Color::black);
            g.drawRect(this->lastr.x, this->lastr.y, this->lastr.width, this->lastr.height);
        }
        this->curpage->curhighl = nullptr;
        int i = int(this->curv->size()) - 1;
        while (i >= 0) {
            tgo2* t = (*this->curv)[i];
            if (t->visiblep) {
                bool bl = t->type == 2 && !t->fontprimedp;
                int x1 = t->vc[0];
                int y1 = t->vc[1];
                int x2 = t->vc[5];
                int y2 = t->vc[6];
                switch (t->type) {
                    case 2: {
                        x2 += x1;
                        y2 += y1;
                        break;
                    }
                }
                if (t->mouserectp && t->type != 1) {
                    y2 = y1 + y2;
                    x2 = x1 + x2;
                }
                if (x1 < mx && x2 > mx && y1 < my && y2 > my && t->mouserectp && this->curpage->curhighl == nullptr && this->mouseronp) {
                    this->curpage->curhighl = t;
                    if (lastcurhighl != t) {
                        this->antc = 0;
                    }
                    if (nt - this->lastt > 100LL) {
                        this->lastrp = true;
                        ++this->antc;
                        this->lastt = nt;
                    }
                    if (this->antc == 5) {
                        this->antc = 0;
                    }
                    int gr = 255 - 255 * this->antc / 4;
                    g.setColor(Color(gr, gr, gr));
                    this->lastrp = true;
                    this->lastr.x = x1 - this->antc - 1;
                    this->lastr.y = y1 - this->antc - 1;
                    this->lastr.width = x2 - x1 + this->antc * 2 + 1;
                    this->lastr.height = y2 - y1 + this->antc * 2 + 1;
                    g.drawRect(this->lastr.x, this->lastr.y, this->lastr.width, this->lastr.height);
                }
            }
            --i;
        }
        if (!this->mouseronp) {
            this->curpage->curhighl = nullptr;
        }
    }

    void setallmotiontype(int type) {
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            t->type = type;
            ++i;
        }
    }

    void setmotiontype(int type) {
        this->mtype = type;
    }

    void setendtype(int type) {
        this->etype = type;
    }

    tgo2* gettype(const std::vector<tgo2*>& v, int type, std::vector<bool>& f) {
        int i = 0;
        while (i < v.size()) {
            tgo2* t = v[i];
            if (t->type == type && !f[i]) {
                f[i] = true;
                return t;
            }
            ++i;
        }
        return nullptr;
    }

    tgo2* hittest(int x, int y) {
        int i = 0;
        while (i < int(this->curv->size())) {
            tgo2* t = (*this->curv)[i];
            if (t->vc[0] < x && t->vc[5] > x && t->vc[1] < y && t->vc[6] > y && t->mouserectp) {
                return t;
            }
            ++i;
        }
        return nullptr;
    }

    int getmotiontype() {
        return this->mtype;
    }

    int getendtype() {
        return this->etype;
    }

    void setmouserect(tgo2* t, std::string s) {
        t->mousemsg = s;
        t->initmouserect(true);
    }

    void setmouserect(tgo2* t, std::string s, bool state) {
        t->mousemsg = s;
        t->initmouserect(state);
    }

    void setmouserect(tgo2* t, std::string s, bool state, Color col1, Color col2) {
        t->mousemsg = s;
        t->initmouserect(state);
        t->mouseoffcol = col1;
        t->mouseoncol = col2;
    }

    tgo2* mkline(Color c, int x1, int y1, int x2, int y2) {
        return this->mkline(100LL, 0LL, c, c, x1, y1, x2, y2, x1, y1, x2, y2)->setstatic();
    }

    tgo2* mkline(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->setpos1(x1, y1);
        t->setpos2(x3, y3);
        t->setpos3(x2, y2);
        t->setpos4(x4, y4);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(0);
        return t;
    }

    tgo2* mkword(Color c, int x, int y, std::string s, int just) {
        return this->mkword(100LL, 0LL, c, c, x, y, x, y, s, just)->setstatic();
    }

    tgo2* mkword(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, std::string str, int just) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->justify = just;
        t->setpos1(x1 -= 2, y1 -= 2);
        t->setpos2(x2 -= 2, y2 -= 2);
        t->setpos3(0, 0);
        t->setpos4(0, 0);
        t->settext(str);
        t->setfont(this->myf);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(2);
        return t;
    }

    tgo2* mktext(Color c, int x, int y, std::string s, int just) {
        return this->mktext(100LL, 0LL, c, c, x, y, x, y, s, just)->setstatic();
    }

    tgo2* mktext(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, std::string str, int just) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->justify = just;
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->setpos3(0, 0);
        t->setpos4(0, 0);
        t->settext(str);
        t->setfont(this->myf);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(3);
        return t;
    }

    tgo2* mkcntword(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int cnt0, int cnt1, int just) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->justify = just;
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->setpos3(cnt0, 0);
        t->setpos4(cnt1, 0);
        t->settext(std::to_string(cnt0));
        t->setfont(this->myf);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(6);
        return t;
    }

    tgo2* mkexttype(int exttype, Color c, int x1, int y1, int x3, int y3, const std::vector<float>& v) {
        return this->mkexttype(exttype, 100LL, 0LL, c, c, x1, y1, x1, y1, x3, y3, x3, y3, v)->setstatic();
    }

    tgo2* mkexttype(int exttype, std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4, const std::vector<float>& v) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->setpos3(x3, y3);
        t->setpos4(x4, y4);
        t->vext = v;
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(8 + exttype);
        return t;
    }

    tgo2* mkfrect(Color c, int x, int y, int w, int h) {
        return this->mkfrect(100LL, 0LL, c, c, x, y, w, h, x, y, w, h)->setstatic();
    }

    tgo2* mkrect(Color c, int x, int y, int w, int h) {
        return this->mkrect(100LL, 0LL, c, c, x, y, w, h, x, y, w, h)->setstatic();
    }

    tgo2* mkimg(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int x2, int y2, std::string str) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->im = &this->getimg(str);
        int w = (*t->im)->w;
        int h = (*t->im)->h;
        t->setpos3(w, h);
        t->setpos4(w, h);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(4);
        return t;
    }

    tgo2* mkrect(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->setpos3(w1 + x1, h1 + y1);
        t->setpos4(w2 + x2, h2 + y2);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(1);
        return t;
    }

    tgo2* mkfrect(std::int64_t dur, std::int64_t trig, Color c1, Color c2, int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        tgo2* t = this->newObject();
        t->setid(this->ids++);
        t->setpos1(x1, y1);
        t->setpos2(x2, y2);
        t->setpos3(w1 + x1, h1 + y1);
        t->setpos4(w2 + x2, h2 + y2);
        t->setcol(c1, c2);
        t->settimes(dur, trig);
        this->curpage->addElement(t);
        t->setmotiontype(this->mtype);
        t->setendtype(this->etype);
        t->settype(5);
        return t;
    }
};

}
