#pragma once

#include "host.hpp"

#include <algorithm>
#include <array>
#include <cmath>
#include <iostream>
#include <vector>

namespace cyberasagao {

constexpr double pi = 3.14159265358979323846;

inline std::uint32_t getRGB(Color c) {
    return 0xff000000u | (std::uint32_t(c.r) << 16) | (std::uint32_t(c.g) << 8) | c.b;
}
inline Color rgb(std::uint32_t c) { return Color((c >> 16) & 255, (c >> 8) & 255, c & 255); }

struct Point {
    int x, y;
    Point(int a = 0, int b = 0) : x(a), y(b) {}
    void translate(int dx, int dy) { x += dx; y += dy; }
};

struct Ctm {
    float gctm[9]{};
    int cp = 0;
    const int N = 16;
    float ctms[16][9]{};
    int penx = 0, peny = 0;
    int ONEHALF = 32768;
    std::vector<int> xpts = std::vector<int>(256);
    std::vector<int> ypts = std::vector<int>(256);
    int growchunk = 256;
    int npts = 0;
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

    void push() {
        if (this->cp >= N - 1) {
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
            this->xpts.resize(len + this->growchunk);
            this->ypts.resize(len + this->growchunk);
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
        this->BCurve(int(std::uint32_t(this->penx) << 16), int(std::uint32_t(this->peny) << 16), int(std::uint32_t(a) << 16), int(std::uint32_t(b) << 16), int(std::uint32_t(c) << 16), int(std::uint32_t(d) << 16), int(std::uint32_t(e) << 16), int(std::uint32_t(f) << 16));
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
        int x12 = (x1 + x2) >> 1;
        int x23 = (x2 + x3) >> 1;
        int x123 = (x12 + x23) >> 1;
        int x34 = (x3 + x4) >> 1;
        int x234 = (x23 + x34) >> 1;
        int x1234 = (x123 + x234) >> 1;
        int dx = (x1 < x1234 ? x1234 - x1 : x1 - x1234) >> 16;
        y12 = (y1 + y2) >> 1;
        y23 = (y2 + y3) >> 1;
        y123 = (y12 + y23) >> 1;
        y34 = (y3 + y4) >> 1;
        y234 = (y23 + y34) >> 1;
        y1234 = (y123 + y234) >> 1;
        dy = (y1 < y1234 ? y1234 - y1 : y1 - y1234) >> 16;
        if (dx + dy > 10) {
            this->BCurve(x1, y1, x12, y12, x123, y123, x1234, y1234);
        }
        int newx = (x1234 + this->ONEHALF) >> 16;
        int newy = (y1234 + this->ONEHALF) >> 16;
        this->penx = newx;
        this->peny = newy;
        this->addpt(this->penx, this->peny);
        dx = (x1234 < x4 ? x4 - x1234 : x1234 - x4) >> 16;
        dy = (y1234 < y4 ? y4 - y1234 : y1234 - y4) >> 16;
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

struct Leaf {
    int x, y, rad;
    std::uint32_t color;
    float rot;
    std::int64_t birth;
    bool donep = false;

    Leaf(int a, int b, int c, std::uint32_t d, float e, std::int64_t nt)
        : x(a), y(b), rad(c), color(d), rot(e), birth(nt) {}
};

struct Asagao {
    int x, y, rad;
    std::uint32_t color;
    float rot;
    std::int64_t birth;
    bool donep = false;

    Asagao(int a, int b, int c, std::uint32_t d, float e, std::int64_t nt)
        : x(a), y(b), rad(c), color(d), rot(e), birth(nt) {}
};

struct Visuals {
    Ctm& ai;
    const int lf[28]{0, 0, 38, -23, 94, -23, 138, 3, 160, 50, 107, 65, 65, 59, 36, 37,
                   21, 31, 24, 46, 48, 94, 70, 175, 51, 249, 1, 298};
    const int lf2[10]{0, 0, -25, 0, -64, 4, -109, 20, -160, 50};
    const int lf3[10]{0, -1, 0, 49, 0, 111, 0, 194, 0, 293};

    static Color darker(Color c) {
        return Color(int(c.r * 0.7), int(c.g * 0.7), int(c.b * 0.7));
    }

    explicit Visuals(Ctm& a) : ai(a) {}

    void flower1(Graphics& g, const Asagao& a, std::int64_t ratio, bool finalp) {
        double orient = (double)ratio * 2.0 * pi / 100.0 + (double)a.rot;
        Color mycolor = rgb(a.color);
        g.setColor(mycolor);
        int rad = (int)((std::int64_t)a.rad * ratio / 100LL);
        g.fillOval(a.x - rad / 2, a.y - rad / 2, rad - 1, rad - 1);
        this->drawStar(g, a.x, a.y, rad / 2, orient, mycolor);
        float j = 0.6f;
        Color b = this->blend(mycolor, Color::black, 0.8f);
        int i = 10;
        while (i > (finalp ? 0 : 9)) {
            g.setColor(this->blend(mycolor, b, (float)i * 0.1f));
            this->drawArcs(g, a.x, a.y, rad / 2, i, 0.6f, orient);
            j += 0.04f;
            --i;
        }
        if (finalp) {
            g.setColor(this->blend(mycolor, b, 0.5f));
            g.drawOval(a.x - rad / 2, a.y - rad / 2, rad - 2, rad - 2);
        }
    }

    void drawStar(Graphics& g, int xcenter, int ycenter, int radius, double orient, Color mycolor) {
        double angle = 0.6283185307179586;
        double exes[]{(double)radius * std::cos(orient + 10.0 * angle), (double)radius * std::cos(orient + angle), (double)radius * std::cos(orient + 2.0 * angle), (double)radius * std::cos(orient + 3.0 * angle), (double)radius * std::cos(orient + 4.0 * angle), (double)radius * std::cos(orient + 5.0 * angle), (double)radius * std::cos(orient + 6.0 * angle), (double)radius * std::cos(orient + 7.0 * angle), (double)radius * std::cos(orient + 8.0 * angle), (double)radius * std::cos(orient + 9.0 * angle), (double)radius * std::cos(orient + 10.0 * angle)};
        double whys[]{(double)radius * std::sin(orient + 10.0 * angle), (double)radius * std::sin(orient + angle), (double)radius * std::sin(orient + 2.0 * angle), (double)radius * std::sin(orient + 3.0 * angle), (double)radius * std::sin(orient + 4.0 * angle), (double)radius * std::sin(orient + 5.0 * angle), (double)radius * std::sin(orient + 6.0 * angle), (double)radius * std::sin(orient + 7.0 * angle), (double)radius * std::sin(orient + 8.0 * angle), (double)radius * std::sin(orient + 9.0 * angle), (double)radius * std::sin(orient + 10.0 * angle)};
        int pts = int(sizeof(exes) / sizeof(*exes));
        std::vector<int> xs(pts);
        std::vector<int> ys(pts);
        float scale = 0.375f;
        int j = 10;
        while (j > 0) {
            g.setColor(this->blend(mycolor, Color::white, (float)j * 0.1f));
            int i = 0;
            while (i < pts) {
                bool oddp = i % 2 == 1;
                xs[i] = (int)((double)xcenter + exes[i] * (double)(oddp ? scale : 1.0f));
                ys[i] = (int)((double)ycenter + whys[i] * (double)(oddp ? scale : 1.0f));
                ++i;
            }
            scale -= 0.04f;
            g.fillPolygon(xs.data(), ys.data(), pts);
            --j;
        }
    }

    void drawArcs(Graphics& g, int xcenter, int ycenter, int radius, int step, float scale, double orient) {
        double angle0 = 0.6283185307179586;
        double delta = pi / 180;
        int i = 0;
        while (i < 5) {
            double angle = (double)(2 * i + 1) * angle0;
            int exes[]{xcenter + (int)((double)radius * std::cos(orient + angle + (double)step * delta)), xcenter + (int)((double)((float)radius * scale) * std::cos(orient + angle)), xcenter + (int)((double)radius * std::cos(orient + angle + (double)(step - 1) * delta))};
            int whys[]{ycenter + (int)((double)radius * std::sin(orient + angle + (double)step * delta)), ycenter + (int)((double)((float)radius * scale) * std::sin(orient + angle)), ycenter + (int)((double)radius * std::sin(orient + angle + (double)(step - 1) * delta))};
            int pts = int(sizeof(exes) / sizeof(*exes));
            g.fillPolygon(exes, whys, pts);
            int exes2[]{xcenter + (int)((double)radius * std::cos(orient + angle - (double)step * delta)), xcenter + (int)((double)((float)radius * scale) * std::cos(orient + angle)), xcenter + (int)((double)radius * std::cos(orient + angle - (double)(step - 1) * delta))};
            int whys2[]{ycenter + (int)((double)radius * std::sin(orient + angle - (double)step * delta)), ycenter + (int)((double)((float)radius * scale) * std::sin(orient + angle)), ycenter + (int)((double)radius * std::sin(orient + angle - (double)(step - 1) * delta))};
            int pts2 = int(sizeof(exes2) / sizeof(*exes2));
            g.fillPolygon(exes2, whys2, pts2);
            ++i;
        }
    }

    Color blend(Color c1, Color c2, float per) {
        float r1 = c1.getRed();
        float g1 = c1.getGreen();
        float b1 = c1.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r1 * per + (1.0f - per) * r2);
        int gn = (int)(g1 * per + (1.0f - per) * g2);
        int bn = (int)(b1 * per + (1.0f - per) * b2);
        return Color(rn, gn, bn);
    }

    void mydrawleaf(Graphics& g, const Leaf& a, std::int64_t ratio, bool finalp) {
        this->ai.push();
        this->ai.translate(a.x, a.y);
        float sc = (float)ratio / 700.0f * (float)a.rad / 100.0f;
        this->ai.scale(sc, sc);
        this->ai.rotate(a.rot - (float)ratio * 15.0f / 100.0f);
        int i = 0;
        while (i < int(sizeof(this->lf) / sizeof(*this->lf))) {
            if (i == 0) {
                this->ai.moveto(this->lf[i], this->lf[i + 1]);
            } else {
                this->ai.lineto(this->lf[i], this->lf[i + 1]);
            }
            i += 2;
        }
        i = int(sizeof(this->lf) / sizeof(*this->lf)) - 2;
        while (i >= 0) {
            this->ai.lineto(-this->lf[i], this->lf[i + 1]);
            i -= 2;
        }
        Color c = rgb(a.color);
        g.setColor(c);
        if (finalp) {
            this->ai.strokeandfill(g, darker(c), c);
        } else {
            this->ai.fill(g);
        }
        g.setColor(darker(c));
        i = 0;
        while (i < int(sizeof(this->lf2) / sizeof(*this->lf2))) {
            if (i == 0) {
                this->ai.moveto(this->lf2[i], this->lf2[i + 1]);
            } else {
                this->ai.lineto(this->lf2[i], this->lf2[i + 1]);
            }
            i += 2;
        }
        this->ai.stroke(g);
        i = 0;
        while (i < int(sizeof(this->lf2) / sizeof(*this->lf2))) {
            if (i == 0) {
                this->ai.moveto(-this->lf2[i], this->lf2[i + 1]);
            } else {
                this->ai.lineto(-this->lf2[i], this->lf2[i + 1]);
            }
            i += 2;
        }
        this->ai.stroke(g);
        i = 0;
        while (i < int(sizeof(this->lf3) / sizeof(*this->lf3))) {
            if (i == 0) {
                this->ai.moveto(this->lf3[i], this->lf3[i + 1]);
            } else {
                this->ai.lineto(this->lf3[i], this->lf3[i + 1]);
            }
            i += 2;
        }
        this->ai.stroke(g);
        this->ai.pop();
    }

    void drawLeafHQ(Graphics& g, const Leaf& a, std::int64_t ratio) {
        this->mydrawleaf(g, a, ratio, true);
    }

    void drawAsagaoHQ(Graphics& g, const Asagao& a, std::int64_t ratio) {
        this->flower1(g, a, ratio, true);
    }

    void drawLeafRough(Graphics& g, const Leaf& a, std::int64_t ratio) {
        this->mydrawleaf(g, a, ratio, false);
    }

    void drawAsagaoRough(Graphics& g, const Asagao& a, std::int64_t ratio) {
        this->flower1(g, a, ratio, false);
    }
};

struct MsgPaint {
    int maxbuf = 0;
    std::vector<std::int16_t> xs;
    int nbuf = 0;
    int nstrokes = 0;
    int growinc = 256;
    int strokei = 0;

    MsgPaint(int pts) {
        this->maxbuf = pts * 2;
        this->xs.resize(this->maxbuf);
        this->nbuf = 0;
    }

    void delete1() {
        int nbuf2 = 0;
        int i = 0;
        while (i < this->nstrokes - 1) {
            std::int16_t j = this->xs[nbuf2];
            nbuf2 += j * 2 + 2 + 1;
            ++i;
        }
        this->nbuf = nbuf2;
        --this->nstrokes;
    }

    void deleteall() {
        this->nstrokes = 0;
        this->nbuf = 0;
    }

    void growstrokes() {
        std::vector<std::int16_t> nx(this->xs.size() + this->growinc);
        int i = 0;
        while (i < this->nbuf) {
            nx[i] = this->xs[i];
            ++i;
        }
        std::clog << "grew internal paint buffer: size is " << nx.size() << '\n';
        this->xs = std::move(nx);
    }

    void addstroke(const std::int16_t* myx, const std::int16_t* myy, int myn, Color mycol) {
        while (myn * 2 + 2 + 1 + this->nbuf > int(this->xs.size())) {
            this->growstrokes();
        }
        this->xs[this->nbuf++] = (std::int16_t)myn;
        auto col = getRGB(mycol);
        this->xs[this->nbuf++] = (std::int16_t)((col & 0xFFFF0000) >> 16);
        this->xs[this->nbuf++] = (std::int16_t)(col & 0xFFFF);
        int i = 0;
        while (i < myn) {
            this->xs[this->nbuf++] = myx[i];
            this->xs[this->nbuf++] = myy[i];
            ++i;
        }
        ++this->nstrokes;
    }

    bool drawAllStrokes(Graphics& g) {
        int p = 0;
        g.setColor(Color::white);
        int j = 0;
        while (j < this->nstrokes) {
            std::int16_t n = this->xs[p++];
            std::uint32_t col = (std::uint32_t(std::uint16_t(this->xs[p])) << 16) | (this->xs[p + 1] & 0xFFFF);
            g.setColor(rgb(col));
            p += 2;
            if (n == 1 && this->strokei == j) {
                g.drawLine(this->xs[p], this->xs[p + 1], this->xs[p], this->xs[p + 1]);
            }
            int i = 0;
            while (i < n - 1) {
                if (this->strokei == j) {
                    g.drawLine(this->xs[p], this->xs[p + 1], this->xs[p + 2], this->xs[p + 3]);
                }
                p += 2;
                ++i;
            }
            p += 2;
            ++j;
        }
        ++this->strokei;
        return this->strokei >= this->nstrokes;
    }

    void draw(Graphics& g) {
        int p = 0;
        g.setColor(Color::white);
        int j = 0;
        while (j < this->nstrokes) {
            std::int16_t n = this->xs[p++];
            std::uint32_t col = (std::uint32_t(std::uint16_t(this->xs[p])) << 16) | (this->xs[p + 1] & 0xFFFF);
            g.setColor(rgb(col));
            p += 2;
            if (n == 1) {
                g.drawLine(this->xs[p], this->xs[p + 1], this->xs[p], this->xs[p + 1]);
            }
            int i = 0;
            while (i < n - 1) {
                g.drawLine(this->xs[p], this->xs[p + 1], this->xs[p + 2], this->xs[p + 3]);
                p += 2;
                ++i;
            }
            p += 2;
            ++j;
        }
    }
};

struct MsgText {
    std::string str;
    Point loc;
    int strokei = 0;
    Font myf{"System", 0, 12};

    MsgText(std::string s) {
        this->str = s;
        this->loc = Point(32, 32);
    }

    bool drawAllText(Graphics& g) {
        Font f = this->myf;
        g.setColor(Color::white);
        g.setFont(f);
        int x = this->loc.x;
        int y = this->loc.y;
        int line = 0;
        int line_sp = 15;
        std::string s = "";
        int len = int(this->str.size());
        ++this->strokei;
        int i = 0;
        while (i < len) {
            char c = this->str[i];
            if (c == this->strokei) {
                return false;
            }
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            } else {
                s = s + c;
            }
            ++i;
        }
        if (!s.empty()) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
        return true;
    }

    void draw(Graphics& g) {
        Font f = this->myf;
        g.setColor(Color::white);
        g.setFont(f);
        int x = this->loc.x;
        int y = this->loc.y;
        int line = 0;
        int line_sp = 15;
        std::string s = "";
        int len = int(this->str.size());
        int i = 0;
        while (i < len) {
            char c = this->str[i];
            if (c == '\n' || c == '\r') {
                g.drawString(s, x, y + line * line_sp);
                ++line;
                s = "";
            } else {
                s = s + c;
            }
            ++i;
        }
        if (!s.empty()) {
            g.drawString(s, x, y + line * line_sp);
        }
        ++line;
    }
};

// Offline drawing state. The original card protocol stays in the archive.
struct Garden {
    std::vector<Leaf> lef;
    std::vector<Asagao> asa;
    MsgPaint pnt{512};
    MsgText txt{"Hello"};
    Ctm ai;
    Visuals vis{ai};
    std::string name = ":)";
    Date senddate{0};
    std::string sendto = "shiseido@pd.shiseido.co.jp";
    bool lefdelp = false, asadelp = false, lefdel1p = false, asadel1p = false;
    int gardenw = 0, gardenh = 0;
    std::int64_t sakut = 1000, sakut2 = 1000;
    std::int64_t now = 0;

    Garden() { ai.init(); }
    void asadelete() {
        this->asadelp = true;
    }

    void lefdelete() {
        this->lefdelp = true;
    }

    void delete1asa() {
        this->asadel1p = true;
    }

    void delete1leaf() {
        this->lefdel1p = true;
    }

    void setsize(int w, int h) {
        this->gardenw = w;
        this->gardenh = h;
    }

    void addLeaf(const Leaf& a) {
        this->lef.emplace_back(a.x, a.y, a.rad, a.color, a.rot, this->now);
    }

    void addLeaf(int x, int y, int rad, std::uint32_t color, float rot) {
        this->lef.emplace_back(x, y, rad, color, rot, this->now);
    }

    void addAsagao(const Asagao& a) {
        this->asa.emplace_back(a.x, a.y, a.rad, a.color, a.rot, this->now);
    }

    void addAsagao(int x, int y, int rad, std::uint32_t color, float rot) {
        this->asa.emplace_back(x, y, rad, color, rot, this->now);
    }

    void rendertext(Graphics& g) {
        this->txt.draw(g);
    }

    void renderpaint(Graphics& g) {
        this->pnt.draw(g);
    }

    void draw1Leaf(Graphics& g, Leaf& a) {
        bool hqp;
        std::int64_t ratio;
        std::int64_t dt = this->now - a.birth;
        if (dt < 0LL) {
            return;
        }
        std::int64_t odt = dt;
        dt = this->sakut - dt;
        std::int64_t top = dt * dt * dt;
        std::int64_t bottom = this->sakut * this->sakut * this->sakut;
        if (odt > this->sakut) {
            a.donep = true;
            ratio = 100LL;
        } else {
            ratio = 100LL - 95LL * top / bottom + 5LL;
        }
        if (ratio > 100LL) {
            ratio = 100LL;
        }
        if (a.donep) {
            ratio = 100LL;
        }
        if ((hqp = a.donep)) {
            this->vis.drawLeafHQ(g, a, ratio);
            return;
        }
        this->vis.drawLeafRough(g, a, ratio);
    }

    void draw1Asagao(Graphics& g, Asagao& a) {
        bool hqp;
        std::int64_t ratio;
        std::int64_t dt = this->now - a.birth;
        if (dt < 0LL) {
            return;
        }
        std::int64_t odt = dt;
        dt = this->sakut2 - dt;
        std::int64_t top = dt * dt * dt;
        std::int64_t bottom = this->sakut2 * this->sakut2 * this->sakut2;
        if (odt > this->sakut2) {
            a.donep = true;
            ratio = 100LL;
        } else {
            ratio = 100LL - 95LL * top / bottom + 5LL;
        }
        if (ratio > 100LL) {
            ratio = 100LL;
        }
        if (a.donep) {
            ratio = 100LL;
        }
        if ((hqp = a.donep)) {
            this->vis.drawAsagaoHQ(g, a, ratio);
            return;
        }
        this->vis.drawAsagaoRough(g, a, ratio);
    }

    void drawLeaves(Graphics& g) {
        if (this->lefdelp) {
            this->lef.clear();
            this->lefdelp = false;
        }
        if (this->lefdel1p && this->lef.size() > 0) {
            this->lef.pop_back();
            this->lefdel1p = false;
        }
        int i = 0;
        while (i < this->lef.size()) {
            Leaf& l = this->lef[i];
            l.donep = true;
            this->draw1Leaf(g, l);
            ++i;
        }
    }

    void prepGrowth() {
        std::int64_t t;
        std::int64_t lastt = t = this->now;
        this->pnt.strokei = 0;
        this->txt.strokei = 0;
        int i = 0;
        while (i < this->lef.size()) {
            Leaf& l = this->lef[i];
            l.birth = lastt += this->sakut / 2LL;
            ++i;
        }
        lastt += this->sakut / 2LL;
        i = 0;
        while (i < this->asa.size()) {
            Asagao& a = this->asa[i];
            a.birth = lastt += this->sakut / 2LL;
            ++i;
        }
    }

    bool drawAllLeaves(Graphics& g) {
        int cnt = 0;
        int i = 0;
        while (i < this->lef.size()) {
            Leaf& l = this->lef[i];
            if (!l.donep) {
                this->draw1Leaf(g, l);
            }
            if (l.donep) {
                ++cnt;
            }
            ++i;
        }
        return cnt == this->lef.size();
    }

    void drawNewLeaves(Graphics& g) {
        if (this->lefdelp) {
            this->lef.clear();
            this->lefdelp = false;
        }
        if (this->lefdel1p && this->lef.size() > 0) {
            this->lef.pop_back();
            this->lefdel1p = false;
        }
        int i = 0;
        while (i < this->lef.size()) {
            Leaf& l = this->lef[i];
            if (!l.donep) {
                this->draw1Leaf(g, l);
            }
            ++i;
        }
    }

    void drawAsagaos(Graphics& g) {
        if (this->asadelp) {
            this->asa.clear();
            this->asadelp = false;
        }
        if (this->asadel1p && this->asa.size() > 0) {
            this->asa.pop_back();
            this->asadel1p = false;
        }
        int i = 0;
        while (i < this->asa.size()) {
            Asagao& a = this->asa[i];
            a.donep = true;
            this->draw1Asagao(g, a);
            ++i;
        }
    }

    bool drawAllAsagaos(Graphics& g) {
        int cnt = 0;
        int i = 0;
        while (i < this->asa.size()) {
            Asagao& a = this->asa[i];
            if (!a.donep) {
                this->draw1Asagao(g, a);
            }
            if (a.donep) {
                ++cnt;
            }
            ++i;
        }
        return cnt == this->asa.size();
    }

    void drawNewAsagaos(Graphics& g) {
        if (this->asadelp) {
            this->asa.clear();
            this->asadelp = false;
        }
        if (this->asadel1p && this->asa.size() > 0) {
            this->asa.pop_back();
            this->asadel1p = false;
        }
        int i = 0;
        while (i < this->asa.size()) {
            Asagao& a = this->asa[i];
            if (!a.donep) {
                this->draw1Asagao(g, a);
            }
            ++i;
        }
    }

};

}
