/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Dimension;
import java.awt.Event;
import java.awt.Frame;

class AppletFrame
extends Frame {
    public static void startApplet(String className, String title, String[] args) {
        Applet a;
        try {
            a = (Applet)Class.forName(className).newInstance();
        }
        catch (ClassNotFoundException classNotFoundException) {
            return;
        }
        catch (InstantiationException instantiationException) {
            return;
        }
        catch (IllegalAccessException illegalAccessException) {
            return;
        }
        a.init();
        a.start();
        AppletFrame f = new AppletFrame(title);
        f.add("Center", a);
        Dimension appletSize = a.size();
        f.pack();
        f.resize(appletSize);
        f.show();
    }

    public AppletFrame(String name) {
        super(name);
    }

    public boolean handleEvent(Event e) {
        if (e.id == 201) {
            System.exit(0);
            return true;
        }
        return super.handleEvent(e);
    }
}

