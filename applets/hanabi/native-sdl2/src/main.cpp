#define SDL_MAIN_HANDLED
#include <SDL.h>
#include "runtime.hpp"
#include <chrono>
#include <iostream>
#include <memory>
#include <stdexcept>
#include <string>

namespace {
struct SDLSession {
    SDLSession(){SDL_SetMainReady();if(SDL_Init(SDL_INIT_VIDEO|SDL_INIT_TIMER)!=0)throw std::runtime_error(SDL_GetError());}
    ~SDLSession(){SDL_Quit();}
};
void require(bool value,const char* what){if(!value)throw std::runtime_error(std::string(what)+": "+SDL_GetError());}
long long integer(const std::string& text){std::size_t end=0;long long n=std::stoll(text,&end);if(end!=text.size())throw std::runtime_error("Invalid integer: "+text);return n;}
}
int main(int argc,char** argv){
    try {
        std::string directory,screenshot;hanabi::Date fixedDate;bool fixed=false,smoke=false;
        std::uint64_t seed=std::uint64_t(std::chrono::system_clock::now().time_since_epoch().count());
        long long frameLimit=0;
        for(int i=1;i<argc;++i){
            std::string arg=argv[i];
            if(arg=="--help"){
                std::cout<<"Usage: ./run-cpp.sh [--date YYYY-MM-DD] [--seed INTEGER]\n"
                    "  --frames N          Exit after N presented frames\n"
                    "  --screenshot FILE   Save the final 400x420 frame as PPM\n"
                    "  --assets DIRECTORY  Override the adjacent assets directory\n"
                    "  --smoke-test        Exercise a real window and input, then exit\n"
                    "Click a day or hover the flame over it for half a second. Escape closes.\n";return 0;
            }
            if(arg=="--smoke-test"){smoke=true;continue;}
            if(i+1>=argc)throw std::runtime_error("Missing value for "+arg);
            std::string value=argv[++i];
            if(arg=="--date"){fixedDate=hanabi::Date::parse(value);fixed=true;}
            else if(arg=="--seed")seed=std::uint64_t(integer(value));
            else if(arg=="--frames"){frameLimit=integer(value);if(frameLimit<=0)throw std::runtime_error("--frames must be positive");}
            else if(arg=="--screenshot")screenshot=value;
            else if(arg=="--assets")directory=value;
            else throw std::runtime_error("Unknown option: "+arg);
        }
        SDLSession sdl;
        if(directory.empty()){
            std::unique_ptr<char,decltype(&SDL_free)> base(SDL_GetBasePath(),SDL_free);
            require(bool(base),"Application directory");directory=std::string(base.get())+"assets";
        }
        hanabi::Assets assets(directory);hanabi::Model model(assets,seed);hanabi::Runtime runtime(model);
        std::unique_ptr<SDL_Window,decltype(&SDL_DestroyWindow)> window(SDL_CreateWindow("Hanabi Calendar — John Maeda",
            SDL_WINDOWPOS_CENTERED,SDL_WINDOWPOS_CENTERED,400,420,SDL_WINDOW_SHOWN|SDL_WINDOW_ALLOW_HIGHDPI),SDL_DestroyWindow);
        require(bool(window),"Window");
        std::unique_ptr<SDL_Renderer,decltype(&SDL_DestroyRenderer)> renderer(SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_ACCELERATED),SDL_DestroyRenderer);
        if(!renderer)renderer.reset(SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_SOFTWARE));
        require(bool(renderer),"Renderer");require(SDL_RenderSetLogicalSize(renderer.get(),400,420)==0,"Logical size");
        SDL_SetHint(SDL_HINT_RENDER_SCALE_QUALITY,"0");
        std::unique_ptr<SDL_Texture,decltype(&SDL_DestroyTexture)> texture(SDL_CreateTexture(renderer.get(),SDL_PIXELFORMAT_ARGB8888,SDL_TEXTUREACCESS_STREAMING,400,420),SDL_DestroyTexture);
        require(bool(texture),"Texture");require(SDL_SetTextureBlendMode(texture.get(),SDL_BLENDMODE_NONE)==0,"Texture mode");
        const auto epoch=std::chrono::steady_clock::now();
        auto now=[&](){return std::int64_t(1+std::chrono::duration_cast<std::chrono::milliseconds>(std::chrono::steady_clock::now()-epoch).count());};
        auto date=[&](){return fixed?fixedDate:hanabi::Date::today();};
        runtime.resume(now(),date());bool quit=false,dirty=true;long long frames=0;int smokeStage=0;
        std::uint64_t pauseTicks=0;std::int64_t smokeDeadline=0;
        auto windowEvent=[&](Uint8 kind){SDL_Event e={};e.type=SDL_WINDOWEVENT;e.window.windowID=SDL_GetWindowID(window.get());e.window.event=kind;require(SDL_PushEvent(&e)==1,"Push event");};
        while(!quit){
            SDL_Event event;
            while(SDL_PollEvent(&event)){
                const std::int64_t t=now();const hanabi::Date d=date();
                if(event.type==SDL_QUIT)quit=true;
                else if(event.type==SDL_KEYDOWN&&event.key.keysym.sym==SDLK_ESCAPE)quit=true;
                else if(event.type==SDL_MOUSEMOTION)runtime.move(t,d,event.motion.x,event.motion.y);
                else if(event.type==SDL_MOUSEBUTTONDOWN&&event.button.button==SDL_BUTTON_LEFT)runtime.press(t,d,event.button.x,event.button.y);
                else if(event.type==SDL_MOUSEBUTTONUP&&event.button.button==SDL_BUTTON_LEFT)runtime.release(t,d,event.button.x,event.button.y);
                else if(event.type==SDL_WINDOWEVENT){
                    switch(event.window.event){
                    case SDL_WINDOWEVENT_CLOSE:quit=true;break;
                    case SDL_WINDOWEVENT_FOCUS_LOST:case SDL_WINDOWEVENT_LEAVE:runtime.clear(t,d);break;
                    case SDL_WINDOWEVENT_MINIMIZED:case SDL_WINDOWEVENT_HIDDEN:runtime.suspend(t,d);break;
                    case SDL_WINDOWEVENT_RESTORED:case SDL_WINDOWEVENT_SHOWN:runtime.resume(t,d);dirty=true;break;
                    case SDL_WINDOWEVENT_EXPOSED:dirty=true;break;
                    default:break;
                    }
                }
            }
            if(runtime.pulse(now(),date())>0)dirty=true;
            if(dirty&&runtime.clock.running){
                require(SDL_UpdateTexture(texture.get(),nullptr,model.frame.pixels.data(),400*sizeof(std::uint32_t))==0,"Upload frame");
                require(SDL_RenderClear(renderer.get())==0,"Clear renderer");
                require(SDL_RenderCopy(renderer.get(),texture.get(),nullptr,nullptr)==0,"Copy frame");SDL_RenderPresent(renderer.get());
                ++frames;dirty=false;if(frameLimit&&frames>=frameLimit)quit=true;
            }
            if(smoke){
                auto pushMouse=[&](Uint32 type,int x,int y){SDL_Event e={};e.type=type;e.button.windowID=SDL_GetWindowID(window.get());e.button.button=SDL_BUTTON_LEFT;e.button.x=x;e.button.y=y;require(SDL_PushEvent(&e)==1,"Push mouse");};
                const std::int64_t t=now();
                if(smokeStage==0&&t>=200){pushMouse(SDL_MOUSEBUTTONDOWN,296,372);pushMouse(SDL_MOUSEBUTTONUP,296,372);smokeStage=1;}
                else if(smokeStage==1&&t>=700){
                    require(model.ha[6]->birtht>0&&model.ha[6]->cury<356,"Click must ignite and animate Saturday");
                    pushMouse(SDL_MOUSEBUTTONDOWN,250,300);windowEvent(SDL_WINDOWEVENT_FOCUS_LOST);smokeStage=2;
                }else if(smokeStage==2){require(!model.mbutton,"Focus clears input");SDL_MinimizeWindow(window.get());smokeStage=3;}
                else if(smokeStage==3&&!runtime.clock.running){pauseTicks=runtime.clock.ticks;smokeDeadline=t+300;smokeStage=4;}
                else if(smokeStage==4&&t>=smokeDeadline){require(runtime.clock.ticks==pauseTicks,"Suspension executes no ticks");SDL_RestoreWindow(window.get());smokeStage=5;}
                else if(smokeStage==5&&runtime.clock.running){require(runtime.clock.ticks>pauseTicks,"Restore resumes");smokeDeadline=t+300;smokeStage=6;}
                else if(smokeStage==6&&t>=smokeDeadline){windowEvent(SDL_WINDOWEVENT_CLOSE);smokeStage=7;}
                if(t>10000)throw std::runtime_error("Smoke test timed out");
            }
            SDL_Delay(1);
        }
        if(!screenshot.empty())model.frame.savePpm(screenshot);
        if(smoke){require(smokeStage==7,"Smoke test completed");std::cout<<"PASS: visible SDL window, click/release, animation, focus clearing, suspension/resume, close; driver="<<SDL_GetCurrentVideoDriver()<<"\n";}
        if(smoke||frameLimit)std::cout<<"frames="<<frames<<" simulation_steps="<<runtime.clock.ticks<<" stall_rebases="<<runtime.clock.rebases<<" elapsed_ms="<<now()<<'\n';
        return 0;
    }catch(const std::exception& error){std::cerr<<"Hanabi: "<<error.what()<<'\n';return 1;}
}
