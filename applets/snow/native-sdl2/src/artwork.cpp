// cal6 and cal6panel retain the recovered accumulating trail, sectors and erase sequence.
#include "host.hpp"
#include <cmath>
#include <iostream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;

class IdlePanel : public Artwork {
protected:
    bool engine = false, suspended = false;
    std::int64_t sleep = 8;
    int mx = 0, my = 0;
    bool mbutton = false;
    void start() { if (!engine) engine = true; }
    void setpace(std::int64_t pace) { sleep = pace; }
    void stop() { engine = false; }
    void hide() { suspended = true; }
    void show() { suspended = false; }
    void handleEvent(Event e, std::int64_t) override {
        switch (e.id) {
            case 501:
            case 506:
            case 502:
            case 503:
                mbutton = e.id == 501 || e.id == 506;
                mx = e.x;
                my = e.y;
                break;
        }
    }
};

class cal6panel : public IdlePanel {
    Rectangle bounds() const { return {0, 0, 400, 400}; }
    std::int64_t sample = 0;
    std::int64_t clock() const { return sample; }
    std::string resources;
    double nextUpdate = 0;
    std::int64_t lastt{};
    std::vector<Image> mimg;
    int mimgw{};
    int mimgh{};
    Image maedaim{nullptr, SDL_FreeSurface};
    Image shisim{nullptr, SDL_FreeSurface};
    int maedaimw{};
    int maedaimh{};
    int shisimw{};
    int shisimh{};
    int curdt_index{};
    int curmo_index{};
    int curdy_index{};
    bool erase_requestp = false;
    std::string curdstr = "22";
    Image im{nullptr, SDL_FreeSurface};
    Image backim{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg;
    std::unique_ptr<Graphics> offgb;
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    std::int64_t startt{};
    double maxrad{};
    int xb[6]{};
    int yb[6]{};
    int n = 6;
    Color bgcol = Color::black;
    int cx{};
    int cy{};
    Font myf;
    static constexpr double pi2 = pi * 2;
    double degcount{};
    double degcur = -999.0;
    double lastdd{};
    bool erasingp = false;
    std::int64_t eraset = -1LL;
    static const std::int64_t erasetlen = 500LL;
    bool erasedir = false;
    int newn{};
    int bigr{};
    double degorg{};

    void load(const std::string& resources) {
        int i = 0;
        while (i < 12) {
            this->mimg.push_back(getImage(resources + "ims/m" + std::to_string(i) + ".GIF"));
            ++i;
        }
        this->maedaim = getImage(resources + "ims/maedaX.GIF");
        this->shisim = getImage(resources + "ims/shiseidoX.GIF");
        this->mimgw = this->mimg[0]->w;
        this->mimgh = this->mimg[0]->h;
        this->maedaimw = this->maedaim->w;
        this->maedaimh = this->maedaim->h;
        this->shisimw = this->shisim->w;
        this->shisimh = this->shisim->h;
        this->start();
        this->lastt = clock();
        this->updatedate();
        this->start();
    }
    bool keyDown(Event, int) {
        this->bounds();
        this->erase_requestp = true;
        this->newn = this->n;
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

    bool mouseEnter(Event, int, int) {
        this->degcount = 0.0;
        this->degcur = -999.0;
        return false;
    }

    bool mouseExit(Event, int, int) {
        this->degcount = 0.0;
        this->degcur = -999.0;
        return false;
    }

    void redraw(Graphics& gv) {
        int i;
        float val;
        double dtheta;
        int caxis;
        double thetaref;
        double mytheta;
        Rectangle r = this->bounds();
        std::int64_t curt = clock();
        Date d(clock());
        if (d.getHours() == 23 && d.getMinutes() == 59 && d.getSeconds() > 30) {
            this->updatedate();
        }
        if (!this->im) {
            if (r.width > 0) {
                this->im = createImage(r.width, r.height);
                this->offg.reset(new Graphics(Graphics::forImage(this->im, gv.typeface())));
                this->offg->setColor(this->bgcol);
                this->offg->fillRect(0, 0, r.width, r.height);
                this->startt = curt;
                this->myf = Font("Helvetica", 0, 18);
                this->backim = createImage(r.width, r.height);
                this->offgb.reset(new Graphics(Graphics::forImage(this->backim)));
                this->offgb->setColor(this->bgcol);
                this->offgb->fillRect(0, 0, r.width, r.height);
                this->cy = this->cx = r.width / 2;
                this->maxrad = this->cx;
                this->bigr = (int)std::sqrt(this->cx * this->cx + this->cy * this->cy) + 2;
            } else {
                return;
            }
        }
        Graphics& g = *this->offg;
        int ox = this->cx;
        int oy = this->cy;
        int dx = this->mx - this->cx;
        int dy = this->my - this->cy;
        double rad = std::sqrt(dx * dx + dy * dy);
        double theta = std::atan2(dy, dx) - this->degorg;
        if (theta < 0.0) {
            theta = pi * 2 + theta;
        }
        if (theta < 0.0) {
            theta = pi * 2 + theta;
        }
        if (this->erase_requestp) {
            if (!this->erasingp) {
                this->erasingp = true;
                this->eraset = curt;
            } else if (curt - this->eraset > 500LL) {
                this->erase_requestp = false;
                this->erasingp = false;
                this->degorg = theta;
                theta -= this->degorg;
                this->degcur = -999.0;
                this->n = this->newn;
            }
        }
        if (this->degcur == -999.0) {
            this->degcur = theta;
            this->degcount = 0.0;
            this->lastdd = 0.0;
        } else {
            double dd = 0.0;
            if (!(std::abs(theta - this->degcur) > pi)) {
                dd = theta - this->degcur;
            }
            this->degcount = dd * this->lastdd >= 0.0 ? this->degcount + dd : 0.0;
            this->degcur = theta;
            this->lastdd = dd;
        }
        if (std::abs(this->degcount) >= pi * 2) {
            if (this->degcount > pi * 2) {
                this->degcount -= pi * 2;
                this->newn = this->n + 1;
                if (this->newn <= 30) {
                    this->erase_requestp = true;
                    this->erasedir = true;
                }
            } else {
                this->degcount += pi * 2;
                this->newn = this->n - 1;
                if (this->newn >= 1) {
                    this->erase_requestp = true;
                    this->erasedir = false;
                }
            }
        }
        dtheta = pi * 2 / (double)this->n;
        caxis = (int)(theta / dtheta + 0.5);
        thetaref = (double)caxis * (pi * 2) / (double)this->n;
        if ((mytheta = theta - thetaref) < 0.0) {
            mytheta = -mytheta;
        }
        if ((val = (float)(rad / this->maxrad)) > 1.0f) {
            val = 1.0f;
        }
        if (val < 0.0f) {
            val = 0.0f;
        }
        if (this->mbutton) {
            val = 1.0f - val;
        }
        if (this->erasingp) {
            std::int64_t dt = curt - this->eraset;
            std::int64_t dur = 500LL;
            dt = dur - dt;
            std::int64_t top = dt * dt * dt;
            std::int64_t bot = dur * dur * dur;
            float v = (float)top / (float)bot;
            if ((v = 1.0f - v) < 0.0f) {
                v = 0.0f;
            }
            if (v > 1.0f) {
                v = 1.0f;
            }
            int myr = (int)((float)this->bigr * v + 0.5f);
            if (this->n > 1) {
                i = 0;
                while (i < this->n) {
                    int darc = (this->erasedir ? -1 : 1) * (int)((double)(((float)(360 / (this->n - 1)) + 0.5f) * v) + this->degorg * pi / 180.0);
                    int arc = (int)((float)i * 360.0f / (float)this->n + 0.5f);
                    this->offgb->setColor(Color::black);
                    this->offgb->fillArc(this->cx - myr, this->cy - myr, myr * 2, myr * 2, arc, darc);
                    this->offgb->setColor(this->blend(this->bgcol, Color::white, v));
                    this->offgb->fillArc(this->cx - myr, this->cy - myr, myr * 2, myr * 2, arc + darc, 1);
                    ++i;
                }
            } else {
                this->offgb->setColor(Color::black);
                this->offgb->fillRect(0, 0, r.width, r.height);
            }
        } else {
            Color col = this->blend(Color::white, Color::black, val);
            this->offgb->setColor(col);
            this->offgb->setColor(col);
            i = 0;
            while (i < this->n) {
                int x = ox + (int)(rad * std::cos(dtheta * (double)i - mytheta + this->degorg));
                int y = oy + (int)(rad * std::sin(dtheta * (double)i - mytheta + this->degorg));
                int x1 = x;
                int y1 = y;
                x = ox + (int)(rad * std::cos(dtheta * (double)i + mytheta + this->degorg));
                y = oy + (int)(rad * std::sin(dtheta * (double)i + mytheta + this->degorg));
                int x2 = x;
                int y2 = y;
                this->offgb->drawLine(x1, y1, x2, y2);
                ++i;
            }
        }
        this->offgb->finish();
        g.drawImage(this->backim, 0, 0, this);
        double myt2 = (double)((curt - this->startt) % 10000LL) / 10000.0;
        if (!this->erasingp) {
            double dstart = myt2 * pi * 2.0;
            double rad2 = rad * 2.0;
            double rad0 = r.width / 2;
            double rad3 = 2.0 * std::sqrt(rad0 * rad0 + rad0 * rad0);
            g.setColor(this->bgcol);
            dstart += dtheta / 2.0;
            i = 0;
            while (i < this->n) {
                int j = 0;
                double s = std::sin(dstart + dtheta * (double)i);
                double c = std::cos(dstart + dtheta * (double)i);
                this->xb[j] = ox + (int)(rad2 * c);
                this->yb[j++] = oy + (int)(rad2 * s);
                this->xb[j] = ox + (int)(rad3 * c);
                this->yb[j++] = oy + (int)(rad3 * s);
                s = std::sin(dstart + dtheta * (double)(i + 1));
                c = std::cos(dstart + dtheta * (double)(i + 1));
                this->xb[j] = ox + (int)(rad3 * c);
                this->yb[j++] = oy + (int)(rad3 * s);
                this->xb[j] = ox + (int)(rad2 * c);
                this->yb[j++] = oy + (int)(rad2 * s);
                this->xb[j] = this->xb[0];
                this->yb[j] = this->yb[0];
                g.fillPolygon(this->xb, this->yb, 4);
                ++i;
            }
        }
        g.setFont(this->myf);
        g.setColor(Color::getHSBColor((float)myt2, 1.0f, 1.0f));
        g.drawString(this->curdstr, ox + (int)(rad * std::cos(theta - myt2 * (pi * 2) + this->degorg)), oy + (int)(rad * std::sin(theta - myt2 * (pi * 2) + this->degorg)));
        g.drawImage(this->shisim, 8, 8, this);
        g.setColor(Color::darkGray);
        g.drawImage(this->mimg[this->curmo_index], this->mx - this->mimgw - 2, this->my - this->mimgh, this);
        g.drawImage(this->maedaim, r.width - this->maedaimw + 2, r.height - this->maedaimh - 4, this);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
        this->offg->finish();
        gv.drawImage(this->im, 0, 0, this);
    }

    void updatedate() {
        Date d(clock());
        this->bounds();
        Date dd(d.getYear(), 11, 1);
        bool bugp = false;
        if (dd.getDate() == 2) {
            std::clog << "Registered strange bug" << '\n';
            bugp = true;
        }
        std::clog << "today is: " << d.getMonth() << "." << d.getDate() << "." << d.getDay() << '\n';
        Date sd = d;
        this->curdt_index = sd.getDate();
        this->curmo_index = sd.getMonth();
        this->curdy_index = sd.getDay();
        this->curdstr = std::to_string(this->curdt_index);
        std::clog << "today is: " << this->curdt_index << "/" << this->curmo_index << '\n';
    }
public:
    void init(const std::string& directory) override { resources = directory; }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override {
        if (!engine) {
            sample = wall;
            load(resources);
            nextUpdate = mono;
        }
        if (suspended || mono < nextUpdate) return false;
        if (mono - nextUpdate > 240) nextUpdate = mono;
        while (nextUpdate <= mono) {
            sample = wall - static_cast<std::int64_t>(mono - nextUpdate);
            redraw(graphics);
            nextUpdate += sleep;
        }
        return true;
    }
    bool advanceBeforeInput() const override { return true; }
    void handleEvent(Event e, std::int64_t now) override {
        IdlePanel::handleEvent(e, now);
        if (e.id == 401) keyDown(e, e.key);
        if (e.id == 504) mouseEnter(e, e.x, e.y);
        if (e.id == 505) mouseExit(e, e.x, e.y);
    }
    int inspect(int field) const override {
        switch (field) {
            case 0: return n;
            case 1: return curmo_index;
            case 2: return curdt_index;
            case 3: return erasingp;
            case 4: return mbutton;
            default: return -1;
        }
    }
};

class cal6 : public Artwork {
    cal6panel panel;
public:
    void init(const std::string& resources) override { panel.init(resources); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return panel.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { panel.handleEvent(event, now); }
    bool advanceBeforeInput() const override { return panel.advanceBeforeInput(); }
    int inspect(int field) const override { return panel.inspect(field); }
};
}

AppletPage page() { return {"Calendar #6 Snowflake", 400, 400, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new cal6); }
