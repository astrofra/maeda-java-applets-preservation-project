import java.util.ArrayList;
import java.util.List;

final class ProbeSupport {
    static long now = 1_000;
    static String context = "startup";
    static final List<String> plays = new ArrayList<>();
    static void play(String resource) { plays.add(now + "," + context + "," + resource); }
    static void check(boolean okay, String message) { if (!okay) throw new AssertionError(message); }
}
