#include "assets.hpp"
#include <fstream>
#include <memory>
#include <sstream>
#include <stdexcept>
#define STB_IMAGE_IMPLEMENTATION
#define STBI_ONLY_PNG
#define STBI_WINDOWS_UTF8
#include "stb_image.h"

namespace roulette {
Image Image::load(const std::string& path, int expectedWidth, int expectedHeight) {
    Image image;
    int channels = 0;
    std::unique_ptr<unsigned char, decltype(&stbi_image_free)> bytes(
        stbi_load(path.c_str(), &image.width, &image.height, &channels, 4), stbi_image_free);
    if (!bytes) throw std::runtime_error("Cannot decode " + path + ": " + stbi_failure_reason());
    if (image.width != expectedWidth || image.height != expectedHeight)
        throw std::runtime_error("Unexpected dimensions: " + path);
    image.pixels.resize(static_cast<std::size_t>(image.width * image.height));
    for (std::size_t i = 0; i < image.pixels.size(); ++i) {
        const unsigned char* p = bytes.get() + i * 4;
        image.pixels[i] = (std::uint32_t(p[3]) << 24) | (std::uint32_t(p[0]) << 16)
            | (std::uint32_t(p[1]) << 8) | p[2];
    }
    return image;
}

Assets::Assets(const std::string& directory)
    : shiseido(Image::load(directory + "/shiseido.png", 65, 12)),
      maeda(Image::load(directory + "/john-maeda.png", 10, 52)),
      font(Image::load(directory + "/font.png", 215, 7)) {
    std::ifstream input((directory + "/curved-numerals.txt").c_str());
    if (!input) throw std::runtime_error("Missing curved-numerals.txt in " + directory);
    std::string line;
    for (std::size_t digit = 0; digit < numerals.size(); ++digit) {
        if (!std::getline(input, line)) throw std::runtime_error("Missing numeral command row");
        std::istringstream values(line);
        int value;
        while (values >> value) numerals[digit].push_back(value);
        std::size_t index = 0;
        for (int row = 0; row < 5; ++row) {
            while (index < numerals[digit].size() && numerals[digit][index] != -1) {
                if (index + 1 >= numerals[digit].size() || numerals[digit][index] < 0
                    || numerals[digit][index] > 3 || numerals[digit][index + 1] < 1
                    || numerals[digit][index + 1] > 3) throw std::runtime_error("Invalid numeral pair");
                index += 2;
            }
            if (index >= numerals[digit].size()) throw std::runtime_error("Missing numeral row terminator");
            ++index;
        }
        if (index != numerals[digit].size()) throw std::runtime_error("Extra numeral data");
    }
}
}
