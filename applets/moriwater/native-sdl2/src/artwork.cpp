// CFR baseline: TrivialApplet, fparkpanel, moriwater and droplet.
#include "fontpark/panel.hpp"
#include "fontpark/perlinnoise.hpp"

#include <map>

namespace fontpark {
namespace {

struct droplet {
    int x = 0;
    int y = 0;
    std::int64_t t = 0;
    const aim* imsml;
    const aim* imbig;
    int uc = 0;
    int ws = 0;
    int wb = 0;
    int phase = 0;
    std::int64_t floatt = 0;
    int fws = 0;
    int fwb = 0;
    int fallspeed = 0;
    int size = 0;

    droplet(int _x, int _y, std::int64_t _t, const aim* _imsml, const aim* _imbig, int _size) {
        this->t = _t;
        this->x = _x;
        this->y = _y;
        this->imsml = _imsml;
        this->imbig = _imbig;
        this->fws = this->imsml->w;
        this->fwb = this->imbig->w;
        this->ws = this->imsml->w / 2;
        this->wb = this->imbig->w / 2;
        this->uc = 0;
        this->fallspeed = 0;
        this->size = _size;
    }
};


class moriwater : public tgo2custom {
    std::vector<droplet> v;
    int ylev = 0;
    int tylev = 0;
    std::int64_t tylevt = 0;
    std::int64_t lastmb = 0;
    std::map<int, std::vector<std::vector<aim>>> imght;
    pxg& px;
    fparkpanel& panel;
    aimcluster atlas;
    perlinnoise perlin;
    int dimx = 7;
    int dimy = 6;
    aim jm;
    aim mori;
    std::vector<int> sizetab{15, 20, 25, 50};
    std::vector<aim> labels;
    std::int64_t fallt = 0;
    Color skyblue{0, 96, 255};
    int indc = 0;
    int nextszsm = 0, nextszbig = 0;
    int nextind = 0;
    int nextszsmind = 0, nextszbigind = 1;
    std::vector<int> sin200off;

public:
    moriwater(pxg& _px, Graphics& gv, int cbw, int cbh, const std::string& dir, fparkpanel& host)
        : px(_px), panel(host) {
        int i;
        this->tylev = this->ylev = cbh / 2;
        this->lastmb = 0LL;
        int cby = cbh / 2;
        int nsteps = 0;
        int step = 0;
        this->myg = &gv;
        this->mori = aim(dir + "waterims/mori_w2.gif");
        this->labels = atlas.divvyy(dir + "waterims/labels.gif", this->dimy);
        nsteps = int(this->sizetab.size());
        gv.setColor(Color::white);
        gv.fillRect(0, 0, cbw, cbh);
        gv.setColor(Color::black);
        gv.drawLine(0, cby, cbw, cby);
        const std::string s = "Copyright 2001. Morisawa Co., Ltd.";
        gv.drawString(s, cbw / 2 - gv.getFontMetrics().stringWidth(s) / 2, cbh - 16);
        i = 0;
        while (i < cbw) {
            int gr = i * 255 / cbw;
            gv.setColor(Color(gr, gr, gr));
            gv.drawLine(i, cby + 2, i, cby - 2);
            ++i;
        }
        this->jm = aim(dir + "waterims/maedasm.gif");
        gv.setColor(Color::black);
        step = 0;
        while (step < nsteps) {
            this->imght.emplace(this->sizetab[step], atlas.divvyxy(dir + "waterims/im" + std::to_string(this->sizetab[step]) + ".gif", this->dimx, this->dimy));
            gv.drawLine(0, cby + 2, step * cbw / nsteps, cby + 2);
            gv.drawLine(0, cby - 2, step * cbw / nsteps, cby - 2);
            gv.drawLine(step * cbw / nsteps, cby - 4, step * cbw / nsteps, cby + 4);
            ++step;
        }
    }

    void closing(float dt) override {
        this->px.fade2white((int)(dt * 255.0f));
        this->px.draw(*this->myg, 0, 0);
    }

    void draw(Graphics& g2, int cbw, int cbh, int mx, int my, bool mb, int mk, std::int64_t nt) override {
        int ydraw;
        droplet* d;
        int j;
        int y = 0;
        int cbx = cbw / 2;
        int cby = cbh / 2;
        float ntseed = (float)(nt % 255000LL) / 1000.0f;
        if (this->sin200off.empty()) {
            this->sin200off.resize(200);
            j = 0;
            while (j < 200) {
                this->sin200off[j] = (int)(6.0 * std::sin(pi * (double)j / 200.0));
                ++j;
            }
        }
        this->nextszsm = this->sizetab[this->nextszsmind];
        this->nextszbig = this->sizetab[this->nextszbigind];
        this->px.setgray(255);
        this->px.fillRect(0, 0, cbw, cbh);
        if (mb && nt - this->lastmb > 200LL && my < this->ylev + this->nextszsm) {
            int szsm = this->nextszsm;
            int ind = this->nextind;
            int szbig = this->nextszbig;
            bool donep = false;
            int i = 0;
            while (i < int(this->sizetab.size()) - 1) {
                if (this->panel.myr(100) < 40) {
                    this->nextszsmind = i;
                    this->nextszbigind = i + 1;
                    donep = true;
                    break;
                }
                ++i;
            }
            if (!donep) {
                this->nextszsmind = 0;
                this->nextszbigind = int(this->sizetab.size()) - 1;
            }
            this->indc += this->panel.myr(this->dimx) + this->panel.myr(this->dimx);
            this->nextind = this->indc % (this->dimx * this->dimy);
            const aim& imsm = this->imght.at(szsm)[ind % this->dimx][ind / this->dimx];
            const aim& imbg = this->imght.at(szbig)[ind % this->dimx][ind / this->dimx];
            this->v.emplace_back(mx - szsm / 2 - 4, my - szsm / 2 - 4, nt, &imsm, &imbg, szsm);
            droplet& d2 = this->v.back();
            this->lastmb = nt;
            this->tylev += d2.size * d2.size / 100;
            if (my > this->ylev + d2.wb) {
                d2.fallspeed = 1 + this->panel.myr(3);
                d2.phase = 2;
            } else if (my < this->ylev - d2.ws) {
                d2.phase = 0;
            } else {
                d2.floatt = nt;
                d2.y = my;
                d2.phase = 1;
            }
        }
        y = (int)((double)(16.0f * this->perlin.noise(ntseed, 0.0f)) + 0.5);
        int x2 = 0;
        int x1 = 0;
        int n = this->v.size();
        if (nt - this->tylevt > 100LL && this->tylev != this->ylev) {
            this->ylev = this->ylev < this->tylev ? (this->ylev += 2) : (this->ylev -= 2);
            this->tylevt = nt;
        }
        y = this->ylev + y;
        std::int64_t dt = nt - this->t;
        if (dt < 2000LL) {
            this->px.setgray(tg2::blend(100, 255, (float)dt / 2000.0f));
            this->px.fillRect(0, 0, cbw, y);
            this->px.setgray(tg2::blend(0, 255, (float)dt / 2000.0f));
            this->mori.draw(this->px, cbw - this->mori.w - 4, cbh - this->mori.h - 4);
        } else {
            this->px.setgray(100);
            this->px.fillRect(0, 0, cbw, y);
            this->px.setgray(0);
            this->mori.draw(this->px, cbw - this->mori.w - 4, cbh - this->mori.h - 4);
        }
        this->px.setgray(255);
        this->jm.draw(this->px, cbw - 9, 5);
        this->px.setClip(0, 0, cbw, y);
        this->px.setgray(0);
        if (nt - this->fallt > 40LL) {
            int i = 0;
            while (i < n) {
                d = &this->v[i];
                if (d->phase == 0) {
                    d->y += d->ws + d->uc;
                    ++d->uc;
                    if (d->y > y && d->y < y + d->fwb) {
                        d->floatt = nt;
                        d->y = y;
                        d->phase = 1;
                        j = 0;
                        while (j < n) {
                            droplet& d2 = this->v[i];
                            if (j != i && std::abs(d2.x - d->x) < 8) {
                                d2.x += this->panel.mynpr(8);
                            }
                            ++j;
                        }
                    }
                } else if (d->phase == 2) {
                    d->y += d->wb / 2 + d->fallspeed;
                }
                if (d->phase == 1 && nt - d->floatt > (std::int64_t)(3000 + this->panel.myr(5000))) {
                    d->fallspeed = 1 + this->panel.myr(d->wb / 2);
                    d->phase = 2;
                }
                ++i;
            }
            this->fallt = nt;
        }
        int i = 0;
        while (i < this->v.size()) {
            d = &this->v[i];
            if (d->y - d->wb > cbh) {
                int size = d->size;
                this->v.erase(this->v.begin() + i);
                --i;
                this->tylev -= size * size / 100;
            }
            ++i;
        }
        n = this->v.size();
        this->px.setgray(255);
        i = 0;
        while (i < n) {
            d = &this->v[i];
            bool y2 = false;
            if (d->phase == 1) {
                d->y = y - (int)((double)((float)d->ws * this->perlin.noise(ntseed, i)) + 0.5);
            }
            if ((ydraw = d->y - d->ws) - d->fws < y) {
                std::int64_t dt2 = nt - d->floatt;
                int myx = -d->ws + x1 + d->x;
                int dy = 0;
                if (dt2 < 200LL) {
                    dy = this->sin200off[(int)dt2];
                }
                d->imsml->draw(this->px, myx, ydraw + dy);
            }
            ++i;
        }
        this->px.setClip(0, y, cbw, cbh - y);
        this->px.setgray(0);
        i = 0;
        while (i < n) {
            d = &this->v[i];
            bool y3 = false;
            if (d->phase == 1) {
                d->y = y - (int)((double)((float)d->wb * this->perlin.noise(ntseed, i)) + 0.5);
            }
            if ((ydraw = d->y - d->wb) > y - d->fwb) {
                std::int64_t dt2 = nt - d->floatt;
                int dy = 0;
                if (dt2 < 200LL) {
                    dy = this->sin200off[(int)dt2];
                }
                d->imbig->draw(this->px, -d->wb + x2 + d->x + (int)((double)((float)d->wb * this->perlin.noise(i, ntseed)) + 0.5), ydraw + dy);
            }
            ++i;
        }
        this->px.setClip(0, 0, cbw, cbh);
        if (my < this->ylev + this->nextszsm) {
            const aim& imsm = this->imght.at(this->nextszsm)[this->nextind % this->dimx][this->nextind / this->dimx];
            if (nt % 400LL > 250LL) {
                this->px.setgray(192);
            } else {
                this->px.setgray(255);
            }
            imsm.draw(this->px, mx - this->nextszsm, my - this->nextszsm);
            this->px.setgray(255);
            this->labels[this->nextind / this->dimx].draw(this->px, mx + 4, my - this->labels[this->nextind / this->dimx].h - 2);
        }
        this->px.setgray(32);
        this->px.drawRect(0, 0, cbw, cbh);
    }

    int inspect(int field) const override {
        switch (field) {
            case 0: return int(this->v.size());
            case 1: return this->ylev;
            case 2: return this->tylev;
            case 3: return this->nextind;
            case 4: return this->v.empty() ? -1 : this->v.front().phase;
            case 5: return this->v.empty() ? -1 : this->v.front().y;
            default: return -1;
        }
    }
};

class WaterPanel : public fparkpanel {
public:
    WaterPanel() : fparkpanel(300, 400, 10) {}
    std::unique_ptr<tgo2custom> makeCustom(pxg& px, Graphics& gv,
                                          const std::string& resources, std::int64_t) override {
        return std::unique_ptr<tgo2custom>(new moriwater(px, gv, this->cbw, this->cbh, resources, *this));
    }
};

}
}

AppletPage page() { return {"FontPark Water", 300, 400, true}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new fontpark::TrivialApplet<fontpark::WaterPanel>);
}
