#pragma once
#include "game.hpp"
#include <functional>
namespace sakura {
// This is the actual host scheduler; the comparison harness exercises this same class.
class Runtime {
public:
    Game game;
    FixedStepClock clock;
    std::function<void(int)> playNote;
    std::function<void()> stopAudio;
    Runtime(const Assets& assets,std::uint64_t seed,std::int64_t now,std::int64_t start)
        :game(assets,seed),clock(now,start){tick(start,start);}
    void tick(std::int64_t simulated,std::int64_t civil){
        game.tick(simulated,civil);
        if(playNote)for(int note:game.notesToPlay)playNote(note);
    }
    void advance(std::int64_t now,std::int64_t civil){clock.advance(now,[this,civil](std::int64_t t){tick(t,civil);});}
    void mouse(std::int64_t now,std::int64_t civil,int x,int y,bool down,bool drag,bool immediate){
        if(clock.suspended())return;
        advance(now,civil);game.mx=x;game.my=y;game.mbutton=down;game.dragp=drag;
        if(immediate)tick(clock.millis(),civil);
    }
    void mouseExit(std::int64_t now,std::int64_t civil){advance(now,civil);if(game.my<100)game.my=-100;}
    void suspend(std::int64_t now,std::int64_t civil){
        if(clock.suspended())return;
        clock.suspend(now,[this,civil](std::int64_t t){tick(t,civil);});
        game.releaseInput();if(stopAudio)stopAudio();
    }
    void resume(std::int64_t now){if(clock.suspended())clock.resume(now);}
    void restart(std::int64_t now,std::int64_t civil){advance(now,civil);game.restart();}
    void sound(std::int64_t now,std::int64_t civil){
        advance(now,civil);game.toggleSound();if(!game.soundp&&stopAudio)stopAudio();
    }
};
}
