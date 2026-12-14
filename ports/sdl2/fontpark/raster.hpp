#pragma once
#include "awt.hpp"

#include <algorithm>
#include <array>
#include <cmath>
#include <cstring>
#include <iostream>
#include <stdexcept>
#include <vector>

namespace fontpark {

using byte = std::uint8_t;
using Raster = std::vector<std::uint32_t>;

inline void grabPixels(const Image& im, Raster& pixels) {
    pixels.resize(im->w * im->h);
    for (int j = 0; j < im->h; ++j) {
        const auto* row = static_cast<const byte*>(im->pixels) + j * im->pitch;
        for (int i = 0; i < im->w; ++i) {
            const byte* rgba = row + i * 4;
            pixels[j * im->w + i] = (std::uint32_t(rgba[3]) << 24) |
                (std::uint32_t(rgba[0]) << 16) | (std::uint32_t(rgba[1]) << 8) | rgba[2];
        }
    }
}

struct img {
    Image im{nullptr, SDL_FreeSurface};
    int w = 0, h = 0, rastertype = 0;
    Raster graster;
    std::vector<int> bs;
    std::vector<byte> bsbyte;
    std::vector<std::array<int, 3>> vs;

    explicit img(Image source) : im(std::move(source)), w(im->w), h(im->h) {}
    void draw(Graphics& g, int x, int y) { g.drawImage(im, x, y, this); }
    int posbyte(byte b) const { return b; }
    bool prepgraster() {
        grabPixels(im, graster);
        return true;
    }
    void rasterize(int type) {
        if (!this->prepgraster()) {
            return;
        }
        this->rastertype = type;
        const Raster& pixels = graster;
        this->vs.clear();
        this->bs.clear();
        if (type == 0) {
            this->vs = std::vector<std::array<int, 3>>(w * h);
        } else if (type == 3) {
            this->bsbyte = std::vector<byte>(w * h);
        } else {
            this->bs = std::vector<int>(w * h);
        }
        int j = 0;
        while (j < this->h) {
            int i = 0;
            while (i < this->w) {
                std::uint32_t pixel = pixels[j * this->w + i];
                int alpha = pixel >> 24 & 0xFF;
                int red = pixel >> 16 & 0xFF;
                int green = pixel >> 8 & 0xFF;
                int blue = pixel & 0xFF;
                if (type == 0) {
                    this->vs[i + j * this->w][0] = red;
                    this->vs[i + j * this->w][1] = green;
                    this->vs[i + j * this->w][2] = blue;
                } else if (type == 3) {
                    this->bsbyte[i + j * this->w] = (byte)((pixel & 0xFF) / 2 + 127);
                } else {
                    this->bs[i + j * this->w] = type == 1 ? pixel & 0xFF : alpha;
                }
                ++i;
            }
            ++j;
        }
        std::clog << "rasterized " << w << "," << h << '\n';
    }
    void rasterizergb() {
        this->rasterize(0);
    }

    void rasterizealpha() {
        this->rasterize(2);
    }

    void rasterizemono() {
        this->rasterize(1);
    }

};

struct aim;
struct pxg {
    int cbw, cbh, cbt;
    Image im;
    const int pxg_mode8 = 8;
    const int pxg_mode24 = 24;
    int col = 0;
    int mode = 24;
    int clipx1, clipy1, clipx2, clipy2;

    pxg(int w, int h) : cbw(w), cbh(h), cbt(w * h), im(createImage(w, h)) { setClip(0, 0, w, h); }
    virtual ~pxg() = default;
    virtual void setgray(int) {}
    void setColor(Color c) {
        int r = c.getRed(), g = c.getGreen(), b = c.getBlue();
        setrgb(r, g, b);
    }
    virtual void setrgb(int, int, int) {}
    virtual void fade2white(int) {}
    virtual void fade2black(int) {}
    virtual void drawRect(int, int, int, int) {}
    virtual void fillRect(int, int, int, int) {}
    virtual void invertRect(int, int, int, int) {}
    virtual void brightenRect(int, int, int, int) {}
    virtual void draw(Graphics&, int, int) {}
    virtual void blt(const img&, int, int, int, int, int, int) {}
    virtual void blt(const std::vector<int>&, int, int, int, int, int, int) {}
    virtual void blt(const aim&, int, int) {}
    virtual void copyfrompxg(const pxg&) {}
    virtual void ablt(const aim&, int, int, int) {}
#ifdef FONT_PARK_LATE
    virtual void darkenRect(int, int, int, int) {}
    virtual void ablt2(const aim&, int, int, int) {}
    virtual float abltcount(const aim&, int, int, int) { return 0.0f; }
#endif
    void setClip(int x, int y, int w, int h) {
        clipx1 = x;
        clipx2 = x + w;
        clipy1 = y;
        clipy2 = y + h;
    }
    virtual void line(int, int, int, int) {}
};

struct aim {
    std::vector<std::vector<int>> v;
    Image im{nullptr, SDL_FreeSurface};
    int w = 0, h = 0;
    // The AWT implementation reuses its PixelGrabber scratch array.
    Raster graster;

    void checkgraster(int w, int h) {
        if (graster.size() < std::size_t(w * h)) graster.resize(w * h);
    }

    bool prepgraster() {
        checkgraster(w, h);
        grabPixels(im, graster);
        return true;
    }

    bool getfromfile(const std::string& file) {
        im = getImage(file);
        w = im->w;
        h = im->h;
        return true;
    }

    aim() = default;
    explicit aim(const std::string& file) {
        getfromfile(file);
        prepgraster();
        dorle();
    }
    aim(const std::vector<int>& dat, int _w, int _h) {
        this->w = _w;
        this->h = _h;
        this->checkgraster(this->w, this->h);
        int k = 0;
        while (k < _w * _h) {
            graster[k] = dat[k];
            ++k;
        }
        this->dorle();
    }

    void draw(Graphics& g, int x, int y) {
        int k = 0;
        int my = y;
        int j = 0;
        while (j < this->h) {
            const auto& p = this->v[j];
            int lk = p[0];
            int i = 0;
            k = 1;
            while (i < lk) {
                int tv = p[k++];
                int mx = p[k++];
                int lv = p[k++];
                Color c = Color(tv, tv, tv);
                g.setColor(c);
                while (mx < lv) {
                    g.drawLine(mx + x, my, mx + y, my);
                    ++mx;
                }
                ++i;
            }
            ++my;
            ++j;
        }
    }

    void dorle() {
        const Raster& r = graster;
        this->v.resize(this->h);
        int j = 0;
        while (j < this->h) {
            std::uint32_t a;
            int tc = 0;
            std::uint32_t tv = r[j * this->w];
            int b = 1;
            int bstart = 0;
            int i = 1;
            int k = j * this->w + 1;
            while (i < this->w) {
                a = r[k];
                if (a == tv) {
                    ++b;
                } else {
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
                ++i;
                ++k;
            }
            std::vector<int> p(++tc * 3 + 1);
            int pc = 0;
            p[pc++] = tc;
            tc = 0;
            tv = r[j * this->w] & 0xFF;
            b = 1;
            bstart = 0;
            i = 1;
            k = j * this->w + 1;
            while (i < this->w) {
                a = r[k] & 0xFF;
                if (a == tv) {
                    ++b;
                } else {
                    p[pc++] = tv >> 2;
                    p[pc++] = bstart;
                    p[pc++] = b + bstart;
                    tv = a;
                    b = 1;
                    bstart = i;
                    ++tc;
                }
                ++i;
                ++k;
            }
            p[pc++] = tv >> 2;
            p[pc++] = bstart;
            p[pc++] = b + bstart;
            ++tc;
            this->v[j] = std::move(p);
            ++j;
        }
    }

    void draw(pxg& px, int x, int y) const { px.ablt(*this, x, y, px.col); }
#ifdef FONT_PARK_LATE
    float predraw(pxg& px, int x, int y) const { return px.abltcount(*this, x, y, px.col); }
    void drawblend(pxg& px, int x, int y, int alpha) const { px.ablt2(*this, x, y, alpha); }
#endif
};

struct aimcluster {
    int w = 0, h = 0;
    Raster graster;

    bool prepgraster(const Image& im) {
        grabPixels(im, graster);
        return true;
    }

    Image getfromfile(const std::string& s) {
        Image im = getImage(s);
        w = im->w;
        h = im->h;
        return im;
    }

    std::vector<std::vector<aim>> divvyxy(const std::string& s, int nx, int ny) {
        std::vector<std::vector<aim>> a(nx);
        for (auto& column : a) column.resize(ny);
        Image im = getfromfile(s);
        prepgraster(im);
        int sw = w / nx;
        int sh = h / ny;
        std::vector<int> dat(sw * sh);
        int y = 0;
        int mj = 0;
        while (y < h) {
            int x = 0;
            int mi = 0;
            while (x < w) {
                int j = 0;
                while (j < sh) {
                    int i = 0;
                    while (i < sw) {
                        dat[i + j * sw] = 0xFF & graster[(y + j) * w + (x + i)];
                        ++i;
                    }
                    ++j;
                }
                a[mi][mj] = aim(dat, sw, sh);
                x += sw;
                ++mi;
            }
            y += sh;
            ++mj;
        }
        return a;
    }
#ifdef FONT_PARK_LATE
    std::vector<aim> divvyx(const std::string& s, int nx) {
        std::vector<aim> a(nx);
        int x = 0;
        Image im = getfromfile(s);
        prepgraster(im);
        int sw = w / nx;
        int sh = h;
        std::vector<int> dat(sw * sh);
        bool y = false;
        x = 0;
        int mi = 0;
        while (x < w) {
            int j = 0;
            while (j < sh) {
                int i = 0;
                while (i < sw) {
                    dat[i + j * sw] = 0xFF & graster[j * w + (i + x)];
                    ++i;
                }
                ++j;
            }
            a[mi] = aim(dat, sw, sh);
            x += sw;
            ++mi;
        }
        return a;
    }
#endif
    std::vector<aim> divvyy(const std::string& s, int ny) {
        std::vector<aim> a(ny);
        bool x = false;
        Image im = getfromfile(s);
        prepgraster(im);
        int sw = w;
        int sh = h / ny;
        std::vector<int> dat(sw * sh);
        int y = 0;
        int mj = 0;
        while (y < h) {
            int j = 0;
            while (j < sh) {
                int i = 0;
                while (i < sw) {
                    dat[i + j * sw] = 0xFF & graster[(y + j) * w + i];
                    ++i;
                }
                ++j;
            }
            a[mj] = aim(dat, sw, sh);
            y += sh;
            ++mj;
        }
        return a;
    }

};

struct pxg8 : pxg {
    using pxg::blt;
    std::vector<byte> b;
    std::vector<byte> lbuf;
    using Lut = std::array<std::array<byte, 64>, 64>;
    std::vector<Lut> alut;
#ifdef FONT_PARK_LATE
    std::vector<Lut> mlut;
    static constexpr int abltSkip = 63;
#else
    static constexpr int abltSkip = 255;
#endif
    bool antialias = true;

    pxg8(int w, int h) : pxg(w, h), b(cbt), lbuf(cbw) {
        this->mode = 8;
        this->buildalut();
    }

    void draw(Graphics& g, int x, int y) override {
        for (int j = 0; j < cbh; ++j) {
            auto* row = reinterpret_cast<std::uint32_t*>(static_cast<byte*>(im->pixels) + j * im->pitch);
            for (int i = 0; i < cbw; ++i) {
                unsigned value = b[j * cbw + i];
                row[i] = (value << 16) | (value << 8) | value;
            }
        }
        g.drawImage(im, x, y, this);
    }

    void copyfrompxg(const pxg& pp) override {
        const auto& p = static_cast<const pxg8&>(pp);
        std::copy_n(p.b.begin(), this->cbt, this->b.begin());
    }

    void fade2white(int level) override {
        int i = 0;
        while (i < this->cbt) {
            if ((0xFF & this->b[i]) < level) {
                this->b[i] = (byte)(level & 0xFF);
            }
            ++i;
        }
    }

    void fade2black(int level) override {
        int i = 0;
        while (i < this->cbt) {
            if ((0xFF & this->b[i]) > level) {
                this->b[i] = (byte)(level & 0xFF);
            }
            ++i;
        }
    }

    void buildalut() {
        int dest;
        int src;
        int alpha;
        int k;
        int j;
        this->alut.resize(64);
        int i = 0;
        while (i < 64) {
            j = 0;
            while (j < 64) {
                k = 0;
                while (k < 64) {
                    alpha = i << 2;
                    src = j << 2;
                    dest = k << 2;
                    this->alut[63 - i][j][k] = (byte)(dest + (src - dest) * alpha / 252);
                    ++k;
                }
                ++j;
            }
            ++i;
        }

#ifdef FONT_PARK_LATE
        this->mlut.resize(64);
        i = 0;
        while (i < 64) {
            j = 0;
            while (j < 64) {
                k = 0;
                while (k < 64) {
                    alpha = i << 2;
                    src = j << 2;
                    dest = k << 2;
                    this->mlut[i][j][k] = (byte)(src * dest / 252 * alpha / 252);
                    ++k;
                }
                ++j;
            }
            ++i;
        }
#endif
    }

    void setrgb(int r, int g, int b) override {
        this->setgray(r);
    }

    void setgray(int b) override {
        if (b < 0) {
            b = 0;
        }
        if (b > 255) {
            b = 255;
        }
        this->col = b;
    }

    void drawRect(int x, int y, int w, int h) override {
        this->fillRect(x, y, w, 1);
        this->fillRect(x, y + h - 1, w, 1);
        this->fillRect(x, y, 1, h);
        this->fillRect(x + w - 1, y, 1, h);
    }

    void fillRect(int x, int y, int w, int h) override {
        byte bcol = (byte)this->col;
        if (x < this->clipx1 && x + w < this->clipx1) {
            return;
        }
        if (y < this->clipy1 && y + h < this->clipy1) {
            return;
        }
        if (x > this->clipx2 || y > this->clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= this->cbw) {
            x = this->cbw - 1;
        }
        if (y >= this->cbh) {
            y = this->cbh - 1;
        }
        if (x + w >= this->cbw) {
            w = this->cbw - x;
        }
        if (y + h >= this->cbh) {
            h = this->cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int i = x;
        while (i < x2) {
            this->lbuf[i] = bcol;
            ++i;
        }
        int j = y;
        int k = y * this->cbw + x;
        while (j < y2) {
            std::copy_n(this->lbuf.begin() + x, w, this->b.begin() + k);
            ++j;
            k += this->cbw;
        }
    }

    void invertRect(int x, int y, int w, int h) override {
        byte bcol = (byte)this->col;
        if (x < this->clipx1 && x + w < this->clipx1) {
            return;
        }
        if (y < this->clipy1 && y + h < this->clipy1) {
            return;
        }
        if (x > this->clipx2 || y > this->clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= this->cbw) {
            x = this->cbw - 1;
        }
        if (y >= this->cbh) {
            y = this->cbh - 1;
        }
        if (x + w >= this->cbw) {
            w = this->cbw - x;
        }
        if (y + h >= this->cbh) {
            h = this->cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this->cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this->b[k + i] = (byte)(255 - (0xFF & this->b[k + i]));
                ++i;
            }
            ++j;
            k += this->cbw;
        }
    }

    void brightenRect(int x, int y, int w, int h) override {
        byte bcol = (byte)this->col;
        if (x < this->clipx1 && x + w < this->clipx1) {
            return;
        }
        if (y < this->clipy1 && y + h < this->clipy1) {
            return;
        }
        if (x > this->clipx2 || y > this->clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= this->cbw) {
            x = this->cbw - 1;
        }
        if (y >= this->cbh) {
            y = this->cbh - 1;
        }
        if (x + w >= this->cbw) {
            w = this->cbw - x;
        }
        if (y + h >= this->cbh) {
            h = this->cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this->cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this->b[k + i] = (byte)(127 + (0xFF & this->b[k + i]) / 4);
                ++i;
            }
            ++j;
            k += this->cbw;
        }
    }

#ifdef FONT_PARK_LATE
    void darkenRect(int x, int y, int w, int h) override {
        byte bcol = (byte)this->col;
        if (x < this->clipx1 && x + w < this->clipx1) {
            return;
        }
        if (y < this->clipy1 && y + h < this->clipy1) {
            return;
        }
        if (x > this->clipx2 || y > this->clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= this->cbw) {
            x = this->cbw - 1;
        }
        if (y >= this->cbh) {
            y = this->cbh - 1;
        }
        if (x + w >= this->cbw) {
            w = this->cbw - x;
        }
        if (y + h >= this->cbh) {
            h = this->cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int j = y;
        int k = y * this->cbw + x;
        while (j < y2) {
            int i = 0;
            while (i < w) {
                this->b[k + i] = (byte)(190 + (0xFF & this->b[k + i]) / 4);
                ++i;
            }
            ++j;
            k += this->cbw;
        }
    }

#endif
    void blt(const img& srcim, int sx1, int sy1, int w, int h, int x1, int y1) override {
        const auto& src = srcim.bsbyte;
        int sw = srcim.w;
        int sh = srcim.h;
        if (x1 + sw < 0 || y1 + sh < 0) {
            return;
        }
        if (x1 < 0) {
            sx1 -= x1;
            w += x1;
            x1 = 0;
        }
        if (y1 < 0) {
            sy1 -= y1;
            h += y1;
            y1 = 0;
        }
        int x2 = x1 + w;
        int y2 = y1 + h;
        if (x1 > this->cbw || y1 > this->cbh) {
            return;
        }
        if (x2 > this->cbw) {
            w = this->cbw - x1;
        }
        if (y2 > this->cbh) {
            h = this->cbh - y1;
        }
        int sx2 = sx1 + w;
        int sy2 = sy1 + h;
        if (sx2 > sw) {
            w = sw - sx1;
        }
        if (sy2 > sh) {
            h = sh - sy1;
        }
        x2 = x1 + w;
        y2 = y1 + h;
        int j = y1;
        int srcp = sy1 * sw;
        int destp = y1 * this->cbw;
        while (j < y2) {
            std::copy_n(src.begin() + sx1 + srcp, w, this->b.begin() + x1 + destp);
            ++j;
            srcp += sw;
            destp += this->cbw;
        }
    }

    void fadeRect(int x, int y, int w, int h) {
        byte bcol = (byte)this->col;
        if (x < this->clipx1 && x + w < this->clipx1) {
            return;
        }
        if (y < this->clipy1 && y + h < this->clipy1) {
            return;
        }
        if (x > this->clipx2 || y > this->clipy2) {
            return;
        }
        if (x < 0) {
            w += x;
            x = 0;
        }
        if (y < 0) {
            h += y;
            y = 0;
        }
        if (x >= this->cbw) {
            x = this->cbw - 1;
        }
        if (y >= this->cbh) {
            y = this->cbh - 1;
        }
        if (x + w >= this->cbw) {
            w = this->cbw - x;
        }
        if (y + h >= this->cbh) {
            h = this->cbh - y;
        }
        int x2 = x + w;
        int y2 = y + h;
        int i = x;
        while (i < x2) {
            this->lbuf[i] = bcol;
            ++i;
        }
        int j = y;
        int k = y * this->cbw + x;
        while (j < y2) {
            std::copy_n(this->lbuf.begin() + x, w, this->b.begin() + k);
            ++j;
            k += this->cbw;
        }
    }

#ifdef FONT_PARK_LATE
    float abltcount(const aim& a, int atx, int aty, int g) override {
        int k = 0;
        int dest = 0;
        int cnt = 0;
        int tot = 0;
        const auto& v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= this->clipy2 || atx >= this->clipx2) {
            return 0.0f;
        }
        if (atx + w < this->clipx1 || aty + h < this->clipy1) {
            return 0.0f;
        }
        int j = 0;
        int bbase = aty * this->cbw;
        while (j < h) {
            const auto& p = v[j];
            int lk = p[0];
            if (my >= this->clipy1 && my < this->clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != 63) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        int dmx = atx;
                        if (x1 < this->clipx1) {
                            mx += this->clipx1 - x1;
                            x1 = this->clipx1;
                        }
                        if (x2 >= this->clipx2) {
                            lv -= x2 - this->clipx2;
                            x2 = this->clipx2;
                        }
                        int bstart = bbase + x1;
                        int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = this->b.at(bstart) & 0xFF;
                                if (dest < 250) {
                                    ++cnt;
                                }
                                ++tot;
                                ++bstart;
                            }
                        }
                        catch (const std::out_of_range&) {
                            std::cerr << "Run outside indexed image at " << atx << "," << aty << '\n';
                        }
                    }
                    ++i;
                }
            }
            if (++my == this->cbh) break;
            ++j;
            bbase += this->cbw;
        }
        if (tot == 0) {
            return 0.0f;
        }
        return (float)cnt / (float)tot;
    }

#endif
    void ablt(const aim& a, int atx, int aty, int g) override {
        int k = 0;
        int dest = 0;
        const auto& v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        g >>= 2;
        if (aty >= this->clipy2 || atx >= this->clipx2) {
            return;
        }
        if (atx + w < this->clipx1 || aty + h < this->clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this->cbw;
        while (j < h) {
            const auto& p = v[j];
            int lk = p[0];
            if (my >= this->clipy1 && my < this->clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    if (tv != abltSkip) {
                        int x1 = mx + atx;
                        int x2 = lv + atx;
                        int dmx = atx;
                        if (x1 < this->clipx1) {
                            mx += this->clipx1 - x1;
                            x1 = this->clipx1;
                        }
                        if (x2 >= this->clipx2) {
                            lv -= x2 - this->clipx2;
                            x2 = this->clipx2;
                        }
                        int bstart = bbase + x1;
                        int bbend = bbase + x2;
                        try {
                            while (bstart < bbend) {
                                dest = this->b.at(bstart) & 0xFF;
                                this->b.at(bstart) = this->alut[tv][g][dest >> 2];
                                ++bstart;
                            }
                        }
                        catch (const std::out_of_range&) {
                            std::cerr << "Run outside indexed image at " << atx << "," << aty << '\n';
                        }
                    }
                    ++i;
                }
            }
            if (++my == this->cbh) break;
            ++j;
            bbase += this->cbw;
        }
    }

#ifdef FONT_PARK_LATE
    void ablt2(const aim& a, int atx, int aty, int blend) override {
        int k = 0;
        int dest = 0;
        int src = 0;
        int alpha = 0;
        const auto& v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        blend >>= 2;
        if (aty >= this->clipy2 || atx >= this->clipx2) {
            return;
        }
        if (atx + w < this->clipx1 || aty + h < this->clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this->cbw;
        while (j < h) {
            const auto& p = v[j];
            int lk = p[0];
            if (my >= this->clipy1 && my < this->clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++];
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    int dmx = atx;
                    if (x1 < this->clipx1) {
                        mx += this->clipx1 - x1;
                        x1 = this->clipx1;
                    }
                    if (x2 >= this->clipx2) {
                        lv -= x2 - this->clipx2;
                        x2 = this->clipx2;
                    }
                    int bstart = bbase + x1;
                    int bbend = bbase + x2;
                    try {
                        while (bstart < bbend) {
                            dest = this->b.at(bstart) & 0xFF;
                            this->b.at(bstart) = this->alut[blend][tv][dest >> 2];
                            ++bstart;
                        }
                    }
                    catch (const std::out_of_range&) {
                            std::cerr << "Run outside indexed image at " << atx << "," << aty << '\n';
                    }
                    ++i;
                }
            }
            if (++my == this->cbh) break;
            ++j;
            bbase += this->cbw;
        }
    }

#endif
    void blt(const aim& a, int atx, int aty) override {
        int k = 0;
        const auto& v = a.v;
        int w = a.w;
        int h = a.h;
        int my = aty;
        if (aty >= this->clipy2 || atx >= this->clipx2) {
            return;
        }
        if (atx + w < this->clipx1 || aty + h < this->clipy1) {
            return;
        }
        int j = 0;
        int bbase = aty * this->cbw;
        while (j < h) {
            const auto& p = v[j];
            int lk = p[0];
            if (my >= this->clipy1 && my < this->clipy2) {
                int i = 0;
                k = 1;
                while (i < lk) {
                    int tv = p[k++] << 2;
                    int mx = p[k++];
                    int lv = p[k++];
                    int x1 = mx + atx;
                    int x2 = lv + atx;
                    int dmx = atx;
                    if (x1 < this->clipx1) {
                        mx += this->clipx1 - x1;
                        x1 = this->clipx1;
                    }
                    if (x2 >= this->clipx2) {
                        lv -= x2 - this->clipx2;
                        x2 = this->clipx2;
                    }
                    int bstart = bbase + x1;
                    int bbend = bbase + x2;
                    while (bstart < bbend) {
                        this->b[bstart++] = (byte)tv;
                    }
                    ++i;
                }
            }
            if (++my == this->cbh) break;
            ++j;
            bbase += this->cbw;
        }
    }

    void setDot(int x, int y, int val) {
        if (x < 0 || x >= this->cbw || y < 0 || y >= this->cbh) {
            return;
        }
        int checkVal = val < 0 ? 0 : (val > 255 ? 255 : val);
        this->b[x + y * this->cbw] = (byte)(0xFF & checkVal);
    }

    void intensifyPixel(int x, int y, float dist) {
        if (x < 0 || x >= this->cbw || y < 0 || y >= this->cbh) {
            return;
        }
        if (dist < 0.0f) {
            dist = 0.0f - dist;
        }
        if (dist > 1.0f) {
            return;
        }
        int index = y * this->cbw + x;
        int val = (int)((float)(0xFF & this->b[index]) * dist + (float)this->col * (1.0f - dist));
        if (val > 255) {
            val = 255;
        } else if (val < 0) {
            val = 0;
        }
        this->b[index] = (byte)(0xFF & val);
    }

    void line(int ox1, int oy1, int ox2, int oy2) override {
        int incrNE;
        int incrE;
        int d;
        int y2;
        int y1;
        int x2;
        int x1;
        int sdx = 0;
        int sdy = 0;
        int incy = 0;
        int incx = 0;
        bool backwards = false;
        bool slopeDown = false;
        if (ox1 == ox2) {
            int y22;
            int y12;
            int x = ox1;
            if (oy1 < oy2) {
                y12 = oy1;
                y22 = oy2;
            } else {
                y12 = oy2;
                y22 = oy1;
            }
            int y = y12;
            while (y <= y22) {
                this->intensifyPixel(x, y, 0.0f);
                ++y;
            }
            return;
        }
        float slope = (float)(oy2 - oy1) / (float)(ox2 - ox1);
        int which = slope >= 0.0f && slope <= 1.0f ? 1 : (slope > 1.0f ? 2 : (slope < -1.0f ? 3 : 4));
        if ((which == 1 || which == 2 || which == 4) && ox1 > ox2 || which == 3 && ox1 < ox2) {
            x1 = ox2;
            x2 = ox1;
            y1 = oy2;
            y2 = oy1;
        } else {
            x1 = ox1;
            y1 = oy1;
            x2 = ox2;
            y2 = oy2;
        }
        int dx = x2 - x1;
        int dy = y2 - y1;
        if (which == 1) {
            sdx = dx;
            d = 2 * dy - dx;
            incy = 1;
            incrE = 2 * dy;
            incrNE = 2 * (dy - dx);
        } else if (which == 2) {
            sdy = dy;
            d = 2 * dx - dy;
            incx = 1;
            incrE = 2 * dx;
            incrNE = 2 * (dx - dy);
        } else if (which == 3) {
            sdy = -dy;
            d = -2 * dx - dy;
            incx = -1;
            incrE = -2 * dx;
            incrNE = -2 * (dx + dy);
        } else {
            sdx = -dx;
            d = -2 * dy - dx;
            incy = -1;
            incrE = -2 * dy;
            incrNE = -2 * (dy + dx);
        }
        if (which == 1 || which == 4) {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)std::sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdx) * invDenom;
            int x = x1;
            int y = y1;
            if (this->antialias) {
                this->intensifyPixel(x, y, 0.0f);
                this->intensifyPixel(x, y + 1, twoDX);
                this->intensifyPixel(x, y - 1, twoDX);
            } else {
                this->intensifyPixel(x, y, 0.0f);
            }
            while (x < x2) {
                if (d < 0) {
                    twoV = d + dx;
                    d += incrE;
                    ++x;
                } else {
                    twoV = d - dx;
                    d += incrNE;
                    ++x;
                    y += incy;
                }
                float scratch = (float)twoV * invDenom;
                if (this->antialias) {
                    this->intensifyPixel(x, y, scratch);
                    this->intensifyPixel(x, y + 1, twoDX - scratch);
                    this->intensifyPixel(x, y - 1, twoDX + scratch);
                    continue;
                }
                this->intensifyPixel(x, y, 0.0f);
            }
        } else {
            int twoV = 0;
            float invDenom = 1.0f / (2.0f * (float)std::sqrt(dx * dx + dy * dy));
            float twoDX = (float)(2 * sdy) * invDenom;
            int x = x1;
            int y = y1;
            if (this->antialias) {
                this->intensifyPixel(x, y, 0.0f);
                this->intensifyPixel(x + 1, y, twoDX);
                this->intensifyPixel(x - 1, y, twoDX);
            } else {
                this->intensifyPixel(x, y, 0.0f);
            }
            while (y < y2) {
                if (d < 0) {
                    twoV = d + dy;
                    d += incrE;
                    ++y;
                } else {
                    twoV = d - dy;
                    d += incrNE;
                    ++y;
                    x += incx;
                }
                float scratch = (float)twoV * invDenom;
                if (this->antialias) {
                    this->intensifyPixel(x, y, scratch);
                    this->intensifyPixel(x + 1, y, twoDX - scratch);
                    this->intensifyPixel(x - 1, y, twoDX + scratch);
                    continue;
                }
                this->intensifyPixel(x, y, 0.0f);
            }
        }
    }

};

}
