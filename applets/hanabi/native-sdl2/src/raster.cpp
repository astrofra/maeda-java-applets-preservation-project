#include "raster.hpp"
#include <algorithm>
#include <cmath>
#include <fstream>
#include <stdexcept>

namespace hanabi {
const int Graphics::width;
const int Graphics::height;
Color blend(Color a, Color b, float weight) {
    Color c=0xff000000u;
    for(int shift=0;shift<=16;shift+=8) {
        int v=int(float((a>>shift)&255)*weight+(1.0f-weight)*float((b>>shift)&255));
        c|=std::uint32_t(std::max(0,std::min(255,v)))<<shift;
    }
    return c;
}
Color hsb(float hue,float saturation,float brightness) {
    // java.awt.Color.HSBtoRGB uses float operations and +0.5 before conversion.
    float r=brightness,g=brightness,b=brightness;
    if(saturation!=0) {
        float h=(hue-float(std::floor(hue)))*6.0f, f=h-float(std::floor(h));
        float p=brightness*(1.0f-saturation),q=brightness*(1.0f-saturation*f);
        float t=brightness*(1.0f-saturation*(1.0f-f));
        switch(int(h)) {
        case 0:r=brightness;g=t;b=p;break;
        case 1:r=q;g=brightness;b=p;break;
        case 2:r=p;g=brightness;b=t;break;
        case 3:r=p;g=q;b=brightness;break;
        case 4:r=t;g=p;b=brightness;break;
        case 5:r=brightness;g=p;b=q;break;
        }
    }
    return 0xff000000u|(std::uint32_t(r*255.0f+0.5f)<<16)|(std::uint32_t(g*255.0f+0.5f)<<8)|std::uint32_t(b*255.0f+0.5f);
}
void Graphics::pixel(int x,int y) { if(x>=0&&y>=0&&x<width&&y<height) pixels[y*width+x]=color_; }
void Graphics::fillRect(int x,int y,int w,int h) {
    for(int yy=std::max(0,y);yy<std::min(height,y+h);++yy)
        for(int xx=std::max(0,x);xx<std::min(width,x+w);++xx) pixels[yy*width+xx]=color_;
}
void Graphics::drawLine(int x,int y,int x2,int y2) {
    int dx=std::abs(x2-x),sx=x<x2?1:-1,dy=-std::abs(y2-y),sy=y<y2?1:-1,error=dx+dy;
    for(;;) { pixel(x,y);if(x==x2&&y==y2)break;int e=2*error;
        if(e>=dy){error+=dy;x+=sx;}if(e<=dx){error+=dx;y+=sy;}}
}
void Graphics::drawRect(int x,int y,int w,int h) {
    drawLine(x,y,x+w,y);drawLine(x,y+h,x+w,y+h);drawLine(x,y,x,y+h);drawLine(x+w,y,x+w,y+h);
}
void Graphics::composite(int x,int y,Color source,unsigned alpha) {
    if(x<0||y<0||x>=width||y>=height||alpha==0)return;
    Color& target=pixels[y*width+x];
    if(alpha==255){target=source|0xff000000u;return;}
    Color c=0xff000000u;
    for(int s=0;s<=16;s+=8) c|=((((source>>s)&255)*alpha+((target>>s)&255)*(255-alpha)+127)/255)<<s;
    target=c;
}
void Graphics::drawImage(const Image& image,int x,int y) {
    for(int yy=0;yy<image.height;++yy)for(int xx=0;xx<image.width;++xx){Color c=image.pixels[yy*image.width+xx];composite(x+xx,y+yy,c,c>>24);}
}
void Graphics::drawString(const std::string& day,int x,int baseline) {
    int d=std::stoi(day);if(d<1||d>31||font_<0||font_>=5)throw std::runtime_error("Invalid numeral");
    for(int yy=0;yy<40;++yy)for(int xx=0;xx<40;++xx)
        composite(x+xx,baseline-28+yy,color_,assets_.numerals.pixels[(font_*40+yy)*1280+d*40+xx]>>24);
}
void Graphics::fillPolygon(const std::vector<std::pair<int,int> >& p) {
    if(p.size()<3)return;
    int lo=height,hi=0;
    for(const auto& point:p){lo=std::min(lo,point.second);hi=std::max(hi,point.second);}
    for(int y=std::max(0,lo);y<std::min(height,hi);++y){
        std::vector<double> intersections;
        for(std::size_t i=0,j=p.size()-1;i<p.size();j=i++) {
            int y1=p[j].second,y2=p[i].second;
            if((y1<=y&&y2>y)||(y2<=y&&y1>y))
                intersections.push_back(p[j].first+double(y-y1)*(p[i].first-p[j].first)/(y2-y1));
        }
        std::sort(intersections.begin(),intersections.end());
        for(std::size_t i=0;i+1<intersections.size();i+=2)
            for(int x=std::max(0,int(std::ceil(intersections[i])));x<std::min(width,int(std::ceil(intersections[i+1])));++x)pixel(x,y);
    }
}
void Graphics::savePpm(const std::string& path) const {
    std::ofstream out(path.c_str(),std::ios::binary);if(!out)throw std::runtime_error("Cannot write "+path);
    out<<"P6\n400 420\n255\n";for(Color c:pixels){out.put(char(c>>16));out.put(char(c>>8));out.put(char(c));}
    if(!out)throw std::runtime_error("Incomplete image "+path);
}
namespace {
// Explicit arithmetic floor division replaces implementation-defined negative shifts.
std::int64_t half(std::int64_t a){return a>=0?a/2:-((-a+1)/2);}
int fixed(std::int64_t a){return int(a>=0?a/65536:-((-a+65535)/65536));}
}
void FlamePath::add(int x,int y){px_=x;py_=y;points_.push_back(std::make_pair(x,y));}
void FlamePath::move(float xx,float yy){points_.clear();add(x(xx),y(yy));}
void FlamePath::curve(float x2,float y2,float x3,float y3,float x4,float y4){
    int a=x(x2),b=y(y2),c=x(x3),d=y(y3),e=x(x4),f=y(y4);
    subdivide(std::int64_t(px_)*65536,std::int64_t(py_)*65536,std::int64_t(a)*65536,std::int64_t(b)*65536,
        std::int64_t(c)*65536,std::int64_t(d)*65536,std::int64_t(e)*65536,std::int64_t(f)*65536);add(e,f);
}
void FlamePath::subdivide(std::int64_t x1,std::int64_t y1,std::int64_t x2,std::int64_t y2,
        std::int64_t x3,std::int64_t y3,std::int64_t x4,std::int64_t y4){
    const auto x12=half(x1+x2),x23=half(x2+x3),x123=half(x12+x23),x34=half(x3+x4),x234=half(x23+x34),xm=half(x123+x234);
    const auto y12=half(y1+y2),y23=half(y2+y3),y123=half(y12+y23),y34=half(y3+y4),y234=half(y23+y34),ym=half(y123+y234);
    if(fixed(std::abs(x1-xm))+fixed(std::abs(y1-ym))>10)subdivide(x1,y1,x12,y12,x123,y123,xm,ym);
    add(fixed(xm+32768),fixed(ym+32768));
    if(fixed(std::abs(xm-x4))+fixed(std::abs(ym-y4))>10)subdivide(xm,ym,x234,y234,x34,y34,x4,y4);
}
}
