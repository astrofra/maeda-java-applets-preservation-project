#ifndef MAEDA_RASTER_H
#define MAEDA_RASTER_H

#include <stddef.h>
#include <stdint.h>
#include <SDL.h>

#include "assets.h"

typedef struct Framebuffer {
    int width;
    int height;
    uint32_t *pixels;
} Framebuffer;

int framebuffer_init(Framebuffer *framebuffer, int width, int height);
void framebuffer_destroy(Framebuffer *framebuffer);
void framebuffer_clear(Framebuffer *framebuffer, uint32_t color);
void framebuffer_set_pixel(Framebuffer *framebuffer, int x, int y, uint32_t color);
void framebuffer_draw_rect_outline(Framebuffer *framebuffer, int x, int y, int w, int h, uint32_t color);
void framebuffer_draw_line(Framebuffer *framebuffer, int x1, int y1, int x2, int y2, uint32_t color);
void framebuffer_fill_polygon(Framebuffer *framebuffer, const int *xpts, const int *ypts, size_t npts, uint32_t color);
void framebuffer_blit_asset(Framebuffer *framebuffer, const BitmapAsset *asset, int dst_x, int dst_y);
uint32_t framebuffer_rgb(uint8_t r, uint8_t g, uint8_t b);

#endif
