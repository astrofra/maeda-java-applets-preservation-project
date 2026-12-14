#pragma once

#include "host.hpp"

#include <algorithm>
#include <array>
#include <cmath>
#include <iostream>
#include <vector>

namespace poinsettia {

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

// The applet owns one AWT worker; SDL supplies the wall-clock observation.
static std::int64_t wallClock = 0;
static Random sharedRandom{0};

inline void log(const std::string& message) { std::clog << message << '\n'; }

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

    static Color blend(Color c, Color c2, float per) {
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

    void rendervec(Graphics& g, const int* p) {
        int j = 0;
        bool done = false;
        while (!done) {
            int cmd = p[j++];
            switch (cmd) {
                case 0: {
                    this->moveto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 1: {
                    this->lineto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 2: {
                    this->curveto(p[j], p[j + 1], p[j + 2], p[j + 3], p[j + 4], p[j + 5]);
                    j += 6;
                    break;
                }
                case 3: {
                    g.setColor(Color(p[j], p[j], p[j]));
                    done = true;
                    break;
                }
                case 8: {
                    this->fill(g);
                    break;
                }
                case 9: {
                    this->stroke(g);
                    break;
                }
                case 10: {
                    this->fill(g);
                    done = true;
                    break;
                }
                case 11: {
                    this->stroke(g);
                    done = true;
                    break;
                }
            }
        }
    }

    void dorender(Graphics& g, const std::vector<std::vector<int>>& v, float sc) {
        const int* p;
        int i = 0;
        this->push();
        this->scale(sc, sc);
        while ((p = v[i++].data())[0] != -1) {
            this->rendervec(g, p);
        }
        this->pop();
    }

    void dorender(Graphics& g, const std::vector<std::vector<int>>& v, float sc, float cx, float cy) {
        const int* p;
        int i = 0;
        this->push();
        this->scale(sc, sc);
        this->translate(-cx, -cy);
        while ((p = v[i++].data())[0] != -1) {
            this->rendervec(g, p);
        }
        this->pop();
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

struct threed {
    int ONEHALF = 32768;
    int lastx = 0, lasty = 0, penx = 0, peny = 0;
    float m[4][4]{}, scr[4][4]{}, mx[4][4]{};
    float newv[4]{}, scrv[4]{}, curv[4]{};
    const int nmstack = 10;
    float v0[4]{}, v1[4]{}, v2p[4]{}, v3[4]{};
    float mstack[10][4][4]{};
    int mst = 0;
    int startx = 0, starty = 0;
    void push() {
        if (this->mst >= nmstack - 1) {
            log("Stack overflow...");
            return;
        }
        this->copymx(this->mstack[this->mst], this->m);
        ++this->mst;
        this->copymx(this->mstack[this->mst], this->m);
    }

    void pop() {
        --this->mst;
        if (this->mst < 0) {
            log("Stack underflow...");
            return;
        }
        this->copymx(this->m, this->mstack[this->mst]);
    }

    double d2r(double d) {
        return d * pi / 180.0;
    }

    void makeidentity(float (*a)[4]) {
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < 4) {
                a[i][j] = i == j ? 1.0f : 0.0f;
                ++j;
            }
            ++i;
        }
    }

    void copyv(float* b, float* a) {
        int i = 0;
        while (i < 4) {
            b[i] = a[i];
            ++i;
        }
    }

    void copymx(float (*b)[4], float (*a)[4]) {
        int i = 0;
        while (i < 4) {
            int j = 0;
            while (j < 4) {
                b[i][j] = a[i][j];
                ++j;
            }
            ++i;
        }
    }

    void printv(float* a) {
        log("vector");
        std::clog << a[0] << " " << a[1] << " " << a[2] << " " << a[3] << '\n';
    }

    void printmx(float (*a)[4]) {
        log("a matrix");
        int j = 0;
        while (j < 4) {
            std::clog << a[0][j] << " " << a[1][j] << " " << a[2][j] << " " << a[3][j] << '\n';
            ++j;
        }
    }

    void matSetRow(float (*a)[4], int j, float x, float y, float z, float d) {
        a[j][0] = x;
        a[j][1] = y;
        a[j][2] = z;
        a[j][3] = d;
    }

    void rotate(float a, float b, float c) {
        float sina = (float)std::sin(this->d2r(a));
        float sinb = (float)std::sin(this->d2r(b));
        float sinc = (float)std::sin(this->d2r(c));
        float cosa = (float)std::cos(this->d2r(a));
        float cosb = (float)std::cos(this->d2r(b));
        float cosc = (float)std::cos(this->d2r(c));
        this->matSetRow(this->scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this->matSetRow(this->scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this->matSetRow(this->scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this->matSetRow(this->scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this->multmx(this->mx, this->m, this->scr);
        this->copymx(this->m, this->mx);
    }

    void rotaterad(float a, float b, float c) {
        float sina = (float)std::sin(a);
        float sinb = (float)std::sin(b);
        float sinc = (float)std::sin(c);
        float cosa = (float)std::cos(a);
        float cosb = (float)std::cos(b);
        float cosc = (float)std::cos(c);
        this->matSetRow(this->scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this->matSetRow(this->scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this->matSetRow(this->scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this->matSetRow(this->scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this->multmx(this->mx, this->m, this->scr);
        this->copymx(this->m, this->mx);
    }

    void xform(float* v) {
        this->newv[0] = this->m[0][0] * v[0] + this->m[0][1] * v[1] + this->m[0][2] * v[2] + this->m[0][3] * v[3];
        this->newv[1] = this->m[1][0] * v[0] + this->m[1][1] * v[1] + this->m[1][2] * v[2] + this->m[1][3] * v[3];
        this->newv[2] = this->m[2][0] * v[0] + this->m[2][1] * v[1] + this->m[2][2] * v[2] + this->m[2][3] * v[3];
        this->newv[3] = 1.0f;
    }

    void xform(float* v, float* dest) {
        dest[0] = this->m[0][0] * v[0] + this->m[0][1] * v[1] + this->m[0][2] * v[2] + this->m[0][3] * v[3];
        dest[1] = this->m[1][0] * v[0] + this->m[1][1] * v[1] + this->m[1][2] * v[2] + this->m[1][3] * v[3];
        dest[2] = this->m[2][0] * v[0] + this->m[2][1] * v[1] + this->m[2][2] * v[2] + this->m[2][3] * v[3];
        dest[3] = 1.0f;
    }

    void xformcp(float* v) {
        this->newv[0] = this->m[0][0] * v[0] + this->m[0][1] * v[1] + this->m[0][2] * v[2] + this->m[0][3] * v[3];
        this->newv[1] = this->m[1][0] * v[0] + this->m[1][1] * v[1] + this->m[1][2] * v[2] + this->m[1][3] * v[3];
        this->newv[2] = this->m[2][0] * v[0] + this->m[2][1] * v[1] + this->m[2][2] * v[2] + this->m[2][3] * v[3];
        this->newv[3] = 1.0f;
        this->copyv(v, this->newv);
    }

    void xformpts(int n, float (*v)[4], float (*dest)[4]) {
        int i = 0;
        while (i < n) {
            this->xform(v[i], dest[i]);
            ++i;
        }
    }

    void outlinefaces(Graphics& g, int n, int (*fs)[5], float (*v)[4]) {
        int i = 0;
        while (i < n) {
            int lasty;
            int lastx;
            const int* jj = fs[i];
            int startx = lastx = (int)(v[jj[1]][0] + 0.5f);
            int starty = lasty = (int)(v[jj[1]][1] + 0.5f);
            int j = 2;
            while (j < jj[0] + 1) {
                int newx = (int)(v[jj[j]][0] + 0.5f);
                int newy = (int)(v[jj[j]][1] + 0.5f);
                g.drawLine(lastx, lasty, newx, newy);
                lastx = newx;
                lasty = newy;
                ++j;
            }
            g.drawLine(lastx, lasty, startx, starty);
            ++i;
        }
    }

    void moveto(Graphics& g, float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xform(this->scrv);
        this->copyv(this->curv, this->newv);
        this->penx = (int)this->curv[0];
        this->peny = (int)this->curv[1];
        this->startx = this->penx;
        this->starty = this->peny;
    }

    void closepath(Graphics& g) {
        g.drawLine(this->penx, this->peny, this->startx, this->starty);
    }

    void lineto(Graphics& g, float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xform(this->scrv);
        g.drawLine((int)this->curv[0], (int)this->curv[1], (int)this->newv[0], (int)this->newv[1]);
        this->copyv(this->curv, this->newv);
        this->penx = (int)this->curv[0];
        this->peny = (int)this->curv[1];
    }

    void scale(float x, float y, float z) {
        this->makeidentity(this->scr);
        this->scr[0][0] = x;
        this->scr[1][1] = y;
        this->scr[2][2] = z;
        this->multmx(this->mx, this->m, this->scr);
        this->copymx(this->m, this->mx);
    }

    void translate(float x, float y, float z) {
        this->makeidentity(this->scr);
        this->scr[0][3] = x;
        this->scr[1][3] = y;
        this->scr[2][3] = z;
        this->multmx(this->mx, this->m, this->scr);
        this->copymx(this->m, this->mx);
    }

    void show() {
        this->printmx(this->m);
    }

    void multmx(float (*c)[4], float (*a)[4], float (*b)[4]) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                float sum = 0.0f;
                int m = 0;
                while (m < 4) {
                    sum += b[m][j] * a[i][m];
                    ++m;
                }
                c[i][j] = sum;
                ++i;
            }
            ++j;
        }
    }

    threed() {
        this->makeidentity(this->m);
        int i = 0;
        while (i < 10) {
            this->makeidentity(this->mstack[i]);
            ++i;
        }
    }
};

struct tg3ext {
    Ctm* ai = nullptr;
    Graphics* myg = nullptr;
    Font myf;

    virtual ~tg3ext() = default;
    void init(Ctm& iai, Graphics& imyg, Font imyf) {
        this->ai = &iai;
        this->myg = &imyg;
        this->myf = imyf;
    }
    virtual void draw(Graphics& g, int x1, int y1, int x2, int y2, const float*) {
        g.drawLine(x1, y1, x2, y2);
    }
};
struct my3 : tg3ext {
    float shw = 2560.0f;
    float shh = 484.2f;
    float cx = this->shw / 2.0f;
    float cy = this->shh / 2.0f;
    threed d3;
    const std::vector<std::vector<int>> shiseido{{0, 561, 73, 2, 493, 40, 386, 22, 333, 243, 2, 276, 484, 91, 471, 0, 380, 1, 14, 367, 2, 89, 441, 220, 462, 278, 229, 2, 335, 0, 501, 19, 569, 59, 1, 561, 73, 10}, {0, 935, 417, 1, 935, 87, 1, 877, 87, 1, 877, 417, 1, 935, 417, 10}, {0, 1750, 417, 1, 1750, 87, 1, 1693, 87, 1, 1693, 417, 1, 1750, 417, 10}, {0, 1644, 112, 1, 1644, 87, 1, 1440, 87, 1, 1382, 87, 1, 1382, 112, 1, 1382, 392, 1, 1382, 417, 1, 1440, 417, 1, 1644, 417, 1, 1644, 392, 1, 1440, 392, 1, 1440, 258, 1, 1597, 258, 1, 1597, 233, 1, 1440, 233, 1, 1440, 112, 1, 1644, 112, 10}, {0, 1869, 87, 1, 1812, 87, 1, 1812, 417, 1, 1869, 417, 2, 1948, 417, 1970, 417, 1970, 417, 2, 2020, 417, 2064, 400, 2091, 372, 2, 2173, 286, 2143, 167, 2070, 118, 2, 2029, 91, 1979, 87, 1869, 87, 1, 1869, 112, 2, 1874, 112, 1888, 112, 1925, 112, 2, 2023, 112, 2079, 140, 2079, 250, 2, 2079, 353, 2026, 392, 1955, 392, 2, 1875, 392, 1869, 392, 1869, 392, 1, 1869, 112, 1, 1869, 87, 10}, {0, 2370, 423, 2, 2286, 423, 2181, 376, 2181, 255, 2, 2181, 135, 2278, 82, 2370, 82, 2, 2462, 82, 2560, 135, 2560, 255, 2, 2560, 376, 2454, 423, 2370, 423, 1, 2370, 400, 2, 2461, 400, 2501, 346, 2501, 257, 2, 2501, 195, 2485, 106, 2370, 106, 2, 2255, 106, 2239, 195, 2239, 257, 2, 2239, 346, 2279, 400, 2370, 400, 1, 2370, 423, 10}, {0, 1110, 402, 2, 1068, 436, 999, 427, 960, 396, 1, 970, 384, 2, 1009, 408, 1062, 429, 1106, 345, 2, 1128, 304, 1149, 189, 1205, 128, 2, 1252, 79, 1308, 70, 1356, 95, 1, 1349, 108, 2, 1300, 87, 1247, 108, 1227, 171, 2, 1190, 291, 1164, 359, 1110, 402, 10}, {0, 761, 87, 1, 761, 233, 1, 584, 233, 1, 584, 87, 1, 526, 87, 1, 526, 417, 1, 584, 417, 1, 584, 258, 1, 761, 258, 1, 761, 417, 1, 818, 417, 1, 818, 87, 1, 761, 87, 10}, {-1}};
    const Image& shisim;

    explicit my3(const Image& im) : shisim(im) {}

    void draw(Graphics& g, int x1, int y1, int x2, int y2, const float* v) override {
        this->ai->push();
        this->ai->translate(x1, y1);
        this->ai->dorender(g, this->shiseido, (float)y2 / this->shh, this->cx, this->cy);
        this->ai->pop();
    }
};

struct mytriangle : tg3ext {
    void draw(Graphics& g, int x1, int y1, int x2, int y2, const float* v) override {
        this->ai->push();
        this->ai->moveto(x1, y1);
        this->ai->lineto(x2, y2);
        this->ai->lineto(x1 - (x2 - x1), y2);
        this->ai->fill(g);
        this->ai->pop();
    }
};

struct mycube : tg3ext {
    threed& d;
    int speed = (int)(sharedRandom.nextFloat() * 10.0) + 5;
    float rota = 0;
    float rotb = 0;
    float rotc = 0;

    explicit mycube(threed& a) : d(a) {}

    void draw(Graphics& g, int x1, int y1, int x2, int y2, const float* v) override {
        float pts[][4]{{1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f, 1.0f}, {1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f, 1.0f}};
        float ptbuf[][4]{{1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, -1.0f, -1.0f, 1.0f}, {-1.0f, 1.0f, -1.0f, 1.0f}, {1.0f, 1.0f, 1.0f, 1.0f}, {1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, -1.0f, 1.0f, 1.0f}, {-1.0f, 1.0f, 1.0f, 1.0f}};
        int faces[][5]{{4, 0, 3, 2, 1}, {4, 4, 5, 6, 7}, {4, 0, 4, 7, 3}, {4, 3, 7, 6, 2}, {4, 2, 6, 5, 1}, {4, 1, 5, 4, 0}};
        this->d.push();
        this->d.translate(x1, y1, 0.0f);
        this->d.scale(y2, y2, y2);
        this->d.rotaterad(v[0], v[1], v[2]);
        float rad = (float)((double)(wallClock % 10000LL) * pi * 2.0) / 10000.0f;
        this->d.rotaterad(rad, 0.0f, 0.0f);
        this->d.xformpts(8, pts, ptbuf);
        this->d.outlinefaces(g, 6, faces, ptbuf);
        this->d.pop();
    }
};

struct myenvelope : tg3ext {
    void draw(Graphics& g, int x1, int y1, int x2, int y2, const float* v) override {
        this->ai->push();
        this->ai->translate(x1, y1);
        this->ai->rotate(15.0f);
        this->ai->translate(-x1, -y1);
        this->ai->moveto(x1 - x2, y1 - y2);
        this->ai->lineto(x1 - x2, y1 + y2);
        this->ai->lineto(x1 + x2, y1 + y2);
        this->ai->lineto(x1 + x2, y1 - y2);
        this->ai->lineto(x1 - x2, y1 - y2);
        this->ai->lineto(x1 - x2, y1 - y2);
        this->ai->lineto(x1, (float)y1 + (float)y2 * 0.25f);
        this->ai->lineto(x1 + x2, y1 - y2);
        this->ai->stroke(g);
        this->ai->pop();
    }
};

struct EdelNode {
    int n = 0;
    bool inusep = false;
    int x = 0, y = 0;
    char c = 'g';
    int nodes[5]{};
    float vext[3]{};

    EdelNode() {
        this->vext[0] = (float)(sharedRandom.nextFloat() * pi);
        this->vext[1] = (float)(sharedRandom.nextFloat() * pi);
        this->vext[2] = (float)(sharedRandom.nextFloat() * pi);
    }

    void addconn(int j) {
        this->nodes[this->n++] = j;
    }

    std::string tostr() {
        std::string s = std::to_string(this->x) + "/" + std::to_string(this->y) + ":" + this->c + ":" + std::to_string(this->n) + "@";
        int i = 0;
        while (i < this->n) {
            s = s + std::to_string(this->nodes[i]) + ",";
            ++i;
        }
        return s;
    }
};

struct PoinsettiaPlant {
    static constexpr int maxnodes = 128;
    EdelNode ff[128];
    int palmx = 0;
    int palmy = 0;
    int sproutx = 0;
    int sprouty = 0;
    int nodedrag = -1;
    int selnode = 0;
    bool prevrender = false;
    int cbw = 0;
    int cbh = 0;
    mycube& cube;
    Color xmasgreen;
    Color xmasrg;
    int ndim = 3;
    int ndim2 = 6;
    int ndimb = 8;
    int hitres = -1;
    int bnode = -1;
    int anode = -1;
    static constexpr int nsnow = 150;
    static constexpr int grassc = 50;
    int snowx[150]{};
    int snowy[150]{};
    int snowh[52]{};
    int snowv[52]{};
    static constexpr int sncolmax = 10;
    int snind = 0;
    Color sncol[10]{};
    Random ran{sharedRandom.nextInt()};
    std::int64_t lastfallt = -1LL;
    std::int64_t curt = 0;

    void clearnodes() {
        int i = 0;
        while (i < 128) {
            this->ff[i].inusep = false;
            ++i;
        }
        this->ff[0].inusep = true;
        this->ff[0].c = (char)103;
        this->ff[0].n = 0;
        this->ff[0].y = this->sprouty;
        this->testnodes();
    }

    PoinsettiaPlant(int x, int y, int w, int h, Color col, Color col2, mycube& cb) : cube(cb) {
        this->cbw = w;
        this->cbh = h;
        this->xmasgreen = col;
        this->xmasrg = col2;
        this->sproutx = x;
        this->sprouty = y;
        int i = 0;
        while (i < 128) {
            this->ff[i].inusep = false;
            ++i;
        }
        this->ff[0].inusep = true;
        this->ff[0].c = (char)103;
        this->ff[0].n = 0;
        this->ff[0].x = x;
        this->ff[0].y = y;
        this->snowinit(w, h);
        this->testnodes();
    }

    void nodehittest(int num, int x, int y) {
        EdelNode& en = this->ff[num];
        if (this->hitres != -1) {
            return;
        }
        int i = 0;
        while (i < en.n) {
            this->nodehittest(en.nodes[i], x, y);
            ++i;
        }
        if (x > en.x - this->ndimb && x < en.x + this->ndimb && y > en.y - this->ndimb && y < en.y + this->ndimb) {
            this->hitres = num;
        }
    }

    int nodehittest(int x, int y) {
        this->hitres = -1;
        this->nodehittest(0, x, y);
        return this->hitres;
    }

    void testnodes() {
    }

    void drawnodesall(Graphics& g, bool mbutton, int mx, int my, const std::vector<Image>& pims, std::int64_t curt, const void* pan) {
        const Image& pim = pims[0];
        const Image& pim2 = pims[1];
        const Image& pim3 = pims[2];
        const Image& pim4 = pims[3];
        this->bnode = -1;
        this->anode = -1;
        this->drawnodes(g, 0, mx, my);
        if (this->bnode >= 0) {
            const EdelNode& en = this->ff[this->bnode];
            g.setColor(Color::gray);
            g.drawRect(en.x - this->ndim - 3, en.y - this->ndim - 3, this->ndim2 + 6, this->ndim2 + 6);
            g.drawImage(pim2, en.x + 8, en.y - 8, pan);
        }
        if (this->selnode == this->anode && this->anode >= 0) {
            bool ycheck;
            const EdelNode& en = this->ff[this->anode];
            if (!this->prevrender) {
                g.setColor(Color::white);
                g.drawRect(en.x - this->ndim - 1, en.y - this->ndim - 1, this->ndim2 + 2, this->ndim2 + 2);
            }
            this->palmx = en.x + 8;
            this->palmy = en.y - 8;
            g.setColor(Color::gray);
            if (!this->prevrender) {
                if (en.c == 'r') {
                    g.fillRect(this->palmx, this->palmy + 1, 16, 16);
                } else {
                    g.fillRect(this->palmx + 16, this->palmy + 1, 16, 16);
                }
            }
            int j = (mx - this->palmx) / 16;
            bool bl = ycheck = my > this->palmy && my < this->palmy + 16;
            if (j >= 0 && j < 5 && mx > this->palmx && ycheck) {
                if (mbutton && j < 4 && !this->prevrender) {
                    g.setColor(Color::darkGray);
                    g.fillRect(this->palmx + 15 * j, this->palmy + 1, 16, 16);
                }
                if (j >= 3) {
                    if (mbutton) {
                        g.setColor(Color::lightGray);
                        g.drawRect(this->palmx + 45 + 8, this->palmy + 1, 15, 15);
                    } else {
                        g.setColor(Color::gray);
                        g.fillRect(this->palmx + 45 + 8, this->palmy + 1, 16, 16);
                    }
                }
            }
            if (this->prevrender && mbutton) {
                if (curt % 300LL > 150LL) {
                    g.drawImage(pim3, this->palmx, this->palmy, pan);
                }
            } else {
                g.drawImage(en.n > 0 ? pim4 : pim, this->palmx, this->palmy, pan);
            }
            if (j >= 0 && j < 3 && mx > this->palmx && ycheck && !mbutton) {
                g.setColor(Color::white);
                g.drawRect(this->palmx + 15 * j, this->palmy + 1, 15, 15);
            }
        }
    }

    void drawnodespickup(Graphics& g, bool mbutton, int mx, int my, std::int64_t curt, const void* pan) {
        this->bnode = -1;
        this->anode = -1;
        this->drawnodes(g, 0, mx, my);
    }

    void snowinit(int w, int h) {
        int i = 0;
        while (i < 150) {
            this->snowx[i] = (int)(this->ran.nextFloat() * (float)w);
            this->snowy[i] = (int)(this->ran.nextFloat() * (float)h);
            ++i;
        }
        i = 0;
        while (i < 50) {
            this->snowh[i] = h - 2;
            this->snowv[i] = i * w / 50;
            ++i;
        }
        this->snowv[i - 1] = this->cbw;
        this->snowh[i] = h;
        this->snowv[i++] = this->cbw;
        this->snowh[i] = h;
        this->snowv[i] = 0;
        i = 0;
        while (i < 10) {
            int val = 200 * i / 9 + 56;
            if (val < 0) {
                val = 0;
            }
            if (val > 255) {
                val = 255;
            }
            this->sncol[i] = Color(val, val, val);
            ++i;
        }
    }

    void snowfall(Graphics& g) {
        if (!this->prevrender) {
            return;
        }
        this->curt = wallClock;
        g.setColor(Color::white);
        this->snind = 0;
        if (this->curt - this->lastfallt > 100LL) {
            this->lastfallt = this->curt;
            int i = 0;
            while (i < 150) {
                this->snind = i % 10;
                g.setColor(this->sncol[this->snind]);
                int x = this->snowx[i];
                int y = this->snowy[i];
                if (++y > this->cbh) {
                    int ind = x * 50 / this->cbw + 1;
                    if (ind < 50 && ind >= 0) {
                        int n = ind;
                        this->snowh[n] = this->snowh[n] - 1;
                        if (this->snowh[ind] < this->cbh - 12) {
                            this->snowh[ind] = this->cbh - 12;
                        }
                    }
                    y = (int)(-this->ran.nextFloat() * 32.0f);
                }
                g.drawLine(x - 3, y, x + 2, y);
                g.drawLine(x - 1, y - 2, x + 1, y + 2);
                g.drawLine(x - 1, y + 2, x + 1, y - 2);
                this->snowy[i] = y;
                ++i;
            }
        } else {
            int i = 0;
            while (i < 150) {
                int x = this->snowx[i];
                int y = this->snowy[i];
                this->snind = i % 10;
                g.setColor(this->sncol[this->snind]);
                g.drawLine(x - 3, y, x + 2, y);
                g.drawLine(x - 1, y - 2, x + 1, y + 2);
                g.drawLine(x - 1, y + 2, x + 1, y - 2);
                ++i;
            }
        }
        g.setColor(Color::white);
        g.fillPolygon(this->snowv, this->snowh, 52);
    }

    void drawnodes(Graphics& g, int num, int mx, int my) {
        EdelNode& en = this->ff[num];
        int i = 0;
        while (i < en.n) {
            EdelNode f = this->ff[en.nodes[i]];
            g.setColor(this->xmasgreen);
            g.drawLine(en.x, en.y, f.x, f.y);
            this->drawnodes(g, en.nodes[i], mx, my);
            ++i;
        }
        g.setColor(this->xmasgreen);
        g.drawLine(this->sproutx, this->sprouty, this->sproutx, this->ff[0].y);
        g.setColor(en.c == 'r' ? Color::red : Color::green);
        if (this->prevrender) {
            if (en.n <= 1) {
                if (en.c == 'r') {
                    g.setColor(this->xmasrg);
                    this->cube.draw(g, en.x, en.y, 6, 6, en.vext);
                    g.setColor(Color::red);
                    this->cube.draw(g, en.x, en.y, 24, 24, en.vext);
                } else {
                    this->cube.draw(g, en.x, en.y, 24, 20, en.vext);
                }
            }
        } else if (en.n <= 1) {
            g.fillRect(en.x - this->ndim + 1, en.y - this->ndim + 1, this->ndim2 + 1 - 2, this->ndim2 + 1 - 2);
        } else {
            g.setColor(Color::gray);
            g.drawRect(en.x - this->ndim + 1, en.y - this->ndim + 1, this->ndim2 + 1 - 2 - 1, this->ndim2 + 1 - 2 - 1);
        }
        if (mx > en.x - this->ndimb && mx < en.x + this->ndimb && my > en.y - this->ndimb && my < en.y + this->ndimb && this->nodedrag == -1) {
            this->bnode = num;
        }
        if (this->selnode == num) {
            this->anode = num;
        }
    }

    void xlatenode(int num, int dx, int dy) {
        EdelNode& en = this->ff[num];
        int i = 0;
        while (i < en.n) {
            this->xlatenode(en.nodes[i], dx, dy);
            ++i;
        }
        en.x += dx;
        en.y += dy;
    }

    void colornode(int num, char c) {
        EdelNode& en = this->ff[num];
        int i = 0;
        while (i < en.n) {
            this->colornode(en.nodes[i], c);
            ++i;
        }
        en.c = c;
    }

    void killnode(int num) {
        this->killnoderecur0(num);
    }

    void killnoderecur0(int num) {
        EdelNode& en = this->ff[num];
        int i = 0;
        while (i < en.n) {
            this->killnoderecur(en.nodes[i]);
            ++i;
        }
        en.n = 0;
    }

    void killnoderecur(int num) {
        EdelNode& en = this->ff[num];
        if (num == 0) {
            return;
        }
        int i = 0;
        while (i < en.n) {
            this->killnoderecur(en.nodes[i]);
            ++i;
        }
        en.inusep = false;
        en.n = 0;
    }

    int getfreenode() {
        int i = 0;
        while (i < 128) {
            if (!this->ff[i].inusep) {
                return i;
            }
            ++i;
        }
        return -1;
    }

    bool grownode(int num) {
        EdelNode& en = this->ff[num];
        if (en.n >= 3) {
            return false;
        }
        int newx = en.x + (int)(56.0 * std::cos((double)(270 + (en.n - 1) * 30) * pi / 180.0));
        int newy = en.y + (int)(56.0 * std::sin((double)(270 + (en.n - 1) * 30) * pi / 180.0));
        int myn = this->getfreenode();
        if (myn == -1) {
            return false;
        }
        en.nodes[en.n++] = myn;
        EdelNode& f = this->ff[myn];
        f.inusep = true;
        f.n = 0;
        f.x = newx;
        f.y = newy;
        f.c = en.c;
        return true;
    }
};

}
