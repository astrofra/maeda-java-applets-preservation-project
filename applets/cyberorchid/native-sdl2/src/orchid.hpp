#pragma once

#include "host.hpp"

#include <algorithm>
#include <array>
#include <cmath>
#include <iostream>
#include <vector>

namespace cyberorchid {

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

// CyberOrchid's Ctm has its own 256-point curve buffer and wrap rule.
struct Ctm {
    float gctm[9]{};
    int cp = 0;
    const int N = 16;
    float ctms[16][9]{};
    int penx = 0, peny = 0;
    int ONEHALF = 32768;
    int xpts[256]{}, ypts[256]{};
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
        if (this->npts >= 256) this->npts = 0;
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
        this->penx = e;
        this->peny = f;
        if (this->npts >= 256) this->npts = 0;
        this->xpts[this->npts] = this->penx;
        this->ypts[this->npts++] = this->peny;
    }

    void lineto(float x, float y) {
        this->penx = this->x(x, y);
        this->peny = this->y(x, y);
        if (this->npts >= 256) this->npts = 0;
        this->xpts[this->npts] = this->penx;
        this->ypts[this->npts++] = this->peny;
    }

    void fill(Graphics& g) {
        this->gr = &g;
        this->gr->fillPolygon(this->xpts, this->ypts, this->npts);
        this->npts = 0;
    }

    void stroke(Graphics& g) {
        this->gr = &g;
        this->gr->drawPolygon(this->xpts, this->ypts, this->npts);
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
        if (this->npts >= 256) this->npts = 0;
        this->xpts[this->npts] = this->penx;
        this->ypts[this->npts++] = this->peny;
        if (this->npts == 256) {
            this->npts = 0;
        }
        if ((dx = (x1234 < x4 ? x4 - x1234 : x1234 - x4) >> 16) + (dy = (y1234 < y4 ? y4 - y1234 : y1234 - y4) >> 16) > 10) {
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

    Ctm() {
    }
};

struct Orchid {
    int TreeWidth = 0, TreeHeight = 0, TreeCurve = 0;
    float starscale = 0.0f;
    int PentaX[15]{}, PentaY[15]{};
    std::string sendResultString = "There is no result string.";
    bool sendResult = false;
    Ctm ctm;
    Graphics* gr = nullptr;
    std::string to = "user@shiseido.co.jp";
    Date senddate{0};
    std::uint64_t seed;
    Random ran;
    float brightscale = 1.0f;
    float mydegoff = 0.0f;
    bool fhdrawrecentp = false;
    float myhue = 0.0f, myshape = 1.0f;
    int mailType = 0, msgTyp = 0;
    std::string ta = "Message goes here.";
    int msgPpos = 0;
    float msgXs[2048]{}, msgYs[2048]{};
    int varnum = 0;
    float bkgndcolorval = 0.0f;
    float relorchscale = 0.5f;
    float maxorcharrx = 0.12222222f, maxorcharry = 0.12222222f;
    float maxorchcloud = 0.0f;
    float cloudxpts[100]{}, cloudypts[100]{}, cloudsc[100]{};
    int cloudlen = 0;
    float heartbasescale = 0.5f, heartelementscale = 0.5f;
    float scbasescale = 0.5f, scmaxscale = 0.5f, rotbasescale = 0.5f, rotmaxscale = 0.5f;
    float fhxpts[256]{}, fhypts[256]{};
    int fhcount = 0;
    float fhbasescale = 0.5f, fhtreescale = 0.5f;
    float TreeWidthScale = 0.0f;
    float frotcount = 0.0f, frotscale = 0.5f, frotorient = 0.0f;

    Orchid(std::int64_t nt, bool deterministic) : seed(deterministic ? 0 : std::uint64_t(nt)), ran(seed) {
        this->ctm.init();
        this->internalInit(nt);
    }
    void internalInit(std::int64_t nt) {
        this->setVariation(1);
        Date dt(nt);
        int dayone = 1;
        Date dd = Date(dt.getYear(), 11, 1);
        if (dd.getDate() == 2) {
            dayone = 0;
        }
        this->senddate = Date(dt.getYear(), dt.getMonth(), dt.getDate() + dayone);
        this->sendResultString = "There is no result string.";
        this->sendResult = false;
        this->brightscale = 1.0f;
        this->mydegoff = 0.0f;
        this->fhdrawrecentp = false;
        this->myhue = 0.0f;
        this->myshape = 1.0f;
        this->to = "user@shiseido.co.jp";
        this->mailType = 0;
        this->msgTyp = 0;
        this->ta = "Message goes here.";
        this->msgPpos = 0;
        this->setVariation(1);
        this->generateCLOUD(0.0f);
        this->varnum = 1;
        this->bkgndcolorval = 0.0f;
        this->relorchscale = 0.5f;
        this->maxorcharrx = 0.12222222f;
        this->maxorcharry = 0.12222222f;
        this->maxorchcloud = 0.0f;
        this->heartbasescale = 0.5f;
        this->heartelementscale = 0.5f;
        this->scbasescale = 0.5f;
        this->scmaxscale = 0.5f;
        this->rotbasescale = 0.5f;
        this->rotmaxscale = 0.5f;
        this->fhcount = 0;
        this->fhbasescale = 0.5f;
        this->fhtreescale = 0.5f;
        this->frotcount = 0.0f;
        this->frotscale = 0.5f;
        this->frotorient = 0.0f;
    }

    std::string getSendDate() {
        if (this->senddate.millis != 0) {
            return (std::to_string(this->senddate.getYear())) + "." + std::to_string(this->senddate.getMonth() + 1) + "." + std::to_string(this->senddate.getDate());
        }
        return "0.0.0";
    }

    void setHue(float h) {
        this->myhue = h;
    }

    void setShape(float s) {
        this->myshape = s;
    }

    void setBkgndColorVal(float s) {
        this->bkgndcolorval = s;
    }

    void messageAddStroke(const int* xs, const int* ys, float w, float h, int npts) {
        if (this->msgPpos + npts + 1 <= 2048) {
            this->msgXs[this->msgPpos++] = npts;
            int i = 0;
            while (i < npts) {
                this->msgXs[this->msgPpos] = (float)xs[i] / w;
                this->msgYs[this->msgPpos++] = (float)ys[i] / h;
                ++i;
            }
        }
    }

    void messageDrawStrokes(Graphics& g, int x, int y, int w, int h) {
        int i = 0;
        g.setColor(Color::black);
        while (i < this->msgPpos) {
            int j = 0;
            int maxj = (int)this->msgXs[i++];
            if (maxj < 1 || i + maxj > this->msgPpos) break;
            int xx = x + (int)((float)w * this->msgXs[i]);
            int yy = y + (int)((float)h * this->msgYs[i++]);
            j = 1;
            while (j < maxj) {
                int xx2 = x + (int)((float)w * this->msgXs[i]);
                int yy2 = y + (int)((float)h * this->msgYs[i++]);
                g.drawLine(xx, yy, xx2, yy2);
                xx = xx2;
                yy = yy2;
                ++j;
            }
        }
    }

    void messageClearStrokes() {
        this->msgPpos = 0;
    }

    std::string getMessage() {
        return this->ta;
    }

    std::string getAddressee() {
        return this->to;
    }

    int getMessageType() {
        return this->msgTyp;
    }

    int getMailType() {
        return this->mailType;
    }

    void setVariation(int v) {
        this->varnum = v;
    }

    int getVariation() {
        return this->varnum;
    }

    int numVariations() {
        return 7;
    }

    void drawVariation(Graphics& g, int vary, int x, int y, int width, int height, float s, bool previewp) {
        switch (vary) {
            case 1: {
                this->drawVariationPLAIN(g, x, y, width, height, s, previewp);
                break;
            }
            case 2: {
                this->drawVariationARRAY(g, x, y, width, height, s, previewp);
                break;
            }
            case 3: {
                this->drawVariationCLOUD(g, x, y, width, height, s, previewp);
                break;
            }
            case 5: {
                this->drawVariationBURST(g, x, y, width, height, s, previewp);
                break;
            }
            case 6: {
                this->drawVariationSWIRL(g, x, y, width, height, s, previewp);
                break;
            }
            case 4: {
                this->drawVariationROT(g, x, y, width, height, s, previewp);
                break;
            }
            case 7: {
                this->drawVariationTREE(g, x, y, width, height, s, previewp);
                break;
            }
            default: {
                this->drawVariationPLAIN(g, x, y, width, height, s, previewp);
            }
        }
    }

    void drawCenteredVanilla(Graphics& g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this->ctm.push();
        this->ctm.translate(x + width / 2, y + height / 2);
        this->gr = &g;
        this->drawOrchidInternal(g, basesc * s, this->myshape, true, true);
        this->ctm.pop();
    }

    void drawCenteredVanillaStroke(Graphics& g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this->ctm.push();
        this->ctm.translate(x + width / 2, y + height / 2);
        this->gr = &g;
        this->drawOrchidInternal(g, basesc, this->myshape, false, true);
        this->ctm.pop();
    }

    void drawCenteredVanillaSkeleton(Graphics& g, int x, int y, int width, int height, float s) {
        float basesc = (float)width / 1480.0f;
        this->ctm.push();
        this->ctm.translate(x + width / 2, y + height / 2);
        this->gr = &g;
        this->drawOrchidInternal(g, basesc, this->myshape, false, false);
        this->ctm.pop();
    }

    void setbkgd(Graphics& g) {
        if ((double)this->bkgndcolorval <= 0.5) {
            float v = this->bkgndcolorval * 2.0f;
            g.setColor(Color(int(v * 255 + 0.5f), int(v * 255 + 0.5f), int(v * 255 + 0.5f)));
        } else {
            float v = (this->bkgndcolorval - 0.5f) * 2.0f;
            if (v > 1.0f) {
                v = 1.0f;
            }
            g.setColor(Color::getHSBColor(v, 1.0f, 1.0f));
        }
    }

    void drawVariationPLAIN(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        float basesc = (float)height / 1050.0f;
        this->ctm.push();
        this->ctm.translate((float)x + (float)width / 2.0f, (float)y + (float)height / 2.0f);
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        this->drawOrchid2(g, basesc * this->relorchscale * 2.0f, this->myshape);
        this->ctm.pop();
    }

    void drawVariationROT(Graphics& g, int inx, int iny, int width, int height, float s, bool previewp) {
        float basesc = (float)height / 1050.0f;
        int ox = inx + width / 2;
        int oy = iny + height / 2;
        float hsc = basesc * this->frotscale;
        float rd = 360.0f * this->frotorient;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(inx, iny, width, height);
        this->ctm.push();
        this->ctm.translate(ox, oy);
        int n = (int)std::floor(this->frotcount * 9.0f) + 1;
        if (n >= 10) {
            n = 9;
        }
        int i = 0;
        while (i < n) {
            float v = (float)i * 360.0f / (float)n;
            this->ctm.push();
            float rr = rd + v;
            this->mydegoff = rd;
            this->ctm.rotate(rr);
            this->ctm.translate(height / 4, 0.0f);
            this->drawOrchid2stroke(g, hsc, this->myshape);
            this->ctm.pop();
            ++i;
        }
        this->ctm.pop();
        this->mydegoff = 0.0f;
    }

    void drawVariationHEART(Graphics& g, int inx, int iny, int width, int height, float s, bool previewp) {
        float y1;
        float x1;
        float basesc = (float)height / 1050.0f;
        int ox = inx + width / 2;
        int oy = iny + height / 2 - height / 16;
        int r = (int)((float)height / 3.0f * this->heartbasescale);
        double theta = 0.7853981633974483;
        double theta2 = 0.19634954084936207;
        float st = (float)std::sin(theta);
        float x = (float)r * st;
        float a = (float)r + x;
        float hsc = basesc * 0.1f * this->heartelementscale;
        float step = (float)r * (float)theta2 * 2.0f;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(inx, iny, width, height);
        g.setColor(Color::red);
        this->drawOrchidAt(g, ox, oy + (int)(x / 2.0f + a), hsc, this->myshape, true);
        this->drawOrchidAt(g, (int)((float)ox - a), (int)((float)oy + x / 2.0f), hsc, this->myshape, true);
        this->drawOrchidAt(g, (int)((float)ox + a), (int)((float)oy + x / 2.0f), hsc, this->myshape, true);
        int i = -12;
        while (i < 8) {
            x1 = (float)((double)r * std::sin((double)i * theta2));
            y1 = (float)((double)r * std::cos((double)i * theta2));
            this->drawOrchidAt(g, (int)((float)(ox + r) - x1), (int)((float)oy - x / 2.0f - y1), hsc, this->myshape, true);
            i += 2;
        }
        i = -8;
        while (i < 12) {
            x1 = (float)((double)r * std::sin((double)i * theta2));
            y1 = (float)((double)r * std::cos((double)i * theta2));
            this->drawOrchidAt(g, (int)((float)(ox - r) - x1), (int)((float)oy - x / 2.0f - y1), hsc, this->myshape, true);
            i += 2;
        }
        float d = 0.0f;
        while (step > 0.0f && d < a) {
            this->drawOrchidAt(g, ox - (int)d, (int)((float)oy + a + x / 2.0f - d), hsc, this->myshape, true);
            this->drawOrchidAt(g, ox + (int)d, (int)((float)oy + a + x / 2.0f - d), hsc, this->myshape, true);
            d += step * st;
        }
    }

    void drawVariationFREEHAND(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        int i;
        float basesc = (float)height / 1050.0f;
        float hsc = basesc * this->fhbasescale * 0.2f;
        this->ctm.push();
        this->ctm.translate(x, y);
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        if (this->fhdrawrecentp) {
            i = this->fhcount - 1;
        } else {
            g.fillRect(x, y, width, height);
            i = 0;
        }
        while (i < this->fhcount) {
            this->drawOrchidAt(g, (int)((float)width * this->fhxpts[i]), (int)((float)height * this->fhypts[i]), hsc, this->myshape, true);
            ++i;
        }
        this->fhdrawrecentp = false;
        this->ctm.pop();
    }

    void getPentagon(Point Top, int size) {
        int hentmp;
        double a36 = 0.6283185307179586;
        double a54 = 0.9424777960769379;
        double a72 = 1.2566370614359172;
        int hen = (int)((double)size / (2.0 * std::sin(a54)));
        this->PentaX[0] = Top.x;
        this->PentaY[0] = Top.y;
        int tmp = (int)((double)hen * std::sin(a54));
        this->PentaX[2] = this->PentaX[0] - tmp;
        this->PentaY[2] = this->PentaY[0] + (int)((double)hen * std::cos(a54));
        this->PentaX[8] = this->PentaX[0] + tmp;
        this->PentaY[8] = this->PentaY[2];
        tmp = hen / 2;
        this->PentaX[4] = this->PentaX[0] - tmp;
        this->PentaY[4] = this->PentaY[0] + (int)((double)(hen * 2) * std::sin(a54) * std::sin(a72));
        this->PentaX[6] = this->PentaX[0] + tmp;
        this->PentaY[6] = this->PentaY[4];
        tmp = (int)((double)(2 * hen) * std::sin(a54) * std::cos(a72) * std::tan(a36));
        this->PentaX[5] = this->PentaX[0];
        this->PentaY[5] = this->PentaY[4] - tmp;
        hen = hentmp = (int)((double)size - 2.0 * std::sqrt((double)(hen * hen / 4) + (double)(tmp * tmp)));
        tmp = (int)((double)hen * std::sin(a54));
        this->PentaX[3] = this->PentaX[5] - tmp;
        this->PentaY[3] = this->PentaY[5] - (int)((double)hen * std::cos(a54));
        this->PentaX[7] = this->PentaX[5] + tmp;
        this->PentaY[7] = this->PentaY[3];
        tmp = (int)((double)(2 * hen) * std::sin(a54) * std::cos(a72));
        this->PentaX[1] = this->PentaX[5] - tmp;
        this->PentaY[1] = this->PentaY[5] - (int)((double)(hen * 2) * std::sin(a54) * std::sin(a72));
        this->PentaX[9] = this->PentaX[5] + tmp;
        this->PentaY[9] = this->PentaY[1];
    }

    void init() {
        this->TreeWidth = 0;
        this->TreeHeight = 0;
        this->starscale = 0.5f;
    }

    void drawTree(Graphics& g, int x, int y, int width, int height, Color BGColor) {
        Point Center = Point(x + width / 2, y + height / 2);
        Point Top = Point(Center.x, y + height / 20);
        float TreeHue = 0.3f;
        Color HachiColor = Color(90, 30, 10);
        Color StarColor = Color(255, 255, 0);
        int hw = width / 30 + this->TreeWidth / 20;
        g.setColor(HachiColor);
        g.fillRect(Center.x - hw / 2, y + height * 3 / 4, hw, height / 4);
        g.setColor(BGColor);
        g.fillArc(Center.x - this->TreeWidth / 2, y - this->TreeHeight / 2 + height / 10, this->TreeWidth, this->TreeHeight, 240, 60);
        int j = 0;
        while (j <= 5) {
            if (j == 5) {
                g.setColor(Color::getHSBColor(TreeHue, 1.0f, 0.8f));
            } else {
                g.setColor(Color::getHSBColor(TreeHue, 1.0f, 0.4f + 0.15f * (float)j));
            }
            int i = 1;
            while (i <= 20) {
                int tw = (int)((double)this->TreeWidth * 0.05 * (double)i);
                int th = (int)((double)this->TreeHeight * 0.05 * (double)i);
                g.drawArc(Center.x - tw / 2, y - th / 2 + height / 10, tw, th, 240 + 10 * j, 10);
                ++i;
            }
            ++j;
        }
        g.setColor(StarColor);
        this->getPentagon(Top, height / 8);
        g.fillPolygon(this->PentaX, this->PentaY, 10);
    }

    void drawVariationTREE(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        int i;
        float basesc = (float)height / 1050.0f;
        float hsc = basesc * this->fhbasescale * 0.2f;
        Color BGColor = Color(0, 0, 0);
        float OrignalScale = 0.7f;
        this->ctm.push();
        this->ctm.translate(x, y);
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        if (this->fhdrawrecentp) {
            i = this->fhcount - 1;
        } else {
            g.fillRect(x, y, width, height);
            i = 0;
        }
        BGColor = g.getColor();
        this->TreeWidth = (int)((float)width * (this->fhtreescale + OrignalScale));
        this->TreeHeight = (int)((double)height * 1.6);
        this->drawTree(g, x, y, width, height, BGColor);
        this->TreeWidthScale = this->fhtreescale * 0.9f + 0.55f;
        i = 0;
        while (i < this->fhcount) {
            this->drawOrchidAt(g, (int)((float)width * (0.5f + (this->fhxpts[i] - 0.5f) * this->TreeWidthScale)), (int)((float)height * this->fhypts[i]), hsc, this->myshape, true);
            ++i;
        }
        this->fhdrawrecentp = false;
        this->ctm.pop();
        if (this->fhcount == 0 && !previewp && height > 200) {
            std::string title = "Click anywhere ...";
            g.setColor(Color::white);
            Font f = Font("System", 1, 12);
            g.setFont(f);
            g.drawString(title, x + width / 2 - g.getFontMetrics().stringWidth(title) / 2, y + height / 2 + 4);
        }
    }

    void drawVariationARRAY(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        float basesc = (float)height / 1050.0f;
        int nx = (int)(this->maxorcharrx * 9.0f) + 1;
        int ny = (int)(this->maxorcharry * 9.0f) + 1;
        float marg = 0.05f;
        float sc = nx > ny ? 1.0f / (float)nx : 1.0f / (float)ny;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float w = ((float)width - (float)height * marg * 2.0f) * sc;
        float h = ((float)height - (float)height * marg * 2.0f) * sc;
        float ox = ((float)width - w * (float)nx) / 2.0f + (float)x;
        float oy = ((float)height - h * (float)ny) / 2.0f + (float)y;
        int j = 0;
        while (j < ny) {
            int i = 0;
            while (i < nx) {
                this->ctm.push();
                this->ctm.translate(ox + (float)i * w + w / 2.0f, oy + (float)j * h + h / 2.0f);
                this->drawOrchid2(g, basesc * sc, this->myshape);
                this->ctm.pop();
                ++i;
            }
            ++j;
        }
    }

    void drawVariationSWIRL(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        int maxi = previewp ? 10 : 30;
        float basesc = (float)height / 1050.0f;
        float basesizesc = 0.2f;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float ystart = basesc * basesizesc * 95.0f + 0.5f * this->rotbasescale;
        int i = 0;
        while (i < maxi) {
            float ss = (float)(maxi - 1 - i) * this->rotmaxscale / (float)maxi * 2.0f + basesizesc + 0.5f * this->rotbasescale;
            this->ctm.push();
            this->ctm.translate(x + width / 2, y + height / 2);
            this->ctm.translate(0.0f, (float)height * 0.05f);
            this->gr = &g;
            float yval = ss * basesc * 95.0f;
            this->ctm.translate(0.0f, ystart - yval);
            this->mydegoff = (float)(maxi - 1 - i) * 360.0f / (float)(maxi - 1);
            if (i == maxi - 1) {
                this->drawOrchid2(*this->gr, basesc * ss, this->myshape);
            } else {
                this->brightscale = (float)i / (float)(maxi - 1);
                this->drawOrchid2stroke(*this->gr, basesc * ss, this->myshape);
                this->brightscale = 1.0f;
            }
            this->ctm.pop();
            this->mydegoff = 0.0f;
            ++i;
        }
    }

    void drawVariationBURST(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        int maxi = previewp ? 5 : 20;
        float basesc = (float)height / 1050.0f;
        float basesizesc = 0.2f;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        float ystart = basesc * basesizesc * 95.0f + 0.5f * this->scbasescale;
        int i = 0;
        while (i < maxi) {
            float ss = (float)(maxi - 1 - i) * this->scmaxscale / (float)maxi * 2.0f + basesizesc + 0.5f * this->scbasescale;
            this->ctm.push();
            this->ctm.translate(x + width / 2, y + height / 2);
            this->gr = &g;
            float yval = ss * basesc * 95.0f;
            this->ctm.translate(0.0f, ystart - yval);
            this->ctm.translate(0.0f, (float)height * 0.05f);
            this->brightscale = (float)i / (float)(maxi - 1);
            this->drawOrchid2(*this->gr, basesc * ss, this->myshape);
            this->ctm.pop();
            this->mydegoff = 0.0f;
            ++i;
        }
        this->brightscale = 1.0f;
    }

    void generateCLOUD(float v) {
        this->maxorchcloud = v;
        this->cloudlen = 10 + (int)(this->maxorchcloud * (float)(100 - 10));
        int i = 0;
        while (i < this->cloudlen) {
            this->cloudxpts[i] = this->ran.nextFloat();
            this->cloudypts[i] = this->ran.nextFloat();
            this->cloudsc[i] = this->ran.nextFloat();
            ++i;
        }
    }

    void drawVariationCLOUD(Graphics& g, int x, int y, int width, int height, float s, bool previewp) {
        Random ran(this->seed++);
        float basesc = (float)height / 1050.0f;
        this->ctm.push();
        this->gr = &g;
        if (previewp) {
            g.setColor(Color::black);
        } else {
            this->setbkgd(g);
        }
        g.fillRect(x, y, width, height);
        int i = 0;
        while (i < this->cloudlen) {
            this->ctm.push();
            int ranx = (int)(this->cloudxpts[i] * (float)width);
            int rany = (int)(this->cloudypts[i] * (float)height);
            float sss = this->cloudsc[i] * 0.1f + 0.1f;
            this->ctm.translate(ranx + x, rany + y);
            this->drawOrchid2(*this->gr, basesc * sss, this->myshape);
            this->ctm.pop();
            ++i;
        }
        this->ctm.pop();
    }

    void drawOrchid2stroke(Graphics& g, float sc, float shapesc) {
        this->drawOrchidInternal(g, sc, shapesc, false, true);
    }

    void drawOrchid2(Graphics& g, float sc, float shapesc) {
        this->drawOrchidInternal(g, sc, shapesc, true, true);
    }

    void drawOrchidAt(Graphics& g, int x, int y, float sc, float shapesc, bool fillp) {
        this->ctm.push();
        this->ctm.translate(x, y);
        this->drawOrchidInternal(g, sc, shapesc, fillp, true);
        this->ctm.pop();
    }

    void drawOrchidAtRot(Graphics& g, int x, int y, float sc, float shapesc, bool fillp, float rot) {
        this->ctm.push();
        this->ctm.translate(x, y);
        this->ctm.rotate(rot);
        this->drawOrchidInternal(g, sc, shapesc, fillp, true);
        this->ctm.pop();
    }

    void orchidfocuspush(float deg, float sc, float shapesc) {
        this->ctm.push();
        this->ctm.translate(0.0f, sc * 95.0f);
        this->ctm.scale(sc, sc);
        this->ctm.rotate(deg + this->mydegoff);
        this->ctm.scale(shapesc, 1.0f);
        this->ctm.translate(-740.0f, -620.0f);
    }

    void drawOrchidInternal(Graphics& g, float sc, float shapesc, bool fillp, bool colorp) {
        this->gr = &g;
        this->ctm.push();
        if (colorp) {
            this->gr->setColor(Color::getHSBColor(this->myhue, 1.0f, 0.8f * this->brightscale));
        }
        this->orchidfocuspush(138.4f, sc, shapesc);
        this->ctm.moveto(718.0f, 616.0f);
        this->ctm.curveto(649.0f, 570.0f, 563.0f, 446.0f, 573.0f, 329.0f);
        this->ctm.curveto(582.0f, 217.0f, 655.0f, 157.0f, 707.0f, 162.0f);
        this->ctm.curveto(741.0f, 165.0f, 814.0f, 216.0f, 834.0f, 322.0f);
        this->ctm.curveto(857.0f, 444.0f, 793.0f, 567.0f, 749.0f, 617.0f);
        this->ctm.lineto(718.0f, 616.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        this->orchidfocuspush(-138.4f, sc, shapesc);
        this->ctm.moveto(758.0f, 615.0f);
        this->ctm.curveto(827.0f, 569.0f, 913.0f, 445.0f, 904.0f, 328.0f);
        this->ctm.curveto(895.0f, 216.0f, 821.0f, 156.0f, 769.0f, 161.0f);
        this->ctm.curveto(735.0f, 164.0f, 662.0f, 215.0f, 642.0f, 321.0f);
        this->ctm.curveto(620.0f, 443.0f, 683.0f, 566.0f, 727.0f, 616.0f);
        this->ctm.lineto(758.0f, 615.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        this->orchidfocuspush(0.0f, sc, shapesc);
        this->ctm.moveto(768.0f, 608.0f);
        this->ctm.curveto(851.0f, 543.0f, 956.0f, 353.0f, 910.0f, 231.0f);
        this->ctm.curveto(873.0f, 131.0f, 799.0f, 96.0f, 737.0f, 96.0f);
        this->ctm.curveto(675.0f, 96.0f, 601.0f, 131.0f, 563.0f, 231.0f);
        this->ctm.curveto(517.0f, 353.0f, 622.0f, 543.0f, 706.0f, 608.0f);
        this->ctm.lineto(768.0f, 608.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        if (colorp) {
            this->gr->setColor(Color::getHSBColor(this->myhue, 1.0f, this->brightscale));
        }
        this->orchidfocuspush(-78.6f, sc, shapesc);
        this->ctm.moveto(749.0f, 596.0f);
        this->ctm.curveto(766.0f, 538.0f, 834.0f, 525.0f, 865.0f, 538.0f);
        this->ctm.curveto(918.0f, 559.0f, 1045.0f, 557.0f, 1059.0f, 437.0f);
        this->ctm.curveto(1081.0f, 235.0f, 875.0f, 78.0f, 723.0f, 91.0f);
        this->ctm.curveto(510.0f, 109.0f, 398.0f, 325.0f, 451.0f, 485.0f);
        this->ctm.curveto(480.0f, 575.0f, 551.0f, 585.0f, 613.0f, 552.0f);
        this->ctm.curveto(674.0f, 520.0f, 714.0f, 543.0f, 720.0f, 592.0f);
        this->ctm.lineto(749.0f, 596.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        this->orchidfocuspush(78.6f, sc, shapesc);
        this->ctm.moveto(725.0f, 598.0f);
        this->ctm.curveto(709.0f, 539.0f, 641.0f, 527.0f, 610.0f, 539.0f);
        this->ctm.curveto(557.0f, 561.0f, 430.0f, 558.0f, 416.0f, 438.0f);
        this->ctm.curveto(393.0f, 237.0f, 599.0f, 80.0f, 752.0f, 93.0f);
        this->ctm.curveto(965.0f, 111.0f, 1077.0f, 326.0f, 1024.0f, 487.0f);
        this->ctm.curveto(994.0f, 576.0f, 924.0f, 587.0f, 862.0f, 554.0f);
        this->ctm.curveto(801.0f, 522.0f, 761.0f, 544.0f, 754.0f, 594.0f);
        this->ctm.lineto(725.0f, 598.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        if (colorp) {
            this->gr->setColor(Color::getHSBColor(this->myhue, 1.0f, 0.6f * this->brightscale));
        }
        this->orchidfocuspush(180.0f, sc, shapesc);
        this->ctm.moveto(763.0f, 589.0f);
        this->ctm.lineto(712.0f, 589.0f);
        this->ctm.curveto(731.0f, 548.0f, 725.0f, 529.0f, 708.0f, 498.0f);
        this->ctm.curveto(666.0f, 426.0f, 654.0f, 310.0f, 738.0f, 310.0f);
        this->ctm.curveto(822.0f, 310.0f, 810.0f, 426.0f, 769.0f, 498.0f);
        this->ctm.curveto(751.0f, 529.0f, 746.0f, 548.0f, 764.0f, 589.0f);
        this->ctm.lineto(714.0f, 589.0f);
        if (fillp) {
            this->ctm.fill(*this->gr);
        } else {
            this->ctm.stroke(*this->gr);
        }
        this->ctm.pop();
        if (colorp) {
            this->gr->setColor(Color::getHSBColor(this->myhue, 1.0f, 0.5f * this->brightscale));
        }
        this->orchidfocuspush(0.0f, sc, 1.0f);
        this->ctm.moveto(740.0f, 669.0f);
        this->ctm.curveto(766.0f, 669.0f, 787.0f, 647.0f, 787.0f, 620.0f);
        this->ctm.curveto(787.0f, 593.0f, 766.0f, 571.0f, 740.0f, 571.0f);
        this->ctm.curveto(714.0f, 571.0f, 693.0f, 593.0f, 693.0f, 620.0f);
        this->ctm.curveto(693.0f, 647.0f, 714.0f, 669.0f, 740.0f, 669.0f);
        this->ctm.fill(*this->gr);
        if (colorp) {
            this->gr->setColor(Color::getHSBColor(this->myhue, 0.25f, 0.75f * this->brightscale));
        }
        this->ctm.moveto(759.0f, 613.0f);
        this->ctm.curveto(763.0f, 613.0f, 766.0f, 610.0f, 766.0f, 606.0f);
        this->ctm.curveto(766.0f, 601.0f, 763.0f, 598.0f, 759.0f, 598.0f);
        this->ctm.curveto(755.0f, 598.0f, 751.0f, 601.0f, 751.0f, 606.0f);
        this->ctm.curveto(751.0f, 610.0f, 755.0f, 613.0f, 759.0f, 613.0f);
        this->ctm.fill(*this->gr);
        this->ctm.pop();
        this->ctm.pop();
    }

};

}
