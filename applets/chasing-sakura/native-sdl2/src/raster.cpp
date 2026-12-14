#include "raster.hpp"
#include <algorithm>
#include <cmath>
#include <fstream>
#include <stdexcept>

namespace sakura {
namespace { const double pi = 3.14159265358979323846; }
Graphics::Graphics(int w,int h) : Image(w,h) {}
void Graphics::pixel(int x, int y) {
    if (x >= 0 && x < width && y >= 0 && y < height) pixels[y * width + x] = color_;
}
void Graphics::fillRect(int x, int y, int w, int h) {
    if (w <= 0 || h <= 0) return;
    const int left = std::max(0, x), right = std::min(width, x + w);
    if (left >= right) return;
    for (int yy = std::max(0, y); yy < std::min(height, y + h); ++yy)
        std::fill(pixels.begin() + yy * width + left, pixels.begin() + yy * width + right, color_);
}
void Graphics::drawLine(int x1, int y1, int x2, int y2) {
    const int dx = std::abs(x2 - x1), sx = x1 < x2 ? 1 : -1;
    const int dy = -std::abs(y2 - y1), sy = y1 < y2 ? 1 : -1;
    int error = dx + dy;
    for (;;) {
        pixel(x1, y1);
        if (x1 == x2 && y1 == y2) return;
        int twice = error * 2;
        if (twice >= dy) { error += dy; x1 += sx; }
        if (twice <= dx) { error += dx; y1 += sy; }
    }
}
void Graphics::drawRect(int x, int y, int w, int h) {
    if (w < 0 || h < 0) return;
    drawLine(x, y, x + w, y); drawLine(x, y + h, x + w, y + h);
    drawLine(x, y, x, y + h); drawLine(x + w, y, x + w, y + h);
}
void Graphics::fillOval(int x, int y, int w, int h) { fillArc(x, y, w, h, 0, 360); }
void Graphics::fillArc(int x, int y, int w, int h, int start, int extent) {
    if (w <= 0 || h <= 0 || extent == 0) return;
    start %= 360;
    if (extent < 0) { start += extent; extent = -extent; }
    const double rx = w / 2.0, ry = h / 2.0, cx = x + rx, cy = y + ry;
    const double sa = (start % 360) * pi / 180.0, ea = (start % 360 + extent) * pi / 180.0;
    const double sx = std::cos(sa), sy = std::sin(sa), ex = std::cos(ea), ey = std::sin(ea);
    for (int yy = std::max(0, y); yy < std::min(height, y + h); ++yy) {
        // Integer lattice sampling agrees with AWT much more closely than
        // sampling the half-pixel centers. Remaining edge differences are measured.
        const double dy = (cy - yy) / ry;
        const double half = rx * std::sqrt(std::max(0.0, 1.0 - dy * dy));
        int left = std::max(0, static_cast<int>(std::ceil(cx - half)));
        int right = std::min(width - 1, static_cast<int>(std::floor(cx + half)));
        for (int xx = left; xx <= right; ++xx) {
            double dx = (xx - cx) / rx;
            bool after = sx * dy - sy * dx >= 0, before = dx * ey - dy * ex >= 0;
            if (extent >= 360 || (extent <= 180 ? (after && before) : (after || before)))
                pixels[yy * width + xx] = color_;
        }
    }
}
void Graphics::drawArc(int x, int y, int w, int h, int start, int extent) {
    if (w < 0 || h < 0 || extent == 0) return;
    extent = std::max(-360, std::min(360, extent));
    const double rx = w / 2.0, ry = h / 2.0;
    const int steps = std::max(1, static_cast<int>(std::ceil(std::abs(extent) * pi / 180.0 * std::max(rx, ry) * 2)));
    int previousX = 0, previousY = 0;
    for (int step = 0; step <= steps; ++step) {
        double angle = (start % 360 + extent * (double(step) / steps)) * pi / 180.0;
        int px = static_cast<int>(std::floor(x + rx + rx * std::cos(angle) + 0.5));
        int py = static_cast<int>(std::floor(y + ry - ry * std::sin(angle) + 0.5));
        if (step) drawLine(previousX, previousY, px, py); else pixel(px, py);
        previousX = px; previousY = py;
    }
}
void Graphics::drawRoundRect(int x, int y, int w, int h, int aw, int ah) {
    drawLine(x + aw/2, y, x + w - aw/2, y);
    drawLine(x + aw/2, y+h, x+w-aw/2, y+h);
    drawLine(x, y+ah/2, x, y+h-ah/2);
    drawLine(x+w, y+ah/2, x+w, y+h-ah/2);
    drawArc(x, y, aw, ah, 90, 90); drawArc(x+w-aw, y, aw, ah, 0, 90);
    drawArc(x, y+h-ah, aw, ah, 180, 90); drawArc(x+w-aw, y+h-ah, aw, ah, 270, 90);
}
void Graphics::drawImage(const Image& image, int x, int y) {
    for (int yy = 0; yy < image.height; ++yy) for (int xx = 0; xx < image.width; ++xx) {
        if (x+xx < 0 || x+xx >= width || y+yy < 0 || y+yy >= height) continue;
        Color source = image.pixels[yy * image.width + xx];
        unsigned alpha = source >> 24;
        if (alpha == 255) pixels[(y+yy)*width+x+xx] = source;
        else if (alpha != 0) pixels[(y+yy)*width+x+xx] = blend(source, pixels[(y+yy)*width+x+xx], alpha / 255.0f);
    }
}
void Graphics::savePpm(const std::string& path) const {
    std::ofstream out(path.c_str(), std::ios::binary);
    if (!out) throw std::runtime_error("Cannot write " + path);
    out << "P6\n" << width << ' ' << height << "\n255\n";
    for (Color c : pixels) { out.put(char(c >> 16)); out.put(char(c >> 8)); out.put(char(c)); }
    if (!out) throw std::runtime_error("Incomplete image write: " + path);
}
Color blend(Color a, Color b, float weight) {
    Color result = 0xff000000u;
    for (int shift = 0; shift <= 16; shift += 8) {
        int value = static_cast<int>(((a >> shift) & 255) * weight + (1.0f-weight) * ((b >> shift) & 255));
        result |= std::uint32_t(std::max(0, std::min(255, value))) << shift;
    }
    return result;
}
}

namespace sakura {
// Scan conversion adapted from the local Hanabi port; integer-lattice AWT sampling.
void Graphics::fillPolygon(const int* xs,const int* ys,int count) {
    int low=height,high=0;
    for(int i=0;i<count;++i){low=std::min(low,ys[i]);high=std::max(high,ys[i]);}
    for(int y=std::max(0,low);y<std::min(height,high);++y){
        std::vector<double> edges;
        for(int i=0,j=count-1;i<count;j=i++){
            if((ys[j]<=y&&ys[i]>y)||(ys[i]<=y&&ys[j]>y))
                edges.push_back(xs[j]+double(y-ys[j])*(xs[i]-xs[j])/(ys[i]-ys[j]));
        }
        std::sort(edges.begin(),edges.end());
        for(std::size_t i=0;i+1<edges.size();i+=2)
            fillRect(int(std::ceil(edges[i])),y,int(std::ceil(edges[i+1]))-int(std::ceil(edges[i])),1);
    }
}
void Graphics::fillRoundRect(int x,int y,int w,int h,int aw,int ah) {
    fillRect(x+aw/2,y,w-aw,h);
    fillRect(x,y+ah/2,w,h-ah);
    fillOval(x,y,aw,ah);fillOval(x+w-aw,y,aw,ah);
    fillOval(x,y+h-ah,aw,ah);fillOval(x+w-aw,y+h-ah,aw,ah);
}
}
