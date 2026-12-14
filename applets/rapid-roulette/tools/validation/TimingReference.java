import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Random;
import javax.swing.SwingUtilities;

/** Exercise the production Swing scheduler/listeners with a controlled host clock. */
public final class TimingReference {
    static void mouse(game4panel game, String op, int x, int y) {
        int id = switch (op) {
            case "MOVE" -> MouseEvent.MOUSE_MOVED;
            case "DRAG" -> MouseEvent.MOUSE_DRAGGED;
            case "DOWN" -> MouseEvent.MOUSE_PRESSED;
            default -> MouseEvent.MOUSE_RELEASED;
        };
        int button = op.equals("DOWN") || op.equals("UP") ? MouseEvent.BUTTON1 : MouseEvent.NOBUTTON;
        game.dispatchEvent(new MouseEvent(game, id, 0, 0, x, y, 1, false, button));
    }
    static void run(Path script, Path output) throws Exception {
        long[] time = {10000}; game4panel g = null;
        StringBuilder result = new StringBuilder();
        try {
            for (String line : Files.readAllLines(script)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] c = line.split(" +"); String label = c[0], op = c[1];
                time[0] = Long.parseLong(c[2]);
                switch (op) {
                    case "RESET":
                        if (g != null) g.close();
                        g = new game4panel(new Random(1998), () -> time[0], () -> LocalTime.of(10, 15, 30));
                        g.setSize(500, 250); break;
                    case "PULSE": case "MARK": g.pulse(); break;
                    case "MOVE": case "DRAG": case "DOWN": case "UP":
                        mouse(g, op, Integer.parseInt(c[3]), Integer.parseInt(c[4])); break;
                    case "KEY":
                        KeyEvent key = new KeyEvent(g, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_UNDEFINED, (char)Integer.parseInt(c[3]));
                        for (var listener : g.getKeyListeners()) listener.keyPressed(key);
                        break;
                    case "NEW": g.restartGame(); break;
                    case "SUSPEND": g.suspendSimulation(true); break;
                    case "RESUME": g.suspendSimulation(false); break;
                    case "BLUR": g.releaseInput(); break;
                    default: throw new IllegalArgumentException(op);
                }
                if (op.equals("MARK")) result.append(label).append(' ').append(NativeReference.trace(g))
                    .append(' ').append(g.simulationTicks).append(' ').append(g.mx).append(' ').append(g.my)
                    .append(' ').append(g.mbutton ? 1 : 0).append(' ').append(g.dragp ? 1 : 0)
                    .append(' ').append(g.curt).append('\n');
            }
            Files.writeString(output, result);
        } finally { if (g != null) g.close(); }
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try { run(Path.of(args[0]), Path.of(args[1])); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }
}
