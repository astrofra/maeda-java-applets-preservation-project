#include "game.hpp"
#include <fstream>
#include <iostream>
#include <sstream>
#include <stdexcept>
using namespace sakura;
void state(std::ostream& out,const Game& g){
    out<<g.state<<','<<g.nhit<<','<<g.levelc<<','<<g.nlives<<','<<g.totalscore<<','<<g.granularity<<','<<g.possz<<','<<g.catchrad
       <<','<<g.curt<<','<<g.lastupdatet<<','<<g.gamestartt<<','<<g.statecht<<','<<g.keyd<<','<<g.posc<<','<<g.statejustchangedp;
    for(const auto* a:{&g.posarrx,&g.posarry,&g.posarrdeg,&g.dx,&g.dy,&g.postargx,&g.postargy,&g.postargdeg})
        for(int v:*a)out<<','<<v;
    for(bool v:g.poshitp)out<<','<<v;
    for(bool v:g.posdonep)out<<','<<v;
    for(auto v:g.poshitt)out<<','<<v;
    out<<'\n';
}
int main(int argc,char** argv){
    try{
        if(argc!=4)throw std::runtime_error("Usage: sakura_reference ASSETS REPLAY OUTPUT_DIR");
        Assets assets(argv[1]);Game game(assets,1234);
        std::ifstream input(argv[2]);if(!input)throw std::runtime_error("Missing replay");
        const std::string outdir=argv[3];std::ofstream output((outdir+"/states.csv").c_str());
        if(!output)throw std::runtime_error("Cannot write states");
        std::int64_t simulated,civil;int x,y,down,restart;std::string capture;int count=0;
        while(input>>simulated>>civil>>x>>y>>down>>restart>>capture){
            game.mx=x;game.my=y;game.mbutton=down!=0;if(restart)game.restart();
            game.tick(simulated,civil);state(output,game);++count;
            if(capture!="-")game.display.savePpm(outdir+"/"+capture+".ppm");
        }
        for(int note:{8,9,13,14,18,20,21}){
            std::ofstream pcm((outdir+"/note-"+std::to_string(note)+".pcm").c_str(),std::ios::binary);
            for(std::int16_t sample:assets.notes[note].pcm){pcm.put(char(sample&255));pcm.put(char(std::uint16_t(sample)>>8));}
        }
        std::cout<<"Rendered "<<count<<" native reference frames\n";
    }catch(const std::exception& e){std::cerr<<e.what()<<'\n';return 1;}
}
