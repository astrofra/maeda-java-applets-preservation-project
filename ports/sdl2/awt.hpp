#pragma once

#include <SDL.h>
#include <ft2build.h>
#include FT_FREETYPE_H
#include <cstdint>
#include <ctime>
#include <memory>
#include <string>

struct Color {
    std::uint8_t r, g, b;
    Color(int red=0, int green=0, int blue=0) : r(red), g(green), b(blue) {}
    int getRed() const { return r; }
    int getGreen() const { return g; }
    int getBlue() const { return b; }
    static const Color black, white, red, lightGray, darkGray, gray, blue, green, orange, cyan, yellow, magenta, pink;
    static Color getHSBColor(float hue, float saturation, float brightness);
};

struct Rectangle {
    int x, y, width, height;
    Rectangle(int x=0, int y=0, int w=0, int h=0) : x(x), y(y), width(w), height(h) {}
    bool inside(int px, int py) const;
    Rectangle unite(const Rectangle& other) const;
    void reshape(int x, int y, int w, int h) { *this = Rectangle(x, y, w, h); }
};
struct Event {
    int id, x, y, key;
    Event(int id, int x, int y, int key=0) : id(id), x(x), y(y), key(key) {}
};
struct Font {
    int size;
    bool bold;
    Font(const char* = "Helvetica", int style = 0, int size = 12) : size(size), bold((style & 1) != 0) {}
};

using Image = std::unique_ptr<SDL_Surface, decltype(&SDL_FreeSurface)>;
Image createImage(int w, int h);
Image getImage(const std::string& path);

struct Date {
    explicit Date(std::int64_t millis);
    Date(int year, int month, int day);
    int getDay() const { return value.tm_wday; }
    std::int64_t getTime() const { return millis; }
    int getYear() const { return value.tm_year; }
    int getMonth() const { return value.tm_mon; }
    int getDate() const { return value.tm_mday; }
    int getHours() const { return value.tm_hour; }
    int getMinutes() const { return value.tm_min; }
    int getSeconds() const { return value.tm_sec; }
    std::tm value{};
    std::int64_t millis = 0;
};

std::int64_t currentTimeMillis();

class Typeface {
public:
    explicit Typeface(const std::string& path);
    ~Typeface();
    Typeface(const Typeface&) = delete;
    Typeface& operator=(const Typeface&) = delete;
    FT_Face at(int size, bool bold);
private:
    FT_Library library_ = nullptr;
    FT_Face face_ = nullptr;
    int size_ = 0;
    bool bold_ = false;
};

class FontMetrics {
public:
    FontMetrics(Typeface* face, Font font) : face_(face), font_(font) {}
    int stringWidth(const std::string& text) const;
private:
    Typeface* face_;
    Font font_;
};

class Graphics {
public:
    Graphics(SDL_Renderer* renderer, Typeface* face) : renderer_(renderer), face_(face) {}
    static Graphics forImage(Image& image, Typeface* face = nullptr);
    Typeface* typeface() const { return face_; }
    void setColor(Color color);
    Color getColor() const;
    void translate(int x, int y) { dx_ += x; dy_ += y; }
    void clipRect(int x, int y, int w, int h);
    void resetClip();
    void drawRoundRect(int x, int y, int w, int h, int aw, int ah);
    void fillRoundRect(int x, int y, int w, int h, int aw, int ah);
    void setFont(Font font) { font_ = font; }
    Font getFont() const { return font_; }
    FontMetrics getFontMetrics() const { return FontMetrics(face_, font_); }
    void copyArea(int x, int y, int w, int h, int dx, int dy);
    void finish();
    void fillRect(int x, int y, int w, int h);
    void drawRect(int x, int y, int w, int h);
    void fillOval(int x, int y, int w, int h);
    void drawOval(int x, int y, int w, int h);
    void drawArc(int x, int y, int w, int h, int angle, int sweep);
    void fillArc(int x, int y, int w, int h, int angle, int sweep);
    void fillPolygon(const int* x, const int* y, int count);
    void drawPolygon(const int* x, const int* y, int count);
    void drawLine(int x1, int y1, int x2, int y2);
    void drawImage(const Image& image, int x, int y, const void* observer);
    void drawImage(const Image& image, int x, int y, int w, int h, const void* observer);
    void drawString(const std::string& text, int x, int y);
private:
    SDL_Renderer* renderer_;
    Typeface* face_;
    Font font_;
    SDL_Surface* surface_ = nullptr;
    int dx_ = 0, dy_ = 0;
    std::shared_ptr<SDL_Renderer> owned_;
};

class Random {
public:
    explicit Random(std::uint64_t seed);
    double nextGaussian();
    float nextFloat();
    std::uint32_t nextInt();
private:
    std::uint64_t seed_;
    bool haveNext_ = false;
    double nextValue_ = 0;
    std::uint64_t next(int bits);
    double nextDouble();
};
