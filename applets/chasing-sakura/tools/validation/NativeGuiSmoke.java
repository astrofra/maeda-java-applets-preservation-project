import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

/** Sends real OS mouse/keyboard events to the separate SDL application process. */
public final class NativeGuiSmoke {
    public static void main(String[] args)throws Exception{
        Path binary=Path.of(args[0]).toAbsolutePath(),report=Path.of(args[1]).toAbsolutePath(),capture=Path.of(args[2]).toAbsolutePath();
        int scale=args.length>3?Integer.parseInt(args[3]):1;
        Process app=new ProcessBuilder(binary.toString(),"--scale",Integer.toString(scale),"--report",report.toString()).directory(Path.of("/tmp").toFile()).inheritIO().start();
        try{
            Robot robot=new Robot();robot.setAutoDelay(20);robot.delay(900);
            Process query=new ProcessBuilder("swift", "tools/validation/native-window-bounds.swift", Long.toString(app.pid())).start();
            String bounds=new String(query.getInputStream().readAllBytes()).trim();
            if(query.waitFor()!=0)throw new AssertionError("Could not locate the SDL window: "+new String(query.getErrorStream().readAllBytes()));
            String[] parts=bounds.split(" ");
            Point p=new Point(Integer.parseInt(parts[0]),Integer.parseInt(parts[1])+Integer.parseInt(parts[3])-440*scale);
            System.out.println("SDL content origin: "+p);
            robot.mouseMove(p.x+30*scale,p.y+378*scale);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            robot.delay(150);
            for(int row=0;row<10;row++)for(int col=0;col<10;col++){
                int x=(row%2==0?col:9-col)*28+12;
                robot.mouseMove(p.x+x*scale,p.y+(row*35+25)*scale);
            }
            robot.mouseMove(p.x+100*scale,p.y+300*scale);
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseMove(p.x+120*scale,p.y+420*scale);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            robot.keyPress(KeyEvent.VK_S);robot.keyRelease(KeyEvent.VK_S);robot.delay(600);
            ImageIO.write(robot.createScreenCapture(new Rectangle(p.x,p.y,300*scale,440*scale)),"png",capture.toFile());
            robot.keyPress(KeyEvent.VK_ESCAPE);robot.keyRelease(KeyEvent.VK_ESCAPE);
            if(!app.waitFor(10,TimeUnit.SECONDS)||app.exitValue()!=0)throw new AssertionError("Native process did not close normally");
            String text=Files.readString(report);
            if(!text.matches("(?s).*collected=([1-9][0-9]*).*"))throw new AssertionError("Real pointer did not collect petals: "+text);
            if(!text.matches("(?s).*non_silent=([1-9][0-9]*).*"))throw new AssertionError("Sound key produced no audio callbacks: "+text);
            if(!text.contains("held=0"))throw new AssertionError("Mouse release outside canvas left a held button");
            System.out.println("PASS: real OS mouse START/collection, S key/audio, screen capture, Escape/normal exit, cwd=/tmp");
            System.out.print(text);
        }finally{if(app.isAlive()){app.destroy();app.waitFor(5,TimeUnit.SECONDS);}}
    }
}
