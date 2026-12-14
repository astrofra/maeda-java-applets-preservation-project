// Adapted from John Maeda's recovered game4panel via the validated Java restoration.
// The archive and decompiler outputs remain unchanged. See documentation/native-port.md.
#include "game.hpp"
#include <algorithm>
#include <cmath>
#include <iomanip>
#include <limits>
#include <sstream>

namespace roulette {
const int Game::shnlayers, Game::cbw, Game::cbh, Game::cbx, Game::cby;
const std::int64_t Game::countdownt;
namespace {
const double pi = 3.14159265358979323846;
// Java wraps integer arithmetic; C++ signed overflow would be undefined.
int wrapInt(std::int64_t value) {
    std::uint32_t bits = static_cast<std::uint32_t>(value);
    return bits <= 0x7fffffffu ? int(bits) : -1 - int(0xffffffffu - bits);
}
int javaInt(double value) {
    if (std::isnan(value)) return 0;
    if (value >= std::numeric_limits<std::int32_t>::max()) return std::numeric_limits<std::int32_t>::max();
    if (value <= std::numeric_limits<std::int32_t>::min()) return std::numeric_limits<std::int32_t>::min();
    return int(value);
}
}
Game::Game(const Assets& assets, std::uint64_t seed, std::int64_t now)
    : ran(seed), assets_(assets) {
    curt = tstart = lastupdatet = now;
    dolevelinits(true);
}

void Game::dolevelinits(bool newracep) {
    nhit = 0;
    klev = 1;
    tlevel = curt;
    tlevdirp = true;
    if (newracep) {
        int i = 0;
        while (i < shnlayers) {
            shdim = 14;
            shcx[i] = 0;
            shcy[i] = (int)((float)(shdim * (levelc / 10)) * ran.nextFloat());
            shrad[i] = shdim * 3 + i * shdim;
            shgat[i] = i * 360 / shnlayers;
            shgw[i] = 60 - levelc * 2;
            shdth[i] = i;
            shdth[i] = 1 + (int)(ran.nextFloat() * (float)shdim / 2.0f) + levelc / 2;
            if (ran.nextFloat() > 0.5f) {
                shdth[i] = -shdth[i];
            }
            ++i;
        }
    }
}

void Game::statechange(int st) {
    statecht = curt;
    state = st;
    statejustchangedp = true;
    lastupdatet = curt;
}

void Game::setscore(int newscore) {
    totalscore = newscore;
    scorestr = std::to_string(totalscore) + " L" + std::to_string(levelc);
    scoreposx = scoreindx - int(scorestr.length()) * 12 - 5;
}

void Game::drawscore(Graphics& g) {
    g.setColor(colors::white);
    text(g, scorestr, scoreposx, scoreindtexty, 2, true);
}

void Game::drawlives(Graphics& g) {
    const std::string& s = std::to_string(nlives) + " MORE";
    g.setColor(colors::green);
    text(g, s, scoreindx + 8, scoreindtexty, 2, true);
}

void Game::drawdecals(Graphics& g) {
    g.drawImage(assets_.shiseido, 8, 9);
    g.drawImage(assets_.maeda, cbw - 14, cbh - 60);
}

std::int64_t Game::ccwarea2(int x0, int y0, int x1, int y1, int x2, int y2) {
    return std::int64_t(x0) * y1 - std::int64_t(y0) * x1 + std::int64_t(x1) * y2 - std::int64_t(y1) * x2 + std::int64_t(x2) * y0 - std::int64_t(y2) * x0;
}

bool Game::ptintri(int px, int py, int x0, int y0, int x1, int y1, int x2, int y2) {
    return ccwarea2(x0, y0, x1, y1, px, py) <= 0 && ccwarea2(x1, y1, x2, y2, px, py) <= 0 && ccwarea2(x2, y2, x0, y0, px, py) <= 0;
}

bool Game::sectarcs(Graphics& g, int cx0, int cy0, int crad0, int cang0, int cdang0, int cx1, int cy1, int crad1, int cang1, int cdang1) {
    (void)cdang0; // Original computes a second point but only tests the first.
    bool hitp = false;
    crad0 -= crad1 - crad0;
    cang0 = wrapInt(360LL - cang0);
    cang1 = wrapInt(360LL - cang1);
    g.setColor(colors::white);
    int x01 = cx0 + (int)((double)crad0 * std::cos((double)cang0 * pi / 180.0));
    int y01 = cy0 + (int)((double)crad0 * std::sin((double)cang0 * pi / 180.0));
    int x11 = cx1 + (int)((double)crad1 * std::cos((double)cang1 * pi / 180.0));
    int y11 = cy1 + (int)((double)crad1 * std::sin((double)cang1 * pi / 180.0));
    cang1 = wrapInt(std::int64_t(cang1) - cdang1);
    int x12 = cx1 + (int)((double)crad1 * std::cos((double)cang1 * pi / 180.0));
    int y12 = cy1 + (int)((double)crad1 * std::sin((double)cang1 * pi / 180.0));
    if (ptintri(x01, y01, cx1, cy1, x11, y11, x12, y12)) {
        hitp = true;
    }
    return hitp;
}

void Game::klevup() {
    if (klev < shnlayers - 1) {
        ++klev;
        kdegshift = 0;
        tlevel = curt;
        tlevdirp = true;
        shgat[klev] = shgat[klev - 1];
    }
}

void Game::klevdown() {
    if (klev > 1) {
        --klev;
        if (klev < 1) {
            klev = 1;
        }
        shgat[klev] = shgat[klev + 1];
        kdegshift = 0;
        tlevel = curt;
        tlevdirp = false;
    }
}

void Game::keyPressed(int key) {
    switch (key) {
        case 74:
        case 106: {
            kdegshift -= 5;
            if (kdegshift >= -360) break;
            kdegshift += 360;
            break;
        }
        case 76:
        case 108: {
            kdegshift += 5;
            if (kdegshift <= 360) break;
            kdegshift -= 360;
            break;
        }
        case 73:
        case 105: {
            klevup();
            break;
        }
    }
}

void Game::drawgamefield(Graphics& g) {
    bool mb = mbutton;
    radoff = 0;
    std::int64_t stepdt = curt - lastupdatet;
    float sc = (float)stepdt / 100.0f;
    g.setColor(bgcol);
    g.fillRect(0, 0, cbw, cbh);
    drawdecals(g);
    int ind = klev;
    int mouseshift = mx - cbx;
    if (mouseshift > cbw / 2) {
        mouseshift = cbw / 2;
    }
    if (mouseshift < -cbw / 2) {
        mouseshift = -cbw / 2;
    }
    int mousespeed = mouseshift * (35 * (shnlayers - klev) / shnlayers) / cbw;
    int n = ind;
    shgat[n] = wrapInt(std::int64_t(shgat[n]) + mousespeed);
    crad = shrad[ind] - shdim / 2;
    cth = wrapInt(-std::int64_t(kdegshift) + 180 - shgat[ind] - radoff - shgw[ind] / 2);
    int cx = cbx;
    int cy = cby;
    double sval = std::sin(pi * (double)cth / 180.0);
    double cval = std::cos(pi * (double)cth / 180.0);
    cx -= (int)((double)crad * cval + 0.5);
    cy += (int)((double)crad * sval + 0.5);
    int i = shnlayers - 1;
    while (i >= 0) {
        int myd;
        g.setColor(i % 2 == 0 ? colors::gray : colors::darkGray);
        int myx = (int)((double)shcx[i] * cval) + cx;
        int myy = (int)((double)shcy[i] * cval) + cy;
        shmx[i] = myx;
        shmy[i] = myy;
        myx -= shrad[i];
        myy -= shrad[i];
        if (i == klev && curt - tlevel < 200L) {
            g.setColor(tlevdirp ? colors::green : colors::red);
        }
        g.fillOval(myx, myy, shrad[i] * 2, shrad[i] * 2);
        radoff = 0;
        if (klev != i) {
            myd = wrapInt(180LL - shgat[i] - radoff - shgw[i] / 2);
            int dd = javaInt((double)(sc * (float)shdth[i]) + 0.5);
            myd = wrapInt(std::int64_t(myd) - dd);
            if (sc >= 1.0f) {
                int n2 = i;
                shgat[n2] = wrapInt(std::int64_t(shgat[n2]) + dd);
            }
            shmd[i] = myd;
            if (i > klev) {
                g.setColor(i % 2 == 0 ? colors::white : colors::lightGray);
                g.fillArc(myx, myy, shrad[i] * 2, shrad[i] * 2, myd, shgw[i]);
            }
            if (gameenabledp && i == 0) {
                int tleft = (int)((curt - gamestartt) * 360L / 60000L);
                g.setColor(colors::white);
                g.fillArc(myx, myy, shrad[i] * 2, shrad[i] * 2, 88, 5);
                g.setColor(dkorange);
                g.fillArc(myx, myy, shrad[i] * 2, shrad[i] * 2, 360 - tleft - 270 - 2, 5);
            }
        } else {
            shmd[i] = myd = wrapInt(-std::int64_t(kdegshift) + 180 - shgat[i] - radoff - shgw[i] / 2);
            g.setColor(colors::orange);
            g.setColor(colors::orange);
            if (playsecs > 50) {
                g.setColor(curt % 500L > 250L ? colors::red : colors::black);
            }
            drawarcNum(g, playsecs % 10, myx, myy, shrad[i] * 2, shrad[i] * 2, myd);
        }
        --i;
    }
    bool levup = false;
    if (gameenabledp && klev < shnlayers - 1) {
        if (!mb) {
            mbc = 0;
        }
        if (mb && mbc == 0 && sectarcs(g, shmx[klev], shmy[klev], shrad[klev], wrapInt(std::int64_t(shmd[klev]) - 12), 12, shmx[klev + 1], shmy[klev + 1], shrad[klev + 1], shmd[klev + 1], shgw[klev + 1])) {
            levup = true;
            klevup();
            ++mbc;
        }
        if (!levup && mb && mbc == 0) {
            klevdown();
            ++mbc;
        }
    }
    i = 0;
    while (i < shnlayers) {
        if (i != klev) {
            shgat[i] = shgat[i] % 360;
        }
        ++i;
    }
    if (stepdt >= 100L) {
        lastupdatet = curt;
    }
    g.setColor(colors::darkGray);
    g.drawRect(0, 0, cbw - 1, cbh - 1);
}

bool Game::dobut(Graphics& g, const std::string& s, bool mb, std::int64_t curt) {
    int slen = 6 * int(s.length());
    int oh = 24;
    int ow = 16 + slen;
    bool val = false;
    butr.x = cbx - ow / 2;
    butr.y = cbh - 3 * oh * 2;
    butr.width = ow;
    butr.height = oh - 1;
    if (curt % 500L > 250L) {
        g.setColor(colors::darkGray);
    } else {
        g.setColor(colors::white);
    }
    if (butr.contains(mx, my)) {
        g.setColor(colors::orange);
        if (mb) {
            g.setColor(colors::red);
            val = true;
        }
    }
    g.drawRoundRect(butr.x, butr.y, butr.width, butr.height, 8, 8);
    text(g, s, butr.x + ow / 2 - slen / 2 + 1, butr.y + 8, 1);
    return val;
}

void Game::step(std::int64_t now, int secondsOfDay) {
    Graphics& g = offg;
    std::int64_t warpdt = 1500L;
    curt = now;
    buildtimestr(secondsOfDay);
    switch (state) {
        case 5: {
            std::int64_t dt = curt - statecht;
            gameenabledp = false;
            if (statejustchangedp) {
                statejustchangedp = false;
                ++levelc;
                thisscore = curscore = 60 - playsecs;
                setscore(totalscore + thisscore);
            }
            drawgamefield(offg);
            if (dt < warpdt) {
                if (curt % 200L > 100L) {
                    g.setColor(colors::gray);
                } else {
                    offg.setColor(colors::white);
                }
                text(offg, "WIN", cbx - 41 + 2, cby - 5 - 32, 4);
                int v = (int)((std::int64_t)thisscore * dt * 2L / warpdt);
                if (v < 0) {
                    v = 0;
                }
                if (v > thisscore) {
                    v = thisscore;
                }
                if (v < 10) {
                    text(offg, std::to_string(v), cbx - 13 + 2, cby - 5 + 32, 4);
                } else {
                    text(offg, std::to_string(v), cbx - 27 + 2, cby - 5 + 32, 4);
                }
            } else {
                statechange(2);
            }
            drawscore(offg);
            break;
        }
        case 4: {
            if (statejustchangedp) {
                statejustchangedp = false;
                --nlives;
                if (nlives == 0) {
                    statechange(3);
                    return;
                }
            }
            gameenabledp = false;
            drawgamefield(offg);
            if (dobut(g, "AGAIN", mbutton, curt)) {
                dolevelinits(false);
                klev = 1;
                gamestartt = curt - countdownt;
                nhit = 0;
                playsecs = 0;
                statechange(1);
            }
            if (levelc > 1) {
                drawscore(offg);
            }
            drawlives(offg);
            break;
        }
        case 1: {
            statejustchangedp = false;
            float val = curt - statecht;
            if (curt - statecht < countdownt) {
                int n = (int)(3.0f - val / 500.0f);
                int rad = (int)(((float)countdownt - val) * 60.0f / (float)countdownt + 10.0f);
                tstart = curt;
                gameenabledp = false;
                drawgamefield(offg);
                float sc = val / (float)countdownt;
                g.setColor(blend(colors::black, colors::gray, 1.0f - sc));
                g.fillOval(shmx[1] - rad, shmy[1] - rad, rad * 2, rad * 2);
                int i = 0;
                while (i < 4) {
                    if (i == n) {
                        switch (n) {
                            case 3: {
                                g.setColor(colors::red);
                                break;
                            }
                            case 2: {
                                g.setColor(colors::orange);
                                break;
                            }
                            case 1: {
                                g.setColor(colors::green);
                                break;
                            }
                            default: {
                                g.setColor(colors::white);
                                break;
                            }
                        }
                    } else {
                        g.setColor(colors::gray);
                    }
                    if (sc < 0.6f) {
                        drawarcNum(g, i, shmx[1] - rad + 10, shmy[1] - rad + 10, rad * 2 - 20, rad * 2 - 20, (int)((float)(i * 30) + 120.0f * val / (float)countdownt) - 6);
                    }
                    ++i;
                }
            } else {
                if (!gameenabledp) {
                    tlevel = curt;
                    playsecs = 0;
                    gamestartt = curt;
                }
                playsecs = (int)((curt - gamestartt) / 1000L);
                gameenabledp = true;
                drawgamefield(offg);
            }
            drawscore(offg);
            if (klev >= shnlayers - 1) {
                statechange(5);

                setscore(totalscore + thisscore);
                break;
            }
            if (playsecs < 60) break;

            statechange(4);
            break;
        }
        case 0: {
            statejustchangedp = false;
            gameenabledp = false;
            drawgamefield(offg);
            if (!dobut(g, "START", mbutton, curt)) break;
            statechange(1);
            playsecs = 0;
            nhit = 0;
            gamestartt = curt - countdownt;
            levelc = 1;
            setscore(0);
            nlives = 3;
            dolevelinits(true);
            break;
        }
        case 2: {
            statejustchangedp = false;
            tstart = curt;
            gameenabledp = false;
            drawgamefield(offg);
            if (dobut(g, "NEXT", mbutton, curt)) {
                dolevelinits(true);
                gamestartt = curt - countdownt;
                playsecs = 0;
                nhit = 0;
                statechange(1);
            }
            if (levelc > 1) {
                drawscore(offg);
            }
            drawlives(offg);
            break;
        }
        case 3: {
            statejustchangedp = false;
            gameenabledp = false;
            drawscore(g);
            if (curt % 1000L > 300L) {
                g.setColor(colors::red);
            } else {
                g.setColor(colors::orange);
            }
            text(g, "GAME OVER", cbx - 55 + 2, cby - 5, 2);
            break;
        }

    }
    if (state == 0 || state == 2 || state == 5 || state == 4 || state == 6) {
        g.setColor(colors::lightGray);
        text(g, timestr, 16, cbh - 48, 2, true);
    }
    g.setColor(colors::darkGray);
    g.drawRect(0, 0, cbw - 1, cbh - 1);
    if (restartp) {
        state = 0;
        totalscore = 0;
        thisscore = 0;
        levelc = 1;
        offg.setColor(colors::black);
        offg.fillRect(0, 0, cbw, cbh);
        restartp = false;
        nlives = maxlives;
    }
}

void Game::drawarcNum(Graphics& g, int c, int x, int y, int w, int h, int degstart) {
    int shdim = 3;
    int degdim = 4;
    int diff = 0;
    const std::vector<int>& ac = assets_.numerals.at(c);
    int j = 0;
    int k = 0;
    while (j < 5) {
        int diff2 = diff * 2;
        while (ac[k] != -1) {
            int dstart = wrapInt(std::int64_t(degstart) - ac[k++] * degdim);
            int dend = -ac[k++] * degdim;
            g.drawArc(x + diff, y + diff, w - diff2, h - diff2, dstart, dend);
            g.drawArc(x + diff + 1, y + diff + 1, w - diff2 - 2, h - diff2 - 2, dstart, dend);
            g.drawArc(x + diff + 2, y + diff + 2, w - diff2 - 4, h - diff2 - 4, dstart, dend);
        }
        diff += shdim;
        ++k;
        ++j;
    }
}

void Game::text(Graphics& g, const std::string& s, int x, int y, int scale, bool dotted) const {
    for (std::size_t letter = 0; letter < s.size(); ++letter) {
        unsigned char c = static_cast<unsigned char>(s[letter]);
        if (c < '0' || c > 'Z') continue;
        for (int row = 0; row < 7; ++row) for (int col = 0; col < 5; ++col) {
            if ((assets_.font.pixels[row * 215 + (c - '0') * 5 + col] >> 24) != 0) {
                int xx = x + int(letter) * 6 * scale + col * scale;
                int yy = y + row * scale;
                if (dotted) g.drawLine(xx, yy, xx + 1, yy);
                else g.fillRect(xx, yy, scale, scale);
            }
        }
    }
}

void Game::buildtimestr(int secondsOfDay) {
    int hrs = secondsOfDay / 3600, mins = (secondsOfDay / 60) % 60, secs = secondsOfDay % 60;
    if (hrs > 12) hrs -= 12;
    if (hrs == 0) hrs = 12;
    char separator = secs % 2 == 0 ? ':' : ' ';
    std::ostringstream text;
    text << std::setw(2) << hrs << separator << std::setfill('0') << std::setw(2) << mins
        << separator << std::setw(2) << secs;
    timestr = text.str();
}

std::string Game::trace() const {
    std::ostringstream out;
    out << state << ' ' << klev << ' ' << mbc << ' ' << levelc << ' ' << nlives << ' '
        << totalscore << ' ' << thisscore << ' ' << playsecs << ' ' << int(gameenabledp) << ' '
        << int(statejustchangedp) << ' ' << kdegshift << ' ' << gamestartt << ' ' << statecht << ' '
        << lastupdatet << ' ' << tlevel;
    const std::array<int,16>* arrays[] = {&shgat, &shmd, &shmx, &shmy, &shdth, &shgw, &shcy};
    for (const auto* values : arrays) for (int value : *values) out << ' ' << value;
    return out.str();
}
}
