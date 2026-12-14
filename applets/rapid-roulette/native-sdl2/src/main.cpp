#define SDL_MAIN_HANDLED
#include <SDL.h>
#include "game.hpp"
#include "game_loop.hpp"
#include <algorithm>
#include <chrono>
#include <ctime>
#include <iostream>
#include <memory>
#include <random>
#include <stdexcept>
#include <string>

namespace {
struct Sdl {
    Sdl() { SDL_SetMainReady(); if (SDL_Init(SDL_INIT_VIDEO | SDL_INIT_TIMER) != 0) throw std::runtime_error(SDL_GetError()); }
    ~Sdl() { SDL_Quit(); }
};
typedef std::unique_ptr<SDL_Window, decltype(&SDL_DestroyWindow)> Window;
typedef std::unique_ptr<SDL_Renderer, decltype(&SDL_DestroyRenderer)> Renderer;
typedef std::unique_ptr<SDL_Texture, decltype(&SDL_DestroyTexture)> Texture;
void require(bool value, const std::string& message) { if (!value) throw std::runtime_error(message); }
int civilSeconds() {
    std::time_t timestamp = std::time(NULL);
    std::tm local = {};
#ifdef _WIN32
    localtime_s(&local, &timestamp);
#else
    localtime_r(&timestamp, &local);
#endif
    return local.tm_hour * 3600 + local.tm_min * 60 + local.tm_sec;
}
void pushMouse(Uint32 type, int x, int y, bool held = false) {
    SDL_Event event = {};
    event.type = type;
    if (type == SDL_MOUSEMOTION) {
        event.motion.x = x; event.motion.y = y; event.motion.state = held ? SDL_BUTTON_LMASK : 0;
    } else {
        event.button.x = x; event.button.y = y; event.button.button = SDL_BUTTON_LEFT;
    }
    if (SDL_PushEvent(&event) < 0) throw std::runtime_error(SDL_GetError());
}
}

int main(int argc, char** argv) {
    try {
        int frameLimit = 0;
        bool smoke = false;
        std::string capture, assetsDirectory;
        std::uint64_t seed = std::random_device()();
        for (int i = 1; i < argc; ++i) {
            std::string option = argv[i];
            if (option == "--help") {
                std::cout << "Rapid Roulette - John Maeda, C++11 / SDL2\n"
                    << "START, move left/right, click a light opening. New game or R restarts.\n"
                    << "Original shortcuts: J/L turn, I advances. Escape quits.\n"
                    << "Options: --seed N --frames N --screenshot FILE.ppm --assets DIRECTORY --smoke-test\n";
                return 0;
            }
            if (option == "--smoke-test") { smoke = true; continue; }
            if (i + 1 == argc) throw std::runtime_error("Missing value for " + option);
            std::string value = argv[++i];
            std::size_t used = 0;
            if (option == "--frames") {
                frameLimit = std::stoi(value, &used);
                require(used == value.size() && frameLimit > 0, "--frames must be a positive integer");
            } else if (option == "--seed") {
                seed = std::stoull(value, &used);
                require(used == value.size(), "Invalid seed");
            } else if (option == "--screenshot") capture = value;
            else if (option == "--assets") assetsDirectory = value;
            else throw std::runtime_error("Unknown option: " + option);
        }
        Sdl sdl;
        if (assetsDirectory.empty()) {
            std::unique_ptr<char, decltype(&SDL_free)> base(SDL_GetBasePath(), SDL_free);
            require(bool(base), "Cannot locate executable resources");
            assetsDirectory = std::string(base.get()) + "assets";
        }
        roulette::Assets assets(assetsDirectory);
        const auto origin = std::chrono::steady_clock::now();
        const std::int64_t epoch = std::chrono::duration_cast<std::chrono::milliseconds>(
            std::chrono::system_clock::now().time_since_epoch()).count();
        const auto now = [&]() -> std::int64_t {
            return epoch + std::chrono::duration_cast<std::chrono::milliseconds>(std::chrono::steady_clock::now() - origin).count();
        };
        roulette::Game game(assets, seed, now());
        roulette::GameLoop loop(game);
        Window window(SDL_CreateWindow("Rapid Roulette - John Maeda (C++)", SDL_WINDOWPOS_CENTERED,
            SDL_WINDOWPOS_CENTERED, 500, 286, SDL_WINDOW_ALLOW_HIGHDPI), SDL_DestroyWindow);
        require(bool(window), SDL_GetError());
        Renderer renderer(SDL_CreateRenderer(window.get(), -1, SDL_RENDERER_ACCELERATED), SDL_DestroyRenderer);
        if (!renderer) renderer.reset(SDL_CreateRenderer(window.get(), -1, SDL_RENDERER_SOFTWARE));
        require(bool(renderer), SDL_GetError());
        SDL_SetHint(SDL_HINT_RENDER_SCALE_QUALITY, "0");
        require(SDL_RenderSetLogicalSize(renderer.get(), 500, 286) == 0, SDL_GetError());
        Texture texture(SDL_CreateTexture(renderer.get(), SDL_PIXELFORMAT_ARGB8888,
            SDL_TEXTUREACCESS_STREAMING, 500, 250), SDL_DestroyTexture);
        Texture controls(SDL_CreateTexture(renderer.get(), SDL_PIXELFORMAT_ARGB8888,
            SDL_TEXTUREACCESS_STREAMING, 500, 36), SDL_DestroyTexture);
        require(bool(texture) && bool(controls), SDL_GetError());
        roulette::Graphics footer;
        footer.setColor(roulette::colors::lightGray); footer.fillRect(0, 0, 500, 36);
        footer.setColor(roulette::colors::darkGray); footer.drawRoundRect(8, 6, 90, 23, 8, 8);
        game.text(footer, "NEW GAME", 29, 14, 1);
        require(SDL_UpdateTexture(controls.get(), NULL, footer.pixels.data(), 500 * sizeof(std::uint32_t)) == 0, SDL_GetError());

        bool running = true, minimized = false, restartPressed = false, dirty = true;
        int frames = 0, smokeStage = 0, smokeAngle = 0;
        std::int64_t stageTime = now();
        loop.advance(now(), civilSeconds());
        const auto restart = [&]() {
            loop.restart(now(), civilSeconds()); dirty = true;
        };
        const auto dispatch = [&](const SDL_Event& event) {
            switch (event.type) {
            case SDL_QUIT: running = false; break;
            case SDL_WINDOWEVENT:
                if (event.window.event == SDL_WINDOWEVENT_CLOSE) running = false;
                if (event.window.event == SDL_WINDOWEVENT_FOCUS_LOST) { game.releaseInput(); restartPressed = false; }
                if (event.window.event == SDL_WINDOWEVENT_MINIMIZED) { minimized = true; loop.suspend(true); }
                if (event.window.event == SDL_WINDOWEVENT_RESTORED) { minimized = false; loop.suspend(false); }
                if (event.window.event == SDL_WINDOWEVENT_EXPOSED) dirty = true;
                if (event.window.event == SDL_WINDOWEVENT_LEAVE && game.my < 100) game.my = -100;
                break;
            case SDL_MOUSEMOTION:
                if (event.motion.y < 250) {
                    loop.move(now(), civilSeconds(), event.motion.x, event.motion.y, event.motion.state != 0);
                    dirty = true;
                }
                break;
            case SDL_MOUSEBUTTONDOWN:
            case SDL_MOUSEBUTTONUP: {
                const bool down = event.type == SDL_MOUSEBUTTONDOWN;
                int x = event.button.x, y = event.button.y;
                bool inRestart = x >= 8 && x < 98 && y >= 256 && y < 280;
                if (down && y >= 250) restartPressed = inRestart;
                else if (!down && restartPressed) {
                    if (inRestart) restart();
                    restartPressed = false;
                } else if (y < 250 || (!down && game.mbutton)) {
                    loop.button(now(), civilSeconds(), x, y, down); dirty = true;
                }
                break;
            }
            case SDL_KEYDOWN:
                if (event.key.keysym.sym == SDLK_ESCAPE) running = false;
                else if (event.key.keysym.sym == SDLK_r) restart();
                else { loop.key(now(), civilSeconds(), event.key.keysym.sym); dirty = true; }
                break;
            }
        };
        while (running) {
            SDL_Event event;
            int timeout = loop.waitMilliseconds(now());
            if (SDL_WaitEventTimeout(&event, timeout)) {
                dispatch(event);
                while (SDL_PollEvent(&event)) dispatch(event);
            }
            if (loop.advance(now(), civilSeconds()) > 0) dirty = true;
            frames = loop.ticks;
            if (frameLimit > 0 && frames >= frameLimit) running = false;
            if (dirty && !minimized) {
                require(SDL_UpdateTexture(texture.get(), NULL, game.offg.pixels.data(), 500 * sizeof(std::uint32_t)) == 0, SDL_GetError());
                SDL_Rect field = {0, 0, 500, 250}, bar = {0, 250, 500, 36};
                SDL_RenderClear(renderer.get());
                SDL_RenderCopy(renderer.get(), texture.get(), NULL, &field);
                SDL_RenderCopy(renderer.get(), controls.get(), NULL, &bar);
                SDL_RenderPresent(renderer.get()); dirty = false;
            }
            if (smoke) {
                require(now() - epoch < 12000, "SDL smoke test timed out");
                const std::int64_t elapsed = now() - stageTime;
                if (smokeStage == 0 && frames >= 3) {
                    pushMouse(SDL_MOUSEBUTTONDOWN, 250, 114); pushMouse(SDL_MOUSEBUTTONUP, 250, 114);
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 1 && elapsed > 100) {
                    require(game.state == 1 && !game.gameenabledp, "SDL START/countdown failed");
                    ++smokeStage;
                } else if (smokeStage == 2 && elapsed > 1800) {
                    require(game.gameenabledp, "Live countdown did not complete");
                    pushMouse(SDL_MOUSEMOTION, 450, 125); smokeAngle = game.shgat[game.klev];
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 3 && elapsed > 100) {
                    require(game.shgat[game.klev] != smokeAngle, "SDL motion did not rotate maze");
                    if (!capture.empty()) game.offg.savePpm(capture);
                    pushMouse(SDL_MOUSEBUTTONDOWN, 250, 125); pushMouse(SDL_MOUSEMOTION, 300, 140, true);
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 4 && elapsed > 40) {
                    require(game.mbutton && game.dragp && game.mx == 300, "SDL drag failed");
                    pushMouse(SDL_MOUSEBUTTONUP, 300, 140);
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 5 && elapsed > 40) {
                    require(!game.mbutton && !game.dragp, "SDL release failed");
                    pushMouse(SDL_MOUSEBUTTONDOWN, 250, 125);
                    SDL_Event focus = {}; focus.type = SDL_WINDOWEVENT; focus.window.event = SDL_WINDOWEVENT_FOCUS_LOST;
                    SDL_PushEvent(&focus);
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 6 && elapsed > 40) {
                    require(!game.mbutton, "Focus loss retained held input");
                    SDL_MinimizeWindow(window.get()); ++smokeStage; stageTime = now();
                } else if (smokeStage == 7 && elapsed > 700) {
                    require(minimized, "Native minimize event missing");
                    smokeAngle = frames; SDL_RestoreWindow(window.get());
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 8 && elapsed > 700) {
                    require(!minimized && frames > smokeAngle, "Restore did not resume simulation");
                    pushMouse(SDL_MOUSEBUTTONDOWN, 30, 267); pushMouse(SDL_MOUSEBUTTONUP, 30, 267);
                    ++smokeStage; stageTime = now();
                } else if (smokeStage == 9 && elapsed > 40) {
                    require(game.state == 0 && game.nlives == 3, "New game button failed");
                    SDL_Event close = {}; close.type = SDL_WINDOWEVENT; close.window.event = SDL_WINDOWEVENT_CLOSE;
                    SDL_PushEvent(&close); ++smokeStage;
                }
            }
        }
        if (smoke) {
            require(smokeStage == 10, "SDL smoke closed before all checks completed");
            std::cout << "PASS: SDL visible window, countdown, motion, click/drag/release, focus handler, minimize/restore, New game, close\n";
        } else if (!capture.empty()) game.offg.savePpm(capture);
        return 0;
    } catch (const std::exception& error) {
        std::cerr << "Rapid Roulette: " << error.what() << '\n';
        return 1;
    }
}
