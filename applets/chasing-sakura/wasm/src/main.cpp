// Browser host; model, clock, rasterizer, image/AU decoder and mixer are shared.
#include "runtime.hpp"
#include "audio.hpp"
#include <emscripten.h>
#include <emscripten/html5.h>
#include <cmath>
#include <memory>
#include <sstream>
#include <stdexcept>

namespace {
void check(bool ok,const char* operation){
    if(!ok)throw std::runtime_error(std::string(operation)+": "+SDL_GetError());
}
EM_JS(void,reportError,(const char* message),{
    if(Module.onSakuraError)Module.onSakuraError(UTF8ToString(message));
});
struct Application {
    sakura::Assets assets{"/assets"};
    // WebAudio ScriptProcessor requires 256..16384; native retains its 128 default.
    sakura::Audio audio{assets,1024};
    std::unique_ptr<sakura::Runtime> runtime;
    std::unique_ptr<SDL_Window,decltype(&SDL_DestroyWindow)> window{nullptr,SDL_DestroyWindow};
    std::unique_ptr<SDL_Renderer,decltype(&SDL_DestroyRenderer)> renderer{nullptr,SDL_DestroyRenderer};
    std::unique_ptr<SDL_Texture,decltype(&SDL_DestroyTexture)> texture{nullptr,SDL_DestroyTexture};
    bool manual=false,canvasPress=false;
    int frames=0,presses=0,releases=0;
    std::int64_t testNow=0,testCivil=1759320000000LL;
    std::unique_ptr<sakura::Game> replay;
    std::string text;

    explicit Application(bool test):manual(test){
        SDL_SetMainReady();
        SDL_SetHint(SDL_HINT_EMSCRIPTEN_KEYBOARD_ELEMENT,"#canvas");
        SDL_SetHint(SDL_HINT_TOUCH_MOUSE_EVENTS,"1");
        SDL_SetHint(SDL_HINT_RENDER_SCALE_QUALITY,"0");
        check(SDL_Init(SDL_INIT_VIDEO|SDL_INIT_TIMER)==0,"SDL_Init");
        window.reset(SDL_CreateWindow("oikake zakura",0,0,300,400,0));
        check(bool(window),"SDL_CreateWindow");
        renderer.reset(SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_SOFTWARE));
        check(bool(renderer),"SDL_CreateRenderer");
        check(SDL_RenderSetLogicalSize(renderer.get(),300,400)==0,"Logical size");
        texture.reset(SDL_CreateTexture(renderer.get(),SDL_PIXELFORMAT_ARGB8888,
            SDL_TEXTUREACCESS_STREAMING,300,400));
        check(bool(texture),"SDL_CreateTexture");
        check(SDL_SetTextureBlendMode(texture.get(),SDL_BLENDMODE_NONE)==0,"Texture blend");
        reset(test?1234:std::uint64_t(civil()),now(),civil());
        present(runtime->game);
    }
    std::int64_t now()const{return manual?testNow:std::int64_t(emscripten_get_now()*1000000.0);}
    std::int64_t civil()const{return manual?testCivil:std::int64_t(emscripten_date_now());}
    void reset(std::uint64_t seed,std::int64_t ns,std::int64_t ms){
        audio.stop();replay.reset();runtime.reset(new sakura::Runtime(assets,seed,ns,ms));
        runtime->playNote=[this](int note){audio.play(note);};
        runtime->stopAudio=[this](){audio.stop();};
        frames=presses=releases=0;canvasPress=false;
        SDL_FlushEvents(SDL_FIRSTEVENT,SDL_LASTEVENT);
    }
    void present(const sakura::Game& g){
        check(SDL_UpdateTexture(texture.get(),nullptr,g.display.pixels.data(),300*sizeof(std::uint32_t))==0,"SDL_UpdateTexture");
        check(SDL_RenderClear(renderer.get())==0,"SDL_RenderClear");
        check(SDL_RenderCopy(renderer.get(),texture.get(),nullptr,nullptr)==0,"SDL_RenderCopy");
        SDL_RenderPresent(renderer.get());++frames;
    }
    void events(std::int64_t ns,std::int64_t ms){
        SDL_Event e;
        while(SDL_PollEvent(&e)){
            switch(e.type){
            case SDL_MOUSEMOTION:
                runtime->mouse(ns,ms,e.motion.x,e.motion.y,canvasPress,canvasPress,false);break;
            case SDL_MOUSEBUTTONDOWN:
                if(runtime->clock.suspended())break;
                canvasPress=true;++presses;
                runtime->mouse(ns,ms,e.button.x,e.button.y,true,false,true);break;
            case SDL_MOUSEBUTTONUP:
                if(!canvasPress)break; // SDL listens to document releases, including HTML controls.
                canvasPress=false;++releases;
                runtime->mouse(ns,ms,e.button.x,e.button.y,false,false,true);break;
            case SDL_KEYDOWN:
                if(e.key.repeat)break;
                if(e.key.keysym.sym==SDLK_n)runtime->restart(ns,ms);
                if(e.key.keysym.sym==SDLK_s){audio.open();runtime->sound(ns,ms);}
                break;
            case SDL_WINDOWEVENT:
                if(e.window.event==SDL_WINDOWEVENT_LEAVE)runtime->mouseExit(ns,ms);
                if(e.window.event==SDL_WINDOWEVENT_FOCUS_LOST){canvasPress=false;runtime->game.releaseInput();}
                break;
            default:break;
            }
        }
    }
    void advance(){
        const auto ns=now(),ms=civil();events(ns,ms);runtime->advance(ns,ms);
        if(!runtime->clock.suspended())present(runtime->game);
    }
};
std::unique_ptr<Application> app;
void frame(){
    try{if(app&&!app->manual)app->advance();}
    catch(const std::exception& e){emscripten_cancel_main_loop();reportError(e.what());}
}
}
extern "C" {
EMSCRIPTEN_KEEPALIVE void sakura_restart(){if(app)app->runtime->restart(app->now(),app->civil());}
EMSCRIPTEN_KEEPALIVE void sakura_sound(){
    if(app){app->audio.open();app->runtime->sound(app->now(),app->civil());}
}
EMSCRIPTEN_KEEPALIVE void sakura_suspend(int suspended){
    if(!app)return;
    if(suspended){app->canvasPress=false;app->runtime->suspend(app->now(),app->civil());}
    else app->runtime->resume(app->now());
    SDL_FlushEvents(SDL_FIRSTEVENT,SDL_LASTEVENT);
}
// Diagnostics have no visible UI. Mutating test exports require explicit ?test=1.
EMSCRIPTEN_KEEPALIVE const char* sakura_status(){
    const auto& g=app->runtime->game;const auto& c=app->runtime->clock;
    std::ostringstream s;
    s<<"{\"state\":"<<g.state<<",\"hits\":"<<g.nhit<<",\"ticks\":"<<c.ticks
     <<",\"time\":"<<c.millis()<<",\"suspended\":"<<c.suspended()<<",\"down\":"<<g.mbutton
     <<",\"x\":"<<g.mx<<",\"y\":"<<g.my<<",\"presses\":"<<app->presses<<",\"releases\":"<<app->releases
     <<",\"frames\":"<<app->frames<<",\"sound\":"<<g.soundp<<",\"audioCallbacks\":"<<app->audio.callbacks.load()
     <<",\"nonSilentCallbacks\":"<<app->audio.nonSilentCallbacks.load()<<",\"clock\":\""<<g.timestr<<"\"}";
    app->text=s.str();return app->text.c_str();
}
}
#include "validation.hpp"
int main(int argc,char** argv){
    try{
        app.reset(new Application(argc>1&&std::string(argv[1])=="--test"));
        emscripten_set_main_loop(frame,0,false);return 0;
    }catch(const std::exception& e){reportError(e.what());return 1;}
}
