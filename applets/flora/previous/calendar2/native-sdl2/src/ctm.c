#include "ctm.h"

#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAEDA_PI 3.14159265358979323846

static void ctm_copy_mat3x3(const float *src, float *dst) {
    memcpy(dst, src, sizeof(float) * 9);
}

static void ctm_mult_mat3x3(const float *a, const float *b, float *dest) {
    dest[0] = a[0] * b[0] + a[1] * b[3] + a[2] * b[6];
    dest[1] = a[0] * b[1] + a[1] * b[4] + a[2] * b[7];
    dest[2] = 0.0f;
    dest[3] = a[3] * b[0] + a[4] * b[3] + a[5] * b[6];
    dest[4] = a[3] * b[1] + a[4] * b[4] + a[5] * b[7];
    dest[5] = 0.0f;
    dest[6] = a[6] * b[0] + a[7] * b[3] + a[8] * b[6];
    dest[7] = a[6] * b[1] + a[7] * b[4] + a[8] * b[7];
    dest[8] = 1.0f;
}

static void ctm_identity(float *matrix) {
    matrix[0] = 1.0f;
    matrix[1] = 0.0f;
    matrix[2] = 0.0f;
    matrix[3] = 0.0f;
    matrix[4] = 1.0f;
    matrix[5] = 0.0f;
    matrix[6] = 0.0f;
    matrix[7] = 0.0f;
    matrix[8] = 1.0f;
}

static void ctm_make_translation(float *matrix, float dx, float dy) {
    ctm_identity(matrix);
    matrix[6] = dx;
    matrix[7] = dy;
}

static void ctm_make_scale(float *matrix, float sx, float sy) {
    ctm_identity(matrix);
    matrix[0] = sx;
    matrix[4] = sy;
}

static void ctm_make_rotation(float *matrix, float degrees) {
    double theta = (double)degrees * MAEDA_PI / 180.0;
    ctm_identity(matrix);
    matrix[0] = (float)cos(theta);
    matrix[1] = (float)sin(theta);
    matrix[3] = -(float)sin(theta);
    matrix[4] = (float)cos(theta);
}

static void ctm_transform(float *matrix, const float *transform) {
    float scratch[9];
    ctm_copy_mat3x3(matrix, scratch);
    ctm_mult_mat3x3(transform, scratch, matrix);
}

static int ctm_ensure_capacity(Ctm *ctm, size_t extra) {
    if (ctm->npts + extra < ctm->capacity) {
        return 0;
    }

    size_t new_capacity = ctm->capacity + 256;
    while (ctm->npts + extra >= new_capacity) {
        new_capacity += 256;
    }

    int *new_xpts = realloc(ctm->xpts, sizeof(int) * new_capacity);
    if (new_xpts == NULL) {
        return -1;
    }

    int *new_ypts = realloc(ctm->ypts, sizeof(int) * new_capacity);
    if (new_ypts == NULL) {
        ctm->xpts = new_xpts;
        return -1;
    }

    ctm->xpts = new_xpts;
    ctm->ypts = new_ypts;
    ctm->capacity = new_capacity;
    return 0;
}

static void ctm_add_point(Ctm *ctm, int x, int y) {
    if (ctm_ensure_capacity(ctm, 1) != 0) {
        return;
    }

    ctm->penx = x;
    ctm->peny = y;
    ctm->xpts[ctm->npts] = x;
    ctm->ypts[ctm->npts] = y;
    ctm->npts += 1;
}

static void ctm_bezier_curve(Ctm *ctm, int x1, int y1, int x2, int y2, int x3, int y3, int x4, int y4) {
    int x5 = (x1 + x2) >> 1;
    int x6 = (x2 + x3) >> 1;
    int x7 = (x3 + x4) >> 1;
    int x8 = (x5 + x6) >> 1;
    int x9 = (x6 + x7) >> 1;
    int x10 = (x8 + x9) >> 1;
    int y5 = (y1 + y2) >> 1;
    int y6 = (y2 + y3) >> 1;
    int y7 = (y3 + y4) >> 1;
    int y8 = (y5 + y6) >> 1;
    int y9 = (y6 + y7) >> 1;
    int y10 = (y8 + y9) >> 1;

    int dx = abs(x10 - x1) >> 16;
    int dy = abs(y10 - y1) >> 16;
    if (dx + dy > 10) {
        ctm_bezier_curve(ctm, x1, y1, x5, y5, x8, y8, x10, y10);
    }

    int new_x = (x10 + ctm->onehalf) >> 16;
    int new_y = (y10 + ctm->onehalf) >> 16;
    ctm_add_point(ctm, new_x, new_y);

    dx = abs(x4 - x10) >> 16;
    dy = abs(y4 - y10) >> 16;
    if (dx + dy > 10) {
        ctm_bezier_curve(ctm, x10, y10, x9, y9, x7, y7, x4, y4);
    }
}

int ctm_init(Ctm *ctm) {
    memset(ctm, 0, sizeof(*ctm));
    ctm->capacity = 256;
    ctm->xpts = malloc(sizeof(int) * ctm->capacity);
    ctm->ypts = malloc(sizeof(int) * ctm->capacity);
    if (ctm->xpts == NULL || ctm->ypts == NULL) {
        free(ctm->xpts);
        free(ctm->ypts);
        memset(ctm, 0, sizeof(*ctm));
        return -1;
    }

    ctm->onehalf = 32768;
    ctm_reset(ctm);
    return 0;
}

void ctm_destroy(Ctm *ctm) {
    free(ctm->xpts);
    free(ctm->ypts);
    memset(ctm, 0, sizeof(*ctm));
}

void ctm_reset(Ctm *ctm) {
    ctm->cp = 0;
    ctm_identity(ctm->gctm);
    ctm_copy_mat3x3(ctm->gctm, ctm->ctms[0]);
    ctm->npts = 0;
}

void ctm_push(Ctm *ctm) {
    if (ctm->cp >= 15) {
        return;
    }

    ctm_copy_mat3x3(ctm->gctm, ctm->ctms[ctm->cp]);
    ctm->cp += 1;
    ctm_copy_mat3x3(ctm->gctm, ctm->ctms[ctm->cp]);
}

void ctm_pop(Ctm *ctm) {
    ctm->cp -= 1;
    if (ctm->cp < 0) {
        ctm->cp = 0;
        return;
    }

    ctm_copy_mat3x3(ctm->ctms[ctm->cp], ctm->gctm);
}

void ctm_rotate(Ctm *ctm, float degrees) {
    float rotation[9];
    ctm_make_rotation(rotation, degrees);
    ctm_transform(ctm->gctm, rotation);
}

void ctm_translate(Ctm *ctm, float dx, float dy) {
    float translation[9];
    ctm_make_translation(translation, dx, dy);
    ctm_transform(ctm->gctm, translation);
}

void ctm_scale(Ctm *ctm, float sx, float sy) {
    float scale[9];
    ctm_make_scale(scale, sx, sy);
    ctm_transform(ctm->gctm, scale);
}

int ctm_map_x(const Ctm *ctm, float x, float y) {
    return (int)(x * ctm->gctm[0] + y * ctm->gctm[3] + ctm->gctm[6] + 0.5f);
}

int ctm_map_y(const Ctm *ctm, float x, float y) {
    return (int)(x * ctm->gctm[1] + y * ctm->gctm[4] + ctm->gctm[7] + 0.5f);
}

void ctm_moveto(Ctm *ctm, float x, float y) {
    ctm->penx = ctm_map_x(ctm, x, y);
    ctm->peny = ctm_map_y(ctm, x, y);
    ctm->npts = 0;
    ctm_add_point(ctm, ctm->penx, ctm->peny);
}

void ctm_curveto(Ctm *ctm, float p2x, float p2y, float p3x, float p3y, float p4x, float p4y) {
    int a = ctm_map_x(ctm, p2x, p2y);
    int b = ctm_map_y(ctm, p2x, p2y);
    int c = ctm_map_x(ctm, p3x, p3y);
    int d = ctm_map_y(ctm, p3x, p3y);
    int e = ctm_map_x(ctm, p4x, p4y);
    int f = ctm_map_y(ctm, p4x, p4y);
    ctm_bezier_curve(ctm, ctm->penx << 16, ctm->peny << 16, a << 16, b << 16, c << 16, d << 16, e << 16, f << 16);
    ctm_add_point(ctm, e, f);
}

void ctm_fill(Ctm *ctm, Framebuffer *framebuffer, uint32_t color) {
    framebuffer_fill_polygon(framebuffer, ctm->xpts, ctm->ypts, ctm->npts, color);
    ctm->npts = 0;
}
