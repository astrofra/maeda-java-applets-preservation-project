#ifndef MAEDA_CTM_H
#define MAEDA_CTM_H

#include <stddef.h>
#include <stdint.h>

#include "raster.h"

typedef struct Ctm {
    float gctm[9];
    int cp;
    float ctms[16][9];
    int penx;
    int peny;
    int onehalf;
    int *xpts;
    int *ypts;
    size_t capacity;
    size_t npts;
} Ctm;

int ctm_init(Ctm *ctm);
void ctm_destroy(Ctm *ctm);
void ctm_reset(Ctm *ctm);
void ctm_push(Ctm *ctm);
void ctm_pop(Ctm *ctm);
void ctm_rotate(Ctm *ctm, float degrees);
void ctm_translate(Ctm *ctm, float dx, float dy);
void ctm_scale(Ctm *ctm, float sx, float sy);
void ctm_moveto(Ctm *ctm, float x, float y);
void ctm_curveto(Ctm *ctm, float p2x, float p2y, float p3x, float p3y, float p4x, float p4y);
void ctm_fill(Ctm *ctm, Framebuffer *framebuffer, uint32_t color);
int ctm_map_x(const Ctm *ctm, float x, float y);
int ctm_map_y(const Ctm *ctm, float x, float y);

#endif
