import java.awt.image.BufferedImage;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/** Exports the validated Java engine's exact replay, state and PCM for native comparison. */
public final class NativeReference {
    static GamePanel game;
    static Path directory;
    static PrintWriter states, replay;
    static int frames;
    static void step(long t,boolean restart,String capture) throws Exception {
        replay.printf("%d %d %d %d %d %d %s%n",t,t,game.mx,game.my,game.mbutton?1:0,restart?1:0,capture);
        if(restart)game.dorestart();game.tickAt(t,t);
        states.print(game.state+","+game.nhit+","+game.levelc+","+game.nlives+","+game.totalscore+","+game.granularity+","+game.possz+","+game.catchrad
            +","+game.curt+","+game.lastupdatet+","+game.gamestartt+","+game.statecht+","+game.keyd+","+game.posc+","+(game.statejustchangedp?1:0));
        for(int[] a:new int[][]{game.posarrx,game.posarry,game.posarrdeg,game.dx,game.dy,game.postargx,game.postargy,game.postargdeg})for(int v:a)states.print(","+v);
        for(boolean v:game.poshitp)states.print(","+(v?1:0));
        for(boolean v:game.posdonep)states.print(","+(v?1:0));
        for(long v:game.poshitt)states.print(","+v);
        states.println();frames++;
        if(!capture.equals("-"))ImageIO.write(game.snapshot(),"png",directory.resolve(capture+".png").toFile());
    }
    static void click(long t)throws Exception{game.mx=30;game.my=378;game.mbutton=true;step(t,false,"-");game.mbutton=false;step(t,false,"-");}
    public static void main(String[] args)throws Exception{
        directory=Path.of(args[0]);Files.createDirectories(directory);
        AssetStore assets=new AssetStore(AssetStore.locate());
        game=new GamePanel(assets,false,0,true,true);game.ran.setSeed(1234);
        try(PrintWriter s=new PrintWriter(directory.resolve("states.csv").toFile());
            PrintWriter r=new PrintWriter(directory.resolve("replay.txt").toFile())){
            states=s;replay=r;long t=1759320000000L;
            step(t,false,"-");step(t+=10,false,"idle");
            for(int i=0;i<100;i++)step(t+=10,false,"-");
            click(t);
            int limit=0;
            while(game.state==1&&limit++<1000){
                int i=0;while(i<120&&game.poshitp[i])i++;
                if(i<120){game.mx=game.posarrx[i];game.my=game.posarry[i];}
                step(t+=10,false,limit==30?"playing":"-");
            }
            if(game.state!=5)throw new AssertionError("Win expected");
            step(t+=10,false,"win");game.mx=game.my=-1000;
            for(int i=0;i<202;i++)step(t+=10,false,i==201?"continue":"-");
            for(int life=0;life<3;life++){
                click(t);game.mx=game.my=-1000;step(t+=60000,false,"-");
                for(int i=0;i<102;i++)step(t+=10,false,"-");
            }
            for(int i=0;i<100;i++)step(t+=10,false,i==50?"game-over":"-");
            step(t+=10,true,"-");step(t+=10,false,"restart");
        }
        // Compare Java Sound's decoded PCM to the native mu-law decoder.
        int[] indices={8,9,13,14,18,20,21};
        for(int i=0;i<7;i++){
            Path au=AssetStore.locate().resolve("aunotes4sm/"+AssetStore.NOTES[i]);
            try(AudioInputStream input=AudioSystem.getAudioInputStream(au.toFile());
                AudioInputStream pcm=AudioSystem.getAudioInputStream(new AudioFormat(8000,16,1,true,false),input)){
                Files.write(directory.resolve("note-"+indices[i]+".pcm"),pcm.readAllBytes());
            }
        }
        game.close();System.out.println("Exported "+frames+" Java states and seven decoded PCM samples");
    }
}
