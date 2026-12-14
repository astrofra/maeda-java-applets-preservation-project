#include "runtime.hpp"
#include <iostream>
#include <stdexcept>
using namespace sakura;
namespace {
int assertions=0;
void check(bool ok,const char* what){++assertions;if(!ok)throw std::runtime_error(what);}
}
int main(int argc,char** argv){try{
    if(argc!=2)throw std::runtime_error("Usage: sakura_checks ASSETS");
    Assets assets(argv[1]);
    for(int note:{8,9,13,14,18,20,21})check(assets.notes[note].pcm.size()==4001,"Original note length");
    const std::int64_t base=1759320000000LL;
    Runtime r(assets,1234,0,base);
    r.advance(10000000,base+10);
    check(r.game.posc==120&&r.game.ff.size()==1505,"Original geometry and bitmap font loaded");
    r.mouse(20000000,base+20,30,378,true,false,true);
    check(r.game.state==1,"START press");
    int degree=r.game.posarrdeg[0];
    r.mouse(20000000,base+20,30,378,false,false,true);
    check(r.game.posarrdeg[0]==(degree+4)%360&&r.clock.ticks==2,"Release performs original extra step without advancing time");
    std::int64_t now=20000000;
    for(int i=0;r.game.state==1&&i<1000;++i){
        int j=0;while(j<120&&r.game.poshitp[j])++j;
        if(j<120)r.mouse(now,base+now/1000000,r.game.posarrx[j],r.game.posarry[j],false,false,false);
        now+=10000000;r.advance(now,base+now/1000000);
    }
    check(r.game.state==5&&r.game.nhit==120&&r.game.levelc==2&&r.game.totalscore>0,"Collection wins and scores");
    r.game.mx=r.game.my=-1000;
    for(int i=0;i<202;++i){now+=10000000;r.advance(now,base+now/1000000);}
    check(r.game.state==2&&r.game.granularity==20,"CONT after win; petal size shrinks");
    // Exercise 180 seconds through actual 10 ms ticks (no synthetic giant game-time jump).
    for(int remaining=2;remaining>=0;--remaining){
        r.mouse(now,base+now/1000000,30,378,true,false,true);
        r.mouse(now,base+now/1000000,-1000,-1000,false,false,true);
        for(int i=0;i<6102;++i){now+=10000000;r.advance(now,base+now/1000000);}
        check(r.game.nlives==remaining,"Timeout spends one life");
        check(r.game.state==(remaining==0?3:2),"Timeout/game-over transition");
    }
    r.restart(now,base+now/1000000);now+=10000000;r.advance(now,base+now/1000000);
    check(r.game.state==0&&r.game.totalscore==0&&r.game.levelc==1&&r.game.nlives==3,"New game resets score/level/lives");
    check(r.game.granularity==20,"Original restart-size quirk retained");
    r.game.mbutton=r.game.dragp=true;r.suspend(now,base+now/1000000);
    const auto paused=r.clock.millis();now+=1000000000;r.advance(now,base+now/1000000);
    check(paused==r.clock.millis()&&!r.game.mbutton&&!r.game.dragp,"Suspension freezes clock and releases input");
    r.mouse(now,base+now/1000000,10,10,true,false,true);
    check(!r.game.mbutton,"Input while suspended ignored");
    r.resume(now);const auto ticks=r.clock.ticks;now+=2000000000;r.advance(now,base+now/1000000);
    check(r.clock.ticks-ticks==25&&r.clock.discardedNanos==1750000000,"Long stalls catch up at most 250 ms");
    std::vector<int> notes;r.playNote=[&notes](int note){notes.push_back(note);};
    r.sound(now,base+now/1000000);now+=10000000;r.advance(now,base+now/1000000);
    check(r.game.soundp&&notes.size()==1&&notes[0]==13,"Sound-enable jingle begins with original note");
    for(int i=0;i<101;++i){now+=10000000;r.advance(now,base+now/1000000);}
    check(notes==std::vector<int>({13,9,8}),"Original jingle ordering and timing");
    std::cout<<"PASS: "<<assertions<<" native checks, including full 180-second timeout simulation\n";
}catch(const std::exception& e){std::cerr<<"FAIL: "<<e.what()<<'\n';return 1;}}
