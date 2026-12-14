#pragma once
#include "raster.hpp"
#include "fixed_step_clock.hpp"
#include <array>
#include <functional>

namespace sakura {
static_assert(sizeof(int)==4,"The recovered Java model requires 32-bit integers");
// Field and method names follow the preserved game2panel to make comparison direct.
class Game {
public:
    const Assets& assets;
    JavaRandom ran;
    const int cbw=300,cbh=400,cbx=150,cby=200;
    Graphics im,display,backimg,backimcpg,shisim,jmim;
    bool initialized=false;
    std::int64_t curt=0,simulationMillis=0,civilMillis=0,gamestartt=0,lastupdatet=0,statecht=0,t_song=-1;
    int mx=0,my=0;bool mbutton=false,dragp=false;
    int maxspeed=10,totalscore=0,maxlives=3,nlives=3,thisscore=0,levelc=1,winstep=2;
    bool nigorop=true,statejustchangedp=false,restartp=false;
    int posc=0,possz=0,catchrad=0,keyd=0,nhit=0,granularity=18,state=0;
    int scoreindx=-100,scoreindy=-100,scoreindtexty=-100,scoreposx=0;
    Rectangle butr;
    std::string scorestr,timestr;
    std::array<int,120> posarrx{},posarry{},postargx{},postargy{},posarrdeg{},postargdeg{},dx{},dy{};
    std::array<bool,120> poshitp{},posdonep{};
    std::array<std::int64_t,120> poshitt{};
    std::array<Color,120> posarrcol{},postargcol{},poshitcol{};
    std::array<Color,24> pinks{};
    std::array<Color,216> webcol{};
    const std::array<int,14> webpinks{{6,12,30,24,18,19,20,32,33,13,14,25,26,7}};
    const std::array<int,4> webblues{{162,163,198,199}};
    Color dkbabyblue,ltbabyblue,babyblue,curscol;
    const std::array<int,35> sakurarr{{0,0,1,0,0,0,1,1,1,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,1,1,1,0,0,1,0,1,0}};
    std::array<float,35> srs{};std::array<double,35>sang{};
    std::array<std::array<int,4>,360> qsx{},qsy{};
    std::array<int,5> xs{},ys{};
    std::vector<int> sakurasong,backrads,dxtable,dytable,ff;
    std::vector<Color> backcols;
    int sakurasonglen=0;
    bool soundp=false,newsoundp=true,sndloadedp=false;
    std::array<bool,3> songf{};
    std::vector<int> notesToPlay;

    explicit Game(const Assets& a,std::uint64_t seed);
    void tick(std::int64_t simulated,std::int64_t civil);
    void toggleSound(){newsoundp=true;soundp=!soundp;}
    void restart(){restartp=true;}
    void releaseInput(){mbutton=dragp=false;}
    void sndplay2(int note){if(soundp&&sndloadedp)notesToPlay.push_back(note);}
    void dolevelinits();
    void drawrotrect(Graphics& g,int x,int y,int sz,int deg);
    void drawpets(Graphics& g,int sz);
    void buildpetalrot(int x0,int y0,int sz,int deg);
    void drawpetals(Graphics& g);
    void buildbackimsetup();
    void renderbackim(Graphics& g);
    void statechange(int st);
    void buildpetalpositions(int x,int y,int sz,float radoff);
    void warppetals(Graphics& g,std::int64_t dt,std::int64_t warpdt);
    void setscore(int score);
    void drawscore(Graphics& g);
    void drawlives(Graphics& g);
    void zdraws(Graphics& g,std::string s,int x,int y,int b);
    void zdraws2(Graphics& g,std::string s,int x,int y,int b);
    void zdrawsV(Graphics& g,std::string s,int x,int y,int b);
    void zdrawc(Graphics& g,int x,int y,char c,int b);
    void zdrawc2(Graphics& g,int x,int y,char c,int b);
    void zdrawcV(Graphics& g,int x,int y,char c,int b);
private:
    void buildtimestr();
};
}
