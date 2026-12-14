// CFR baseline. The unused zsort follows Procyon where CFR loses the loop.
#pragma once

#include <algorithm>
#include <array>
#include <cmath>
#include <iostream>
#include <string>
#include <vector>

namespace fontpark {

struct threedbuf2 {
    static constexpr int nmstack = 128;
    float m[16]{}, scr[16]{}, mx[16]{}, newv[4]{}, scrv[4]{}, curv[4]{};
    float v0[4]{}, v1[4]{}, v2p[4]{}, v3[4]{}, curv2[4]{}, curv3[4]{};
    float mstack[nmstack][16]{};
    int mst = 0;
    float ident[16]{}, scrf[4]{};
    float penx = 0, peny = 0, startx = 0, starty = 0, penz = 0;
    bool gpersp = false;
    float ppt = 2000.0f, ppb = 3100.0f;
    int pzc = 0;
    float plainpenz = 0;

    void push3() {
        if (this->mst >= nmstack - 1) {
            sp("3d Stack overflow...\n");
            return;
        }
        this->copymx3(this->mstack[this->mst], this->m);
        ++this->mst;
        this->copymx3(this->mstack[this->mst], this->m);
    }

    void pop3() {
        --this->mst;
        if (this->mst < 0) {
            return;
        }
        this->copymx3(this->m, this->mstack[this->mst]);
    }

    void makeidentity3(float* a) {
        this->copymx3(a, this->ident);
    }

    void copyv3(float* b, float* a) {
        std::copy_n(a, 4, b);
    }

    void copymx3(float* b, float* a) {
        std::copy_n(a, 16, b);
    }

    void matSetRow3(float* a, int j, float x, float y, float z, float d) {
        int ind = j << 2;
        a[ind++] = x;
        a[ind++] = y;
        a[ind++] = z;
        a[ind++] = d;
    }

    double d2r(double a) {
        return a * pi / 180.0;
    }

    void rotate3(float a, float b, float c) {
        float sina = (float)std::sin(this->d2r(a));
        float sinb = (float)std::sin(this->d2r(b));
        float sinc = (float)std::sin(this->d2r(c));
        float cosa = (float)std::cos(this->d2r(a));
        float cosb = (float)std::cos(this->d2r(b));
        float cosc = (float)std::cos(this->d2r(c));
        this->matSetRow3(this->scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this->matSetRow3(this->scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this->matSetRow3(this->scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this->matSetRow3(this->scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this->multmx3(this->mx, this->m, this->scr);
        this->copymx3(this->m, this->mx);
    }

    void rotaterad3(float a, float b, float c) {
        float sina = (float)std::sin(a);
        float sinb = (float)std::sin(b);
        float sinc = (float)std::sin(c);
        float cosa = (float)std::cos(a);
        float cosb = (float)std::cos(b);
        float cosc = (float)std::cos(c);
        this->matSetRow3(this->scr, 0, cosb * cosc - sina * sinb * sinc, cosc * sina * sinb + cosb * sinc, -(cosa * sinb), 0.0f);
        this->matSetRow3(this->scr, 1, -(cosa * sinc), cosa * cosc, sina, 0.0f);
        this->matSetRow3(this->scr, 2, cosc * sinb + cosb * sina * sinc, -(cosb * cosc * sina) + sinb * sinc, cosa * cosb, 0.0f);
        this->matSetRow3(this->scr, 3, 0.0f, 0.0f, 0.0f, 1.0f);
        this->multmx3(this->mx, this->m, this->scr);
        this->copymx3(this->m, this->mx);
    }

    void append3(float* mat) {
        this->multmx3b(this->mx, this->m, mat);
        this->copymx3(this->m, this->mx);
    }

    void scale3(float x, float y, float z) {
        this->makeidentity3(this->scr);
        this->scr[0] = x;
        this->scr[5] = y;
        this->scr[10] = z;
        this->multmx3(this->mx, this->m, this->scr);
        this->copymx3(this->m, this->mx);
    }

    void rotate3(float v1, float v2, float v3, float dalpha) {
        double alpha = this->d2r(dalpha);
        double theta = std::atan2(v2, v1);
        double phi = std::atan2(std::sqrt(v1 * v1 + v2 * v2), v3);
        float a1 = v1;
        float a2 = v2;
        float a3 = v3;
        float cosPhi = (float)std::cos(phi);
        float sinPhi = (float)std::sin(phi);
        float cosPhi2 = cosPhi * cosPhi;
        float sinPhi2 = sinPhi * sinPhi;
        float cosTheta = (float)std::cos(theta);
        float sinTheta = (float)std::sin(theta);
        float cosTheta2 = cosTheta * cosTheta;
        float sinTheta2 = sinTheta * sinTheta;
        float cosAlpha = (float)std::cos(alpha);
        float sinAlpha = (float)std::sin(alpha);
        float c = 1.0f - cosAlpha;
        float r11 = cosTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * sinTheta2;
        float r12 = sinAlpha * cosPhi + c * sinPhi2 * cosTheta * sinTheta;
        float r13 = sinPhi * (cosPhi * cosTheta * c - sinAlpha * sinTheta);
        float r21 = sinPhi2 * cosTheta * sinTheta * c - sinAlpha * cosPhi;
        float r22 = sinTheta2 * (cosAlpha * cosPhi2 + sinPhi2) + cosAlpha * cosTheta2;
        float r23 = sinPhi * (cosPhi * sinTheta * c + sinAlpha * cosTheta);
        float r31 = sinPhi * (cosPhi * cosTheta * c + sinAlpha * sinTheta);
        float r32 = sinPhi * (cosPhi * sinTheta * c - sinAlpha * cosTheta);
        float r33 = cosAlpha * sinPhi2 + cosPhi2;
        float r41 = a1 - a1 * r11 - a2 * r21 - a3 * r31;
        float r42 = a2 - a1 * r12 - a2 * r22 - a3 * r32;
        float r43 = a3 - a1 * r13 - a2 * r23 - a3 * r33;
        this->makeidentity3(this->scr);
        int i = 0;
        this->scr[i++] = r11;
        this->scr[i++] = r21;
        this->scr[i++] = r31;
        this->scr[i++] = r41;
        this->scr[i++] = r12;
        this->scr[i++] = r22;
        this->scr[i++] = r32;
        this->scr[i++] = r42;
        this->scr[i++] = r13;
        this->scr[i++] = r23;
        this->scr[i++] = r33;
        this->scr[i++] = r43;
        this->multmx3(this->mx, this->m, this->scr);
        this->copymx3(this->m, this->mx);
    }

    void translate3(float x, float y, float z) {
        this->makeidentity3(this->scr);
        this->scr[3] = x;
        this->scr[7] = y;
        this->scr[11] = z;
        this->multmx3(this->mx, this->m, this->scr);
        this->copymx3(this->m, this->mx);
    }

    void xforma3(float* v) {
        this->newv[0] = this->m[0] * v[0] + this->m[1] * v[1] + this->m[2] * v[2] + this->m[3] * v[3];
        this->newv[1] = this->m[4] * v[0] + this->m[5] * v[1] + this->m[6] * v[2] + this->m[7] * v[3];
        this->newv[2] = this->m[8] * v[0] + this->m[9] * v[1] + this->m[10] * v[2] + this->m[7] * v[3];
        this->newv[3] = 1.0f;
    }

    void xformb3(float* v, float* dest) {
        dest[0] = this->m[0] * v[0] + this->m[1] * v[1] + this->m[2] * v[2] + this->m[3] * v[3];
        dest[1] = this->m[4] * v[0] + this->m[5] * v[1] + this->m[6] * v[2] + this->m[7] * v[3];
        dest[2] = this->m[8] * v[0] + this->m[9] * v[1] + this->m[10] * v[2] + this->m[11] * v[3];
        dest[3] = 1.0f;
    }

    void xformcp3(float* v) {
        this->newv[0] = this->m[0] * v[0] + this->m[1] * v[1] + this->m[2] * v[2] + this->m[3] * v[3];
        this->newv[1] = this->m[4] * v[0] + this->m[5] * v[1] + this->m[6] * v[2] + this->m[7] * v[3];
        this->newv[2] = this->m[8] * v[0] + this->m[9] * v[1] + this->m[10] * v[2] + this->m[11] * v[3];
        this->newv[3] = 1.0f;
        this->copyv3(v, this->newv);
    }

    void swap(float* a, float* b) {
        std::copy_n(a, 4, this->scrf);
        std::copy_n(b, 4, a);
        std::copy_n(this->scrf, 4, b);
    }

    void zsort(const std::vector<std::array<float, 4>>& v, std::vector<int>& inds) {
        int num_members = int(v.size());
        const auto& v2 = v;
        if (num_members < 2) {
            return;
        }
        int r = num_members - 1;
        int lp;
        int l = lp = r / 2 + 1;
        int rp = r;
        for (int i = 0; i < num_members; ++i) {
            inds[i] = i;
        }
        while (true) {
            if (l >= 1) {
                --l;
                --lp;
            }
            else {
                try {
                    int a = inds.at(rp);
                    inds.at(rp) = inds.at(lp);
                    inds[lp] = a;
                    if (--r == 1) {
                        break;
                    }
                }
                catch (const std::out_of_range&) {}
                --rp;
            }
            int jp;
            int j = jp = l;
            while (j * 2 <= r) {
                j *= 2;
                int ip = jp;
                if ((jp = j) < r) {
                    int kp = jp + 1;
                    if (v[inds[jp]][2] < v[inds[kp]][2]) {
                        ++j;
                        jp = kp;
                    }
                }
                if (v[inds[ip]][2] >= v[inds[jp]][2]) {
                    break;
                }
                int a = inds[ip];
                inds[ip] = inds[jp];
                inds[jp] = a;
            }
        }
    }

    void xformpts3(std::vector<std::array<float, 4>>& v, std::vector<std::array<float, 4>>& dest, std::vector<int>& inds) {
        int i = 0;
        while (i < int(v.size())) {
            v[i][3] = 0.0f;
            this->xformb3(v[i].data(), dest[i].data());
            dest[i][3] = i;
            ++i;
        }
        this->zsort(dest, inds);
    }

    void xformpts3(std::vector<std::array<float, 4>>& v, std::vector<std::array<float, 4>>& dest) {
        int i = 0;
        while (i < int(v.size())) {
            v[i][3] = 0.0f;
            this->xformb3(v[i].data(), dest[i].data());
            dest[i][3] = i;
            ++i;
        }
    }

    void setpersp(bool val) {
        this->gpersp = val;
    }

    void setperspvals(float num, float den) {
        ppt = num;
        ppb = den;
    }

    std::array<float, 2> getperspvals() {
        std::array<float, 2> d{{ppt, ppb}};
        return d;
    }

    void setpparams(float top, float bot) {
        ppt = top;
        ppb = bot;
    }

    float zsc(float* curv) {
        return this->gpersp ? (curv[2] + ppt) / ppb : 1.0f;
    }

    float getx(float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xforma3(this->scrv);
        this->copyv3(this->curv, this->newv);
        return this->curv[0] * this->zsc(this->curv);
    }

    float gety(float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xforma3(this->scrv);
        this->copyv3(this->curv, this->newv);
        return this->curv[1] * this->zsc(this->curv);
    }

    void getxyz(float* dest, float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xforma3(this->scrv);
        this->copyv3(dest, this->newv);
    }

    float getz(float x, float y, float z) {
        this->scrv[0] = x;
        this->scrv[1] = y;
        this->scrv[2] = z;
        this->scrv[3] = 1.0f;
        this->xforma3(this->scrv);
        this->copyv3(this->curv, this->newv);
        return this->zsc(this->curv);
    }

    float getpenz() {
        return penz;
    }

    void multmx3(float* c, float* a, float* b) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                float sum = 0.0f;
                int m = 0;
                while (m < 4) {
                    sum += b[m * 4 + j] * a[i * 4 + m];
                    ++m;
                }
                c[i * 4 + j] = sum;
                ++i;
            }
            ++j;
        }
    }

    void multmx3b(float* c, float* a, float* b) {
        int j = 0;
        while (j < 4) {
            int i = 0;
            while (i < 4) {
                float sum = 0.0f;
                int m = 0;
                while (m < 4) {
                    sum += a[m * 4 + j] * b[i * 4 + m];
                    ++m;
                }
                c[i * 4 + j] = sum;
                ++i;
            }
            ++j;
        }
    }

    bool persp3dp() {
        return this->gpersp;
    }

    void sp(const std::string& s) {
        std::clog << s << '\n';
    }

    void reset() {
        this->makeidentity3(this->m);
        int i = 0;
        while (i < 128) {
            this->makeidentity3(this->mstack[i]);
            ++i;
        }
        this->mst = 0;
    }

    threedbuf2(bool persp) {
        float fArray[16]{};
        fArray[0] = 1.0f;
        fArray[5] = 1.0f;
        fArray[10] = 1.0f;
        fArray[15] = 1.0f;
        std::copy_n(fArray, 16, this->ident);
        this->gpersp = false;
        this->pzc = 0;
        this->gpersp = persp;
        this->makeidentity3(this->m);
        int i = 0;
        while (i < 128) {
            this->makeidentity3(this->mstack[i]);
            ++i;
        }
        this->mst = 0;
        sp("*** 3d initted\n");
    }
};

}
