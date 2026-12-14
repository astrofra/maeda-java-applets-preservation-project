#pragma once
#include "assets.hpp"
#include <SDL.h>
#include <array>
#include <atomic>
#include <iostream>
#include <limits>
namespace sakura {
class Audio {
    const Assets& assets_;
    SDL_AudioDeviceID device_=0;
    const Uint16 bufferSamples_;
    std::array<std::size_t,37> positions_;
    bool unavailable_=false;
    static void callback(void* user,Uint8* stream,int length){static_cast<Audio*>(user)->mix(stream,length);}
    void mix(Uint8* stream,int length){
        std::int16_t* out=reinterpret_cast<std::int16_t*>(stream);
        bool nonzero=false;
        for(int i=0;i<length/2;++i){int value=0;
            for(std::size_t note=0;note<positions_.size();++note){
                const auto& pcm=assets_.notes[note].pcm;
                if(positions_[note]<pcm.size())value+=pcm[positions_[note]++];
            }
            out[i]=static_cast<std::int16_t>(std::max(-32768,std::min(32767,value)));
            nonzero=nonzero||value!=0;
        }
        if(nonzero)++nonSilentCallbacks;
        ++callbacks;
    }
public:
    std::atomic<unsigned> callbacks{0},nonSilentCallbacks{0};
    std::uint64_t playedMask=0;
    explicit Audio(const Assets& assets,Uint16 bufferSamples=128):assets_(assets),bufferSamples_(bufferSamples){positions_.fill(std::numeric_limits<std::size_t>::max());}
    Audio(const Audio&)=delete;Audio& operator=(const Audio&)=delete;
    ~Audio(){if(device_)SDL_CloseAudioDevice(device_);}
    bool open(){
        if(device_)return true;
        if(unavailable_)return false;
        if(SDL_InitSubSystem(SDL_INIT_AUDIO)==0){
            SDL_AudioSpec spec{};spec.freq=8000;spec.format=AUDIO_S16SYS;spec.channels=1;spec.samples=bufferSamples_;
            spec.callback=callback;spec.userdata=this;device_=SDL_OpenAudioDevice(nullptr,0,&spec,nullptr,0);
        }
        if(!device_){unavailable_=true;std::cerr<<"Audio output unavailable: "<<SDL_GetError()<<'\n';return false;}
        SDL_PauseAudioDevice(device_,0);return true;
    }
    void play(int note){
        if(note<0||note>=37||assets_.notes[note].pcm.empty())return;
        if(!open())return;
        SDL_LockAudioDevice(device_);positions_[note]=0;SDL_UnlockAudioDevice(device_);
        playedMask|=UINT64_C(1)<<note;
    }
    void stop(){if(device_){SDL_LockAudioDevice(device_);positions_.fill(std::numeric_limits<std::size_t>::max());SDL_UnlockAudioDevice(device_);}}
};
}
