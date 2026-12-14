import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.sound.sampled.*;

/** AU originals remain unchanged. Java Sound decodes mu-law to PCM in memory. */
final class JavaSoundAudio implements GameAudio {
    record Sample(AudioFormat format, byte[] pcm) {}
    private final Map<String, Sample> samples = new LinkedHashMap<>();
    private final Map<String, Clip> clips = new LinkedHashMap<>(); // owned by the audio worker
    private final List<String> missing = new ArrayList<>();
    private final List<String> reconstructed = new ArrayList<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "maeda-audio");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean closed;
    private boolean prepared;

    JavaSoundAudio() throws IOException, UnsupportedAudioFileException {
        this(true);
    }
    JavaSoundAudio(boolean useReconstructed) throws IOException, UnsupportedAudioFileException {
        for (String name : resourceNames()) {
            URL url = JavaSoundAudio.class.getResource("/" + name);
            if (url == null && useReconstructed) {
                url = JavaSoundAudio.class.getResource("/reconstructed/" + name.replace(".au", ".wav"));
                if (url != null) reconstructed.add(name);
            }
            if (url == null) { missing.add(name); continue; }
            try (AudioInputStream encoded = AudioSystem.getAudioInputStream(url)) {
                AudioFormat f = encoded.getFormat();
                AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                        f.getSampleRate(), 16, f.getChannels(), f.getChannels() * 2,
                        f.getSampleRate(), false);
                try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, encoded)) {
                    byte[] bytes = decoded.readAllBytes();
                    if (bytes.length == 0) throw new IOException("Empty audio: " + name);
                    samples.put(name, new Sample(pcm, bytes));
                }
            }
        }
    }

    static List<String> resourceNames() {
        List<String> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) result.add("aunotes4/" + i + "a.au");
        for (int i = 1; i <= 8; i++) result.add("aunotes4/" + i + "b.au");
        for (int i = 1; i <= 13; i++) result.add("aunotes4/x" + i + ".au");
        return List.copyOf(result);
    }

    int loadedCount() { return samples.size(); }
    int originalCount() { return samples.size() - reconstructed.size(); }
    List<String> reconstructed() { return List.copyOf(reconstructed); }
    List<String> missing() { return List.copyOf(missing); }
    Map<String, Sample> samples() { return Map.copyOf(samples); }

    /** Opens device lines away from the EDT; callback runs on the audio worker. */
    void prepare(Consumer<String> complete) {
        if (closed) return;
        worker.execute(() -> {
            if (prepared) { complete.accept(null); return; }
            try {
                for (var entry : samples.entrySet()) {
                    Clip clip = AudioSystem.getClip();
                    try {
                        Sample s = entry.getValue();
                        clip.open(s.format(), s.pcm(), 0, s.pcm().length);
                        clips.put(entry.getKey(), clip);
                    } catch (Exception e) { clip.close(); throw e; }
                }
                prepared = true;
                complete.accept(null);
            } catch (Exception e) {
                clips.values().forEach(Clip::close);
                clips.clear();
                complete.accept(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        });
    }

    public Sound sound(String resource) {
        if (!resourceNames().contains(resource)) throw new IllegalArgumentException(resource);
        // Missing originals are explicitly reported to the user, never synthesized.
        return () -> {
            if (!closed) worker.execute(() -> {
                Clip clip = clips.get(resource);
                if (clip != null) {
                    clip.stop();
                    clip.setFramePosition(0);
                    clip.start();
                }
            });
        };
    }

    public void stopAll() {
        if (!closed) worker.execute(() -> clips.values().forEach(Clip::stop));
    }

    public void close() {
        if (closed) return;
        closed = true;
        worker.execute(() -> { clips.values().forEach(Clip::close); clips.clear(); });
        worker.shutdown();
    }

    boolean awaitClosed() throws InterruptedException {
        return worker.awaitTermination(5, TimeUnit.SECONDS);
    }
}
