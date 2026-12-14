#pragma once
#include <algorithm>
#include <cstdint>

namespace roulette {
// Simulation time is independent of display/event callback frequency.
// Keep the equivalent Java FixedStepClock in sync via the cross-port fixtures.
class FixedStepClock {
public:
    explicit FixedStepClock(std::int64_t origin) : next_(origin) {}
    void suspend(bool value) {
        if (suspended_ && !value) resume_ = true;
        suspended_ = value;
    }
    bool suspended() const { return suspended_; }
    int waitMilliseconds(std::int64_t now) const {
        return suspended_ ? 50 : int(std::max<std::int64_t>(0, std::min<std::int64_t>(50, next_ - now)));
    }
    template<class Step, class Release>
    int advance(std::int64_t now, Step step, Release release) {
        if (suspended_) return 0;
        if (resume_ || now - next_ > 250) {
            release(); next_ = now; resume_ = false;
        }
        int count = 0;
        while (next_ <= now) {
            const std::int64_t scheduled = next_;
            next_ += 10;
            step(scheduled);
            ++count;
        }
        return count;
    }
private:
    std::int64_t next_;
    bool suspended_ = false, resume_ = false;
};
}
