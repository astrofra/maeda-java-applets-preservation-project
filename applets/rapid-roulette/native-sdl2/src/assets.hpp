#pragma once
#include <array>
#include <cstdint>
#include <string>
#include <vector>

namespace roulette {
struct Image {
    int width = 0, height = 0;
    std::vector<std::uint32_t> pixels; // Numeric ARGB, independent of byte order.
    static Image load(const std::string& path, int width, int height);
};

struct Assets {
    Image shiseido, maeda, font;
    std::array<std::vector<int>, 10> numerals;
    explicit Assets(const std::string& directory);
};
}
