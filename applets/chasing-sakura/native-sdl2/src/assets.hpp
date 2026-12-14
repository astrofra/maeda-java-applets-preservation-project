#pragma once
#include <array>
#include <cstdint>
#include <string>
#include <vector>

namespace sakura {
struct Image {
    int width, height;
    std::vector<std::uint32_t> pixels;
    Image(int w=0, int h=0) : width(w), height(h), pixels(w*h, 0xff000000u) {}
    static Image load(const std::string& path, int width, int height);
};
struct AudioSample {
    std::vector<std::int16_t> pcm;
    static AudioSample loadAu(const std::string& path);
};
struct Assets {
    Image font, signature, shiseido;
    std::array<AudioSample,37> notes;
    explicit Assets(const std::string& directory);
};
}
