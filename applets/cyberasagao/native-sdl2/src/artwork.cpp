// Java applet, panel, and page boundaries follow the recovered CFR source.
#include "garden.hpp"
#include "calendar.hpp"
#include "text-component.hpp"

#include <map>
#include <memory>

namespace cyberasagao {
namespace {

struct CyberAsagao;
struct MainPanel;
struct Page;

struct IdlePanel {
    bool dragp = false, mbutton = false, disableidlep = false;
    int mx = 0, my = 0;
    const int sleep = 10;
    void pause() { this->disableidlep = true; }
    void unpause() { this->disableidlep = false; }
    void handleEvent(Event e) {
        switch (e.id) {
            case 501:
            case 506:
            case 502:
            case 503:
                this->dragp = e.id == 506;
                this->mbutton = e.id == 501 || e.id == 506;
                this->mx = e.x;
                this->my = e.y;
                break;
        }
    }
};

struct StatusPanel {
    MainPanel* mp = nullptr;
    Color c;
    Font butf{"System", 0, 12};
    int divx = 0, divw = 0;

    explicit StatusPanel(Color a) : c(a) {}
    Rectangle bounds() const { return {0, 0, 400, 24}; }
    void paint(Graphics& g) { this->redraw(g); }
    void redraw(Graphics& g);
    void handleEvent(Event e, Graphics& g);
    bool keyDown(Event e, int key);
    void repaint() {}
};

struct MenuPanel {
    MainPanel* mp = nullptr;
    const std::array<std::string, 6> names{{"cover", "leaf", "flower", "paint", "text", "send"}};
    std::vector<Image> ims;
    int hspacing = 5, margx = 6, margy = 0;
    Rectangle rs[6]{};
    int curmode = -1, curhit = -1;
    bool initp = false;
    int mx = -1, my = -1;
    bool moved = false;

    Rectangle bounds() const { return {0, 0, 400, 44}; }
    bool keyDown(Event ev, int key);
    void readimgs(const std::string& assets);
    void computemargs();
    bool mouseMove(Event e, int x, int y, Graphics& g);
    void drawhighlrects(Graphics& g);
    bool mouseDown(Event e, int x, int y, Graphics& g);
    bool mouseUp(Event e, int x, int y, Graphics& g);
    void paint(Graphics& g);
};

struct MainPanel : IdlePanel {
    CyberAsagao& ca;
    StatusPanel& sp;
    MenuPanel& menu;
    Garden gar;
    Page* curp = nullptr;
    std::vector<std::unique_ptr<Page>> v;
    std::unique_ptr<Page> wp;
    std::string gotostr;
    TextComponent ta{true}, tf{false};
    bool flip = false;
    std::string renderstr;
    std::unique_ptr<Random> ran;
    Image maedaim{nullptr, SDL_FreeSurface}, maeda2im{nullptr, SDL_FreeSurface};
    int maedaimw = 0, maedaimh = 0, maeda2imw = 0, maeda2imh = 0;
    bool loadp = false;
    Image im{nullptr, SDL_FreeSurface}, im2{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> frame, backing;
    bool first = true;
    std::int64_t now = 0;

    MainPanel(CyberAsagao& app, StatusPanel& s, MenuPanel& menu_, const std::string& assets,
              std::int64_t nt, bool deterministic);
    ~MainPanel();
    Rectangle bounds() const { return {0, 0, 400, 392}; }
    void paint(Graphics& g);
    void redraw(Graphics& gv);
    Graphics& getGraphics() { return *frame; }
    Graphics& offg2() { return *backing; }
    void rendermsg();
    Page* getpage(const std::string& s);
    Page* loadPage(const std::string& name);
    void gotopage(const std::string& s);
    bool keyDown(Event ev, int key);
    void mouseDown(Event ev, int x, int y);
    void mouseUp(Event ev, int x, int y);
    void repaint() {}
    void blitBacking(Graphics& g, int x = 0, int y = 0);
    void blitBacking(Graphics& g, int x, int y, int w, int h);
};

struct CyberAsagao : Artwork {
    StatusPanel status{Color::green};
    MenuPanel menu;
    std::unique_ptr<MainPanel> mp;
    std::string assets;
    Image menuim{nullptr, SDL_FreeSurface}, statusim{nullptr, SDL_FreeSurface}, mainim{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> menug, statusg, maing;
    int capture = -1;
    bool justMoved = false, justPressed = false, deterministic = false;
    double nextUpdate = 0;

    std::string str(const std::string& s) const {
        static const std::map<std::string, std::string> pinfo{
            {"0.1", "Color:"},
            {"0.2", "rendering..."},
            {"1", "@\u00c5"},
            {"2", "click to add leaf"},
            {"3", "click to add flower"},
            {"4", "write in freehand"},
            {"5", "click 'edit' to change text"},
            {"5.1", "edit"},
            {"5.2", "done"},
            {"6", "'send' is disabled"},
            {"6.1", "send"},
            {"6.2", "cancel"},
            {"6.3", "back"},
            {"6.4", "cannot"},
            {"6.5", "preview"},
            {"6.6", "image"},
            {"6.7", "Send to: "},
            {"7", "loading..."},
            {"1.1", "help"},
            {"1.2", "back"},
            {"8.1", "leaf"},
            {"8.11", "1. grow leaves"},
            {"8.2", "flower"},
            {"8.21", "2. grow asagao"},
            {"8.3", "paint"},
            {"8.31", "3. add freehand comments"},
            {"8.4", "text"},
            {"8.41", "4. write a message"},
            {"8.5", "send"},
            {"8.51", "5. send the card"},
            {"8.6", "from the keyboard:"},
            {"8.7", "'delete' key erases all elements in a layer"},
            {"8.8", "'<-' arrow key erases recent element in a layer"},
            {"10.1", "** send card cancelled **"},
            {"10.2", "** unable to send **"},
            {"10.3", "confirmation number is: "},
        };
        auto parameter = pinfo.find(s);
        return parameter == pinfo.end() ? ":)" : parameter->second;
    }
    std::string str(int n) const { return this->str(std::to_string(n)); }

    void init(const std::string& resources) override { this->assets = resources; }
    void setDeterministic(bool enabled) override { this->deterministic = enabled; }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override;
    void handleEvent(Event event, std::int64_t time) override;
    void textInput(const char* item) override;
    int inspect(int field) const override;
};

struct Page {
    StatusPanel& sp;
    MainPanel& mp;
    Rectangle bds;
    int mx = 0, my = 0;
    bool mbutton = false;
    std::string name, doc;
    Color statcol = Color::green;
    Rectangle statr, butr;
    std::array<Color, 11> cols{};
    std::string butstr;
    Font butf{"System", 0, 12};
    int mx2 = 0, my2 = 0;
    bool mbutton2 = false;
    Rectangle bds2;
    bool colsetp = false, butp = false;

    virtual ~Page() = default;
    virtual bool hastfs() {
        return false;
    }

    virtual void deleteinfo() {
    }

    virtual void deleteone() {
    }

    virtual void leavingfromcrucial() {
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

    Page(MainPanel& m, StatusPanel& s, std::string n, std::string d) : sp(s), mp(m) {
        this->name = n;
        this->doc = d;
        this->bds = m.bounds();
    }

    virtual void goingto() {
    }

    virtual void leavingfrom() {
    }

    virtual void mousedown(int x, int y) {
    }

    virtual void mouseup(int x, int y) {
    }

    void statdrawcol(Graphics& g) {
        if (!this->statr.width) {
            if (!this->bds2.width) {
                this->bds2 = this->sp.bounds();
            }
            if (this->bds2.width) {
                this->statr = Rectangle(this->bds2.width - 24, (this->bds2.height - 16) / 2, 16, 16);
            }
        }
        if (this->statr.width) {
            g.setColor(this->statcol);
            g.fillRect(this->statr.x, this->statr.y, this->statr.width, this->statr.height);
            g.setColor(Color::darkGray);
            g.drawRect(this->statr.x, this->statr.y, this->statr.width - 1, this->statr.height - 1);
            g.drawString(this->mp.ca.str("0.1"), this->statr.x - 4 - g.getFontMetrics().stringWidth("Color:"), 17);
        }
    }

    void statdrawbut(Graphics& g) {
        if (!this->butr.width) {
            if (!this->bds2.width) {
                this->bds2 = this->sp.bounds();
            }
            if (this->bds2.width) {
                this->butr = Rectangle(this->sp.divx + 16, (this->bds2.height - 20) / 2, this->bds2.width - this->sp.divx - 32, 19);
            }
        }
        if (this->butr.width) {
            g.setColor(Color::gray);
            g.fillRoundRect(this->butr.x, this->butr.y, this->butr.width, this->butr.height, 8, 8);
            g.setColor(Color::darkGray);
            g.drawRoundRect(this->butr.x, this->butr.y, this->butr.width - 1, this->butr.height - 1, 8, 8);
            g.setColor(Color::white);
            g.setFont(this->butf);
            g.drawString(this->butstr, this->butr.x + this->butr.width / 2 - g.getFontMetrics().stringWidth(this->butstr) / 2, 16);
        }
    }

    virtual void statdraw(Graphics& g) {
        this->statdrawcol(g);
    }

    void myHandleEvent(Event ev, Graphics& g) {
        switch (ev.id) {
            case 501:
            case 502:
            case 506: {
                this->drawstat(ev, g);
                return;
            }
        }
    }

    virtual void redraw(Graphics& g) {
        this->mx = this->mp.mx;
        this->my = this->mp.my;
        this->mbutton = this->mp.mbutton;
    }

    virtual void redrawrough(Graphics& g) {
        this->redraw(g);
    }

    virtual void calccols() {
        int i = 0;
        while (i < int(this->cols.size())) {
            this->cols[i] = this->blend(Color::green, Color::black, (float)i / (float)(int(this->cols.size()) - 1));
            ++i;
        }
    }

    void drawcolstat(Graphics& g) {
        int ch = this->bds2.height - 1;
        int cx = this->sp.divx;
        int cy = 0;
        int div = 8;
        int x = 2;
        if (!this->mbutton2) {
            this->sp.redraw(g);
            this->colsetp = false;
        }
        if (this->colsetp || this->mbutton2 && this->statr.inside(this->mx2, this->my2)) {
            this->colsetp = true;
            g.setColor(Color::white);
            x = cx;
            int i = 0;
            while (i < int(this->cols.size())) {
                Rectangle r = Rectangle(x, cy, div, ch);
                g.setColor(this->cols[i]);
                g.fillRect(x, cy, div, ch);
                if (r.inside(this->mx2, this->my2)) {
                    this->statcol = this->cols[i];
                    g.setColor(Color::white);
                    g.drawRect(x, cy, div - 1, ch - 1);
                }
                x += div;
                ++i;
            }
            g.setColor(this->statcol);
            g.fillRect(this->statr.x + 1, this->statr.y + 1, this->statr.width - 2, this->statr.height - 2);
        }
    }

    bool drawbutstat(Graphics& g) {
        if (this->mbutton2 && this->butr.inside(this->mx2, this->my2)) {
            g.setColor(Color::lightGray);
            this->butp = true;
            g.drawRoundRect(this->butr.x, this->butr.y, this->butr.width - 1, this->butr.height - 1, 8, 8);
        }
        if (!this->mbutton2 && this->butp) {
            g.setColor(Color::darkGray);
            this->butp = false;
            g.drawRoundRect(this->butr.x, this->butr.y, this->butr.width - 1, this->butr.height - 1, 8, 8);
            return true;
        }
        return false;
    }

    virtual void drawstat(Event ev, Graphics& g) {
        this->mx2 = ev.x;
        this->my2 = ev.y;
        this->bds2 = this->sp.bounds();
        this->mbutton2 = ev.id == 501 || ev.id == 506;
    }
};

struct CoverPage : Page {

    Color bc;
    bool bcsetp = false, helpp = false;
    Font f1{"System", 1, 12}, f2{"System", 0, 12};
    int minrot = 3, rot = 0, drot = minrot;
    std::int64_t lastt = 0, tlen = 5000;
    int hue = 0;
    std::int64_t tb = 0, td = 0, tb0 = 100, td0 = 100;
    Random ran{static_cast<std::uint64_t>(this->mp.now)};

    void myr(Graphics& g, int x, int y, int w, int h) {
        int d = 4;
        int n = h / d;
        int i = 0;
        while (i < n) {
            int v = (int)((float)i * 255.0f / (float)(n - 1));
            g.setColor(Color(v, v, v));
            g.fillRect(x, y + i * d, w, d);
            ++i;
        }
    }

    void dostr(Graphics& g, int x, int y, int w, int h, std::string s1, std::string s2) {
        g.setFont(this->f1);
        g.setColor(Color::gray);
        this->myr(g, x - w, y + 8, w, h - 8);
        g.setColor(Color::lightGray);
        g.drawString(s1, x - g.getFontMetrics().stringWidth(s1), 17);
        g.setColor(Color::white);
        g.setFont(this->f2);
        g.drawString(s2, x - 1 - 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }

    CoverPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void statdraw(Graphics& g) override {
        this->statdrawbut(g);
    }

    void endhelp() {
        this->helpp = false;
        this->butstr = this->mp.ca.str("1.1");
        this->sp.repaint();
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
        if (this->drawbutstat(g)) {
            this->helpp = !this->helpp;
            this->butstr = this->helpp ? this->mp.ca.str("1.2") : this->mp.ca.str("1.1");
            this->sp.repaint();
        }
    }

    void goingto() override {
        this->butstr = this->mp.ca.str("1.1");
        this->lastt = this->mp.now;
        this->helpp = false;
    }

    void blow(std::int64_t t) {
        if (t - this->tb > this->tb0) {
            this->drot += 3;
            this->tb = t;
        }
        if (this->drot > 90) {
            this->drot = 90 + (int)(this->ran.nextFloat() * 10.0f);
        }
    }

    void decay(std::int64_t t) {
        if (t - this->td > this->td0) {
            --this->drot;
            this->td = t;
            this->tb = t;
        }
        if (this->drot < this->minrot) {
            this->drot = this->minrot;
        }
    }

    void drawhelp(Graphics& g) {
        int i = 5;
        int uw = 71;
        const Rectangle* rs = this->mp.menu.rs;
        int uh = (this->bds.height - 100) / 5;
        g.setColor(Color::black);
        g.fillRect(0, 0, this->bds.width, this->bds.height);
        int y = 0;
        int x = uw / 5 + 4;
        i = 0;
        int h = uh;
        int w = 3;
        i = 1;
        this->dostr(g, rs[i].x + rs[i].width, y, w, h, this->mp.ca.str("8.1"), this->mp.ca.str("8.11"));
        ++i;
        h += uh;
        this->dostr(g, rs[i].x + rs[i].width, y, w, h, this->mp.ca.str("8.2"), this->mp.ca.str("8.21"));
        ++i;
        h += uh;
        this->dostr(g, rs[i].x + rs[i].width, y, w, h, this->mp.ca.str("8.3"), this->mp.ca.str("8.31"));
        ++i;
        h += uh;
        this->dostr(g, rs[i].x + rs[i].width, y, w, h, this->mp.ca.str("8.4"), this->mp.ca.str("8.41"));
        ++i;
        h += uh;
        this->dostr(g, rs[i].x + rs[i].width, y, w, h, this->mp.ca.str("8.5"), this->mp.ca.str("8.51"));
        g.setFont(this->f2);
        g.setColor(Color::red);
        int my = y + 48;
        g.drawString(this->mp.ca.str("8.6"), 8, this->bds.height - my - 30);
        g.setColor(Color::lightGray);
        g.drawString(this->mp.ca.str("8.7"), 16, this->bds.height - my - 15);
        g.drawString(this->mp.ca.str("8.8"), 16, this->bds.height - my);
        g.drawImage(this->mp.maeda2im, 8, this->bds.height - this->mp.maeda2imh - 8, &this->mp);
    }

    void redraw(Graphics& g) override {
        Page::redraw(g);
        this->bds = this->mp.bounds();
        if (this->helpp) {
            if (this->mbutton) {
                this->endhelp();
                return;
            }
            this->drawhelp(g);
            return;
        }
        int cx = this->bds.width / 2;
        int cy = this->bds.height / 2;
        int rad = this->bds.height / 2;
        if (!this->bcsetp) {
            this->bcsetp = true;
            this->bc = this->blend(Color::cyan, Color::green, 0.5f);
        }
        g.setColor(Color::black);
        g.fillRect(0, 0, this->bds.width, this->bds.height);
        std::int64_t t = this->mp.now;
        if (this->mbutton) {
            this->blow(t);
        }
        this->rot -= this->drot;
        this->lastt = t;
        int j = 0;
        int dshift = 0;
        int myd = 10;
        int dr = 16;
        int r = rad;
        while (r >= 0) {
            this->hue = (int)(t % 100000LL * 1000LL / 100000LL);
            Color c = Color::getHSBColor((float)this->hue / 1000.0f, 1.0f, 1.0f);
            ++this->hue;
            double rads = -pi * (double)(this->rot + dshift) / 180.0;
            if (this->hue == 1000) {
                this->hue = 0;
            }
            g.setColor(Color::white);
            if (j < 5) {
                g.fillArc(cx - r, cy - r, r * 2, r * 2, this->rot + dshift, myd);
            }
            ++j;
            g.setColor(c);
            g.drawArc(cx - r, cy - r, r * 2, r * 2, this->rot + dshift + myd, 72 - myd);
            dshift += 72;
            dshift %= 360;
            r -= dr;
        }
        g.drawImage(this->mp.maedaim, 0, this->bds.height - this->mp.maedaimh + 2, &this->mp);
        this->decay(t);
    }
};

struct LeafPage : Page {

    Leaf myl{0, 0, 100, getRGB(Color::green), 0.0f, 0};
    Random ran{static_cast<std::uint64_t>(this->mp.now)};
    Color backc, backc2{149, 227, 244}, backc3;
    bool backcsetp = false, backc3setp = false;
    int marg = 12, marg2 = this->marg * 2;

    void deleteinfo() override {
        if (this->mp.gar.lef.size() > 0) {
            this->mp.gar.lefdelete();
        }
    }

    void deleteone() override {
        if (this->mp.gar.lef.size() > 0) {
            this->mp.gar.delete1leaf();
        }
    }

    void goingto() override {
        this->calccols();
        this->statcol = this->cols[3];
        this->mp.unpause();
        this->mp.rendermsg();
        Graphics& g2 = this->mp.offg2();
        g2.setColor(Color::black);
        Rectangle bds = this->mp.bounds();
        g2.fillRect(0, 0, bds.width, bds.height);
        this->mp.gar.drawLeaves(g2);
    }

    LeafPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void calccols() override {
        int i = 0;
        while (i < int(this->cols.size())) {
            this->cols[i] = this->blend(this->blend(Color::green, Color::black, 0.4f), this->blend(Color::green, Color::yellow, 0.5f), (float)i / (float)(int(this->cols.size()) - 1));
            ++i;
        }
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
        this->drawcolstat(g);
    }

    void mousedown(int x, int y) override {
    }

    void mouseup(int x, int y) override {
        this->myl.x = x;
        this->myl.y = y;
        this->myl.rad = 80 + (int)(this->ran.nextFloat() * 60.0f);
        this->myl.color = getRGB(this->statcol);
        this->myl.rot = this->ran.nextFloat() * 360.0f;
        this->mp.gar.addLeaf(this->myl);
    }

    void redraw(Graphics& g) override {
        Page::redraw(g);
        if (!this->backcsetp) {
            this->backcsetp = true;
            this->backc = this->blend(Color::blue, this->blend(Color::black, Color::white, 0.05f), 0.05f);
        }
        if (!this->backc3setp) {
            this->backc3setp = true;
            this->backc3 = this->blend(this->backc, this->backc2, 0.5f);
        }
        this->bds = this->mp.bounds();
        Graphics& g2 = this->mp.offg2();
        this->mp.gar.drawNewLeaves(g2);
        this->mp.blitBacking(g);
        if (this == this->mp.curp) {
            g.setColor(this->statcol);
            g.drawLine(this->mx, 1, this->mx, this->bds.height - 1);
            g.drawLine(1, this->my, this->bds.width - 1, this->my);
        }
    }
};

struct FlowerPage : Page {

    Asagao myl{0, 0, 100, getRGB(Color::red), 0.0f, 0};

    void deleteinfo() override {
        if (this->mp.gar.asa.size() > 0) {
            this->mp.gar.asadelete();
        }
    }

    void deleteone() override {
        if (this->mp.gar.asa.size() > 0) {
            this->mp.gar.delete1asa();
        }
    }

    FlowerPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void calccols() override {
        int i = 0;
        while (i < int(this->cols.size())) {
            this->cols[i] = Color::getHSBColor((float)i / (float)int(this->cols.size()), 1.0f, 1.0f);
            ++i;
        }
    }

    void goingto() override {
        std::clog << "goingto called\n";
        Graphics& g = this->mp.offg2();
        g.setColor(Color::black);
        Rectangle bds = this->mp.bounds();
        this->mp.rendermsg();
        g.fillRect(0, 0, bds.width, bds.height);
        this->mp.gar.drawLeaves(g);
        this->mp.rendermsg();
        this->mp.gar.drawAsagaos(g);
        this->calccols();
        this->statcol = this->cols[int(this->cols.size()) - 1];
        this->mp.unpause();
    }

    void mousedown(int x, int y) override {
    }

    void mouseup(int x, int y) override {
        this->myl.rad = 35 + (int)(this->mp.ran->nextFloat() * 30.0f);
        this->myl.color = getRGB(this->statcol);
        this->myl.x = x;
        this->myl.y = y;
        this->myl.rot = (float)((double)this->mp.ran->nextFloat() * pi * 2.0 / 5.0);
        this->mp.gar.addAsagao(this->myl);
    }

    void redraw(Graphics& g) override {
        Page::redraw(g);
        this->bds = this->mp.bounds();
        Graphics& g2 = this->mp.offg2();
        this->mp.gar.drawNewAsagaos(g2);
        this->mp.blitBacking(g);
        if (this == this->mp.curp) {
            g.setColor(this->statcol);
            g.drawLine(this->mx, 1, this->mx, this->bds.height - 1);
            g.drawLine(1, this->my, this->bds.width - 1, this->my);
        }
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
        this->drawcolstat(g);
    }
};

struct PaintPage : Page {

    bool del1p = false, delallp = false, addptsp = false;
    std::int16_t xs[256]{}, ys[256]{};
    int npts = 0;

    void deleteone() override {
        if (this->mp.gar.pnt.nstrokes > 0) {
            this->del1p = true;
        }
    }

    void deleteinfo() override {
        if (this->mp.gar.pnt.nstrokes == 0) {
            return;
        }
        this->delallp = true;
    }

    void calccols() override {
        int j = 0;
        this->cols[j++] = Color::red;
        this->cols[j++] = Color::orange;
        this->cols[j++] = Color::pink;
        this->cols[j++] = Color::yellow;
        this->cols[j++] = Color::cyan;
        this->cols[j++] = Color::blue;
        this->cols[j++] = Color::green;
        int i = j;
        while (i < int(this->cols.size())) {
            this->cols[i] = this->blend(Color::darkGray, Color::white, (float)(i - j) / (float)(int(this->cols.size()) - 1 - j));
            ++i;
        }
        this->statcol = Color::white;
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
        this->drawcolstat(g);
    }

    PaintPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void goingto() override {
        Graphics& g = this->mp.offg2();
        this->calccols();
        g.setColor(Color::black);
        Rectangle bds = this->mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this->mp.gar.drawLeaves(g);
        this->mp.rendermsg();
        this->mp.gar.drawAsagaos(g);
        this->mp.rendermsg();
        this->mp.gar.renderpaint(g);
        this->mp.unpause();
    }

    void addpt(int x, int y) {
        if (int(sizeof(this->xs) / sizeof(*this->xs)) <= this->npts) {
            this->mp.gar.pnt.addstroke(this->xs, this->ys, this->npts, this->statcol);
            this->npts = 0;
        }
        if (this->npts > 0 && this->xs[this->npts - 1] == x && this->ys[this->npts - 1] == y) {
            return;
        }
        this->xs[this->npts] = (std::int16_t)x;
        this->ys[this->npts++] = (std::int16_t)y;
    }

    void drawpt(Graphics& g) {
        if (this->npts > 1) {
            g.drawLine(this->xs[this->npts - 1], this->ys[this->npts - 1], this->xs[this->npts - 2], this->ys[this->npts - 2]);
            return;
        }
        g.drawLine(this->xs[this->npts - 1], this->ys[this->npts - 1], this->xs[this->npts - 1], this->ys[this->npts - 1]);
    }

    void mousedown(int x, int y) override {
        this->addptsp = true;
        this->npts = 0;
    }

    void mouseup(int x, int y) override {
        this->addptsp = false;
        if (this->npts > 0) {
            this->mp.gar.pnt.addstroke(this->xs, this->ys, this->npts, this->statcol);
        }
        this->npts = 0;
    }

    void drawpen(Graphics& g, int x, int y) {
        g.setColor(this->statcol);
        g.drawLine(x, y, x + 2, y - 2);
        x += 2;
        y -= 2;
        if (!this->mbutton) {
            g.drawLine(x, y, x, y - 4);
            g.drawLine(x, y, x + 4, y);
            g.drawLine(x, y - 4, x + 4, y);
            g.setColor(Color::lightGray);
            g.drawLine(x + 4, y, x + 16, y - 12);
            g.drawLine(x, y - 4, x + 12, y - 16);
            return;
        }
        g.setColor(Color::lightGray);
        g.drawLine(x, y, x + 10, y - 10);
    }

    void redraw(Graphics& g) override {
        Color c;
        if (this->del1p) {
            c = this->statcol;
            this->mp.gar.pnt.delete1();
            this->goingto();
            this->statcol = c;
            this->del1p = false;
        } else if (this->delallp) {
            this->delallp = false;
            this->mp.gar.pnt.deleteall();
            c = this->statcol;
            this->goingto();
            this->statcol = c;
        }
        Page::redraw(g);
        this->bds = this->mp.bounds();
        if (this->addptsp) {
            Graphics& g2 = this->mp.offg2();
            this->addpt(this->mx, this->my);
            g2.setColor(this->statcol);
            this->drawpt(g2);
        }
        this->mp.blitBacking(g);
        this->drawpen(g, this->mx + 1, this->my - 1);
    }
};

struct TextPage : Page {

    bool editp = false, deltextp = false;
    int kn = 6;
    Rectangle textr;
    bool dragp = false;
    int lastmx = 0, lastmy = 0;
    std::int64_t lastt = 0;
    bool flip = false;

    void deleteinfo() override {
        if (!this->editp) {
            this->deltextp = true;
        }
    }

    bool hastfs() override {
        return this->editp;
    }

    void activatetext() {
        if (this->editp) {
            return;
        }
        this->editp = true;
        this->mp.ta.setText(this->mp.gar.txt.str);
        this->mp.ta.move(0, 0);
        this->butstr = this->mp.ca.str("5.2");
        this->sp.repaint();
        this->mp.pause();
        int b = this->mp.gar.txt.str.size();
        this->mp.ta.select(b, b);
        this->mp.ta.requestFocus();
    }

    void leavingfromcrucial() override {
        this->mp.gar.txt.str = this->mp.ta.getText();
    }

    void deactivatetext() {
        if (!this->editp) {
            return;
        }
        this->editp = false;
        this->leavingfromcrucial();
        this->mp.ta.move(1000, 0);
        this->mp.ta.blur();
        this->butstr = this->mp.ca.str("5.1");
        this->sp.repaint();
        this->mp.unpause();
    }

    void statdraw(Graphics& g) override {
        this->statdrawbut(g);
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
        if (this->drawbutstat(g)) {
            if (this->editp) {
                this->deactivatetext();
                return;
            }
            this->activatetext();
        }
    }

    TextPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void leavingfrom() override {
        this->deactivatetext();
    }

    void goingto() override {
        Graphics& g = this->mp.offg2();
        this->mp.unpause();
        this->mp.rendermsg();
        g.setColor(Color::black);
        Rectangle bds = this->mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this->mp.gar.drawLeaves(g);
        this->mp.rendermsg();
        this->mp.gar.drawAsagaos(g);
        this->mp.rendermsg();
        this->mp.gar.renderpaint(g);
        this->butstr = "edit";
        this->deactivatetext();
    }

    void redraw(Graphics& g) override {
        int m = 4;
        Page::redraw(g);
        this->bds = this->mp.bounds();
        Point& loc = this->mp.gar.txt.loc;
        std::int64_t t = this->mp.now;
        if (t - this->lastt > 250LL) {
            this->flip = !this->flip;
            this->lastt = t;
        }
        this->mp.blitBacking(g);
        if (this->flip) {
            g.setColor(Color::lightGray);
        } else {
            g.setColor(Color::darkGray);
        }
        this->textr.reshape(loc.x - this->kn - m - 2, loc.y - m, this->kn + m * 2, this->kn + m * 2);
        g.fillRect(loc.x - this->kn - 2, loc.y, this->kn, this->kn);
        g.setColor(Color::white);
        if (this->deltextp) {
            this->mp.gar.txt.str = "";
            this->deltextp = false;
        }
        this->mp.gar.rendertext(g);
        if (!this->mbutton) {
            if (this->dragp) {
                this->mp.gar.txt.loc.translate(this->mx - this->lastmx, this->my - this->lastmy);
            }
            this->dragp = false;
        }
        if (this->mbutton && (this->dragp || this->textr.inside(this->mx, this->my))) {
            if (!this->dragp) {
                this->lastmx = this->mx;
                this->lastmy = this->my;
            }
            this->dragp = true;
            this->mp.gar.txt.loc.translate(this->mx - this->lastmx, this->my - this->lastmy);
        }
        this->lastmx = this->mx;
        this->lastmy = this->my;
        if (this->dragp) {
            g.setColor(Color::gray);
            g.fillRect(loc.x - this->kn - 2, loc.y, this->kn, this->kn);
        }
    }
};

struct WaitPage : Page {


    WaitPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
    }

    void statdraw(Graphics& g) override {
    }

    void drawstat(Event ev, Graphics& g) override {
    }

    void redraw(Graphics& g) override {
        Page::redraw(g);
        this->bds = this->mp.bounds();
        g.setColor(Color::black);
        g.fillRect(0, 0, this->bds.width, this->bds.height);
        g.setColor(Color::white);
        g.drawString(this->mp.ca.str(7), 16, 32);
    }
};

struct SendPage : Page {

    std::unique_ptr<CalendarPart> cal;
    Font myf{"System", 0, 12};
    bool sendingp = false;
    Color bc;
    std::string endmsg;
    int calv = 0, txtx = 0;
    bool editp = false, flip = false, senddonep = false;
    std::int64_t lastt = 0;
    void statdraw(Graphics& g) override {
        this->statdrawbut(g);
    }

    bool hastfs() override {
        return this->editp;
    }

    void didsend() {
        this->senddonep = false;
        this->butstr = "send";
        this->sp.repaint();
        this->mp.pause();
        this->sendingp = false;
        this->activatetext();
        this->mp.repaint();
    }

    void drawstat(Event ev, Graphics& g) override {
        Page::drawstat(ev, g);
    }

    SendPage(MainPanel& m, StatusPanel& s, std::string n, std::string d) : Page(m, s, n, d) {
        this->bc = this->blend(Color::cyan, Color::black, 0.5f);
    }

    void activatetext() {
        Rectangle bds = this->mp.bounds();
        this->calv = (int)((float)bds.height * 0.6f);
        if (this->editp) {
            return;
        }
        this->editp = true;
        this->mp.tf.setText(this->mp.gar.sendto);
        this->txtx = bds.width / 3 - 24;
        this->mp.tf.move(this->txtx, this->calv - 24);
        this->mp.pause();
        this->mp.tf.selectAll();
        this->mp.tf.requestFocus();
    }

    void deactivatetext() {
        if (!this->editp) {
            return;
        }
        this->editp = false;
        this->mp.tf.move(1000, 1000);
        this->mp.tf.blur();
        this->mp.gar.sendto = this->mp.tf.getText();
        this->mp.unpause();
    }

    void goingto() override {
        Graphics& g = this->mp.offg2();
        g.setColor(Color::black);
        Rectangle bds = this->mp.bounds();
        g.fillRect(0, 0, bds.width, bds.height);
        this->mp.gar.drawLeaves(g);
        this->mp.rendermsg();
        this->mp.gar.drawAsagaos(g);
        this->mp.rendermsg();
        this->mp.gar.renderpaint(g);
        this->mp.rendermsg();
        this->mp.getpage("text")->redrawrough(g);
        this->activatetext();
        this->sendingp = false;
        this->butstr = this->mp.ca.str("6.1");
        this->mp.repaint();
    }

    void leavingfrom() override {
        this->senddonep = false;
        this->deactivatetext();
    }

    void mousedown(int x, int y) override {
        if (this->cal && y > this->calv && this->editp) {
            this->cal->mymouse(x, y, true, this->mp.getGraphics());
        }
    }

    void mouseup(int x, int y) override {
        if (this->cal && y > this->calv && this->editp) {
            this->cal->mymouse(x, y, false, this->mp.getGraphics());
        }
    }

    void cstr(Graphics& g, std::string s, int x, int y) {
        if (s.empty()) {
            return;
        }
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    void redraw(Graphics& g) override {
        Page::redraw(g);
        this->bds = this->mp.bounds();
        int bw = this->bds.width;
        int bh = this->bds.height;
        Rectangle r = this->bds;
        this->calv = r.y = (int)((float)this->bds.height * 0.6f);
        r.height -= r.y;
        if (!this->cal) {
            this->cal.reset(new CalendarPart(r.x, r.y, r.width, r.height, this->mp.now));
        }
        g.setColor(Color::lightGray);
        g.fillRect(0, 0, bw, bh);
        int mw = (int)((float)bw * 0.4f);
        int mh = (int)((float)bh * 0.4f);
        g.setColor(Color::darkGray);
        int jx = (bw - mw) / 2;
        g.fillRect(jx, 32, mw, mh);
        g.setColor(Color::white);
        int jy = 48;
        this->cstr(g, this->mp.ca.str("6.4"), jx + mw / 2, jy);
        this->cstr(g, this->mp.ca.str("6.5"), jx + mw / 2, jy + 16);
        this->cstr(g, this->mp.ca.str("6.6"), jx + mw / 2, jy + 32);
        this->mp.blitBacking(g, jx, 32, mw, mh);
        g.setColor(Color::gray);
        g.drawRect(jx, 32, mw - 1, mh - 1);
        this->cal->paint(g);
        g.setFont(this->myf);
        g.setColor(Color::black);
        g.drawString(this->mp.ca.str("6.7"), this->txtx - g.getFontMetrics().stringWidth(this->mp.ca.str("6.7")) - 4, this->calv - 8);
        g.drawLine(0, 0, 0, bh);
        g.drawLine(bw - 1, 0, bw - 1, bh);
        g.drawLine(0, bh - 1, bw, bh - 1);
    }
};

void StatusPanel::redraw(Graphics& g) {
        Rectangle r = this->bounds();
        this->divx = r.width * 2 / 3;
        g.setFont(this->butf);
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, this->divx, r.height);
        g.setColor(Color::white);
        this->divw = r.width - this->divx - 1;
        g.fillRect(this->divx, 0, this->divw, r.height);
        g.setColor(Color::black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color::orange);
        g.drawString(this->mp->curp->doc, 8, 17);
        this->mp->curp->statdraw(g);
    }

bool StatusPanel::keyDown(Event ev, int key) {
        if (key == 8) {
            this->mp->curp->deleteinfo();
        }
        return true;
    }

void StatusPanel::handleEvent(Event e, Graphics& g) {
    this->mp->curp->myHandleEvent(e, g);
}

void MenuPanel::computemargs() {
        Rectangle r = this->bounds();
        int maxw = this->ims[0]->w;
        int maxh = this->ims[0]->h;
        int i = 0;
        while (i < int(this->ims.size())) {
            this->rs[i] = Rectangle();
            this->rs[i].width = this->ims[i]->w;
            this->rs[i].height = this->ims[i]->h;
            maxw = std::max(this->rs[i].width, maxw);
            maxh = std::max(this->rs[i].height, maxh);
            ++i;
        }
        this->margy = (r.height - maxh) / 2;
        int totalw = 0;
        int i2 = 0;
        while (i2 < int(this->ims.size())) {
            this->rs[i2].x = this->margx + totalw;
            this->rs[i2].y = this->margy;
            totalw += this->rs[i2].width + this->hspacing;
            ++i2;
        }
    }

bool MenuPanel::mouseMove(Event evt, int x, int y, Graphics& g) {
        int i = 0;
        while (i < int(this->ims.size())) {
            if (this->rs[i].inside(x, y) && this->curmode != i) {
                g.setColor(Color::red);
            } else if (this->curmode == i) {
                g.setColor(Color::orange);
            } else {
                g.setColor(Color::white);
            }
            if (i != 0) {
                g.drawRect(this->rs[i].x - 1, this->rs[i].y - 1, this->rs[i].width + 1, this->rs[i].height + 1);
            }
            ++i;
        }
        return true;
    }

void MenuPanel::drawhighlrects(Graphics& g) {
        int i = 0;
        while (i < int(this->ims.size())) {
            if (this->curmode == i) {
                g.setColor(Color::red);
            } else {
                g.setColor(Color::white);
            }
            if (i != 0) {
                g.drawRect(this->rs[i].x - 1, this->rs[i].y - 1, this->rs[i].width + 1, this->rs[i].height + 1);
                g.drawRect(this->rs[i].x - 2, this->rs[i].y - 2, this->rs[i].width + 3, this->rs[i].height + 3);
            }
            ++i;
        }
    }

bool MenuPanel::mouseDown(Event evt, int x, int y, Graphics& g) {
        int i = 0;
        while (i < int(this->ims.size())) {
            if (this->rs[i].inside(x, y)) {
                this->curhit = i;
                g.setColor(Color::darkGray);
            } else if (this->curmode == i) {
                g.setColor(Color::gray);
            } else {
                g.setColor(Color::white);
            }
            if (i != 0) {
                g.drawRect(this->rs[i].x - 2, this->rs[i].y - 2, this->rs[i].width + 3, this->rs[i].height + 3);
            }
            ++i;
        }
        return true;
    }

bool MenuPanel::mouseUp(Event evt, int x, int y, Graphics& g) {
        int i = 0;
        while (i < int(this->ims.size())) {
            if (i == this->curhit) {
                this->curmode = i;
            }
            ++i;
        }
        this->drawhighlrects(g);
        if (this->curhit != -1) {
            this->mp->gotopage(this->names[this->curhit]);
        }
        this->curhit = -1;
        return true;
    }

void MenuPanel::paint(Graphics& g) {
        if (!this->initp) {
            this->computemargs();
            this->initp = true;
        }
        Rectangle r = this->bounds();
        g.setColor(Color::white);
        g.fillRect(0, 0, r.width, r.height);
        int i = 0;
        while (i < int(this->ims.size())) {
            g.drawImage(this->ims[i], this->rs[i].x, this->rs[i].y, this);
            g.setColor(Color::gray);
            g.drawRect(this->rs[i].x, this->rs[i].y, this->rs[i].width - 1, this->rs[i].height - 1);
            ++i;
        }
        this->drawhighlrects(g);
        g.setColor(Color::darkGray);
        g.drawRect(0, 0, r.width - 1, r.height - 1);
    }

bool MenuPanel::keyDown(Event ev, int key) {
        if (key == 8) {
            this->mp->curp->deleteinfo();
        } else if (key == 1006) {
            this->mp->curp->deleteone();
        }
        return true;
    }

void MenuPanel::readimgs(const std::string& assets) {
    if (this->ims.empty()) {
        for (const auto& name : this->names) this->ims.emplace_back(getImage(assets + name + ".gif"));
    }
}

MainPanel::MainPanel(CyberAsagao& app, StatusPanel& s, MenuPanel& menu_,
                     const std::string& assets, std::int64_t nt, bool deterministic)
    : ca(app), sp(s), menu(menu_), ran(new Random(deterministic ? 0 : std::uint64_t(nt))), now(nt) {
    this->gar.now = nt;
    this->wp.reset(new WaitPage(*this, s, "wait", ""));
    this->curp = this->wp.get();
    this->v.emplace_back(new CoverPage(*this, s, "cover", this->ca.str(1)));
    this->curp = this->v.back().get();
    this->curp->goingto();
    this->maedaim = getImage(assets + "maeda2.gif");
    this->maeda2im = getImage(assets + "maeda.gif");
    this->maedaimw = this->maedaim->w;
    this->maedaimh = this->maedaim->h;
    this->maeda2imw = this->maeda2im->w;
    this->maeda2imh = this->maeda2im->h;
}
MainPanel::~MainPanel() = default;

void MainPanel::blitBacking(Graphics& g, int x, int y) {
    this->backing->finish();
    g.drawImage(this->im2, x, y, this);
}

void MainPanel::blitBacking(Graphics& g, int x, int y, int w, int h) {
    this->backing->finish();
    g.drawImage(this->im2, x, y, w, h, this);
}

Page* MainPanel::getpage(const std::string& s) {
    Page* foundp = nullptr;
    for (auto& p : this->v) {
        if (p->name == s) {
            foundp = p.get();
            break;
        }
    }
    if (!foundp) {
        Graphics& g = this->getGraphics();
        Rectangle r = this->bounds();
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color::white);
        g.drawString(this->ca.str(7), 16, 32);
        foundp = this->loadPage(s);
    }
    return foundp;
}

void MainPanel::rendermsg() {
    if (this->renderstr.empty()) this->renderstr = this->ca.str("0.2");
    Graphics& g = this->getGraphics();
    g.setColor(this->flip ? Color::gray : Color::white);
    this->flip = !this->flip;
    g.drawString(this->renderstr, 16, 32);
}

void MainPanel::gotopage(const std::string& s) {
    Page* p = this->getpage(s);
    if (p->name == s) {
        if (p == this->curp) return;
        this->gotostr = s;
        const bool hastfs = this->curp->hastfs();
        Page* pp = this->curp;
        Rectangle r = this->bounds();
        Graphics& g = this->getGraphics();
        g.setColor(Color::black);
        g.fillRect(0, 0, r.width, r.height);
        this->flip = false;
        this->rendermsg();
        this->curp = p;
        if (hastfs) pp->leavingfromcrucial();
        p->goingto();
        pp->leavingfrom();
        if (this->ta.active || this->tf.active) SDL_StartTextInput();
    }
    this->sp.repaint();
}

Page* MainPanel::loadPage(const std::string& name) {
    Page* p = nullptr;
    if (!this->loadp) {
        this->v.emplace_back(new LeafPage(*this, this->sp, "leaf", this->ca.str(2)));
        this->v.emplace_back(new FlowerPage(*this, this->sp, "flower", this->ca.str(3)));
        this->v.emplace_back(new PaintPage(*this, this->sp, "paint", this->ca.str(4)));
        this->v.emplace_back(new TextPage(*this, this->sp, "text", this->ca.str(5)));
        this->v.emplace_back(new SendPage(*this, this->sp, "send", this->ca.str(6)));
        this->loadp = true;
    }
    for (auto& pp : this->v) {
        if (pp->name == name) return pp.get();
    }
    this->curp = this->wp.get();
    this->wp->redraw(this->getGraphics());
    return p ? p : this->getpage("cover");
}

bool MainPanel::keyDown(Event, int key) {
    if (this->ta.active) {
        this->ta.keyDown(key);
    } else if (this->tf.active) {
        this->tf.keyDown(key);
    } else if (key == 10 || key == 8 || key == SDLK_DELETE) {
        this->curp->deleteinfo();
    } else if (key == 1006) {
        this->curp->deleteone();
    }
    return false;
}
void MainPanel::mouseDown(Event, int x, int y) { this->curp->mousedown(x, y); }
void MainPanel::mouseUp(Event, int x, int y) { this->curp->mouseup(x, y); }

void MainPanel::paint(Graphics& g) {
    Rectangle r = this->bounds();
    this->ta.reshape(r.x, r.y, r.width, r.height);
    this->ta.move(r.width, r.height);
    this->tf.reshape(r.x + r.width / 3, r.height, r.width * 2 / 3, 24);
    this->tf.move(r.width, 0);
    g.setColor(Color::black);
    g.fillRect(0, 0, r.width, r.height);
    this->curp->redraw(g);
}
void MainPanel::redraw(Graphics& gv) {
    Rectangle r = this->bounds();
    if (!this->im) {
        this->im = createImage(r.width, r.height);
        this->im2 = createImage(r.width, r.height);
        this->frame.reset(new Graphics(Graphics::forImage(this->im, gv.typeface())));
        this->backing.reset(new Graphics(Graphics::forImage(this->im2, gv.typeface())));
        this->paint(*this->frame);
    }
    Graphics& g = *this->frame;
    const bool fixp = this->gar.lefdelp || this->gar.asadelp || this->gar.lefdel1p || this->gar.asadel1p;
    this->gar.setsize(r.width, r.height);
    // AWT also repaints when a paused page is made visible or its input is shown.
    this->curp->redraw(g);
    this->ta.draw(g);
    this->tf.draw(g);
    g.finish();
    gv.drawImage(this->im, 0, 0, this);
    if (fixp) {
        Color c = this->curp->statcol;
        this->curp->goingto();
        this->curp->statcol = c;
    }
}

bool CyberAsagao::run(Graphics& graphics, std::int64_t wall, double mono) {
    if (mono < this->nextUpdate) return false;
    if (!this->mp) {
        this->menu.readimgs(this->assets);
        this->mp.reset(new MainPanel(*this, this->status, this->menu, this->assets, wall, this->deterministic));
        this->status.mp = this->mp.get();
        this->menu.mp = this->mp.get();

        this->menuim = createImage(400, 44);
        this->mainim = createImage(400, 392);
        this->statusim = createImage(400, 24);
        this->menug.reset(new Graphics(Graphics::forImage(this->menuim, graphics.typeface())));
        this->maing.reset(new Graphics(Graphics::forImage(this->mainim, graphics.typeface())));
        this->statusg.reset(new Graphics(Graphics::forImage(this->statusim, graphics.typeface())));
    }
    this->mp->now = wall;
    this->mp->gar.now = wall;
    this->menu.paint(*this->menug);
    if (this->justPressed) {
        this->menu.mouseDown(Event(501, this->menu.mx, this->menu.my), this->menu.mx, this->menu.my, *this->menug);
    } else if (this->justMoved) {
        this->menu.mouseMove(Event(503, this->menu.mx, this->menu.my), this->menu.mx, this->menu.my, *this->menug);
    }
    this->menug->finish();

    this->mp->redraw(*this->maing);
    this->maing->finish();

    this->status.paint(*this->statusg);
    if (this->mp->curp->colsetp) this->mp->curp->drawcolstat(*this->statusg);
    this->statusg->finish();

    graphics.drawImage(this->menuim, 0, 0, this);
    graphics.drawImage(this->mainim, 0, 44, this);
    graphics.drawImage(this->statusim, 0, 436, this);
    this->nextUpdate = mono + this->mp->sleep;
    return true;
}

void CyberAsagao::handleEvent(Event event, std::int64_t time) {
    if (!this->mp) return;
    this->mp->now = time;
    this->mp->gar.now = time;
    if (event.id == 401) {
        this->mp->keyDown(event, event.key);
        return;
    }
    if (event.id != 501 && event.id != 502 && event.id != 503 && event.id != 506) return;
    const int area = event.y < 44 ? 0 : (event.y >= 436 ? 2 : 1);
    if (event.id == 501) this->capture = area;
    const int receiver = this->capture >= 0 ? this->capture : area;
    if (event.id == 502) this->capture = -1;
    if (receiver == 0) {
        this->menu.mx = event.x;
        this->menu.my = event.y;
        if (event.id == 501) {
            this->justPressed = true;
            this->menu.mouseDown(event, event.x, event.y, *this->menug);
        } else if (event.id == 502) {
            this->justPressed = false;
            this->justMoved = false;
            this->menu.mouseUp(event, event.x, event.y, *this->menug);
        } else if (event.id == 503) {
            this->justMoved = true;
        }
    } else if (receiver == 1) {
        this->justMoved = this->justPressed = false;
        event.y -= 44;
        if (event.id == 501 || event.id == 502) {
            TextComponent* widget = nullptr;
            if (this->mp->ta.bounds.inside(event.x, event.y)) widget = &this->mp->ta;
            else if (this->mp->tf.bounds.inside(event.x, event.y)) widget = &this->mp->tf;
            if (widget) {
                if (event.id == 501) widget->focusAtEnd();
                return;
            }
        }
        this->mp->IdlePanel::handleEvent(event);
        if (event.id == 501) this->mp->mouseDown(event, event.x, event.y);
        if (event.id == 502) this->mp->mouseUp(event, event.x, event.y);
    } else {
        this->justMoved = this->justPressed = false;
        event.y -= 436;
        this->status.handleEvent(event, *this->statusg);
    }
}

void CyberAsagao::textInput(const char* item) {
    if (!this->mp) return;
    if (this->mp->ta.active) this->mp->ta.replace(item);
    else if (this->mp->tf.active) this->mp->tf.replace(item);
}

int CyberAsagao::inspect(int field) const {
    if (!this->mp) return -1;
    switch (field) {
        case 0: return this->menu.curmode;
        case 1: return int(this->mp->gar.lef.size());
        case 2: return int(this->mp->gar.asa.size());
        case 3: return this->mp->gar.pnt.nstrokes;
        case 4: return this->mp->ta.active;
        case 5: return this->mp->tf.active;
        case 6: return int(this->mp->gar.txt.str.size());
        default: return -1;
    }
}

}
}

AppletPage page() { return {"CyberAsagao", 400, 460, true}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new cyberasagao::CyberAsagao);
}
