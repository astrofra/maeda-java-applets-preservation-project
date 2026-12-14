#pragma once
#include "awt.hpp"

#include <algorithm>
#include <cmath>
#include <iostream>

namespace fontpark {

class perlinnoise {
    const int P = 8, B = 256, M = 255, NP = 8, N = 256, NM = 255;
    int p[514]{};
    float g2[514][2]{};
    float g1[514]{};
    int start = 1;
    float points[32][3]{};
    bool initPointsDone = false;

public:
    int seed = 0;
    perlinnoise() {
        this->init();
        this->initPointsDone = this->initPoints();
        this->seed = 100;
    }

    static float s_curve(float t) {
        return (float)(((t += t) < 1.0f ? std::pow(t, 2.25) : 2.0 - std::pow(2.0f - t, 2.25)) / 2.0);
    }

    float noise(float x) {
        float t = x + 256.0f;
        int bx0 = (int)t & 0xFF;
        int bx1 = bx0 + 1 & 0xFF;
        float rx0 = t - (float)((int)t);
        float rx1 = rx0 - 1.0f;
        float sx = this->s_curve(rx0);
        float u = rx0 * g1[p[bx0]];
        float v = rx1 * g1[p[bx1]];
        return this->lerp(sx, u, v);
    }

    float noise(float x, float y) {
        float t = x + 256.0f;
        int bx0 = (int)t & 0xFF;
        int bx1 = bx0 + 1 & 0xFF;
        float rx0 = t - (float)((int)t);
        float rx1 = rx0 - 1.0f;
        t = y + 256.0f;
        int by0 = (int)t & 0xFF;
        int by1 = by0 + 1 & 0xFF;
        float ry0 = t - (float)((int)t);
        float ry1 = ry0 - 1.0f;
        int i = p[bx0];
        int j = p[bx1];
        int b00 = p[i + by0];
        int b10 = p[j + by0];
        int b01 = p[i + by1];
        int b11 = p[j + by1];
        float sx = this->s_curve(rx0);
        float sy = this->s_curve(ry0);
        const float* q = g2[b00];
        float u = rx0 * q[0] + ry0 * q[1];
        q = g2[b10];
        float v = rx1 * q[0] + ry0 * q[1];
        float a = this->lerp(sx, u, v);
        q = g2[b01];
        u = rx0 * q[0] + ry1 * q[1];
        q = g2[b11];
        v = rx1 * q[0] + ry1 * q[1];
        float b = this->lerp(sx, u, v);
        return this->lerp(sy, a, b);
    }

    float noise(float x, float y, float z) {
        int bx = (int)std::remainder(std::floor(x), 256.0);
        if (bx < 0) {
            bx += 256;
        }
        float rx0 = x - (float)std::floor(x);
        float rx1 = rx0 - 1.0f;
        int by = (int)std::remainder(std::floor(y), 256.0);
        if (by < 0) {
            by += 256;
        }
        float ry0 = y - (float)std::floor(y);
        float ry1 = ry0 - 1.0f;
        int bz = (int)std::remainder(std::floor(z), 256.0);
        if (bz < 0) {
            bz += 256;
        }
        float rz = z - (float)std::floor(z);
        if (bx < 0 || bx >= 514) {
            std::clog << bx << '\n';
        }
        int b0 = p[bx];
        int b1 = p[++bx];
        int b00 = p[b0 + by];
        int b10 = p[b1 + by];
        int b01 = p[b0 + ++by];
        int b11 = p[b1 + by];
        float sx = this->s_curve(rx0);
        float sy = this->s_curve(ry0);
        float sz = this->s_curve(rz);
        const float* q = this->G(b00 + bz);
        float u = rx0 * q[0] + ry0 * q[1] + rz * q[2];
        q = this->G(b10 + bz);
        float v = rx1 * q[0] + ry0 * q[1] + rz * q[2];
        float a = this->lerp(sx, u, v);
        q = this->G(b01 + bz);
        u = rx0 * q[0] + ry1 * q[1] + rz * q[2];
        q = this->G(b11 + bz);
        v = rx1 * q[0] + ry1 * q[1] + rz * q[2];
        float b = this->lerp(sx, u, v);
        float c = this->lerp(sy, a, b);
        q = this->G(b00 + ++bz);
        u = rx0 * q[0] + ry0 * q[1] + (rz -= 1.0f) * q[2];
        q = this->G(b10 + bz);
        v = rx1 * q[0] + ry0 * q[1] + rz * q[2];
        a = this->lerp(sx, u, v);
        q = this->G(b01 + bz);
        u = rx0 * q[0] + ry1 * q[1] + rz * q[2];
        q = this->G(b11 + bz);
        v = rx1 * q[0] + ry1 * q[1] + rz * q[2];
        b = this->lerp(sx, u, v);
        float d = this->lerp(sy, a, b);
        return this->lerp(sz, c, d);
    }

    const float* G(int i) const { return points[i % 32]; }

    bool initPoints() {
        float f = (float)std::sqrt(0.3333333333333333);
        this->points[3][2] = f;
        this->points[3][1] = f;
        this->points[3][0] = f;
        float r = (float)std::sqrt(0.5);
        float s = (float)std::sqrt(2.0f + r + r);
        int i = 0;
        while (i < 3) {
            int j = 0;
            while (j < 3) {
                this->points[i][j] = (i == j ? 1.0f + r + r : r) / s;
                ++j;
            }
            ++i;
        }
        int i2 = 0;
        while (i2 <= 1) {
            int j = 0;
            while (j <= 1) {
                int k = 0;
                while (k <= 1) {
                    int n = i2 + j * 2 + k * 4;
                    if (n > 0) {
                        int m = 0;
                        while (m < 4) {
                            this->points[4 * n + m][0] = (float)(i2 == 0 ? 1 : -1) * points[m][0];
                            this->points[4 * n + m][1] = (float)(j == 0 ? 1 : -1) * points[m][1];
                            this->points[4 * n + m][2] = (float)(k == 0 ? 1 : -1) * points[m][2];
                            ++m;
                        }
                    }
                    ++k;
                }
                ++j;
            }
            ++i2;
        }
        return true;
    }

    void init() {
        int j;
        Random r(seed);
        int i = 0;
        while (i < 256) {
            float W;
            float V;
            float U;
            float Lo;
            float Hi;
            float w;
            float v;
            float u;
            this->p[i] = i;
            this->g1[i] = 2.0f * r.nextFloat() - 1.0f;
            do {
                u = 2.0f * r.nextFloat() - 1.0f;
                v = 2.0f * r.nextFloat() - 1.0f;
            } while (u * u + v * v > 1.0f || (double)std::abs(u) > 2.5 * (double)std::abs(v) || (double)std::abs(v) > 2.5 * (double)std::abs(u) || (double)std::abs(std::abs(u) - std::abs(v)) < 0.4);
            this->g2[i][0] = u;
            this->g2[i][1] = v;
            this->normalize2(g2[i]);
            do {
                u = 2.0f * r.nextFloat() - 1.0f;
                v = 2.0f * r.nextFloat() - 1.0f;
                w = 2.0f * r.nextFloat() - 1.0f;
                U = std::abs(u);
                V = std::abs(v);
                W = std::abs(w);
                Lo = std::min(U, std::min(V, W));
                Hi = std::max(U, std::max(V, W));
            } while (u * u + v * v + w * w > 1.0f || Hi > 4.0f * Lo || (double)std::min(std::abs(U - V), std::min(std::abs(U - W), std::abs(V - W))) < 0.2);
            ++i;
        }
        while (--i > 0) {
            int k = p[i];
            r.nextInt();
            j = int(r.nextInt() & 0xFF);
            this->p[i] = p[j];
            this->p[j] = k;
        }
        i = 0;
        while (i < 258) {
            this->p[256 + i] = p[i];
            this->g1[256 + i] = g1[i];
            j = 0;
            while (j < 2) {
                this->g2[256 + i][j] = g2[i][j];
                ++j;
            }
            ++i;
        }
    }

    static void normalize2(float* v) {
        float s = (float)std::sqrt(v[0] * v[0] + v[1] * v[1]);
        v[0] = v[0] / s;
        v[1] = v[1] / s;
    }

    static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

};

}
