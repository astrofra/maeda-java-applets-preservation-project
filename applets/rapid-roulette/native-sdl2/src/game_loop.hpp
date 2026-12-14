#pragma once
#include "game.hpp"
#include "fixed_step_clock.hpp"

namespace roulette {
// Shared by both SDL hosts: settle older ticks before applying new input.
class GameLoop {
public:
    explicit GameLoop(Game& game) : game_(game), clock_(game.curt) {}
    int ticks = 0;
    int advance(std::int64_t now, int seconds) {
        const int count = clock_.advance(now,
            [&](std::int64_t t) { game_.step(t, seconds); }, [&]() { game_.releaseInput(); });
        ticks += count;
        return count;
    }
    void move(std::int64_t now, int seconds, int x, int y, bool held) {
        advance(now, seconds);
        if (suspended()) return;
        game_.mx = x; game_.my = y; game_.mbutton = held; game_.dragp = held;
    }
    void button(std::int64_t now, int seconds, int x, int y, bool down) {
        advance(now, seconds);
        if (suspended()) return;
        game_.mx = x; game_.my = y; game_.mbutton = down; game_.dragp = false;
        game_.step(now, seconds); // Preserve the original extra step on each edge.
    }
    void key(std::int64_t now, int seconds, int key) {
        advance(now, seconds);
        if (!suspended()) game_.keyPressed(key);
    }
    void restart(std::int64_t now, int seconds) {
        advance(now, seconds);
        if (suspended()) return;
        game_.releaseInput(); game_.dorestart(); game_.step(now, seconds);
    }
    void suspend(bool value) { game_.releaseInput(); clock_.suspend(value); }
    bool suspended() const { return clock_.suspended(); }
    int waitMilliseconds(std::int64_t now) const { return clock_.waitMilliseconds(now); }
private:
    Game& game_;
    FixedStepClock clock_;
};
}
