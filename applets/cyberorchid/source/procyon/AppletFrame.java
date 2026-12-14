import java.awt.Event;
import java.awt.Dimension;
import java.awt.Component;
import java.applet.Applet;
import java.awt.Frame;

// 
// Decompiled by Procyon v0.6.0
// 

class AppletFrame extends Frame
{
    public static void startApplet(final String className, final String title, final String[] args) {
        Applet a;
        try {
            a = (Applet)Class.forName(className).newInstance();
        }
        catch (final ClassNotFoundException ex) {
            return;
        }
        catch (final InstantiationException ex2) {
            return;
        }
        catch (final IllegalAccessException ex3) {
            return;
        }
        a.init();
        a.start();
        final AppletFrame f = new AppletFrame(title);
        f.add("Center", a);
        final Dimension appletSize = a.size();
        f.pack();
        f.resize(appletSize);
        f.show();
    }
    
    public AppletFrame(final String name) {
        super(name);
    }
    
    public boolean handleEvent(final Event e) {
        if (e.id == 201) {
            System.exit(0);
            return true;
        }
        return super.handleEvent(e);
    }
}
