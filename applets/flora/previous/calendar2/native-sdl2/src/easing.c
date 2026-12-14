#include "easing.h"

static void easing_float_rewind(FloatEasing *easing) {
    easing->t = UINT64_MAX;
    easing->done = false;
}

static void easing_int_rewind(IntEasing *easing) {
    easing->t = UINT64_MAX;
    easing->done = false;
}

void easing_float_init(FloatEasing *easing, uint64_t duration_ms) {
    easing->t = UINT64_MAX;
    easing->dur = duration_ms;
    easing->done = false;
    easing->a = 0.0f;
    easing->b = 0.0f;
    easing->cx = 0.0f;
}

void easing_float_set(FloatEasing *easing, float a, float b, uint64_t duration_ms) {
    easing->a = a;
    easing->b = b;
    easing->dur = duration_ms;
    easing->cx = a;
    easing_float_rewind(easing);
}

void easing_float_next(FloatEasing *easing, float target) {
    easing->a = easing->cx;
    easing->b = target;
    easing_float_rewind(easing);
    easing->cx = target;
}

float easing_float_value(FloatEasing *easing, uint64_t now_ms) {
    if (easing->t == UINT64_MAX) {
        easing->t = now_ms;
        return easing->a;
    }

    uint64_t dt = now_ms - easing->t;
    if (dt >= easing->dur) {
        easing->done = true;
        easing->cx = easing->b;
        return easing->b;
    }

    dt = easing->dur - dt;
    uint64_t top = dt * dt * dt;
    uint64_t bot = easing->dur * easing->dur * easing->dur;
    easing->cx = (float)top * (easing->a - easing->b) / (float)bot + easing->b;
    return easing->cx;
}

void easing_int_init(IntEasing *easing, uint64_t duration_ms) {
    easing->t = UINT64_MAX;
    easing->dur = duration_ms;
    easing->done = false;
    easing->a = 0;
    easing->b = 0;
    easing->cx = 0;
}

void easing_int_set(IntEasing *easing, int a, int b, uint64_t duration_ms) {
    easing->a = a;
    easing->b = b;
    easing->dur = duration_ms;
    easing->cx = a;
    easing_int_rewind(easing);
}

void easing_int_next(IntEasing *easing, int target) {
    easing->a = easing->cx;
    easing->b = target;
    easing_int_rewind(easing);
    easing->cx = target;
}

int easing_int_value(IntEasing *easing, uint64_t now_ms) {
    if (easing->t == UINT64_MAX) {
        easing->t = now_ms;
        return easing->a;
    }

    uint64_t dt = now_ms - easing->t;
    if (dt >= easing->dur) {
        easing->done = true;
        easing->cx = easing->b;
        return easing->b;
    }

    dt = easing->dur - dt;
    uint64_t top = dt * dt * dt;
    uint64_t bot = easing->dur * easing->dur * easing->dur;
    easing->cx = (int)((double)top * (easing->a - easing->b) / (double)bot + easing->b);
    return easing->cx;
}
