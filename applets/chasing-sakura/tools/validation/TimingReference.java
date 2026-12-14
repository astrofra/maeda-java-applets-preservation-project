import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.Scanner;

/** Runs the actual Java FixedStepClock with the same event stream as native Runtime. */
public final class TimingReference {
    static void state(PrintWriter out,GamePanel g,FixedStepClock c){
        out.print(c.ticks+","+c.discardedNanos+","+c.millis()+","+(c.suspended()?1:0)+","+g.state+","+g.nhit+","+g.levelc
            +","+g.nlives+","+g.totalscore+","+g.granularity+","+g.curt+","+g.lastupdatet+","+g.gamestartt
            +","+(g.mbutton?1:0)+","+g.mx+","+g.my);
        for(int[] a:new int[][]{g.posarrx,g.posarry,g.posarrdeg})for(int v:a)out.print(","+v);
        for(boolean v:g.poshitp)out.print(","+(v?1:0));out.println();
    }
    public static void main(String[] args)throws Exception{
        long base=1759320000000L;
        GamePanel game=new GamePanel(new AssetStore(AssetStore.locate()),false,0,true,true);
        game.ran.setSeed(1234);game.tickAt(base,base);
        FixedStepClock clock=new FixedStepClock(0,base);
        game.clock=clock;
        try(Scanner input=new Scanner(Path.of(args[0]));PrintWriter out=new PrintWriter(args[1])){
            while(input.hasNextLong()){
                long now=input.nextLong();String event=input.next();int x=input.nextInt(),y=input.nextInt();long wall=base+now/1000000;
                switch(event){
                    case "press":case "release":case "move":
                        if(!clock.suspended()){
                            game.advanceTo(now,wall);game.mx=x;game.my=y;game.mbutton=event.equals("press");game.dragp=false;
                            if(!event.equals("move"))game.tickAt(clock.millis(),wall);
                        }
                        break;
                    case "suspend":
                        if(!clock.suspended()){clock.suspend(now,t->game.tickAt(t,wall));game.mbutton=game.dragp=false;}break;
                    case "resume":if(clock.suspended())clock.resume(now);break;
                    case "restart":game.advanceTo(now,wall);game.dorestart();break;
                    default:game.advanceTo(now,wall);
                }
                state(out,game,clock);
            }
        }
        game.close();
    }
}
