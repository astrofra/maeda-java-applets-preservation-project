#pragma once
#include <cstdint>

namespace hanabi {
// 5 ms comes from IdleApplet.run(). Presentation does not own simulation time.
class FixedStepClock {
public:
    static const int stepMs=5, maxGapMs=250;
    bool running=false;
    std::uint64_t ticks=0, rebases=0;
    void resume(std::int64_t now){if(!running){running=true;next_=last_=now;}}
    void suspend(){running=false;}
    template<class Step,class Clear> int advance(std::int64_t now,Step step,Clear clear){
        if(!running||now<last_)return 0;
        if(now-last_>maxGapMs){next_=now;++rebases;clear();}
        last_=now;
        int count=0;
        while(next_<=now){step(next_);next_+=stepMs;++ticks;++count;}
        return count;
    }
private:
    std::int64_t next_=0,last_=0;
};
}
