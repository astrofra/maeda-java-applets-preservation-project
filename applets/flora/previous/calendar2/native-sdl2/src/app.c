#include "app.h"

#include <stdbool.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>

#include <SDL.h>

#include "assets.h"
#include "calendar.h"
#include "raster.h"

#define APP_WIDTH 400
#define APP_HEIGHT 400

typedef struct AppState {
    SDL_Window *window;
    SDL_Renderer *renderer;
    SDL_Texture *texture;
    Framebuffer framebuffer;
    AssetSet assets;
    CalendarState calendar;
    uint32_t max_frames;
    bool running;
} AppState;

static uint32_t app_read_max_frames(void) {
    const char *value = getenv("MAEDA_MAX_FRAMES");
    if (value == NULL || *value == '\0') {
        return 0;
    }
    return (uint32_t)strtoul(value, NULL, 10);
}

static int app_init(AppState *app) {
    SDL_SetHint(SDL_HINT_RENDER_SCALE_QUALITY, "nearest");

    if (SDL_Init(SDL_INIT_VIDEO | SDL_INIT_TIMER) != 0) {
        fprintf(stderr, "SDL_Init failed: %s\n", SDL_GetError());
        return -1;
    }

    app->window = SDL_CreateWindow(
        "Maeda Calendar 2",
        SDL_WINDOWPOS_CENTERED,
        SDL_WINDOWPOS_CENTERED,
        APP_WIDTH,
        APP_HEIGHT,
        SDL_WINDOW_SHOWN
    );
    if (app->window == NULL) {
        fprintf(stderr, "SDL_CreateWindow failed: %s\n", SDL_GetError());
        return -1;
    }

    app->renderer = SDL_CreateRenderer(app->window, -1, SDL_RENDERER_ACCELERATED | SDL_RENDERER_PRESENTVSYNC);
    if (app->renderer == NULL) {
        app->renderer = SDL_CreateRenderer(app->window, -1, SDL_RENDERER_SOFTWARE);
    }
    if (app->renderer == NULL) {
        fprintf(stderr, "SDL_CreateRenderer failed: %s\n", SDL_GetError());
        return -1;
    }

    app->texture = SDL_CreateTexture(app->renderer, SDL_PIXELFORMAT_ARGB8888, SDL_TEXTUREACCESS_STREAMING, APP_WIDTH, APP_HEIGHT);
    if (app->texture == NULL) {
        fprintf(stderr, "SDL_CreateTexture failed: %s\n", SDL_GetError());
        return -1;
    }

    if (framebuffer_init(&app->framebuffer, APP_WIDTH, APP_HEIGHT) != 0) {
        fprintf(stderr, "Framebuffer allocation failed\n");
        return -1;
    }

    if (assets_load(&app->assets) != 0) {
        return -1;
    }

    if (calendar_init(&app->calendar, &app->assets) != 0) {
        fprintf(stderr, "Calendar initialization failed\n");
        return -1;
    }

    app->max_frames = app_read_max_frames();
    app->running = true;
    return 0;
}

static void app_shutdown(AppState *app) {
    calendar_destroy(&app->calendar);
    assets_destroy(&app->assets);
    framebuffer_destroy(&app->framebuffer);

    if (app->texture != NULL) {
        SDL_DestroyTexture(app->texture);
    }
    if (app->renderer != NULL) {
        SDL_DestroyRenderer(app->renderer);
    }
    if (app->window != NULL) {
        SDL_DestroyWindow(app->window);
    }

    SDL_Quit();
}

static void app_process_events(AppState *app) {
    SDL_Event event;
    while (SDL_PollEvent(&event)) {
        switch (event.type) {
            case SDL_QUIT:
                app->running = false;
                break;
            case SDL_MOUSEMOTION:
                calendar_set_mouse_position(&app->calendar, event.motion.x, event.motion.y);
                break;
            case SDL_MOUSEBUTTONDOWN:
                calendar_set_mouse_position(&app->calendar, event.button.x, event.button.y);
                calendar_set_mouse_button(&app->calendar, true);
                break;
            case SDL_MOUSEBUTTONUP:
                calendar_set_mouse_position(&app->calendar, event.button.x, event.button.y);
                calendar_on_mouse_release(&app->calendar, SDL_GetTicks64());
                break;
            default:
                break;
        }
    }
}

int app_run(void) {
    AppState app = {0};
    if (app_init(&app) != 0) {
        app_shutdown(&app);
        return 1;
    }

    uint32_t frame_count = 0;
    while (app.running) {
        uint64_t frame_start = SDL_GetTicks64();
        app_process_events(&app);
        calendar_render(&app.calendar, &app.framebuffer, frame_start);

        SDL_UpdateTexture(app.texture, NULL, app.framebuffer.pixels, app.framebuffer.width * (int)sizeof(uint32_t));
        SDL_RenderClear(app.renderer);
        SDL_RenderCopy(app.renderer, app.texture, NULL, NULL);
        SDL_RenderPresent(app.renderer);

        frame_count += 1;
        if (app.max_frames > 0 && frame_count >= app.max_frames) {
            app.running = false;
        }
    }

    app_shutdown(&app);
    return 0;
}
