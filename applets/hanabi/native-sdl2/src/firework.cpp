// Adapted from the cross-checked Java hanabi class; preserve evaluation order.
#include "model.hpp"

namespace hanabi {
    void Firework::inittype(int t) {
        int nph = 0;
        this->type = t;
        this->phtlen.clear();
        this->phdt.clear();
        this->pht.clear();
        nph = t < 0 || t >= int(this->nphases.size()) ? 1 : this->nphases[t];
        this->pht = std::vector<std::int64_t>(nph);
        this->phdt = std::vector<std::int64_t>(nph);
        this->phtlen = std::vector<std::int64_t>(nph);
        int i = 0;
        switch (this->type) {
            case 0: {
                this->phtlen[i++] = 3000L;
                this->phtlen[i++] = 3000L;
                break;
            }
            case 1: {
                this->phtlen[i++] = 2000L;
                this->phtlen[i++] = 800L;
                break;
            }
            case 2: {
                this->phtlen[i] = 1500L;
                break;
            }
            case 3: {
                this->phtlen[i++] = 2000L;
                this->phtlen[i++] = 1000L;
                break;
            }
            case 4: {
                this->phtlen[i++] = 3000L;
                break;
            }
            case 5: {
                this->phtlen[i++] = 2000L;
                this->phtlen[i++] = 2000L;
                break;
            }
            case 6: {
                this->phtlen[i++] = 3000L;
                break;
            }
            default: {
                this->phtlen[0] = 3000L;
            }
        }
        this->totaldur = 0L;
        i = 0;
        while (i < int(this->pht.size())) {
            this->pht[i] = this->totaldur;
            this->totaldur += this->phtlen[i];
            ++i;
        }
    }

    void Firework::flicker(Graphics& g) {
        g.setColor(this->flamec[this->flamen]);
        ++this->flamen;
        if (this->flamen >= int(this->flamec.size())) {
            this->flamen = 0;
        }
    }

    void Firework::buildflametable() {
        int i = 0;
        while (i < int(this->flamec.size())) {
            this->flamec[i] = this->blend(colors::yellow, colors::red, 0.9f - this->ran.nextFloat() / 3.0f);
            ++i;
        }
    }

    bool Firework::near(int x, int y) {
        return this->sensr.contains(x, y);
    }

    void Firework::unfire(std::int64_t) {
        this->flamet = -1L;
    }

    void Firework::phtcheck(std::int64_t nt) {
        int i = 0;
        while (i < int(this->pht.size())) {
            std::int64_t t = nt - this->birtht;
            if (t >= this->pht[i] && t < this->phtlen[i] + this->pht[i]) {
                this->curph = i;
                this->phdt[i] = t - this->pht[i];
            }
            ++i;
        }
    }

    void Firework::ignite(std::int64_t nt) {
        this->birtht = nt;
        this->hcrit = (int)((float)this->bds.height * this->ran.nextFloat() / 4.0f + (float)(this->bds.height / 2));
        this->birthtrc = -1L;
        this->flamet = -1L;
        this->ignitep = false;
        this->actual_totaldur = this->totaldur;
        int i = 0;
        while (i < int(this->pht.size())) {
            this->phdt[i] = -1L;
            ++i;
        }
        this->curph = -1;
        this->vy = this->cy;
        this->vx = (float)(this->bds.width / 2) - (float)this->bds.width * this->ran.nextFloat();
        int nparas = 15;
        this->parx.clear();
        this->pary.clear();
        this->parx = std::vector<int>(nparas);
        this->pary = std::vector<float>(nparas);
        int i2 = 0;
        while (i2 < nparas) {
            this->parx[i2] = 128 - this->cp->iran(256);
            this->pary[i2] = this->ran.nextFloat() * 0.25f + 1.0f;
            ++i2;
        }
        this->radiussc = this->ran.nextFloat() * 0.5f + 0.8f;
        this->col1 = colors::red;
        this->col2 = colors::green;
        switch (this->type) {
            case 0: {
                float hue = this->ran.nextFloat();
                this->col1 = hsb(hue, 1.0f, 1.0f);
                hue += 0.1f;
                if (hue >= 1.0f) {
                    hue -= 1.0f;
                }
                this->col2 = hsb(hue, 1.0f, 1.0f);
                return;
            }
            case 1: {
                this->col1 = colors::white;
                return;
            }
            case 3: {
                int a = this->ran.nextInt();
                this->col1 = (0xff000000u | std::uint32_t(a));
                this->col2 = (0xff000000u | std::uint32_t(~a));
                return;
            }
            case 4: {
                float hue = this->ran.nextFloat();
                this->col1 = hsb(hue, 1.0f, 1.0f);
                this->col2 = this->blend(this->col1, colors::white, 0.25f);
                return;
            }
            case 5: {
                float hue = this->ran.nextFloat();
                this->col1 = hsb(hue, 1.0f, 1.0f);
                this->col2 = hsb(hue, 0.25f, 1.0f);
                return;
            }
        }
    }

    void Firework::fire(std::int64_t nt, bool overridep) {
        if (this->birtht > 0L || this->birthtrc > 0L) {
            return;
        }
        if (this->birtht < 0L) {
            if (this->flamet < 0L) {
                this->flamet = nt;
                return;
            }
            if (nt - this->flamet < 500L && !overridep) {
                return;
            }
            this->ignitep = true;
        }
    }

    void Firework::drawwaitingstate(Graphics& g, std::int64_t) {
        g.setFont(this->fs[this->def]);
        g.setColor(colors::white);
        if (this->flamet > 0L) {
            this->flicker(g);
        }
        g.drawString(this->str, this->cx - this->lens[this->def], this->cy + this->fh[this->def]);
    }

    void Firework::drawrecoverystate(Graphics& g, std::int64_t nt) {
        if (nt - this->birthtrc > this->recoverydur) {
            this->birthtrc = -1L;
            return;
        }
        int v = (int)(255L - (nt - this->birthtrc) * 255L / this->recoverydur);
        std::int64_t dt = nt - this->birthtrc;
        dt = dt * 255L / this->recoverydur;
        if ((v = 255 - v) > 255) {
            v = 255;
        }
        if (v < 0) {
            v = 0;
        }
        {
            g.setColor((0xff000000u | std::uint32_t(v * 0x010101)));
            g.setFont(this->fs[this->def]);
            g.drawString(this->str, this->cx - this->lens[this->def], this->cy + this->fh[this->def]);
            return;
        }

    }

    void Firework::drawrise(Graphics& g, std::int64_t nt, std::int64_t len) {
        int ny;
        int nx = this->cx;
        this->cury = ny = this->cy - (int)((float)this->hcrit * this->ctab[(int)((nt - this->birtht) % len / (len / 100L)) % 100]);
        int fnum = this->def;
        g.setFont(this->fs[fnum]);
        g.drawString(this->str, nx - this->lens[fnum], ny + this->fh[fnum]);
    }

    void Firework::draw5(Graphics& g, std::int64_t) {
        if (this->curph == 0) {
            int ny;
            g.setColor(this->blend(colors::green, colors::blue, this->ran.nextFloat()));
            std::int64_t len = this->phtlen[0];
            int nx = this->cx;
            this->cury = ny = this->cy - (int)((float)this->hcrit * this->ctab[(int)(this->phdt[0] % len / (len / 100L))]);
            int fnum = this->def;
            g.setFont(this->fs[fnum]);
            g.drawString(this->str, nx - this->lens[fnum] + (int)(this->phdt[0] % 200L * 16L / 200L) * (this->phdt[0] / 200L % 2L == 0L ? -1 : 1), ny + this->fh[fnum]);
            return;
        }
        int ind = (int)(this->phdt[1] * 100L / this->phtlen[1]);
        float totalrad = this->ctab[ind] * 100.0f * this->radiussc;
        bool dontdrawp = true;
        int dang = (int)(90L * this->phdt[1] / this->phtlen[1]);
        int nsteps = 10;
        int fnum = 2;
        g.setFont(this->fs[2]);
        int i = 0;
        while (i < nsteps) {
            int j = 1;
            while (j < 5) {
                float rad = (float)j * totalrad / 4.0f;
                dontdrawp = true;
                int ang = i * 90 / nsteps + dang * j;
                int x = this->cx - this->lens[fnum] + (int)(rad * this->cs[ang %= 90]);
                int y = this->cury + (int)(rad * this->ss[ang]);
                if (this->phdt[1] > this->phtlen[1] - 500L) {
                    dontdrawp = this->cp->iran(100) > 50;
                }
                if (dontdrawp) {
                    if (i % 2 == 0) {
                        g.setFont(this->fs[this->def]);
                        g.setColor(this->col1);
                    } else {
                        g.setColor(this->col2);
                        g.setFont(this->fs[0]);
                    }
                    g.drawString(this->str, x, y);
                }
                ++j;
            }
            ++i;
        }
    }

    // Procyon reconstruction, verified against original draw6 bytecode.
    void Firework::draw6(Graphics& g, std::int64_t nt) {
        if (this->cp->flip()) {
            g.setColor(colors::gray);
        }
        else {
            g.setColor(colors::darkGray);
        }
        this->drawrise(g, nt, this->phtlen[0]);
        int fnum = 1;
        if (this->curph == 0) {
            int val = (int)(this->phdt[0] * 720L / this->phtlen[0]);
            float fval = this->phdt[0] / (float)this->phtlen[0];
            float radx = 100.0f * this->radiussc;
            float rady = 20.0f * this->radiussc;
            g.setFont(this->fs[fnum]);
            for (int i = 0; i < 3; ++i) {
                if (this->phdt[0] > this->phtlen[0] - 500L) {
                    float gval = -(float)(this->phdt[0] - this->phtlen[0]) / 500.0f;
                    switch (i) {
                        case 0: {
                            g.setColor(this->blend(colors::red, colors::black, gval));
                            break;
                        }
                        case 1: {
                            g.setColor(this->blend(colors::yellow, colors::black, gval));
                            break;
                        }
                        case 2: {
                            g.setColor(this->blend(colors::blue, colors::black, gval));
                            break;
                        }
                    }
                }
                else {
                    switch (i) {
                        case 0: {
                            g.setColor(colors::red);
                            break;
                        }
                        case 1: {
                            g.setColor(colors::yellow);
                            break;
                        }
                        case 2: {
                            g.setColor(colors::blue);
                            break;
                        }
                    }
                }
                g.drawString(this->str, this->cx - this->lens[fnum] + (int)(radx * fval * this->ss[(val + i * 90 / 3) % 90]), this->cury + (int)(rady * fval * this->cs[(val + i * 90 / 3) % 90]));
            }
        }
    }

    void Firework::draw2(Graphics& g, std::int64_t nt) {
        std::int64_t len = this->totaldur;
        int val = (int)((nt - this->birtht) % len / (len / 100L) / 2L);
        int myy = (int)(this->vy * this->ctab[val] * 1.5f);
        int myx = this->cx + (int)(this->vx * this->ctab[val]);
        g.setColor(hsb((float)(this->phdt[0] % 500L) / 500.0f, 1.0f, 1.0f));
        g.setFont(this->fs[this->def]);
        g.drawString(this->str, myx - this->lens[this->def], this->cy - myy);
    }

    void Firework::draw4(Graphics& g, std::int64_t nt) {
        std::int64_t len = this->totaldur;
        bool dontdrawp = false;
        int i = 0;
        while (i < int(this->parx.size())) {
            int val = (int)((nt - this->birtht) % len / (len / 200L));
            if (val >= 100) {
                val = 200 - val;
            }
            int x = this->cx + (int)((std::int64_t)this->parx[i] * ((nt - this->birtht) % len) / len);
            int y = this->cy - (int)(this->pary[i] * (float)this->hcrit * this->stab[val]);
            if (this->phdt[0] < this->phtlen[0] - 500L) {
                dontdrawp = this->cp->iran(100) > 50;
            }
            if (dontdrawp) {
                g.setColor(this->blend(this->col1, this->col2, this->ran.nextFloat()));
                int fnum = this->cp->iran(this->def);
                g.setFont(this->fs[fnum]);
                g.drawString(this->str, x - this->lens[fnum], y);
            }
            ++i;
        }
    }

    void Firework::draw3(Graphics& g, std::int64_t nt) {
        if (this->curph == 0) {
            g.setColor(this->blend(this->col1, this->col2, (float)(this->phdt[0] % 200L) / 200.0f));
            this->drawrise(g, nt, this->totaldur);
        }
        float dim = 10.0f * this->radiussc;
        if (this->curph == 1) {
            dim = (float)this->phdt[this->curph] * dim / (float)this->phtlen[this->curph];
            g.setFont(this->fs[0]);
            g.setColor(this->blend(this->col1, this->col2, this->ran.nextFloat()));
            int i = 0;
            while (i < int(this->shis.size())) {
                int x = (int)((float)this->shis[i] * dim + 0.5f) + this->cp->iran(3);
                int y = (int)((float)this->shis[i + 1] * dim + 0.5f) + this->cp->iran(3);
                g.drawString(this->str, this->cx - x, this->cury - y);
                i += 2;
            }
        }
    }

    void Firework::draw1(Graphics& g, std::int64_t nt) {
        std::int64_t len = this->totaldur;
        int nsteps = 5;
        int hsteps = 3;
        int fnum = this->def - 1;
        nsteps = (int)((float)nsteps * this->radiussc);
        hsteps = (int)((float)hsteps * this->radiussc);
        if (this->curph == 1) {
            g.setColor(this->blend(this->col1, colors::black, 1.0f - (float)this->phdt[1] / (float)this->phtlen[1]));
        } else {
            g.setColor(this->col1);
        }
        this->drawrise(g, nt, len);
        int myy = this->cy - this->cury;
        int j = 0;
        while (j < nsteps) {
            int y = (j + 1) * (this->hcrit - 100) / nsteps + 100;
            if (myy > y) {
                if (this->curph == 1) {
                    g.setFont(this->fs[fnum]);
                    // Original unused phase computation omitted.
                    float fval = (float)this->phdt[1] / (float)this->phtlen[1];
                    int ddy = (int)(fval * 4.0f);
                    g.setColor(this->blend(this->col1, colors::black, 1.0f - fval));
                    int totalrad = (int)(this->phdt[1] * (std::int64_t)this->bds.width / 6L / this->phtlen[1]);
                    int k = -hsteps;
                    while (k < hsteps + 1) {
                        g.drawString(this->str, this->cx - this->lens[fnum] + k * totalrad, this->cy - y - (int)((float)(myy - y) * 0.05f) + this->fh[fnum] + ddy);
                        ++k;
                    }
                } else {
                    g.setColor(colors::white);
                    g.setFont(this->fs[this->def - 1]);
                    g.drawString(this->str, this->cx - this->lens[this->def - 1], this->cy - y - (int)((float)(myy - y) * 0.05f) + this->fh[this->def - 1] / 2);
                }
            }
            ++j;
        }
    }

    void Firework::draw0(Graphics& g, std::int64_t nt) {
        int i;
        float rad;
        std::int64_t riset = this->phtlen[0];
        if (nt - this->birtht < riset) {
            this->drawrise(g, nt, riset + 200L);
            return;
        }
        int fnum = 0;
        float radtot = (int)(this->phdt[1] * 100L / this->phtlen[1]);
        radtot = 150.0f * this->radiussc * this->ctab[(int)radtot % 100];
        fnum = 0;
        g.setFont(this->fs[fnum]);
        int ang = 0;
        int strips = 20;
        g.setColor(this->col1);
        ang = 0;
        strips = 15;
        int j = 1;
        while (j < 4) {
            rad = (int)((0.5f + (float)j / 3.0f * 0.5f) * radtot);
            i = 0;
            while (i < strips) {
                ang %= 90;
                if (this->phdt[1] > this->phtlen[1] - 600L) {
                    g.setColor(this->blend(this->col1, colors::black, (1.0f - ((float)this->phdt[1] - (float)(this->phtlen[1] - 600L)) / 300.0f) * this->ran.nextFloat() * 0.5f + 0.5f));
                }
                int x = this->cx - this->lens[fnum] - (int)(rad * this->cs[ang]) + this->cp->iran2(0);
                int y = this->cury - (int)(rad * this->ss[ang]) + this->cp->iran2(0);
                g.drawString(this->str, x, y);
                ++i;
                ang += 90 / strips;
            }
            ++j;
        }
        g.setColor(colors::red);
        ang = 3;
        strips = 10;
        j = 1;
        while (j < 4) {
            rad = (float)j * radtot / 4.0f;
            i = 0;
            while (i < strips) {
                ang %= 90;
                if (this->phdt[1] > this->phtlen[1] - 500L) {
                    g.setColor(this->blend(this->col2, colors::black, (1.0f - ((float)this->phdt[1] - (float)(this->phtlen[1] - 500L)) / 300.0f) * this->ran.nextFloat() * 0.5f + 0.5f));
                }
                int x = this->cx - this->lens[fnum] - (int)(rad * this->cs[ang]) + this->cp->iran2(8);
                int y = this->cury - (int)(rad * this->ss[ang]) + this->cp->iran2(8);
                g.drawString(this->str, x, y);
                ++i;
                ang += 90 / strips;
            }
            ++j;
        }
    }

    void Firework::drawsensr(Graphics& g) {
        g.drawRect(this->sensr.x, this->sensr.y, this->sensr.width, this->sensr.height);
    }

    void Firework::mutate() {
        this->inittype(this->cp->iran(6));
    }

    void Firework::draw(Graphics& g, std::int64_t nt) {
        this->cp->iran(0);
        if (this->ignitep) {
            this->ignite(nt);
        }
        g.setFont(this->fs[this->def - 2]);
        if (this->birthtrc > 0L) {
            this->drawrecoverystate(g, nt);
        } else if (this->birtht > 0L && nt - this->birtht > this->totaldur - this->recoverydur / 2L) {
            this->birthtrc = nt; // Use the same monotonic frame clock as ignition.
        }
        if (this->birtht == -1L) {
            this->drawwaitingstate(g, nt);
            return;
        }
        if (nt - this->birtht > this->actual_totaldur) {
            this->birtht = -1L;
            this->mutate();
            return;
        }
        this->phtcheck(nt);
        switch (this->type) {
            case 0: {
                this->draw0(g, nt);
                return;
            }
            case 1: {
                this->draw1(g, nt);
                return;
            }
            case 2: {
                this->draw2(g, nt);
                return;
            }
            case 3: {
                this->draw3(g, nt);
                return;
            }
            case 4: {
                this->draw4(g, nt);
                return;
            }
            case 5: {
                this->draw5(g, nt);
                return;
            }
            case 6: {
                this->draw6(g, nt);
                return;
            }
        }
        this->drawrise(g, nt, this->totaldur);
    }

}
