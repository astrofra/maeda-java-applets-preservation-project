// IMDA preserves the tangram construction and animation atoms recovered from the Java classes.
#include "host.hpp"
#include <array>
#include <cmath>
#include <iostream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;
bool fixedClock = false;
std::int64_t sampleTime = 0;
std::int64_t wallClock() { return fixedClock ? sampleTime : currentTimeMillis(); }

int sar(int value, int bits) {
    const int divisor = 1 << bits;
    return value / divisor - (value < 0 && value % divisor != 0);
}

int fixed16(int value) { return value * 65536; }

struct Ctm {
    float gctm[9]{};
    int cp{};
    const int N = 16;
    float ctms[16][9]{};
    int penx{};
    int peny{};
    int ONEHALF = 32768;
    std::vector<int> xpts = std::vector<int>(256);
    std::vector<int> ypts = std::vector<int>(256);
    int growchunk = 256;
    int npts{};
    Graphics* gr = nullptr;

    void MultMat3x3(float* a, float* b, float* dest) {
        dest[0] = a[0] * b[0] + a[1] * b[3] + a[2] * b[6];
        dest[1] = a[0] * b[1] + a[1] * b[4] + a[2] * b[7];
        dest[2] = 0.0f;
        dest[3] = a[3] * b[0] + a[4] * b[3] + a[5] * b[6];
        dest[4] = a[3] * b[1] + a[4] * b[4] + a[5] * b[7];
        dest[5] = 0.0f;
        dest[6] = a[6] * b[0] + a[7] * b[3] + a[8] * b[6];
        dest[7] = a[6] * b[1] + a[7] * b[4] + a[8] * b[7];
        dest[8] = 1.0f;
    }

    void identityctm(float* a) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void CopyMat3x3(float* a, float* b) {
        b[0] = a[0];
        b[1] = a[1];
        b[2] = a[2];
        b[3] = a[3];
        b[4] = a[4];
        b[5] = a[5];
        b[6] = a[6];
        b[7] = a[7];
        b[8] = a[8];
    }

    void MakeTranslationMatrix(float* a, float dx, float dy) {
        a[0] = 1.0f;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = dx;
        a[7] = dy;
        a[8] = 1.0f;
    }

    void MakeScaleMatrix(float* a, float sx, float sy) {
        a[0] = sx;
        a[1] = 0.0f;
        a[2] = 0.0f;
        a[3] = 0.0f;
        a[4] = sy;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void MakeRotationMatrix(float* a, float rtheta) {
        double theta = (double)rtheta * pi / 180.0;
        a[0] = (float)std::cos(theta);
        a[1] = (float)std::sin(theta);
        a[2] = 0.0f;
        a[3] = -((float)std::sin(theta));
        a[4] = (float)std::cos(theta);
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void MakeSkewMatrix(float* a, float rtheta, float rtheta2) {
        double theta = (double)rtheta * pi / 180.0;
        double theta2 = (double)rtheta2 * pi / 180.0;
        a[0] = 1.0f;
        a[1] = (float)std::tan(theta);
        a[2] = 0.0f;
        a[3] = -((float)std::tan(theta2));
        a[4] = 1.0f;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    void rotctm(float* a, float theta) {
        float scratch[9]{};
        float rotmat[9]{};
        this->CopyMat3x3(a, scratch);
        this->MakeRotationMatrix(rotmat, theta);
        this->MultMat3x3(rotmat, scratch, a);
    }

    void skewctm(float* a, float theta, float theta2) {
        float scratch[9]{};
        float rotmat[9]{};
        this->CopyMat3x3(a, scratch);
        this->MakeSkewMatrix(rotmat, theta, theta2);
        this->MultMat3x3(rotmat, scratch, a);
    }

    void transctm(float* a, float dx, float dy) {
        float scratch[9]{};
        float xlatemat[9]{};
        this->CopyMat3x3(a, scratch);
        this->MakeTranslationMatrix(xlatemat, dx, dy);
        this->MultMat3x3(xlatemat, scratch, a);
    }

    void scalectm(float* a, float sx, float sy) {
        float scratch[9]{};
        float scalemat[9]{};
        this->CopyMat3x3(a, scratch);
        this->MakeScaleMatrix(scalemat, sx, sy);
        this->MultMat3x3(scalemat, scratch, a);
    }

    void init() {
        this->cp = 0;
        this->identityctm(this->gctm);
        this->CopyMat3x3(this->gctm, this->ctms[0]);
    }

    Ctm() {
        this->init();
    }

    void getmat(float* f) { this->CopyMat3x3(this->gctm, f); }
    void setmat(float* f) { this->CopyMat3x3(f, this->gctm); }

    void push() {
        if (this->cp + 1 >= 16) {
            return;
        }
        this->CopyMat3x3(this->gctm, this->ctms[this->cp]);
        ++this->cp;
        this->CopyMat3x3(this->gctm, this->ctms[this->cp]);
    }

    void pop() {
        if (this->cp == 0) return;
        --this->cp;
        this->CopyMat3x3(this->ctms[this->cp], this->gctm);
    }

    void rotate(float theta) {
        this->rotctm(this->gctm, theta);
    }

    void skew(float theta, float theta2) {
        this->skewctm(this->gctm, theta, theta2);
    }

    void translate(float dx, float dy) {
        this->transctm(this->gctm, dx, dy);
    }

    void scale(float sx, float sy) {
        this->scalectm(this->gctm, sx, sy);
    }

    void moveto(float x, float y) {
        this->penx = this->x(x, y);
        this->peny = this->y(x, y);
        this->npts = 0;
        this->addpt(this->penx, this->peny);
    }

    void addpt(int x, int y) {
        this->penx = x;
        this->peny = y;
        if (this->npts > int(this->xpts.size()) - 16) {
            int len = int(this->xpts.size());
            std::clog << "*** Growing internal bezier cache larger to total " << (len << this->growchunk) << '\n';
            std::vector<int> a(len + this->growchunk);
            std::vector<int> b(len + this->growchunk);
            int i = 0;
            while (i < len) {
                a[i] = this->xpts[i];
                b[i] = this->ypts[i];
                ++i;
            }
            this->xpts.swap(a);
            this->ypts.swap(b);
            std::clog << "**> Successful." << '\n';
        }
        this->xpts[this->npts] = this->penx;
        this->ypts[this->npts++] = this->peny;
    }

    void curveto(float p2x, float p2y, float p3x, float p3y, float p4x, float p4y) {
        int a = this->x(p2x, p2y);
        int b = this->y(p2x, p2y);
        int c = this->x(p3x, p3y);
        int d = this->y(p3x, p3y);
        int e = this->x(p4x, p4y);
        int f = this->y(p4x, p4y);
        this->BCurve(fixed16(this->penx), fixed16(this->peny), fixed16(a), fixed16(b), fixed16(c), fixed16(d), fixed16(e), fixed16(f));
        this->addpt(e, f);
    }

    void lineto(float x, float y) {
        this->addpt(this->x(x, y), this->y(x, y));
    }

    void strokeandfill(Graphics& g, Color cstroke, Color cfill) {
        g.setColor(cfill);
        this->gr = &g;
        this->gr->fillPolygon(this->xpts.data(), this->ypts.data(), this->npts);
        g.setColor(cstroke);
        this->stroke(g);
    }

    void fill(Graphics& g) {
        this->gr = &g;
        this->gr->fillPolygon(this->xpts.data(), this->ypts.data(), this->npts);
        this->npts = 0;
    }

    void stroke(Graphics& g) {
        this->gr = &g;
        this->gr->drawPolygon(this->xpts.data(), this->ypts.data(), this->npts);
        this->npts = 0;
    }

    void BCurve(int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4) {
        int y34;
        int y234;
        int y23;
        int y12;
        int y123;
        int y1234;
        int dy;
        int x12 = sar(x1 + x2, 1);
        int x23 = sar(x2 + x3, 1);
        int x123 = sar(x12 + x23, 1);
        int x34 = sar(x3 + x4, 1);
        int x234 = sar(x23 + x34, 1);
        int x1234 = sar(x123 + x234, 1);
        int dx = sar(x1 < x1234 ? x1234 - x1 : x1 - x1234, 16);
        y12 = sar(y1 + y2, 1);
        y23 = sar(y2 + y3, 1);
        y123 = sar(y12 + y23, 1);
        y34 = sar(y3 + y4, 1);
        y234 = sar(y23 + y34, 1);
        y1234 = sar(y123 + y234, 1);
        dy = sar(y1 < y1234 ? y1234 - y1 : y1 - y1234, 16);
        if (dx + dy > 10) {
            this->BCurve(x1, y1, x12, y12, x123, y123, x1234, y1234);
        }
        int newx = sar(x1234 + this->ONEHALF, 16);
        int newy = sar(y1234 + this->ONEHALF, 16);
        this->penx = newx;
        this->peny = newy;
        this->addpt(this->penx, this->peny);
        dx = sar(x1234 < x4 ? x4 - x1234 : x1234 - x4, 16);
        dy = sar(y1234 < y4 ? y4 - y1234 : y1234 - y4, 16);
        if (dx + dy > 10) {
            this->BCurve(x1234, y1234, x234, y234, x34, y34, x4, y4);
        }
    }

    int x(float x, float y) {
        return (int)(x * this->gctm[0] + y * this->gctm[3] + this->gctm[6] + 0.5f);
    }

    int xsc(float x) {
        return (int)(x * this->gctm[0] + 0.5f);
    }

    int ysc(float x) {
        return (int)(x * this->gctm[4] + 0.5f);
    }

    int y(float x, float y) {
        return (int)(x * this->gctm[1] + y * this->gctm[4] + this->gctm[7] + 0.5f);
    }
};

struct tpack {
    float rot;
    float tx;
    float ty;
    float sc;
    bool ref = false;
    float refv;

    void setvals(float r, float x, float y, float s) {
        this->rot = r;
        this->tx = x;
        this->ty = y;
        this->sc = s;
    }

    void adjust() {
        this->ty -= 1000.0f;
    }

    void calcrefv() {
        this->refv = this->ref ? -100 : 100;
    }

    tpack() {
    }
};

struct fatom {
    int sx{};
    int sy{};
    int sz{};
    int ex{};
    int ey{};
    int ez{};
    int cx;
    int cy;
    int cz;
    std::int64_t t = -1LL;
    fatom* trigfa = nullptr;
    std::int64_t dur0{};
    std::int64_t trig0{};
    std::int64_t dur{};
    std::int64_t trig{};
    std::int64_t localnt{};
    bool permission_to_startp = false;
    int dims = 1;
    static const int LINEAR = 1;
    static const int SLOWDOWN_XSQ = 2;
    static const int FASTUP_XSQ = 3;
    static const int SLOWER_SLOWDOWN_XSQ = 4;
    static const int FASTER_FASTUP_XSQ = 5;
    int motiontype = 4;
    static const int TERMINAL = 0;
    static const int REWIND = 1;
    static const int ROUNDTRIP = 2;
    static const int SINGLEROUNDTRIP = 3;
    static const int CYCLE_TERMINAL = 4;
    int endtype{};
    std::int64_t trigcycle{};
    std::int64_t tcycle = -1LL;
    bool onwaybackp = false;
    float efloata{};
    float efloatb{};

    fatom() {
    }

    fatom(int x1, int y1, int x2, int y2) {
        this->setposition(x1, y1, x2, y2);
    }

    void setposition(int x1, int y1, int x2, int y2) {
        this->dims = 2;
        this->cx = this->sx = x1;
        this->cy = this->sy = y1;
        this->ex = x2;
        this->ey = y2;
        this->t = -1LL;
    }

    fatom(int x1, int y1, int z1, int x2, int y2, int z2) {
        this->setposition(x1, y1, z1, x2, y2, z2);
    }

    void setposition(int x1, int y1, int z1, int x2, int y2, int z2) {
        this->dims = 3;
        this->cx = this->sx = x1;
        this->cy = this->sy = y1;
        this->ex = x2;
        this->ey = y2;
        this->cz = this->sz = z1;
        this->ez = z2;
        this->t = -1LL;
    }

    fatom(int x1, int x2) {
        this->setposition(x1, x2);
    }

    void setdur(std::int64_t d) {
        this->dur = this->dur0 = d;
    }

    void settrig(std::int64_t d) {
        this->trig = this->trig0 = d;
    }

    void setposition(int x1, int x2) {
        this->dims = 1;
        this->cx = this->sx = x1;
        this->ex = x2;
        this->t = -1LL;
    }

    void setmotiontype(int typ) {
        this->motiontype = typ;
    }

    void setendtype(int nn) {
        this->endtype = nn;
    }

    void rewind() {
        this->t = wallClock();
        this->onwaybackp = false;
        this->dur = this->dur0;
        this->trig = this->trig0;
    }

    void setendtypecycle(std::int64_t cyc, std::int64_t trg) {
        this->trigcycle = cyc;
        this->dur = cyc;
        this->endtype = 4;
        this->trig = trg;
    }

    void roundtrip() {
        this->cx = this->ex;
        this->cy = this->ey;
        this->cz = this->ez;
        this->ex = this->sx;
        this->ey = this->sy;
        this->ez = this->sz;
        this->sx = this->cx;
        this->sy = this->cy;
        this->sz = this->cz;
        this->t = wallClock();
        this->onwaybackp = !this->onwaybackp;
    }

    void doit() {
        this->onwaybackp = false;
        this->t = wallClock();
    }

    void doit(std::int64_t mydur) {
        this->doit(mydur, 0LL);
    }

    void doit(std::int64_t mydur, std::int64_t mytrig) {
        this->doit();
        this->setdur(mydur);
        this->settrig(mytrig);
    }

    void draw(Graphics& g) {
        g.setColor(Color::red);
        g.fillOval(this->cx, this->cy, 8, 8);
    }

    bool finishedp() {
        if (this->t == -1LL) {
            return false;
        }
        return this->endtype == 0 && this->localnt - (this->t + this->trig) >= this->dur;
    }

    void clock(std::int64_t nt) {
        std::int64_t bot{};
        std::int64_t top{};
        this->localnt = nt;
        if (this->endtype == 4 && this->t == -1LL) {
            if (this->tcycle == -1LL) {
                this->tcycle = wallClock();
            } else if (wallClock() - this->tcycle >= this->trigcycle) {
                this->doit();
            }
        }
        if (this->trigfa != nullptr && !this->trigfa->finishedp()) {
            return;
        }
        if (this->t == -1LL) {
            this->cx = this->sx;
            this->cy = this->sy;
            this->cz = this->sz;
            return;
        }
        std::int64_t dt = nt - this->t;
        if (dt <= this->trig) {
            this->cx = this->sx;
            this->cy = this->sy;
            this->cz = this->sz;
            return;
        }
        if ((dt -= this->trig) >= this->dur) {
            this->cx = this->ex;
            this->cy = this->ey;
            this->cz = this->ez;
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
                    std::clog << "singleround return\n";
                    this->roundtrip();
                    this->onwaybackp = true;
                    this->trig = 0LL;
                    return;
                }
                default: {
                    return;
                }
            }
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
            case 5: {
                top = dt * dt * dt;
                bot = this->dur * this->dur * this->dur;
                break;
            }
            default: {
                top = dt;
                bot = this->dur;
            }
        }
        if (tostartp) {
            this->cx = (int)(top * (std::int64_t)(this->sx - this->ex) / bot + (std::int64_t)this->ex);
            if (this->dims > 1) {
                this->cy = (int)(top * (std::int64_t)(this->sy - this->ey) / bot + (std::int64_t)this->ey);
            }
            if (this->dims > 2) {
                this->cz = (int)(top * (std::int64_t)(this->sz - this->ez) / bot + (std::int64_t)this->ez);
                return;
            }
        } else {
            this->cx = (int)(top * (std::int64_t)(this->ex - this->sx) / bot + (std::int64_t)this->sx);
            if (this->dims > 1) {
                this->cy = (int)(top * (std::int64_t)(this->ey - this->sy) / bot + (std::int64_t)this->sy);
            }
            if (this->dims > 2) {
                this->cz = (int)(top * (std::int64_t)(this->ez - this->sz) / bot + (std::int64_t)this->sz);
            }
        }
    }

    void efloat(float ia, float ib, int idur, int itrig) {
        this->setposition(0, 10000);
        this->doit(idur, itrig);
        this->efloata = ia;
        this->efloatb = ib;
    }

    float fval() {
        this->clock(wallClock());
        float v = this->onwaybackp ? (float)(this->cx - this->sx) * (this->efloata - this->efloatb) / (float)(this->ex - this->sx) + this->efloatb : (float)(this->cx - this->sx) * (this->efloatb - this->efloata) / (float)(this->ex - this->sx) + this->efloata;
        return v;
    }
};

class IdlePanel : public Artwork {
protected:
    bool engine = false;
    bool macp = false, dragp = false;
    std::int64_t sleep = 10;
    bool pausep = false, disableidlep = false;
    int mx = 0, my = 0;
    bool mbutton = false;

    bool pausedp() const { return pausep; }
    void prpause() {}
    void pause() { disableidlep = true; prpause(); }
    void unpause() { disableidlep = false; prpause(); }
    bool runningp() const { return engine && !pausep; }
    void start() { engine = true; }
    void stop() { engine = false; }
    void suspend() { pause(); }
    void resume() { unpause(); }
    void hide() { suspend(); }
    void show() { resume(); }
    void handleEvent(Event e, std::int64_t) override {
        switch (e.id) {
            case 501:
            case 506:
            case 502:
            case 503:
                dragp = e.id == 506;
                mbutton = e.id == 501 || e.id == 506;
                mx = e.x;
                my = e.y;
                break;
        }
    }
};

class imdapanel : public IdlePanel {
    Rectangle bounds() const { return {0, 0, 640, 320}; }
    double nextUpdate = 0;
    bool initialized = false;
    bool debugp = false;
    std::unique_ptr<Ctm> ai;
    int pn[7]{3, 4, 4, 4, 3, 3, 4};
    float px[7][5]{};
    float py[7][5]{};
    Image gim{nullptr, SDL_FreeSurface};
    std::string strText = "INTERMEDIADESIGNASSOCIATION";
    tpack tp[30][7];
    const std::vector<std::vector<float>> ps{{0.0f, 0.0f, 500.0f, 0.0f, 0.0f, 500.0f},
        {0.0f, 500.0f, 250.0f, 250.0f, 250.0f, 750.0f, 0.0f, 1000.0f},
        {0.0f, 1000.0f, 500.0f, 500.0f, 750.0f, 750.0f, 500.0f, 1000.0f},
        {500.0f, 500.0f, 750.0f, 750.0f, 1000.0f, 500.0f, 750.0f, 250.0f},
        {1000.0f, 0.0f, 1000.0f, 500.0f, 750.0f, 250.0f},
        {500.0f, 1000.0f, 1000.0f, 500.0f, 1000.0f, 1000.0f},
        {250.0f, 250.0f, 250.0f, 750.0f, 1000.0f, 0.0f, 500.0f, 0.0f}};
    float scinit = 1.0f;
    Image jmim{nullptr, SDL_FreeSurface};
    int jmimw = 52;
    int jmimh = 10;
    Image im{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg;
    int showind{};
    int gimx{};
    int gimy{};
    int shsel{};
    Color bgcol = Color::black;
    Color fgcol = Color::white;
    int cycle{};
    int scrollx{};
    int scrolly{};
    int maxbuf{};
    int maxbufactive{};
    std::vector<std::array<fatom, 7>> fpos;
    std::vector<std::array<fatom, 7>> frot;
    std::vector<fatom> ffgcol;
    std::vector<char> fchar;
    Random ran{static_cast<std::uint64_t>(wallClock())};
    int sn{};
    int cbw{};
    int cbh{};
    int cbx{};
    int cby{};
    int lastmx = -1;
    int lastmy{};
    bool lastmbutton = false;
    Color ltgray = Color(247, 247, 247);

    void vp(const float* s) {
        int i = 0;
        while (i < 5) {
            std::clog << s[i] << '\n';
            ++i;
        }
    }

    void initialize() {
        int j;
        this->strText = this->str("text");
        this->strText = "XINTERXMEDIAXDESIGNXASSOCIATION";
        std::clog << "Copyright (C)1998 MAEDASTUDIO LLP. All Rights Reserved." << '\n';
        this->animateinit();
        this->ai.reset(new Ctm());
        int i = 0;
        while (i < 30) {
            j = 0;
            while (j < 7) {
                this->tp[i][j] = tpack();
                this->tp[i][j].tx = this->ps[j][0];
                this->tp[i][j].ty = this->ps[j][1];
                this->tp[i][j].rot = 0.0f;
                this->tp[i][j].sc = this->scinit;
                ++j;
            }
            ++i;
        }
        j = 0;
        while (j < 7) {
            i = 0;
            while (i < this->pn[j]) {
                this->px[j][i] = this->ps[j][i * 2] - this->ps[j][0];
                this->py[j][i] = this->ps[j][i * 2 + 1] - this->ps[j][1];
                ++i;
            }
            ++j;
        }
        int n = 1;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 350.0f;
        this->tp[n][0].ty = 648.0f;
        this->tp[n][0].rot = 855.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 351.0f;
        this->tp[n][1].ty = -60.0f;
        this->tp[n][1].rot = 405.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 705.0f;
        this->tp[n][2].ty = -61.0f;
        this->tp[n][2].rot = 225.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 705.0f;
        this->tp[n][3].ty = 646.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 352.0f;
        this->tp[n][4].ty = -60.0f;
        this->tp[n][4].rot = 225.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = -4.0f;
        this->tp[n][5].ty = 294.0f;
        this->tp[n][5].rot = 405.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 705.0f;
        this->tp[n][6].ty = -61.0f;
        this->tp[n][6].rot = 315.0f;
        n = 3;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 354.0f;
        this->tp[n][0].ty = 644.0f;
        this->tp[n][0].rot = 135.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 0.0f;
        this->tp[n][1].ty = 290.0f;
        this->tp[n][1].rot = 315.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 0.0f;
        this->tp[n][2].ty = 998.0f;
        this->tp[n][2].rot = 495.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 707.0f;
        this->tp[n][3].ty = 644.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 500.0f;
        this->tp[n][4].ty = -417.0f;
        this->tp[n][4].rot = 585.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 854.0f;
        this->tp[n][5].ty = -771.0f;
        this->tp[n][5].rot = 180.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 0.0f;
        this->tp[n][6].ty = -64.0f;
        this->tp[n][6].rot = 315.0f;
        n = 4;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 360.0f;
        this->tp[n][0].ty = 1000.0f;
        this->tp[n][0].rot = 225.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 359.0f;
        this->tp[n][1].ty = 292.0f;
        this->tp[n][1].rot = 225.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 714.0f;
        this->tp[n][2].ty = -61.0f;
        this->tp[n][2].rot = 225.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 6.0f;
        this->tp[n][3].ty = 292.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 1068.0f;
        this->tp[n][4].ty = -768.0f;
        this->tp[n][4].rot = 405.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 715.0f;
        this->tp[n][5].ty = 646.0f;
        this->tp[n][5].rot = 405.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 714.0f;
        this->tp[n][6].ty = -61.0f;
        this->tp[n][6].rot = 315.0f;
        n = 15;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 6.0f;
        this->tp[n][0].ty = 650.0f;
        this->tp[n][0].rot = 315.0f;
        this->tp[n][1].ref = true;
        this->tp[n][1].tx = 360.0f;
        this->tp[n][1].ty = 296.0f;
        this->tp[n][1].rot = 765.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 1068.0f;
        this->tp[n][2].ty = 649.0f;
        this->tp[n][2].rot = 1125.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 360.0f;
        this->tp[n][3].ty = 650.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 360.0f;
        this->tp[n][4].ty = -58.0f;
        this->tp[n][4].rot = 45.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 714.0f;
        this->tp[n][5].ty = 1002.0f;
        this->tp[n][5].rot = 315.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 360.0f;
        this->tp[n][6].ty = -412.0f;
        this->tp[n][6].rot = 45.0f;
        n = 18;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 0.0f;
        this->tp[n][0].ty = 650.0f;
        this->tp[n][0].rot = 315.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 1061.0f;
        this->tp[n][1].ty = -58.0f;
        this->tp[n][1].rot = 135.0f;
        this->tp[n][2].ref = false;
        this->tp[n][2].tx = 0.0f;
        this->tp[n][2].ty = -412.0f;
        this->tp[n][2].rot = 45.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 708.0f;
        this->tp[n][3].ty = 650.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 0.0f;
        this->tp[n][4].ty = 650.0f;
        this->tp[n][4].rot = 315.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 354.0f;
        this->tp[n][5].ty = 296.0f;
        this->tp[n][5].rot = 45.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 354.0f;
        this->tp[n][6].ty = -58.0f;
        this->tp[n][6].rot = 135.0f;
        n = 20;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 604.0f;
        this->tp[n][0].ty = 504.0f;
        this->tp[n][0].rot = 0.0f;
        this->tp[n][1].ref = true;
        this->tp[n][1].tx = 604.0f;
        this->tp[n][1].ty = -58.0f;
        this->tp[n][1].rot = 405.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 604.0f;
        this->tp[n][2].ty = -412.0f;
        this->tp[n][2].rot = 675.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 604.0f;
        this->tp[n][3].ty = -412.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 250.0f;
        this->tp[n][4].ty = -766.0f;
        this->tp[n][4].rot = 315.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 604.0f;
        this->tp[n][5].ty = -1119.0f;
        this->tp[n][5].rot = 135.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 250.0f;
        this->tp[n][6].ty = 650.0f;
        this->tp[n][6].rot = 315.0f;
        n = 13;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 360.0f;
        this->tp[n][0].ty = 290.0f;
        this->tp[n][0].rot = 135.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 756.0f;
        this->tp[n][1].ty = 186.0f;
        this->tp[n][1].rot = 0.0f;
        this->tp[n][2].ref = false;
        this->tp[n][2].tx = 360.0f;
        this->tp[n][2].ty = 290.0f;
        this->tp[n][2].rot = 135.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 1006.0f;
        this->tp[n][3].ty = 642.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 1006.0f;
        this->tp[n][4].ty = 642.0f;
        this->tp[n][4].rot = 225.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 1006.0f;
        this->tp[n][5].ty = 642.0f;
        this->tp[n][5].rot = 315.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 506.0f;
        this->tp[n][6].ty = -64.0f;
        this->tp[n][6].rot = 90.0f;
        n = 14;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 354.0f;
        this->tp[n][0].ty = 654.0f;
        this->tp[n][0].rot = 135.0f;
        this->tp[n][1].ref = true;
        this->tp[n][1].tx = 0.0f;
        this->tp[n][1].ty = 300.0f;
        this->tp[n][1].rot = 180.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 250.0f;
        this->tp[n][2].ty = 550.0f;
        this->tp[n][2].rot = 540.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 750.0f;
        this->tp[n][3].ty = 1050.0f;
        this->tp[n][3].rot = 0.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 0.0f;
        this->tp[n][4].ty = 1008.0f;
        this->tp[n][4].rot = 225.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 250.0f;
        this->tp[n][5].ty = 50.0f;
        this->tp[n][5].rot = 90.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 896.0f;
        this->tp[n][6].ty = 696.0f;
        this->tp[n][6].rot = 315.0f;
        n = 12;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 370.0f;
        this->tp[n][0].ty = 641.0f;
        this->tp[n][0].rot = 135.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 370.0f;
        this->tp[n][1].ty = 287.0f;
        this->tp[n][1].rot = 135.0f;
        this->tp[n][2].ref = false;
        this->tp[n][2].tx = 370.0f;
        this->tp[n][2].ty = 640.0f;
        this->tp[n][2].rot = 45.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 16.0f;
        this->tp[n][3].ty = -1128.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 370.0f;
        this->tp[n][4].ty = -774.0f;
        this->tp[n][4].rot = 45.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 724.0f;
        this->tp[n][5].ty = 994.0f;
        this->tp[n][5].rot = 225.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 16.0f;
        this->tp[n][6].ty = -67.0f;
        this->tp[n][6].rot = 315.0f;
        n = 5;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 708.0f;
        this->tp[n][0].ty = 500.0f;
        this->tp[n][0].rot = 0.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 707.0f;
        this->tp[n][1].ty = -60.0f;
        this->tp[n][1].rot = 45.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 354.0f;
        this->tp[n][2].ty = 647.0f;
        this->tp[n][2].rot = 405.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 354.0f;
        this->tp[n][3].ty = 646.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 0.0f;
        this->tp[n][4].ty = 1000.0f;
        this->tp[n][4].rot = 225.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 0.0f;
        this->tp[n][5].ty = 1000.0f;
        this->tp[n][5].rot = 315.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 354.0f;
        this->tp[n][6].ty = -414.0f;
        this->tp[n][6].rot = 45.0f;
        n = 7;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 453.0f;
        this->tp[n][0].ty = 1395.0f;
        this->tp[n][0].rot = 45.0f;
        this->tp[n][1].ref = false;
        this->tp[n][1].tx = 1057.0f;
        this->tp[n][1].ty = 1499.0f;
        this->tp[n][1].rot = 180.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 350.0f;
        this->tp[n][2].ty = 1000.0f;
        this->tp[n][2].rot = 405.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 703.0f;
        this->tp[n][3].ty = 293.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 1057.0f;
        this->tp[n][4].ty = 1001.0f;
        this->tp[n][4].rot = 135.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 1057.0f;
        this->tp[n][5].ty = 1001.0f;
        this->tp[n][5].rot = 225.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 350.0f;
        this->tp[n][6].ty = -61.0f;
        this->tp[n][6].rot = 45.0f;
        n = 9;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 360.0f;
        this->tp[n][0].ty = -420.0f;
        this->tp[n][0].rot = 225.0f;
        this->tp[n][1].ref = true;
        this->tp[n][1].tx = 360.0f;
        this->tp[n][1].ty = -420.0f;
        this->tp[n][1].rot = 225.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 360.0f;
        this->tp[n][2].ty = -67.0f;
        this->tp[n][2].rot = 945.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 360.0f;
        this->tp[n][3].ty = -1320.0f;
        this->tp[n][3].rot = 45.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 6.0f;
        this->tp[n][4].ty = -774.0f;
        this->tp[n][4].rot = 315.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 714.0f;
        this->tp[n][5].ty = -420.0f;
        this->tp[n][5].rot = 495.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 360.0f;
        this->tp[n][6].ty = 640.0f;
        this->tp[n][6].rot = 45.0f;
        n = 19;
        this->tp[n][0].ref = false;
        this->tp[n][0].tx = 292.0f;
        this->tp[n][0].ty = 251.0f;
        this->tp[n][0].rot = 315.0f;
        this->tp[n][1].ref = true;
        this->tp[n][1].tx = 0.0f;
        this->tp[n][1].ty = 750.0f;
        this->tp[n][1].rot = 180.0f;
        this->tp[n][2].ref = true;
        this->tp[n][2].tx = 1000.0f;
        this->tp[n][2].ty = 250.0f;
        this->tp[n][2].rot = 270.0f;
        this->tp[n][3].ref = false;
        this->tp[n][3].tx = 793.0f;
        this->tp[n][3].ty = -248.0f;
        this->tp[n][3].rot = 0.0f;
        this->tp[n][4].ref = false;
        this->tp[n][4].tx = 750.0f;
        this->tp[n][4].ty = 1000.0f;
        this->tp[n][4].rot = 90.0f;
        this->tp[n][5].ref = false;
        this->tp[n][5].tx = 646.0f;
        this->tp[n][5].ty = 604.0f;
        this->tp[n][5].rot = 315.0f;
        this->tp[n][6].ref = false;
        this->tp[n][6].tx = 293.0f;
        this->tp[n][6].ty = -248.0f;
        this->tp[n][6].rot = 0.0f;
        i = 0;
        while (i < 30) {
            j = 0;
            while (j < 7) {
                this->tp[i][j].calcrefv();
                ++j;
            }
            ++i;
        }
    }

    void sp(std::string s) {
        std::clog << s << '\n';
    }

    bool keyDown(Event ev, int key) {
        int i;
        int dx = 0;
        int dy = 0;
        int d = 1;
        float r = 0.0f;
        float dr = 45.0f;
        switch (key) {
            case 112: {
                std::clog << "    n = " << this->showind << ";" << '\n';
                i = 0;
                while (i < 7) {
                    std::clog << "    tp[n][" << i << "].ref=" << this->tp[this->showind][i].ref << "; tp[n][" << i << "].tx=" << this->tp[this->showind][i].tx << "; tp[n][" << i << "].ty=" << this->tp[this->showind][i].ty << "; tp[n][" << i << "].rot=" << this->tp[this->showind][i].rot << ";" << '\n';
                    ++i;
                }
                break;
            }
            case 49:
            case 50:
            case 51:
            case 52:
            case 53:
            case 54:
            case 55: {
                this->shsel = key - 49;
                break;
            }
            case 1006: {
                dx = -d;
                break;
            }
            case 1007: {
                dx = d;
                break;
            }
            case 1004: {
                dy = -d;
                break;
            }
            case 1005: {
                dy = d;
                break;
            }
            case 115: {
                this->tp[this->showind][this->shsel].ref = !this->tp[this->showind][this->shsel].ref;
                break;
            }
            case 114: {
                r = dr;
            }
        }
        this->sp(std::to_string(this->showind) + "+" + std::to_string(this->shsel));
        this->tp[this->showind][this->shsel].tx += (float)dx;
        this->tp[this->showind][this->shsel].ty += (float)dy;
        this->tp[this->showind][this->shsel].rot += r;
        if (key >= 65 && key <= 90) {
            if (!this->debugp) {
                i = 0;
                while (i < this->maxbufactive) {
                    this->transit2(i, this->strText.at((this->cycle + i) % this->maxbufactive));
                    ++i;
                }
            } else {
                this->transit2(0, (char)key);
            }
            this->scrolly = 0;
            this->scrollx = 0;
            ++this->cycle;
        }
        return true;
    }

    bool mouseDown(Event ev, int x, int y) {
        return true;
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

    void drawtang(Graphics& g, const tpack* p, int orgx, int orgy, float mysc, Color fgcol, bool fillp) {
        int j = 0;
        while (j < 7) {
            this->ai->push();
            this->ai->translate(orgx, orgy);
            this->ai->scale(mysc, mysc);
            this->ai->scale(p[j].sc, p[j].sc);
            this->ai->translate(p[j].tx, p[j].ty);
            this->ai->rotate(p[j].rot);
            this->ai->scale(p[j].refv / 100.0f, 1.0f);
            this->ai->moveto(this->px[j][0], this->py[j][0]);
            int i = 1;
            while (i < this->pn[j]) {
                this->ai->lineto(this->px[j][i], this->py[j][i]);
                ++i;
            }
            this->ai->lineto(this->px[j][0], this->py[j][0]);
            if (fillp) {
                g.setColor(fgcol);
                this->ai->fill(g);
            } else {
                g.setColor(fgcol);
                this->ai->stroke(g);
            }
            if (this->debugp) {
                this->ai->moveto(this->px[j][0], this->py[j][0]);
                this->ai->lineto(this->px[j][0] + 16.0f, this->py[j][0] + 16.0f);
                if (j == this->shsel) {
                    g.setColor(Color::blue);
                }
                this->ai->stroke(g);
                g.drawString(std::to_string(j + 1), this->ai->x(this->px[j][0], this->py[j][0]), this->ai->y(this->px[j][0], this->py[j][0]));
            }
            this->ai->pop();
            ++j;
        }
    }

    std::string str(std::string s) {
        std::string ms = s == "text" ? "XINTERXMEDIAXDESIGNXASSOCIATION" : "";
        if (ms.empty()) {
            std::clog << "Error: couldn't get string '" << s << "'" << '\n';
            return ":)";
        }
        return ms;
    }

    void animate() {
        std::int64_t t = wallClock();
        int i = 0;
        while (i < this->maxbufactive) {
            int j = 0;
            while (j < 7) {
                this->fpos[i][j].clock(t);
                this->frot[i][j].clock(t);
                this->ffgcol[i].clock(t);
                ++j;
            }
            ++i;
        }
    }

    void animateinit() {
        this->maxbufactive = this->maxbuf = this->strText.size();
        this->fpos.resize(this->maxbuf);
        this->frot.resize(this->maxbuf);
        this->ffgcol.resize(this->maxbuf);
        this->fchar.resize(this->maxbuf);
        int i = 0;
        while (i < this->maxbuf) {
            this->ffgcol[i] = fatom(0, 0, 0, 0, 0, 0);
            this->ffgcol[i].doit(1000LL, 500LL);
            int j = 0;
            while (j < 7) {
                this->fpos[i][j] = fatom(0, 0, 0, 0, 0, 0);
                this->frot[i][j] = fatom(0, 0);
                this->fpos[i][j].doit(1000LL, 500LL);
                this->frot[i][j].doit(1000LL, 500LL);
                ++j;
            }
            ++i;
        }
    }

    void dostep() {
        int i = 0;
        while (i < this->maxbufactive) {
            this->transit2(i, this->strText.at((this->cycle + i) % this->maxbufactive));
            ++i;
        }
        ++this->cycle;
    }

    void transit2(int n, char c) {
        int ind = c - 65 + 1;
        this->fchar[n] = c;
        this->showind = ind;
        int j = 0;
        while (j < 7) {
            if (n == this->maxbufactive - 1) {
                this->fpos[n][j].setposition(this->fpos[n][j].cx - (int)((float)(18 * this->maxbufactive) / 0.01f), this->fpos[n][j].cy, this->fpos[n][j].cz, (int)this->tp[ind][j].tx, (int)this->tp[ind][j].ty, (int)this->tp[ind][j].refv);
            } else {
                this->fpos[n][j].setposition(this->fpos[n][j].cx + 1800, this->fpos[n][j].cy, this->fpos[n][j].cz, (int)this->tp[ind][j].tx, (int)this->tp[ind][j].ty, (int)this->tp[ind][j].refv);
            }
            this->frot[n][j].setposition(this->frot[n][j].cx, this->frot[n][j].cy, (int)this->tp[ind][j].rot, (int)(this->ran.nextFloat() * 35.0f + 3.0f));
            this->fpos[n][j].doit(1500 + j * 50, 0LL);
            this->frot[n][j].doit(1500 + j * 50, 0LL);
            ++j;
        }
        if (c == 'X') {
            this->ffgcol[n].setposition(128, 128, 128, 255, 0, 0);
        } else {
            this->ffgcol[n].setposition(0, 0, 0, 0, 0, 0);
        }
        this->ffgcol[n].doit(1500 + j * 50, 0LL);
    }

    void redraw2(Graphics& gv) {
    }

    void redraw(Graphics& gv) {
        Graphics& g = *this->offg;
        Rectangle r = this->bounds();
        g.setColor(Color::white);
        g.fillRect(0, 0, this->cbw, this->cbh);
        if (this->mbutton) {
            if (!this->lastmbutton) {
                this->lastmx = this->mx;
                this->lastmy = this->my;
            }
            this->scrollx += this->mx - this->lastmx;
            this->scrolly += this->my - this->lastmy;
        }
        this->lastmbutton = this->mbutton;
        this->lastmx = this->mx;
        this->lastmy = this->my;
        g.setColor(Color::black);
        if (!this->debugp) {
            int x;
            int j;
            Color fgcol;
            this->animate();
            int myxstep = 18;
            bool fillp = false;
            int startx = (this->cbw - int(this->strText.size()) * myxstep) / 2 + 4;
            bool hitdrawp = false;
            int hiti = -1;
            int hitn = (this->mx - startx) / myxstep;
            if (hitn >= 0 && hitn < this->maxbufactive) {
                if (this->mbutton) {
                    r.x = startx + myxstep * hitn;
                    r.width = myxstep;
                    g.setColor(this->ltgray);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
                hitdrawp = true;
                hiti = hitn;
            }
            int i = 0;
            while (i < this->maxbufactive) {
                fgcol = Color(this->ffgcol[i].cx, this->ffgcol[i].cy, this->ffgcol[i].cz);
                j = 0;
                while (j < 7) {
                    this->tp[0][j].tx = this->fpos[i][j].cx;
                    this->tp[0][j].ty = this->fpos[i][j].cy;
                    this->tp[0][j].refv = this->fpos[i][j].cz;
                    this->tp[0][j].rot = this->frot[i][j].cx;
                    ++j;
                }
                x = startx + myxstep * i;
                fillp = this->mbutton;
                if (this->fchar[i] == 'X') {
                    fillp = true;
                }
                if (i == hiti) {
                    this->drawtang(g, this->tp[0], x, this->cby, 0.01f, Color::gray, false);
                } else {
                    this->drawtang(g, this->tp[0], x, this->cby, 0.01f, fgcol, fillp);
                }
                ++i;
            }
            if (hitdrawp && this->mbutton) {
                i = hiti;
                fgcol = Color(this->ffgcol[i].cx, this->ffgcol[i].cy, this->ffgcol[i].cz);
                j = 0;
                while (j < 7) {
                    this->tp[0][j].tx = this->fpos[i][j].cx;
                    this->tp[0][j].ty = this->fpos[i][j].cy;
                    this->tp[0][j].refv = this->fpos[i][j].cz;
                    this->tp[0][j].rot = this->frot[i][j].cx;
                    ++j;
                }
                r.x = x = startx + myxstep * i;
                r.width = myxstep;
                float zoomsc = (float)std::abs(this->my - this->cby) / 100.0f;
                this->drawtang(g, this->tp[0], x, this->cby - (int)(zoomsc * 100.0f), 0.01f + 0.2f * zoomsc, fgcol, this->fchar[i] != 'X');
            }
            if (this->ffgcol[this->maxbufactive - 1].finishedp()) {
                this->dostep();
            }
        } else {
            this->drawtang(g, this->tp[this->showind], this->scrollx + this->cbw / 4, this->scrolly + this->cbh / 4, 1.0f, Color::black, false);
        }
        g.setColor(Color::gray);
        g.drawRect(0, 0, this->cbw - 1, this->cbh - 1);
        g.drawImage(this->jmim, this->cbw - 56, this->cbh - 17, this);
        this->offg->finish();
        gv.drawImage(this->im, 0, 0, this);
    }

    void paint(Graphics& g) {
        Rectangle r = this->bounds();
        if (r.width > 1 && !this->im) {
            this->im = createImage(r.width, r.height);
            this->offg.reset(new Graphics(Graphics::forImage(this->im, g.typeface())));
            this->cbw = r.width;
            this->cbh = r.height;
            this->cby = this->cbh / 2;
            this->cbx = this->cbw / 2;
            const std::uint8_t jmarr[]{
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0,
                0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0,
                0, 0, 1, 0, 1, 0, 0, 0, 0, 1, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 1, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 0, 1, 0, 0, 0, 0, 0,
                0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 1, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1, 1, 0, 0, 0, 1, 0, 1, 0, 0,
                0, 0, 1, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0,
                0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 1, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0,
                0, 0, 1, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1,
                0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 1, 1,
                0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 0, 0, 1, 1, 1, 0, 0,
                0, 0, 1, 0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            };
            this->jmim = createImage(this->jmimw, this->jmimh);
            Graphics go = Graphics::forImage(this->jmim);
            int k = 0;
            int j = 0;
            while (j < this->jmimh) {
                int i = 0;
                while (i < this->jmimw) {
                    if (jmarr[k] == 0) {
                        go.setColor(Color::white);
                    } else {
                        go.setColor(Color::black);
                    }
                    go.fillRect(i, j, 1, 1);
                    ++i;
                    ++k;
                }
                ++j;
            }
            go.finish();
            this->start();
        }
        g.setColor(Color::black);
        g.fillRect(0, 0, r.width, r.height);
    }

public:
    void init(const std::string&) override {}
    void setDeterministic(bool enabled) override {
        fixedClock = enabled;
        if (enabled) ran = Random(42);
    }
    bool run(Graphics& graphics, std::int64_t now, double monotonic) override {
        sampleTime = now;
        if (!initialized) {
            initialize();
            paint(graphics);
            initialized = true;
        }
        if (!engine || disableidlep || monotonic < nextUpdate) return false;
        redraw(graphics);
        nextUpdate = monotonic + sleep;
        return true;
    }
    void handleEvent(Event event, std::int64_t now) override {
        sampleTime = now;
        IdlePanel::handleEvent(event, now);
        if (!initialized) return;
        if (event.id == 401) keyDown(event, event.key);
        if (event.id == 501) mouseDown(event, event.x, event.y);
    }
    int inspect(int field) const override {
        switch (field) {
            case 0: return cycle;
            case 1: return maxbufactive;
            case 2: return showind;
            case 3: return mbutton;
            case 4: return scrollx;
            case 5: return scrolly;
            default: return -1;
        }
    }
};

class imda : public Artwork {
    imdapanel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return panel.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { panel.handleEvent(event, now); }
    void setDeterministic(bool enabled) override { panel.setDeterministic(enabled); }
    int inspect(int field) const override { return panel.inspect(field); }
};
}

AppletPage page() { return {"Graphic for IMDA", 640, 320, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new imda); }
