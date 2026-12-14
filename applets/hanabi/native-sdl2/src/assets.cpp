#include "assets.hpp"
#include <fstream>
#include <memory>
#include <stdexcept>
#define STB_IMAGE_IMPLEMENTATION
#define STBI_ONLY_GIF
#define STBI_ONLY_PNG
#define STBI_WINDOWS_UTF8
#include "stb_image.h"

namespace hanabi {
Image Image::load(const std::string& path, int expectedWidth, int expectedHeight) {
    Image image;
    int channels;
    std::unique_ptr<unsigned char, decltype(&stbi_image_free)> data(
        stbi_load(path.c_str(), &image.width, &image.height, &channels, 4), stbi_image_free);
    if (!data) throw std::runtime_error("Cannot decode " + path + ": " + stbi_failure_reason());
    if (image.width != expectedWidth || image.height != expectedHeight)
        throw std::runtime_error("Unexpected image size: " + path);
    image.pixels.resize(image.width * image.height);
    for (std::size_t i = 0; i < image.pixels.size(); ++i) {
        const unsigned char* p = data.get() + i * 4;
        image.pixels[i] = (std::uint32_t(p[3]) << 24) | (std::uint32_t(p[0]) << 16)
            | (std::uint32_t(p[1]) << 8) | p[2];
    }
    return image;
}
Assets::Assets(const std::string& directory)
    : maeda(Image::load(directory + "/ims/maeda.gif", 15, 58)),
      shiseido(Image::load(directory + "/ims/shiseido.gif", 107, 22)),
      numerals(Image::load(directory + "/numerals.png", 1280, 200)) {
    for (int i = 0; i < 12; ++i) months[i] = Image::load(directory + "/ims/m" + std::to_string(i) + ".gif", 24, 9);
    std::ifstream input((directory + "/numeral-widths.txt").c_str());
    for (int font = 0; font < 5; ++font) for (int day = 1; day <= 31; ++day) {
        int width;
        if (!(input >> width) || width < 1 || width > 40) throw std::runtime_error("Invalid numeral-widths.txt");
        widths[font][day] = width;
    }
}
}
