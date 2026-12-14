#include "awt.hpp"
#include FT_MULTIPLE_MASTERS_H
#include <algorithm>
#include <chrono>
#include <cmath>
#include <stdexcept>
#include <vector>

#define STB_IMAGE_IMPLEMENTATION
#define STBI_ONLY_GIF
#include "stb_image.h"

namespace {
unsigned fontCharacter(const std::string& text, std::size_t& offset) {
    const unsigned first = static_cast<unsigned char>(text[offset++]);
    if (first < 0xc2 || first > 0xf4) return first;
    const int extra = first < 0xe0 ? 1 : (first < 0xf0 ? 2 : 3);
    if (text.size() - offset < std::size_t(extra)) return first;
    unsigned code = first & (0x7f >> (extra + 1));
    for (int i = 0; i < extra; ++i) {
        const unsigned next = static_cast<unsigned char>(text[offset + i]);
        if ((next & 0xc0) != 0x80) return first;
        code = (code << 6) | (next & 0x3f);
    }
    offset += extra;
    return code;
}
}

const Color Color::black(0, 0, 0), Color::white(255, 255, 255), Color::red(255, 0, 0);
const Color Color::lightGray(192, 192, 192), Color::darkGray(64, 64, 64), Color::gray(128, 128, 128);
const Color Color::blue(0, 0, 255), Color::green(0, 255, 0), Color::orange(255, 200, 0), Color::cyan(0, 255, 255);
const Color Color::yellow(255, 255, 0), Color::magenta(255, 0, 255), Color::pink(255, 175, 175);

bool Rectangle::inside(int px, int py) const {
    return px >= x && py >= y && px < x + width && py < y + height;
}

Rectangle Rectangle::unite(const Rectangle& other) const {
    const int left = std::min(x, other.x), top = std::min(y, other.y);
    const int right = std::max(x + width, other.x + other.width);
    const int bottom = std::max(y + height, other.y + other.height);
    return Rectangle(left, top, right - left, bottom - top);
}

Image createImage(int w, int h) {
    Image image(SDL_CreateRGBSurfaceWithFormat(0, w, h, 32, SDL_PIXELFORMAT_RGB888), SDL_FreeSurface);
    if (!image) throw std::runtime_error(SDL_GetError());
    return image;
}

Color Color::getHSBColor(float hue, float saturation, float brightness) {
    if (saturation == 0) {
        const int gray = int(brightness * 255.0f + 0.5f);
        return Color(gray, gray, gray);
    }
    const float h = (hue - std::floor(hue)) * 6.0f;
    const float f = h - std::floor(h);
    const float p = brightness * (1.0f - saturation);
    const float q = brightness * (1.0f - saturation * f);
    const float t = brightness * (1.0f - saturation * (1.0f - f));
    float r = 0, g = 0, b = 0;
    switch (int(h)) {
        case 0: r = brightness; g = t; b = p; break;
        case 1: r = q; g = brightness; b = p; break;
        case 2: r = p; g = brightness; b = t; break;
        case 3: r = p; g = q; b = brightness; break;
        case 4: r = t; g = p; b = brightness; break;
        case 5: r = brightness; g = p; b = q; break;
    }
    return Color(int(r * 255.0f + 0.5f), int(g * 255.0f + 0.5f), int(b * 255.0f + 0.5f));
}

Image getImage(const std::string& path) {
    int w, h, channels;
    const std::unique_ptr<stbi_uc, decltype(&stbi_image_free)> bytes(
        stbi_load(path.c_str(), &w, &h, &channels, 4), stbi_image_free);
    if (!bytes) throw std::runtime_error("Cannot decode GIF: " + path);
    Image source(SDL_CreateRGBSurfaceWithFormatFrom(bytes.get(), w, h, 32, w * 4,
                                                    SDL_PIXELFORMAT_RGBA32), SDL_FreeSurface);
    if (!source) throw std::runtime_error(SDL_GetError());
    Image result(SDL_ConvertSurfaceFormat(source.get(), SDL_PIXELFORMAT_RGBA32, 0), SDL_FreeSurface);
    if (!result) throw std::runtime_error(SDL_GetError());
    return result;
}

std::int64_t currentTimeMillis() {
    using namespace std::chrono;
    return duration_cast<milliseconds>(system_clock::now().time_since_epoch()).count();
}

Date::Date(std::int64_t millis) : millis(millis) {
    const std::time_t seconds = millis / 1000;
#ifdef _WIN32
    localtime_s(&value, &seconds);
#else
    localtime_r(&seconds, &value);
#endif
}

Date::Date(int year, int month, int day) {
    value.tm_year = year;
    value.tm_mon = month;
    value.tm_mday = day;
    value.tm_isdst = -1;
    millis = std::int64_t(std::mktime(&value)) * 1000;
}

Typeface::Typeface(const std::string& path) {
    if (FT_Init_FreeType(&library_)) throw std::runtime_error("Cannot initialize FreeType");
    if (FT_New_Face(library_, path.c_str(), 0, &face_)) {
        FT_Done_FreeType(library_);
        throw std::runtime_error("Cannot open font: " + path);
    }
}

Typeface::~Typeface() {
    FT_Done_Face(face_);
    FT_Done_FreeType(library_);
}

FT_Face Typeface::at(int size, bool bold) {
    if (bold != bold_) {
        FT_Fixed weight = (bold ? 700 : 400) * 65536L;
        if (FT_Set_Var_Design_Coordinates(face_, 1, &weight)) {
            throw std::runtime_error("Cannot set Arimo weight");
        }
        bold_ = bold;
        size_ = 0;
    }
    if (size != size_) {
        if (FT_Set_Pixel_Sizes(face_, 0, size)) throw std::runtime_error("Cannot set glyph size");
        size_ = size;
    }
    return face_;
}

int FontMetrics::stringWidth(const std::string& text) const {
    if (font_.size <= 0) return 0;
    FT_Face face = face_->at(font_.size, font_.bold);
    int width = 0;
    for (std::size_t offset = 0; offset < text.size();) {
        const unsigned ch = fontCharacter(text, offset);
        if (FT_Load_Char(face, ch, FT_LOAD_TARGET_MONO) == 0) width += face->glyph->advance.x / 64;
    }
    return width;
}

Graphics Graphics::forImage(Image& image, Typeface* face) {
    std::shared_ptr<SDL_Renderer> renderer(SDL_CreateSoftwareRenderer(image.get()), SDL_DestroyRenderer);
    if (!renderer) throw std::runtime_error(SDL_GetError());
    Graphics graphics(renderer.get(), face);
    graphics.owned_ = renderer;
    graphics.surface_ = image.get();
    return graphics;
}

Color Graphics::getColor() const {
    Color color;
    std::uint8_t alpha;
    SDL_GetRenderDrawColor(renderer_, &color.r, &color.g, &color.b, &alpha);
    return color;
}

void Graphics::setColor(Color color) {
    SDL_SetRenderDrawColor(renderer_, color.r, color.g, color.b, 255);
}

void Graphics::fillRect(int x, int y, int w, int h) {
    SDL_Rect rect{x + dx_, y + dy_, w, h};
    SDL_RenderFillRect(renderer_, &rect);
}

void Graphics::drawRect(int x, int y, int w, int h) {
    SDL_Rect rect{x + dx_, y + dy_, w + 1, h + 1};
    SDL_RenderDrawRect(renderer_, &rect);
}

void Graphics::drawLine(int x1, int y1, int x2, int y2) {
    SDL_RenderDrawLine(renderer_, x1 + dx_, y1 + dy_, x2 + dx_, y2 + dy_);
}

void Graphics::clipRect(int x, int y, int w, int h) {
    SDL_Rect next{x + dx_, y + dy_, w, h};
    if (SDL_RenderIsClipEnabled(renderer_)) {
        SDL_Rect current;
        SDL_RenderGetClipRect(renderer_, &current);
        SDL_IntersectRect(&current, &next, &next);
    }
    SDL_RenderSetClipRect(renderer_, &next);
}

void Graphics::resetClip() {
    SDL_RenderSetClipRect(renderer_, nullptr);
}

void Graphics::drawImage(const Image& image, int x, int y, const void*) {
    drawImage(image, x, y, image->w, image->h, nullptr);
}

void Graphics::drawImage(const Image& image, int x, int y, int w, int h, const void*) {
    using Texture = std::unique_ptr<SDL_Texture, decltype(&SDL_DestroyTexture)>;
    Texture texture(SDL_CreateTextureFromSurface(renderer_, image.get()), SDL_DestroyTexture);
    if (!texture) throw std::runtime_error(SDL_GetError());
    SDL_Rect rect{x + dx_, y + dy_, w, h};
    SDL_RenderCopy(renderer_, texture.get(), nullptr, &rect);
}

void Graphics::drawString(const std::string& text, int x, int y) {
    if (font_.size <= 0) return;
    FT_Face face = face_->at(font_.size, font_.bold);
    for (std::size_t offset = 0; offset < text.size();) {
        const unsigned ch = fontCharacter(text, offset);
        if (FT_Load_Char(face, ch, FT_LOAD_RENDER | FT_LOAD_TARGET_MONO)) continue;
        const auto glyph = face->glyph;
        const auto& bitmap = glyph->bitmap;
        for (unsigned row = 0; row < bitmap.rows; ++row) {
            for (unsigned col = 0; col < bitmap.width; ++col) {
                const auto* line = bitmap.buffer + int(row) * bitmap.pitch;
                if (line[col / 8] & (0x80 >> (col % 8))) {
                    SDL_RenderDrawPoint(renderer_, x + dx_ + glyph->bitmap_left + int(col),
                                        y + dy_ - glyph->bitmap_top + int(row));
                }
            }
        }
        x += glyph->advance.x / 64;
    }
}

namespace { constexpr std::uint64_t multiplier = 0x5deece66dULL; }
Random::Random(std::uint64_t seed) : seed_((seed ^ multiplier) & ((1ULL << 48) - 1)) {}
std::uint64_t Random::next(int bits) {
    seed_ = (seed_ * multiplier + 11) & ((1ULL << 48) - 1);
    return seed_ >> (48 - bits);
}
float Random::nextFloat() { return next(24) / float(1U << 24); }
std::uint32_t Random::nextInt() { return static_cast<std::uint32_t>(next(32)); }

double Random::nextDouble() {
    const auto high = next(26);
    return ((high << 27) + next(27)) / double(1ULL << 53);
}
double Random::nextGaussian() {
    if (haveNext_) {
        haveNext_ = false;
        return nextValue_;
    }
    double v1, v2, s;
    do {
        v1 = 2 * nextDouble() - 1;
        v2 = 2 * nextDouble() - 1;
        s = v1 * v1 + v2 * v2;
    } while (s >= 1 || s == 0);
    const double factor = std::sqrt(-2 * std::log(s) / s);
    nextValue_ = v2 * factor;
    haveNext_ = true;
    return v1 * factor;
}

namespace {
int roundedInset(int row, int width, int height, int aw, int ah) {
    const double rx = std::min(width, aw) / 2.0;
    const double ry = std::min(height, ah) / 2.0;
    const double dy = ry - std::min(row, height - 1 - row) - 0.5;
    if (dy <= 0 || rx <= 0 || ry <= 0) return 0;
    return static_cast<int>(std::ceil(rx * (1 - std::sqrt(1 - dy * dy / (ry * ry))) - 0.5));
}
}

void Graphics::fillRoundRect(int x, int y, int w, int h, int aw, int ah) {
    for (int row = 0; row < h; ++row) {
        const int inset = roundedInset(row, w, h, aw, ah);
        fillRect(x + inset, y + row, w - 2 * inset, 1);
    }
}

void Graphics::drawRoundRect(int x, int y, int w, int h, int aw, int ah) {
    for (int row = 0; row <= h; ++row) {
        const int inset = roundedInset(row, w + 1, h + 1, aw, ah);
        if (row == 0 || row == h) {
            drawLine(x + inset, y + row, x + w - inset, y + row);
        } else {
            drawLine(x + inset, y + row, x + inset, y + row);
            drawLine(x + w - inset, y + row, x + w - inset, y + row);
        }
    }
}

void Graphics::finish() { SDL_RenderFlush(renderer_); }

void Graphics::copyArea(int x, int y, int w, int h, int dx, int dy) {
    if (w <= 0 || h <= 0) return;
    if (!surface_) throw std::runtime_error("copyArea requires an offscreen surface");
    finish();
    SDL_Rect requested{x + dx_, y + dy_, w, h};
    SDL_Rect bounds{0, 0, surface_->w, surface_->h}, source;
    if (!SDL_IntersectRect(&requested, &bounds, &source)) return;
    Image copy = createImage(source.w, source.h);
    SDL_Rect destination{source.x + dx, source.y + dy, source.w, source.h};
    if (SDL_BlitSurface(surface_, &source, copy.get(), nullptr) != 0 ||
        SDL_BlitSurface(copy.get(), nullptr, surface_, &destination) != 0) {
        throw std::runtime_error(SDL_GetError());
    }
}

void Graphics::fillOval(int x, int y, int w, int h) {
    fillArc(x, y, w, h, 0, 360);
}

void Graphics::drawOval(int x, int y, int w, int h) {
    drawArc(x, y, w, h, 0, 360);
}

void Graphics::drawArc(int x, int y, int w, int h, int angle, int sweep) {
    if (w <= 0 || h <= 0 || sweep == 0) return;
    sweep = std::max(-360, std::min(360, sweep));
    const double radians = 3.14159265358979323846 / 180;
    const double rx = w / 2.0, ry = h / 2.0;
    const int steps = std::max(1, int(std::ceil(std::max(rx, ry) * std::abs(sweep) * radians)));
    int fromX = x + int(std::lround(rx + rx * std::cos(angle * radians)));
    int fromY = y + int(std::lround(ry - ry * std::sin(angle * radians)));
    for (int i = 1; i <= steps; ++i) {
        const double a = (angle + double(sweep) * i / steps) * radians;
        const int toX = x + int(std::lround(rx + rx * std::cos(a)));
        const int toY = y + int(std::lround(ry - ry * std::sin(a)));
        if (toX != fromX || toY != fromY) drawLine(fromX, fromY, toX, toY);
        fromX = toX;
        fromY = toY;
    }
}

void Graphics::fillArc(int x, int y, int w, int h, int angle, int sweep) {
    if (w <= 0 || h <= 0 || sweep == 0) return;
    if (sweep < 0) { angle += sweep; sweep = -sweep; }
    const double rx = w / 2.0, ry = h / 2.0;
    for (int row = 0; row < h; ++row) {
        const double ny = (ry - row - 0.5) / ry;
        const double limit = rx * std::sqrt(1 - ny * ny);
        const int left = int(std::ceil(rx - limit - 0.5));
        const int right = int(std::floor(rx + limit - 0.5));
        if (sweep >= 360) {
            fillRect(x + left, y + row, right - left + 1, 1);
        } else {
            for (int col = left; col <= right; ++col) {
                const double nx = (col + 0.5 - rx) / rx;
                double d = std::fmod(std::atan2(ny, nx) * (180.0 / 3.14159265358979323846) - angle, 360.0);
                if (d < 0) d += 360;
                if (d <= sweep) drawLine(x + col, y + row, x + col, y + row);
            }
        }
    }
}

void Graphics::fillPolygon(const int* x, const int* y, int count) {
    if (count < 3) return;
    const auto range = std::minmax_element(y, y + count);
    std::vector<double> crossings;
    crossings.reserve(count);
    for (int row = *range.first; row < *range.second; ++row) {
        crossings.clear();
        const double scan = row + 0.5;
        for (int i = 0; i < count; ++i) {
            const int j = (i + 1) % count;
            if ((y[i] <= scan && y[j] > scan) || (y[j] <= scan && y[i] > scan)) {
                crossings.push_back(x[i] + (scan - y[i]) * (x[j] - x[i]) / (y[j] - y[i]));
            }
        }
        std::sort(crossings.begin(), crossings.end());
        for (std::size_t i = 0; i + 1 < crossings.size(); i += 2) {
            const int left = int(std::ceil(crossings[i] - 0.5));
            const int end = int(std::ceil(crossings[i + 1] - 0.5));
            fillRect(left, row, end - left, 1);
        }
    }
}

void Graphics::drawPolygon(const int* x, const int* y, int count) {
    for (int i = 0; i < count; ++i) {
        const int j = (i + 1) % count;
        drawLine(x[i], y[i], x[j], y[j]);
    }
}
