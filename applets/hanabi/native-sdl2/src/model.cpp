#include "model.hpp"
#include <cmath>
#include <ctime>
#include <cstring>
#include <sstream>
#include <stdexcept>

namespace hanabi {
namespace {
int daysInMonth(int year,int month){
    const int counts[]={31,28,31,30,31,30,31,31,30,31,30,31};
    return counts[month-1]+(month==2&&year%4==0&&(year%100!=0||year%400==0));
}
std::uint32_t bits(float value){std::uint32_t out;std::memcpy(&out,&value,sizeof out);return out;}
}
int Date::weekday() const {
    const int offsets[]={0,3,2,5,0,3,5,1,4,6,2,4};
    int y=year-(month<3);return (y+y/4-y/100+y/400+offsets[month-1]+day)%7;
}
Date Date::plusDays(int n) const {
    Date d=*this;
    while(n>0){if(++d.day>daysInMonth(d.year,d.month)){d.day=1;if(++d.month>12){d.month=1;++d.year;}}--n;}
    while(n<0){if(--d.day<1){if(--d.month<1){d.month=12;--d.year;}d.day=daysInMonth(d.year,d.month);}++n;}
    return d;
}
Date Date::parse(const std::string& value){
    Date d;char a,b;std::istringstream in(value);
    if(!(in>>d.year>>a>>d.month>>b>>d.day)||a!='-'||b!='-'||d.year<1900||d.year>9999||d.month<1||d.month>12||d.day<1
        ||d.day>daysInMonth(d.year,d.month)||in.peek()!=std::char_traits<char>::eof())throw std::runtime_error("Invalid --date (YYYY-MM-DD)");
    return d;
}
Date Date::today(){
    std::time_t now=std::time(NULL);std::tm local={};
#ifdef _WIN32
    localtime_s(&local,&now);
#else
    localtime_r(&now,&local);
#endif
    return Date(local.tm_year+1900,local.tm_mon+1,local.tm_mday);
}
Firework::Firework(Model& p,const std::string& value,int x,int y,int kind)
    :ctab(p.ctab),stab(p.stab),ss(p.ss),cs(p.cs),sensr(x-16,y-16,32,32),str(value),cx(x),cy(y),type(kind),ran(p.ran),cp(&p),fh(p.fh),shis(p.shisp){
    int day=std::stoi(value);
    for(int i=0;i<5;++i)lens[i]=int(float(p.assets.widths[i][day])/2.0f+0.5f);
    inittype(kind);buildflametable();
}
Model::Model(const Assets& resources,std::uint64_t seed):assets(resources),frame(assets),ran(seed),
    shisp{11,-15,13,-15,7,-13,9,-13,11,-13,17,-13,5,-11,7,-11,3,-9,5,-9,7,-9,3,-7,5,-7,1,-5,3,-5,1,-3,3,-3,1,-1,3,-1,-1,1,1,1,-1,3,1,3,-1,5,1,5,-3,7,-1,7,-5,9,-3,9,-1,9,-19,11,-5,11,-3,11,-17,13,-15,13,-9,13,-7,13,-5,13,-13,15,-11,15}{
    for(int i=0;i<101;++i){ctab[100-i]=1.0f-float(i)*float(i)*float(i)/float(101*101*101);stab[100-i]=1.0f-float(i)*float(i)/float(101*101);}
    const double pi=3.14159265358979323846;
    for(int i=0;i<90;++i){ss[i]=float(std::sin(pi*2*double(i)/90.0));cs[i]=float(std::cos(pi*2*double(i)/90.0));}
    for(int i=0;i<10;++i)flamec[i]=blend(colors::yellow,colors::red,0.9f-ran.nextFloat()/3.0f);
    for(int i=0;i<5;++i)fh[i]=int(float(9+i*3)/2.0f+0.5f);
}
void Model::updatedate(const Date& date){
    curd_index=date.weekday();curmo_index=date.month-1;displayedDate_=date;
    Date sunday=date.plusDays(-curd_index);
    for(int i=0;i<7;++i)ha[i].reset(new Firework(*this,std::to_string(sunday.plusDays(i).day),104+i*32,356,i));
    initialized_=true;
}
void Model::clearInput(){mbutton=false;mx=-100;my=-100;for(auto& h:ha)if(h)h->unfire(0);}
void Model::pointerPressed(std::int64_t time){for(auto& h:ha)if(h&&h->near(mx,my-16)){h->fire(time,true);h->fire(time,true);}}
void Model::drawflame(Graphics& g,int x,int y,bool pressed){
    int xc=pressed?18:12,yc=pressed?18:12,yc2=yc/2,yc4=yc/4,xc4=xc/4;
    int dx=int(ran.nextFloat()*2.0f),dy=int(ran.nextFloat()*4.0f);
    g.setColor(flamec[flamen]);flamen=(flamen+1)%10;
    flame_.transform(0,0,1,1);flame_.move(float(x),float(y));
    flame_.curve(float(x-xc4),float(y-yc4),float(x-xc4+dx),float(y-yc2+dy),float(x+dx),float(y-yc+dy));
    flame_.curve(float(x+xc4+dx),float(y-yc2+dy),float(x+xc4),float(y-yc4),float(x),float(y));
    flame_.transform(float(x),float(y),0.4f,0.4f);
    flame_.curve(float(-xc4),float(-yc4),float(-xc4+dx),float(-yc2+dy),float(dx),float(-yc+dy));
    flame_.curve(float(xc4+dx),float(-yc2+dy),float(xc4),float(-yc4),0,0);
    flame_.fill(g);
}
void Model::step(std::int64_t t,const Date& date){
    if(!initialized_||date!=displayedDate_)updatedate(date);
    Graphics& g=frame;g.setColor(colors::black);g.fillRect(0,0,400,420);
    g.drawImage(assets.shiseido,16,16);
    int signatureY=mx>385&&my>358?my-74:362;
    g.drawImage(assets.maeda,385,signatureY);
    g.drawImage(assets.months[curmo_index],ha[curd_index]->sensr.x+2,ha[curd_index]->sensr.y+2);
    g.setColor(colors::darkGray);for(int i=1;i<6;++i)ha[i]->drawsensr(g);
    Color sunday=blend(colors::red,colors::black,0.5f),saturday=blend(colors::cyan,colors::black,0.4f);
    g.setColor(sunday);ha[0]->drawsensr(g);g.setColor(saturday);ha[6]->drawsensr(g);
    g.setColor(blend(sunday,colors::darkGray,0.5f));g.drawLine(120,340,120,372);
    g.setColor(blend(saturday,colors::darkGray,0.5f));g.drawLine(280,340,280,372);
    g.setColor(colors::darkGray);
    for(auto& h:ha){if(h->near(mx,my-16))h->fire(t,mbutton);else h->unfire(t);h->draw(g,t);}
    if(!Rectangle(16,16,107,30).contains(mx,my-2))drawflame(g,mx,my-2,mbutton);
    g.setColor(colors::darkGray);g.drawRect(0,0,399,419);
}
std::string Model::trace() const {
    std::ostringstream o;o<<curd_index<<' '<<curmo_index<<' '<<mx<<' '<<my<<' '<<int(mbutton)<<' '<<flamen;
    for(const auto& h:ha){
        o<<' '<<h->str<<' '<<h->type<<' '<<h->birtht<<' '<<h->birthtrc<<' '<<h->flamet<<' '<<int(h->ignitep)
         <<' '<<h->curph<<' '<<h->cury<<' '<<h->hcrit<<' '<<h->totaldur<<' '<<h->flamen
         <<' '<<bits(h->radiussc)<<' '<<bits(h->vx)<<' '<<h->col1<<' '<<h->col2;
        for(auto v:h->phdt)o<<' '<<v;
    }
    return o.str();
}
}
