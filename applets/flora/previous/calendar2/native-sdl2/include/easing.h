#ifndef MAEDA_EASING_H
#define MAEDA_EASING_H

#include <stdbool.h>
#include <stdint.h>

typedef struct FloatEasing {
    uint64_t t;
    uint64_t dur;
    bool done;
    float a;
    float b;
    float cx;
} FloatEasing;

typedef struct IntEasing {
    uint64_t t;
    uint64_t dur;
    bool done;
    int a;
    int b;
    int cx;
} IntEasing;

void easing_float_init(FloatEasing *easing, uint64_t duration_ms);
void easing_float_set(FloatEasing *easing, float a, float b, uint64_t duration_ms);
void easing_float_next(FloatEasing *easing, float target);
float easing_float_value(FloatEasing *easing, uint64_t now_ms);

void easing_int_init(IntEasing *easing, uint64_t duration_ms);
void easing_int_set(IntEasing *easing, int a, int b, uint64_t duration_ms);
void easing_int_next(IntEasing *easing, int target);
int easing_int_value(IntEasing *easing, uint64_t now_ms);

#endif
