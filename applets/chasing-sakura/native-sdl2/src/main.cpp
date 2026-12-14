#define SDL_MAIN_HANDLED
#include <SDL.h>
#include "runtime.hpp"
#include "audio.hpp"
#include <chrono>
#include <cstdlib>
#include <fstream>
#include <iostream>
#include <memory>
#include <sstream>
#include <stdexcept>
#include <string>

namespace {
std::int64_t monotonic(){return std::chrono::duration_cast<std::chrono::nanoseconds>(std::chrono::steady_clock::now().time_since_epoch()).count();}
std::int64_t civil(){return std::chrono::duration_cast<std::chrono::milliseconds>(std::chrono::system_clock::now().time_since_epoch()).count();}
void require(bool success,const std::string& what){if(!success)throw std::runtime_error(what+": "+SDL_GetError());}
struct SDLGuard {SDLGuard(){SDL_SetMainReady();require(SDL_Init(SDL_INIT_VIDEO|SDL_INIT_TIMER)==0,"SDL initialization");}~SDLGuard(){SDL_Quit();}};
struct Options {
    int frames=0,scale=1;bool smoke=false;std::string capture,report;
    explicit Options(int argc,char** argv){
        for(int i=1;i<argc;++i){std::string arg=argv[i];
            if(arg=="--smoke-test")smoke=true;
            else if(arg=="--frames"&&i+1<argc){frames=std::stoi(argv[++i]);if(frames<1)throw std::runtime_error("--frames must be positive");}
            else if(arg=="--scale"&&i+1<argc){scale=std::stoi(argv[++i]);if(scale<1||scale>4)throw std::runtime_error("--scale must be 1..4");}
            else if(arg=="--capture"&&i+1<argc)capture=argv[++i];
            else if(arg=="--report"&&i+1<argc)report=argv[++i];
            else if(arg=="--help"){std::cout<<"Chasing Sakura: move the mouse to collect petals. S: sound; N: new game.\n"
                <<"Options: --scale 1..4, --frames N, --capture FILE.bmp, --report FILE, --smoke-test\n";std::exit(0);}
            else throw std::runtime_error("Unknown or incomplete option: "+arg);
        }
    }
};
void mouseEvent(Uint32 type,int x,int y){SDL_Event e{};e.type=type;
    if(type==SDL_MOUSEMOTION){e.motion.x=x;e.motion.y=y;}
    else{e.button.button=SDL_BUTTON_LEFT;e.button.x=x;e.button.y=y;}
    SDL_PushEvent(&e);
}
void windowEvent(Uint8 type){SDL_Event e{};e.type=SDL_WINDOWEVENT;e.window.event=type;SDL_PushEvent(&e);}
}
int main(int argc,char** argv){
    try{
        Options options(argc,argv);
        SDLGuard sdl;
        SDL_SetHint(SDL_HINT_RENDER_SCALE_QUALITY,"0");
        std::unique_ptr<char,decltype(&SDL_free)> base(SDL_GetBasePath(),SDL_free);
        require(bool(base),"Application path");
        sakura::Assets assets(std::string(base.get())+"assets");
        sakura::Audio audio(assets);
        const std::int64_t start=civil(),startNanos=monotonic();
        sakura::Runtime runtime(assets,static_cast<std::uint64_t>(startNanos),startNanos,start);
        runtime.playNote=[&audio](int note){audio.play(note);};runtime.stopAudio=[&audio](){audio.stop();};
        std::unique_ptr<SDL_Window,decltype(&SDL_DestroyWindow)> window(SDL_CreateWindow("Chasing Sakura — John Maeda (C++)",
            SDL_WINDOWPOS_CENTERED,SDL_WINDOWPOS_CENTERED,300*options.scale,440*options.scale,
            SDL_WINDOW_SHOWN|SDL_WINDOW_ALLOW_HIGHDPI),SDL_DestroyWindow);
        require(bool(window),"Create window");
        SDL_Renderer* raw=SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_ACCELERATED|SDL_RENDERER_PRESENTVSYNC);
        if(!raw)raw=SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_SOFTWARE);
        std::unique_ptr<SDL_Renderer,decltype(&SDL_DestroyRenderer)> renderer(raw,SDL_DestroyRenderer);
        require(bool(renderer),"Create renderer");
        require(SDL_RenderSetLogicalSize(renderer.get(),300,440)==0,"Logical size");
        std::unique_ptr<SDL_Texture,decltype(&SDL_DestroyTexture)> texture(SDL_CreateTexture(renderer.get(),SDL_PIXELFORMAT_ARGB8888,
            SDL_TEXTUREACCESS_STREAMING,300,440),SDL_DestroyTexture);
        require(bool(texture),"Create texture");
        sakura::Graphics canvas(300,440);
        const sakura::Rectangle soundButton{18,408,120,24},newButton{156,408,126,24};
        bool running=true,focused=true,minimized=false,mouseDown=false,canvasPress=false;int pressedControl=0,frames=0;
        unsigned smokePhase=0;std::int64_t pausedAt=0;bool sawPlay=false,sawCatch=false,sawPause=false,sawResume=false,sawRestart=false;
        std::int64_t ticksBeforePause=0;
        while(running){
            const std::int64_t now=monotonic();
            if(options.smoke){
                const auto elapsed=(now-startNanos)/1000000;
                if(smokePhase==0&&elapsed>250){mouseEvent(SDL_MOUSEBUTTONDOWN,30,378);mouseEvent(SDL_MOUSEBUTTONUP,30,378);++smokePhase;}
                else if(smokePhase==1&&elapsed>350){
                    sawPlay=runtime.game.state==1;
                    if(runtime.game.state==1){int i=0;while(i<120&&runtime.game.poshitp[i])++i;
                        if(i<120)mouseEvent(SDL_MOUSEMOTION,runtime.game.posarrx[i],runtime.game.posarry[i]);}
                    if(elapsed>1500){sawCatch=runtime.game.nhit>0;mouseEvent(SDL_MOUSEBUTTONDOWN,60,420);mouseEvent(SDL_MOUSEBUTTONUP,60,420);
                        for(int note:{8,9,13,14,18,20,21})audio.play(note);++smokePhase;}
                }else if(smokePhase==2&&elapsed>2200){
                    SDL_MinimizeWindow(window.get());++smokePhase;
                }else if(smokePhase==3&&elapsed>3200){pausedAt=runtime.clock.millis();ticksBeforePause=runtime.clock.ticks;++smokePhase;}
                else if(smokePhase==4&&elapsed>3500){
                    sawPause=runtime.clock.suspended()&&runtime.clock.millis()==pausedAt&&!runtime.game.mbutton&&ticksBeforePause==runtime.clock.ticks;
                    SDL_RestoreWindow(window.get());SDL_RaiseWindow(window.get());++smokePhase;
                }else if(smokePhase==5&&elapsed>4400){
                    sawResume=!runtime.clock.suspended()&&runtime.clock.millis()>pausedAt;
                    mouseEvent(SDL_MOUSEBUTTONDOWN,200,420);mouseEvent(SDL_MOUSEBUTTONUP,200,420);++smokePhase;
                }else if(smokePhase==6&&elapsed>4700){sawRestart=runtime.game.state==0&&runtime.game.nlives==3&&runtime.game.totalscore==0;
                    windowEvent(SDL_WINDOWEVENT_CLOSE);++smokePhase;}
            }
            SDL_Event event;
            while(SDL_PollEvent(&event)){
                const auto eventNow=monotonic(),eventCivil=civil();
                if(event.type==SDL_QUIT){running=false;break;}
                if(event.type==SDL_WINDOWEVENT){
                    switch(event.window.event){
                    case SDL_WINDOWEVENT_CLOSE:running=false;break;
                    case SDL_WINDOWEVENT_FOCUS_LOST:focused=false;mouseDown=canvasPress=false;pressedControl=0;runtime.suspend(eventNow,eventCivil);break;
                    case SDL_WINDOWEVENT_MINIMIZED:case SDL_WINDOWEVENT_HIDDEN:minimized=true;mouseDown=canvasPress=false;pressedControl=0;runtime.suspend(eventNow,eventCivil);break;
                    case SDL_WINDOWEVENT_FOCUS_GAINED:focused=true;if(!minimized)runtime.resume(eventNow);break;
                    case SDL_WINDOWEVENT_RESTORED:case SDL_WINDOWEVENT_SHOWN:minimized=false;if(focused)runtime.resume(eventNow);break;
                    case SDL_WINDOWEVENT_LEAVE:runtime.mouseExit(eventNow,eventCivil);break;
                    default:break;
                    }
                }else if(event.type==SDL_KEYDOWN&&!event.key.repeat&&!runtime.clock.suspended()){
                    if(event.key.keysym.sym==SDLK_s)runtime.sound(eventNow,eventCivil);
                    if(event.key.keysym.sym==SDLK_n)runtime.restart(eventNow,eventCivil);
                    if(event.key.keysym.sym==SDLK_ESCAPE)running=false;
                }else if(event.type==SDL_MOUSEMOTION){
                    if(event.motion.which==SDL_TOUCH_MOUSEID)continue;
                    if(canvasPress||(!mouseDown&&event.motion.y<400))runtime.mouse(eventNow,eventCivil,event.motion.x,event.motion.y,canvasPress,canvasPress,false);
                    else runtime.mouseExit(eventNow,eventCivil);
                }else if(event.type==SDL_MOUSEBUTTONDOWN||event.type==SDL_MOUSEBUTTONUP){
                    if(event.button.which==SDL_TOUCH_MOUSEID||runtime.clock.suspended())continue;
                    const bool down=event.type==SDL_MOUSEBUTTONDOWN;mouseDown=down;
                    const int x=event.button.x,y=event.button.y;
                    if(!down&&canvasPress){
                        runtime.mouse(eventNow,eventCivil,x,y,false,false,true);canvasPress=false;
                    }else if(down&&y>=400){pressedControl=soundButton.contains(x,y)?1:(newButton.contains(x,y)?2:0);}
                    else if(!down&&pressedControl){
                        if(pressedControl==1&&soundButton.contains(x,y))runtime.sound(eventNow,eventCivil);
                        if(pressedControl==2&&newButton.contains(x,y))runtime.restart(eventNow,eventCivil);
                        pressedControl=0;
                    }else if(y<400){canvasPress=down;runtime.mouse(eventNow,eventCivil,x,y,down,false,true);}
                    else{runtime.advance(eventNow,eventCivil);runtime.game.releaseInput();}
                }
            }
            if(!running)break;
            runtime.advance(monotonic(),civil());
            canvas.setColor(0xffefefefu);canvas.fillRect(0,400,300,40);canvas.drawImage(runtime.game.display,0,0);
            canvas.setColor(0xffd0d0d0u);canvas.fillRoundRect(18,408,120,24,8,8);canvas.fillRoundRect(156,408,126,24,8,8);
            canvas.setColor(sakura::colors::darkGray);canvas.drawRoundRect(18,408,119,23,8,8);canvas.drawRoundRect(156,408,125,23,8,8);
            runtime.game.zdraws2(canvas,runtime.game.soundp?"SOUND ON":"SOUND OFF",32,417,1);
            runtime.game.zdraws2(canvas,"NEW GAME",179,417,1);
            require(SDL_UpdateTexture(texture.get(),nullptr,canvas.pixels.data(),300*4)==0,"Upload frame");
            SDL_RenderClear(renderer.get());SDL_RenderCopy(renderer.get(),texture.get(),nullptr,nullptr);SDL_RenderPresent(renderer.get());
            ++frames;
            if(options.frames&&frames>=options.frames)running=false;
            // Avoid a busy loop on software renderers or while hidden; ticks still use an accumulator.
            SDL_Delay(runtime.clock.suspended()?20:1);
        }
        audio.stop();
        if(!options.capture.empty()){
            std::unique_ptr<SDL_Surface,decltype(&SDL_FreeSurface)> surface(SDL_CreateRGBSurfaceWithFormatFrom(canvas.pixels.data(),300,440,32,1200,SDL_PIXELFORMAT_ARGB8888),SDL_FreeSurface);
            require(bool(surface),"Capture surface");require(SDL_SaveBMP(surface.get(),options.capture.c_str())==0,"Save capture");
        }
        std::ostringstream report;
        report<<"video="<<SDL_GetCurrentVideoDriver()<<" frames="<<frames<<" ticks="<<runtime.clock.ticks
              <<" elapsed_ms="<<(monotonic()-startNanos)/1000000<<" discarded_ns="<<runtime.clock.discardedNanos
              <<" sound_mask="<<audio.playedMask<<" audio_callbacks="<<audio.callbacks.load()<<" non_silent="<<audio.nonSilentCallbacks.load()<<'\n';
        report<<"state="<<runtime.game.state<<" collected="<<runtime.game.nhit<<" level="<<runtime.game.levelc
              <<" score="<<runtime.game.totalscore<<" lives="<<runtime.game.nlives<<" held="<<runtime.game.mbutton<<'\n';
        if(options.smoke){
            bool ok=sawPlay&&sawCatch&&sawPause&&sawResume&&sawRestart&&audio.nonSilentCallbacks.load()>0;
            report<<"start="<<sawPlay<<" collect="<<sawCatch<<" pause="<<sawPause<<" resume="<<sawResume<<" restart="<<sawRestart<<" close=1\n";
            report<<(ok?"PASS":"FAIL")<<": native live SDL loop, queued input, audio, focus suspension, restart and close\n";
            std::cout<<report.str();
            if(!options.report.empty()){std::ofstream out(options.report.c_str());out<<report.str();}
            return ok?0:1;
        }
        if(!options.report.empty()){std::ofstream out(options.report.c_str());out<<report.str();}
    }catch(const std::exception& e){std::cerr<<"Chasing Sakura: "<<e.what()<<'\n';return 1;}
    return 0;
}
