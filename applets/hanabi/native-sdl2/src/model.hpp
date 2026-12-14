#pragma once
#include "raster.hpp"
#include <array>
#include <memory>

namespace hanabi {
class JavaRandom {
public:
    explicit JavaRandom(std::uint64_t seed):state_((seed^0x5deece66dULL)&((1ULL<<48)-1)){}
    std::uint32_t next(int bits){state_=(state_*0x5deece66dULL+11)&((1ULL<<48)-1);return std::uint32_t(state_>>(48-bits));}
    float nextFloat(){return float(next(24))/float(1<<24);}
    std::int32_t nextInt(){std::uint32_t v=next(32);return v<=0x7fffffffu?std::int32_t(v):std::int32_t(std::int64_t(v)-4294967296LL);}
    std::uint64_t state() const{return state_;}
private:
    std::uint64_t state_;
};
struct Date {
    int year,month,day;
    Date(int y=2026,int m=10,int d=1):year(y),month(m),day(d){}
    bool operator==(const Date& b) const{return year==b.year&&month==b.month&&day==b.day;}
    bool operator!=(const Date& b) const{return !(*this==b);}
    int weekday() const;
    Date plusDays(int days) const;
    static Date parse(const std::string& value);
    static Date today();
};
class Model;
class Firework {
public:
    Firework(Model& panel,const std::string& value,int x,int y,int kind);
    std::array<float,101> ctab,stab;
    std::array<float,90> ss,cs;
    Rectangle bds{0,0,400,420},sensr;
    std::int64_t birtht=-1,birthtrc=-1,totaldur=0,actual_totaldur=0,flamet=-1,recoverydur=600;
    std::string str;
    int cx=0,cy=0,hcrit=0,def=4,type=0,maxf=4,curph=0,cury=0,flamen=0;
    JavaRandom& ran;
    Model* cp;
    std::array<int,5> fs{{0,1,2,3,4}},fh{},lens{};
    std::vector<int> shis,parx;
    std::vector<float> pary;
    std::vector<std::int64_t> phtlen,pht,phdt;
    const std::array<int,9> nphases{{2,5,1,2,1,2,1,1,1}};
    std::array<Color,10> flamec{};
    Color col1=0,col2=0;
    float vx=0,vy=0,radiussc=1;
    bool ignitep=false;
    void inittype(int t);
    void flicker(Graphics& g);
    void buildflametable();
    bool near(int x,int y);
    void unfire(std::int64_t nt);
    void phtcheck(std::int64_t nt);
    void ignite(std::int64_t nt);
    void fire(std::int64_t nt,bool overridep);
    void drawwaitingstate(Graphics& g,std::int64_t nt);
    void drawrecoverystate(Graphics& g,std::int64_t nt);
    void drawrise(Graphics& g,std::int64_t nt,std::int64_t len);
    void draw0(Graphics& g,std::int64_t nt);
    void draw1(Graphics& g,std::int64_t nt);
    void draw2(Graphics& g,std::int64_t nt);
    void draw3(Graphics& g,std::int64_t nt);
    void draw4(Graphics& g,std::int64_t nt);
    void draw5(Graphics& g,std::int64_t nt);
    void draw6(Graphics& g,std::int64_t nt);
    Color blend(Color a,Color b,float w){return hanabi::blend(a,b,w);}
    void drawsensr(Graphics& g);
    void mutate();
    void draw(Graphics& g,std::int64_t nt);
};
class Model {
public:
    explicit Model(const Assets& assets,std::uint64_t seed);
    const Assets& assets;
    Graphics frame;
    JavaRandom ran;
    std::array<float,101> ctab{},stab{};
    std::array<float,90> ss{},cs{};
    std::array<int,5> fh{};
    std::array<std::unique_ptr<Firework>,7> ha;
    std::vector<int> shisp;
    std::array<Color,10> flamec{};
    int flamen=0,curd_index=0,curmo_index=0,mx=0,my=0;
    bool mbutton=false;
    int iran(int max){return int(ran.nextFloat()*float(max)+0.5f);}
    int iran2(int max){return max-int(ran.nextFloat()*float(max)*2.0f+0.5f);}
    bool flip(){return ran.nextFloat()>0.5f;}
    void step(std::int64_t t,const Date& date);
    void updatedate(const Date& date);
    void pointerPressed(std::int64_t time);
    void clearInput();
    std::string trace() const;
private:
    bool initialized_=false;
    Date displayedDate_;
    FlamePath flame_;
    void drawflame(Graphics& g,int x,int y,bool pressed);
};
}
