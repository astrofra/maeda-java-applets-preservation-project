// Browser adapter only: the game, rasterizer and resource decoder are shared with C++.
#include "game.hpp"
#include "game_loop.hpp"
#include <SDL.h>
#include <emscripten.h>
#include <emscripten/html5.h>
#include <algorithm>
#include <cmath>
#include <fstream>
#include <memory>
#include <stdexcept>
#include <string>

namespace {
void check(bool ok, const char* operation) {
    if (!ok) throw std::runtime_error(std::string(operation) + ": " + SDL_GetError());
}
EM_JS(void, reportError, (const char* message), {
    if (Module.onRouletteError) Module.onRouletteError(UTF8ToString(message));
});
EM_JS(int, civilSeconds, (), {
    const d = new Date(); return d.getHours() * 3600 + d.getMinutes() * 60 + d.getSeconds();
});

struct Application {
    std::unique_ptr<SDL_Window, decltype(&SDL_DestroyWindow)> window{nullptr, SDL_DestroyWindow};
    std::unique_ptr<SDL_Renderer, decltype(&SDL_DestroyRenderer)> renderer{nullptr, SDL_DestroyRenderer};
    std::unique_ptr<SDL_Texture, decltype(&SDL_DestroyTexture)> texture{nullptr, SDL_DestroyTexture};
    roulette::Assets assets{"/assets"};
    std::unique_ptr<roulette::Game> game;
    std::unique_ptr<roulette::GameLoop> loop;
    const double epoch = std::floor(emscripten_date_now()), origin = emscripten_get_now();
    bool manual = false;
    int frames = 0, presses = 0, releases = 0;
    std::string stateText;

    explicit Application(bool testMode) : manual(testMode) {
        SDL_SetMainReady();
        SDL_SetHint(SDL_HINT_EMSCRIPTEN_KEYBOARD_ELEMENT, "#canvas");
        SDL_SetHint(SDL_HINT_TOUCH_MOUSE_EVENTS, "1");
        check(SDL_Init(SDL_INIT_VIDEO | SDL_INIT_TIMER) == 0, "SDL_Init");
        window.reset(SDL_CreateWindow("rapid roulette", 0, 0, 500, 250, 0));
        check(bool(window), "SDL_CreateWindow");
        renderer.reset(SDL_CreateRenderer(window.get(), -1, SDL_RENDERER_SOFTWARE));
        check(bool(renderer), "SDL_CreateRenderer");
        check(SDL_RenderSetLogicalSize(renderer.get(), 500, 250) == 0, "SDL_RenderSetLogicalSize");
        texture.reset(SDL_CreateTexture(renderer.get(), SDL_PIXELFORMAT_ARGB8888,
            SDL_TEXTUREACCESS_STREAMING, 500, 250));
        check(bool(texture), "SDL_CreateTexture");
        check(SDL_SetTextureBlendMode(texture.get(), SDL_BLENDMODE_NONE) == 0, "SDL_SetTextureBlendMode");
        reset(testMode ? 1998 : std::uint64_t(epoch), testMode ? 10000 : now());
        if (!manual) { loop->advance(now(), civilSeconds()); present(); }
    }
    std::int64_t now() const { return std::int64_t(epoch + emscripten_get_now() - origin); }
    void reset(std::uint64_t seed, std::int64_t time) {
        loop.reset();
        game.reset(new roulette::Game(assets, seed, time));
        loop.reset(new roulette::GameLoop(*game));
        frames = presses = releases = 0;
        SDL_FlushEvents(SDL_FIRSTEVENT, SDL_LASTEVENT);
    }
    void present() {
        check(SDL_UpdateTexture(texture.get(), nullptr, game->offg.pixels.data(), 500 * sizeof(std::uint32_t)) == 0,
              "SDL_UpdateTexture");
        check(SDL_RenderClear(renderer.get()) == 0, "SDL_RenderClear");
        check(SDL_RenderCopy(renderer.get(), texture.get(), nullptr, nullptr) == 0, "SDL_RenderCopy");
        SDL_RenderPresent(renderer.get()); ++frames;
    }
    void events(std::int64_t time, int seconds) {
        SDL_Event event;
        while (SDL_PollEvent(&event)) {
            switch (event.type) {
            case SDL_MOUSEMOTION:
                loop->move(time, seconds, event.motion.x, event.motion.y, event.motion.state != 0); break;
            case SDL_MOUSEBUTTONDOWN:
            case SDL_MOUSEBUTTONUP:
                if (loop->suspended()) break;
                if (event.type == SDL_MOUSEBUTTONDOWN) ++presses; else ++releases;
                // Observe both edges even when they arrive within one display frame.
                loop->button(time, seconds, event.button.x, event.button.y,
                             event.type == SDL_MOUSEBUTTONDOWN); break;
            case SDL_KEYDOWN:
                if (event.key.keysym.sym == SDLK_r) loop->restart(time, seconds);
                else loop->key(time, seconds, event.key.keysym.sym);
                break;
            case SDL_WINDOWEVENT:
                if (event.window.event == SDL_WINDOWEVENT_FOCUS_LOST) game->releaseInput();
                if (event.window.event == SDL_WINDOWEVENT_LEAVE && game->my < 100) game->my = -100;
                break;
            default: break;
            }
        }
    }
    void advance(std::int64_t time, int seconds) {
        events(time, seconds);
        loop->advance(time, seconds);
        if (!loop->suspended()) present();
    }
};
std::unique_ptr<Application> app;
void tick() {
    try { app->advance(app->now(), civilSeconds()); }
    catch (const std::exception& error) { emscripten_cancel_main_loop(); reportError(error.what()); }
}
}

extern "C" {
EMSCRIPTEN_KEEPALIVE void roulette_restart() {
    if (!app) return;
    app->loop->restart(app->manual ? app->game->curt : app->now(), civilSeconds());
    app->present();
}
EMSCRIPTEN_KEEPALIVE void roulette_release(int hidden) {
    if (!app) return;
    app->loop->suspend(hidden != 0);
    SDL_FlushEvents(SDL_MOUSEMOTION, SDL_MOUSEBUTTONUP);
}
// Read-only diagnostics and deterministic validation use the actual shipped WASM.
// Mutating test entry points are disabled unless the module starts with --test.
EMSCRIPTEN_KEEPALIVE const char* roulette_trace() {
    if (!app) return "";
    app->stateText = app->game->trace(); return app->stateText.c_str();
}
EMSCRIPTEN_KEEPALIVE const char* roulette_clock() { return app ? app->game->timestr.c_str() : ""; }
EMSCRIPTEN_KEEPALIVE double roulette_value(int field) {
    if (!app) return -1;
    switch (field) {
    case 0: return app->frames;
    case 1: return app->loop->ticks;
    case 2: return app->game->mx;
    case 3: return app->game->my;
    case 4: return app->game->mbutton;
    case 5: return app->presses;
    case 6: return app->releases;
    case 7: return civilSeconds();
    case 8: return app->game->curt;
    case 9: return app->game->dragp;
    default: return -1;
    }
}
EMSCRIPTEN_KEEPALIVE void roulette_test_reset() {
    if (app && app->manual) app->reset(1998, 10000);
}
EMSCRIPTEN_KEEPALIVE void roulette_test_event(double time, int operation, int x, int y) {
    if (!app || !app->manual) return;
    const std::int64_t t = std::int64_t(time);
    switch (operation) {
    case 0: app->loop->advance(t, 36930); break;
    case 1: app->loop->move(t, 36930, x, y, false); break;
    case 2: app->loop->button(t, 36930, x, y, true); break;
    case 3: app->loop->button(t, 36930, x, y, false); break;
    case 4: app->loop->key(t, 36930, x); break;
    case 5: app->loop->restart(t, 36930); break;
    case 6: app->loop->suspend(true); break;
    case 7: app->loop->suspend(false); break;
    case 8: app->game->releaseInput(); break;
    case 9: app->loop->move(t, 36930, x, y, true); break;
    }
    app->present();
}
EMSCRIPTEN_KEEPALIVE void roulette_test_step(double time, int seconds, int operation, int x, int y) {
    if (!app || !app->manual) return;
    roulette::Game& g = *app->game;
    if (operation == 1 || operation == 2) {
        g.mx = x; g.my = y; g.mbutton = operation == 1; g.dragp = false;
    } else if (operation == 3) { g.keyPressed(x); return; }
    else if (operation == 4) { g.releaseInput(); g.dorestart(); }
    else if (operation == 5) { app->events(std::int64_t(time), seconds); app->present(); return; }
    else if (operation == 6) { app->advance(std::int64_t(time), seconds); return; }
    g.step(std::int64_t(time), seconds); app->present();
}
EMSCRIPTEN_KEEPALIVE void roulette_test_field(int frame) {
    if (!app || !app->manual) return;
    roulette::Game& g = *app->game;
    if (frame == 0) {
        g.ran.setSeed(1998); g.dolevelinits(true); g.gameenabledp = true; g.gamestartt = 10000;
    }
    g.curt = 10000 + frame * 10; g.playsecs = frame / 100;
    g.mx = frame % 501; g.my = 125; g.mbutton = frame % 20 < 3;
    if (frame == 200 || frame == 300 || frame == 500) g.klevup();
    if (frame == 400) { g.levelc = 11; g.dolevelinits(true); }
    g.drawgamefield(g.offg);
    // Pixel sampling goes through the same SDL texture and Canvas 2D as play.
    if (frame % 100 == 0) app->present();
}
EMSCRIPTEN_KEEPALIVE void roulette_test_assets() {
    if (!app || !app->manual) return;
    const roulette::Image* images[] = {&app->assets.shiseido, &app->assets.maeda, &app->assets.font};
    const char* names[] = {"/shiseido.rgba", "/john-maeda.rgba", "/font.rgba"};
    for (int n = 0; n < 3; ++n) {
        std::ofstream out(names[n], std::ios::binary);
        for (std::uint32_t p : images[n]->pixels) {
            const char bytes[] = {char(p >> 16), char(p >> 8), char(p), char(p >> 24)};
            out.write(bytes, 4);
        }
    }
}
}

int main(int argc, char** argv) {
    try {
        app.reset(new Application(argc == 2 && std::string(argv[1]) == "--test"));
        if (!app->manual) emscripten_set_main_loop(tick, 0, false);
        return 0;
    } catch (const std::exception& error) {
        // All numeric commands come from this single external resource.
        const std::string message = std::string(error.what()) +
            " (resources: shiseido.png, john-maeda.png, font.png, curved-numerals.txt)";
        reportError(message.c_str()); return 1;
    }
}
