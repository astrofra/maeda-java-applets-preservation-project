import java.util.function.LongConsumer;

/** The original loop requested a 5 ms sleep; repaint callbacks only present its result. */
final class FixedStepClock {
    static final int STEP_MS = 5;
    static final int MAX_GAP_MS = 250;
    boolean running;
    long ticks;
    long rebases;
    private long next;
    private long last;

    void resume(long now) {
        if (!running) { running = true; next = last = now; }
    }
    void suspend() { running = false; }
    int advance(long now, LongConsumer step, Runnable clear) {
        if (!running || now < last) return 0;
        if (now - last > MAX_GAP_MS) { next = now; rebases++; clear.run(); }
        last = now;
        int count = 0;
        while (next <= now) { step.accept(next); next += STEP_MS; ticks++; count++; }
        return count;
    }
}
