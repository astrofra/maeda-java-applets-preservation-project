#pragma once
#include "raster.hpp"
#include <array>
#include <cstdint>
#include <string>

namespace roulette {
// java.util.Random's specified 48-bit LCG, including its 24-bit nextFloat.
class JavaRandom {
public:
    explicit JavaRandom(std::uint64_t seed) { setSeed(seed); }
    void setSeed(std::uint64_t seed) { state_ = (seed ^ 0x5deece66dULL) & ((1ULL << 48) - 1); }
    float nextFloat() {
        state_ = (state_ * 0x5deece66dULL + 11) & ((1ULL << 48) - 1);
        return float(state_ >> 24) / float(1 << 24);
    }
private:
    std::uint64_t state_ = 0;
};

// Original field names make the recovered Java and trace outputs easy to compare.
class Game {
public:
    Game(const Assets& assets, std::uint64_t seed, std::int64_t now);
    Graphics offg;
    JavaRandom ran;
    std::int64_t curt = 0, tstart = 0, gamestartt = 0, statecht = 0, lastupdatet = 0, tlevel = 0;
    int totalscore = 0, maxlives = 3, nlives = 3, thisscore = 0, levelc = 1, curscore = 0;
    bool gameenabledp = false, statejustchangedp = false, tlevdirp = false, restartp = false;
    int nhit = 0, state = 0, scoreindx = 405, scoreindy = 10, scoreindtexty = 24, scoreposx = 0;
    int klev = 1, kdegshift = 0, shdim = 14, crad = 100, cth = 45, radoff = 0, mbc = 0;
    int playsecs = 0, mx = 0, my = 0;
    bool mbutton = false, dragp = false;
    static const int shnlayers = 16, cbw = 500, cbh = 250, cbx = 250, cby = 125;
    static const std::int64_t countdownt = 1500;
    std::array<int, 16> shrad{}, shgat{}, shgw{}, shcx{}, shcy{}, shdth{}, shmx{}, shmy{}, shmd{};
    Rectangle butr;
    std::string timestr, scorestr;

    void dolevelinits(bool newracep);
    void statechange(int st);
    void setscore(int value);
    void klevup();
    void klevdown();
    void keyPressed(int key);
    void drawgamefield(Graphics& g);
    void step(std::int64_t now, int secondsOfDay);
    void releaseInput() { mbutton = false; dragp = false; }
    void dorestart() { restartp = true; }
    void text(Graphics& g, const std::string& s, int x, int y, int scale, bool dotted = false) const;
    std::string trace() const;
    bool sectarcs(Graphics& g, int cx0, int cy0, int crad0, int cang0, int cdang0,
                  int cx1, int cy1, int crad1, int cang1, int cdang1);
private:
    const Assets& assets_;
    const Color bgcol = colors::gray;
    const Color dkorange = blend(colors::gray, colors::orange, 0.5f);
    static std::int64_t ccwarea2(int x0, int y0, int x1, int y1, int x2, int y2);
    static bool ptintri(int px, int py, int x0, int y0, int x1, int y1, int x2, int y2);
    void drawscore(Graphics& g);
    void drawlives(Graphics& g);
    void drawdecals(Graphics& g);
    bool dobut(Graphics& g, const std::string& s, bool mb, std::int64_t now);
    void drawarcNum(Graphics& g, int digit, int x, int y, int w, int h, int start);
    void buildtimestr(int secondsOfDay);
};
}
