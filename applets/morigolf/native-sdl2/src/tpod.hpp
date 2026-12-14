#pragma once

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <memory>
#include <vector>

namespace fontpark {

struct clocked {
    virtual ~clocked() = default;
    virtual void clock(std::int64_t) {}
};

struct tlib : clocked {
    enum { tptr = 1, tcpnow = 2, tcpatbirth = 3 };
};

struct tqu;
struct twrap;

struct tpod : clocked {
    tqu* tq = nullptr;
    twrap* ma = nullptr;
    std::int64_t bornt = -1;
    std::int64_t lifet;
    std::vector<float>* a = nullptr;
    std::vector<float>* b;
    std::vector<float> copy;
    int cptype;
    int info = 0;

    tpod(std::int64_t _lifet, int _cptype, std::vector<float>& pack)
        : lifet(_lifet), b(&pack), cptype(_cptype) {
        if (this->cptype == tlib::tcpnow) {
            this->copy = pack;
            this->b = &this->copy;
        }
    }

    bool unbornp() const { return this->bornt == -1; }
    float curphase(std::int64_t nt) const {
        if (this->bornt != -1) return (float)(nt - this->bornt) / (float)this->lifet;
        return 0.0f;
    }

    void birth(std::int64_t nt);
    void expire();
    void acquireparentinfo(tqu& _t);
};

struct tqu : clocked {
    std::vector<std::unique_ptr<tpod>> tp;
    int tpn = 16;
    int tn = 0;
    twrap& ma;

    explicit tqu(twrap& _ma) : tp(16), ma(_ma) {}
    void add(std::unique_ptr<tpod> _t) {
        if (this->tn >= this->tpn) {
            std::vector<std::unique_ptr<tpod>> tp2(this->tpn * 2);
            std::move(this->tp.begin(), this->tp.end(), tp2.begin());
            this->tpn *= 2;
            this->tp = std::move(tp2);
        }
        this->tp[this->tn++] = std::move(_t);
        this->tp[this->tn - 1]->acquireparentinfo(*this);
    }
    void ffwd();
    float curphase(std::int64_t nt) const {
        if (this->tn > 0) return this->tp[0]->curphase(nt);
        return 0.0f;
    }
    void purge();
    void clock(std::int64_t t) override;
};

struct twrap : clocked {
    std::vector<float> copy;
    std::vector<float>& a;
    std::vector<float> scr1, scr2;
    int len;
    tqu tq;
    tpod* lasttpod = nullptr;
    bool emptyp = true;
    bool expirehappenedp = false;
    int info = 0;

    explicit twrap(std::vector<float>& sample) : twrap(sample, false) {}
    twrap(std::vector<float>& sample, bool copyp)
        : copy(copyp ? sample.size() : 0), a(copyp ? copy : sample), scr1(a.size()), len(int(a.size())), tq(*this) {}

    void reportexpired(bool t) { this->expirehappenedp = t; }
    void clock(std::int64_t t) override {
        this->expirehappenedp = false;
        this->tq.clock(t);
    }
    std::vector<float>& acquirestate() {
        std::copy_n(this->a.begin(), this->len, this->scr1.begin());
        return this->scr1;
    }
    float curphase(std::int64_t nt) const { return this->tq.curphase(nt); }
    void add(std::unique_ptr<tpod> tt) {
        auto* added = tt.get();
        this->tq.add(std::move(tt));
        this->lasttpod = added;
    }
    void attachinfo2last(int info) {
        if (this->lasttpod) this->lasttpod->info = info;
    }
    void ffwd() { this->tq.ffwd(); }
    void purge() { this->tq.purge(); }
};

inline void tqu::ffwd() {
    if (this->tn > 0) {
        if (this->ma.lasttpod == this->tp[0].get()) this->ma.lasttpod = nullptr;
        --this->tn;
        this->ma.reportexpired(true);
        std::move(this->tp.begin() + 1, this->tp.begin() + 1 + this->tn, this->tp.begin());
        this->tp[this->tn].reset();
    }
}

inline void tqu::purge() {
    for (int i = 0; i < this->tn; ++i) this->tp[i].reset();
    this->tn = 0;
    this->ma.lasttpod = nullptr;
    this->ma.reportexpired(true);
    this->ma.emptyp = true;
}

inline void tqu::clock(std::int64_t t) {
    if (this->tn > 0) {
        tpod* ct = this->tp[0].get();
        if (ct->unbornp()) ct->birth(t);
        if (t >= ct->bornt + ct->lifet) {
            ct->expire();
            if (this->ma.lasttpod == ct) this->ma.lasttpod = nullptr;
            --this->tn;
            this->ma.reportexpired(true);
            std::move(this->tp.begin() + 1, this->tp.begin() + 1 + this->tn, this->tp.begin());
            this->tp[this->tn].reset();
            if (this->tn > 0) this->ma.emptyp = false;
        } else {
            ct->clock(t);
            this->ma.emptyp = false;
            this->ma.info = ct->info;
        }
    } else {
        this->ma.emptyp = true;
    }
}

inline void tpod::birth(std::int64_t nt) {
    this->bornt = nt;
    this->a = &this->ma->acquirestate();
    switch (this->cptype) {
        case tlib::tcpatbirth:
            this->copy = *this->b;
            this->b = &this->copy;
            break;
    }
    if (this->lifet < 0) {
        double sum = 0.0;
        int i = 0;
        while (i < this->ma->len) {
            double db = (*this->a)[i] - (*this->b)[i];
            sum += db * db;
            ++i;
        }
        sum = std::sqrt(sum);
        this->lifet = (std::int64_t)(sum * 1000.0 / (double)(-this->lifet));
    }
}

inline void tpod::expire() {
    std::copy(this->b->begin(), this->b->end(), this->ma->a.begin());
    std::copy(this->b->begin(), this->b->end(), this->a->begin());
}

inline void tpod::acquireparentinfo(tqu& _t) {
    this->tq = &_t;
    this->ma = &this->tq->ma;
}

struct tpodblend : tpod {
    bool reversep = false;
    tpodblend(std::int64_t _lifet, std::vector<float>& pack) : tpod(_lifet, 1, pack) {}
    tpodblend(std::int64_t _lifet, std::vector<float>& pack, int cptype, bool revp)
        : tpod(_lifet, cptype, pack), reversep(revp) {}
    void clock(std::int64_t t) override {
        auto& c = this->ma->a;
        int n = this->ma->len;
        float alph = (float)(t - this->bornt) / (float)this->lifet;
        if (this->reversep) alph = 1.0f - alph;
        int i = 0;
        while (i < n) {
            c[i] = (*this->a)[i] + ((*this->b)[i] - (*this->a)[i]) * alph;
            ++i;
        }
    }
};

struct tpodblend2 : tpodblend {
    tpodblend2(std::int64_t _lifet, std::vector<float>& pack, int cptype, bool revp)
        : tpodblend(_lifet, pack, cptype, revp) {}
    tpodblend2(std::int64_t _lifet, std::vector<float>& pack) : tpodblend(_lifet, pack) {}
    void clock(std::int64_t t) override {
        auto& c = this->ma->a;
        int n = this->ma->len;
        float alph = (float)(t - this->bornt) / (float)this->lifet;
        alph -= 1.0f;
        alph = 1.0f - alph * alph;
        alph = 1.0f - alph;
        if (this->reversep) alph = 1.0f - alph;
        int i = 0;
        while (i < n) {
            c[i] = (*this->a)[i] + ((*this->b)[i] - (*this->a)[i]) * alph;
            ++i;
        }
    }
};

}
