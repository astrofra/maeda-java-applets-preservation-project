import java.nio.file.Path;
import javax.swing.SwingUtilities;

public final class RestoredProbe {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            game4panel game = new game4panel();
            try { GameFieldScenario.run(game, Path.of(args[0])); }
            catch (Exception failure) { throw new RuntimeException(failure); }
            finally { game.close(); }
        });
    }
}
