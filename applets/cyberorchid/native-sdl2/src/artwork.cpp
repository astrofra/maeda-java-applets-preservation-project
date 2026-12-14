// Layout dimensions were measured with the archived Java 404×410 applet.
#include "orchid.hpp"
#include "calendar.hpp"
#include "controls.hpp"
#include "text-component.hpp"

#include <sstream>

namespace cyberorchid {
namespace {

struct TitleCard {
    Ctm ctm;
    Orchid& ff;
    float xs[50]{}, ys[50]{}, sc[50]{}, sh[50]{};
    Random ran;
    Rectangle bounds() const { return {0, 0, 404, 368}; }

    void jtmsign(Graphics& gr) {
        gr.setColor(Color::white);
        this->ctm.push();
        this->ctm.translate(1122.0f, 325.0f);
        this->ctm.moveto(8.0f, 264.0f);
        this->ctm.curveto(12.0f, 262.0f, 15.0f, 260.0f, 19.0f, 259.0f);
        this->ctm.curveto(20.0f, 258.0f, 22.0f, 257.0f, 24.0f, 256.0f);
        this->ctm.curveto(17.0f, 252.0f, 9.0f, 251.0f, 2.0f, 250.0f);
        this->ctm.curveto(1.0f, 249.0f, 0.0f, 249.0f, 0.0f, 248.0f);
        this->ctm.curveto(0.0f, 247.0f, 0.0f, 244.0f, 2.0f, 245.0f);
        this->ctm.curveto(10.0f, 245.0f, 19.0f, 247.0f, 26.0f, 251.0f);
        this->ctm.curveto(28.0f, 253.0f, 29.0f, 255.0f, 28.0f, 257.0f);
        this->ctm.curveto(27.0f, 260.0f, 24.0f, 262.0f, 22.0f, 263.0f);
        this->ctm.curveto(17.0f, 265.0f, 13.0f, 267.0f, 10.0f, 269.0f);
        this->ctm.curveto(15.0f, 274.0f, 23.0f, 275.0f, 25.0f, 281.0f);
        this->ctm.curveto(27.0f, 284.0f, 24.0f, 287.0f, 21.0f, 289.0f);
        this->ctm.curveto(19.0f, 290.0f, 15.0f, 290.0f, 13.0f, 292.0f);
        this->ctm.curveto(17.0f, 296.0f, 24.0f, 296.0f, 26.0f, 301.0f);
        this->ctm.curveto(27.0f, 304.0f, 27.0f, 306.0f, 26.0f, 308.0f);
        this->ctm.curveto(24.0f, 310.0f, 21.0f, 310.0f, 21.0f, 312.0f);
        this->ctm.curveto(21.0f, 315.0f, 24.0f, 317.0f, 25.0f, 319.0f);
        this->ctm.curveto(26.0f, 324.0f, 29.0f, 329.0f, 26.0f, 333.0f);
        this->ctm.curveto(26.0f, 334.0f, 24.0f, 334.0f, 23.0f, 334.0f);
        this->ctm.curveto(21.0f, 332.0f, 24.0f, 330.0f, 23.0f, 328.0f);
        this->ctm.curveto(22.0f, 325.0f, 19.0f, 327.0f, 17.0f, 327.0f);
        this->ctm.curveto(15.0f, 327.0f, 16.0f, 331.0f, 14.0f, 332.0f);
        this->ctm.curveto(13.0f, 332.0f, 11.0f, 332.0f, 11.0f, 331.0f);
        this->ctm.curveto(11.0f, 331.0f, 11.0f, 331.0f, 11.0f, 332.0f);
        this->ctm.curveto(13.0f, 335.0f, 14.0f, 339.0f, 15.0f, 341.0f);
        this->ctm.curveto(17.0f, 344.0f, 23.0f, 343.0f, 24.0f, 347.0f);
        this->ctm.curveto(25.0f, 353.0f, 20.0f, 359.0f, 15.0f, 362.0f);
        this->ctm.curveto(19.0f, 365.0f, 24.0f, 366.0f, 25.0f, 371.0f);
        this->ctm.curveto(26.0f, 374.0f, 26.0f, 376.0f, 24.0f, 379.0f);
        this->ctm.curveto(22.0f, 382.0f, 19.0f, 384.0f, 15.0f, 386.0f);
        this->ctm.curveto(17.0f, 393.0f, 16.0f, 399.0f, 16.0f, 405.0f);
        this->ctm.curveto(11.0f, 400.0f, 14.0f, 394.0f, 11.0f, 388.0f);
        this->ctm.curveto(7.0f, 389.0f, 1.0f, 390.0f, 0.0f, 384.0f);
        this->ctm.curveto(0.0f, 383.0f, 1.0f, 382.0f, 2.0f, 383.0f);
        this->ctm.curveto(5.0f, 384.0f, 9.0f, 385.0f, 10.0f, 382.0f);
        this->ctm.curveto(11.0f, 380.0f, 9.0f, 377.0f, 7.0f, 375.0f);
        this->ctm.curveto(7.0f, 373.0f, 9.0f, 370.0f, 11.0f, 371.0f);
        this->ctm.curveto(12.0f, 372.0f, 13.0f, 374.0f, 13.0f, 375.0f);
        this->ctm.curveto(15.0f, 377.0f, 13.0f, 380.0f, 15.0f, 380.0f);
        this->ctm.curveto(18.0f, 380.0f, 23.0f, 377.0f, 21.0f, 373.0f);
        this->ctm.curveto(19.0f, 368.0f, 11.0f, 366.0f, 6.0f, 364.0f);
        this->ctm.curveto(5.0f, 364.0f, 3.0f, 362.0f, 3.0f, 360.0f);
        this->ctm.curveto(3.0f, 358.0f, 5.0f, 355.0f, 7.0f, 357.0f);
        this->ctm.curveto(7.0f, 357.0f, 9.0f, 359.0f, 9.0f, 359.0f);
        this->ctm.curveto(14.0f, 359.0f, 19.0f, 353.0f, 20.0f, 349.0f);
        this->ctm.curveto(16.0f, 347.0f, 12.0f, 347.0f, 8.0f, 349.0f);
        this->ctm.curveto(6.0f, 349.0f, 4.0f, 349.0f, 3.0f, 349.0f);
        this->ctm.curveto(2.0f, 348.0f, 2.0f, 346.0f, 3.0f, 345.0f);
        this->ctm.curveto(5.0f, 342.0f, 10.0f, 344.0f, 10.0f, 341.0f);
        this->ctm.curveto(11.0f, 336.0f, 4.0f, 333.0f, 6.0f, 328.0f);
        this->ctm.curveto(6.0f, 326.0f, 7.0f, 325.0f, 7.0f, 323.0f);
        this->ctm.curveto(7.0f, 321.0f, 9.0f, 321.0f, 10.0f, 320.0f);
        this->ctm.curveto(11.0f, 320.0f, 12.0f, 321.0f, 13.0f, 322.0f);
        this->ctm.curveto(16.0f, 322.0f, 21.0f, 323.0f, 21.0f, 320.0f);
        this->ctm.curveto(20.0f, 318.0f, 17.0f, 315.0f, 15.0f, 314.0f);
        this->ctm.curveto(12.0f, 314.0f, 8.0f, 317.0f, 6.0f, 315.0f);
        this->ctm.curveto(5.0f, 314.0f, 5.0f, 312.0f, 6.0f, 311.0f);
        this->ctm.curveto(7.0f, 310.0f, 9.0f, 311.0f, 11.0f, 311.0f);
        this->ctm.curveto(11.0f, 310.0f, 13.0f, 310.0f, 12.0f, 309.0f);
        this->ctm.curveto(11.0f, 307.0f, 9.0f, 304.0f, 9.0f, 301.0f);
        this->ctm.curveto(10.0f, 300.0f, 13.0f, 300.0f, 14.0f, 301.0f);
        this->ctm.curveto(15.0f, 303.0f, 15.0f, 306.0f, 17.0f, 307.0f);
        this->ctm.curveto(19.0f, 308.0f, 21.0f, 306.0f, 23.0f, 304.0f);
        this->ctm.curveto(18.0f, 299.0f, 10.0f, 300.0f, 7.0f, 294.0f);
        this->ctm.curveto(6.0f, 293.0f, 6.0f, 291.0f, 7.0f, 290.0f);
        this->ctm.curveto(11.0f, 286.0f, 17.0f, 286.0f, 21.0f, 283.0f);
        this->ctm.curveto(17.0f, 278.0f, 9.0f, 278.0f, 6.0f, 272.0f);
        this->ctm.curveto(4.0f, 270.0f, 5.0f, 266.0f, 8.0f, 264.0f);
        this->ctm.fill(gr);
        this->ctm.pop();
    }

    void shiseidologo(Graphics& gr) {
        gr.setColor(Color::white);
        this->ctm.push();
        this->ctm.translate(0.0f, 130.0f);
        this->ctm.moveto(5.0f, 21.0f);
        this->ctm.curveto(5.0f, 21.0f, 21.0f, 43.0f, 50.0f, 42.0f);
        this->ctm.curveto(82.0f, 42.0f, 99.0f, 9.0f, 109.0f, -31.0f);
        this->ctm.curveto(115.0f, -55.0f, 129.0f, -97.0f, 176.0f, -108.0f);
        this->ctm.curveto(203.0f, -113.0f, 224.0f, -100.0f, 224.0f, -100.0f);
        this->ctm.lineto(220.0f, -94.0f);
        this->ctm.curveto(220.0f, -94.0f, 209.0f, -101.0f, 191.0f, -101.0f);
        this->ctm.curveto(177.0f, -101.0f, 163.0f, -94.0f, 153.0f, -80.0f);
        this->ctm.curveto(143.0f, -65.0f, 136.0f, -46.0f, 131.0f, -25.0f);
        this->ctm.curveto(123.0f, 7.0f, 109.0f, 30.0f, 88.0f, 42.0f);
        this->ctm.curveto(67.0f, 53.0f, 49.0f, 53.0f, 30.0f, 47.0f);
        this->ctm.curveto(11.0f, 41.0f, 0.0f, 27.0f, 0.0f, 27.0f);
        this->ctm.lineto(5.0f, 21.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(380.0f, 30.0f);
        this->ctm.curveto(380.0f, 30.0f, 390.0f, 38.0f, 405.0f, 38.0f);
        this->ctm.curveto(419.0f, 37.0f, 425.0f, 31.0f, 429.0f, 24.0f);
        this->ctm.curveto(433.0f, 17.0f, 444.0f, -10.0f, 449.0f, -25.0f);
        this->ctm.curveto(456.0f, -44.0f, 467.0f, -65.0f, 479.0f, -75.0f);
        this->ctm.curveto(491.0f, -85.0f, 501.0f, -90.0f, 514.0f, -90.0f);
        this->ctm.curveto(527.0f, -90.0f, 534.0f, -85.0f, 534.0f, -85.0f);
        this->ctm.lineto(531.0f, -79.0f);
        this->ctm.curveto(531.0f, -79.0f, 523.0f, -83.0f, 515.0f, -83.0f);
        this->ctm.curveto(505.0f, -83.0f, 496.0f, -79.0f, 489.0f, -68.0f);
        this->ctm.curveto(487.0f, -65.0f, 484.0f, -62.0f, 480.0f, -50.0f);
        this->ctm.curveto(476.0f, -34.0f, 473.0f, -29.0f, 470.0f, -21.0f);
        this->ctm.curveto(463.0f, 0.0f, 455.0f, 16.0f, 444.0f, 30.0f);
        this->ctm.curveto(433.0f, 43.0f, 414.0f, 47.0f, 400.0f, 45.0f);
        this->ctm.curveto(386.0f, 43.0f, 377.0f, 34.0f, 377.0f, 34.0f);
        this->ctm.lineto(380.0f, 30.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(926.0f, -79.0f);
        this->ctm.curveto(960.0f, -79.0f, 977.0f, -59.0f, 977.0f, -22.0f);
        this->ctm.curveto(977.0f, 16.0f, 959.0f, 37.0f, 927.0f, 37.0f);
        this->ctm.curveto(895.0f, 37.0f, 876.0f, 19.0f, 876.0f, -20.0f);
        this->ctm.curveto(876.0f, -68.0f, 902.0f, -79.0f, 926.0f, -79.0f);
        this->ctm.lineto(926.0f, -89.0f);
        this->ctm.curveto(891.0f, -89.0f, 853.0f, -66.0f, 853.0f, -20.0f);
        this->ctm.curveto(853.0f, 18.0f, 884.0f, 46.0f, 926.0f, 46.0f);
        this->ctm.curveto(971.0f, 46.0f, 1000.0f, 16.0f, 1000.0f, -22.0f);
        this->ctm.curveto(1000.0f, -60.0f, 969.0f, -89.0f, 926.0f, -89.0f);
        this->ctm.lineto(926.0f, -79.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(733.0f, 33.0f);
        this->ctm.lineto(733.0f, -77.0f);
        this->ctm.lineto(766.0f, -77.0f);
        this->ctm.curveto(803.0f, -77.0f, 815.0f, -52.0f, 815.0f, -24.0f);
        this->ctm.curveto(815.0f, 23.0f, 795.0f, 33.0f, 761.0f, 33.0f);
        this->ctm.lineto(733.0f, 33.0f);
        this->ctm.lineto(733.0f, 43.0f);
        this->ctm.lineto(759.0f, 43.0f);
        this->ctm.curveto(814.0f, 43.0f, 837.0f, 15.0f, 837.0f, -23.0f);
        this->ctm.curveto(837.0f, -62.0f, 808.0f, -87.0f, 764.0f, -87.0f);
        this->ctm.lineto(711.0f, -87.0f);
        this->ctm.lineto(711.0f, 43.0f);
        this->ctm.lineto(733.0f, 43.0f);
        this->ctm.lineto(733.0f, 33.0f);
        this->ctm.fill(gr);
        gr.setColor(Color::white);
        this->ctm.moveto(687.0f, 43.0f);
        this->ctm.lineto(687.0f, -86.0f);
        this->ctm.lineto(665.0f, -86.0f);
        this->ctm.lineto(665.0f, 43.0f);
        this->ctm.lineto(687.0f, 43.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(367.0f, 42.0f);
        this->ctm.lineto(367.0f, -87.0f);
        this->ctm.lineto(345.0f, -87.0f);
        this->ctm.lineto(345.0f, 42.0f);
        this->ctm.lineto(367.0f, 42.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(299.0f, -88.0f);
        this->ctm.lineto(299.0f, -30.0f);
        this->ctm.lineto(229.0f, -30.0f);
        this->ctm.lineto(229.0f, -88.0f);
        this->ctm.lineto(207.0f, -88.0f);
        this->ctm.lineto(207.0f, 42.0f);
        this->ctm.lineto(229.0f, 42.0f);
        this->ctm.lineto(229.0f, -21.0f);
        this->ctm.lineto(299.0f, -21.0f);
        this->ctm.lineto(299.0f, 42.0f);
        this->ctm.lineto(321.0f, 42.0f);
        this->ctm.lineto(321.0f, -88.0f);
        this->ctm.lineto(299.0f, -88.0f);
        this->ctm.fill(gr);
        this->ctm.moveto(645.0f, -77.0f);
        this->ctm.lineto(645.0f, -86.0f);
        this->ctm.lineto(543.0f, -86.0f);
        this->ctm.lineto(543.0f, 43.0f);
        this->ctm.lineto(645.0f, 43.0f);
        this->ctm.lineto(645.0f, 34.0f);
        this->ctm.lineto(566.0f, 34.0f);
        this->ctm.lineto(566.0f, -21.0f);
        this->ctm.lineto(627.0f, -21.0f);
        this->ctm.lineto(627.0f, -30.0f);
        this->ctm.lineto(566.0f, -30.0f);
        this->ctm.lineto(566.0f, -77.0f);
        this->ctm.lineto(645.0f, -77.0f);
        this->ctm.fill(gr);
        this->ctm.pop();
    }

    TitleCard(Orchid& f, std::uint64_t seed) : ff(f), ran(seed) {
        this->ctm.init();
        int i = 0;
        while (i < 50) {
            this->xs[i] = this->ran.nextFloat();
            this->ys[i] = this->ran.nextFloat();
            this->sc[i] = this->ran.nextFloat();
            this->sh[i] = this->ran.nextFloat();
            ++i;
        }
    }

    void paint(Graphics& g) {
        Rectangle r = this->bounds();
        float shsc = 0.3f;
        float basesc = (float)r.height / 1050.0f;
        g.setColor(Color::black);
        g.fillRect(0, 0, r.width, r.height);
        int i = 0;
        while (i < 50) {
            this->ff.drawOrchidAt(g, (int)(this->xs[i] * (float)r.width), (int)(this->ys[i] * (float)r.height), (this->sc[i] * 0.1f + 0.1f) * basesc, this->sh[i] * 0.8f + 0.2f, true);
            ++i;
        }
        this->ctm.push();
        this->ctm.translate(((float)r.width - shsc * 1000.0f) / 2.0f, ((float)r.height - shsc * 280.0f) / 2.0f);
        this->ctm.scale(shsc, shsc);
        this->shiseidologo(g);
        this->jtmsign(g);
        this->ctm.pop();
        g.setColor(Color::white);
        Font f = Font("System", 0, 10);
        g.setFont(f);
        std::string helps = "Click here for help.";
        g.drawString(helps, (r.width - g.getFontMetrics().stringWidth(helps)) / 2 + 2, r.height * 3 / 4);
    }

};

struct HelpCard {
    Rectangle bounds() const { return {0, 0, 404, 368}; }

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
        Font f1 = Font("System", 1, 12);
        Font f2 = Font("System", 0, 10);
        g.setFont(f1);
        g.setColor(Color::gray);
        this->myr(g, x, y, w, h);
        g.setColor(Color::lightGray);
        g.drawString(s1, x - 8, 17);
        g.setColor(Color::white);
        g.setFont(f2);
        g.drawString(s2, x - 1 + 3 - 3 - g.getFontMetrics().stringWidth(s2), y + h);
    }

    void paint(Graphics& g) {
        int uw = 71;
        int w = 3;
        int i = 5;
        Rectangle r = this->bounds();
        int uh = r.height / 7;
        g.setColor(Color::black);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color::black);
        g.drawRect(0, -1, r.width - 1, r.height);
        g.setColor(Color::gray);
        int y = 0;
        int x = uw / 5 + 4;
        int h = uh * i;
        --i;
        this->dostr(g, x, y, w, h, "Design", "Adjust the shape and color.");
        this->dostr(g, x += uw, y, w, h -= uh, "Style", "Choose from 7 algorithmic styles.");
        this->dostr(g, x += uw, y, w, h -= uh, "Greeting", "Make a personalized greeting.");
        this->dostr(g, x += uw, y, w, h -= uh, "Send", "Send a card on a specified date.");
        g.setFont(Font("System", 0, 10));
        std::string jtm = "Designed by John Maeda";
        g.setColor(Color::gray);
        g.drawString(jtm, r.width - g.getFontMetrics().stringWidth(jtm) - 8, r.height - 8);
    }

};

struct OrPanel {
    Orchid& ff;
    Graphics* myg = nullptr;
    bool inhuep = false, inshapep = false;
    Rectangle cachebds;
    float minshapeval = 0.3f;
    Image offScreenImage{nullptr, SDL_FreeSurface};
    Rectangle bounds() const { return {0, 0, 404, 368}; }

    explicit OrPanel(Orchid& f) : ff(f) {
        this->myg = nullptr;
    }

    void paramschanged() {
        Rectangle r = this->bounds();
        if (!this->offScreenImage) {
            this->offScreenImage = createImage(r.width - 16, r.height - 16);
        }
        Graphics offScreenGraphic = Graphics::forImage(this->offScreenImage, this->myg->typeface());
        offScreenGraphic.setColor(Color::black);
        offScreenGraphic.fillRect(0, 0, r.width - 16, r.height - 16);
        this->ff.drawCenteredVanilla(offScreenGraphic, 0, 0, r.width, r.height, 1.1f);
        offScreenGraphic.finish();
        this->myg->drawImage(this->offScreenImage, 0, 0, this);
    }

    void shapechanging() {
        Rectangle r = this->bounds();
        this->myg->setColor(Color::black);
        this->myg->fillRect(0, 0, r.width - 16, r.height - 16);
        this->myg->setColor(Color::white);
        this->ff.drawCenteredVanillaSkeleton(*this->myg, 0, 0, r.width, r.height, 1.1f);
    }

    void huechanging() {
        Rectangle r = this->bounds();
        this->ff.drawCenteredVanillaStroke(*this->myg, 0, 0, r.width, r.height, 1.1f);
    }

    void dohuethumb(Graphics& g, float v, bool erasep) {
        int xval = (int)((float)(this->cachebds.width - 16 - 8) * v);
        if (erasep) {
            g.setColor(Color::darkGray);
            g.fillRect(xval + 1, this->cachebds.height - 16 + 1, 6, 6);
        } else {
            g.setColor(Color::white);
            g.fillOval(xval + 1, this->cachebds.height - 16 + 1, 6, 6);
            g.setColor(Color::gray);
            g.drawOval(xval + 1, this->cachebds.height - 16 + 1, 5, 5);
        }
    }

    void drawhueslider(Graphics& g) {
        float segs = 40.0f;
        g.setColor(Color::darkGray);
        g.fillRect(0, this->cachebds.height - 16, this->cachebds.width, 8);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * (this->cachebds.width - 16)) / segs);
            g.setColor(Color::getHSBColor((float)i / segs, 1.0f, 1.0f));
            g.fillRect(left, this->cachebds.height - 8, (int)((float)((i + 1) * (this->cachebds.width - 16)) / segs - (float)left), 8);
            this->dohuethumb(g, this->ff.myhue, false);
            ++i;
        }
    }

    void doshapethumb(Graphics& g, float v, bool erasep) {
        int yval = (int)((float)(this->cachebds.height - 16 - 8) * (1.0f - (v - this->minshapeval) / (1.0f - this->minshapeval)));
        if (erasep) {
            g.setColor(Color::darkGray);
            g.fillRect(this->cachebds.width - 16, yval, 8, 8);
        } else {
            g.setColor(Color::white);
            g.fillOval(this->cachebds.width - 16 + 1, yval + 1, 6, 6);
            g.setColor(Color::gray);
            g.drawOval(this->cachebds.width - 16 + 1, yval + 1, 5, 5);
        }
    }

    void drawshapeslider(Graphics& g) {
        float segs = 7.0f;
        g.setColor(Color::gray);
        g.fillRect(this->cachebds.width - 8, 0, 8, this->cachebds.height);
        g.setColor(Color::darkGray);
        g.fillRect(this->cachebds.width - 16, 0, 8, this->cachebds.height);
        g.setColor(Color::white);
        int i = 0;
        while (i < (int)segs) {
            int top = (int)((float)(i * (this->cachebds.height - 16)) / segs);
            if (i == 0) {
                ++top;
            }
            g.fillRect(this->cachebds.width - 8 + i + 1, top, 8 - i, (int)((float)((i + 1) * (this->cachebds.height - 16)) / segs - (float)top));
            ++i;
        }
        this->doshapethumb(g, this->ff.myshape, false);
    }

    void paint(Graphics& g) {
        Rectangle r;
        this->cachebds = r = this->bounds();
        this->myg = &g;
        this->drawhueslider(g);
        this->drawshapeslider(g);
        g.setColor(Color::black);
        g.fillRect(0, 0, r.width - 16, r.height - 16);
        this->ff.drawCenteredVanilla(g, 0, 0, r.width, r.height, 1.1f);
        g.setColor(Color::black);
        g.fillRect(r.width - 16, r.height - 16, 17, 17);
    }

    bool handleEvent(Event e) {
        Rectangle r;
        this->cachebds = r = this->bounds();
        switch (e.id) {
            case 501: {
                if (e.y > r.height - 16 - 8 && e.x < r.width - 16) {
                    this->inhuep = true;
                } else if (e.x > r.width - 16 - 8 && e.y < r.height - 16) {
                    this->inshapep = true;
                }
            }
            case 506: {
                if (this->inhuep) {
                    float val = (float)e.x / (float)(r.width - 16);
                    if (val < 0.0f) {
                        val = 0.0f;
                    }
                    if (val > 1.0f) {
                        val = 0.999999f;
                    }
                    if (this->ff.myhue == val) break;
                    this->dohuethumb(*this->myg, this->ff.myhue, true);
                    this->ff.setHue(val);
                    this->dohuethumb(*this->myg, this->ff.myhue, false);
                    this->paramschanged();
                    break;
                }
                if (!this->inshapep) break;
                float val = (float)(r.height - e.y - 16) * (1.0f - this->minshapeval) / (float)(r.height - 16) + this->minshapeval;
                if (val > 1.0f) {
                    val = 1.0f;
                }
                if (val < this->minshapeval) {
                    val = this->minshapeval;
                }
                if (this->ff.myshape == val) break;
                this->doshapethumb(*this->myg, this->ff.myshape, true);
                this->ff.setShape(val);
                this->doshapethumb(*this->myg, this->ff.myshape, false);
                this->paramschanged();
                break;
            }
            case 502: {
                if (this->inhuep || this->inshapep) {
                    this->paramschanged();
                }
                this->inshapep = false;
                this->inhuep = false;
                break;
            }
        }
        return true;
    }

};

struct ScribbleCard {
    int x1 = 0, y1 = 0, x2 = 0, y2 = 0, xl = 0, yl = 0;
    Orchid& f;
    Graphics* myrg = nullptr;
    int cbt = 0, cbb = 0, cbl = 0, cbr = 0, cbw = 0, cbh = 0;
    int npts = 0;
    int xs[128]{}, ys[128]{};
    Rectangle bounds() const { return {0, 0, 404, 329}; }

    void CompactCurve() {
        int n = 0;
        int i = 0;
        double ang_count = 0.0;
        std::int64_t dist_count = 0LL;
        int lastx = this->xs[this->npts - 1];
        int lasty = this->ys[this->npts - 1];
        int prevx = this->xs[0];
        int prevy = this->ys[0];
        i = 1;
        n = 1;
        double last_ang = 0.0;
        int addx = prevx;
        int addy = prevy;
        while (++i < this->npts) {
            int newx = this->xs[i];
            int newy = this->ys[i];
            int dx = newx - prevx;
            int dy = newy - prevy;
            std::int64_t cur_dist = dx * dx + dy * dy;
            double new_ang = std::atan2(dy, dx);
            double delta_ang = new_ang - last_ang;
            if (std::abs(ang_count += delta_ang) > 6.0 || (dist_count += cur_dist) > 20LL) {
                dist_count = 0LL;
                ang_count = 0.0;
                this->xs[n] = newx;
                this->ys[n] = newy;
                addx = newx;
                addy = newy;
                ++n;
            }
            prevx = newx;
            prevy = newy;
            last_ang = new_ang;
        }
        if (lastx != addx || lasty != addy) {
            this->xs[n] = lastx;
            this->ys[n] = lasty;
            ++n;
        }
        std::clog << "compaction:" << this->npts << " points to " << n << " points\n";
        this->npts = n;
    }

    explicit ScribbleCard(Orchid& ff) : f(ff) {}

    bool handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                this->npts = 0;
                this->x1 = e.x;
                this->y1 = e.y;
                this->xs[this->npts] = e.x - this->cbl;
                this->ys[this->npts++] = e.y - this->cbl;
                break;
            }
            case 506: {
                this->myrg->setColor(Color::black);
                if (e.x == this->x1 && e.y == this->y1) break;
                this->myrg->drawLine(this->x1, this->y1, e.x, e.y);
                if (this->npts == 128) {
                    this->npts = 128 - 1;
                }
                this->xs[this->npts] = e.x - this->cbl;
                this->ys[this->npts++] = e.y - this->cbl;
                this->x1 = e.x;
                this->y1 = e.y;
                break;
            }
            case 502: {
                this->myrg->setColor(Color::black);
                if (this->npts <= 1) { this->npts = 0; break; }
                this->f.messageAddStroke(this->xs, this->ys, this->cbw, this->cbh, this->npts);
                this->npts = 0;
                break;
            }
        }
        return true;
    }

    void paint(Graphics& g) {
        Rectangle r = this->bounds();
        {
            this->cbw = (int)((float)r.width * 0.75f);
            this->cbh = (int)((float)this->cbw / 1.414f);
            this->cbl = (r.width - this->cbw) / 2;
            this->cbt = (r.height - this->cbh) / 2;
            this->cbb = this->cbt + this->cbh;
            this->cbr = this->cbl + this->cbw;
        }
        this->myrg = &g;
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, r.width, r.height);
        g.setColor(Color::white);
        g.fillRect(this->cbl, this->cbt, this->cbr - this->cbl - 1, this->cbb - this->cbt - 1);
        g.setColor(Color::black);
        g.drawRect(this->cbl, this->cbt, this->cbr - this->cbl - 1, this->cbb - this->cbt - 1);
        g.drawLine(0, 0, r.width, 0);
        g.drawLine(0, r.height - 1, r.width, r.height - 1);
        g.setColor(Color::black);
        g.drawLine(this->cbl + 1, this->cbb, this->cbr, this->cbb);
        g.drawLine(this->cbr, this->cbb, this->cbr, this->cbt + 1);
        g.clipRect(this->cbl, this->cbt, this->cbw, this->cbh);
        this->myrg->setColor(Color::black);
        this->f.messageDrawStrokes(*this->myrg, this->cbl, this->cbt, this->cbw, this->cbh);
        if (this->npts > 1) {
            for (int i = 1; i < this->npts; ++i) {
                g.drawLine(this->cbl + xs[i - 1], this->cbl + ys[i - 1],
                           this->cbl + xs[i], this->cbl + ys[i]);
            }
        }
        g.resetClip();
    }

    void clear() {
        this->f.messageClearStrokes();
    }

};

struct ShowOrc {
    Orchid& ff;
    int cbt = 0, cbl = 0, cbb = 0, cbr = 0;
    int cbw = 328, cbh = int(328.0f / 1.414f);
    int cbt2 = cbh, cbh2 = 368 - cbh;
    std::vector<std::vector<std::shared_ptr<MyControl>>> clists;
    std::vector<std::shared_ptr<MyControl>>* curv = nullptr;
    MyControl* activectl = nullptr;
    bool freehandp = false;
    Image offim{nullptr, SDL_FreeSurface};
    Graphics* upg = nullptr;
    Graphics* dng = nullptr;
    std::int64_t deltaT = 0;

    explicit ShowOrc(Orchid& f) : ff(f) {
        auto huectl = std::make_shared<SliderBackColor>(f);
        clists.push_back({huectl, std::make_shared<SliderPlainScale>(f)});
        clists.push_back({huectl, std::make_shared<SliderArrxQty>(f), std::make_shared<SliderArryQty>(f)});
        clists.push_back({huectl, std::make_shared<SliderCloudQty>(f)});
        clists.push_back({huectl, std::make_shared<SliderRotQty>(f), std::make_shared<SliderRotOrient>(f),
                          std::make_shared<SliderRotScale>(f)});
        clists.push_back({huectl, std::make_shared<SliderBurstBaseScale>(f), std::make_shared<SliderBurstMaxScale>(f)});
        clists.push_back({huectl, std::make_shared<SliderRotBaseScale>(f), std::make_shared<SliderRotMaxScale>(f)});
        clists.push_back({huectl, std::make_shared<SliderFreehBaseScale>(f), std::make_shared<SliderTreeWidth>(f),
                          std::make_shared<CyberEraser>(f)});
    }

    bool handleEvent(Event e) {
        switch (e.id) {
            case 501: {
                if (e.y < this->cbh) {
                    if (this->ff.getVariation() != 7) break;
                    int i = this->ff.fhcount;
                    this->freehandp = true;
                    if (i < 256) {
                        float tmp = (float)e.x / (float)this->cbw;
                        this->ff.fhxpts[i] = 0.5f + (tmp - 0.5f) / this->ff.TreeWidthScale;
                        this->ff.fhypts[i] = (float)e.y / (float)this->cbh;
                        ++this->ff.fhcount;
                    }
                    break;
                }
                if (!this->curv) break;
                auto& v = *this->curv;
                std::size_t i = 0;
                while (i < v.size()) {
                    if (v[i]->HitTest(e.x, e.y)) break;
                    ++i;
                }
                if (i >= v.size()) break;
                this->activectl = v[i].get();
                this->activectl->MouseDown(*this->dng, e.x, e.y);
                break;
            }
            case 506:
                if (!this->freehandp && this->activectl) this->activectl->MouseMoved(*this->dng, e.x, e.y);
                break;
            case 502:
                if (this->freehandp) this->ff.fhdrawrecentp = true;
                if (this->activectl) this->activectl->MouseUp(*this->dng, e.x, e.y);
                this->activectl = nullptr;
                this->freehandp = false;
                break;
        }
        return true;
    }

    void reshoworch() {
        if (!this->offim) this->offim = createImage(this->cbw + 1, this->cbh);
        Graphics og = Graphics::forImage(this->offim, this->upg->typeface());
        std::int64_t dt1 = currentTimeMillis();
        Graphics& g2 = this->deltaT < 250 ? og : *this->upg;
        this->ff.drawVariation(g2, this->ff.getVariation(), this->cbl, this->cbt, this->cbw + 1, this->cbh, 1.0f, false);
        this->deltaT = currentTimeMillis() - dt1;
        if (&g2 == &og) {
            og.finish();
            this->upg->drawImage(this->offim, 0, 0, this);
        }
    }

    void updatesliders() {
        this->dng->setColor(Color::gray);
        this->dng->fillRect(this->cbl, this->cbt2, this->cbw, this->cbh2);
        this->dng->setColor(Color::lightGray);
        this->dng->drawLine(this->cbl, this->cbt2, this->cbw + 1, this->cbt2);
        this->dng->setColor(Color::black);
        this->dng->drawLine(this->cbl, this->cbt2 + this->cbh2 - 1, this->cbw, this->cbt2 + this->cbh2 - 1);
        this->curv = &this->clists[this->ff.getVariation() - 1];
        auto& v = *this->curv;
        std::size_t i = 0;
        while (i < v.size()) {
            int left = this->cbl + 16 + (this->cbw - 32) / 4;
            v[i]->Draw(*this->dng, left, this->cbt2 + 16 + 24 * int(i), this->cbl + this->cbw - 16 - left, 16);
            ++i;
        }
    }

    void paint(Graphics& g) {
        this->upg = &g;
        this->dng = &g;
        g.clipRect(this->cbl, this->cbt, this->cbw + 1, this->cbh);
        this->reshoworch();
        g.resetClip();
        g.clipRect(this->cbl, this->cbt2, this->cbw + 1, this->cbh2);
        this->updatesliders();
        g.resetClip();
    }
};

struct StylePanel {
    Orchid& ff;
    ShowOrc& sho;
    bool initp = false;
    int imw = 58, imh = 42, marg = 0, cbl = 0, cbt = 0;
    explicit StylePanel(Orchid& f, ShowOrc& show) : ff(f), sho(show) {}

    void highlightchoice(Graphics& g, int sel, bool highl) {
        g.setColor(highl ? Color::white : Color::darkGray);
        g.drawRect(this->cbl - 2, this->cbt + sel * (this->imh + this->marg + 1) - 2, this->imw + 3, this->imh + 3);
    }

    void paint(Graphics& g) {
        const Rectangle r(0, 0, 75, 368);
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, r.width, r.height);
        this->imw = (int)((float)r.width * 0.8f);
        this->imh = (int)((float)this->imw / 1.414f);
        int x;
        int y = x = (this->marg = (r.width - this->imw) / 2);
        int dy = this->imh + y + 1;
        this->cbt = this->marg;
        this->cbl = this->marg;
        g.setColor(Color::gray);
        int i = 0;
        while (i < this->ff.numVariations()) {
            g.fillRect(x, y, this->imw - 1, this->imh - 1);
            y += dy;
            ++i;
        }
        y = x;
        i = 0;
        while (i < this->ff.numVariations()) {
            g.clipRect(x, y, this->imw, this->imh);
            this->ff.drawVariation(g, i + 1, x, y, this->imw, this->imh, 0.1f, true);
            g.resetClip();
            g.setColor(Color::gray);
            g.drawRect(x - 1, y - 1, this->imw + 1, this->imh + 1);
            y += dy;
            this->initp = true;
            ++i;
        }
        this->highlightchoice(g, this->ff.getVariation() - 1, true);
        g.setColor(Color::gray);
        g.drawLine(r.width - 1, 0, r.width - 1, r.height - 1);
        g.setColor(Color::black);
        g.drawLine(r.width - 1, r.height - 1, r.width - 1, r.height);
    }

    bool handleEvent(Event e) {
        if (e.id == 501) {
            int which = (e.y - this->cbt) / (this->imh + this->marg);
            if (which >= 0 && which < this->ff.numVariations()) {
                this->ff.setVariation(++which);
                this->sho.activectl = nullptr;
            }
        }
        return true;
    }
};

struct DesignCard {
    OrPanel orpanel;
    explicit DesignCard(Orchid& f) : orpanel(f) {}
    void paint(Graphics& g) {
        g.setColor(Color::black);
        g.fillRect(0, 0, 404, 368);
        this->orpanel.paint(g);
    }
};
struct StyleCard {
    ShowOrc sorc;
    StylePanel style;
    explicit StyleCard(Orchid& f) : sorc(f), style(f, sorc) {}
    void paint(Graphics& g) {
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, 404, 368);
        // Apply the freehand incremental update to the large drawing before producing thumbnails.
        g.translate(75, 0);
        this->sorc.paint(g);
        g.translate(-75, 0);
        this->style.paint(g);
    }
};

void button(Graphics& g, Rectangle r, const std::string& name, bool enabled = true) {
    g.setColor(Color::lightGray);
    g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
    g.setColor(Color::gray);
    g.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 8, 8);
    g.setFont(Font("System", 0, 11));
    g.setColor(enabled ? Color::black : Color::gray);
    g.drawString(name, r.x + (r.width - g.getFontMetrics().stringWidth(name)) / 2, r.y + r.height / 2 + 4);
}

void checkbox(Graphics& g, Rectangle r, const std::string& name, bool selected, bool enabled = true) {
    g.setColor(Color::white);
    g.fillOval(r.x + 5, r.y + 5, 12, 12);
    g.setColor(Color::gray);
    g.drawOval(r.x + 5, r.y + 5, 11, 11);
    if (selected) {
        g.setColor(Color::darkGray);
        g.fillOval(r.x + 8, r.y + 8, 6, 6);
    }
    g.setFont(Font("System", 0, 11));
    g.setColor(enabled ? Color::black : Color::gray);
    g.drawString(name, r.x + 23, r.y + 16);
}

struct TextCard {
    Orchid& f;
    TextComponent message{true};
    explicit TextCard(Orchid& ff) : f(ff) {
        message.reshape(24, 24, 356, 281);
        message.setText(f.ta);
        message.selectAll();
    }
    void paint(Graphics& g) {
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, 404, 329);
        this->message.draw(g);
    }
};

struct InputCards {
    Orchid& f;
    TextCard text;
    ScribbleCard scribble;
    explicit InputCards(Orchid& ff) : f(ff), text(ff), scribble(ff) {}
    void ActivateText() { this->f.msgTyp = 0; }
    void ActivateScribble() { this->f.msgTyp = 1; this->text.message.blur(); }
    void Erase() {
        if (this->f.msgTyp == 0) {
            this->text.message.setText("");
            this->f.ta.clear();
        } else {
            this->scribble.clear();
        }
    }
    void paint(Graphics& g) { if (this->f.msgTyp == 0) this->text.paint(g); else this->scribble.paint(g); }
};

struct GreetingCard {
    InputCards icards;
    const Rectangle text{86, 8, 60, 23};
    const Rectangle draw{151, 8, 64, 23};
    const Rectangle erase{220, 5, 98, 29};
    explicit GreetingCard(Orchid& f) : icards(f) {}
    void paint(Graphics& g) {
        g.setColor(Color::lightGray);
        g.fillRect(0, 0, 404, 368);
        checkbox(g, text, "Text", this->icards.f.msgTyp == 0);
        checkbox(g, draw, "Draw", this->icards.f.msgTyp == 1);
        button(g, erase, "Erase All");
        g.translate(0, 39);
        this->icards.paint(g);
        g.translate(0, -39);
    }
    void action(Event e) {
        if (e.id == 501) {
            if (text.inside(e.x, e.y)) this->icards.ActivateText();
            else if (draw.inside(e.x, e.y)) this->icards.ActivateScribble();
            else if (erase.inside(e.x, e.y)) this->icards.Erase();
        }
        if (e.y >= 39) {
            e.y -= 39;
            if (this->icards.f.msgTyp == 1) this->icards.scribble.handleEvent(e);
            else if (e.id == 501 && this->icards.text.message.bounds.inside(e.x, e.y)) this->icards.text.message.requestFocus();
        }
    }
};

struct PrePanel {
    Orchid& ff;
    int b = 40, i = 15, cw = 140, ch = 100, c = 220, h = 15;
    explicit PrePanel(Orchid& f) : ff(f) {}

    void paint(Graphics& g) {
        g.setColor(Color::darkGray);
        g.fillRect(0, 0, 410, 130);
        g.setColor(Color::black);
        g.drawRect(0, 0, 410, 130);
        g.clipRect(this->b, this->i, this->cw, this->ch);
        this->ff.drawVariation(g, this->ff.getVariation(), this->b, this->i, this->cw, this->ch, 1.0f, false);
        g.resetClip();
        g.setColor(Color::black);
        g.drawRect(this->b, this->i, this->cw, this->ch);
        g.clipRect(this->c, this->h, this->cw, this->ch);
        g.setColor(Color::white);
        g.fillRect(this->c, this->h, this->cw, this->ch);
        g.setColor(Color::black);
        g.drawRect(this->c, this->h, this->cw - 1, this->ch - 1);
        if (this->ff.msgTyp == 1) {
            this->ff.messageDrawStrokes(g, this->c, this->h, this->cw, this->ch);
        } else if (this->ff.msgTyp == 0) {
            g.setFont(Font("System", 0, 10));
            int x = this->c + 4;
            int y = this->h + 12;
            const int line_sp = 14;
            std::string msgstr = this->ff.getMessage();
            std::replace(msgstr.begin(), msgstr.end(), '\r', '\n');
            std::istringstream lines(msgstr);
            std::string token;
            int line = 0;
            while (std::getline(lines, token)) {
                if (token.empty()) continue;
                if (y + (line + 1) * line_sp >= this->h + this->ch) {
                    g.drawString("...", x, y + line * line_sp);
                    break;
                }
                g.drawString(token, x, y + line * line_sp);
                ++line;
            }
        }
        g.resetClip();
    }
};

struct ToPanel {
    Orchid& ff;
    TextComponent to{false};
    explicit ToPanel(Orchid& f) : ff(f) {
        this->to.reshape(112, 5, 254, 22);
        this->to.setText(this->ff.to);
    }
    void paint(Graphics& g) {
        g.setColor(Color::lightGray);
        g.fillRect(0, 0, 410, 25);
        g.setColor(Color::black);
        g.setFont(Font("System", 0, 11));
        g.drawString("E-mail to:", 44, 20);
        this->to.draw(g);
    }
};

struct SendCard {
    Orchid& ff;
    PrePanel prepan;
    ToPanel topan;
    CalPanel calpan;
    int mailer = 0;
    explicit SendCard(Orchid& f, std::int64_t nt) : ff(f), prepan(f), topan(f), calpan(f, nt) {}
    void paint(Graphics& g) {
        g.setColor(Color::lightGray);
        g.fillRect(0, 0, 404, 368);
        checkbox(g, {78, 13, 74, 23}, "E-mail", true);
        checkbox(g, {157, 13, 89, 23}, "Real mail", false, false);
        button(g, {251, 10, 75, 29}, "Send", false);
        g.translate(-3, 49);
        this->prepan.paint(g);
        g.translate(0, 135);
        this->topan.paint(g);
        g.translate(0, 30);
        this->calpan.paint(g);
        g.translate(3, -214);
    }
    void action(Event e, Graphics& g) {
        if (e.id == 501 && Rectangle(78, 13, 74, 23).inside(e.x, e.y)) this->ff.mailType = this->mailer = 0;
        if (e.y >= 214 && (e.id == 501 || e.id == 502)) {
            g.translate(-3, 214);
            this->calpan.mymouse(e.x + 3, e.y - 214, e.id == 501);
            g.translate(3, -214);
        }
        if (e.id == 501 && e.y >= 184 && this->topan.to.bounds.inside(e.x + 3, e.y - 184)) {
            this->topan.to.requestFocus();
        }
    }
};

struct MyCmdBar {
    Image myi{nullptr, SDL_FreeSurface};
    const std::array<std::string, 5> v{{"design", "style", "greeting", "send", "title"}};
    int mychoice = -1;
    void paint(Graphics& g) {
        g.setColor(Color::white);
        g.fillRect(0, 0, 404, 42);
        g.setColor(Color::gray);
        for (int i = 0; i < 4; ++i) g.fillRect(3 + i * 71 + 1, 4, 68, 34);
        g.drawImage(this->myi, 0, 0, this);
        if (this->mychoice < 4 && this->mychoice >= 0) {
            g.setColor(Color::gray);
            g.drawRect(1 + this->mychoice * 71 + 1, 2, 71, 37);
            g.drawRect(2 + this->mychoice * 71 + 1, 3, 69, 35);
        }
        g.setColor(Color::darkGray);
        g.drawLine(0, 41, 404, 41);
    }
    void updatechoice(int newchoice) { this->mychoice = newchoice; }
    std::string handleEvent(Event e) {
        if (e.id != 501) return {};
        int ch = (e.x - 1 - 1) / 73;
        if (ch >= 4) ch = 4;
        if (ch < 0) return {};
        this->updatechoice(ch);
        return this->v[ch];
    }
};

struct GraphicsCards {
    TitleCard title;
    DesignCard design;
    StyleCard style;
    GreetingCard greeting;
    SendCard send;
    HelpCard help;
    std::string card = "title";
    int receiver = 0;

    GraphicsCards(Orchid& f, std::int64_t nt, bool deterministic)
        : title(f, deterministic ? 0 : std::uint64_t(nt)), design(f), style(f), greeting(f), send(f, nt) {}

    void show(const std::string& name) {
        if (this->card != name) {
            this->greeting.icards.text.message.blur();
            this->send.topan.to.blur();
            this->card = name;
            this->receiver = 0;
        }
    }
    void paint(Graphics& g) {
        if (this->card == "title") this->title.paint(g);
        else if (this->card == "design") this->design.paint(g);
        else if (this->card == "style") this->style.paint(g);
        else if (this->card == "greeting") this->greeting.paint(g);
        else if (this->card == "send") this->send.paint(g);
        else this->help.paint(g);
    }
    void handleEvent(Event e, Graphics& g) {
        if (this->card == "title" && e.id == 502) this->show("help");
        else if (this->card == "design") this->design.orpanel.handleEvent(e);
        else if (this->card == "style") {
            if (e.id == 501) this->receiver = e.x < 75 ? 1 : 2;
            if (this->receiver == 1) this->style.style.handleEvent(e);
            else if (this->receiver == 2) {
                e.x -= 75;
                g.translate(75, 0);
                this->style.sorc.handleEvent(e);
                g.translate(-75, 0);
            }
            if (e.id == 502) this->receiver = 0;
        } else if (this->card == "greeting") {
            g.translate(0, 39);
            this->greeting.action(e);
            g.translate(0, -39);
        } else if (this->card == "send") {
            this->send.action(e, g);
        }
    }
    TextComponent* activeInput() {
        if (this->greeting.icards.text.message.active) return &this->greeting.icards.text.message;
        if (this->send.topan.to.active) return &this->send.topan.to;
        return nullptr;
    }
};

struct CyberOrchid : Artwork {
    MyCmdBar cb;
    std::unique_ptr<Orchid> flower;
    std::unique_ptr<GraphicsCards> cards;
    Image content{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> contentg;
    bool deterministic = false, dirty = true;
    bool barCapture = false;

    void init(const std::string& resources) override { this->cb.myi = getImage(resources + "buttons.gif"); }
    void setDeterministic(bool enabled) override { this->deterministic = enabled; }

    bool run(Graphics& graphics, std::int64_t wall, double) override {
        if (!this->flower) {
            this->flower.reset(new Orchid(wall, this->deterministic));
            this->cards.reset(new GraphicsCards(*this->flower, wall, this->deterministic));
            this->content = createImage(404, 368);
            this->contentg.reset(new Graphics(Graphics::forImage(this->content, graphics.typeface())));
        }
        if (!this->dirty) return false;
        this->cards->paint(*this->contentg);
        this->contentg->finish();
        this->cb.paint(graphics);
        graphics.drawImage(this->content, 0, 42, this);
        this->dirty = false;
        return true;
    }
    void action(const std::string& arg) {
        if (!arg.empty()) this->cards->show(arg);
    }
    void saveText() {
        this->flower->ta = this->cards->greeting.icards.text.message.getText();
        this->flower->to = this->cards->send.topan.to.getText();
    }
    void handleEvent(Event e, std::int64_t) override {
        if (!this->cards) return;
        if (e.id == 401) {
            if (auto* editor = this->cards->activeInput()) {
                editor->keyDown(e.key);
                this->saveText();
                this->dirty = true;
            }
            return;
        }
        if (e.id != 501 && e.id != 502 && e.id != 506) return;
        if (e.id == 501) this->barCapture = e.y < 42;
        if (this->barCapture) this->action(this->cb.handleEvent(e));
        else {
            e.y -= 42;
            this->cards->handleEvent(e, *this->contentg);
        }
        if (e.id == 502) this->barCapture = false;
        this->dirty = true;
    }
    void textInput(const char* item) override {
        if (!this->cards) return;
        if (auto* editor = this->cards->activeInput()) {
            editor->replace(item);
            this->saveText();
            this->dirty = true;
        }
    }
    int inspect(int field) const override {
        if (!this->flower) return -1;
        switch (field) {
            case 0: return this->cb.mychoice;
            case 1: return int(this->flower->myhue * 1000.0f);
            case 2: return int(this->flower->myshape * 1000.0f);
            case 3: return this->flower->getVariation();
            case 4: return this->flower->fhcount;
            case 5: return this->flower->msgTyp;
            case 6: return this->flower->msgPpos;
            case 7: return this->cards->card == "help";
            default: return -1;
        }
    }
};

}
}

AppletPage page() { return {"CyberOrchid", 404, 410, true}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new cyberorchid::CyberOrchid);
}
