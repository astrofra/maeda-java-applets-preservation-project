import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

/** Live AWT window and real scheduler; synthetic events do not move the user's mouse. */
public final class DesktopSmokeCheck {
    public static void main(String[] args) throws Exception {
        AtomicReference<Frame> window = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> failure.set(error));
        EventQueue.invokeAndWait(() -> window.set(LineCalendarDesktop.open(
                Path.of(args[0]).resolve("desktop/build/libs/assets"))));
        Frame frame = window.get();
        cal1 calendar = (cal1) frame.getComponent(0);
        Thread engine = calendar.engine;
        try {
            Thread.sleep(300);
            EventQueue.invokeAndWait(() -> {
                require(frame.isShowing(), "Window is not showing");
                require(calendar.getWidth() == 460 && calendar.getHeight() == 400, "Wrong content size");
                require(calendar.gw != null && calendar.TC > 0, "Animation did not start");
                dispatch(calendar, MouseEvent.MOUSE_MOVED, 350, 110);
                dispatch(calendar, MouseEvent.MOUSE_PRESSED, 350, 110);
                require(calendar.mbutton, "Press was not forwarded");
            });
            Thread.sleep(1200);
            EventQueue.invokeAndWait(() -> {
                require(calendar.sccnt >= 15 && calendar.scn > 1, "Live zoom did not advance");
                dispatch(calendar, MouseEvent.MOUSE_DRAGGED, 355, 105);
                require(calendar.mx == 355 && calendar.my == 105, "Drag was not forwarded");
                dispatch(calendar, MouseEvent.MOUSE_RELEASED, 355, 105);
                require(!calendar.mbutton, "Release was not forwarded");
            });
            Thread.sleep(1600);
            EventQueue.invokeAndWait(() -> {
                require(calendar.sccnt == 0 && calendar.scn == 1, "Live return did not finish");
                dispatch(calendar, MouseEvent.MOUSE_PRESSED, 350, 110);
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_LOST_FOCUS));
                require(!calendar.mbutton, "Focus loss left a held button");
                dispatch(calendar, MouseEvent.MOUSE_PRESSED, 350, 110);
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_ICONIFIED));
                require(!calendar.mbutton, "Minimize left a held button");
            });
        } finally {
            EventQueue.invokeAndWait(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
            engine.join(3000);
        }
        require(!engine.isAlive() && !frame.isDisplayable(), "Window or engine did not close");
        if (failure.get() != null) throw new AssertionError("Asynchronous failure", failure.get());
        System.out.println("PASS: live 460x400 AWT window, elapsed-time zoom, drag, release, focus/minimize release and engine termination.");
    }

    private static void dispatch(cal1 calendar, int id, int x, int y) {
        boolean motion = id == MouseEvent.MOUSE_MOVED || id == MouseEvent.MOUSE_DRAGGED;
        int modifiers = id == MouseEvent.MOUSE_PRESSED || id == MouseEvent.MOUSE_DRAGGED
                ? InputEvent.BUTTON1_DOWN_MASK : 0;
        calendar.dispatchEvent(new MouseEvent(calendar, id, System.currentTimeMillis(),
                modifiers, x, y, motion ? 0 : 1, false, motion ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
