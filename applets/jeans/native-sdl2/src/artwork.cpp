// Direct translation of levi.class via CFR, retaining both weave routines.
#include "host.hpp"

namespace {
class levi : public Artwork {
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    Color mycolor = Color::red;
    Image redim{nullptr, SDL_FreeSurface};
    Image blueim{nullptr, SDL_FreeSurface};
    int iw = 0, ih = 0;
    int myx = -5, myy = 0;
    bool dirty = true;

    Rectangle bounds() const { return {0, 0, 283, 190}; }
    void repaint() { dirty = true; }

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

    Color myb(Color c, bool brighterp) {
        int bn;
        int gn;
        float r2;
        float basetemperature = 0.6f;
        float deviation = 0.2f;
        float r = c.getRed();
        float g = c.getBlue();
        float b = c.getGreen();
        float b2 = 0.0f;
        float g2 = 0.0f;
        float per = brighterp ? basetemperature + (float)this->ran.nextGaussian() * deviation : basetemperature - (float)this->ran.nextGaussian() * deviation;
        int rn = (int)(r * per + (1.0f - per) * (r2 = 0.0f));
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

    void dop(Graphics& g, Color c, int i, int j, bool mutatep) {
        g.setColor(c);
        g.fillRect(i, j, 3, 3);
        g.setColor(this->myb(c, true));
        g.drawLine(i, j, i + 1, j);
        g.drawLine(i, j, i, j + 2);
        g.setColor(this->myb(c, false));
        g.drawLine(i + 2, j + 2, i + 2, j);
        g.drawLine(i + 2, j + 2, i + 1, j + 2);
    }

    void dop2(Graphics& g, Color c, int i, int j, bool mutatep) {
        g.setColor(this->blend(c, Color::white, 0.1f));
        g.fillRect(i, j, 3, 3);
        g.setColor(this->blend(c, Color::white, 0.5f));
        g.drawLine(i, j, i + 1, j);
        g.drawLine(i, j, i, j + 2);
        g.setColor(this->blend(c, Color::black, 0.5f));
        g.drawLine(i + 2, j + 2, i + 2, j);
        g.drawLine(i + 2, j + 2, i + 1, j + 2);
    }

    void paint(Graphics& g) {
        Rectangle bds = this->bounds();
        int k = 0;
        if (this->myx == -5) {
            this->myx = 0;
            this->myy = bds.height - 1;
        }
        g.setColor(Color::black);
        g.fillRect(0, 0, bds.width, bds.height);
        g.setColor(Color::white);
        g.drawLine(0, this->myy, bds.width, this->myy);
        g.drawLine(this->myx, 0, this->myx, bds.height);
        int i = 0;
        while (i < bds.width) {
            int j = 0;
            while (j < bds.height) {
                if ((j + k) % 4 == 0) {
                    this->dop2(g, this->mycolor, i, j, true);
                } else {
                    Color c = this->mycolor;
                    this->dop(g, c, i, j, true);
                }
                j += 3;
            }
            i += 3;
            ++k;
        }
        g.setColor(Color::white);
        g.drawLine(0, this->myy, bds.width, this->myy);
        g.drawLine(this->myx, 0, this->myx, bds.height);
        float segs = 40.0f;
        i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * bds.width) / segs);
            float hue = 1.0f - (float)i / segs;
            if (hue > 0.999f) {
                hue = 0.999f;
            }
            g.setColor(Color::getHSBColor(hue, 1.0f, 1.0f));
            g.fillRect(left, bds.height - 3, (int)((float)((i + 1) * bds.width) / segs - (float)left), 3);
            ++i;
        }
        g.setColor(Color::darkGray);
        g.drawRect(0, 0, bds.width - 1, bds.height - 1);
    }

    bool mouseDown(int x, int y) {
        Rectangle bds = this->bounds();
        this->myx = x;
        this->myy = y;
        this->mycolor = Color::getHSBColor((float)x / (float)bds.width, 1.0f, (float)y / (float)bds.height * 0.5f + 0.5f);
        this->repaint();
        return true;
    }

public:
    void init(const std::string&) override {}
    bool run(Graphics& graphics, std::int64_t, double) override {
        if (!dirty) return false;
        dirty = false;
        paint(graphics);
        return true;
    }
    void handleEvent(Event event, std::int64_t) override {
        if (event.id == 501) mouseDown(event.x, event.y);
    }
    void setDeterministic(bool enabled) override { if (enabled) ran = Random(42); }
    int inspect(int field) const override {
        switch (field) {
            case 0: return myx;
            case 1: return myy;
            case 2: return mycolor.r << 16 | mycolor.g << 8 | mycolor.b;
            default: return -1;
        }
    }
};
}

AppletPage page() { return {"Jeans", 283, 190, false}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new levi); }
