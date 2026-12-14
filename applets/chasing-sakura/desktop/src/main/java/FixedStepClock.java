import java.util.function.LongConsumer;

/** Monotonic 10 ms simulation, independent of timer callback and paint frequency. */
final class FixedStepClock {
    static final long STEP_NS = 10_000_000L;
    static final long MAX_CATCHUP_NS = 250_000_000L;
    private long previousNanos;
    private long remainder;
    private long simulationMillis;
    private boolean suspended;
    long ticks;
    long discardedNanos;

    FixedStepClock(long nowNanos, long startMillis) {
        previousNanos = nowNanos;
        simulationMillis = startMillis;
    }

    void advance(long nowNanos, LongConsumer tick) {
        long elapsed = Math.max(0, nowNanos - previousNanos);
        previousNanos = nowNanos;
        if (suspended) return;
        if (elapsed > MAX_CATCHUP_NS) {
            discardedNanos += elapsed - MAX_CATCHUP_NS;
            elapsed = MAX_CATCHUP_NS;
        }
        remainder += elapsed;
        while (remainder >= STEP_NS) {
            remainder -= STEP_NS;
            simulationMillis += 10;
            ticks++;
            tick.accept(simulationMillis);
        }
    }

    void suspend(long nowNanos, LongConsumer tick) {
        advance(nowNanos, tick);
        suspended = true;
        remainder = 0;
    }

    void resume(long nowNanos) {
        previousNanos = nowNanos;
        suspended = false;
    }

    long millis() { return simulationMillis; }
    boolean suspended() { return suspended; }
}
