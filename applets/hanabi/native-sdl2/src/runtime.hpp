#pragma once
#include "clock.hpp"
#include "model.hpp"

namespace hanabi {
class Runtime {
public:
    explicit Runtime(Model& artwork):model(artwork){}
    Model& model;
    FixedStepClock clock;
    int pulse(std::int64_t now,const Date& date){return clock.advance(now,[&](std::int64_t t){model.step(t,date);},[&]{model.clearInput();});}
    int resume(std::int64_t now,const Date& date){clock.resume(now);return pulse(now,date);}
    void suspend(std::int64_t now,const Date& date){pulse(now,date);clock.suspend();model.clearInput();}
    void move(std::int64_t now,const Date& date,int x,int y){pulse(now,date);if(clock.running){model.mx=x;model.my=y;}}
    void press(std::int64_t now,const Date& date,int x,int y){move(now,date,x,y);if(clock.running){model.mbutton=true;model.pointerPressed(now);}}
    void release(std::int64_t now,const Date& date,int x,int y){move(now,date,x,y);model.mbutton=false;}
    void clear(std::int64_t now,const Date& date){pulse(now,date);model.clearInput();}
};
}
