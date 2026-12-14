import java.io.IOException;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Original AU decoded to PCM by Java Sound; no synthesized replacement. */
final class SoundSample implements AutoCloseable {
    private final AudioFormat format;
    private final byte[] pcm;
    private Clip clip;
    private boolean unavailable;

    SoundSample(Path path) throws IOException, UnsupportedAudioFileException {
        try (AudioInputStream input = AudioSystem.getAudioInputStream(path.toFile())) {
            AudioFormat source = input.getFormat();
            format = new AudioFormat(source.getSampleRate(), 16, source.getChannels(), true, false);
            try (AudioInputStream decoded = AudioSystem.getAudioInputStream(format, input)) {
                pcm = decoded.readAllBytes();
            }
        }
        if (pcm.length == 0) throw new IOException("Empty audio resource: " + path);
    }

    void play() {
        if (unavailable) return;
        try {
            if (clip == null) {
                clip = AudioSystem.getClip();
                clip.open(format, pcm, 0, pcm.length);
            }
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (LineUnavailableException | IllegalArgumentException e) {
            unavailable = true;
            System.err.println("Audio output unavailable: " + e.getMessage());
        }
    }

    boolean outputAvailable() { return clip != null && clip.isOpen() && !unavailable; }
    int frames() { return pcm.length / format.getFrameSize(); }
    void stop() { if (clip != null) clip.stop(); }
    @Override public void close() { if (clip != null) { clip.stop(); clip.close(); } }
}
