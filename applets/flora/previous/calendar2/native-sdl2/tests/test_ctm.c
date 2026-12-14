#include <stdio.h>

#include "ctm.h"
#include "raster.h"

static int expect_true(int condition, const char *message) {
    if (!condition) {
        fprintf(stderr, "%s\n", message);
        return 1;
    }
    return 0;
}

int main(void) {
    Ctm ctm;
    if (ctm_init(&ctm) != 0) {
        fprintf(stderr, "ctm init failed\n");
        return 1;
    }

    if (expect_true(ctm_map_x(&ctm, 10.0f, 5.0f) == 10, "identity x mapping failed") ||
        expect_true(ctm_map_y(&ctm, 10.0f, 5.0f) == 5, "identity y mapping failed")) {
        ctm_destroy(&ctm);
        return 1;
    }

    ctm_translate(&ctm, 100.0f, 50.0f);
    if (expect_true(ctm_map_x(&ctm, 0.0f, 0.0f) == 100, "translate x mapping failed") ||
        expect_true(ctm_map_y(&ctm, 0.0f, 0.0f) == 50, "translate y mapping failed")) {
        ctm_destroy(&ctm);
        return 1;
    }

    ctm_push(&ctm);
    ctm_scale(&ctm, 2.0f, 3.0f);
    if (expect_true(ctm_map_x(&ctm, 5.0f, 0.0f) == 110, "scale x mapping failed") ||
        expect_true(ctm_map_y(&ctm, 0.0f, 5.0f) == 65, "scale y mapping failed")) {
        ctm_destroy(&ctm);
        return 1;
    }

    ctm_pop(&ctm);
    if (expect_true(ctm_map_x(&ctm, 5.0f, 0.0f) == 105, "push/pop restore x failed") ||
        expect_true(ctm_map_y(&ctm, 0.0f, 5.0f) == 55, "push/pop restore y failed")) {
        ctm_destroy(&ctm);
        return 1;
    }

    Framebuffer framebuffer;
    if (framebuffer_init(&framebuffer, 64, 64) != 0) {
        ctm_destroy(&ctm);
        fprintf(stderr, "framebuffer init failed\n");
        return 1;
    }

    framebuffer_clear(&framebuffer, framebuffer_rgb(0, 0, 0));
    ctm_reset(&ctm);
    ctm_translate(&ctm, 32.0f, 32.0f);
    ctm_moveto(&ctm, 0.0f, 0.0f);
    ctm_curveto(&ctm, 10.0f, 0.0f, 10.0f, 10.0f, 0.0f, 10.0f);
    ctm_curveto(&ctm, -10.0f, 10.0f, -10.0f, 0.0f, 0.0f, 0.0f);
    ctm_fill(&ctm, &framebuffer, framebuffer_rgb(255, 0, 0));

    if (expect_true(framebuffer.pixels[32 * framebuffer.width + 32] != framebuffer_rgb(0, 0, 0), "filled curve did not write pixels")) {
        framebuffer_destroy(&framebuffer);
        ctm_destroy(&ctm);
        return 1;
    }

    framebuffer_destroy(&framebuffer);
    ctm_destroy(&ctm);
    return 0;
}
