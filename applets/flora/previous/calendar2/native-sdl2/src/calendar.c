#include "calendar.h"

#include <math.h>
#include <stdio.h>
#include <string.h>
#include <time.h>

static void calendar_mvector(CalendarState *state, float ca, float cb, float cc, float cd, int ce, int cf, float cg, int ch, SDL_Color color, uint64_t now_ms) {
    (void)now_ms;
    easing_float_next(&state->a, ca);
    easing_float_next(&state->b, cb);
    easing_float_next(&state->c, cc);
    easing_float_next(&state->d, cd);
    easing_int_next(&state->e, ce);
    easing_int_next(&state->f, cf);
    easing_float_next(&state->g, cg);
    easing_int_next(&state->h, ch);
    easing_int_next(&state->colr, color.r);
    easing_int_next(&state->colg, color.g);
    easing_int_next(&state->colb, color.b);
}

static void calendar_add_morph(CalendarState *state, float ca, float cb, float cc, float cd, int ce, int cf, float cg, int ch, SDL_Color color) {
    if (!state->easing_ready) {
        easing_float_init(&state->a, (uint64_t)state->gdur);
        easing_float_init(&state->b, (uint64_t)state->gdur);
        easing_float_init(&state->c, (uint64_t)state->gdur);
        easing_float_init(&state->d, (uint64_t)state->gdur);
        easing_float_init(&state->g, (uint64_t)state->gdur);
        easing_int_init(&state->e, (uint64_t)state->gdur);
        easing_int_init(&state->f, (uint64_t)state->gdur);
        easing_int_init(&state->h, (uint64_t)state->gdur);
        easing_int_init(&state->colr, (uint64_t)state->gdur);
        easing_int_init(&state->colg, (uint64_t)state->gdur);
        easing_int_init(&state->colb, (uint64_t)state->gdur);
        calendar_mvector(state, ca, cb, cc, cd, ce, cf, cg, ch, color, 0);
        calendar_mvector(state, ca, cb, cc, cd, ce, cf, cg, ch, color, 0);
        state->easing_ready = true;
    }

    MorphPreset *morph = &state->morphs[state->nmorphs++];
    morph->a = ca;
    morph->b = cb;
    morph->c = cc;
    morph->d = cd;
    morph->e = ce;
    morph->f = cf;
    morph->g = cg;
    morph->h = ch;
    morph->color = color;
}

static void calendar_seed_morphs(CalendarState *state) {
    calendar_add_morph(state, 15.5242f, 208.079f, 48.3322f, 2.13347f, 84, 295, 13.0f, 257, (SDL_Color){255, 175, 175, 255});
    calendar_add_morph(state, 35.3553f, 76.0592f, 94.6256f, 2.52134f, 111, 202, 80.1561f, 320, (SDL_Color){104, 41, 94, 255});
    calendar_add_morph(state, 30.2655f, 72.2772f, 125.575f, -3.84251f, 104, 305, 58.0086f, 171, (SDL_Color){0, 0, 255, 255});
    calendar_add_morph(state, 43.0f, 83.1865f, 107.517f, 0.321751f, 61, 116, 140.688f, 310, (SDL_Color){255, 200, 0, 255});
    calendar_add_morph(state, 12.0416f, 160.178f, 64.2806f, 2.64723f, 110, 244, 9.21954f, 218, (SDL_Color){255, 0, 0, 255});
    calendar_add_morph(state, 90.7965f, 152.856f, 15.8114f, 0.566227f, 164, 249, 114.983f, 332, (SDL_Color){255, 255, 255, 255});
    calendar_add_morph(state, 30.0666f, 260.864f, 60.1664f, 0.855933f, 144, 288, 15.2643f, 147, (SDL_Color){0, 255, 0, 255});
    calendar_add_morph(state, 20.6155f, 50.04f, 54.0833f, 1.5153f, 58, 139, 47.8853f, 348, (SDL_Color){255, 255, 0, 255});
}

static uint32_t color_blend(uint32_t base, uint32_t other, float per) {
    int r = (int)(((float)((base >> 16) & 0xFF) * per) + ((1.0f - per) * (float)((other >> 16) & 0xFF)));
    int g = (int)(((float)((base >> 8) & 0xFF) * per) + ((1.0f - per) * (float)((other >> 8) & 0xFF)));
    int b = (int)(((float)(base & 0xFF) * per) + ((1.0f - per) * (float)(other & 0xFF)));

    if (r < 0) r = 0;
    if (r > 255) r = 255;
    if (g < 0) g = 0;
    if (g > 255) g = 255;
    if (b < 0) b = 0;
    if (b > 255) b = 255;

    return framebuffer_rgb((uint8_t)r, (uint8_t)g, (uint8_t)b);
}

static void calendar_draw_petal2(CalendarState *state, Framebuffer *framebuffer, float loarm, float arma, float armb, float rot, int x, int y, float hiarm, int hiy, uint32_t color) {
    float ax = (float)x - (float)(arma * cos(rot));
    float ay = (float)y - (float)(arma * sin(rot));
    float bx = (float)x + (float)(armb * cos(rot));
    float by = (float)y + (float)(armb * sin(rot));

    ctm_moveto(&state->ctm, 0.0f, 0.0f);
    ctm_curveto(&state->ctm, loarm, 0.0f, ax, ay, (float)x, (float)y);
    ctm_curveto(&state->ctm, bx, by, hiarm, (float)hiy, 0.0f, (float)hiy);
    ctm_curveto(&state->ctm, -hiarm, (float)hiy, -bx, by, (float)(-x), (float)y);
    ctm_curveto(&state->ctm, -ax, ay, -loarm, 0.0f, 0.0f, 0.0f);
    ctm_fill(&state->ctm, framebuffer, color);
}

static void calendar_draw_flower(CalendarState *state, Framebuffer *framebuffer, uint64_t now_ms) {
    float ca = 0.0f;
    float cb = 0.0f;
    float cc = 0.0f;
    float cd = 0.0f;
    float cg = 0.0f;
    int ce = 0;
    int cf = 0;
    int ch = 0;
    float rotval = (float)(now_ms % 10000ULL) * 360.0f / 10000.0f;

    uint32_t base_color = framebuffer_rgb(
        (uint8_t)easing_int_value(&state->colr, now_ms),
        (uint8_t)easing_int_value(&state->colg, now_ms),
        (uint8_t)easing_int_value(&state->colb, now_ms)
    );

    for (int i = 1; i < state->npetals; ++i) {
        ctm_push(&state->ctm);
        ctm_rotate(&state->ctm, (float)(i * 360 / state->npetals) + rotval);
        uint32_t color = color_blend(base_color, framebuffer_rgb(0, 0, 0), (float)i / (float)(state->npetals - 1));

        if (i == 1) {
            ca = easing_float_value(&state->a, now_ms);
            cb = easing_float_value(&state->b, now_ms);
            cc = easing_float_value(&state->c, now_ms);
            cd = easing_float_value(&state->d, now_ms);
            ce = easing_int_value(&state->e, now_ms);
            cf = easing_int_value(&state->f, now_ms);
            cg = easing_float_value(&state->g, now_ms);
            ch = easing_int_value(&state->h, now_ms);
        }

        calendar_draw_petal2(state, framebuffer, ca, cb, cc, cd, ce, cf, cg, ch, color);
        ctm_pop(&state->ctm);
    }
}

static void calendar_draw_date(const CalendarState *state, Framebuffer *framebuffer) {
    time_t timestamp = time(NULL);
    struct tm local_tm;
#if defined(_WIN32)
    localtime_s(&local_tm, &timestamp);
#else
    localtime_r(&timestamp, &local_tm);
#endif

    int x = framebuffer->width / 4;
    int y = framebuffer->height / 4;
    char value[16];

    snprintf(value, sizeof(value), "%d", local_tm.tm_mon + 1);
    for (size_t i = 0; value[i] != '\0'; ++i) {
        int digit = value[i] - '0';
        const BitmapAsset *asset = assets_blue_digit(state->assets, digit);
        framebuffer_blit_asset(framebuffer, asset, x, y);
        x += asset->surface->w + 1;
    }

    x += 8;
    framebuffer_draw_line(framebuffer, x - 5, y - state->assets->blue_digits[0].surface->h / 4, x - 5, y + state->assets->blue_digits[0].surface->h + state->assets->blue_digits[0].surface->h / 4, framebuffer_rgb(255, 255, 255));

    snprintf(value, sizeof(value), "%d", local_tm.tm_mday);
    for (size_t i = 0; value[i] != '\0'; ++i) {
        int digit = value[i] - '0';
        const BitmapAsset *asset = assets_red_digit(state->assets, digit);
        framebuffer_blit_asset(framebuffer, asset, x, y);
        x += asset->surface->w + 1;
    }
}

int calendar_init(CalendarState *state, const AssetSet *assets) {
    memset(state, 0, sizeof(*state));
    state->assets = assets;
    state->gdur = 2000;
    state->npetals = 14;
    state->startmorph = UINT64_MAX;

    if (ctm_init(&state->ctm) != 0) {
        return -1;
    }

    calendar_seed_morphs(state);
    return 0;
}

void calendar_destroy(CalendarState *state) {
    ctm_destroy(&state->ctm);
    memset(state, 0, sizeof(*state));
}

void calendar_set_mouse_position(CalendarState *state, int x, int y) {
    state->mx = x;
    state->my = y;
}

void calendar_set_mouse_button(CalendarState *state, bool pressed) {
    state->mbutton = pressed;
}

void calendar_on_mouse_release(CalendarState *state, uint64_t now_ms) {
    state->startmorph = now_ms;
    state->mbutton = false;
    state->morphc += 1;
    if (state->morphc >= state->nmorphs) {
        state->morphc = 0;
    }

    MorphPreset *morph = &state->morphs[state->morphc];
    calendar_mvector(state, morph->a, morph->b, morph->c, morph->d, morph->e, morph->f, morph->g, morph->h, morph->color, now_ms);
}

void calendar_render(CalendarState *state, Framebuffer *framebuffer, uint64_t now_ms) {
    framebuffer_clear(framebuffer, framebuffer_rgb(0, 0, 0));
    framebuffer_blit_asset(framebuffer, &state->assets->shiseido, 8, framebuffer->height - state->assets->shiseido.surface->h - 8);
    framebuffer_blit_asset(framebuffer, &state->assets->maeda2, framebuffer->width - state->assets->maeda2.surface->w - 1, 0);
    calendar_draw_date(state, framebuffer);

    ctm_push(&state->ctm);
    ctm_translate(&state->ctm, (float)(framebuffer->width / 2), (float)(framebuffer->height / 2));
    int cx = framebuffer->width / 2;
    int cy = framebuffer->height / 2;
    long dx = state->mx - cx;
    long dy = state->my - cy;
    long dist = dx * dx + dy * dy;
    float sc = 0.1f + (float)sqrt((double)dist) / (float)framebuffer->width;
    if (sc > 0.6f) {
        sc = 0.6f;
    }
    ctm_scale(&state->ctm, sc, sc);
    calendar_draw_flower(state, framebuffer, now_ms);
    ctm_pop(&state->ctm);

    framebuffer_draw_rect_outline(framebuffer, 0, 0, framebuffer->width, framebuffer->height, framebuffer_rgb(64, 64, 64));
    state->drawtime = SDL_GetTicks64() - now_ms;
}
