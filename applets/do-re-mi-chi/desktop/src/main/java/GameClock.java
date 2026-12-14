/** Civil time for the visible clock, monotonic elapsed time for the game. */
interface GameClock {
    long millis();
    long wallMillis();

    static GameClock system() {
        long epoch = System.currentTimeMillis();
        long start = System.nanoTime();
        return new GameClock() {
            public long millis() { return epoch + (System.nanoTime() - start) / 1_000_000L; }
            public long wallMillis() { return System.currentTimeMillis(); }
        };
    }
}
