#pragma once
#include "assets.hpp"

namespace roulette {
typedef std::uint32_t Color;
namespace colors {
const Color black = 0xff000000u, white = 0xffffffffu, gray = 0xff808080u;
const Color darkGray = 0xff404040u, lightGray = 0xffc0c0c0u;
const Color red = 0xffff0000u, green = 0xff00ff00u, orange = 0xffffc800u;
}

struct Rectangle {
    int x = 0, y = 0, width = 0, height = 0;
    bool contains(int px, int py) const {
        return px >= x && py >= y && px < x + width && py < y + height;
    }
};

class Graphics {
public:
    static const int width = 500, height = 250;
    std::vector<Color> pixels;
    Graphics();
    void setColor(Color color) { color_ = color; }
    void pixel(int x, int y);
    void fillRect(int x, int y, int w, int h);
    void drawLine(int x1, int y1, int x2, int y2);
    void drawRect(int x, int y, int w, int h);
    void fillOval(int x, int y, int w, int h);
    void fillArc(int x, int y, int w, int h, int start, int extent);
    void drawArc(int x, int y, int w, int h, int start, int extent);
    void drawRoundRect(int x, int y, int w, int h, int aw, int ah);
    void drawImage(const Image& image, int x, int y);
    void savePpm(const std::string& path) const;
private:
    Color color_ = colors::black;
};
Color blend(Color a, Color b, float weight);
}
