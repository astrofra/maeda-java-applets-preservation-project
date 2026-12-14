// CFR baseline: moritree with the node, jpt and plop inner classes.
#define FONT_PARK_LATE
#include "fontpark/panel.hpp"
#include "threedbuf2.hpp"

#include <map>

namespace fontpark {
namespace {

class moritree : public tgo2custom {
    struct jpt {
        const aim* im = nullptr;
        int x0 = 0;
        int y0 = 0;
        int x1 = 0;
        std::int64_t birtht = 0;
        bool alivep = 0;
        std::int64_t dtmax = 0;

        void setv(const aim& _im, int a, int b, int c, std::int64_t nt, std::int64_t _dtmax) {
            this->im = &_im;
            this->x0 = a;
            this->y0 = b;
            this->x1 = c;
            this->dtmax = _dtmax;
            this->birtht = nt;
            this->alivep = true;
        }

        void freelift() {
            this->alivep = false;
        }

        void draw(moritree& outer, std::int64_t nt) {
            if (!this->alivep) {
                return;
            }
            std::int64_t dt = nt - this->birtht;
            if (dt > this->dtmax) {
                this->freelift();
                return;
            }
            int x = this->x0 + (int)((std::int64_t)this->x1 * dt * dt / this->dtmax / this->dtmax);
            int y = this->y0 + (int)((std::int64_t)outer.cbh * dt * dt / this->dtmax / this->dtmax);
            if (x < 0 || y < 0 || x > outer.cbw || y > outer.cbh) {
                this->freelift();
            } else {
                this->im->draw(outer.px, x, y);
            }
        }
    };
    struct plop {
        const aim* im = nullptr;
        std::string s;
        int i = 0;
        int j = 0;
        int kindex = 0;
        std::int64_t t = 0;

        plop(const aim& a, std::string _s, int _i, int _j, int _k) {
            this->im = &a;
            this->s = _s;
            this->i = _i;
            this->j = _j;
            this->kindex = _k;
        }

        void sett(std::int64_t _t) {
            this->t = _t;
        }
    };
    struct node : std::enable_shared_from_this<node> {
        std::string s;
        const aim* im = nullptr;
        int nlevel = 0;
        std::int64_t diet = -1LL;
        std::int64_t expt = 0;
        float x = 0;
        float y = 0;
        float z = 0;
        int px = 0;
        int py = 0;
        int lastpx = 0;
        int secreti = 0;
        int secretj = 0;
        std::int64_t birtht = 0;
        int growtht = 500;
        std::weak_ptr<node> parent;
        bool rootp = true;
        moritree& outer;
        std::int64_t growthnodet = -1LL;
        std::vector<std::shared_ptr<node>> v;
        bool forceexpirep = false;

        void anointgrowthnode(std::int64_t nt) {
            this->growthnodet = nt;
        }

        void cleanup(std::int64_t nt) {
            int vs = this->v.size();
            int i = 0;
            while (i < vs) {
                auto n = this->v[i];
                if (n->expirep(nt)) {
                    if (outer.skilift(n->im, n->px, n->py, (n->px - n->lastpx) * 10, nt, 2000 + outer.pir(2000))) {
                        n->cleanup(nt);
                        this->v.erase(this->v.begin() + i);
                        if (n == outer.growthnode) {
                            outer.growthnode = shared_from_this();
                            this->anointgrowthnode(nt);
                        }
                        --vs;
                        continue;
                    }
                    return;
                }
                n->cleanup(nt);
                ++i;
            }
        }

        node(moritree& main, std::shared_ptr<node> _parent, std::int64_t _nt, std::string _s, const aim& _im, float _x, float _y, float _z, int _nlevel) : outer(main) {
            this->parent = _parent;
            this->rootp = !_parent;
            this->x = _x;
            this->y = _y;
            this->z = _z;
            this->s = _s;
            this->im = &_im;
            this->birtht = _nt;
            this->nlevel = _nlevel;
            this->expt = 3000 + outer.pir(3000);
        }

        void doexpire(std::int64_t nt) {
            if (!this->rootp) {
                this->forceexpirep = true;
                this->diet = nt;
                this->expt = 50LL;
            }
            int vs = this->v.size();
            int i = 0;
            while (i < vs) {
                this->v[i]->doexpire(nt);
                ++i;
            }
        }

        bool expirep(std::int64_t nt) {
            if (this->forceexpirep) {
                return true;
            }
            if (this->diet > 0LL) {
                return nt - this->diet > this->expt;
            }
            return false;
        }

        void tick(std::int64_t t, int (*pts)[3], const aim** pams, int* cols, std::shared_ptr<node>* bans, int* pptctr) {
            int vs = this->v.size();
            int ptctr = pptctr[0];
            std::int64_t dt = t - this->birtht;
            bool drawp = true;
            outer.tm->push3();
            if (dt > (std::int64_t)this->growtht) {
                outer.tm->translate3(this->x, this->y, this->z);
                outer.tm->getxyz(outer.vec4f, this->x, this->y, this->z);
            } else if (dt < 0LL) {
                drawp = false;
            } else {
                float sc = (float)dt / (float)this->growtht;
                outer.tm->translate3(sc * this->x, sc * this->y, sc * this->z);
            }
            outer.tm->getxyz(outer.vec4f, 0.0f, 0.0f, 0.0f);
            if (ptctr >= outer.mxpts) {
                std::clog << "exceeded max length\n";
                outer.tm->pop3();
                return;
            }
            pams[ptctr] = this->im;
            this->lastpx = this->px;
            bans[ptctr] = shared_from_this();
            int n = outer.orgx + (int)(outer.vec4f[0] + 0.5f);
            pts[ptctr][0] = n;
            this->px = n;
            int n2 = outer.orgy + (int)(0.5f + outer.vec4f[1]);
            pts[ptctr][1] = n2;
            this->py = n2;
            pts[ptctr][2] = (int)outer.vec4f[2];
            if (this->rootp) {
                cols[ptctr] = 255;
            } else if (this == outer.growthnode.get()) {
                std::int64_t dht;
                std::int64_t gt = t - this->growthnodet;
                cols[ptctr] = gt > 500LL ? (this->diet > 0LL ? ((dht = t - this->diet - (this->expt - 500LL)) < 500LL ? 127 + (int)(128LL * (500LL - dht) / 500LL) : 255) : 255) : 127 + (int)(128LL * gt / 500LL);
            } else if (this->diet > 0LL) {
                std::int64_t dht = t - this->diet - (this->expt - 500LL);
                cols[ptctr] = 127;
                cols[ptctr] = dht < 500LL && dht > 0LL ? 63 + (int)(64LL * (500LL - dht) / 500LL) : 127;
            } else {
                cols[ptctr] = 127;
            }
            pptctr[0] = pptctr[0] + 1;
            int i = 0;
            while (i < vs) {
                auto nn = this->v[i];
                nn->tick(t, pts, pams, cols, bans, pptctr);
                ++i;
            }
            if (vs == 0) {
                if (this->diet == -1LL) {
                    this->diet = t;
                }
            } else {
                this->diet = -1LL;
            }
            outer.tm->pop3();
        }

        std::shared_ptr<node> attach(std::int64_t nt, std::string _s, const aim& _im) {
            std::shared_ptr<node> nnode;
            int vs = this->v.size();
            std::int64_t futurebirtht = nt;
            std::int64_t dt = nt - this->birtht;
            float fv = (float)this->nlevel / 5.0f;
            if (fv > 1.0f) {
                fv = 1.0f;
            }
            float mindef = 8.0f * fv + outer.pfr(2.0f);
            float maxdef = 16.0f * fv + outer.pfr(4.0f);
            fv = (float)(8 - this->nlevel) / 8.0f;
            if (fv < 0.0f) {
                fv = 0.0f;
            }
            float mingrowth = 8.0f * fv + outer.pfr(4.0f);
            float maxgrowth = 16.0f * fv + outer.pfr(8.0f);
            if (vs == 0) {
                float x = outer.npfr(maxdef, mindef);
                float y = -outer.pfr(maxgrowth, mingrowth);
                float z = outer.npfr(maxdef, mindef);
                nnode = std::make_shared<node>(outer, shared_from_this(), futurebirtht, _s, _im, x, y, z, this->nlevel + 1);
                this->v.emplace_back(nnode);
            } else if (outer.ran.nextFloat() > 0.6f) {
                auto nn = this->v[outer.pir(vs - 1)];
                nnode = outer.growthnode = nn->attach(nt, _s, _im);
                nnode->anointgrowthnode(nt);
            } else {
                float x = outer.npfr(maxdef, mindef);
                float y = -outer.pfr(maxgrowth, mingrowth);
                float z = outer.npfr(maxdef, mindef);
                nnode = std::make_shared<node>(outer, shared_from_this(), futurebirtht, _s, _im, x, y, z, this->nlevel + 1);
                this->v.emplace_back(nnode);
            }
            return nnode;
        }

        void doprint(int nlev, std::int64_t nt) {
            int vs = this->v.size();
            int i = 0;
            while (i < nlev) {
                std::clog << " ";
                ++i;
            }
            std::clog << this->s << ": " << this->x << ", " << this->y << ", " << this->z
                      << " < " << vs << "> " << (this->diet > 0LL ? nt - this->diet : this->diet)
                      << " " << this->expirep(nt) << '\n';
            i = 0;
            while (i < vs) {
                auto nn = this->v[i];
                nn->doprint(nlev + 1, nt);
                ++i;
            }
        }
    };

    int orgx = 0, orgy = 0, imw = 0, imh = 0;
    const int mxpts = 256, mxjpts = 512;
    jpt jpts[512];
    float vec4f[4]{};
    Random ran;
    int cbw, cbh;
    pxg& px;
    aimcluster atlas;
    std::unique_ptr<threedbuf2> tm;
    using Atlas = std::vector<std::vector<aim>>;
    Atlas* am = nullptr;
    int nams = 0, whichnam = 0;
    Atlas ams[2];
    aim morim, jm;
    int bctr[1]{};
    int bpts[256][3]{};
    int bcols[256]{};
    const aim* bams[256]{};
    std::shared_ptr<node> bans[256]{};
    const std::vector<std::vector<std::string>> keys{
        {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", ".", "^"},
        {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
        {"a", "s", "d", "f", "g", "h", "j", "k", "l", ";", ":", "]"},
        {"z", "x", "c", "v", "b", "n", "m", ",", ".", "/", "\\"}};
    int cbx, cby;
    std::map<std::string, plop> ht;
    std::vector<std::shared_ptr<node>> allbn;
    std::vector<std::shared_ptr<node>> allgn;
    std::shared_ptr<node> basenode;
    std::shared_ptr<node> growthnode;
    int ylevelcutoff = 0;
    std::int64_t lastnt = 0;
    bool initp = false;
    int lastnam = 0;
    std::int64_t switchnamt = -1;
    std::int64_t switchnamdt = 1000;
    int lastmk = 0;
    int lastnamswitchctr = 0;
    int drawnGlyphs = 0;

public:
    void initskilift() {
        int i = 0;
        while (i < 512) {
            this->jpts[i].alivep = false;
            ++i;
        }
    }

    int getskilift() {
        int i = 0;
        while (i < 512) {
            if (!this->jpts[i].alivep) {
                return i;
            }
            ++i;
        }
        return -1;
    }

    bool skilift(const aim* im, int x0, int y0, int x1, std::int64_t nt, std::int64_t ntmax) {
        int j = this->getskilift();
        if (j == -1) {
            return false;
        }
        this->jpts[j].setv(*im, x0, y0, x1, nt, ntmax);
        return true;
    }

    void drawskilift(std::int64_t nt) {
        this->px.setgray(64);
        int i = 0;
        while (i < 512) {
            this->jpts[i].draw(*this, nt);
            ++i;
        }
    }

    int pir(int n) {
        return (int)(this->ran.nextFloat() * (float)n + 0.5f);
    }

    int pir(int n, int nmin) {
        int dn = n - nmin;
        return nmin + this->pir(dn);
    }

    float pfr(float n) {
        return this->ran.nextFloat() * n;
    }

    float pfr(float n, float nmin) {
        float dn = n - nmin;
        return nmin + dn;
    }

    float npfr(float n, float nmin) {
        float dn = n - nmin;
        if (this->ran.nextFloat() < 0.5f) {
            return dn + this->pfr(dn);
        }
        return -(dn + this->pfr(dn));
    }

    float npfr(float n) {
        return this->ran.nextFloat() * n * 2.0f - n;
    }

    void closing(float dt) override {
        this->px.fade2black((int)(255.0f - dt * 255.0f));
        this->px.draw(*this->myg, 0, 0);
    }

    moritree(pxg& _px, Graphics& gv, int _cbw, int _cbh, const std::string& resources,
             std::int64_t nt, std::uint64_t seed)
        : ran(seed), cbw(_cbw), cbh(_cbh), px(_px), cbx(_cbw / 2), cby(_cbh / 2) {
        this->myg = &gv;
        this->morim = aim(resources + "ims/mori_w.gif");
        this->jm = aim(resources + "ims/maedasm.gif");
        this->ams[this->nams++] = atlas.divvyxy(resources + "ims/kbd1c.gif", 12, 4);
        this->ams[this->nams++] = atlas.divvyxy(resources + "ims/kbd2c.gif", 12, 4);
        this->whichnam = 0;
        this->am = &this->ams[0];
        int k = 0;
        int j = 0;
        while (j < int(this->keys.size())) {
            int i = 0;
            while (i < int(this->keys[j].size())) {
                this->ht.erase(this->keys[j][i]);
                this->ht.emplace(this->keys[j][i], plop((*this->am)[i][j], this->keys[j][i], i, j, k++));
                auto n = std::make_shared<node>(*this, nullptr, nt, this->keys[j][i], (*this->am)[i][j], -(3 - j) * 2 + i * 15 - 90, j * 8, j * 15 - 30, 0);
                n->secreti = i++;
                n->secretj = j;
                this->allbn.emplace_back(n);
                this->allgn.push_back(n);
            }
            ++j;
        }
        this->imw = (*this->am)[0][0].w;
        this->imh = (*this->am)[0][0].h;
        this->tm.reset(new threedbuf2(false));
        this->bctr[0] = 0;
        this->initskilift();
    }

    void switchnam(std::int64_t nt) {
        this->lastnam = this->whichnam++;
        this->whichnam %= this->nams;
        this->am = &this->ams[this->whichnam];
        this->switchnamt = nt;
        this->lastnamswitchctr = 0;
    }

    int dogrow(const std::string& kstr, std::int64_t nt) {
        auto entry = this->ht.find(kstr);
        if (entry != this->ht.end()) {
            const plop& p = entry->second;
            int i = 0;
            while (i < 4) {
                int kindex = p.kindex;
                if (this->growthnode && this->growthnode->nlevel < 32) {
                    this->growthnode = this->allgn[kindex];
                    this->growthnode->attach(nt, kstr, (*this->am)[p.i][p.j]);
                    this->allgn[kindex] = this->growthnode;
                }
                ++i;
            }
            return p.kindex;
        }
        return -1;
    }

    void draw(Graphics& g, int cbw, int cbh, int mx, int my, bool mb, int mk, std::int64_t nt) override {
        std::int64_t birthdt = nt - this->t;
        try {
            this->px.setgray(0);
            this->px.fillRect(0, 0, cbw, cbh);
            if (this->lastmk != mk && mk == 32) {
                this->switchnam(nt);
                std::clog << "nam switched\n";
            }
            this->lastmk = mk;
            this->px.setgray(255);
            int hitkey = this->dogrow(std::string(1, char(mk)), nt);
            this->tm->push3();
            this->tm->rotate3(0.0f, (float)std::sin((double)(nt % 6000LL) * pi * 2.0 / 6000.0) * 45.0f, 0.0f);
            int nbn = this->allbn.size();
            this->orgx = this->cbx;
            this->orgy = cbh - cbh / 6;
            this->drawnGlyphs = 0;
            int j = 0;
            while (j < nbn) {
                this->growthnode = this->allgn[j];
                this->basenode = this->allbn[j];
                this->bctr[0] = 0;
                this->basenode->tick(nt, this->bpts, this->bams, this->bcols, this->bans, this->bctr);
                if (j == 0) {
                    this->ylevelcutoff = this->basenode->py;
                }
                int i = 0;
                while (i < this->bctr[0]) {
                    int x = this->bpts[i][0];
                    int y = this->bpts[i][1];
                    if (hitkey == j) {
                        this->px.setgray(255);
                    } else {
                        this->px.setgray(this->bcols[i]);
                    }
                    if (mb && mx > x - 3 && my > y - 3 && mx < x + this->imw + 3 && my < y + this->imh + 3) {
                        if (i == 0) {
                            hitkey = j;
                            this->dogrow(this->basenode->s, nt);
                            this->px.setgray(196);
                            this->bams[i]->draw(this->px, x, y);
                        } else if (y < this->ylevelcutoff - 16) {
                            this->bans[i]->doexpire(nt);
                            this->px.setgray(63);
                            this->bams[i]->draw(this->px, x, y);
                        }
                    } else {
                        this->bams[i]->draw(this->px, x, y);
                    }
                    ++i;
                }
                this->drawnGlyphs += this->bctr[0];
                this->basenode->cleanup(nt);
                this->allgn[j] = this->growthnode;
                ++j;
            }
            this->tm->pop3();
            this->drawskilift(nt);
            if (birthdt < 2000LL) {
                this->px.setgray(tg2::blend(255, 0, (float)birthdt / 2000.0f));
            } else {
                this->px.setgray(255);
            }
            this->morim.draw(this->px, cbw - 100, cbh - 40);
            this->jm.draw(this->px, cbw - 9, 5);
            this->lastnt = nt;
        }
        catch (const std::exception& e) {
            std::cerr << e.what() << '\n';
        }
    }


    int inspect(int field) const override {
        switch (field) {
            case 0: return int(this->allbn.size());
            case 1: return this->drawnGlyphs;
            case 2: return this->whichnam;
            case 3: return int(std::count_if(std::begin(this->jpts), std::end(this->jpts),
                                              [](const jpt& point) { return point.alivep; }));
            default: return -1;
        }
    }
};

class TreePanel : public fparkpanel {
    bool deterministic = false;
public:
    TreePanel() : fparkpanel(400, 400, 30) {}
    void setDeterministic(bool enabled) override {
        fparkpanel::setDeterministic(enabled);
        deterministic = enabled;
    }
    std::unique_ptr<tgo2custom> makeCustom(pxg& px, Graphics& gv,
                                          const std::string& resources, std::int64_t nt) override {
        return std::unique_ptr<tgo2custom>(new moritree(px, gv, this->cbw, this->cbh, resources, nt,
                                                        deterministic ? 0 : std::uint64_t(nt)));
    }
};

}
}

AppletPage page() { return {"FontPark Tree", 400, 400, false}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new fontpark::TrivialApplet<fontpark::TreePanel>);
}
