#ifndef MAEDA_ASSETS_H
#define MAEDA_ASSETS_H

#include <stdbool.h>
#include <stdint.h>
#include <SDL.h>

typedef struct BitmapAsset {
    SDL_Surface *surface;
    uint32_t color_key;
    bool use_color_key;
} BitmapAsset;

typedef struct AssetSet {
    BitmapAsset shiseido;
    BitmapAsset maeda2;
    BitmapAsset red_digits[10];
    BitmapAsset blue_digits[10];
} AssetSet;

int assets_load(AssetSet *assets);
void assets_destroy(AssetSet *assets);

const BitmapAsset *assets_red_digit(const AssetSet *assets, int digit);
const BitmapAsset *assets_blue_digit(const AssetSet *assets, int digit);

#endif
