#ifndef MAEDA_CALENDAR_H
#define MAEDA_CALENDAR_H

#include <stdbool.h>
#include <stdint.h>
#include <SDL.h>

#include "assets.h"
#include "ctm.h"
#include "easing.h"
#include "raster.h"

#define CALENDAR_MAX_MORPHS 14

typedef struct MorphPreset {
    float a;
    float b;
    float c;
    float d;
    float g;
    int e;
    int f;
    int h;
    SDL_Color color;
} MorphPreset;

typedef struct CalendarState {
    const AssetSet *assets;
    Ctm ctm;
    MorphPreset morphs[CALENDAR_MAX_MORPHS];
    int nmorphs;
    int morphc;
    int npetals;
    int gdur;
    int mx;
    int my;
    bool mbutton;
    uint64_t drawtime;
    uint64_t startmorph;
    FloatEasing a;
    FloatEasing b;
    FloatEasing c;
    FloatEasing d;
    FloatEasing g;
    IntEasing e;
    IntEasing f;
    IntEasing h;
    IntEasing colr;
    IntEasing colg;
    IntEasing colb;
    bool easing_ready;
} CalendarState;

int calendar_init(CalendarState *state, const AssetSet *assets);
void calendar_destroy(CalendarState *state);
void calendar_set_mouse_position(CalendarState *state, int x, int y);
void calendar_set_mouse_button(CalendarState *state, bool pressed);
void calendar_on_mouse_release(CalendarState *state, uint64_t now_ms);
void calendar_render(CalendarState *state, Framebuffer *framebuffer, uint64_t now_ms);

#endif
