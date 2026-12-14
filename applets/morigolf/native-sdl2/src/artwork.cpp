// CFR baseline for the published Mori Golf panel.
#define FONT_PARK_LATE
#include "fontpark/panel.hpp"
#include "tpod.hpp"

namespace fontpark {
namespace {

struct Course {
    const char* name;
    int hx, hy;
    int plx, ply;
};

// These are the six sets of applet parameters in the archived course pages.
constexpr Course courses[]{
    {"mori", 450, 69, 222, 428},
    {"hito", 79, 420, 471, 446},
    {"hikari", 95, 80, 470, 450},
    {"nan", 290, 486, 98, 38},
    {"ni", 444, 361, 113, 122},
    {"ma", 422, 60, 153, 433}
};

class morigolf : public tgo2custom {
    struct player {
        int nstrokes, offset, x, y;
        bool donep = false;
        player(int a, int b, int _x, int _y) : nstrokes(a), offset(b), x(_x), y(_y) {}
    };

    pxg& px;
    const int cbw, cbh;
    aimcluster atlas;
    const std::string resources;
    const Course& params;
    aim mori;
    std::unique_ptr<aim> courseiconim;
    std::unique_ptr<img> csim;
    std::vector<aim> go;
    int cw = 0, ch = 0;
    int scrollx = 0, scrolly = 0;
    std::vector<float> vel{0.0f, 0.0f};
    std::vector<float> veltmp{0.0f, 0.0f};
    std::unique_ptr<twrap> tw;
    int ballx = 0, bally = 0;
    int anax = 0, anay = 0;
    int dim = 0;
    aim jm;
    std::vector<aim> nums;
    aim ball, ballsm;
    std::vector<player> pls;
    int npls = 0;
    int curpl = -1;
    int lastfailedx = 0, lastfailedy = 0;
    bool lastfailedp = true;
    bool gameoverp = false;
    std::unique_ptr<pxg> pxbig;
    bool startgamep = false;
    int bumper = 32, dscroll = 8;
    bool lastmb = false;
    int startx = 0, starty = 0;
    bool draggingp = false;
    int marg = 8;
    int cballx = 0, cbally = 0;
    int cscrollx = 0, cscrolly = 0;
    std::int64_t victoryt = 0;
    float targscore = 0;
    bool inholep = false;
    int playnum = 0, lastplayer = 0, hitstrength = 0;
    std::int64_t dragt = 0, lastbumpt = 0, enterresett = -1;

public:
    void setnplayers(int n) {
        this->npls = n;
        this->pls.clear();
        this->pls.reserve(this->npls);
        int i = 0;
        while (i < this->npls) {
            this->pls.emplace_back(0, i * 5, this->ballx, this->bally);
            ++i;
        }
        this->setplayer(0);
    }

    void setgame(const std::string& file, int nplay, int _anax, int _anay, int plx, int ply) {
        if (!this->csim) {
            this->csim.reset(new img(fparkpanel::getim(file)));
            this->csim->rasterize(3);
        }
        this->ballx = plx;
        this->bally = ply;
        this->anax = _anax;
        this->anay = _anay;
        this->setnplayers(nplay);
    }

    float fbtw(float x, float y, float a) {
        if (a < 0.0f) {
            return x;
        }
        if (a > 1.0f) {
            return y;
        }
        return a * (y - x) + x;
    }

    int btw(int x, int y, float a) {
        return (int)(a * (float)(x - y) + (float)y + 0.5f);
    }

    void setplayer(int n) {
        if (this->curpl == n) {
            return;
        }
        if (this->curpl >= 0) {
            this->pls[this->curpl].x = this->ballx;
            this->pls[this->curpl].y = this->bally;
        }
        this->curpl = n;
        this->ballx = this->pls[n].x;
        this->bally = this->pls[n].y;
    }

    void startgame(int _nplay) {
        std::string course = this->resources + "golfims/golf/" + this->params.name + ".gif";
        int hx = this->params.hx;
        int hy = this->params.hy;
        int plx = this->params.plx;
        int ply = this->params.ply;
        this->setgame(course, _nplay, hx, hy, plx, ply);
        this->cw = this->csim->w;
        this->ch = this->csim->h;
        if (!this->pxbig) {
            this->pxbig.reset(new pxg8(this->csim->w, this->csim->h));
            this->pxbig->setgray(255);
            this->pxbig->fillRect(0, 0, this->csim->w, this->csim->h);
            this->pxbig->setgray(0);
            this->pxbig->blt(*this->csim, 0, 0, this->csim->w, this->csim->h, 0, 0);
        }
        this->tw.reset(new twrap(this->vel));
        this->startgamep = true;
    }

    morigolf(pxg& _px, Graphics& gv, int _cbw, int _cbh, const std::string& dir, const Course& course)
        : px(_px), cbw(_cbw), cbh(_cbh), resources(dir), params(course), tw(new twrap(this->vel)) {
        this->myg = &gv;
        this->mori = aim(this->resources + "golfims/mori_w2.gif");
        this->jm = aim(this->resources + "golfims/maedasm.gif");
        this->ball = aim(this->resources + "golfims/ball.gif");
        this->ballsm = aim(this->resources + "golfims/ballsm.gif");
        this->nums = atlas.divvyx(this->resources + "golfims/nums.gif", 10);
        this->go = atlas.divvyx(this->resources + "golfims/balls.gif", 30);
        this->dim = this->ball.w;
    }

    void nextplayer() {
        int np = (this->curpl + 1) % this->npls;
        this->setplayer(np);
    }

    void draw(Graphics& g, int cbw, int cbh, int mx, int my, bool mb, int mk, std::int64_t nt) override {
        int i;
        int dsc = 36;
        if (!this->startgamep) {
            int hitn = -1;
            bool insidep = false;
            this->px.setgray(255);
            this->px.fillRect(0, 0, cbw, cbh);
            if (!this->courseiconim) {
                this->courseiconim.reset(new aim(this->resources + "golfims/golf/" + this->params.name + "sm.gif"));
            }
            this->px.setgray(127);
            this->mori.draw(this->px, cbw - this->mori.w - 5, cbh - this->mori.h - 5);
            this->jm.draw(this->px, cbw - this->jm.w - 2, 2);
            this->px.setgray(0);
            this->courseiconim->draw(this->px, cbw / 2 - this->courseiconim->w / 2, cbh / 2 - this->courseiconim->h / 2);
            int i2 = 0;
            while (i2 < 4) {
                this->px.setgray(0);
                if (mx > 16 + i2 * dsc && mx < 16 + (i2 + 1) * dsc && my < 32) {
                    hitn = i2;
                    insidep = true;
                    if (this->enterresett == -1LL) {
                        this->enterresett = nt;
                    }
                    this->px.brightenRect(0, 0, cbw, cbh);
                    this->px.setgray(0);
                } else {
                    this->px.setgray(127);
                }
                this->go[i2 * 5].draw(this->px, 16 + i2 * dsc, 16);
                ++i2;
            }
            if (!insidep) {
                this->enterresett = -1LL;
            }
            if (!this->lastmb && mb && hitn >= 0) {
                this->px.setgray(255);
                this->courseiconim->draw(this->px, cbw / 2 - this->courseiconim->w / 2, cbh / 2 - this->courseiconim->h / 2);
                this->px.draw(*this->myg, 0, 0);
                this->startgame(hitn + 1);
            }
            return;
        }
        int curgoind = this->pls[this->curpl].offset + 5 - 1;
        int dscrollx = 0;
        int dscrolly = 0;
        bool bumperxp = false;
        bool bumperyp = false;
        bool bumperx2p = false;
        bool bumpery2p = false;
        bool aimingp = false;
        if (this->tw->emptyp && nt - this->lastbumpt > 30LL) {
            this->lastbumpt = nt;
            if (mx < this->bumper) {
                dscrollx = this->bumper - mx;
                dscrollx = dscrollx > this->dscroll ? this->dscroll : dscrollx / 2;
                this->scrollx += dscrollx;
                bumperxp = true;
            }
            if (my < this->bumper) {
                dscrolly = this->bumper - my;
                dscrolly = dscrolly > this->dscroll ? this->dscroll : dscrolly / 2;
                this->scrolly += dscrolly;
                bumperyp = true;
            }
            if (mx > cbw - this->bumper) {
                dscrollx = mx - (cbw - this->bumper);
                dscrollx = dscrollx > this->dscroll ? this->dscroll : dscrollx / 2;
                this->scrollx -= dscrollx;
                bumperx2p = true;
            }
            if (my > cbh - this->bumper) {
                dscrolly = my - (cbw - this->bumper);
                dscrolly = dscrolly > this->dscroll ? this->dscroll : dscrolly / 2;
                this->scrolly -= dscrolly;
                bumpery2p = true;
            }
            if (this->scrollx > 0) {
                bumperxp = false;
                this->scrollx = 0;
            }
            if (this->scrolly > 0) {
                bumperyp = false;
                this->scrolly = 0;
            }
            if (this->scrollx + this->csim->w < cbw) {
                bumperx2p = false;
                this->scrollx = cbw - this->csim->w;
            }
            if (this->scrolly + this->csim->h < cbh) {
                bumpery2p = false;
                this->scrolly = cbh - this->csim->h;
            }
        }
        this->px.fillRect(0, 0, cbw, cbh);
        this->px.blt(*this->csim, 0, 0, this->csim->w, this->csim->h, this->scrollx, this->scrolly);
        if (mb) {
            aimingp = true;
            if (!this->lastmb) {
                if (mx > this->scrollx + this->ballx - this->marg && mx < this->scrollx + this->ballx + this->dim + this->marg && my > this->scrolly + this->bally - this->marg && my < this->scrolly + this->bally + this->dim + this->marg) {
                    mx = this->ballx;
                    my = this->bally;
                    this->startx = mx;
                    this->starty = my;
                    this->cscrollx = this->scrollx;
                    this->cscrolly = this->scrolly;
                    this->draggingp = true;
                    this->dragt = nt;
                }
            } else if (this->draggingp) {
                this->px.setgray(127);
                mx = -this->scrollx + mx;
                my = -this->scrolly + my;
                i = 0;
                while (i < 10) {
                    this->px.setgray((int)((std::int64_t)(i * 255 / 10) + nt % 255LL) % 255);
                    int dx = mx - this->startx - this->dim / 2;
                    int dy = my - this->starty - this->dim / 2;
                    this->ballsm.draw(this->px, this->startx + this->scrollx + dx * i / 10, this->starty + this->scrolly + dy * i / 10);
                    ++i;
                }
                this->draggingp = true;
                this->cscrollx = this->scrollx;
                this->cscrolly = this->scrolly;
            }
        } else if (this->lastmb && this->draggingp) {
            this->draggingp = false;
            mx = -this->scrollx + mx;
            my = -this->scrolly + my;
            aimingp = true;
            this->vel[1] = 0.0f;
            this->vel[0] = 0.0f;
            this->veltmp[0] = this->startx - mx + this->dim / 2;
            this->veltmp[1] = this->starty - my + this->dim / 2;
            this->veltmp[0] = (int)((double)this->veltmp[0] * (0.8 + 0.4 * (double)this->hitstrength / 4.0) + 0.5);
            this->veltmp[1] = (int)((double)this->veltmp[1] * (0.8 + 0.4 * (double)this->hitstrength / 4.0) + 0.5);
            this->cscrollx = this->scrollx;
            this->cscrolly = this->scrolly;
            int tx = this->scrollx + this->ballx + (int)this->veltmp[0];
            int ty = this->scrolly + this->bally + (int)this->veltmp[1];
            ++this->pls[this->curpl].nstrokes;
            this->targscore = this->go[curgoind].predraw(*this->pxbig, this->ballx + (int)this->veltmp[0], this->bally + (int)this->veltmp[1]);
            tx -= this->scrollx + this->anax;
            ty -= this->scrolly + this->anay;
            if (std::sqrt(tx * tx + ty * ty) < 12.0) {
                std::clog << "hit target\n";
                this->inholep = true;
                this->targscore = 1.0f;
                this->veltmp[0] = this->anax - this->ballx;
                this->veltmp[1] = this->anay - this->bally;
            } else {
                this->inholep = false;
            }
            this->tw->add(std::unique_ptr<tpod>(new tpodblend2((std::int64_t)(1000.0 * std::sqrt(this->veltmp[0] * this->veltmp[0] + this->veltmp[1] * this->veltmp[1]) / 100.0) + 300LL, this->veltmp, 2, true)));
        }
        this->tw->clock(nt);
        bool cfr_ignored_0 = this->tw->expirehappenedp;
        if (!this->inholep) {
            if (nt % 800LL > 600LL) {
                this->px.setgray(127);
            } else {
                this->px.setgray(255);
            }
        } else {
            this->px.setgray(255);
        }
        this->ball.draw(this->px, this->scrollx + this->anax, this->scrolly + this->anay);
        if (this->npls > 1) {
            this->px.setgray(0);
            i = 0;
            while (i < this->npls) {
                if (i != this->curpl && i != this->lastplayer) {
                    this->go[this->pls[i].offset + 5 - 1].draw(this->px, this->scrollx + this->pls[i].x, this->scrolly + this->pls[i].y);
                }
                ++i;
            }
            if (!this->inholep) {
                i = this->lastplayer;
                std::int64_t dt = nt - this->victoryt;
                if (dt < 800LL) {
                    this->px.setgray((nt - this->victoryt) % 100LL > 50LL ? 255 : 0);
                } else {
                    this->px.setgray(0);
                }
                this->go[this->pls[i].offset + 5 - 1].draw(this->px, this->scrollx + this->pls[i].x, this->scrolly + this->pls[i].y);
                if (dt < 800LL && this->lastfailedp) {
                    this->px.setgray(63);
                    this->go[this->pls[i].offset + 5 - 1].draw(this->px, this->scrollx + this->btw(this->pls[i].x, this->lastfailedx, (float)dt / 800.0f), this->scrolly + this->btw(this->pls[i].y, this->lastfailedy, (float)dt / 800.0f));
                }
            }
        }
        if (!this->tw->emptyp) {
            float cf = this->tw->curphase(nt);
            float v = cf * 2.0f - 1.0f;
            int offx = 0;
            int offy = 0;
            aimingp = true;
            if (this->targscore < 0.25f && cf > 0.75f) {
                this->px.setgray((int)((cf - 0.75f) * 255.0f / 0.25f));
            } else {
                this->px.setgray(0);
            }
            try {
                int ind = 4 - (int)((1.0f - v * v) * 5.0f);
                if (ind < 0) {
                    ind = 0;
                }
                this->cballx = this->ballx + (int)this->vel[0];
                this->cbally = this->bally + (int)this->vel[1];
                this->go[ind + this->pls[this->curpl].offset].draw(this->px, offx + this->scrollx + this->cballx, offy + this->scrolly + this->cbally);
            }
            catch (const std::exception& e) {
                std::cerr << e.what() << '\n';
            }
            if (this->cballx + this->scrollx + this->dim > cbw) {
                this->scrollx -= this->dim * 4;
            }
            if (this->cbally + this->scrolly + this->dim > cbh) {
                this->scrolly -= this->dim * 4;
            }
            if (this->cballx + this->scrollx < 0) {
                this->scrollx += this->dim * 4;
            }
            if (this->cbally + this->scrolly < 0) {
                this->scrolly += this->dim * 4;
            }
        } else {
            this->px.setgray(0);
            i = this->curpl;
            if (this->draggingp) {
                this->hitstrength = (int)((nt - this->dragt) % 600LL / 200LL) % 5;
                this->go[this->pls[i].offset + 5 - 1 - this->hitstrength].draw(this->px, this->scrollx + this->ballx, this->scrolly + this->bally);
            } else if (this->inholep) {
                this->px.setgray(127);
                this->go[this->pls[i].offset + (int)(4.0 * (1.0 + std::sin(pi * 2 * (double)((nt - this->victoryt) % 500LL) / 500.0)) / 2.0)].draw(this->px, this->scrollx + this->ballx, this->scrolly + this->bally);
            } else {
                this->px.setgray(255);
                this->ball.draw(this->px, this->scrollx + this->ballx, this->scrolly + this->bally);
                if (mx > this->scrollx + this->ballx - this->marg && mx < this->scrollx + this->ballx + this->dim + this->marg && my > this->scrolly + this->bally - this->marg && my < this->scrolly + this->bally + this->dim + this->marg) {
                    aimingp = true;
                    this->px.setgray(nt % 200LL > 100LL ? 127 : 0);
                } else {
                    this->px.setgray(nt % 500LL > 250LL ? 63 : 0);
                }
                this->go[this->pls[i].offset].draw(this->px, this->scrollx + this->ballx, this->scrolly + this->bally);
            }
        }
        if (this->tw->expirehappenedp) {
            if (this->targscore > 0.65f) {
                this->lastfailedp = false;
                this->ballx += (int)this->vel[0];
                this->bally += (int)this->vel[1];
                this->victoryt = nt;
                this->lastplayer = this->curpl;
                if (this->inholep) {
                    this->pls[this->curpl].x = this->ballx;
                    this->pls[this->curpl].y = this->bally;
                    ++this->pls[this->curpl].nstrokes;
                    this->pls[this->curpl].donep = true;
                    this->gameoverp = true;
                } else {
                    this->nextplayer();
                }
            } else {
                this->lastfailedp = true;
                this->victoryt = nt;
                this->lastplayer = this->curpl;
                this->nextplayer();
                this->lastfailedx = this->cballx;
                this->lastfailedy = this->cbally;
            }
        }
        if (this->gameoverp && mx < this->npls * dsc + 16 + 32 && my < 32) {
            this->px.brightenRect(0, 0, cbw, cbh);
            if (this->lastmb && !mb) {
                this->gameoverp = false;
                this->startgamep = false;
                this->inholep = false;
                this->lastfailedp = true;
                this->victoryt = 0LL;
                this->lastplayer = 0;
            }
        }
        int pox = this->ballx;
        int poy = this->bally;
        dscrolly = 2;
        dscrollx = 2;
        if (!this->draggingp && nt % 800LL > 400LL) {
            if (pox < -this->scrollx) {
                this->px.brightenRect(0, 0, dscrollx, cbh);
            }
            if (poy < -this->scrolly) {
                this->px.brightenRect(0, 0, cbw, dscrolly);
            }
            if (pox > cbw - this->scrollx) {
                this->px.brightenRect(cbw - dscrollx, 0, dscrollx, cbh);
            }
            if (poy > cbh - this->scrolly) {
                this->px.brightenRect(0, cbh - dscrolly, cbw, dscrolly);
            }
        }
        this->px.setgray(0);
        this->mori.draw(this->px, cbw - this->mori.w - 5, cbh - this->mori.h - 5);
        this->jm.draw(this->px, cbw - this->jm.w - 2, 2);
        if (!aimingp) {
            i = 0;
            while (i < this->npls) {
                this->px.setgray(255);
                this->ball.draw(this->px, 16 + i * dsc, 16);
                if (i == this->curpl) {
                    this->px.setgray(64);
                } else {
                    this->px.setgray(191);
                }
                this->go[this->pls[i].offset + 1].draw(this->px, 16 + i * dsc, 16);
                if (i == this->curpl) {
                    std::string s = std::to_string(this->pls[i].nstrokes);
                    int j = 0;
                    while (j < int(s.size())) {
                        this->nums[s[j] - 48].draw(this->px, 34 + i * dsc + j * 6, 21);
                        ++j;
                    }
                }
                ++i;
            }
        }
        this->lastmb = mb;
    }


    int inspect(int field) const override {
        switch (field) {
            case 0: return this->startgamep;
            case 1: return this->npls;
            case 2: return this->ballx;
            case 3: return this->bally;
            case 4: return this->draggingp;
            case 5: return this->tw->emptyp;
            case 6: return this->curpl;
            case 7: return this->scrolly;
            case 8: return this->curpl < 0 ? 0 : this->pls[this->curpl].nstrokes;
            default: return -1;
        }
    }
};

class GolfPanel : public fparkpanel {
    int selection = 0;
public:
    GolfPanel() : fparkpanel(256, 256, 30) {}
    void command(int id) override {
        const int course = id - 10;
        if (course >= 0 && course < int(sizeof(courses) / sizeof(*courses))) {
            this->selection = course;
            this->resetPage();
        }
    }
    std::unique_ptr<tgo2custom> makeCustom(pxg& px, Graphics& gv,
                                          const std::string& resources, std::int64_t) override {
        return std::unique_ptr<tgo2custom>(new morigolf(px, gv, this->cbw, this->cbh, resources, courses[selection]));
    }
};

}
}

AppletPage page() { return {"Mori Golf", 256, 256, false}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new fontpark::TrivialApplet<fontpark::GolfPanel>);
}
