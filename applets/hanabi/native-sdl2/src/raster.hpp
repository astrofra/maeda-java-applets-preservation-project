#pragma once
#include "assets.hpp"
#include <utility>

namespace hanabi {
typedef std::uint32_t Color;
namespace colors {
const Color black=0xff000000u, white=0xffffffffu, red=0xffff0000u, green=0xff00ff00u;
const Color blue=0xff0000ffu, cyan=0xff00ffffu, yellow=0xffffff00u;
const Color gray=0xff808080u, darkGray=0xff404040u;
}
struct Rectangle {
    int x, y, width, height;
    Rectangle(int xx=0,int yy=0,int w=0,int h=0) : x(xx),y(yy),width(w),height(h) {}
    bool contains(int px,int py) const { return px>=x && py>=y && px<x+width && py<y+height; }
};
Color blend(Color a, Color b, float weight);
Color hsb(float h, float s, float b);
class Graphics {
public:
    static const int width=400, height=420;
    std::vector<Color> pixels;
    explicit Graphics(const Assets& assets) : pixels(width*height, colors::black), assets_(assets) {}
    void setColor(Color c) { color_=c; }
    void setFont(int font) { font_=font; }
    void pixel(int x,int y);
    void fillRect(int x,int y,int w,int h);
    void drawLine(int x,int y,int x2,int y2);
    void drawRect(int x,int y,int w,int h);
    void drawImage(const Image& image,int x,int y);
    void drawString(const std::string& day,int x,int baseline);
    void fillPolygon(const std::vector<std::pair<int,int> >& points);
    void savePpm(const std::string& path) const;
private:
    const Assets& assets_;
    Color color_=colors::black;
    int font_=0;
    void composite(int x,int y,Color source,unsigned alpha);
};
// The original Ctm curve subdivision, specialized to the transforms used by the flame.
class FlamePath {
public:
    void move(float x,float y);
    void curve(float x2,float y2,float x3,float y3,float x4,float y4);
    void transform(float x,float y,float sx,float sy) { tx_=x;ty_=y;sx_=sx;sy_=sy; }
    void fill(Graphics& g) { g.fillPolygon(points_); points_.clear(); }
private:
    std::vector<std::pair<int,int> > points_;
    int px_=0,py_=0;
    float tx_=0,ty_=0,sx_=1,sy_=1;
    int x(float value) const { return int(value*sx_+tx_+0.5f); }
    int y(float value) const { return int(value*sy_+ty_+0.5f); }
    void add(int x,int y);
    void subdivide(std::int64_t x1,std::int64_t y1,std::int64_t x2,std::int64_t y2,
                   std::int64_t x3,std::int64_t y3,std::int64_t x4,std::int64_t y4);
};
}
