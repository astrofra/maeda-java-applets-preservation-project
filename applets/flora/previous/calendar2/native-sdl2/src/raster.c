#include "raster.h"

#include <limits.h>
#include <math.h>
#include <stdbool.h>
#include <stdlib.h>
#include <string.h>

int framebuffer_init(Framebuffer *framebuffer, int width, int height) {
    framebuffer->width = width;
    framebuffer->height = height;
    framebuffer->pixels = calloc((size_t)width * (size_t)height, sizeof(uint32_t));
    return framebuffer->pixels != NULL ? 0 : -1;
}

void framebuffer_destroy(Framebuffer *framebuffer) {
    free(framebuffer->pixels);
    framebuffer->pixels = NULL;
    framebuffer->width = 0;
    framebuffer->height = 0;
}

uint32_t framebuffer_rgb(uint8_t r, uint8_t g, uint8_t b) {
    return 0xFF000000u | ((uint32_t)r << 16) | ((uint32_t)g << 8) | (uint32_t)b;
}

void framebuffer_clear(Framebuffer *framebuffer, uint32_t color) {
    size_t count = (size_t)framebuffer->width * (size_t)framebuffer->height;
    for (size_t i = 0; i < count; ++i) {
        framebuffer->pixels[i] = color;
    }
}

void framebuffer_set_pixel(Framebuffer *framebuffer, int x, int y, uint32_t color) {
    if (x < 0 || y < 0 || x >= framebuffer->width || y >= framebuffer->height) {
        return;
    }

    framebuffer->pixels[(size_t)y * (size_t)framebuffer->width + (size_t)x] = color;
}

static void framebuffer_draw_horizontal_line(Framebuffer *framebuffer, int x1, int x2, int y, uint32_t color) {
    if (y < 0 || y >= framebuffer->height) {
        return;
    }

    if (x1 > x2) {
        int tmp = x1;
        x1 = x2;
        x2 = tmp;
    }

    if (x2 < 0 || x1 >= framebuffer->width) {
        return;
    }

    if (x1 < 0) {
        x1 = 0;
    }
    if (x2 >= framebuffer->width) {
        x2 = framebuffer->width - 1;
    }

    for (int x = x1; x <= x2; ++x) {
        framebuffer_set_pixel(framebuffer, x, y, color);
    }
}

void framebuffer_draw_line(Framebuffer *framebuffer, int x1, int y1, int x2, int y2, uint32_t color) {
    int dx = abs(x2 - x1);
    int sx = x1 < x2 ? 1 : -1;
    int dy = -abs(y2 - y1);
    int sy = y1 < y2 ? 1 : -1;
    int err = dx + dy;

    for (;;) {
        framebuffer_set_pixel(framebuffer, x1, y1, color);
        if (x1 == x2 && y1 == y2) {
            return;
        }
        int e2 = 2 * err;
        if (e2 >= dy) {
            err += dy;
            x1 += sx;
        }
        if (e2 <= dx) {
            err += dx;
            y1 += sy;
        }
    }
}

void framebuffer_draw_rect_outline(Framebuffer *framebuffer, int x, int y, int w, int h, uint32_t color) {
    framebuffer_draw_horizontal_line(framebuffer, x, x + w - 1, y, color);
    framebuffer_draw_horizontal_line(framebuffer, x, x + w - 1, y + h - 1, color);
    framebuffer_draw_line(framebuffer, x, y, x, y + h - 1, color);
    framebuffer_draw_line(framebuffer, x + w - 1, y, x + w - 1, y + h - 1, color);
}

static int compare_ints(const void *lhs, const void *rhs) {
    int a = *(const int *)lhs;
    int b = *(const int *)rhs;
    return (a > b) - (a < b);
}

void framebuffer_fill_polygon(Framebuffer *framebuffer, const int *xpts, const int *ypts, size_t npts, uint32_t color) {
    if (npts < 3) {
        return;
    }

    int min_y = INT_MAX;
    int max_y = INT_MIN;
    for (size_t i = 0; i < npts; ++i) {
        if (ypts[i] < min_y) {
            min_y = ypts[i];
        }
        if (ypts[i] > max_y) {
            max_y = ypts[i];
        }
    }

    if (min_y < 0) {
        min_y = 0;
    }
    if (max_y >= framebuffer->height) {
        max_y = framebuffer->height - 1;
    }

    int *intersections = malloc(sizeof(int) * npts);
    if (intersections == NULL) {
        return;
    }

    for (int scan_y = min_y; scan_y <= max_y; ++scan_y) {
        double sample_y = (double)scan_y + 0.5;
        size_t count = 0;

        for (size_t i = 0, j = npts - 1; i < npts; j = i++) {
            int x1 = xpts[j];
            int y1 = ypts[j];
            int x2 = xpts[i];
            int y2 = ypts[i];

            bool crosses = ((double)y1 <= sample_y && (double)y2 > sample_y) ||
                           ((double)y2 <= sample_y && (double)y1 > sample_y);
            if (!crosses) {
                continue;
            }

            double x = x1 + (sample_y - (double)y1) * (double)(x2 - x1) / (double)(y2 - y1);
            intersections[count++] = (int)lround(x);
        }

        qsort(intersections, count, sizeof(int), compare_ints);

        for (size_t i = 0; i + 1 < count; i += 2) {
            framebuffer_draw_horizontal_line(framebuffer, intersections[i], intersections[i + 1], scan_y, color);
        }
    }

    free(intersections);
}

void framebuffer_blit_asset(Framebuffer *framebuffer, const BitmapAsset *asset, int dst_x, int dst_y) {
    if (asset == NULL || asset->surface == NULL) {
        return;
    }

    SDL_Surface *surface = asset->surface;
    if (SDL_MUSTLOCK(surface) && SDL_LockSurface(surface) != 0) {
        return;
    }

    int width = surface->w;
    int height = surface->h;
    int pitch = surface->pitch / (int)sizeof(uint32_t);
    uint32_t *pixels = (uint32_t *)surface->pixels;

    for (int y = 0; y < height; ++y) {
        for (int x = 0; x < width; ++x) {
            uint32_t pixel = pixels[y * pitch + x];
            if (asset->use_color_key && pixel == asset->color_key) {
                continue;
            }
            framebuffer_set_pixel(framebuffer, dst_x + x, dst_y + y, pixel);
        }
    }

    if (SDL_MUSTLOCK(surface)) {
        SDL_UnlockSurface(surface);
    }
}
