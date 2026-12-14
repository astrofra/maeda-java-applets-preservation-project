#include "runtime.hpp"
#include <fstream>
#include <iostream>
#include <stdexcept>
using namespace sakura;
// Same fields/order as Java TimingReference; checks the real native Runtime and clock.
void state(std::ostream& out,const Runtime& r){
    const Game& g=r.game;
    out<<r.clock.ticks<<','<<r.clock.discardedNanos<<','<<r.clock.millis()<<','<<r.clock.suspended()<<','<<g.state<<','<<g.nhit<<','<<g.levelc
       <<','<<g.nlives<<','<<g.totalscore<<','<<g.granularity<<','<<g.curt<<','<<g.lastupdatet<<','<<g.gamestartt<<','<<g.mbutton<<','<<g.mx<<','<<g.my;
    for(const auto* a:{&g.posarrx,&g.posarry,&g.posarrdeg})for(int v:*a)out<<','<<v;
    for(bool v:g.poshitp)out<<','<<v;
    out<<'\n';
}
int main(int argc,char** argv){try{
    if(argc!=4)throw std::runtime_error("Usage: sakura_timing ASSETS EVENTS OUTPUT");
    const std::int64_t base=1759320000000LL;
    Assets assets(argv[1]);Runtime runtime(assets,1234,0,base);
    std::ifstream input(argv[2]);std::ofstream output(argv[3]);if(!input||!output)throw std::runtime_error("Missing input/output");
    std::int64_t now;std::string event;int x,y;
    while(input>>now>>event>>x>>y){std::int64_t wall=base+now/1000000;
        if(event=="press"||event=="release"||event=="move")runtime.mouse(now,wall,x,y,event=="press",false,event!="move");
        else if(event=="suspend")runtime.suspend(now,wall);
        else if(event=="resume")runtime.resume(now);
        else if(event=="restart")runtime.restart(now,wall);
        else runtime.advance(now,wall);
        state(output,runtime);
    }
}catch(const std::exception& e){std::cerr<<e.what()<<'\n';return 1;}}
