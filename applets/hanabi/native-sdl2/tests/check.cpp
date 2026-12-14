#include "runtime.hpp"
#include <iostream>
#include <stdexcept>

namespace {
void check(bool value,const char* message){if(!value)throw std::runtime_error(message);}
void advance(hanabi::Runtime& runtime,std::int64_t from,std::int64_t to,int hz,const hanabi::Date& date){
    for(int i=1;from+i*1000/hz<to;++i)runtime.pulse(from+i*1000/hz,date);
    runtime.pulse(to,date);
}
}
int main(int argc,char** argv){
    try {
        if(argc!=2)throw std::runtime_error("Expected assets directory");
        hanabi::Assets assets(argv[1]);
        hanabi::JavaRandom random(0);
        check(random.nextInt()==-1155484576,"Java Random seed 0 first integer");
        check(random.nextInt()==-723955400,"Java Random seed 0 second integer");
        check(hanabi::Date(2024,2,28).plusDays(1)==hanabi::Date(2024,2,29),"Leap day");
        check(hanabi::Date(2100,2,28).plusDays(1)==hanabi::Date(2100,3,1),"Century leap exclusion");
        check(hanabi::Date(2000,2,28).plusDays(1)==hanabi::Date(2000,2,29),"400-year leap rule");
        check(hanabi::Date(2027,1,1).plusDays(-1)==hanabi::Date(2026,12,31),"Year boundary");
        bool rejected=false;try{hanabi::Date::parse("2026-02-29");}catch(const std::exception&){rejected=true;}
        check(rejected,"Reject invalid date");
        const hanabi::Date date(2026,10,1);
        std::string reference;std::vector<hanabi::Color> pixels;
        for(int hz: {30,60,144,200}){
            hanabi::Model model(assets,1997);hanabi::Runtime runtime(model);runtime.resume(1000,date);
            for(int i=0;i<7;++i){runtime.press(1003,date,104+i*32,372);runtime.release(1003,date,104+i*32,372);}
            runtime.clear(1004,date);
            advance(runtime,1004,8000,hz,date);
            check(runtime.clock.ticks==1401,"Exactly 1401 fixed ticks");
            for(const auto& fire:model.ha)check(fire->birtht==-1&&fire->birthtrc==-1,"Every type recovers");
            if(reference.empty()){reference=model.trace();pixels=model.frame.pixels;}
            else {check(reference==model.trace(),"State independent of callbacks");check(pixels==model.frame.pixels,"Frame independent of callbacks");}
        }
        hanabi::Model model(assets,42);hanabi::Runtime runtime(model);runtime.resume(1000,date);
        runtime.move(1001,date,104,372);advance(runtime,1001,1500,60,date);
        check(model.ha[0]->birtht==-1,"Hover cannot ignite before 500 ms");runtime.pulse(1505,date);
        check(model.ha[0]->birtht==1505,"Hover ignites after 500 ms");
        runtime.clear(1510,date);runtime.move(1511,date,136,372);runtime.pulse(1515,date);
        check(model.ha[1]->flamet==1515,"Second hover armed");runtime.suspend(1520,date);
        runtime.press(1600,date,136,372);runtime.resume(9000,date);
        check(model.ha[1]->flamet==-1&&model.ha[1]->birtht==-1&&!model.mbutton,"Suspension clears fuse and rejects input");
        auto ticks=runtime.clock.ticks;runtime.pulse(8999,date);check(runtime.clock.ticks==ticks,"Backwards callback ignored");
        runtime.pulse(9250,date);check(runtime.clock.ticks==ticks+50,"Catch up 250 ms");
        runtime.pulse(9501,date);check(runtime.clock.ticks==ticks+51&&runtime.clock.rebases==1,"Bound long stalls");
        std::cout<<"PASS: original RNG, dates, all types/recovery, callback-independent states and pixels, hover/input, suspend and stall boundaries\n";
        return 0;
    }catch(const std::exception& e){std::cerr<<e.what()<<'\n';return 1;}
}
