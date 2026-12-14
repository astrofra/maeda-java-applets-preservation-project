// Sony Online's decoded image and vector tables are authored data in sony3panel.
#include "host.hpp"
#include <cmath>
#include <cstring>
#include <iostream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;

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

class IdlePanel4 : public Artwork {
protected:
    const int cbw = 400, cbh = 400, cbx = 200, cby = 200;
    const int sleep = 10;
    int mx = 0, my = 0;
    bool mbutton = false;
    double calcval1(std::int64_t dt, std::int64_t idur, int imotiontype) {
        double bot;
        double top;
        bool tostartp = false;
        if (dt >= idur) {
            return 1.0;
        }
        if (dt < 0LL) {
            return 0.0;
        }
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = dt * dt;
                bot = idur * idur;
                tostartp = true;
                break;
            }
            case 3: {
                top = dt * dt;
                bot = idur * idur;
                break;
            }
            case 4: {
                dt = idur - dt;
                top = dt * dt * dt;
                bot = idur * idur * idur;
                tostartp = true;
                break;
            }
            case 5: {
                top = dt * dt * dt;
                bot = idur * idur * idur;
                break;
            }
            default: {
                top = dt;
                bot = idur;
            }
        }
        if (tostartp) {
            return 1.0 - top / bot;
        }
        return top / bot;
    }

    double calcval2(std::int64_t dt, std::int64_t idur, int imotiontype) {
        double bot;
        double top;
        bool tostartp = false;
        if (dt >= idur) {
            return 0.0;
        }
        if (dt < 0LL) {
            return 0.0;
        }
        if ((idur /= 2LL) >= dt) {
            double bot2;
            double top2;
            switch (imotiontype) {
                case 2: {
                    dt = idur - dt;
                    top2 = dt * dt;
                    bot2 = idur * idur;
                    tostartp = true;
                    break;
                }
                case 3: {
                    top2 = dt * dt;
                    bot2 = idur * idur;
                    break;
                }
                case 4: {
                    dt = idur - dt;
                    top2 = dt * dt * dt;
                    bot2 = idur * idur * idur;
                    tostartp = true;
                    break;
                }
                case 5: {
                    top2 = dt * dt * dt;
                    bot2 = idur * idur * idur;
                    break;
                }
                default: {
                    top2 = dt;
                    bot2 = idur;
                }
            }
            if (tostartp) {
                return 1.0 - top2 / bot2;
            }
            return top2 / bot2;
        }
        dt -= idur;
        switch (imotiontype) {
            case 2: {
                dt = idur - dt;
                top = dt * dt;
                bot = idur * idur;
                tostartp = true;
                break;
            }
            case 3: {
                top = dt * dt;
                bot = idur * idur;
                break;
            }
            case 4: {
                dt = idur - dt;
                top = dt * dt * dt;
                bot = idur * idur * idur;
                tostartp = true;
                break;
            }
            case 5: {
                top = dt * dt * dt;
                bot = idur * idur * idur;
                break;
            }
            default: {
                top = dt;
                bot = idur;
            }
        }
        if (tostartp) {
            return top / bot;
        }
        return 1.0 - top / bot;
    }

    void fr(Graphics& g, Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    void frr(Graphics& g, Rectangle r) {
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }

    void pr(Graphics& g, Rectangle r) {
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    void prr(Graphics& g, Rectangle r) {
        g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    }

    void br(Graphics& g, Rectangle r) {
        g.drawRect(r.x, r.y, r.width, r.height);
        g.drawLine(r.x, r.y, r.x + r.width, r.y + r.height);
        g.drawLine(r.x, r.y + r.height, r.x + r.width, r.y);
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

    void fb(Graphics& g) {
        g.setColor(Color::black);
    }

    void fw(Graphics& g) {
        g.setColor(Color::white);
    }

    void fgr(Graphics& g) {
        g.setColor(Color::gray);
    }

    void fred(Graphics& g) {
        g.setColor(Color::red);
    }

    void fgrn(Graphics& g) {
        g.setColor(Color::green);
    }

    void fcyn(Graphics& g) {
        g.setColor(Color::cyan);
    }

    void fdkgr(Graphics& g) {
        g.setColor(Color::darkGray);
    }

    void fltgr(Graphics& g) {
        g.setColor(Color::lightGray);
    }

    void sp(std::string s) {
        std::clog << s << '\n';
    }

};

class sony3panel : public IdlePanel4 {
    Ctm ai;
    Image sonyim{nullptr, SDL_FreeSurface};
    Image sonyim20{nullptr, SDL_FreeSurface};
    int sonyimw = 200;
    int sonyimh = 40;
    Color flashc;
    std::vector<std::vector<int>> sony36by10{
        {36, 10},
        {-36, 0, -999},
        {-36, 0, -999},
        {36, 0, 0, 0, 32, 74, 74, 34, 11, 7, 0, 0, 8, 60, 80, 59, 7, 0, 3, 20, 13, 2, 0, 5, 19, 14, 16, 13, 17, 12, 12, 1, 13, 13, 21, 3, 0, -999},
        {36, 0, 3, 122, 203, 145, 143, 169, 213, 61, 0, 71, 207, 185, 151, 193, 208, 57, 14, 162, 229, 192, 33, 20, 173, 216, 116, 88, 201, 232, 157, 0, 138, 231, 155, 17, 0, -999},
        {34, 0, 16, 255, 192, 79, 56, 44, 136, 43, 31, 248, 182, 6, 0, 12, 196, 232, 13, 37, 239, 251, 221, 43, 53, 208, 12, 3, 54, 237, 211, 41, 189, 150, 8, -2, 0, -999},
        {5, 0, 3, 121, 227, 252, -2, 255, 5, 186, 33, 80, 255, 91, -3, 0, 11, 96, 255, 60, 28, 202, 71, 229, 231, 121, 201, 8, -2, 0, 4, 62, 240, 238, 162, -4, 0, -999},
        {12, 0, 5, 127, 50, 36, 69, 116, 255, 141, 40, 255, 151, -3, 0, 11, 161, 250, 23, 25, 212, 0, 40, 215, 255, 212, 7, -3, 0, 3, 135, 255, 6, -4, 0, -999},
        {26, 0, 4, 205, 194, 116, 95, 124, 225, 77, 0, 118, 231, 148, 109, 159, 233, 103, 6, 137, 229, 112, 0, 28, 197, 212, 7, -2, 0, 5, 51, 186, 248, 116, 6, -3, 0, -999},
        {8, 0, 2, 47, 37, 100, 123, 104, 25, -3, 0, 15, 35, 118, 135, 113, 31, 0, 5, 55, 48, 53, 2, 0, 9, 37, 2, -2, 0, 5, 26, 53, 44, 54, 3, -3, 0, -999},
        {-36, 0, -999}
    };
    bool initp = false;
    int state{};
    int tagx{};
    int tagy{};
    int tagw{};
    int tagh{};
    int taghomex{};
    int taghomey{};
    Image backim{nullptr, SDL_FreeSurface};
    Rectangle tagr;
    int bx{};
    int by{};
    int br{};
    std::int64_t curt{};
    int lastbr{};
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    Font f = Font("Helvetica", 0, 24);
    Font f2 = Font("Helvetica", 0, 12);
    const int dim = 4;
    Color sonyred = this->blend(Color::black, Color::red, 0.5f);
    Color sonyred2 = this->blend(Color::black, Color::red, 0.25f);
    Color sonyred3 = this->blend(Color::white, this->blend(Color::black, Color::red, 0.25f), 0.25f);
    Color sonyred4 = this->blend(this->sonyred3, Color::white, 0.75f);
    Color sonyred5 = this->blend(this->sonyred3, Color::black, 0.75f);
    Color hcols[8]{Color::red, Color::green, Color::blue, Color::yellow, Color::cyan, Color::magenta, Color::pink, Color::orange};
    int hc{};
    std::string sony = "Sony";
    std::string on = "on";
    std::string line = "line";
    std::string thanks = "THANKS FOR 3 YEARS";
    const int dm = 284;
    std::vector<std::vector<int>> pr{
        {0, 1488, 2560, 1, 1488, 0, 1, 284, 0, 1, 284, 2560, 1, 1488, 2560, 10},
        {-1}
    };
    std::vector<std::vector<int>> p0{
        {0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10},
        {0, 394, 1772, 1, 394, 788, 1, 591, 788, 1, 591, 1772, 1, 394, 1772, 10},
        {0, 1182, 1969, 1, 1182, 1772, 1, 591, 1772, 1, 591, 1969, 1, 1182, 1969, 10},
        {0, 1378, 788, 1, 1378, 1772, 1, 1182, 1772, 1, 1182, 788, 1, 1378, 788, 10},
        {-1}
    };
    std::vector<std::vector<int>> p1{
        {0, 1182, 1378, 1, 1182, 1772, 1, 985, 1772, 1, 985, 591, 1, 394, 591, 1, 394, 788, 1, 788, 788, 1, 788, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 1, 1378, 1378, 1, 1182, 1378, 10},
        {-1}
    };
    std::vector<std::vector<int>> p2{
        {0, 1378, 1969, 1, 1378, 1772, 1, 394, 1772, 1, 394, 1969, 1, 1378, 1969, 10},
        {0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10},
        {0, 1182, 788, 1, 1182, 591, 1, 591, 591, 1, 591, 788, 1, 1182, 788, 10},
        {0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10},
        {0, 788, 1575, 1, 788, 1772, 1, 591, 1772, 1, 591, 1575, 1, 788, 1575, 10},
        {0, 985, 1378, 1, 985, 1575, 1, 788, 1575, 1, 788, 1378, 1, 985, 1378, 10},
        {0, 1182, 1182, 1, 1182, 1378, 1, 985, 1378, 1, 985, 1182, 1, 1182, 1182, 10},
        {-1}
    };
    std::vector<std::vector<int>> p3{
        {0, 591, 985, 1, 591, 788, 1, 394, 788, 1, 394, 985, 1, 591, 985, 10},
        {0, 1182, 591, 1, 1182, 788, 1, 591, 788, 1, 591, 591, 1, 1182, 591, 10},
        {0, 1378, 1182, 1, 1378, 788, 1, 1182, 788, 1, 1182, 1182, 1, 1378, 1182, 10},
        {0, 1378, 1772, 1, 1378, 1378, 1, 1182, 1378, 1, 1182, 1772, 1, 1378, 1772, 10},
        {0, 591, 1969, 1, 591, 1772, 1, 1182, 1772, 1, 1182, 1969, 1, 591, 1969, 10},
        {0, 394, 1575, 1, 394, 1772, 1, 591, 1772, 1, 591, 1575, 1, 394, 1575, 10},
        {0, 788, 1182, 1, 788, 1378, 1, 1182, 1378, 1, 1182, 1182, 1, 788, 1182, 10},
        {-1}
    };
    float tagsc = 0.02f;
    int ux{};
    int uy{};
    int ax{};
    int ay{};
    int ar{};
    float at;
    int arbegin{};
    int dragoff{};
    int px{};
    int py{};
    float arstretch = 1.0f;
    std::vector<Color> gray10;
    std::unique_ptr<Graphics> bg;
    bool dragp = false;
    int dragx{};
    int dragy{};
    std::int64_t dragstartt{};
    int dragstrx{};
    int dragstry{};
    const int fdg = 4;
    bool nextsh = false;
    std::int64_t sht{};
    std::int64_t birtht = -1LL;
    bool homep = true;
    bool returnhomep = false;
    int jmimw = 52;
    int jmimh = 10;
    const std::vector<std::uint8_t> jmarr{
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01,
        0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x01, 0x01, 0x01, 0x00, 0x00, 0x00, 0x01, 0x01, 0x01, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00,
        0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x01, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01,
        0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00,
        0x00, 0x00, 0x01, 0x01, 0x01, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01,
        0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
        0x01, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00,
        0x00, 0x01, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x01, 0x01, 0x01, 0x01, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
        0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x01, 0x01, 0x01, 0x00, 0x00,
        0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x01, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
        0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00,
        0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00,
        0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x01, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00,
        0x01, 0x00, 0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x01, 0x00, 0x01, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
        0x00, 0x00,
    };
    Image jmim{nullptr, SDL_FreeSurface};
    std::vector<int> ff;
    const int ffw = 215;
    const int ffh = 7;
    const std::vector<std::uint8_t> ffchars{
        0x70, 0x9c, 0xe1, 0x7d, 0xdf, 0x73, 0x80, 0x00, 0x00, 0x0e, 0x73, 0xbc, 0xef, 0x7f,
        0xee, 0x89, 0x03, 0x18, 0x46, 0x2e, 0xf3, 0xbc, 0xef, 0xc6, 0x31, 0x8c, 0x7f, 0x13,
        0x46, 0x26, 0x84, 0x03, 0x18, 0x90, 0x82, 0x02, 0x23, 0x18, 0xc6, 0x31, 0x84, 0x23,
        0x12, 0x06, 0x50, 0xde, 0x63, 0x18, 0xc6, 0x24, 0x8c, 0x62, 0xa8, 0x86, 0x22, 0x08,
        0x55, 0xef, 0x06, 0x31, 0x00, 0x09, 0xf2, 0x07, 0xb1, 0x8c, 0x23, 0x08, 0x42, 0x24,
        0x0d, 0x21, 0x5a, 0xc6, 0x31, 0x8c, 0x09, 0x18, 0xc4, 0x91, 0x14, 0x44, 0x23, 0x48,
        0x31, 0x13, 0xa2, 0x00, 0x20, 0x02, 0x15, 0x7f, 0xe8, 0x47, 0xde, 0x9f, 0xc8, 0x1c,
        0x42, 0x33, 0x8f, 0xa3, 0xe7, 0x12, 0x31, 0x89, 0x14, 0x48, 0x88, 0x81, 0xf8, 0x62,
        0x48, 0xbc, 0x00, 0x27, 0xc8, 0x4f, 0x46, 0x30, 0x8c, 0x21, 0x18, 0x92, 0x34, 0x84,
        0x63, 0x18, 0x46, 0x21, 0x24, 0x63, 0x52, 0x11, 0x11, 0x12, 0x22, 0x28, 0xc4, 0x91,
        0x09, 0x08, 0x20, 0x20, 0x10, 0x8c, 0x63, 0x18, 0x42, 0x31, 0x24, 0x65, 0x08, 0xc6,
        0x30, 0x9c, 0x62, 0x48, 0xab, 0x6a, 0x24, 0x1c, 0x2f, 0xb8, 0x4e, 0x71, 0x1c, 0xe0,
        0x00, 0x00, 0x01, 0x1d, 0x1f, 0x3b, 0xdf, 0x83, 0xa2, 0x47, 0x47, 0xf1, 0x8b, 0xa0,
        0xf8, 0xb8, 0x8e, 0x24, 0x62, 0x4f, 0x80,
    };
    const int ww = 215;
    const int hh = 7;

    Image decodejmrle1(const std::vector<std::vector<int>>& arr) {
        int w = arr[0][0];
        int h = arr[0][1];
        std::vector<std::uint32_t> buf(w * h);
        int i = 0;
        while (i < w * h) {
            buf[i] = 0xff0000ffu;
            ++i;
        }
        int j = 0;
        while (j < h) {
            int k = 0;
            const auto& a = arr[j + 1];
            int n = a[k];
            int x = 0;
            while (a[k] != -999) {
                int val;
                std::int64_t b;
                n = a[k];
                if (n < 0) {
                    b = a[k + 1];
                    val = (int)(0xFFFFFFFFFF000000LL | b | b << 8 | b << 16);
                    n = -n;
                    ++k;
                    i = 0;
                    while (i < n) {
                        buf[x + j * w] = val;
                        ++x;
                        ++i;
                    }
                    ++k;
                    continue;
                }
                ++k;
                i = 0;
                while (i < n) {
                    b = a[k];
                    buf[x + j * w] = val = (int)(0xFFFFFFFFFF000000LL | b | b << 8 | b << 16);
                    ++k;
                    ++x;
                    ++i;
                }
            }
            ++j;
        }
        this->sp("Manufactured image: " + std::to_string(w) + " by " + std::to_string(h));
        Image image = createImage(w, h);
        for (int row = 0; row < h; ++row) {
            auto* pixels = static_cast<std::uint8_t*>(image->pixels) + row * image->pitch;
            std::memcpy(pixels, buf.data() + row * w, w * sizeof(std::uint32_t));
        }
        return image;
    }

    void drawsony(Graphics& g, float extsc) {
        float sc = 0.1875f;
        sc *= extsc;
        g.drawImage(this->sonyim, (this->cbw - this->sonyimw) / 2, (this->cbh - this->sonyimh) / 2, this);
    }

    void rendervec(Graphics& g, const std::vector<int>& p) {
        int j = 0;
        bool done = false;
        while (!done) {
            int cmd = p[j++];
            switch (cmd) {
                case 0: {
                    this->ai.moveto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 1: {
                    this->ai.lineto(p[j], p[j + 1]);
                    j += 2;
                    break;
                }
                case 2: {
                    this->ai.curveto(p[j], p[j + 1], p[j + 2], p[j + 3], p[j + 4], p[j + 5]);
                    j += 6;
                    break;
                }
                case 3: {
                    g.setColor(Color(p[j], p[j], p[j]));
                    done = true;
                    break;
                }
                case 8: {
                    this->ai.fill(g);
                    break;
                }
                case 9: {
                    this->ai.stroke(g);
                    break;
                }
                case 10: {
                    this->ai.fill(g);
                    done = true;
                    break;
                }
                case 11: {
                    this->ai.stroke(g);
                    done = true;
                    break;
                }
            }
        }
    }

    void circ(Graphics& g, int x, int y, int r) {
        g.fillArc(x - r, y - r, 2 * r, 2 * r, 0, 90);
    }

    void readyrot(double ang) {
        (void)std::sin(ang);
        (void)std::cos(ang);
    }

    void drawball(Graphics& g) {
        g.setFont(this->f);
        switch (this->state) {
            case 0: {
                g.setColor(Color::black);
                return;
            }
            case 1: {
                Color bk = Color::black;
                int brc = this->br;
                std::int64_t dt = this->curt - this->sht;
                this->calcval1(dt, 750LL, 2);
                if (dt > 750LL) {
                    brc = this->br + (int)((1.0f - this->arstretch) * 32.0f);
                }
                float v2 = 1.0f - (float)this->calcval1(dt, 750LL, 4);
                if (dt < 750LL) {
                    g.setColor(this->blend(bk, this->sonyred2, v2));
                } else {
                    g.setColor(this->blend(this->sonyred2, Color::black, 1.0f + (1.0f - this->arstretch)));
                }
                g.fillOval(this->bx - brc, this->by - brc, brc << 1, brc << 1);
                this->lastbr = brc;
                return;
            }
            case 2: {
                std::int64_t dt = this->curt - this->sht;
                int br2 = dt < 300LL ? this->lastbr + (int)((double)(this->br - this->lastbr) * this->calcval1(dt, 300LL, 2) + 0.5) : this->br;
                int cx = this->bx - br2;
                int cy = this->by - br2;
                int cr = br2 << 1;
                g.setColor(Color::red);
                int i = 0;
                while (i < 5) {
                    g.setColor(this->blend(this->sonyred, Color::red, 1.0f - (float)i / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                    ++i;
                }
                i = 5;
                while (i < 10) {
                    g.setColor(this->blend(Color::red, Color::white, 1.0f - (float)(i - 5) / 5.0f));
                    g.fillOval(cx + i, cy + i, cr - i * 4, cr - i * 4);
                    ++i;
                }
                int dx = this->bx - g.getFontMetrics().stringWidth(this->on) / 2;
                g.setColor(this->blend(this->sonyred, Color::white, 0.75f));
                g.drawString(this->on, dx + 2, this->by + 6 + 2);
                g.setColor(Color::white);
                g.drawString(this->on, dx, this->by + 6 + (int)((this->arstretch - 1.0f) * 3.0f * 6.0f));
                g.setColor(this->blend(Color::white, Color::black, 1.0f - (this->arstretch - 1.0f) * 3.0f));
                float vl = (float)this->calcval1(dt, 500LL, 4);
                dx = dt < 500LL ? (int)((float)(this->cbw / 2) * (1.0f - vl)) : 0;
                g.drawString(this->sony, this->bx - this->br - g.getFontMetrics().stringWidth(this->sony) - dx, this->by + 6);
                g.drawString(this->line, this->bx + this->br + dx, this->by + 6);
                return;
            }
            case 3: {
                int cr;
                int cy;
                int cx;
                int br2;
                int i;
                float v2;
                std::int64_t dt = this->curt - this->sht;
                std::int64_t in = 300LL;
                std::int64_t wtdt = dt - in / 2LL * 14LL;
                float v1 = (float)this->calcval1(wtdt, in * 2LL, 3);
                int diff = this->cbh * 2 / 3;
                float v8 = v1;
                int br3 = this->br;
                g.setColor(Color::lightGray);
                std::int64_t tv = wtdt - in * 5LL - in * 5LL;
                if (tv > in) {
                    if ((tv - in + 700LL) % 1000LL > 700LL) {
                        g.setColor(Color::lightGray);
                        this->flashc = Color::lightGray;
                    } else {
                        this->flashc = Color::green;
                        g.setColor(this->flashc);
                    }
                    this->zdrawsV2(g, this->thanks, this->cbx + 6, 20, 2);
                } else {
                    int dy = (int)(5.0 * this->calcval2(tv, in, 3));
                    this->zdrawsV2(g, this->thanks, this->cbx + 6, 20 - (int)(320.0 * (1.0 - this->calcval1(wtdt - in * 5LL, in * 5LL, 5))) - dy, 2);
                }
                if (v1 > 0.0f) {
                    int off = (int)(26.0f * v1 + 0.5f);
                    br3 = this->br + (int)((float)(this->br * 3) * v1 + 0.5f);
                    int br31 = br3 << 1;
                    int deg1 = (int)(70.0f * v1 + 0.5f);
                    int br3v1 = (int)((float)br3 * v1 + 0.5f);
                    g.setColor(this->blend(this->sonyred, Color::lightGray, 1.0f - v1));
                    g.fillArc(this->bx - br3 - br3v1, this->by - br3 - br3v1 - off, br31, br31, 90 - deg1, 180);
                    g.fillArc(this->bx - br3 + br3v1, this->by - br3 - br3v1 - off, br31, br31, 270 + deg1, 180);
                } else {
                    g.setColor(this->sonyred);
                    v2 = 0.0f;
                    i = 0;
                    br2 = (int)((float)(this->br * 2 / 3) + (1.0f - v2) * (float)this->br / 3.0f);
                    cx = this->bx - br2;
                    cy = this->by - br2;
                    cr = br2 << 1;
                    g.fillOval(cx + i, cy + i + (int)((float)(this->cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                }
                i = 1;
                while (i < 5) {
                    v2 = (float)this->calcval1(dt - (std::int64_t)(9 - i) * in / 2LL, in + (std::int64_t)i * in, 4);
                    br2 = (int)((float)(this->br * 2 / 3) + (1.0f - v2) * (float)this->br / 3.0f);
                    cx = this->bx - br2;
                    cy = this->by - br2;
                    cr = br2 << 1;
                    g.setColor(this->blend(this->sonyred, Color::red, 1.0f - (float)i / 5.0f));
                    g.fillOval(cx + i + (i % 2 == 0 ? -1 : 1) * (int)(136.0 * this->calcval2(dt - (std::int64_t)(9 - i) * in / 2LL, in + (std::int64_t)i * in, 1)), cy + i + (int)((float)(this->cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                    ++i;
                }
                i = 5;
                while (i < 10) {
                    v2 = (float)this->calcval1(dt - (std::int64_t)(9 - i) * in / 2LL, in + (std::int64_t)i * in, 4);
                    br2 = (int)((float)(this->br * 2 / 3) + (1.0f - v2) * (float)this->br / 3.0f);
                    cx = this->bx - br2;
                    cy = this->by - br2;
                    cr = br2 << 1;
                    g.setColor(this->blend(Color::red, Color::white, 1.0f - (float)(i - 5) / 5.0f));
                    g.fillOval(cx + i + (i % 2 == 0 ? -1 : 1) * (int)(136.0 * this->calcval2(dt - (std::int64_t)(9 - i) * in / 2LL, in + (std::int64_t)i * in, 1)), cy + i + (int)((float)(this->cbh * 2 / 3) * v2), cr - i * 4, cr - i * 4);
                    ++i;
                }
                g.setColor(Color::white);
                v1 = (float)this->calcval1(dt, 600LL, 4);
                g.setColor(this->blend(Color::white, Color::black, 1.0f - v1));
                g.drawString(this->on, this->bx - g.getFontMetrics().stringWidth(this->on) / 2, this->by + 6 - (int)((float)(this->cbh / 3) * v1));
                g.setFont(this->f2);
                g.setColor(this->blend(this->sonyred, Color::white, 0.75f));
                int dx = this->bx - g.getFontMetrics().stringWidth(this->on) / 2;
                g.drawString(this->on, dx - 1 + 2, this->by + (diff += (int)(48.0 * (1.0 - this->calcval1(dt - 14LL * in / 2LL, in * 2LL, 4)))) + 3 + 2);
                g.setColor(Color::white);
                g.drawString(this->on, dx - 1, this->by + diff + 3);
                g.drawString(this->sony, this->bx - this->br * 2 / 3 - g.getFontMetrics().stringWidth(this->sony) - 1, this->by + diff + 3);
                g.drawString(this->line, this->bx + this->br * 2 / 3 - 1, this->by + diff + 3);
                if (!(v8 > 0.4f)) break;
                i = 0;
                while (i <= 10) {
                    int rx = (int)(((double)this->ran.nextFloat() - 0.5) * 220.0);
                    int ry = (int)(((double)this->ran.nextFloat() - 0.5) * 20.0);
                    this->bg->setColor(this->hcols[this->hc % 7]);
                    ++this->hc;
                    if (this->hc > 7) {
                        this->hc = 0;
                    }
                    this->bg->fillRect(this->cbx + rx, ry + 16, 1, 1);
                    ++i;
                }
                this->bg->copyArea(0, 0, this->cbw, this->cbh + 16, (int)((this->ran.nextFloat() - 0.5f) * 2.0f), 3);
            }
        }
    }

    void drawtag2(Graphics& g, float ang, int dist, float stretch, bool highlp) {
        int i;
        float sc = this->tagsc;
        double th = (double)(ang + 90.0f) * pi / 180.0;
        float s = (float)std::sin(th);
        float c = (float)std::cos(th);
        int r = dist + (int)(this->tagsc * 2560.0f / 2.0f);
        if (this->gray10.empty()) {
            this->gray10.resize(10);
            i = 0;
            while (i < 10) {
                int v = 255 - 255 * i / 10;
                this->gray10[i] = Color(v, v, v);
                ++i;
            }
        }
        this->px = this->ax + (int)((float)r * c);
        this->py = this->ay + (int)((float)r * s);
        this->ai.push();
        this->ai.translate(this->ax, this->ay);
        this->ai.rotate(ang);
        this->ai.translate(0.0f, dist);
        g.setColor(Color::white);
        i = 0;
        while (i < 7) {
            g.setColor(this->gray10[i + 3]);
            this->ai.moveto(0.0f, -i * dist / 7);
            this->ai.lineto(0.0f, -dist * (i + 1) / 7);
            this->ai.stroke(g);
            ++i;
        }
        this->ai.scale(sc * (2.0f - stretch), sc * stretch);
        this->ai.translate(-886.0f, 0.0f);
        if (highlp) {
            g.setColor(Color::green);
        } else {
            g.setColor(Color::white);
        }
        this->rendervec(g, this->pr[0]);
        g.setColor(Color::black);
        switch (this->state) {
            case 0: {
                i = 0;
                while (i < 4) {
                    this->rendervec(g, this->p0[i]);
                    ++i;
                }
                break;
            }
            case 1: {
                i = 0;
                while (i < 1) {
                    this->rendervec(g, this->p1[i]);
                    ++i;
                }
                break;
            }
            case 2: {
                i = 0;
                while (i < 7) {
                    this->rendervec(g, this->p2[i]);
                    ++i;
                }
                break;
            }
            case 3: {
                i = 0;
                while (i < 7) {
                    this->rendervec(g, this->p3[i]);
                    ++i;
                }
                break;
            }
        }
        this->ai.pop();
        this->tagr.reshape(this->px - 16, this->py - 32, 32, 64);
    }

    void drawtag(Graphics& g, bool highlp, float str) {
        this->drawtag2(g, this->at, this->ar, str, highlp);
    }

    void redraw(Graphics& g) {
        Graphics& gv = g;
        this->curt = wallTime;
        if (!this->initp) {
            gv.setColor(Color::darkGray);
            gv.fillRect(0, 0, this->cbw, this->cbh);
            gv.setColor(Color::lightGray);
            gv.drawString("Loading ...", 8, 12);
            this->sonyim = this->decodejmrle1(this->sony36by10);
            this->backim = createImage(this->cbw, this->cbh + 16);
            this->bg.reset(new Graphics(Graphics::forImage(this->backim)));
            this->bg->setColor(Color::black);
            this->bg->fillRect(0, 0, this->cbw, this->cbh + 16);
            this->flashc = Color();
            this->initp = true;
            this->dovanityinits(g);
            this->tagw = 24;
            this->tagh = 48;
            this->tagx = this->cbx - this->tagw / 2;
            this->tagy = this->cby + (int)((float)this->cbh * 0.2f);
            this->bx = this->cbx;
            this->by = this->cbh / 4;
            this->br = 20;
            this->taghomex = this->tagx;
            this->taghomey = this->tagy;
            this->tagr = Rectangle(this->tagx - 4, this->tagy - 4, this->tagw + 8, this->tagh + 8);
            this->birtht = this->curt;
            this->ax = this->cbx;
            this->ay = this->cbh / 4;
            this->bx = this->ax;
            this->by = this->ay;
            this->ar = this->arbegin = (int)((float)this->cbh * 0.4f);
            this->at = 0.0f;
        }
        if (this->state != 3) {
            g.setColor(Color::black);
            g.fillRect(0, 0, this->cbw, this->cbh);
        } else {
            this->bg->finish();
            g.drawImage(this->backim, 0, -8, this);
        }
        this->drawsony(g, 0.2f);
        if (this->returnhomep) {
            this->drawtag(g, false, this->arstretch);
            this->at /= 2.0f;
            this->ar = (this->ar - this->arbegin) / 2 + this->arbegin;
            this->arstretch = (float)(this->ar - this->arbegin) / 500.0f + 1.0f;
            if (this->ar - this->arbegin < 2 && this->at < 2.0f) {
                this->homep = true;
                this->ar = this->arbegin;
                this->at = 0.0f;
                this->arstretch = 1.0f;
                this->returnhomep = false;
            }
        } else if (this->dragp) {
            this->homep = false;
            if (this->ar - this->arbegin > 90 && !this->homep) {
                ++this->state;
                this->returnhomep = true;
                if (this->state > 3) {
                    this->state = 0;
                }
                if (this->state == 3) {
                    this->bg->setColor(Color::black);
                    this->bg->fillRect(0, 0, this->cbw, this->cbh + 16);
                    this->flashc = Color();
                }
                this->dragp = false;
                this->dragstartt = this->curt;
                this->sht = this->curt;
            }
            if (!this->mbutton) {
                this->dragp = false;
                this->drawtag(g, false, 1.0f);
                this->dragstartt = this->curt;
                this->returnhomep = true;
            } else {
                int dx = this->mx - this->ax;
                int dy = this->my - this->ay;
                this->tagx += dx;
                this->tagy += dy;
                this->dragx = this->mx;
                this->dragy = this->my;
                this->at = -((float)(std::atan2(dx, dy) * 180.0 / pi));
                this->ar = (int)std::sqrt(dx * dx + dy * dy) - this->dragoff / 5;
                if (this->ar < this->arbegin) {
                    this->ar = this->arbegin;
                }
                this->arstretch = (float)(this->ar - this->arbegin) / 500.0f + 1.0f;
                this->drawtag(g, true, this->arstretch);
            }
        } else if (this->tagr.inside(this->mx, this->my)) {
            this->drawtag(g, true, this->arstretch);
            if (this->mbutton) {
                this->dragx = this->mx;
                this->dragy = this->my;
                this->dragp = true;
                this->dragoff = this->my - this->ay;
            }
        } else {
            this->drawtag(g, false, this->arstretch);
        }
        this->drawball(g);
        g.drawImage(this->jmim, this->cbw - this->jmimh - 5, this->cbh - this->jmimw - 6, this);
        g.setColor(Color::gray);
        g.drawRect(0, 0, this->cbw - 1, this->cbh - 1);
    }

    void dovanityinits(Graphics& g) {
        this->ff = this->convert_from_compressedbitschars(this->ffchars, 1505);
        this->jmim = this->makeimV(this->jmarr, this->jmimw, this->jmimh, Color::gray, Color::black);
    }

    Image makeimV(const std::vector<std::uint8_t>& arr, int w, int h, Color fore, Color back) {
        Image im = createImage(h, w);
        Graphics g = Graphics::forImage(im);
        int dum = w;
        w = h;
        h = dum;
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        int j = 0;
        while (j < this->jmimh) {
            int i = 0;
            while (i < this->jmimw) {
                if (arr[k] == 1) {
                    g.drawLine(w - j, i, w - j, i);
                }
                ++i;
                ++k;
            }
            ++j;
        }
        g.finish();
        return im;
    }

    std::vector<int> convert_from_compressedbitschars(const std::vector<std::uint8_t>& c, int ilen) {
        std::vector<std::int8_t> b(c.size());
        int i = 0;
        while (i < c.size()) {
            b[i] = (std::int8_t)c[i];
            ++i;
        }
        return this->convert_from_compressedbits(b, ilen);
    }

    std::vector<int> convert_from_compressedbits(const std::vector<std::int8_t>& b, int ilen) {
        std::vector<int> s(ilen);
        int blen = b.size();
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < blen) {
            std::int8_t curb = b[i];
            k = 7;
            while (k >= 0) {
                s[j] = (curb & 1 << k) != 0 ? 1 : 0;
                if (++j >= ilen) break;
                --k;
            }
            ++i;
        }
        i = 0;
        while (i < ilen) {
            ++i;
        }
        return s;
    }

    void zdrawsV2(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            this->zdrawcV2(g, x, y + 6 * b * i, s[i], b);
            ++i;
        }
    }

    void zdrawc2(Graphics& g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this->ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    void zdrawcV2(Graphics& g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            yy = y;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (this->ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy += b;
                ++s;
                ++i;
            }
            xx -= b;
            ss += 215;
            ++j;
        }
    }

    std::int64_t wallTime = 0;
    double nextUpdate = 0;
    bool immediate = false;

public:
    void init(const std::string&) override {}
    bool run(Graphics& graphics, std::int64_t wall, double mono) override {
        wallTime = wall;
        if (mono < nextUpdate && !immediate) return false;
        immediate = false;
        redraw(graphics);
        nextUpdate = mono + sleep;
        return true;
    }

    void handleEvent(Event event, std::int64_t) override {
        switch (event.id) {
            case 501:
            case 502:
                immediate = true;
                // Fall through and preserve the original event coordinates.
            case 503:
            case 506:
                mx = event.x;
                my = event.y;
                mbutton = event.id == 501 || event.id == 506;
                break;
            case 505:
                if (my < 100) my = -100;
                break;
        }
    }

    int inspect(int field) const override {
        switch (field) {
            case 0: return state;
            case 1: return ar;
            case 2: return px;
            case 3: return py;
            case 4: return dragp;
            default: return -1;
        }
    }
};

class sony3 : public Artwork {
    sony3panel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& g, std::int64_t wall, double mono) override { return panel.run(g, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { panel.handleEvent(event, now); }
    int inspect(int field) const override { return panel.inspect(field); }
};
}

AppletPage page() { return {"Sony Online", 400, 400, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new sony3); }
