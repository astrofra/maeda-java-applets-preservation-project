#pragma once
#include <algorithm>
#include <cstdint>
namespace sakura {
// Deliberately mirrors desktop/src/main/java/FixedStepClock.java, including suspension.
class FixedStepClock {
    std::int64_t previous_,remainder_=0,millis_;
    bool suspended_=false;
public:
    std::int64_t ticks=0,discardedNanos=0;
    FixedStepClock(std::int64_t now,std::int64_t start):previous_(now),millis_(start){}
    template<class Tick> void advance(std::int64_t now,Tick tick){
        std::int64_t elapsed=std::max<std::int64_t>(0,now-previous_);previous_=now;
        if(suspended_)return;
        if(elapsed>250000000){discardedNanos+=elapsed-250000000;elapsed=250000000;}
        remainder_+=elapsed;
        while(remainder_>=10000000){remainder_-=10000000;millis_+=10;++ticks;tick(millis_);}
    }
    template<class Tick> void suspend(std::int64_t now,Tick tick){advance(now,tick);suspended_=true;remainder_=0;}
    void resume(std::int64_t now){previous_=now;suspended_=false;}
    std::int64_t millis()const{return millis_;}
    bool suspended()const{return suspended_;}
};
class JavaRandom {
    std::uint64_t state_;
public:
    explicit JavaRandom(std::uint64_t seed){setSeed(seed);}
    void setSeed(std::uint64_t seed){state_=(seed^UINT64_C(0x5deece66d))&((UINT64_C(1)<<48)-1);}
    float nextFloat(){state_=(state_*UINT64_C(0x5deece66d)+11)&((UINT64_C(1)<<48)-1);return float(state_>>24)/16777216.0f;}
};
}
