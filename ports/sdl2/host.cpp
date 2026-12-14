#include "host.hpp"
#include <iostream>
#include <stdexcept>

#ifdef __EMSCRIPTEN__
#include <emscripten.h>
#include <emscripten/html5.h>
#endif

namespace {
struct Sdl {
    Sdl() {
        SDL_SetMainReady();
        SDL_SetHint(SDL_HINT_EMSCRIPTEN_KEYBOARD_ELEMENT, "#canvas");
        SDL_SetHint(SDL_HINT_TOUCH_MOUSE_EVENTS, "1");
        SDL_SetHint(SDL_HINT_MOUSE_TOUCH_EVENTS, "0");
        if (SDL_Init(SDL_INIT_VIDEO | SDL_INIT_TIMER) != 0) throw std::runtime_error(SDL_GetError());
    }
    ~Sdl() { SDL_Quit(); }
};

std::string resourceDirectory() {
#ifdef __EMSCRIPTEN__
    return "/assets/";
#else
    std::unique_ptr<char, decltype(&SDL_free)> base(SDL_GetBasePath(), SDL_free);
    if (!base) throw std::runtime_error(SDL_GetError());
    return std::string(base.get()) + "assets/";
#endif
}

int javaKeyDown(const SDL_Keysym& key) {
    switch (key.sym) {
        case SDLK_RETURN: return '\n';
        case SDLK_UP: return 1004;
        case SDLK_DOWN: return 1005;
        case SDLK_LEFT: return 1006;
        case SDLK_RIGHT: return 1007;
        default: break;
    }
    const bool shift = (key.mod & KMOD_SHIFT) != 0;
    const bool caps = (key.mod & KMOD_CAPS) != 0;
    if (key.sym >= SDLK_a && key.sym <= SDLK_z && shift != caps) return key.sym - SDLK_a + 'A';
    if (shift && key.sym == SDLK_SEMICOLON) return ':';
    if (shift && key.sym == SDLK_6) return '^';
    return key.sym;
}

class Application {
public:
    explicit Application(bool manual)
        : window_(SDL_CreateWindow(page().title, SDL_WINDOWPOS_CENTERED, SDL_WINDOWPOS_CENTERED,
                    page().width, page().height, manual ? SDL_WINDOW_HIDDEN : 0), SDL_DestroyWindow),
          renderer_(window_ ? SDL_CreateRenderer(window_.get(), -1, SDL_RENDERER_SOFTWARE) : nullptr,
                    SDL_DestroyRenderer), artwork_(makeArtwork()) {
        if (!renderer_) throw std::runtime_error(SDL_GetError());
        if (SDL_RenderSetLogicalSize(renderer_.get(), page().width, page().height) != 0) {
            throw std::runtime_error(SDL_GetError());
        }
        const auto resources = resourceDirectory();
        if (page().needsTypeface) typeface_.reset(new Typeface(resources + "Arimo.ttf"));
        artwork_->init(resources);
    }

    bool tick() {
        if (artwork_->advanceBeforeInput()) draw(currentTimeMillis(), monotonicNow());
        SDL_Event event;
        while (SDL_PollEvent(&event)) {
            switch (event.type) {
                case SDL_QUIT: return false;
                case SDL_MOUSEMOTION:
                    input(event.motion.state ? 506 : 503, event.motion.x, event.motion.y);
                    break;
                case SDL_MOUSEBUTTONDOWN:
                case SDL_MOUSEBUTTONUP:
                    if (event.button.button == SDL_BUTTON_LEFT) {
                        input(event.type == SDL_MOUSEBUTTONDOWN ? 501 : 502, event.button.x, event.button.y);
#ifndef __EMSCRIPTEN__
                        SDL_CaptureMouse(held_ ? SDL_TRUE : SDL_FALSE);
#endif
                    }
                    break;
                case SDL_KEYDOWN:
                    artwork_->handleEvent({401, x_, y_, javaKeyDown(event.key.keysym)}, currentTimeMillis());
                    break;
                case SDL_KEYUP:
                    artwork_->handleEvent({402, x_, y_, event.key.keysym.sym}, currentTimeMillis());
                    if (event.key.keysym.sym == SDLK_s) command(1);
                    if (event.key.keysym.sym == SDLK_n) command(2);
                    break;
                case SDL_TEXTINPUT:
                    artwork_->textInput(event.text.text);
                    break;
                case SDL_WINDOWEVENT:
                    if (event.window.event == SDL_WINDOWEVENT_FOCUS_LOST ||
                        event.window.event == SDL_WINDOWEVENT_MINIMIZED) release();
                    if (event.window.event == SDL_WINDOWEVENT_ENTER) input(504, x_, y_);
                    if (event.window.event == SDL_WINDOWEVENT_LEAVE) input(505, x_, y_);
                    break;
            }
        }
        draw(currentTimeMillis(), monotonicNow());
        return true;
    }

    void input(int id, int x, int y) { inputAt(id, x, y, currentTimeMillis()); }
    void inputAt(int id, int x, int y, std::int64_t time, int key = 0) {
        x_ = x;
        y_ = y;
        if (id == 501) held_ = true;
        if (id == 502) held_ = false;
        artwork_->handleEvent({id, x, y, key}, time);
    }
    void command(int id) { artwork_->command(id); }
    void setDeterministic() { artwork_->setDeterministic(true); }
    void inputAndDraw(std::int64_t time, int event, int x, int y, int key = 0) {
        if (event) {
            if (artwork_->advanceBeforeInput()) draw(time, time);
            inputAt(event, x, y, time, key);
        }
        draw(time, time);
    }
    void release() { if (held_) input(502, x_, y_); }
    void draw(std::int64_t wallTime, double monotonicTime) {
        Graphics graphics(renderer_.get(), typeface_.get());
        if (artwork_->run(graphics, wallTime, monotonicTime)) {
            SDL_RenderPresent(renderer_.get());
            ++frames_;
        }
    }
    int state(int field) const { return field == -1 ? frames_ : artwork_->inspect(field); }
private:
    static double monotonicNow() {
        return double(SDL_GetPerformanceCounter()) * 1000 / double(SDL_GetPerformanceFrequency());
    }
    Sdl sdl_;
    std::unique_ptr<SDL_Window, decltype(&SDL_DestroyWindow)> window_;
    std::unique_ptr<SDL_Renderer, decltype(&SDL_DestroyRenderer)> renderer_;
    std::unique_ptr<Typeface> typeface_;
    std::unique_ptr<Artwork> artwork_;
    bool held_ = false;
    int x_ = 0, y_ = 0, frames_ = 0;
};

#ifdef __EMSCRIPTEN__
std::unique_ptr<Application> app;
bool manual = false;
EM_JS(void, reportError, (const char* message), {
    if (Module.onArtworkError) Module.onArtworkError(UTF8ToString(message));
});
EM_BOOL visibilityChanged(int, const EmscriptenVisibilityChangeEvent* event, void*) {
    if (event->hidden) app->release();
    return EM_FALSE;
}
void tick() {
    try {
        if (app->tick()) return;
    } catch (const std::exception& error) { reportError(error.what()); }
    emscripten_cancel_main_loop();
    app.reset();
}
#endif
}

#ifdef __EMSCRIPTEN__
extern "C" {
EMSCRIPTEN_KEEPALIVE int maeda_command(int command) {
    if (!app) return 1;
    try { app->command(command); }
    catch (const std::exception& error) { reportError(error.what()); return 1; }
    return 0;
}
EMSCRIPTEN_KEEPALIVE int maeda_state(int field) { return app ? app->state(field) : -1; }
EMSCRIPTEN_KEEPALIVE void maeda_test_step(double time, int event, int x, int y, int key) {
    if (!app || !manual) return;
    app->inputAndDraw(std::int64_t(time), event, x, y, key);
}
}
#endif

int main(int argc, char** argv) {
    const bool test = argc == 2 && std::string(argv[1]) == "--test";
    try {
#ifdef __EMSCRIPTEN__
        manual = test;
        app.reset(new Application(false));
        if (manual) app->setDeterministic();
        emscripten_set_visibilitychange_callback(nullptr, false, visibilityChanged);
        if (!manual) emscripten_set_main_loop(tick, 0, false);
#else
        Application app(test);
        if (test) {
            const auto time = currentTimeMillis();
            app.draw(time, 0);
            app.inputAt(501, page().width/2, page().height/2, time);
            app.draw(time + 1500, 1500);
            std::cout << app.state(-1) << ' ' << app.state(0) << '\n';
            return app.state(-1) == 2 ? 0 : 1;
        }
        while (app.tick()) SDL_Delay(5);
#endif
        return 0;
    } catch (const std::exception& error) {
#ifdef __EMSCRIPTEN__
        reportError(error.what());
#endif
        std::cerr << page().title << ": " << error.what() << '\n';
        return 1;
    }
}
