// The public entry point selects ssymmetrypanel from the original multi-work JAR.
#include "host.hpp"
#include <algorithm>
#include <array>
#include <cmath>
#include <iostream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;
struct Point {
    int x, y;
    Point(int x=0, int y=0) : x(x), y(y) {}
};
struct GsOT;

struct clockable {
    static const int bt = 1;
    static const int bf = 0;
    static const int stLIN = 0;
    static const int stF = 1;
    static const int stF2 = 2;
    static const int stS = 3;
    static const int stS2 = 4;
    static const int cTrue = 0;
    static const int cFalse = 1;
    static const int cMask = 2;
    static const int cEq = 3;
    static const int cLt = 4;
    static const int cGt = 5;
    static const int cEqp = 6;
    static const int cLtp = 7;
    static const int cGtp = 8;
    static const int cUnknown = 9;
    static const int stDecay = -1;
    static const int stLo = 0;
    static const int stRise = 1;
    static const int stHi = 2;
    static const int LO = 0;
    static const int HI = 4096;
    static const int ONE = 4096;
    bool autoclockedp = false;
    int evalue = 0;
    int value = 0;
    const int* xlate = nullptr;
    int nxlate = 0;

    void sp(std::string s) {
        std::clog << s << '\n';
    }

    void setautoclock(bool v) {
        this->autoclockedp = v;
    }

    void clockxlate() {
        this->evalue = this->xlate != nullptr ? this->xlate[this->value * this->nxlate / 4096] : this->value;
    }

    void setxlate(const int* x, int n) {
        this->xlate = x;
        this->nxlate = n;
    }

    virtual void clock(int t, GsOT* ot) {
    }

    float getf() {
        return (float)this->evalue / 4096.0f;
    }

    float getfpn() {
        return (float)(this->evalue - 2048) / 2048.0f;
    }

    void clkcheck(clockable& c, int t, GsOT* ot) {
        if (!c.autoclockedp) {
            c.clock(t, ot);
        }
    }
};

struct extd : clockable {
    static int mx;
    static int my;
    static int mb;
    static const int eMX = 0;
    static const int eMY = 1;
    static const int eMB = 2;
    int op;
    int ty;
    clockable cl;
    int postmul = 1;

    extd(int _ty) {
        this->ty = _ty;
    }

    extd(int _ty, int pm) {
        this->ty = _ty;
        this->postmul = pm;
    }

    void clock(int t, GsOT* ot) override {
        switch (this->ty) {
            case 0: {
                this->evalue = mx;
                break;
            }
            case 1: {
                this->evalue = my;
                break;
            }
            case 2: {
                this->evalue = mb;
                break;
            }
        }
        this->evalue = this->evalue * this->postmul / 4096;
    }
};

struct ctm2 {
    float gctm[9]{};
    int cp = 0;
    const int N = 16;
    float ctms[16][9]{};
    float scr1[9]{};
    float scr2[9]{};

    void init() {
        this->cp = 0;
        this->identityctm(this->gctm);
        this->CopyMat3x3(this->gctm, this->ctms[0]);
    }

    ctm2() {
        this->init();
    }

    void push() {
        if (this->cp >= 16) {
            return;
        }
        this->CopyMat3x3(this->gctm, this->ctms[this->cp]);
        ++this->cp;
        this->CopyMat3x3(this->gctm, this->ctms[this->cp]);
    }

    void pop() {
        --this->cp;
        if (this->cp < 0) {
            return;
        }
        this->CopyMat3x3(this->ctms[this->cp], this->gctm);
    }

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

    void MakeRotationMatrix(float* a, float theta) {
        float ct = (float)std::cos(theta);
        float st = (float)std::sin(theta);
        a[0] = ct;
        a[1] = st;
        a[2] = 0.0f;
        a[3] = -st;
        a[4] = ct;
        a[5] = 0.0f;
        a[6] = 0.0f;
        a[7] = 0.0f;
        a[8] = 1.0f;
    }

    std::array<float, 9> getctm() {
        std::array<float, 9> m{};
        this->CopyMat3x3(this->gctm, m.data());
        return m;
    }

    float* getctm(float* m) {
        this->CopyMat3x3(this->gctm, m);
        return m;
    }

    int r2d(double r) {
        return (int)(r * 180.0 / pi + 0.5);
    }

    double d2r(float d) {
        return (double)d * pi / 180.0;
    }

    void rotate(float rdeg) {
        this->MakeRotationMatrix(this->scr1, (float)((double)rdeg * pi / 180.0 * (double)rdeg));
        this->MultMat3x3(this->gctm, this->scr1, this->scr2);
        this->CopyMat3x3(this->scr2, this->gctm);
    }

    void rotaterad(float rdeg) {
        this->MakeRotationMatrix(this->scr1, rdeg);
        this->MultMat3x3(this->gctm, this->scr1, this->scr2);
        this->CopyMat3x3(this->scr2, this->gctm);
    }

    void translate(float dx, float dy) {
        this->MakeTranslationMatrix(this->scr1, dx, dy);
        this->MultMat3x3(this->gctm, this->scr1, this->scr2);
        this->CopyMat3x3(this->scr2, this->gctm);
    }

    void identity() {
        this->identityctm(this->gctm);
    }

    void scale(float sx, float sy) {
        this->MakeScaleMatrix(this->scr1, sx, sy);
        this->MultMat3x3(this->gctm, this->scr1, this->scr2);
        this->CopyMat3x3(this->scr2, this->gctm);
    }

    int x(float x, float y) {
        return (int)(x * this->gctm[0] + y * this->gctm[3] + this->gctm[6] + 0.5f);
    }

    float xf(float x, float y) {
        return (int)(x * this->gctm[0] + y * this->gctm[3] + this->gctm[6]);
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

    int yf(float x, float y) {
        return (int)(x * this->gctm[1] + y * this->gctm[4] + this->gctm[7]);
    }
};

struct lbuf : clockable {
    std::shared_ptr<std::vector<int>> xs;
    std::shared_ptr<std::vector<int>> ys;
    int n = 0;
    std::vector<int> bx;
    std::vector<int> by;
    bool mirrorp = false;
    bool revp = false;
    std::unique_ptr<std::array<float, 9>> gctm;
    int ox = 0;
    int oy = 0;
    std::string name = "def";
    static int id;
    bool relativep = false;
    int xcess = 256;

    void buildbxy() {
        this->bx.assign(this->n, 0);
        this->by.assign(this->n, 0);
        this->gctm.reset();
    }

    void setname(std::string s) {
        this->name = s;
    }

    void buildname() {
        this->name = this->name + std::to_string(id);
        ++id;
    }

    lbuf() {
        this->n = 0;
    }

    void mkrelative() {
        int sx = (*this->xs)[0];
        int sy = (*this->ys)[0];
        int i = this->n - 1;
        while (i > 0) {
            int x = (*this->xs)[i];
            int y = (*this->ys)[i];
            (*this->xs)[i] = (*this->xs)[i - 1] - x;
            (*this->ys)[i] = (*this->ys)[i - 1] - y;
            --i;
        }
        --this->n;
        i = 0;
        while (i < this->n - 1) {
            (*this->xs)[i] = (*this->xs)[i + 1];
            (*this->ys)[i] = (*this->ys)[i + 1];
            ++i;
        }
        this->relativep = true;
    }

    void drawrelative(Graphics& g, int x, int y) {
        int i = 0;
        while (i < this->n) {
            int nx = x - (*this->xs)[i];
            int ny = y - (*this->ys)[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            ++i;
        }
    }

    void drawrelativefade(Graphics& g, int x, int y) {
        int i = 0;
        while (i < this->n) {
            int nx = x - (*this->xs)[i];
            int ny = y - (*this->ys)[i];
            int gr = 255 - (int)((float)i * 255.0f / (float)(this->n - 1) + 0.5f);
            g.setColor(Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            g.fillRect(nx - 4, ny - 4, 8, 8);
            x = nx;
            y = ny;
            ++i;
        }
    }

    void drawfade(Graphics& g) {
        int x = (*this->xs)[0];
        int y = (*this->ys)[0];
        int i = 1;
        while (i < this->n) {
            int nx = (*this->xs)[i];
            int ny = (*this->ys)[i];
            int gr = 255 - (int)((float)i * 255.0f / (float)(this->n - 1) + 0.5f);
            g.setColor(Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            ++i;
        }
    }

    void shrink(int fac) {
        int i = 0;
        while (i < this->n) {
            int n = i;
            (*this->xs)[n] = (*this->xs)[n] / fac;
            int n2 = i++;
            (*this->ys)[n2] = (*this->ys)[n2] / fac;
        }
    }

    void drawrelativerev(Graphics& g, int x, int y) {
        int i = this->n - 1;
        while (i >= 0) {
            int nx = x + (*this->xs)[i];
            int ny = y + (*this->ys)[i];
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            --i;
        }
    }

    void drawrelativerevfade(Graphics& g, int x, int y) {
        int i = this->n - 1;
        while (i >= 0) {
            int nx = x + (*this->xs)[i];
            int ny = y + (*this->ys)[i];
            int gr = (int)((float)i * 255.0f / (float)(this->n - 1) + 0.5f);
            g.setColor(Color(gr, gr, gr));
            g.drawLine(x, y, nx, ny);
            x = nx;
            y = ny;
            --i;
        }
    }

    void growenough(int targn) {
        if (this->n == 0 || int(this->xs->size()) < targn) {
            int newn = targn + this->xcess;
            auto nxs = std::make_shared<std::vector<int>>(newn);
            auto nys = std::make_shared<std::vector<int>>(newn);
            int i = 0;
            while (i < this->n) {
                (*nxs)[i] = (*this->xs)[i];
                (*nys)[i] = (*this->ys)[i];
                ++i;
            }
            this->xs = nxs;
            this->ys = nys;
            std::clog << "lbuf: growenough -> grew internal: " << newn << '\n';
        }
    }

    void rappend(const lbuf& l) {
        int newn = this->n + l.n;
        this->growenough(newn);
        int i = 0;
        int k = this->n;
        while (i < l.n) {
            (*this->xs)[k] = (*l.xs)[i];
            (*this->ys)[k] = (*l.ys)[i];
            ++i;
            ++k;
        }
        this->n = newn;
    }

    lbuf(const std::vector<Point>& pts) {
        this->n = int(pts.size());
        this->xs = std::make_shared<std::vector<int>>(this->n);
        this->ys = std::make_shared<std::vector<int>>(this->n);
        int i = 0;
        while (i < this->n) {
            (*this->xs)[i] = pts[i].x;
            (*this->ys)[i] = pts[i].y;
            ++i;
        }
        this->buildname();
    }

    int leak(lbuf& l, int npts) {
        if (this->n == 0) {
            return 0;
        }
        if (this->n - npts < 0) {
            npts = this->n;
        }
        l.growenough(npts + l.n);
        int i = 0;
        int k = l.n;
        while (i < npts) {
            (*l.xs)[k] = (*this->xs)[i];
            (*l.ys)[k] = (*this->ys)[i];
            ++i;
            ++k;
        }
        l.n = npts + l.n;
        i = 0;
        while (i < this->n - npts) {
            (*this->xs)[i] = (*this->xs)[i + npts];
            (*this->ys)[i] = (*this->ys)[i + npts];
            ++i;
        }
        this->n -= npts;
        return npts;
    }

    void mutateend(int dx, int dy) {
        if (this->n < 1) {
            return;
        }
        int i = this->n * 8 / 10;
        while (i < this->n - 1) {
            int n = i;
            (*this->xs)[n] = (*this->xs)[n] * dx;
            int n2 = i++;
            (*this->ys)[n2] = (*this->ys)[n2] * dy;
        }
    }

    void centerall(int bw, int bh) {
        int miny;
        int minx;
        int npoints = this->n;
        int maxx = minx = (*this->xs)[0];
        int maxy = miny = (*this->ys)[0];
        int i = 0;
        while (i < npoints) {
            if ((*this->xs)[i] > maxx) {
                maxx = (*this->xs)[i];
            }
            if ((*this->xs)[i] < minx) {
                minx = (*this->xs)[i];
            }
            if ((*this->ys)[i] > maxy) {
                maxy = (*this->ys)[i];
            }
            if ((*this->ys)[i] < miny) {
                miny = (*this->ys)[i];
            }
            ++i;
        }
        i = 0;
        while (i < npoints) {
            (*this->xs)[i] = (*this->xs)[i] - minx - (maxx - minx) / 2 + bw / 2;
            (*this->ys)[i] = (*this->ys)[i] - miny - (maxy - miny) / 2 + bh / 2;
            ++i;
        }
    }

    lbuf(int npts) {
        this->n = npts;
        this->xs = std::make_shared<std::vector<int>>(this->n);
        this->ys = std::make_shared<std::vector<int>>(this->n);
        this->buildbxy();
        this->buildname();
    }

    lbuf mkmirror() {
        lbuf m;
        m.xs = this->xs;
        m.ys = this->ys;
        m.n = this->n;
        m.buildbxy();
        return m;
    }

    void acquire(const lbuf& m) {
        int mm = std::min(m.n, this->n);
        const auto& x1 = *m.xs;
        const auto& y1 = *m.ys;
        int i = 0;
        while (i < mm) {
            (*this->xs)[i] = x1[i];
            (*this->ys)[i] = y1[i];
            ++i;
        }
    }

    void setctm(const std::array<float, 9>& m) {
        this->gctm.reset(new std::array<float, 9>(m));
    }

    void setorigin(int x, int y) {
        this->ox = x;
        this->oy = y;
    }

    void shiftally(int y) {
        int i = 0;
        while (i < this->n) {
            int n = i++;
            (*this->ys)[n] = (*this->ys)[n] + y;
        }
    }

    void transform() {
        int y0;
        int x0;
        if (this->revp) {
            x0 = (*this->xs)[this->n - 1];
            y0 = (*this->ys)[this->n - 1];
        } else {
            x0 = (*this->xs)[0];
            y0 = (*this->ys)[0];
        }
        if (this->gctm == nullptr) {
            int i = 0;
            while (i < this->n) {
                int x = (*this->xs)[i] - x0;
                int y = (*this->ys)[i] - y0;
                this->bx[i] = x + this->ox;
                this->by[i] = y + this->oy;
                ++i;
            }
        } else {
            int i = 0;
            while (i < this->n) {
                int x = (*this->xs)[i] - x0;
                int y = (*this->ys)[i] - y0;
                this->bx[i] = (int)((float)x * (*this->gctm)[0] + (float)y * (*this->gctm)[3] + (*this->gctm)[6] + 0.5f) + this->ox;
                this->by[i] = (int)((float)x * (*this->gctm)[1] + (float)y * (*this->gctm)[4] + (*this->gctm)[7] + 0.5f) + this->oy;
                ++i;
            }
        }
    }

    void clear() {
        int i = 0;
        while (i < this->n) {
            (*this->xs)[i] = this->ox;
            (*this->ys)[i] = this->oy;
            this->bx[i] = this->ox;
            this->by[i] = this->oy;
            ++i;
        }
    }

    void drawdefault(Graphics& g) {
        int lx = (*this->xs)[0];
        int ly = (*this->ys)[1];
        int i = 1;
        while (i < this->n - 1) {
            int x = (*this->xs)[i];
            int y = (*this->ys)[i];
            g.drawLine(lx, ly, x, y);
            lx = x;
            ly = y;
            ++i;
        }
    }

    void clock(int t, GsOT* ot) override {
        this->transform();
    }

    void newpt(int x, int y) {
        this->add2buf(x, y);
        int i = this->n - 1;
        while (i > 0) {
            (*this->xs)[i] = (*this->xs)[i - 1];
            (*this->ys)[i] = (*this->ys)[i - 1];
            --i;
        }
        (*this->xs)[0] = x;
        (*this->ys)[0] = y;
    }

    void shiftleft(int amt) {
        if (this->n < amt) {
            this->n = 0;
        } else {
            if (this->n == 0) {
                return;
            }
            int i = 0;
            while (i < this->n - amt) {
                (*this->xs)[i] = (*this->xs)[i + amt];
                (*this->ys)[i] = (*this->ys)[i + amt];
                ++i;
            }
            this->n -= amt;
        }
    }

    void newptrel(int dx, int dy) {
        this->add2buf(dx, dy);
        int i = this->n - 1;
        while (i > 0) {
            (*this->xs)[i] = (*this->xs)[i - 1];
            (*this->ys)[i] = (*this->ys)[i - 1];
            --i;
        }
        (*this->xs)[0] = (*this->xs)[1] + dx;
        (*this->ys)[0] = (*this->ys)[1] + dy;
    }

    void newpt_rev(int x, int y) {
        this->add2buf(x, y);
        int i = 0;
        while (i < this->n - 1) {
            (*this->xs)[i] = (*this->xs)[i + 1];
            (*this->ys)[i] = (*this->ys)[i + 1];
            ++i;
        }
        (*this->xs)[i] = x;
        (*this->ys)[i] = y;
        this->revp = true;
    }

    void setcapture(bool f) {
    }

    void add2buf(int x, int y) {
    }

    void flush() {
    }
};

int lbuf::id = 0;

int extd::mx = 0, extd::my = 0, extd::mb = 0;

struct IdlePanel3 : Artwork {
    const int cbw = 400, cbh = 400, cbx = 200, cby = 200;
    int mx = 0, my = 0;
    bool mbutton = false, dragp = false;
    std::int64_t wallTime = 0;
    bool started = false, stepRequested = false;
    double nextUpdate = 0;
    Event pending{0, 0, 0};

    virtual void doinits(Graphics&) {}
    virtual void redraw(Graphics&) = 0;
    virtual bool mouseDown(Event, int, int) { return false; }
    virtual bool mouseUp(Event, int, int) { return false; }

    bool run(Graphics& graphics, std::int64_t wall, double mono) override {
        wallTime = wall;
        if (!started) {
            doinits(graphics);
            nextUpdate = mono;
            started = true;
        }
        if (mono < nextUpdate && !stepRequested) return false;
        if (mono - nextUpdate > 250) nextUpdate = mono;
        while (nextUpdate <= mono) {
            wallTime = wall - static_cast<std::int64_t>(mono - nextUpdate);
            redraw(graphics);
            nextUpdate += 10;
        }
        if (stepRequested) {
            wallTime = wall;
            redraw(graphics);
            stepRequested = false;
            // Legacy handleEvent invokes step before Component invokes mouseDown/up.
            if (pending.id == 501) mouseDown(pending, mx, my);
            if (pending.id == 502) mouseUp(pending, mx, my);
        }
        return true;
    }

    void handleEvent(Event event, std::int64_t) override {
        switch (event.id) {
            case 501:
            case 502:
                pending = event;
                stepRequested = true;
                // Fall through and preserve the original event coordinates.
            case 503:
            case 506:
                mx = event.x;
                my = event.y;
                mbutton = event.id == 501 || event.id == 506;
                dragp = event.id == 506;
                break;
            case 505:
                if (my < 100) my = -100;
                break;
        }
    }

    bool advanceBeforeInput() const override { return true; }
};

struct ggg99panel : IdlePanel3 {
    std::vector<clockable*> v;
    bool lastmb = false;
    bool capturep = false;
    bool initp = false;
    bool clearp = false;

    void addc(clockable& c) {
        c.setautoclock(true);
        this->v.push_back(&c);
    }

    void clock() {
        const int t = int(std::uint32_t(wallTime));
        extd::mx = this->mx * 4096 / this->cbw;
        extd::my = this->my * 4096 / this->cbh;
        extd::mb = this->mbutton ? 4096 : 0;
        int i = 0;
        while (i < this->v.size()) {
            this->v[i]->clock(t, nullptr);
            ++i;
        }
    }

    bool mouseUp(Event ev, int x, int y) {
        this->capturep = true;
        return IdlePanel3::mouseUp(ev, x, y);
    }

    bool mouseDown(Event ev, int x, int y) {
        this->clearp = true;
        this->initp = true;
        return IdlePanel3::mouseDown(ev, x, y);
    }
};

struct ssymmetrypanel : ggg99panel {
    ctm2 ctm;
    lbuf ls[8];
    int npts = 75;
    Point orgs[8];
    std::vector<Image> arrims;
    static const int aw = 9;
    static const int ah = 16;
    std::array<int, 16> arrxy;

    void init(const std::string& resources) override {
        std::array<int, 16> nArray{};
        nArray[2] = -16;
        nArray[4] = -9;
        nArray[5] = -16;
        nArray[7] = -9;
        nArray[8] = -9;
        nArray[10] = -16;
        nArray[11] = -9;
        nArray[13] = -16;
        this->arrxy = nArray;
        this->ls[0] = lbuf(this->npts);
        int j = 1;
        while (j < 8) {
            this->ls[j] = this->ls[0].mkmirror();
            ++j;
        }
        j = 1;
        this->ctm.identity();
        this->ctm.rotate(90.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.rotate(180.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.rotate(270.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.scale(-1.0f, 1.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.scale(-1.0f, 1.0f);
        this->ctm.rotate(90.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.scale(-1.0f, 1.0f);
        this->ctm.rotate(180.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        this->ctm.identity();
        this->ctm.scale(-1.0f, 1.0f);
        this->ctm.rotate(270.0f);
        this->ls[j++].setctm(this->ctm.getctm());
        int i = 0;
        while (i < 8) {
            this->addc(this->ls[i]);
            ++i;
        }
        j = 0;
        while (j < 8) {
            this->arrims.push_back(getImage(resources + "arrow" + std::to_string(j) + ".gif"));
            ++j;
        }
    }

    void doinits(Graphics& g) override {
        IdlePanel3::doinits(g);
        Random ran(static_cast<std::uint64_t>(wallTime));
        int i = 0;
        while (i < 8) {
            this->orgs[i] = Point((int)((float)(this->cbh / 2) * ran.nextFloat()), (int)((float)(this->cbh / 2) * ran.nextFloat()));
            ++i;
        }
    }

    void redraw(Graphics& g) override {
        int j;
        this->ls[0].newpt(this->mx, this->my);
        g.setColor(Color::black);
        g.fillRect(0, 0, this->cbw, this->cbh);
        if (this->initp) {
            if ((*this->ls[0].xs)[0] == (*this->ls[0].xs)[this->npts - 1] && (*this->ls[0].ys)[0] == (*this->ls[0].ys)[this->npts - 1]) {
                j = 0;
                while (j < 8) {
                    this->ls[j].setorigin(this->mx, this->my);
                    this->ls[j].clear();
                    ++j;
                }
            }
            this->initp = false;
        }
        if (this->capturep) {
            this->capturep = false;
        }
        if (this->clearp) {
            this->clearp = false;
        }
        g.setColor(Color::gray);
        int nmx = this->mx - this->cbx;
        int nmy = this->my - this->cby;
        j = 0;
        while (j < 8) {
            const auto& x = this->ls[j].bx;
            const auto& y = this->ls[j].by;
            this->ls[j].setorigin((*this->ls[0].xs)[j * this->npts / 8], (*this->ls[0].ys)[j * this->npts / 8]);
            if (this->mbutton && j == 0) {
                g.setColor(Color::gray);
            } else {
                g.setColor(Color::darkGray);
            }
            int i = 0;
            while (i < this->npts - 1) {
                g.drawLine(x[i], y[i], x[i + 1], y[i + 1]);
                ++i;
            }
            g.drawImage(this->arrims[j], x[0] + this->arrxy[j * 2] - 1, y[0] + this->arrxy[j * 2 + 1] - 1, this);
            ++j;
        }
        j = 0;
        j = 1;
        this->clock();
        this->lastmb = this->mbutton;
    }
    int inspect(int field) const override {
        switch (field) {
            case 0: return (*ls[0].xs)[0];
            case 1: return (*ls[0].ys)[0];
            case 2: return ls[0].bx[0];
            case 3: return ls[0].by[0];
            case 4: return mbutton;
            default: return -1;
        }
    }
};

class TrivialApplet : public Artwork {
    const int bsize[4]{2, 4, 8, 12};
    ssymmetrypanel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return panel.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { panel.handleEvent(event, now); }
    bool advanceBeforeInput() const override { return panel.advanceBeforeInput(); }
    int inspect(int field) const override { return panel.inspect(field); }
    std::string strbyte(std::int8_t value) {
        std::string result;
        int n = 7;
        while (n >= 0) {
            result += (value & (1 << n)) > 0 ? "1" : "0";
            --n;
        }
        return result;
    }
    int posbyte(std::int8_t value) { return value < 0 ? value + 256 : value; }
};
}

AppletPage page() { return {"Symmetry for Oneline.com", 400, 400, false}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new TrivialApplet); }
