import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/** Java reference for full-model native rendering and state comparison. */
public final class NativeReference {
    static long color(Color c) { return c == null ? 0 : Integer.toUnsignedLong(c.getRGB()); }
    static String trace(cal3panel p) {
        StringBuilder o = new StringBuilder();
        o.append(p.curd_index).append(' ').append(p.curmo_index).append(' ').append(p.mx).append(' ')
            .append(p.my).append(' ').append(p.mbutton ? 1 : 0).append(' ').append(p.flamen);
        for (hanabi h : p.ha) {
            o.append(' ').append(h.str).append(' ').append(h.type).append(' ').append(h.birtht)
                .append(' ').append(h.birthtrc).append(' ').append(h.flamet).append(' ').append(h.ignitep ? 1 : 0)
                .append(' ').append(h.curph).append(' ').append(h.cury).append(' ').append(h.hcrit)
                .append(' ').append(h.totaldur).append(' ').append(h.flamen)
                .append(' ').append(Integer.toUnsignedLong(Float.floatToIntBits(h.radiussc)))
                .append(' ').append(Integer.toUnsignedLong(Float.floatToIntBits(h.vx)))
                .append(' ').append(color(h.col1)).append(' ').append(color(h.col2));
            for (long v : h.phdt) o.append(' ').append(v);
        }
        return o.toString();
    }
    static void ppm(BufferedImage image, Path path) throws Exception {
        try (BufferedOutputStream output = new BufferedOutputStream(Files.newOutputStream(path))) {
            output.write("P6\n400 420\n255\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            for (int y=0;y<420;y++) for (int x=0;x<400;x++) {
                int c=image.getRGB(x,y);output.write(c>>16);output.write(c>>8);output.write(c);
            }
        }
    }
    static void run(Path fixture, Path output) throws Exception {
        Files.createDirectories(output);
        AtomicReference<LocalDate> date = new AtomicReference<>(LocalDate.of(2026,10,1));
        cal3panel panel = null;
        StringBuilder states = new StringBuilder();
        for (String line : Files.readAllLines(fixture)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] a=line.split(" ");
            switch(a[0]) {
                case "RESET":
                    date.set(LocalDate.parse(a[2]));panel=new cal3panel(new Random(Long.parseLong(a[1])),date::get);
                    panel.setSize(400,420);panel.advance(1000);break;
                case "RUNTIME":
                    date.set(LocalDate.parse(a[2]));panel=new cal3panel(new Random(Long.parseLong(a[1])),date::get);
                    panel.setSize(400,420);panel.resumeAt(Long.parseLong(a[3]));break;
                case "PULSE": panel.pulse(Long.parseLong(a[1]));break;
                case "MOTION": panel.moveAt(Long.parseLong(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));break;
                case "PRESS": panel.pressAt(Long.parseLong(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));break;
                case "RELEASE": panel.releaseAt(Long.parseLong(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));break;
                case "SUSPEND": panel.suspendAt(Long.parseLong(a[1]));break;
                case "RESUME": panel.resumeAt(Long.parseLong(a[1]));break;
                case "FOCUS": panel.clearAt(Long.parseLong(a[1]));break;
                case "CLOCKMARK": states.append(a[1]).append(' ').append(panel.clock.ticks).append(' ')
                    .append(panel.clock.rebases).append(' ').append(trace(panel)).append('\n');break;
                case "STEP": panel.advance(Long.parseLong(a[1]));break;
                case "IGNITE": panel.ha[Integer.parseInt(a[2])].ignite(Long.parseLong(a[1]));break;
                case "MOVE": panel.mx=Integer.parseInt(a[1]);panel.my=Integer.parseInt(a[2]);panel.mbutton=a[3].equals("1");break;
                case "CLICK": panel.pointerPressed(Long.parseLong(a[1]));break;
                case "CLEAR": panel.clearInput();break;
                case "DATE": date.set(LocalDate.parse(a[1]));break;
                case "MARK": states.append(a[1]).append(' ').append(trace(panel)).append('\n');
                    if(a.length>2)ppm(panel.snapshot(),output.resolve(a[1]+".ppm"));break;
                default:throw new IllegalArgumentException(line);
            }
        }
        Files.writeString(output.resolve("states.txt"),states);
    }
    public static void main(String[] args) throws Exception {
        AtomicReference<Throwable> error=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{try{run(Path.of(args[0]),Path.of(args[1]));}catch(Throwable e){error.set(e);}});
        if(error.get()!=null)throw new AssertionError(error.get());
    }
}
