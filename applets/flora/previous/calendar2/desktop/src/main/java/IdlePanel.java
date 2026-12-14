import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.Panel;

public class IdlePanel extends Panel implements Runnable {
    Thread engine;
    private volatile boolean running;
    long sleep;
    public int mx;
    public int my;
    public boolean mbutton;

    public IdlePanel() {
        this.sleep = 5L;
        this.mbutton = false;

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                updateMouseState(event, true);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                updateMouseState(event, false);
                onMouseRelease(event.getX(), event.getY());
            }
        });
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                updateMousePosition(event);
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                updateMousePosition(event);
            }
        });
    }

    public synchronized void start() {
        if (this.running) {
            return;
        }

        this.running = true;
        if (this.engine == null || !this.engine.isAlive()) {
            this.engine = new Thread(this, this.getClass().getSimpleName() + "-renderer");
            this.engine.setDaemon(true);
            this.engine.setPriority(Thread.NORM_PRIORITY);
            this.engine.start();
        }
    }

    public synchronized void stop() {
        this.running = false;
        if (this.engine != null) {
            this.engine.interrupt();
            if (Thread.currentThread() != this.engine) {
                try {
                    this.engine.join(250L);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
            this.engine = null;
        }
    }

    public void run() {
        while (this.running) {
            this.repaint();
            try {
                Thread.sleep(this.sleep);
            } catch (InterruptedException exception) {
                if (!this.running) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    public void redraw(Graphics g) {
    }

    @Override
    public void paint(Graphics g) {
        this.redraw(g);
    }

    @Override
    public void update(Graphics g) {
        this.paint(g);
    }

    @Override
    public void removeNotify() {
        this.stop();
        super.removeNotify();
    }

    protected void onMouseRelease(int x, int y) {
    }

    private void updateMousePosition(MouseEvent event) {
        this.mx = event.getX();
        this.my = event.getY();
    }

    private void updateMouseState(MouseEvent event, boolean pressed) {
        this.updateMousePosition(event);
        this.mbutton = pressed;
    }
}
