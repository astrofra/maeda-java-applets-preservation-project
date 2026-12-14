final class ProbePanel extends game1panel {
    ProbePanel() {
        super(new GameAudio() {
            public Sound sound(String name) { return () -> ProbeSupport.play(name); }
            public void stopAll() {}
            public void close() {}
        }, new GameClock() {
            public long millis() { return ProbeSupport.now; }
            public long wallMillis() { return 946730096000L + ProbeSupport.now; }
        }, false, 0);
        ran.setSeed(1998L);
        initialize();
    }
}
