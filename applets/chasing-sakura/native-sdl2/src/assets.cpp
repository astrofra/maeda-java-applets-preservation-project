#include "assets.hpp"
#include <fstream>
#include <iterator>
#include <memory>
#include <stdexcept>
#define STB_IMAGE_IMPLEMENTATION
#define STBI_ONLY_PNG
#define STBI_WINDOWS_UTF8
#include "stb_image.h"
namespace sakura {
Image Image::load(const std::string& path,int w,int h) {
    Image result;
    int channels=0;
    std::unique_ptr<unsigned char,decltype(&stbi_image_free)> data(
        stbi_load(path.c_str(),&result.width,&result.height,&channels,4),stbi_image_free);
    if(!data)throw std::runtime_error("Cannot decode "+path+": "+stbi_failure_reason());
    if(result.width!=w||result.height!=h)throw std::runtime_error("Unexpected dimensions: "+path);
    result.pixels.resize(w*h);
    for(int i=0;i<w*h;++i){const unsigned char* p=data.get()+i*4;
        result.pixels[i]=(std::uint32_t(p[3])<<24)|(std::uint32_t(p[0])<<16)|(std::uint32_t(p[1])<<8)|p[2];}
    return result;
}
AudioSample AudioSample::loadAu(const std::string& path) {
    std::ifstream stream(path.c_str(),std::ios::binary);
    if(!stream)throw std::runtime_error("Missing audio resource: "+path);
    std::vector<unsigned char> data((std::istreambuf_iterator<char>(stream)),std::istreambuf_iterator<char>());
    if(data.size()<24)throw std::runtime_error("Truncated AU: "+path);
    const auto word=[&data](int i)->std::uint32_t {
        return (std::uint32_t(data[i])<<24)|(std::uint32_t(data[i+1])<<16)|(std::uint32_t(data[i+2])<<8)|data[i+3];
    };
    const std::uint32_t offset=word(4),size=word(8);
    if(word(0)!=0x2e736e64u||word(12)!=1||word(16)!=8000||word(20)!=1||
       offset<24||offset>data.size()||size>data.size()-offset)
        throw std::runtime_error("Expected original 8 kHz mono mu-law AU: "+path);
    AudioSample result;
    for(std::size_t i=offset;i<offset+size;++i){
        const unsigned u=(~data[i])&255u;
        int sample=(((u&15u)<<3)+132)<<((u&112u)>>4);
        sample=(u&128u)?132-sample:sample-132;
        result.pcm.push_back(static_cast<std::int16_t>(sample));
    }
    if(result.pcm.empty())throw std::runtime_error("Empty AU: "+path);
    return result;
}
Assets::Assets(const std::string& dir)
    :font(Image::load(dir+"/graphics/font.png",215,7)),
     signature(Image::load(dir+"/graphics/john-maeda.png",52,10)),
     shiseido(Image::load(dir+"/graphics/shiseido.png",65,12)) {
    const int indices[]={8,9,13,14,18,20,21};
    const char* names[]={"9a.au","10a.au","2b.au","3b.au","7b.au","9b.au","10b.au"};
    for(int i=0;i<7;++i)notes[indices[i]]=AudioSample::loadAu(dir+"/aunotes4sm/"+names[i]);
}
}
