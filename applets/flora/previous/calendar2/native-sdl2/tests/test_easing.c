#include <math.h>
#include <stdio.h>

#include "easing.h"

static int expect_true(int condition, const char *message) {
    if (!condition) {
        fprintf(stderr, "%s\n", message);
        return 1;
    }
    return 0;
}

int main(void) {
    FloatEasing easing;
    easing_float_init(&easing, 2000);
    easing_float_next(&easing, 42.0f);
    easing_float_next(&easing, 42.0f);

    if (expect_true(fabsf(easing_float_value(&easing, 1000) - 42.0f) < 0.001f, "initial float easing mismatch")) {
        return 1;
    }

    easing_float_next(&easing, 10.0f);
    float start = easing_float_value(&easing, 2000);
    float middle = easing_float_value(&easing, 3000);
    float end = easing_float_value(&easing, 4000);
    if (expect_true(fabsf(start - 42.0f) < 0.001f, "float easing start mismatch") ||
        expect_true(middle < start && middle > end, "float easing midpoint should interpolate") ||
        expect_true(fabsf(end - 10.0f) < 0.001f, "float easing end mismatch")) {
        return 1;
    }

    IntEasing int_easing;
    easing_int_init(&int_easing, 2000);
    easing_int_next(&int_easing, 100);
    easing_int_next(&int_easing, 100);
    if (expect_true(easing_int_value(&int_easing, 5000) == 100, "initial int easing mismatch")) {
        return 1;
    }

    easing_int_next(&int_easing, 25);
    int int_start = easing_int_value(&int_easing, 6000);
    int int_middle = easing_int_value(&int_easing, 7000);
    int int_end = easing_int_value(&int_easing, 8000);
    if (expect_true(int_start == 100, "int easing start mismatch") ||
        expect_true(int_middle < int_start && int_middle > int_end, "int easing midpoint should interpolate") ||
        expect_true(int_end == 25, "int easing end mismatch")) {
        return 1;
    }

    return 0;
}
