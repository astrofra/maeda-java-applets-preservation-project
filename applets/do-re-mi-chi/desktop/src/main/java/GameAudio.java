/** Small audio boundary: originals use one retriggerable voice per AU file. */
interface GameAudio extends AutoCloseable {
    interface Sound { void play(); }
    Sound sound(String resource);
    void stopAll();
    @Override void close();
}
