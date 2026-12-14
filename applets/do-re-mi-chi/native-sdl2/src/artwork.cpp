// Method order and data tables follow the Java desktop reference and CFR.
#include "host.hpp"
#include "audio.hpp"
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

class IdlePanel3 : public Artwork {
protected:
    int cbw = 500, cbh = 250, cbx = 250, cby = 125;
    Rectangle cb{0, 0, cbw, cbh};
    int mx = 0, my = 0;
    bool mbutton = false, dragp = false;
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

class game1panel : public IdlePanel3 {
    friend class game1;
    GameAudio audio;
    std::int64_t curt{};
    std::int64_t tstart{};
    Rectangle ra;
    Rectangle rb;
    Rectangle rc;
    Rectangle rd;
    Rectangle re;
    Rectangle rf;
    Rectangle rac;
    Rectangle rab;
    Rectangle rbc;
    GameAudio::Sound snds[37]{};
    Random ran{static_cast<std::uint64_t>(currentTimeMillis())};
    int maxlevel = 51;
    int decrlevel = 2;
    int minlevel = 11;
    int curlevel = this->maxlevel;
    int levelc = 1;
    std::vector<int> ff;
    const int ffw = 215;
    const int ffh = 7;
    int shisw = 65;
    int shish = 12;
    Rectangle rstartb_orig;
    Image shisim{nullptr, SDL_FreeSurface};
    int shx{};
    int cryptcode{};
    Rectangle rstartb;
    GameAudio::Sound snds2[64]{};
    bool soundp = false;
    bool sndloadedp = false;
    bool newsoundp = true;
    Color grys[12]{};
    int jmimw = 52;
    int jmimh = 10;
    bool touchedp[62]{};
    int i{};
    int j{};
    int k{};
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
    Color flashc[12]{};
    Color colltblue = this->blend(Color::blue, Color::white, 0.5f);
    Color flashc2[12]{};
    int highlci{};
    Color grayorange = Color::orange;
    std::string topgamelist{};
    const int maxtgl = 10;
    int scores[10]{};
    int levels[10]{};
    std::string names[10]{};
    int hrs{};
    int mins{};
    int secs{};
    int realsecs{};
    std::string timestr{};
    int th = 5;
    Image secsim{nullptr, SDL_FreeSurface};
    const int st_startwait = 0;
    const int st_play = 1;
    const int st_play_end = 2;
    const int st_play_win = 3;
    const int st_play_cont = 4;
    int state{};
    std::int64_t t_stchange{};
    std::int64_t dt_start = 1000LL;
    const int nrs = 61;
    Rectangle rs[61]{};
    bool rsinitp = false;
    int totalscore{};
    int secstep = 28;
    int x_gamestart{};
    int x_gameend{};
    int xvs[61]{};
    int lastyvalo = -1;
    int yvalo{};
    int lastmx = -1;
    int lastmy = -1;
    int orgx{};
    int orgy{};
    std::int64_t t_playstart{};
    std::int64_t t_winstart{};
    std::int64_t t_stwinchange{};
    bool lastmbutton = false;
    int curtile{};
    int lasttile = -1;
    int scorex{};
    int scorey{};
    Color rgray = this->blend(Color::red, Color::gray, 0.5f);
    Color ggray = this->blend(Color::green, Color::gray, 0.25f);
    Color orgrnmix = this->blend(this->ggray, Color::orange, 0.5f);
    Rectangle ru = Rectangle();
    int thisscore{};
    int scoretx = 8;
    int scorety = 8;
    bool victoryp = false;
    int maxlives{};
    int nlives = this->maxlives = 3;
    int cdx{};
    int cdy{};
    std::int64_t t_closedoor{};
    bool songf[64]{};
    std::int64_t t_song = -1LL;
    std::vector<int> song_done{61, 61};
    std::vector<int> song_fail{2, 1, 0};
    std::vector<int> song_end{11, 7, 3};
    std::vector<int> song_sound{3, 7, 11};
    const std::vector<int>* mysong = nullptr;
    std::int64_t t_curtile{};
    int sptile{};
    const Color* highlc = nullptr;
    Rectangle r2;
    std::int64_t t_tile{};
    std::int64_t lastwaitt{};
    std::int64_t waitdur = 3000LL;
    bool restartp = false;
    Font f = Font("System", 0, 12);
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
    const int ww = 215;
    const int hh = 7;

    bool keyDown(Event ev, int key) {
        this->getscore();
        return true;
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

    void setsoundp(bool fl) {
        this->soundp = fl;
    }

    void togglesnd() {
        this->newsoundp = true;
        this->soundp = !this->soundp;
        if (!this->soundp) this->audio.stopAll();
    }

    GameAudio::Sound myloadsnd(std::string s) {
        return this->audio.sound(s);
    }

    void loadsnds(Graphics& g) {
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
        while (i < 20) {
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
        // Resources decoded before the window opens; no browser status API.
    }

    void doinits(Graphics& g) {
        Color rbw;
        float hue;
        int sides = 72;
        int bot = 24;
        float hshift = 0.66f;
        float wt = 0.5f;
        int i = 0;
        while (i < int(sizeof(this->grys) / sizeof(this->grys[0]))) {
            this->grys[i] = this->blend(Color::gray, Color::darkGray, 1.0f - (float)i / (float)(int(sizeof(this->grys) / sizeof(this->grys[0])) - 1));
            ++i;
        }
        i = 0;
        while (i <= 5) {
            hue = (float)i / 10.0f + hshift;
            if (hue > 1.0f) {
                hue -= 1.0f;
            }
            rbw = this->blend(Color::white, Color::getHSBColor(hue, 1.0f, 1.0f), wt);
            this->flashc2[i] = this->blend(rbw, this->grayorange, (float)i / 5.0f);
            this->flashc[i] = this->blend(rbw, Color::white, (float)i / 5.0f);
            ++i;
        }
        i = 5;
        while (i <= 10) {
            hue = (float)i / 10.0f + hshift;
            if (hue > 1.0f) {
                hue -= 1.0f;
            }
            rbw = this->blend(Color::white, Color::getHSBColor(hue, 1.0f, 1.0f), wt);
            this->flashc2[i] = this->blend(this->grayorange, rbw, (float)(i - 5) / 5.0f);
            this->flashc[i] = this->blend(Color::white, rbw, (float)(i - 5) / 5.0f);
            ++i;
        }
        int left = sides;
        int right = this->cbw - sides;
        this->ra = Rectangle(0, 0, sides, this->cbh - bot);
        this->rb = Rectangle(sides, 0, this->cbw - sides * 2, this->cbh - bot);
        this->rc = Rectangle(this->cbw - sides, 0, sides, this->cbh - bot);
        this->rd = Rectangle(0, this->cbh - bot, sides, bot);
        this->re = Rectangle(sides, this->cbh - bot, this->cbw - sides * 2, bot);
        this->rf = Rectangle(this->cbw - sides, this->cbh - bot, sides, bot);
        int bw = 60;
        int bh = 20;
        this->rstartb = Rectangle((this->ra.width - bw) / 2, (this->ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this->rstartb_orig = Rectangle((this->ra.width - bw) / 2, (this->ra.height - bh) / 2 + 3, bw + 1, bh + 1);
        this->rac = this->ra.unite(this->rc).unite(this->rb);
        this->rbc = this->rb.unite(this->rc);
        this->rab = this->ra.unite(this->rb);
        this->ff = this->convert_from_compressedbitschars(this->ffchars, 1505);
        this->shisim = this->image_from_epsstr(this->convert_from_rlelikecompressed_eps(this->shischars), this->shisw, this->shish, Color::black);
        this->jmim = createImage(this->jmimh, this->jmimw);
        Graphics go = Graphics::forImage(this->jmim);
        go.setColor(Color::black);
        go.fillRect(0, 0, this->jmimh, this->jmimw);
        int k = 0;
        int j = 0;
        while (j < this->jmimh) {
            i = 0;
            while (i < this->jmimw) {
                if (this->jmarr[k] == 1) {
                    go.setColor(Color::white);
                } else {
                    go.setColor(Color::black);
                }
                go.drawLine(this->jmimh - j, i, this->jmimh - j, i);
                ++i;
                ++k;
            }
            ++j;
        }
        this->jmim2 = createImage(this->jmimh, this->jmimw);
        go = Graphics::forImage(this->jmim2);
        go.setColor(Color::darkGray);
        go.fillRect(0, 0, this->jmimh, this->jmimw);
        k = 0;
        j = 0;
        while (j < this->jmimh) {
            i = 0;
            while (i < this->jmimw) {
                if (this->jmarr[k] == 1) {
                    go.setColor(Color::white);
                } else {
                    go.setColor(Color::darkGray);
                }
                go.drawLine(this->jmimh - j, i, this->jmimh - j, i);
                ++i;
                ++k;
            }
            ++j;
        }
        this->buildgame(24);
        this->sp(std::to_string(std::stoi("0a", nullptr, 16)));
    }

    void init(const std::string& resources) override {
        audio.load(resources);
        // The archived applet builds its panel before reading the HTML ticket.
        this->cryptcode = 0;
        this->soundp = false;
    }

    void buildtimestr() {
        Date d(wallTime);
        this->hrs = d.getHours();
        this->mins = d.getMinutes();
        this->secs = d.getSeconds();
        std::string c = this->secs % 2 == 0 ? ":" : " ";
        this->curt = scheduledTime;
        if (this->hrs > 12) {
            this->hrs -= 12;
        }
        if (this->hrs == 0) {
            this->hrs = 12;
        }
        this->timestr = this->hrs < 10 ? " " + std::to_string(this->hrs) : std::to_string(this->hrs);
        this->timestr = this->mins < 10 ? this->timestr + c + "0" + std::to_string(this->mins) + c : this->timestr + c + std::to_string(this->mins) + c;
        this->realsecs = this->secs;
        if (this->state == 1) {
            this->secs = (int)((this->curt - this->t_playstart) / 1000LL);
        }
    }

    void drawdecals(Graphics& g) {
        this->fb(g);
        this->pr(g, this->rf);
        g.drawImage(this->shisim, this->rf.x + 3, this->rf.y + 6, this);
    }

    void drawradar(Graphics& g) {
        int y;
        int dx = 2;
        if (!this->secsim) {
            this->secsim = createImage(this->re.width, this->re.height);
            Graphics gv = Graphics::forImage(this->secsim);
            this->fb(gv);
            gv.fillRect(0, 0, this->re.width, this->re.height);
            y = this->th;
            gv.setColor(Color::gray);
            int i = 0;
            while (i < 60) {
                int x = (this->re.width - dx) * i / 60 + dx;
                if (i < 10) {
                    this->zdraws(gv, "0" + std::to_string(i), x, y, 2);
                } else {
                    this->zdraws(gv, std::to_string(i), x, y, 2);
                }
                i += 5;
            }
        }
        int critw = this->re.width - dx;
        y = this->re.y + this->th;
        g.drawImage(this->secsim, this->re.x, this->re.y, this);
        if (this->state == 1) {
            std::int64_t dt = this->curt - this->t_stchange;
            if (dt < this->dt_start) {
                g.setColor(Color::orange);
                double v = this->calcval1(dt, this->dt_start, 1);
                int j = (int)((1.0 - v) * (double)this->realsecs + 0.5);
                std::string secstr = j < 10 ? "0" + std::to_string(j) : std::to_string(j);
                this->zdraws(g, secstr, this->re.x + critw * j / 60 + dx, y, 2);
            }
            if (this->curtile >= 0) {
                g.setColor(Color::orange);
                std::string secstr = this->curtile < 10 ? "0" + std::to_string(this->curtile) : std::to_string(this->curtile);
                this->zdraws(g, secstr, this->re.x + critw * this->curtile / 60 + dx, y, 2);
            }
            if (this->secs >= 50) {
                g.setColor(Color::red);
            } else {
                g.setColor(Color::green);
            }
        } else {
            g.setColor(Color::orange);
        }
        if (this->secs <= 59) {
            std::string secstr = this->secs < 10 ? "0" + std::to_string(this->secs) : std::to_string(this->secs);
            this->zdraws(g, secstr, this->re.x + critw * this->secs / 60 + dx, y, 2);
            if (this->secs > 55) {
                this->zdraws(g, secstr, this->re.x - critw * (60 - this->secs) / 60, y, 2);
            }
        }
    }

    void buildgame(int level) {
        int h;
        int w;
        int y;
        int i;
        int secdim = this->secstep = level;
        int ydim = this->ra.height / this->secstep;
        int lastyval = -1;
        float difficulty = 1.0f - (float)(level - this->minlevel) / (float)(this->maxlevel - this->minlevel);
        if (!this->rsinitp) {
            this->rsinitp = true;
            i = 0;
            while (i < 61) {
                this->rs[i] = Rectangle();
                ++i;
            }
        }
        secdim = std::max(this->ra.height / ydim, secdim);
        int x = this->ra.width;
        i = 0;
        while (i < 61) {
            this->xvs[i] = (int)(this->ran.nextFloat() * 4.0f + 0.5f) + 1;
            int yval = (int)(this->ran.nextFloat() * (float)(ydim - 1) + 0.5f);
            if (i == 0) {
                yval = ydim / 2;
            }
            this->yvalo = yval;
            if (i == 2) {
                while (this->yvalo == this->lastyvalo) {
                    yval = this->yvalo = (int)(this->ran.nextFloat() * (float)(ydim - 1) + 0.5f);
                }
            } else if (difficulty > 0.05f) {
                while (yval == lastyval) {
                    yval = (int)(this->ran.nextFloat() * (float)(ydim - 1) + 0.5f);
                }
            }
            this->lastyvalo = this->yvalo;
            y = yval * this->ra.height / ydim;
            w = difficulty < 0.15f ? secdim : this->xvs[i] * secdim;
            h = (yval + 1) * this->ra.height / ydim - y;
            this->rs[i].reshape(x, y, w, h);
            x += w + secdim;
            lastyval = yval;
            i += 2;
        }
        this->rs[0].y = this->rstartb.y + this->rstartb.height / 2 - this->rs[0].height / 2;
        i = 1;
        while (i < 60) {
            Rectangle r1 = this->rs[i - 1];
            Rectangle r2 = this->rs[i + 1];
            x = r1.x + r1.width;
            w = r2.x - x;
            y = std::min(r1.y, r2.y);
            h = std::max(r1.y + r1.height, r2.y + r2.height);
            this->rs[i] = Rectangle(x, y, w, h -= y);
            i += 2;
        }
        this->x_gamestart = this->ra.width;
        this->x_gameend = this->rs[60].x + this->rs[60].width;
    }

    void drawmaze(Graphics& g) {
        g.getColor();
        g.translate(this->orgx, 0);
        int i = 0;
        while (i < int(sizeof(this->rs) / sizeof(this->rs[0]))) {
            Rectangle r = this->rs[i];
            this->pr(g, r);
            ++i;
        }
        g.translate(-this->orgx, 0);
    }

    bool pressedbut(Graphics& g, std::string s) {
        std::int64_t dt = this->curt - this->t_closedoor;
        if (dt < this->dt_start / 2LL) {
            double v = this->calcval1(dt, this->dt_start / 2LL, 4);
            this->rstartb.x = this->rstartb_orig.x - (int)((double)this->ra.width * (1.0 - v));
        } else {
            this->rstartb.x = this->rstartb_orig.x;
        }
        if (this->rstartb.inside(this->mx, this->my)) {
            g.setColor(Color::gray);
            this->prr(g, this->rstartb);
            this->fw(g);
            this->zdraws(g, s, this->rstartb.x + 30, this->rstartb.y + 4, 2);
            g.setColor(Color::white);
            g.setColor(Color::darkGray);
            if (this->mbutton) {
                this->frr(g, this->rstartb);
                return true;
            }
        } else {
            if (this->curt % 1000LL > 500LL) {
                this->fgr(g);
            } else {
                g.setColor(Color::lightGray);
            }
            this->prr(g, this->rstartb);
            g.setColor(Color::darkGray);
            this->fw(g);
            this->zdraws(g, s, this->rstartb.x + 30, this->rstartb.y + 4, 2);
            g.setColor(Color::lightGray);
        }
        return false;
    }

    void showstats(Graphics& g) {
        if (this->totalscore > 0) {
            this->fred(g);
            this->zdraws(g, std::to_string(this->totalscore) + " L" + std::to_string(this->levelc), this->scoretx, this->scorety, 2);
        }
    }

    void closedoorfinal(Graphics& g, std::string s) {
        this->zdraws(g, s, this->cdx - 2, this->cdy, 2);
    }

    void drawmsg(Graphics& g, std::string s) {
        this->zdraws(g, s, this->cbx - s.size() * 11 / 2 - 2, this->cby, 2);
    }

    bool closedoor(Graphics& g, std::string s, Color bgcol, Color fgcol, Color topcol, bool drawmazep) {
        std::int64_t dt = this->curt - this->t_stwinchange;
        if (dt < this->dt_start) {
            int screenw;
            this->t_winstart = this->curt;
            double v = this->calcval1(dt, this->dt_start, 4);
            g.setColor(bgcol);
            g.fillRect(0, 0, this->cbw, this->cbh);
            this->orgx = (int)((1.0 - v) * (double)this->orgx);
            g.translate(this->orgx, 0);
            g.setColor(Color::darkGray);
            this->pr(g, this->ra);
            this->ru.y = this->rbc.y;
            this->ru.height = this->rbc.height;
            this->ru.x = this->ra.width;
            this->ru.width = this->x_gameend - this->ra.width;
            this->ru.x += this->ru.width;
            this->ru.width = screenw = this->cbw - this->orgx;
            g.setColor(fgcol);
            int i = 0;
            while (i < int(sizeof(this->rs) / sizeof(this->rs[0]))) {
                Rectangle r = this->rs[i];
                this->pr(g, r);
                ++i;
            }
            g.translate(-this->orgx, 0);
            g.setColor(topcol);
            int x = (int)((1.0 - v) * (double)this->rbc.width + 0.5);
            g.fillRect(x + this->rb.x, this->rb.y, this->rbc.width, this->ra.height);
            this->cdx = x + this->cbx - s.size() * 11 / 2;
            this->cdy = this->cby;
            if (drawmazep) {
                this->fdkgr(g);
                this->drawmaze(g);
            }
            this->t_closedoor = this->curt;
            return false;
        }
        g.setColor(topcol);
        this->pr(g, this->rbc);
        this->cdx = this->cbx - s.size() * 11 / 2;
        this->cdy = this->cby;
        this->orgx = 0;
        if (drawmazep) {
            this->fdkgr(g);
            this->drawmaze(g);
        }
        return true;
    }

    void newlevelready() {
        int i = 0;
        while (i < int(sizeof(this->touchedp) / sizeof(this->touchedp[0]))) {
            this->touchedp[i] = false;
            ++i;
        }
    }

    void musicplay(const std::vector<int>& song) {
        int i = 0;
        while (i < int(sizeof(this->songf) / sizeof(this->songf[0]))) {
            this->songf[i] = false;
            ++i;
        }
        this->t_song = this->curt;
        this->mysong = &song;
    }

    void musicservice() {
        std::int64_t dt = this->curt - this->t_song;
        if (this->t_song == -1LL) {
            return;
        }
        if (dt < (std::int64_t)(500 * this->mysong->size())) {
            int n = (int)(dt / 500LL);
            if (!this->songf[n]) {
                this->doplay((*this->mysong)[n]);
                this->songf[n] = true;
                return;
            }
        } else {
            this->t_song = -1LL;
        }
    }

    void doplay(int c) {
        if (this->soundp) {
            this->audio.play(this->snds2[c]);
        }
    }

    void drawgamefield(Graphics& g) {
        this->musicservice();
        switch (this->state) {
            case 0: {
                g.setColor(Color::darkGray);
                this->pr(g, this->ra);
                this->fb(g);
                this->pr(g, this->rbc);
                g.drawImage(this->jmim2, 3, this->ra.height - this->jmimw - 3, this);
                if (this->pressedbut(g, "GO")) {
                    this->state = 1;
                    this->t_stchange = this->curt;
                    // The original leaves this at zero on the very first GO,
                    // immediately triggering the 60-second timeout on modern dates.
                    this->t_playstart = this->curt;
                    this->lasttile = -1;
                    this->curtile = -1;
                    this->fb(g);
                    this->newlevelready();
                    this->lastmbutton = false;
                    if (this->totalscore == 0) {
                        this->buildgame(this->curlevel);
                    }
                } else if (this->totalscore == 0) {
                    this->fb(g);
                    std::int64_t dwt = this->curt - this->lastwaitt;
                    if (dwt < this->waitdur) {
                        int gr = (int)(128.0 * std::sin((double)dwt * pi / (double)this->waitdur));
                        g.setColor(Color(gr, gr, gr));
                    } else {
                        this->buildgame((int)(this->ran.nextFloat() * (float)(this->maxlevel - this->minlevel)) + this->minlevel);
                        this->lastwaitt = this->curt;
                    }
                    this->drawmaze(g);
                } else {
                    this->fdkgr(g);
                    this->drawmaze(g);
                }
                this->showstats(g);
                g.setColor(Color::orange);
                this->drawmsg(g, "START LEVEL " + std::to_string(this->levelc));
                return;
            }
            case 1: {
                int screenw;
                Rectangle r;
                bool faultp = false;
                bool draggingp = false;
                bool losep = false;
                this->victoryp = false;
                if (this->mbutton) {
                    if (this->lastmbutton) {
                        this->orgx += this->mx - this->lastmx;
                    }
                    draggingp = true;
                }
                this->lastmx = this->mx;
                this->lastmy = this->my;
                this->lastmbutton = this->mbutton;
                this->fdkgr(g);
                int start = -1;
                int end = -1;
                int left = -this->orgx;
                int right = left + this->cbw;
                int mx2 = this->mx - this->orgx;
                int i = 0;
                int hittile = -1;
                while (i < int(sizeof(this->rs) / sizeof(this->rs[0]))) {
                    int x1 = this->rs[i].x;
                    int x2 = x1 + this->rs[i].width;
                    int y1 = this->rs[i].y;
                    int y2 = y1 + this->rs[i].height;
                    if (start == -1 && (x1 >= left || x2 >= left)) {
                        start = i;
                    }
                    if (end == -1 && (x1 >= right || x2 >= right)) {
                        end = i + 1;
                    }
                    if (mx2 >= x1 && mx2 < x2 && this->my >= y1 && this->my < y2) {
                        hittile = i;
                    }
                    ++i;
                }
                if (start == -1) {
                    start = 0;
                }
                if (end == -1) {
                    end = int(sizeof(this->rs) / sizeof(this->rs[0]));
                }
                if (end > int(sizeof(this->rs) / sizeof(this->rs[0]))) {
                    end = int(sizeof(this->rs) / sizeof(this->rs[0]));
                }
                if (hittile == -1) {
                    if (this->ra.inside(this->mx - this->orgx, this->my)) {
                        this->curtile = -1;
                    } else if (this->mx - this->orgx > this->x_gameend - this->curlevel) {
                        this->thisscore = 60 - this->secs;
                        this->victoryp = true;
                    } else {
                        this->curtile = -1;
                        faultp = true;
                    }
                } else {
                    this->curtile = hittile;
                }
                if (std::abs(this->curtile - this->lasttile) > 1) {
                    if (this->curtile >= this->lasttile) {
                        bool okayp = false;
                        if (this->curtile >= 0) {
                            if (this->lasttile < 0) {
                                this->lasttile = 0;
                            }
                            this->r2 = this->rs[this->curtile];
                            if (this->curtile >= 1) {
                                i = this->curtile - 1;
                                while (i >= this->lasttile) {
                                    r = this->rs[i];
                                    if (r.y == this->r2.y) {
                                        if (this->touchedp[i]) {
                                            okayp = true;
                                            break;
                                        }
                                    } else {
                                        okayp = this->touchedp[i];
                                        break;
                                    }
                                    this->touchedp[i] = true;
                                    --i;
                                }
                                faultp = !okayp;
                            }
                        }
                    }
                } else if (this->curtile != this->lasttile) {
                    this->t_curtile = this->curt;
                    if (this->curtile >= 0) {
                        this->doplay(this->curtile);
                    }
                }
                if (this->secs >= 60) {
                    faultp = true;
                }
                if (this->victoryp) {
                    this->sp("You win " + std::to_string(this->curlevel));
                    faultp = false;
                    this->state = 3;
                    this->musicplay(this->song_done);
                    if (this->curlevel == this->minlevel) {
                        this->thisscore = 600;
                    }
                    this->totalscore = this->thisscore + this->totalscore;
                    this->t_stwinchange = this->curt;
                }
                this->lasttile = this->curtile;
                g.translate(this->orgx, 0);
                this->fdkgr(g);
                g.fillRect(-this->orgx, 0, this->orgx + this->ra.width, this->ra.height);
                g.drawImage(this->jmim2, 3, this->ra.height - this->jmimw - 3, this);
                this->ru.y = this->rbc.y;
                this->ru.height = this->rbc.height;
                this->ru.x = this->ra.width;
                this->ru.width = this->x_gameend - this->ra.width;
                if (faultp) {
                    if (draggingp) {
                        this->fgr(g);
                        g.setColor(this->rgray);
                        this->pr(g, this->ru);
                    } else {
                        this->fred(g);
                        this->pr(g, this->ru);
                        losep = true;
                    }
                } else if (draggingp) {
                    this->fb(g);
                    this->pr(g, this->ru);
                }
                if (losep) {
                    if (this->nlives == 1) {
                        this->sp("you lose");
                        this->thisscore = 0;
                        this->musicplay(this->song_end);
                        this->t_stwinchange = this->curt;
                        this->state = 2;
                    } else {
                        this->state = 4;
                        this->t_stwinchange = this->curt;
                        this->musicplay(this->song_fail);
                        --this->nlives;
                    }
                }
                r = this->ra;
                this->fdkgr(g);
                this->ru.x += this->ru.width;
                this->ru.width = this->ra.width;
                this->ru.width = screenw = this->cbw - this->orgx;
                if (this->highlc == nullptr) {
                    g.setColor(this->grayorange);
                } else {
                    g.setColor(this->flashc2[this->highlci]);
                }
                this->pr(g, this->ru);
                this->fdkgr(g);
                i = start;
                while (i < end) {
                    r = this->rs[i];
                    if (i == this->curtile) {
                        if (i == this->secs) {
                            if (this->highlc == nullptr) {
                                g.setColor(this->orgrnmix);
                            } else {
                                g.setColor(this->flashc2[this->highlci]);
                            }
                        } else {
                            this->touchedp[i] = true;
                            if (i > 51 && this->curtile <= i) {
                                if (this->highlc == nullptr) {
                                    g.setColor(this->grayorange);
                                } else {
                                    g.setColor(this->flashc2[this->highlci]);
                                }
                                this->t_tile = this->t_curtile;
                            } else if (i % 4 == 3 && this->curtile <= i) {
                                if (this->highlc == nullptr) {
                                    g.setColor(this->grayorange);
                                } else {
                                    g.setColor(this->flashc2[this->highlci]);
                                }
                                this->sptile = this->curtile;
                                this->t_tile = this->t_curtile;
                            } else {
                                g.setColor(Color::orange);
                            }
                        }
                        this->pr(g, r);
                        this->fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this->fdkgr(g);
                    } else if (i == this->secs) {
                        g.setColor(this->ggray);
                        this->pr(g, r);
                        this->fdkgr(g);
                    } else {
                        if (i > 51) {
                            if (this->curtile < i) {
                                g.setColor(this->grys[i - 52]);
                            } else {
                                this->fdkgr(g);
                            }
                            this->pr(g, r);
                        } else if (i % 4 == 3 && this->curtile < i) {
                            g.setColor(Color::gray);
                            this->pr(g, r);
                        } else {
                            this->pr(g, r);
                        }
                        this->fltgr(g);
                        g.drawRect(r.x, r.y, r.width, r.height - 1);
                        this->fdkgr(g);
                    }
                    ++i;
                }
                this->fred(g);
                this->scorex = r.x + r.width + 3;
                this->scorey = r.y + (this->secstep - 14) / 2;
                this->zdraws(g, std::to_string(60 - this->secs), this->scorex, this->scorey, 2);
                g.translate(-this->orgx, 0);
                std::int64_t dt = this->curt - this->t_stchange;
                if (dt < this->dt_start) {
                    this->fb(g);
                    this->t_playstart = this->curt;
                    double v = this->calcval1(dt, this->dt_start, 4);
                    int w = (int)((double)this->rbc.width * (1.0 - v) + 0.5);
                    g.fillRect(this->rbc.x + this->rbc.width - w, this->rbc.y, w, this->rbc.height);
                    int val = (int)((1.0 - v) * 64.0 + 64.0);
                    g.setColor(Color(val, val, val));
                    int xw = (int)(v * (double)this->ra.width * 2.0);
                    this->prr(g, this->rstartb);
                    this->fw(g);
                    this->zdraws(g, "GO", this->rstartb.x + 30 - xw, this->rstartb.y + 4, 2);
                } else if (this->t_stchange > 0LL) {
                    this->t_stchange = 0LL;
                    this->t_playstart = this->curt;
                }
                this->showstats(g);
                return;
            }
            case 3: {
                std::string s = "CLEAR LEVEL " + std::to_string(this->levelc);
                this->musicservice();
                if (this->curlevel == this->minlevel) {
                    s = "FINISH ALL BONUS " + std::to_string(this->thisscore);
                }
                g.setColor(Color::darkGray);
                this->pr(g, this->rac);
                this->closedoor(g, s, Color::white, Color::darkGray, Color::black, false);
                this->fred(g);
                std::int64_t dt = this->curt - this->t_winstart;
                if (dt < this->dt_start * 3LL) {
                    double v = this->calcval1(dt, this->dt_start * 3LL, 4);
                    int dscore = (int)((1.0 - v) * (double)this->thisscore + 0.5);
                    this->zdraws(g, std::to_string(this->totalscore - dscore) + " L" + std::to_string(this->levelc), this->scoretx, this->scorety, 2);
                    g.setColor(this->blend(Color::red, Color::black, (float)(1.0 - v)));
                    this->zdraws(g, std::to_string(dscore), this->cbw - 48, this->scorey, 2);
                } else {
                    this->zdraws(g, std::to_string(this->totalscore), this->scoretx, this->scorety, 2);
                    this->state = 0;
                    this->orgx = 0;
                    ++this->levelc;
                    this->t_closedoor = this->curt;
                    if (this->curlevel == this->minlevel) {
                        this->curlevel = this->maxlevel;
                        this->levelc = 1;
                    } else {
                        this->curlevel -= this->decrlevel;
                    }
                    this->buildgame(this->curlevel);
                }
                g.setColor(Color::orange);
                this->closedoorfinal(g, s);
                return;
            }
            case 4: {
                std::string s = std::to_string(this->nlives) + " MORE";
                g.setColor(Color::darkGray);
                this->pr(g, this->rac);
                g.drawImage(this->jmim2, 3, this->ra.height - this->jmimw - 3, this);
                if (this->closedoor(g, s, Color::lightGray, Color::darkGray, Color::black, true)) {
                    this->fdkgr(g);
                    this->drawmaze(g);
                    if (this->pressedbut(g, "GO")) {
                        this->orgx = 0;
                        this->state = 1;
                        this->t_stchange = this->curt;
                        this->lasttile = -1;
                        this->curtile = -1;
                        this->newlevelready();
                        this->lastmbutton = false;
                    }
                }
                g.setColor(Color::orange);
                this->closedoorfinal(g, s);
                this->showstats(g);
                return;
            }
            case 2: {
                this->closedoor(g, "GAME OVER", Color::black, Color::darkGray, Color::black, false);
                this->fb(g);
                this->pr(g, this->ra);
                this->fred(g);
                g.drawImage(this->jmim, 3, this->ra.height - this->jmimw - 3, this);
                std::int64_t dt = this->curt - this->t_winstart;
                if (dt < this->dt_start * 3LL) {
                    double v = this->calcval1(dt, this->dt_start * 3LL, 4);
                    this->zdraws(g, std::to_string(this->totalscore) + " L" + std::to_string(this->levelc), this->scoretx, this->scorety, 2);
                    g.setColor(this->blend(Color::black, Color::red, (float)(1.0 - v)));
                } else {
                    this->fred(g);
                    this->zdraws(g, std::to_string(this->totalscore) + " L" + std::to_string(this->levelc), this->scoretx, this->scorety, 2);
                }
                g.setColor(Color::orange);
                this->closedoorfinal(g, "GAME OVER");
                return;
            }
        }
        this->fb(g);
        this->br(g, this->rac);
    }

    void dorestart() {
        this->orgx = 0;
        this->restartp = true;
    }

    void drawtime(Graphics& g) {
        this->fb(g);
        this->pr(g, this->rd);
        this->fred(g);
        g.setColor(Color::orange);
        this->zdraws(g, this->timestr, 2, this->rd.y + this->th, 2);
    }

    void drawgamerlist(Graphics& g) {
        this->fdkgr(g);
        this->pr(g, this->cb);
        g.drawImage(this->jmim2, 3, this->ra.height - this->jmimw - 3, this);
        this->fw(g);
        int cr = this->cbh / 14;
        int x = this->cbx;
        int y = (this->cbh - cr * 10) / 2;
        g.setFont(this->f);
        int i = 0;
        while (i < 10) {
            int offx = (this->secs - (9 - i) * 6) * this->cbw / 60;
            this->fred(g);
            std::string s = "L" + std::to_string(this->levels[i]) + " " + std::to_string(this->scores[i]);
            this->zdraws(g, s, offx + x, y - 7, 1);
            this->zdraws(g, s, offx + x - this->cbw, y - 7, 1);
            this->zdraws(g, s, offx + x + this->cbw, y - 7, 1);
            this->fw(g);
            int dx = g.getFontMetrics().stringWidth(this->names[i]);
            g.drawString(this->names[i], offx + x - 8 - dx, y);
            g.drawString(this->names[i], offx + x - 8 - dx - this->cbw, y);
            g.drawString(this->names[i], offx + x - 8 - dx + this->cbw, y);
            g.setColor(Color::orange);
            this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16, y - 7, 2);
            this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16 - this->cbw, y - 7, 2);
            this->zdraws(g, std::to_string(i + 1), offx + x - 8 - dx - 16 + this->cbw, y - 7, 2);
            y += cr;
            ++i;
        }
    }

    void redraw(Graphics& g) {
        Graphics& gv = g;
        if (this->newsoundp) {
            this->newsoundp = false;
            if (this->soundp) {
                if (!this->sndloadedp) {
                    gv.setColor(Color::white);
                    gv.fillRect(0, 0, this->cbw, this->cbh);
                    gv.setColor(Color::darkGray);
                    gv.drawRect(0, 0, this->cbw - 1, this->cbh - 1);
                    std::string s = "Loading sounds ...";
                    gv.drawString(s, this->cbx - gv.getFontMetrics().stringWidth(s) / 2, this->cby);
                    this->loadsnds(gv);
                }
                this->musicplay(this->song_sound);
            } else {
                gv.setColor(Color::white);
                gv.fillRect(0, 0, this->cbw, this->cbh);
                return;
            }
        }
        if (this->restartp) {
            this->state = 0;
            this->totalscore = 0;
            this->thisscore = 0;
            this->levelc = 1;
            this->curlevel = this->maxlevel;
            this->restartp = false;
            this->nlives = this->maxlives;
        }
        this->buildtimestr();
        std::int64_t dt = this->curt - this->t_tile;
        if (dt <= 250LL) {
            this->highlci = (int)(dt / 25LL);
            this->highlc = &this->flashc[this->highlci];
            this->fw(g);
        } else {
            this->highlc = nullptr;
            this->fw(g);
        }
        this->pr(g, this->cb);
        if (!this->topgamelist.empty()) {
            this->drawgamerlist(g);
        } else {
            this->drawgamefield(g);
        }
        this->drawradar(g);
        this->drawtime(g);
        this->drawdecals(g);
        g.setColor(Color::gray);
        g.drawRect(0, 0, this->cbw - 1, this->cbh - 1);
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

    Image image_from_epsstr(std::string shisstr, int shisw, int shish, Color c) {
        Image im = createImage(shisw, shish);
        Graphics sg = Graphics::forImage(im);
        sg.setColor(c);
        sg.fillRect(0, 0, shisw, shish);
        int k = 0;
        while (k < shisw * shish) {
            int i = k % shisw;
            int j = k / shisw;
            int val = std::stoi(shisstr.substr(k * 2, 2), nullptr, 16);
            sg.setColor(Color(val, val, val));
            sg.drawLine(i, j, i, j);
            ++k;
        }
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

    void zdraws(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            this->zdrawc(g, x + 6 * b * i, y, s[i], b);
            ++i;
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

    bool initialized = false;
    double nextUpdate = 0;
    std::int64_t scheduledTime = 0;
    std::int64_t wallTime = 0;
    bool immediate = false;

    bool run(Graphics& graphics, std::int64_t wall, double monotonic) override {
        if (!initialized) {
            doinits(graphics);
            nextUpdate = monotonic;
            initialized = true;
        }
        if (monotonic < nextUpdate && !immediate) return false;
        // The original checks real elapsed seconds. Run its 10 ms drawing/update
        // loop at scheduled timestamps, limiting work after a suspended tab.
        if (monotonic - nextUpdate > 250) nextUpdate = monotonic;
        while (nextUpdate <= monotonic) {
            scheduledTime = static_cast<std::int64_t>(nextUpdate);
            wallTime = wall - static_cast<std::int64_t>(monotonic - nextUpdate);
            redraw(graphics);
            nextUpdate += 10;
        }
        if (immediate) {
            scheduledTime = static_cast<std::int64_t>(monotonic);
            wallTime = wall;
            redraw(graphics);
            immediate = false;
        }
        return true;
    }

    void handleEvent(Event event, std::int64_t) override {
        switch (event.id) {
            case 501:
            case 502:
                immediate = true;
                // Fall through and update the press/release coordinates.
            case 503:
            case 506:
                mx = event.x;
                my = event.y;
                mbutton = event.id == 501 || event.id == 506;
                dragp = event.id == 506;
                break;
            case 505:
                if (my < 100) my = -100;
                break;
        }
    }

    bool advanceBeforeInput() const override { return true; }

    int inspect(int field) const override {
        switch (field) {
            case 0: return state;
            case 1: return nlives;
            case 2: return secs;
            case 3: return audio.count();
            case 4: return audio.submissions();
            case 5: return soundp;
            case 6: return rstartb.x + rstartb.width / 2;
            case 7: return rstartb.y + rstartb.height / 2;
            default: return -1;
        }
    }
};

class game1 : public Artwork {
    game1panel gp;
public:
    std::string getscore() { return std::to_string(gp.getscore()); }
    std::string getlevel() { return std::to_string(gp.getlevel()); }
    std::string getticket() { return std::to_string(gp.getticket()); }
    void gamerestart() { gp.dorestart(); }
    void togglesnd() {
        if (!gp.soundp) gp.audio.prepare();
        gp.togglesnd();
    }
    void init(const std::string& resources) override { gp.init(resources); }
    bool run(Graphics& graphics, std::int64_t wall, double mono) override { return gp.run(graphics, wall, mono); }
    void handleEvent(Event event, std::int64_t now) override { gp.handleEvent(event, now); }
    bool advanceBeforeInput() const override { return gp.advanceBeforeInput(); }
    void command(int id) override {
        switch (id) {
            case 1: togglesnd(); break;
            case 2: gamerestart(); break;
        }
    }
    int inspect(int field) const override { return gp.inspect(field); }
};
}

AppletPage page() { return {"do re mi-chi", 500, 250, true}; }
std::unique_ptr<Artwork> makeArtwork() { return std::unique_ptr<Artwork>(new game1); }
