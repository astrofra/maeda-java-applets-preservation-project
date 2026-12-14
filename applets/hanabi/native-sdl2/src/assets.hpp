#pragma once
#include <array>
#include <cstdint>
#include <string>
#include <vector>

namespace hanabi {
struct Image {
    int width = 0, height = 0;
    std::vector<std::uint32_t> pixels;
    static Image load(const std::string& path, int width, int height);
};
struct Assets {
    std::array<Image, 12> months;
    Image maeda, shiseido, numerals;
    std::array<std::array<int, 32>, 5> widths{};
    explicit Assets(const std::string& directory);
};
}
