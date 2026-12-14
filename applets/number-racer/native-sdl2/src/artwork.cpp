// Number Racer's original gameplay and graphics methods follow the original Java classes.
#include "host.hpp"
#include <algorithm>
#include <cmath>
#include <iostream>
#include <sstream>
#include <vector>

namespace {
constexpr double pi = 3.14159265358979323846;

std::string hexByte(int value) {
    std::ostringstream stream;
    stream << std::hex << value;
    return stream.str();
}

struct Point { int x = 0, y = 0; };

// The original page starts with sound off and supplies no sound control.
// This port retains the authored lookup names for the unrecovered AU clips.
struct AudioClip {
    std::string name;
    AudioClip() = default;
    explicit AudioClip(std::string path) : name(std::move(path)) {}
    void play() const {}
    void stop() const {}
};

class IdlePanel3 : public Artwork {
protected:
    int cbw = 600, cbh = 320, cbx = 300, cby = 160;
    Rectangle cb{0, 0, cbw, cbh};
    int mx = 0, my = 0;
    bool mbutton = false, dragp = false;
    std::int64_t sample = 0;
    std::int64_t wallClock() const { return sample; }
    double calcval1(std::int64_t dt, std::int64_t idur, int imotiontype) {
        double bot;
        double top;
        bool tostartp = false;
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

class game3panel : public IdlePanel3 {
    friend class game3;
    std::int64_t curt{};
    std::int64_t tstart{};
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    int totalscore{};
    int maxlives{};
    int nlives = this->maxlives = 3;
    int thisscore{};
    int levelc = 1;
    bool nigorop = false;
    bool sndmixp = false;
    Color fgcol = Color::white;
    Color bgcol = Color::black;
    Color pyloncol = Color::orange;
    Color timecol = Color::green;
    int winstep = 2;
    Graphics* backimg = nullptr;
    std::int64_t gamestartt{};
    int nhit{};
    int scoreindx = -100;
    int scoreindy = -100;
    int scoreindtexty = -100;
    const std::int64_t timestep = 100LL;
    AudioClip sp2snd;
    std::int64_t sp2sndt{};
    std::vector<int> webcolhexarr{
        0xFFFFFF, 0xFFFFCE, 0xFFFF9C, 0xFFFF63, 0xFFFF31, 0xFFFF00, 0xFFCEFF, 0xFFCECE, 16764572, 16764515, 16764465, 16764416,
        0xFF9CFF, 16751822, 0xFF9C9C, 16751715, 16751665, 16751616, 0xFF63FF, 16737230, 16737180, 0xFF6363, 16737073, 16737024,
        0xFF31FF, 16724430, 16724380, 16724323, 0xFF3131, 16724224, 0xFF00FF, 16711886, 16711836, 16711779, 16711729, 0xFF0000,
        0xCEFFFF, 0xCEFFCE, 13565852, 13565795, 13565745, 13565696, 0xCECEFF, 0xCECECE, 0xCECE9C, 13553251, 13553201, 0xCECE00,
        13540607, 0xCE9CCE, 0xCE9C9C, 13540451, 13540401, 13540352, 13526015, 13525966, 13525916, 13525859, 13525809, 13525760,
        13513215, 13513166, 13513116, 13513059, 13513009, 13512960, 13500671, 0xCE00CE, 13500572, 13500515, 13500465, 0xCE0000,
        0x9CFFFF, 10289102, 0x9CFF9C, 10288995, 10288945, 10288896, 10276607, 0x9CCECE, 0x9CCE9C, 10276451, 10276401, 10276352,
        0x9C9CFF, 0x9C9CCE, 0x9C9C9C, 10263651, 10263601, 0x9C9C00, 10249215, 10249166, 10249116, 10249059, 10249009, 10248960,
        10236415, 10236366, 10236316, 10236259, 10236209, 10236160, 10223871, 10223822, 0x9C009C, 10223715, 10223665, 0x9C0000,
        0x63FFFF, 6553550, 6553500, 0x63FF63, 6553393, 6553344, 6541055, 6541006, 6540956, 6540899, 6540849, 6540800,
        6528255, 6528206, 6528156, 6528099, 6528049, 6528000, 0x6363FF, 6513614, 6513564, 0x636363, 0x636331, 0x636300,
        6500863, 6500814, 6500764, 0x633163, 0x633131, 6500608, 6488319, 6488270, 6488220, 0x630063, 6488113, 0x630000,
        0x31FFFF, 3276750, 3276700, 3276643, 0x31FF31, 3276544, 3264255, 3264206, 3264156, 3264099, 3264049, 3264000,
        3251455, 3251406, 3251356, 3251299, 3251249, 3251200, 3236863, 3236814, 3236764, 0x316363, 0x316331, 3236608,
        0x3131FF, 3224014, 3223964, 0x313163, 0x313131, 0x313100, 3211519, 3211470, 3211420, 3211363, 0x310031, 0x310000,
        65535, 65486, 65436, 65379, 65329, 65280, 52991, 52942, 52892, 52835, 52785, 52736,
        40191, 40142, 40092, 40035, 39985, 39936, 25599, 25550, 25500, 25443, 25393, 25344,
        12799, 12750, 12700, 12643, 12593, 12544, 255, 206, 156, 99, 49, 0
    };
    Color webcol[216]{};
    std::vector<int> webpinks{
        6, 12, 30, 24, 18, 19, 20, 32, 33, 13, 14, 25,
        26, 7
    };
    std::vector<int> webblues{
        162, 163, 198, 199
    };
    const int st_IDLE = 0;
    const int st_PLAY = 1;
    const int st_CONT = 2;
    const int st_GAMEOVER = 3;
    const int st_TIMEOUT = 4;
    const int st_WIN = 5;
    const int st_SHOWSCORES = 6;
    int state{};
    std::int64_t statecht{};
    bool statejustchangedp = false;
    std::string scorestr = "";
    int scoreposx{};
    std::vector<int> trackspec;
    std::vector<int> heightspec;
    std::vector<int> tspec;
    std::vector<int> tspectot;
    std::vector<int> b1;
    std::vector<int> b2;
    std::vector<int> x1s;
    std::vector<int> x2s;
    std::vector<int> ys;
    std::vector<int> x1sc;
    std::vector<int> x2sc;
    std::vector<int> ysc;
    std::vector<int> ph;
    int xscr[5]{};
    int yscr[5]{};
    Rectangle r1 = Rectangle();
    Rectangle r2 = Rectangle();
    Rectangle r3 = Rectangle();
    int lastgp2track = -1;
    int lastgp2height = -1;
    int maxnt = 65;
    int maxnm = 15;
    int maxdt = 1000;
    int tott{};
    int lanewidth{};
    std::vector<Color> cols;
    std::vector<Color> cols2;
    std::int64_t taccelstart = -1LL;
    std::int64_t tstartoff = -1LL;
    std::int64_t lastdt{};
    std::int64_t laststart{};
    bool lastcycstoppedp = false;
    std::int64_t lastcurt{};
    std::int64_t accel{};
    int curscore{};
    int pys[8]{};
    int pyas[8]{};
    int pxbs[8]{};
    int pxv[4]{};
    int pyv[4]{};
    Point pgrid[12][8]{};
    bool pinitp = false;
    Font f = Font("System", 0, 12);
    Rectangle butr = Rectangle();
    std::string topgamelist{};
    const int maxtgl = 10;
    int scores[10]{};
    int levels[10]{};
    std::string names[10]{};
    int shisw = 65;
    int shish = 12;
    Image shisim{nullptr, SDL_FreeSurface};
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
    Image jmim2{nullptr, SDL_FreeSurface};
    const std::vector<std::uint8_t> shischars{
        0x0a, 0x01, 0x4f, 0x01, 0x86, 0x01, 0x76, 0x01, 0x60, 0x01, 0x21, 0x3a, 0x01, 0x04,
        0x01, 0x90, 0x01, 0xd0, 0x01, 0x55, 0x01, 0x21, 0x01, 0x59, 0x01, 0x78, 0x01, 0x0d,
        0x03, 0x01, 0x26, 0x01, 0x3b, 0x01, 0x06, 0x01, 0x28, 0x01, 0x39, 0x01, 0x03, 0x06,
        0x01, 0x1f, 0x01, 0x64, 0x01, 0x5d, 0x01, 0x1f, 0x01, 0x37, 0x01, 0x50, 0x01, 0x52,
        0x01, 0x52, 0x01, 0x53, 0x01, 0x56, 0x01, 0x30, 0x01, 0x09, 0x01, 0x42, 0x01, 0x17,
        0x01, 0x0d, 0x01, 0x42, 0x01, 0x50, 0x01, 0x52, 0x01, 0x4e, 0x01, 0x41, 0x01, 0x15,
        0x05, 0x01, 0x1c, 0x01, 0x56, 0x01, 0x6f, 0x01, 0x67, 0x01, 0x46, 0x01, 0x08, 0x0a,
        0x01, 0x72, 0x01, 0xee, 0x01, 0x37, 0x02, 0x01, 0x69, 0x01, 0xe1, 0x01, 0x2b, 0x03,
        0x01, 0x8d, 0x01, 0xe0, 0x01, 0x13, 0x01, 0x97, 0x01, 0xcc, 0x01, 0x0c, 0x05, 0x01,
        0x3f, 0x01, 0xbb, 0x01, 0x70, 0x01, 0x3c, 0x01, 0x34, 0x01, 0xd6, 0x01, 0xc9, 0x01,
        0x75, 0x01, 0x77, 0x01, 0x78, 0x01, 0x7e, 0x01, 0x44, 0x01, 0x36, 0x01, 0xf5, 0x01,
        0x54, 0x01, 0x32, 0x01, 0xf6, 0x01, 0xab, 0x01, 0x73, 0x01, 0x7d, 0x01, 0x98, 0x01,
        0xb9, 0x01, 0x60, 0x03, 0x01, 0x4d, 0x01, 0xb9, 0x01, 0x87, 0x01, 0x5a, 0x01, 0x61,
        0x01, 0x9e, 0x01, 0xad, 0x01, 0x28, 0x08, 0x01, 0x1e, 0x01, 0xe7, 0x01, 0x93, 0x03,
        0x01, 0x75, 0x01, 0xf0, 0x01, 0x2b, 0x03, 0x01, 0x8d, 0x01, 0xe6, 0x01, 0x11, 0x01,
        0x9a, 0x01, 0xd4, 0x01, 0x0c, 0x04, 0x01, 0x13, 0x01, 0xce, 0x01, 0x7f, 0x02, 0x01,
        0x1b, 0x01, 0xe7, 0x01, 0x88, 0x05, 0x01, 0x36, 0x01, 0xfc, 0x01, 0x58, 0x01, 0x35,
        0x01, 0xff, 0x01, 0x58, 0x02, 0x01, 0x02, 0x01, 0x57, 0x01, 0xec, 0x01, 0x56, 0x01,
        0x00, 0x01, 0x3b, 0x01, 0xe1, 0x01, 0x5a, 0x03, 0x01, 0x07, 0x01, 0xa2, 0x01, 0xcb,
        0x01, 0x13, 0x07, 0x01, 0x6b, 0x01, 0xfa, 0x01, 0x38, 0x03, 0x01, 0x72, 0x01, 0xea,
        0x01, 0x25, 0x03, 0x01, 0x89, 0x01, 0xe2, 0x01, 0x11, 0x01, 0x96, 0x01, 0xd1, 0x01,
        0x0c, 0x04, 0x01, 0x76, 0x01, 0xeb, 0x01, 0x1e, 0x02, 0x01, 0x1d, 0x01, 0xe2, 0x01,
        0x88, 0x05, 0x01, 0x36, 0x01, 0xfc, 0x01, 0x56, 0x01, 0x34, 0x01, 0xfc, 0x01, 0x5e,
        0x04, 0x01, 0xa7, 0x01, 0xc9, 0x01, 0x0c, 0x01, 0xb0, 0x01, 0xc9, 0x05, 0x01, 0x27,
        0x01, 0xf4, 0x01, 0x69, 0x07, 0x01, 0xa6, 0x01, 0xd1, 0x01, 0x0b, 0x03, 0x01, 0x6e,
        0x01, 0xf9, 0x01, 0x9c, 0x01, 0x80, 0x01, 0x84, 0x01, 0x82, 0x01, 0xcd, 0x01, 0xda,
        0x01, 0x0f, 0x01, 0x97, 0x01, 0xd1, 0x01, 0x0c, 0x03, 0x01, 0x09, 0x01, 0xd2, 0x01,
        0xb3, 0x01, 0x01, 0x02, 0x01, 0x1c, 0x01, 0xdc, 0x01, 0xcb, 0x01, 0x82, 0x01, 0x84,
        0x01, 0x8c, 0x01, 0x42, 0x01, 0x00, 0x01, 0x34, 0x01, 0xf7, 0x01, 0x57, 0x01, 0x33,
        0x01, 0xfe, 0x01, 0x5b, 0x04, 0x01, 0x7f, 0x01, 0xec, 0x01, 0x2f, 0x01, 0xd3, 0x01,
        0x9e, 0x05, 0x01, 0x10, 0x01, 0xd9, 0x01, 0x9c, 0x06, 0x01, 0x0f, 0x01, 0xdb, 0x01,
        0xa5, 0x04, 0x01, 0x6f, 0x01, 0xf3, 0x01, 0x7d, 0x01, 0x61, 0x01, 0x63, 0x01, 0x61,
        0x01, 0xb8, 0x01, 0xdc, 0x01, 0x0f, 0x01, 0x97, 0x01, 0xd1, 0x01, 0x0c, 0x03, 0x01,
        0x38, 0x01, 0xfd, 0x01, 0x6c, 0x03, 0x01, 0x1d, 0x01, 0xde, 0x01, 0xb9, 0x01, 0x61,
        0x01, 0x63, 0x01, 0x68, 0x01, 0x31, 0x01, 0x00, 0x01, 0x38, 0x01, 0xf8, 0x01, 0x57,
        0x01, 0x34, 0x01, 0xfc, 0x01, 0x5e, 0x04, 0x01, 0x7e, 0x01, 0xed, 0x01, 0x35, 0x01,
        0xd2, 0x01, 0x98, 0x05, 0x01, 0x0f, 0x01, 0xd5, 0x01, 0xa2, 0x06, 0x01, 0x55, 0x01,
        0xfe, 0x01, 0x50, 0x04, 0x01, 0x72, 0x01, 0xe8, 0x01, 0x20, 0x03, 0x01, 0x86, 0x01,
        0xe1, 0x01, 0x11, 0x01, 0x97, 0x01, 0xd1, 0x01, 0x0c, 0x03, 0x01, 0x83, 0x01, 0xe9,
        0x01, 0x20, 0x03, 0x01, 0x1d, 0x01, 0xe2, 0x01, 0x84, 0x05, 0x01, 0x36, 0x01, 0xf7,
        0x01, 0x57, 0x01, 0x34, 0x01, 0xfc, 0x01, 0x5d, 0x04, 0x01, 0xa9, 0x01, 0xce, 0x01,
        0x11, 0x01, 0xb8, 0x01, 0xbd, 0x05, 0x01, 0x20, 0x01, 0xec, 0x01, 0x78, 0x01, 0x0d,
        0x01, 0x01, 0x03, 0x01, 0x09, 0x01, 0xd2, 0x01, 0xc7, 0x01, 0x0c, 0x04, 0x01, 0x73,
        0x01, 0xef, 0x01, 0x2c, 0x03, 0x01, 0x8d, 0x01, 0xe9, 0x01, 0x11, 0x01, 0x98, 0x01,
        0xd4, 0x01, 0x0b, 0x02, 0x01, 0x16, 0x01, 0xdf, 0x01, 0x86, 0x04, 0x01, 0x1d, 0x01,
        0xe5, 0x01, 0x88, 0x05, 0x01, 0x3a, 0x01, 0xfb, 0x01, 0x58, 0x01, 0x34, 0x01, 0xff,
        0x01, 0x58, 0x03, 0x01, 0x49, 0x01, 0xf6, 0x01, 0x6b, 0x01, 0x00, 0x01, 0x53, 0x01,
        0xe9, 0x01, 0x46, 0x04, 0x01, 0x88, 0x01, 0xde, 0x01, 0x1a, 0x01, 0x4a, 0x01, 0x6f,
        0x01, 0x1e, 0x01, 0x0c, 0x01, 0x21, 0x01, 0xa8, 0x01, 0xdd, 0x01, 0x2f, 0x05, 0x01,
        0x73, 0x01, 0xed, 0x01, 0x2c, 0x03, 0x01, 0x92, 0x01, 0xe7, 0x01, 0x0e, 0x01, 0x97,
        0x01, 0xcd, 0x01, 0x3c, 0x01, 0x40, 0x01, 0x33, 0x01, 0xa9, 0x01, 0xb0, 0x01, 0x0e,
        0x04, 0x01, 0x1c, 0x01, 0xe0, 0x01, 0xc5, 0x01, 0x64, 0x01, 0x67, 0x01, 0x67, 0x01,
        0x6c, 0x01, 0x38, 0x01, 0x35, 0x01, 0xf9, 0x01, 0x58, 0x01, 0x33, 0x01, 0xfa, 0x01,
        0xa2, 0x01, 0x62, 0x01, 0x65, 0x01, 0x86, 0x01, 0xc8, 0x01, 0x7f, 0x01, 0x03, 0x01,
        0x00, 0x01, 0x03, 0x01, 0x6a, 0x01, 0xbd, 0x01, 0x6b, 0x01, 0x40, 0x01, 0x49, 0x01,
        0x88, 0x01, 0xb3, 0x01, 0x3d, 0x01, 0x00, 0x01, 0x0e, 0x01, 0x55, 0x01, 0x7f, 0x01,
        0x87, 0x01, 0xae, 0x01, 0xa3, 0x01, 0x2b, 0x06, 0x01, 0x29, 0x01, 0x55, 0x01, 0x0e,
        0x03, 0x01, 0x33, 0x01, 0x51, 0x01, 0x06, 0x01, 0x36, 0x01, 0x45, 0x01, 0x1f, 0x01,
        0x57, 0x01, 0x78, 0x01, 0x6a, 0x01, 0x0e, 0x05, 0x01, 0x09, 0x01, 0x49, 0x01, 0x64,
        0x01, 0x65, 0x01, 0x65, 0x01, 0x66, 0x01, 0x6a, 0x01, 0x3a, 0x01, 0x11, 0x01, 0x59,
        0x01, 0x21, 0x01, 0x10, 0x01, 0x56, 0x01, 0x65, 0x01, 0x64, 0x01, 0x69, 0x01, 0x61,
        0x01, 0x30, 0x05, 0x01, 0x2c, 0x01, 0x65, 0x01, 0x77, 0x01, 0x72, 0x01, 0x5e, 0x01,
        0x16, 0x04, 0x01, 0x10, 0x01, 0x22, 0x01, 0x1e, 0x15, 0x01, 0x02, 0x26,
    };
    int cryptcode{};
    int hrs{};
    int mins{};
    int secs{};
    int realsecs{};
    std::string timestr{};
    AudioClip snds[37]{};
    AudioClip snds2[64]{};
    bool soundp = false;
    bool sndloadedp = false;
    bool newsoundp = true;
    std::vector<int> sndsubset{
        18, 20, 21, 14, 13, 9, 8
    };
    bool sndsubsetp = true;
    int th = 5;
    bool restartp = false;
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

    bool keyDown(Event ev, int key) {
        return true;
    }

    void sp(std::string s) {
        std::clog << s << '\n';
    }

    void dolevelinits(bool newracep) {
        if (newracep) {
            this->newrace((float)(this->levelc - 1) / 20.0f);
            return;
        }
        this->racereset();
    }

    Color gray(float val) {
        int g = (int)(val * 255.0f);
        Color c = Color(g, g, g);
        return c;
    }

    void sndplay2(int n) {
        if (!this->sndloadedp) {
            return;
        }
        if (!this->soundp) {
            return;
        }
        if (this->sndmixp) {
            this->snds[n].play();
            return;
        }
        if (!this->sp2snd.name.empty() && this->curt - this->sp2sndt < 500LL) {
            this->sp2snd.stop();
        }
        this->sp2snd = this->snds[n];
        this->sp2snd.play();
        this->sp2sndt = this->curt;
    }

    void buildwebcols() {
        int i = 0;
        while (i < 216) {
            this->webcol[i] = Color((this->webcolhexarr[i] >> 16) & 255, (this->webcolhexarr[i] >> 8) & 255, this->webcolhexarr[i] & 255);
            ++i;
        }
    }

    void drawwebcols(Graphics& g) {
        int n = 16;
        int dim = this->cbw / n;
        Font("System", 9, 0);
        int k = 0;
        while (k < 216) {
            int i = k % n;
            int j = k / n;
            g.setColor(this->webcol[k]);
            g.fillRect(i * dim, j * dim, dim, dim);
            g.setColor(Color::black);
            g.drawString(std::to_string(k), i * dim - 1, j * dim + dim - 2 - 1);
            g.setColor(Color::white);
            g.drawString(std::to_string(k), i * dim, j * dim + dim - 2);
            ++k;
        }
    }

    void statechange(int st) {
        this->statecht = this->curt;
        this->state = st;
        this->statejustchangedp = true;
    }

    void setscore(int newscore) {
        this->totalscore = newscore;
        this->scorestr = std::to_string(this->totalscore) + " L" + std::to_string(this->levelc);
        this->scoreposx = this->scoreindx - int(this->scorestr.size()) * 12 - 5;
    }

    void drawscore(Graphics& g) {
        g.setColor(Color::gray);
        this->zdraws2(g, this->scorestr, this->scoreposx, this->scoreindtexty, 2);
    }

    void drawlives(Graphics& g) {
        std::string s = std::to_string(this->nlives) + " MORE";
        g.setColor(Color::green);
        this->zdraws2(g, s, this->scoreindx + 8, this->scoreindtexty, 2);
    }

    void drawdecals(Graphics& g) {
        g.drawImage(this->shisim, 8, 9, this);
        g.drawImage(this->jmim, this->cbw - 14, this->cbh - 73, this);
    }

    void dogameinits() {
        this->dolevelinits(true);
        Color foo = this->blend(this->bgcol, this->pyloncol, 0.75f);
        Color foo2 = this->blend(this->bgcol, this->pyloncol, 0.25f);
        int i = 0;
        while (i < this->maxnm) {
            this->cols[i] = this->blend(foo, foo2, (float)i / (float)(this->maxnm - 1));
            this->cols2[i] = this->blend(foo, this->timecol, (float)i / (float)(this->maxnm - 1));
            ++i;
        }
    }

    int getpoints2(const std::vector<int>& d, const std::vector<int>& ls, const std::vector<int>& tls, int n, int start, int pace, int paceoff, std::vector<int>& vals, int m, int guess) {
        int i;
        int curlen = 0;
        int curind = 0;
        start += paceoff;
        if (guess == -1) {
            i = 0;
            while (i < n) {
                if (start >= curlen + ls[i]) {
                    curlen += ls[i];
                    ++i;
                    continue;
                }
                break;
            }
        } else {
            i = guess;
            curlen = tls[i];
            i = guess;
            while (i < n) {
                if (start >= curlen + ls[i]) {
                    curlen += ls[i];
                    ++i;
                    continue;
                }
                break;
            }
        }
        curind = i;
        int mystart = i;
        int cur = start;
        i = 0;
        while (i < m) {
            int ind2;
            if (curind < n && cur > curlen + ls[curind]) {
                curlen += ls[curind];
                ++curind;
            }
            if (curind >= n - 1) {
                while (i < m) {
                    vals[i] = d[n - 1];
                    ++i;
                }
                break;
            }
            int ind1 = curind;
            int base = ls[curind];
            int off = cur - curlen;
            if (ind1 >= n - 1) {
                ind1 = n - 1;
                ind2 = n - 1;
            } else {
                ind2 = ind1 == n - 2 ? ind1 : ind1 + 1;
            }
            vals[i] = d[ind1] < d[ind2] ? (int)((double)d[ind1] + (double)(d[ind2] - d[ind1]) * (1.0 - (std::cos(pi * (double)off / (double)base) + 1.0) / 2.0)) : (d[ind1] > d[ind2] ? (int)((double)d[ind1] + (double)(d[ind2] - d[ind1]) * (1.0 - (std::cos(pi * (double)off / (double)base) + 1.0) / 2.0)) : d[ind1]);
            cur += pace;
            ++i;
        }
        return mystart;
    }

    void racereset() {
        this->tstartoff = 0LL;
        this->lastdt = 0LL;
        this->accel = 0LL;
        this->tstart = wallClock();
        this->laststart = 0LL;
        this->taccelstart = -1LL;
        this->lastgp2track = -1;
        this->lastgp2height = -1;
        this->lastcycstoppedp = false;
    }

    void newrace(float complexity) {
        int nt = this->maxnt;
        int nm = this->maxnm;
        int dt = this->maxdt;
        this->racereset();
        if (this->trackspec.empty()) {
            this->trackspec.resize(nt);
            this->tspec.resize(nt);
            this->tspectot.resize(nt);
            this->heightspec.resize(nt);
            this->b1.resize(nm);
            this->b2.resize(nm);
            this->cols.resize(nm);
            this->cols2.resize(nm);
            this->x1s.resize(nm);
            this->x2s.resize(nm);
            this->ys.resize(nm);
            this->x1sc.resize(nm);
            this->x2sc.resize(nm);
            this->ysc.resize(nm);
            this->ph.resize(nm);
        }
        while (this->tott < 63000) {
            this->tott = 0;
            int i = 0;
            while (i < nt) {
                this->trackspec[i] = (int)((this->ran.nextFloat() - 0.5f) * (complexity * 250.0f + 150.0f));
                this->heightspec[i] = (int)(this->ran.nextFloat() * (0.0f + complexity * 250.0f));
                this->tspectot[i] = i == 0 ? 0 : this->tspectot[i - 1] + this->tspec[i - 1];
                this->tspec[i] = (int)(this->ran.nextFloat() * 0.5f * (1.0f - complexity) * (float)dt + (float)dt);
                this->tott += this->tspec[i];
                ++i;
            }
            this->sp("total time: " + std::to_string(this->tott));
            this->lanewidth = (int)((1.0f - complexity) * 30.0f + 70.0f);
        }
    }

    void drawgamefield(Graphics& g) {
        float h;
        int y;
        int x2;
        int x1;
        int start;
        std::int64_t tc;
        int nt = this->maxnt;
        int nm = this->maxnm;
        int dt = this->maxdt;
        std::int64_t newaccel = 0LL;
        g.setColor(this->bgcol);
        g.fillRect(0, 0, this->cbw, this->cbh);
        this->drawdecals(g);
        g.setColor(Color::darkGray);
        std::int64_t curt = tc = wallClock();
        int lw = this->lanewidth;
        if (this->lastcycstoppedp) {
            start = (int)this->laststart;
            this->tstartoff += curt - this->lastcurt;
        } else {
            start = (int)(curt - this->tstart - this->tstartoff + this->accel);
        }
        this->lastdt = (std::int64_t)start - this->laststart;
        this->laststart = start;
        this->lastcurt = curt;
        int thissec = (int)(curt - this->tstart) / 1000;
        int tracksec = start / 1000;
        this->curscore = 60 - thissec;
        if (tracksec > 59) {
            if (this->state == 1) {
                this->statechange(5);
            } else if (this->state == 0 || this->state == 6) {
                this->newrace(this->ran.nextFloat() * 0.8f);
            }
        }
        if (thissec > 59) {
            this->statechange(4);
        }
        int motion = 300;
        int pace = dt / nm;
        if (this->mbutton && !this->lastcycstoppedp) {
            std::int64_t wt;
            if (this->taccelstart == -1LL) {
                this->taccelstart = curt;
            }
            if ((wt = curt - this->taccelstart) > 3000LL) {
                wt = 3000LL;
            }
            motion = (int)(300LL - 100LL * wt / 3000LL);
            newaccel = (std::int64_t)(pace * 4) * this->lastdt * wt / 600LL / 3000LL;
        } else {
            this->taccelstart = -1LL;
        }
        this->lastgp2track = this->getpoints2(this->trackspec, this->tspec, this->tspectot, nt, start, pace, 0, this->b1, nm, this->lastgp2track);
        this->lastgp2height = this->getpoints2(this->heightspec, this->tspec, this->tspectot, nt, start, pace, 0, this->b2, nm, this->lastgp2height);
        int i = 0;
        while (i < nm) {
            int x12 = this->b1[i] - lw;
            int x22 = this->b1[i] + lw;
            int y2 = this->b2[i] - (nm - 1 - i) * 15;
            this->x1sc[i] = x12;
            this->x2sc[i] = x22;
            this->ysc[i] = y2;
            ++i;
        }
        float a = (float)(start % motion) / (float)motion;
        int ylev = this->cbh / 3;
        int lasttval = (start + pace * (nm - 2)) / 1000;
        i = nm - 2;
        while (i >= 0) {
            int tval = (start + pace * i) / 1000;
            x1 = (int)(a * (float)(this->x1sc[i] - this->x1sc[i + 1]) + (float)this->x1sc[i + 1] + 0.5f);
            x2 = (int)(a * (float)(this->x2sc[i] - this->x2sc[i + 1]) + (float)this->x2sc[i + 1] + 0.5f);
            y = (int)(a * (float)(this->ysc[i] - this->ysc[i + 1]) + (float)this->ysc[i + 1] + 0.5f);
            h = (float)(i + 1) * a + (1.0f - a) * (float)(i + 2);
            x1 = (int)((float)x1 / h + 0.5f);
            x2 = (int)((float)x2 / h + 0.5f);
            y = (int)((float)y / h + 0.5f);
            this->ph[i] = (int)(70.0f / h + 0.5f);
            int b = this->ph[i] / 5;
            this->x1s[i] = this->cbx + x1 * 2;
            this->x2s[i] = this->cbx + x2 * 2;
            this->ys[i] = ylev - y;
            x1 = this->x1s[i];
            x2 = this->x2s[i];
            y = this->ys[i];
            g.setColor(this->bgcol);
            g.fillRect(x1, y, x2 - x1, this->cbh);
            g.setColor(this->cols[i]);
            g.drawLine(0, y, x1, y);
            g.drawLine(this->cbw, y, x2, y);
            g.setColor(this->cols2[i]);
            if (lasttval != tval) {
                this->zdraws(g, std::to_string(tval + 1), x2, y - 7 * b, b);
                if (tval + 1 > 9) {
                    this->zdraws(g, std::to_string(tval + 1), x1 - b * 11, y - 7 * b, b);
                } else {
                    this->zdraws(g, std::to_string(tval + 1), x1 - b * 5, y - 7 * b, b);
                }
            } else {
                g.setColor(this->pyloncol);
                g.drawLine(x1, y - this->ph[i] / 2, x1, y);
                g.drawLine(x2, y - this->ph[i] / 2, x2, y);
            }
            lasttval = tval;
            --i;
        }
        i = 0;
        while (i < 2) {
            x1 = this->x1sc[i];
            x2 = this->x2sc[i];
            y = this->ysc[i];
            h = i + 1;
            x1 = (int)((float)x1 / h + 0.5f);
            x2 = (int)((float)x2 / h + 0.5f);
            y = (int)((float)y / h + 0.5f);
            this->x1sc[i] = this->cbx + x1 * 2;
            this->x2sc[i] = this->cbx + x2 * 2;
            this->ysc[i] = ylev - y;
            ++i;
        }
        int dx1 = this->x2sc[0] - this->x1sc[0];
        int dx2 = this->x2sc[1] - this->x1sc[1];
        int a1 = dx1 / 2 + this->x1sc[0];
        int a2 = dx2 / 2 + this->x1sc[1];
        int xcent = a1;
        int dm = this->mx - xcent;
        if (this->state == 0 || this->state == 6) {
            dm = 0;
        }
        int l1 = (a1 += dm) - (int)((double)dx1 * 0.2);
        int l2 = (a2 += dm * dx2 / dx1) - (int)((double)dx2 * 0.2);
        int r1 = a1 + (int)((double)dx1 * 0.2);
        int r2 = a2 + (int)((double)dx2 * 0.2);
        if (l1 - 10 < this->x1sc[0] || l2 - 10 < this->x1sc[1] || r1 + 10 > this->x2sc[0] || r2 + 10 > this->x2sc[1]) {
            if (curt % 500LL > 250LL) {
                g.setColor(Color::darkGray);
            } else {
                g.setColor(Color::red);
            }
            this->tstartoff += this->lastdt;
            this->lastcycstoppedp = true;
        } else {
            g.setColor(this->fgcol);
            this->lastcycstoppedp = false;
            if (this->mbutton) {
                this->accel += newaccel;
            }
        }
        if (thissec > 56 && curt % 500LL > 250LL) {
            g.setColor(Color::lightGray);
        }
        this->drawpstr(g, thissec > 9 ? std::to_string(thissec) : "0" + std::to_string(thissec), a1 - (int)((double)dx1 * 0.2), a1 + (int)((double)dx1 * 0.2), a2 - (int)((double)dx2 * 0.2), a2 + (int)((double)dx2 * 0.2), this->ysc[0] - this->ysc[1], this->ysc[0]);
    }

    void drawpstr(Graphics& g, std::string str, int a, int c, int d, int f, int e, int ylevel) {
        int s;
        int j;
        int i;
        int n = 8;
        int nbloks = 12;
        if (e == 0) {
            return;
        }
        if (!pinitp) {
            i = 0;
            while (i < 12) {
                j = 0;
                while (j < 8) {
                    pgrid[i][j] = Point();
                    ++j;
                }
                ++i;
            }
            pinitp = true;
        }
        i = 0;
        while (i < n) {
            pys[i] = 4096 * i / (i + 3);
            ++i;
        }
        int m1 = (d - a) * 4096 / e;
        int m2 = (f - c) * 4096 / e;
        i = 0;
        while (i < n) {
            int y = pys[i] * e / 4096;
            pys[i] = ylevel - y;
            pyas[i] = m1 * y / 4096 + a;
            pxbs[i] = m2 * y / 4096 + c;
            ++i;
        }
        i = 0;
        while (i < n) {
            j = 0;
            while (j < nbloks) {
                pgrid[j][i].x = (pxbs[i] - pyas[i]) * j / (nbloks - 1) + pyas[i];
                pgrid[j][i].y = pys[i];
                ++j;
            }
            ++i;
        }
        char ch1 = str[0];
        char ch2 = str[1];
        int ss = s = (ch1 - 48) * 5;
        j = 6;
        while (j >= 0) {
            s = ss;
            i = 0;
            while (i < 5) {
                if (this->ff[s] == 1) {
                    pxv[0] = pgrid[i][j].x;
                    pyv[0] = pgrid[i][j].y;
                    pxv[1] = pgrid[i + 1][j].x;
                    pyv[1] = pgrid[i + 1][j].y;
                    pxv[2] = pgrid[i + 1][j + 1].x;
                    pyv[2] = pgrid[i + 1][j + 1].y;
                    pxv[3] = pgrid[i][j + 1].x;
                    pyv[3] = pgrid[i][j + 1].y;
                    g.fillPolygon(pxv, pyv, 4);
                }
                ++s;
                ++i;
            }
            ss += 215;
            --j;
        }
        ss = s = (ch2 - 48) * 5;
        j = 6;
        while (j >= 0) {
            s = ss;
            i = 0;
            while (i < 5) {
                if (this->ff[s] == 1) {
                    pxv[0] = pgrid[i + 6][j].x;
                    pyv[0] = pgrid[i + 6][j].y;
                    pxv[1] = pgrid[i + 1 + 6][j].x;
                    pyv[1] = pgrid[i + 1 + 6][j].y;
                    pxv[2] = pgrid[i + 1 + 6][j + 1].x;
                    pyv[2] = pgrid[i + 1 + 6][j + 1].y;
                    pxv[3] = pgrid[i + 6][j + 1].x;
                    pyv[3] = pgrid[i + 6][j + 1].y;
                    g.fillPolygon(pxv, pyv, 4);
                }
                ++s;
                ++i;
            }
            ss += 215;
            --j;
        }
    }

    bool dobut(Graphics& g, std::string s, bool mb, std::int64_t curt) {
        int slen = 6 * s.size();
        int oh = 24;
        int ow = 16 + slen;
        bool val = false;
        this->butr.x = this->cbx - ow / 2;
        this->butr.y = this->cbh - 3 * oh * 2;
        this->butr.width = ow;
        this->butr.height = oh - 1;
        if (curt % 500LL > 250LL) {
            g.setColor(Color::darkGray);
        } else {
            g.setColor(Color::white);
        }
        if (this->butr.inside(this->mx, this->my)) {
            g.setColor(Color::orange);
            if (mb) {
                g.setColor(Color::red);
                val = true;
            }
        }
        g.drawRoundRect(this->butr.x, this->butr.y, this->butr.width, this->butr.height, 8, 8);
        this->zdraws(g, s, this->butr.x + ow / 2 - slen / 2 + 1, this->butr.y + 8, 1);
        return val;
    }

    void redraw(Graphics& gv) {
        Graphics& g = *this->offg;
        std::int64_t warpdt = 1500LL;
        this->curt = wallClock();
        this->buildtimestr();
        if (!this->shisim) {
            this->dovanityinits(g);
            this->scoreindx = this->cbw - 90;
            this->scoreindy = 10;
            this->scoreindtexty = this->scoreindy + 14;
        }
        if (!this->topgamelist.empty()) {
            this->state = 6;
        }
        switch (this->state) {
            case 5: {
                std::int64_t dt = this->curt - this->statecht;
                if (this->statejustchangedp) {
                    this->statejustchangedp = false;
                    ++this->levelc;
                    this->thisscore = this->curscore;
                    this->setscore(this->totalscore + this->thisscore);
                }
                this->drawgamefield(g);
                if (dt < warpdt) {
                    if (this->curt % 200LL > 100LL) {
                        g.setColor(Color::gray);
                    } else {
                        g.setColor(Color::white);
                    }
                    this->zdraws(g, "WIN", this->cbx - 41 + 2, this->cby - 5 - 32, 4);
                    int v = (int)((std::int64_t)this->thisscore * dt * 2LL / warpdt);
                    if (v < 0) {
                        v = 0;
                    }
                    if (v > this->thisscore) {
                        v = this->thisscore;
                    }
                    if (v < 10) {
                        this->zdraws(g, std::to_string(v), this->cbx - 13 + 2, this->cby - 5 + 32, 4);
                    } else {
                        this->zdraws(g, std::to_string(v), this->cbx - 27 + 2, this->cby - 5 + 32, 4);
                    }
                } else {
                    this->racereset();
                    this->statechange(2);
                }
                this->drawscore(g);
                break;
            }
            case 4: {
                std::int64_t dt = this->curt - this->statecht;
                if (this->statejustchangedp) {
                    this->statejustchangedp = false;
                    --this->nlives;
                    if (this->nlives == 0) {
                        this->statechange(3);
                        return;
                    }
                }
                if (this->dobut(g, "AGAIN", this->mbutton, this->curt)) {
                    this->dolevelinits(false);
                    this->statechange(1);
                }
                if (this->levelc > 1) {
                    this->drawscore(g);
                }
                this->drawlives(g);
                break;
            }
            case 1: {
                this->statejustchangedp = false;
                if (this->curt - this->statecht < 2000LL) {
                    int n = (int)(3LL - (this->curt - this->statecht) / 500LL);
                    this->tstart = this->curt;
                    this->drawgamefield(g);
                    this->racereset();
                    int i = 0;
                    while (i < 4) {
                        if (i == n) {
                            switch (n) {
                                case 3: {
                                    g.setColor(Color::red);
                                    break;
                                }
                                case 2: {
                                    g.setColor(Color::orange);
                                    break;
                                }
                                case 1: {
                                    g.setColor(Color::green);
                                    break;
                                }
                                default: {
                                    g.setColor(Color::white);
                                    break;
                                }
                            }
                        } else {
                            g.setColor(Color::darkGray);
                        }
                        this->zdraws(g, std::to_string(i), this->cbx - 9, this->cbh / 3 - i * 30 + 16, 3);
                        ++i;
                    }
                } else {
                    this->drawgamefield(g);
                }
                this->drawscore(g);
                break;
            }
            case 0: {
                this->statejustchangedp = false;
                this->drawgamefield(g);
                if (!this->dobut(g, "START", this->mbutton, this->curt)) break;
                this->statechange(1);
                this->nhit = 0;
                this->gamestartt = this->curt;
                this->levelc = 1;
                this->setscore(0);
                this->nlives = 3;
                this->dolevelinits(true);
                break;
            }
            case 2: {
                this->statejustchangedp = false;
                this->tstart = this->curt;
                this->racereset();
                this->drawgamefield(g);
                if (this->dobut(g, "NEXT", this->mbutton, this->curt)) {
                    this->dolevelinits(true);
                    this->statechange(1);
                }
                if (this->levelc > 1) {
                    this->drawscore(g);
                }
                this->drawlives(g);
                break;
            }
            case 3: {
                this->statejustchangedp = false;
                this->drawscore(g);
                if (this->curt % 1000LL > 300LL) {
                    g.setColor(Color::red);
                } else {
                    g.setColor(Color::orange);
                }
                this->zdraws(g, "GAME OVER", this->cbx - 55 + 2, this->cby - 5, 2);
                break;
            }
            case 6: {
                int cr = this->cbh / 14;
                int x = this->cbx;
                int y = (this->cbh - cr * 10) / 2;
                g.setFont(this->f);
                this->drawgamefield(g);
                int i = 0;
                while (i < 10) {
                    int offx = (this->secs - (9 - i) * 6) * this->cbw / 60;
                    g.setColor(Color::gray);
                    std::string s = "L" + std::to_string(this->levels[i]) + " " + std::to_string(this->scores[i]);
                    this->zdraws(g, s, offx + x, y - 7, 1);
                    this->zdraws(g, s, offx + x - this->cbw, y - 7, 1);
                    this->zdraws(g, s, offx + x + this->cbw, y - 7, 1);
                    g.setColor(Color::white);
                    int dx = g.getFontMetrics().stringWidth(this->names[i]);
                    g.drawString(this->names[i], offx + x - 8 - dx, y);
                    g.drawString(this->names[i], offx + x - 8 - dx - this->cbw, y);
                    g.drawString(this->names[i], offx + x - 8 - dx + this->cbw, y);
                    g.setColor(Color::magenta);
                    this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16, y - 7, 2);
                    this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16 - this->cbw, y - 7, 2);
                    this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16 + this->cbw, y - 7, 2);
                    y += cr;
                    ++i;
                }
                break;
            }
        }
        if (this->state == 0 || this->state == 2 || this->state == 5 || this->state == 4 || this->state == 6) {
            g.setColor(Color::lightGray);
            this->zdraws2(g, this->timestr, 16, this->cbh - 48, 2);
        }
        g.setColor(Color::darkGray);
        g.drawRect(0, 0, this->cbw - 1, this->cbh - 1);
        if (this->restartp) {
            this->state = 0;
            this->totalscore = 0;
            this->thisscore = 0;
            this->levelc = 1;
            g.setColor(Color::black);
            g.fillRect(0, 0, this->cbw, this->cbh);
            this->restartp = false;
            this->nlives = this->maxlives;
        }
        g.finish();
        gv.drawImage(this->im, 0, 0, this);
    }

    void initialize(bool loadsndsp, int crypt, bool col256p, bool hqsoundp) {
        this->nigorop = col256p;
        this->sndmixp = hqsoundp;
        this->sp("flags set: 256colors is " + std::to_string(this->nigorop));
        this->sp("           hqsound is " + std::to_string(hqsoundp));
        if (this->nigorop) {
            this->buildwebcols();
        }
        this->dogameinits();
        // The archived page omits topgamers. Its dormant score display remains below.
        this->cryptcode = crypt;
        this->tstart = wallClock();
        this->soundp = loadsndsp;
    }

    void dovanityinits(Graphics& g) {
        this->initfonts();
        this->shisim = this->image_from_epsstr(this->convert_from_rlelikecompressed_eps(this->shischars), this->shisw, this->shish, this->bgcol, this->fgcol);
        this->jmim = this->makeimV(this->jmarr, this->jmimw, this->jmimh, this->blend(this->fgcol, this->bgcol, 0.25f), this->bgcol);
    }

    int getscore() {
        int res = 0;
        int i = 0;
        while (i < 16) {
            if ((this->totalscore & 1 << i) != 0) {
                res |= 1U << (i * 2);
            }
            if ((this->cryptcode & 1U << (15 - i)) != 0) {
                res |= 1U << (i * 2 + 1);
            }
            ++i;
        }
        std::string s = "";
        int j = 0;
        while (j < 32) {
            s = (res & 1U << (31 - j)) != 0 ? "1" + s : "0" + s;
            ++j;
        }
        return res;
    }

    int getticket() {
        return this->cryptcode;
    }

    int getlevel() {
        return this->levelc;
    }

    void buildtimestr() {
        Date d(wallClock());
        this->hrs = d.getHours();
        this->mins = d.getMinutes();
        this->secs = d.getSeconds();
        std::string c = this->secs % 2 == 0 ? ":" : " ";
        this->curt = wallClock();
        if (this->hrs > 12) {
            this->hrs -= 12;
        }
        if (this->hrs == 0) {
            this->hrs = 12;
        }
        this->timestr = this->hrs < 10 ? " " + std::to_string(this->hrs) : std::to_string(this->hrs);
        this->timestr = this->mins < 10 ? this->timestr + c + "0" + std::to_string(this->mins) + c : this->timestr + c + std::to_string(this->mins) + c;
        this->timestr = this->secs < 10 ? this->timestr + "0" + std::to_string(this->secs) : this->timestr + std::to_string(this->secs);
        this->realsecs = this->secs;
    }

    void setsoundp(bool fl) {
        this->soundp = fl;
    }

    void togglesnd() {
        this->newsoundp = true;
        this->soundp = !this->soundp;
    }

    AudioClip myloadsnd(std::string s) {
        return AudioClip(s);
    }

    bool insndsubset(int n) {
        int i = 0;
        while (i < int(this->sndsubset.size())) {
            if (this->sndsubset[i] == n) {
                return true;
            }
            ++i;
        }
        return false;
    }

    void loadsndsubset(Graphics& g) {
        int i = 0;
        Rectangle r = Rectangle(this->cbw / 4, this->cby + 16, this->cbw / 2, 16);
        std::string adir = "aunotes4sm/";
        g.setColor(Color::darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        int j = 0;
        while (i < 12) {
            if (this->insndsubset(i)) {
                this->snds[i] = this->myloadsnd(adir + std::to_string(i + 1) + "a.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 12;
        j = 0;
        while (i < 24) {
            if (this->insndsubset(i)) {
                this->snds[i] = this->myloadsnd(adir + std::to_string(j + 1) + "b.au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 24;
        j = 0;
        while (i < 37) {
            if (this->insndsubset(i)) {
                this->snds[i] = this->myloadsnd(adir + "x" + std::to_string(j + 1) + ".au");
            }
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 0;
        int k = 0;
        while (i < 13) {
            this->snds2[k++] = this->snds[i];
            this->snds2[k++] = this->snds[i + 4];
            this->snds2[k++] = this->snds[i + 7];
            this->snds2[k++] = this->snds[24 + i];
            ++i;
        }
        i = 11;
        while (i >= 0) {
            this->snds2[k++] = this->snds[24 + i];
            --i;
        }
        this->soundp = true;
        this->sndloadedp = true;
    }

    void loadsnds(Graphics& g) {
        if (this->sndsubsetp) {
            this->loadsndsubset(g);
            return;
        }
        int i = 0;
        Rectangle r = Rectangle(this->cbw / 4, this->cby + 16, this->cbw / 2, 16);
        std::string adir = "aunotes4/";
        g.setColor(Color::darkGray);
        g.drawRect(r.x - 2, r.y - 2, r.width + 3, r.height + 3);
        i = 0;
        int j = 0;
        while (i < 12) {
            this->snds[i] = this->myloadsnd(adir + std::to_string(i + 1) + "a.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 12;
        j = 0;
        while (i < 24) {
            this->snds[i] = this->myloadsnd(adir + std::to_string(j + 1) + "b.au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 24;
        j = 0;
        while (i < 37) {
            this->snds[i] = this->myloadsnd(adir + "x" + std::to_string(j + 1) + ".au");
            g.fillRect(r.x, r.y, r.width * i / 37, r.height);
            ++i;
            ++j;
        }
        i = 0;
        int k = 0;
        while (i < 13) {
            this->snds2[k++] = this->snds[i];
            this->snds2[k++] = this->snds[i + 4];
            this->snds2[k++] = this->snds[i + 7];
            this->snds2[k++] = this->snds[24 + i];
            ++i;
        }
        i = 11;
        while (i >= 0) {
            this->snds2[k++] = this->snds[24 + i];
            --i;
        }
        this->soundp = true;
        this->sndloadedp = true;
    }

    Image makeim(const std::vector<std::uint8_t>& arr, int w, int h, Color fore, Color back) {
        Image im = createImage(w, h);
        Graphics g = Graphics::forImage(im);
        g.setColor(back);
        g.fillRect(0, 0, w, h);
        g.setColor(fore);
        int k = 0;
        int j = 0;
        while (j < this->jmimh) {
            int i = 0;
            while (i < this->jmimw) {
                if (arr[k] == 1) {
                    g.drawLine(i, j, i, j);
                }
                ++i;
                ++k;
            }
            ++j;
        }
        g.finish();
        return im;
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

    void dorestart() {
        this->restartp = true;
    }

    int posbyte(std::int8_t b) {
        if (b < 0) {
            return b + 256;
        }
        return b;
    }

    std::string convert_from_rlelikecompressed_eps(const std::vector<std::uint8_t>& c) {
        int len = c.size();
        std::string s = "";
        int i = 0;
        while (i != len) {
            int nk;
            if ((nk = this->posbyte((std::int8_t)c[i++])) == 1) {
                int v;
                if ((v = this->posbyte((std::int8_t)c[i++])) < 16) {
                    s = s + "0";
                }
                s = s + hexByte(v);
                continue;
            }
            int k = 0;
            while (k < nk) {
                s = s + "00";
                ++k;
            }
        }
        return s;
    }

    Image image_from_epsstr(std::string shisstr, int shisw, int shish, Color bc, Color fc) {
        Image im = createImage(shisw, shish);
        Graphics sg = Graphics::forImage(im);
        sg.setColor(bc);
        sg.fillRect(0, 0, shisw, shish);
        int k = 0;
        while (k < shisw * shish) {
            int i = k % shisw;
            int j = k / shisw;
            int val = std::stoi(shisstr.substr(k * 2, 2), nullptr, 16);
            sg.setColor(this->blend(fc, bc, (float)val / 255.0f));
            sg.drawLine(i, j, i, j);
            ++k;
        }
        sg.finish();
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

    void initfonts() {
        this->ff = this->convert_from_compressedbitschars(this->ffchars, 1505);
    }

    void zdraws(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            this->zdrawc(g, x + 6 * b * i, y, s[i], b);
            ++i;
        }
    }

    void zdraws2(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            this->zdrawc2(g, x + 6 * b * i, y, s[i], b);
            ++i;
        }
    }

    void zdrawsV(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            this->zdrawcV(g, x, y - 6 * b * i, s[i], b);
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
                    g.drawLine(xx, yy, xx + 1, yy);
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

    void zdrawc(Graphics& g, int x, int y, char c, int b) {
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
                    g.fillRect(xx, yy, b, b);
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

    void zdrawcV(Graphics& g, int x, int y, char c, int b) {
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
                yy -= b;
                ++s;
                ++i;
            }
            xx += b;
            ss += 215;
            ++j;
        }
    }

    bool initialized = false;
    std::int64_t clockNext = 0;
    double nextUpdate = 0;
    bool immediate = false;
    bool col256p = true, hqsoundp = false;
    Image im{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg;

public:
    void init(const std::string&) override {}
    void configure(bool colors, bool audio) { col256p = colors; hqsoundp = audio; }
    void setDeterministic(bool enabled) override { if (enabled) ran = Random(42); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override {
        sample = wall;
        if (!initialized) {
            initialize(false, 0, col256p, hqsoundp);
            im = createImage(cbw, cbh);
            offg.reset(new Graphics(Graphics::forImage(im, graphics.typeface())));
            nextUpdate = mono;
            initialized = true;
        }
        if (mono < nextUpdate && !immediate) return false;
        if (mono - nextUpdate > 250) nextUpdate = mono;
        while (nextUpdate <= mono) {
            sample = wall - static_cast<std::int64_t>(mono - nextUpdate);
            redraw(graphics);
            nextUpdate += 10;
        }
        if (immediate) {
            sample = wall;
            redraw(graphics);
            immediate = false;
        }
        return true;
    }
    bool advanceBeforeInput() const override { return true; }
    void handleEvent(Event e, std::int64_t) override {
        switch (e.id) {
            case 401: keyDown(e, e.key); break;
            case 501:
            case 502:
                immediate = true;
                // The original steps immediately after updating button state.
            case 503:
            case 506:
                mx = e.x;
                my = e.y;
                mbutton = e.id == 501 || e.id == 506;
                dragp = e.id == 506;
                break;
            case 505:
                if (my < 100) my = -100;
                break;
        }
    }
    int inspect(int field) const override {
        switch (field) {
            case 0: return state;
            case 1: return nlives;
            case 2: return levelc;
            case 3: return int(laststart);
            case 4: return lastcycstoppedp;
            case 5: return int(accel);
            case 6: return butr.x + butr.width / 2;
            case 7: return butr.y + butr.height / 2;
            default: return -1;
        }
    }
};

class game3 : public Artwork {
    game3panel gp;
public:
    bool getflag(const std::string&) const { return false; }
    std::string getscore() { return std::to_string(gp.getscore()); }
    std::string getlevel() { return std::to_string(gp.getlevel()); }
    std::string getticket() { return std::to_string(gp.getticket()); }
    void gamerestart() { gp.dorestart(); }
    void togglesnd() { gp.togglesnd(); }
    void init(const std::string& resources) override {
        gp.configure(!getflag("hqcolorp"), getflag("hqsoundp"));
        gp.init(resources);
    }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return gp.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { gp.handleEvent(event, now); }
    void setDeterministic(bool enabled) override { gp.setDeterministic(enabled); }
    bool advanceBeforeInput() const override { return gp.advanceBeforeInput(); }
    void command(int id) override { if (id == 2) gamerestart(); }
    int inspect(int field) const override { return gp.inspect(field); }
};
}

AppletPage page() { return {"Number Racer", 600, 320, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new game3); }
