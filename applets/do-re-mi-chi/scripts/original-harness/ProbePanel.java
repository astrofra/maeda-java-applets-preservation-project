import java.applet.Applet;
import java.applet.AudioClip;
import java.applet.AppletContext;
import java.lang.reflect.Proxy;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Date;

/** Test host only. The three recovered .class files are loaded without modification. */
final class ProbePanel extends game1panel {
    ProbePanel() {
        super(new Applet() {
            @Override public String getParameter(String name) { return null; }
            @Override public AppletContext getAppletContext() {
                return (AppletContext) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{AppletContext.class}, (proxy, method, args) -> null);
            }
        }, false, 0);
        ran.setSeed(1998L);
        cbw = 500; cbh = 250; cbx = 250; cby = 125;
        cb = new Rectangle(0, 0, cbw, cbh);
        im = createImage(cbw, cbh); offg = im.getGraphics();
        doinits(offg);
    }
    @Override public Image createImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }
    @Override public AudioClip myloadsnd(String name) {
        return new AudioClip() {
            public void play() { ProbeSupport.play(name); }
            public void loop() { throw new AssertionError("Unexpected loop"); }
            public void stop() {}
        };
    }
    @Override public void buildtimestr() {
        // The sole timing substitution; same civil/elapsed inputs as the desktop probe.
        Date d = new Date(946730096000L + ProbeSupport.now);
        hrs = d.getHours(); mins = d.getMinutes(); secs = d.getSeconds();
        String c = secs % 2 == 0 ? ":" : " ";
        curt = ProbeSupport.now;
        if (hrs > 12) hrs -= 12;
        if (hrs == 0) hrs = 12;
        timestr = hrs < 10 ? " " + hrs : "" + hrs;
        timestr = mins < 10 ? timestr + c + "0" + mins + c : timestr + c + mins + c;
        realsecs = secs;
        if (state == 1) secs = (int)((curt - t_playstart) / 1000L);
    }
}
