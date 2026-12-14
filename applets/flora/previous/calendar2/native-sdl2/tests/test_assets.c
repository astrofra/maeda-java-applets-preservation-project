#include <stdio.h>

#include "assets.h"

static int expect_true(int condition, const char *message) {
    if (!condition) {
        fprintf(stderr, "%s\n", message);
        return 1;
    }
    return 0;
}

int main(void) {
    AssetSet assets;
    if (assets_load(&assets) != 0) {
        fprintf(stderr, "asset loading failed\n");
        return 1;
    }

    if (expect_true(assets.shiseido.surface != NULL, "missing shiseido asset") ||
        expect_true(assets.maeda2.surface != NULL, "missing maeda2 asset")) {
        assets_destroy(&assets);
        return 1;
    }

    for (int i = 0; i < 10; ++i) {
        if (expect_true(assets.red_digits[i].surface != NULL, "missing red digit asset") ||
            expect_true(assets.blue_digits[i].surface != NULL, "missing blue digit asset") ||
            expect_true(assets.red_digits[i].surface->w > 0 && assets.red_digits[i].surface->h > 0, "invalid red digit size") ||
            expect_true(assets.blue_digits[i].surface->w > 0 && assets.blue_digits[i].surface->h > 0, "invalid blue digit size")) {
            assets_destroy(&assets);
            return 1;
        }
    }

    assets_destroy(&assets);
    return 0;
}
