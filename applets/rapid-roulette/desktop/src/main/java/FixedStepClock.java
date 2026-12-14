import java.util.function.LongConsumer;

/** Same policy as native-sdl2/src/fixed_step_clock.hpp, checked across ports. */
final class FixedStepClock {
    private long next;
    private boolean suspended;
    private boolean resume;

    FixedStepClock(long origin) { next = origin; }
    void suspend(boolean value) {
        if (suspended && !value) resume = true;
        suspended = value;
    }
    boolean suspended() { return suspended; }
    int advance(long now, LongConsumer step, Runnable release) {
        if (suspended) return 0;
        if (resume || now - next > 250) {
            release.run(); next = now; resume = false;
        }
        int count = 0;
        while (next <= now) {
            long scheduled = next;
            next += 10;
            step.accept(scheduled);
            ++count;
        }
        return count;
    }
}
