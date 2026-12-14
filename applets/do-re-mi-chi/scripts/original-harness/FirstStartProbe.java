import java.awt.Graphics;
import java.awt.image.BufferedImage;

public final class FirstStartProbe {
    public static void main(String[] args) {
        ProbeSupport.now = 1_790_000_000_000L;
        ProbePanel p = new ProbePanel();
        Graphics g = new BufferedImage(500, 250, BufferedImage.TYPE_INT_RGB).getGraphics();
        p.redraw(g); p.redraw(g);
        p.mx = 35; p.my = 116; p.mbutton = true; p.redraw(g);
        ProbeSupport.now += 10; p.mbutton = false; p.redraw(g);
        System.out.println("Original first GO at modern epoch: state=" + p.state + ", lives=" + p.nlives);
        ProbeSupport.check(p.state == 4 && p.nlives == 2, "Expected historical first-start defect not reproduced");
        p.offg.dispose(); g.dispose();
    }
}
