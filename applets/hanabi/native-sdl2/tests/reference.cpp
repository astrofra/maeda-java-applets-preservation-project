#include "runtime.hpp"
#include <fstream>
#include <iostream>
#include <sstream>
#include <stdexcept>

int main(int argc,char** argv){
    try {
        if(argc!=4)throw std::runtime_error("Expected ASSETS FIXTURE OUTPUT_DIRECTORY");
        hanabi::Assets assets(argv[1]);std::ifstream input(argv[2]);std::string directory=argv[3];
        std::ofstream output((directory+"/states.txt").c_str());
        if(!input||!output)throw std::runtime_error("Cannot open comparison files");
        std::unique_ptr<hanabi::Runtime> runtime;std::unique_ptr<hanabi::Model> model;hanabi::Date date;std::string line;
        while(std::getline(input,line)){
            if(line.empty()||line[0]=='#')continue;
            std::istringstream row(line);std::string op;row>>op;
            if(op=="RESET"){std::uint64_t seed;std::string d;row>>seed>>d;date=hanabi::Date::parse(d);model.reset(new hanabi::Model(assets,seed));model->step(1000,date);}
            else if(op=="RUNTIME"){std::uint64_t seed;std::string d;std::int64_t t;row>>seed>>d>>t;date=hanabi::Date::parse(d);model.reset(new hanabi::Model(assets,seed));runtime.reset(new hanabi::Runtime(*model));runtime->resume(t,date);}
            else if(op=="PULSE"){std::int64_t t;row>>t;runtime->pulse(t,date);}
            else if(op=="MOTION"||op=="PRESS"||op=="RELEASE"){std::int64_t t;int x,y;row>>t>>x>>y;
                if(op=="MOTION")runtime->move(t,date,x,y);else if(op=="PRESS")runtime->press(t,date,x,y);else runtime->release(t,date,x,y);}
            else if(op=="SUSPEND"||op=="RESUME"||op=="FOCUS"){std::int64_t t;row>>t;if(op=="SUSPEND")runtime->suspend(t,date);else if(op=="RESUME")runtime->resume(t,date);else runtime->clear(t,date);}
            else if(op=="CLOCKMARK"){std::string name;row>>name;output<<name<<' '<<runtime->clock.ticks<<' '<<runtime->clock.rebases<<' '<<model->trace()<<'\n';}
            else if(op=="STEP"){std::int64_t t;row>>t;model->step(t,date);}
            else if(op=="IGNITE"){std::int64_t t;int i;row>>t>>i;model->ha.at(i)->ignite(t);}
            else if(op=="MOVE"){int button;row>>model->mx>>model->my>>button;model->mbutton=button!=0;}
            else if(op=="CLICK"){std::int64_t t;row>>t;model->pointerPressed(t);}
            else if(op=="CLEAR")model->clearInput();
            else if(op=="DATE"){std::string d;row>>d;date=hanabi::Date::parse(d);}
            else if(op=="MARK"){std::string name,capture;row>>name;output<<name<<' '<<model->trace()<<'\n';if(row>>capture)model->frame.savePpm(directory+"/"+name+".ppm");}
            else throw std::runtime_error("Unknown instruction: "+line);
        }
        return 0;
    }catch(const std::exception& e){std::cerr<<e.what()<<'\n';return 1;}
}
