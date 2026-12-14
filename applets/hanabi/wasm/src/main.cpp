// Browser adapter; model, resources, rasterizer and fixed scheduler are shared with native.
#include "runtime.hpp"
#include <SDL.h>
#include <emscripten.h>
#include <emscripten/html5.h>
#include <cmath>
#include <fstream>
#include <memory>
#include <sstream>
#include <stdexcept>

namespace {
void check(bool ok,const char* operation) {
    if(!ok) throw std::runtime_error(std::string(operation)+": "+SDL_GetError());
}
EM_JS(void, reportError, (const char* message), {
    if (Module.onHanabiError) Module.onHanabiError(UTF8ToString(message));
});
EM_JS(int, civilDate, (), {
    const date = new Date();
    return date.getFullYear() * 10000 + (date.getMonth() + 1) * 100 + date.getDate();
});
hanabi::Date browserDate() {
    int date=civilDate(); return hanabi::Date(date/10000,(date/100)%100,date%100);
}
struct Application {
    std::unique_ptr<SDL_Window,decltype(&SDL_DestroyWindow)> window{nullptr,SDL_DestroyWindow};
    std::unique_ptr<SDL_Renderer,decltype(&SDL_DestroyRenderer)> renderer{nullptr,SDL_DestroyRenderer};
    std::unique_ptr<SDL_Texture,decltype(&SDL_DestroyTexture)> texture{nullptr,SDL_DestroyTexture};
    hanabi::Assets assets{"/assets"};
    std::unique_ptr<hanabi::Model> model;
    std::unique_ptr<hanabi::Runtime> runtime;
    const double origin=emscripten_get_now();
    bool manual=false,fixed=false;
    hanabi::Date selected;
    std::int64_t manualTime=1000;
    int frames=0,presses=0,releases=0;
    std::string text;

    Application(bool test,bool fixedDate,hanabi::Date date,std::uint64_t seed)
        :manual(test),fixed(fixedDate),selected(date) {
        SDL_SetMainReady();
        SDL_SetHint(SDL_HINT_EMSCRIPTEN_KEYBOARD_ELEMENT,"#canvas");
        SDL_SetHint(SDL_HINT_TOUCH_MOUSE_EVENTS,"1");
        check(SDL_Init(SDL_INIT_VIDEO|SDL_INIT_TIMER)==0,"SDL_Init");
        window.reset(SDL_CreateWindow("Calendar #4 \"Hanabi\"",0,0,400,420,0));
        check(bool(window),"SDL_CreateWindow");
        renderer.reset(SDL_CreateRenderer(window.get(),-1,SDL_RENDERER_SOFTWARE));
        check(bool(renderer),"SDL_CreateRenderer");
        check(SDL_RenderSetLogicalSize(renderer.get(),400,420)==0,"SDL_RenderSetLogicalSize");
        texture.reset(SDL_CreateTexture(renderer.get(),SDL_PIXELFORMAT_ARGB8888,SDL_TEXTUREACCESS_STREAMING,400,420));
        check(bool(texture),"SDL_CreateTexture");
        check(SDL_SetTextureBlendMode(texture.get(),SDL_BLENDMODE_NONE)==0,"SDL_SetTextureBlendMode");
        reset(seed,now(),true);
        present();
    }
    std::int64_t now() const {return manual?manualTime:1+std::int64_t(std::floor(emscripten_get_now()-origin));}
    hanabi::Date date() const {return fixed?selected:browserDate();}
    void reset(std::uint64_t seed,std::int64_t time,bool scheduled) {
        runtime.reset();model.reset(new hanabi::Model(assets,seed));runtime.reset(new hanabi::Runtime(*model));
        frames=presses=releases=0;manualTime=time;
        SDL_FlushEvents(SDL_FIRSTEVENT,SDL_LASTEVENT);
        if(scheduled) runtime->resume(time,date()); else model->step(time,date());
    }
    void present() {
        check(SDL_UpdateTexture(texture.get(),nullptr,model->frame.pixels.data(),400*sizeof(std::uint32_t))==0,"SDL_UpdateTexture");
        check(SDL_RenderClear(renderer.get())==0,"SDL_RenderClear");
        check(SDL_RenderCopy(renderer.get(),texture.get(),nullptr,nullptr)==0,"SDL_RenderCopy");
        SDL_RenderPresent(renderer.get());++frames;
    }
    void events() {
        SDL_Event event;
        while(SDL_PollEvent(&event)) {
            const auto time=now(); const auto today=date();
            if(event.type==SDL_MOUSEMOTION) runtime->move(time,today,event.motion.x,event.motion.y);
            else if(event.type==SDL_MOUSEBUTTONDOWN&&event.button.button==SDL_BUTTON_LEFT&&runtime->clock.running) {
                ++presses;runtime->press(time,today,event.button.x,event.button.y);
            } else if(event.type==SDL_MOUSEBUTTONUP&&event.button.button==SDL_BUTTON_LEFT&&runtime->clock.running) {
                ++releases;runtime->release(time,today,event.button.x,event.button.y);
                // Touch has no hovering cursor once the finger is lifted.
                if(event.button.which==SDL_TOUCH_MOUSEID) runtime->clear(time,today);
            } else if(event.type==SDL_WINDOWEVENT&&(event.window.event==SDL_WINDOWEVENT_FOCUS_LOST||event.window.event==SDL_WINDOWEVENT_LEAVE)) {
                runtime->clear(time,today);
            }
        }
    }
};
std::unique_ptr<Application> app;
void tick() {
    try {
        app->events();
        if(!app->manual&&app->runtime->pulse(app->now(),app->date())>0) app->present();
    } catch(const std::exception& error) {emscripten_cancel_main_loop();reportError(error.what());}
}
}
extern "C" {
// Visibility and focus enter the same runtime as the desktop adapter.
EMSCRIPTEN_KEEPALIVE void hanabi_visibility(int hidden) {
    if(!app) return;
    if(hidden) app->runtime->suspend(app->now(),app->date());
    else {app->runtime->resume(app->now(),app->date());app->present();}
    SDL_FlushEvents(SDL_MOUSEMOTION,SDL_MOUSEBUTTONUP);
}
EMSCRIPTEN_KEEPALIVE void hanabi_blur() {
    if(!app) return;
    app->runtime->clear(app->now(),app->date());
    SDL_FlushEvents(SDL_MOUSEMOTION,SDL_MOUSEBUTTONUP);
}
EMSCRIPTEN_KEEPALIVE const char* hanabi_trace() {
    if(!app) return "";
    app->text=app->model->trace();return app->text.c_str();
}
EMSCRIPTEN_KEEPALIVE double hanabi_value(int field,int index) {
    if(!app) return -1;
    switch(field) {
    case 0:return app->frames;
    case 1:return double(app->runtime->clock.ticks);
    case 2:return double(app->runtime->clock.rebases);
    case 3:return app->model->mx;
    case 4:return app->model->my;
    case 5:return app->model->mbutton;
    case 6:return app->presses;
    case 7:return app->releases;
    case 8:return app->runtime->clock.running;
    case 9:return civilDate();
    case 10:return double(app->now());
    case 11:return index>=0&&index<7?double(app->model->ha[index]->birtht):-1;
    case 12:return index>=0&&index<7?double(app->model->ha[index]->flamet):-1;
    default:return -1;
    }
}
// Controlled fixtures operate on the shipped model/runtime, only in explicit --test mode.
EMSCRIPTEN_KEEPALIVE const char* hanabi_test_command(const char* command) {
    if(!app||!app->manual) return "";
    try {
        std::istringstream row(command);std::string op;row>>op;app->text.clear();
        if(op=="RESET"||op=="RUNTIME") {
            std::uint64_t seed;std::string date;std::int64_t time=1000;row>>seed>>date;
            if(op=="RUNTIME") row>>time;
            app->selected=hanabi::Date::parse(date);app->fixed=true;app->reset(seed,time,op=="RUNTIME");
        } else if(op=="DATE") {std::string date;row>>date;app->selected=hanabi::Date::parse(date);}
        else if(op=="CLEAR") app->model->clearInput();
        else if(op=="MOVE") {int held;row>>app->model->mx>>app->model->my>>held;app->model->mbutton=held!=0;}
        else if(op=="MARK"||op=="CLOCKMARK") {
            std::string name,capture;row>>name;std::ostringstream out;out<<name<<' ';
            if(op=="CLOCKMARK") out<<app->runtime->clock.ticks<<' '<<app->runtime->clock.rebases<<' ';
            out<<app->model->trace();app->text=out.str();
            if(row>>capture) app->present();
        } else if(op=="PRESENT") app->present();
        else {
            std::int64_t t;row>>t;app->manualTime=t;const auto date=app->date();
            if(op=="STEP") app->model->step(t,date);
            else if(op=="IGNITE") {int i;row>>i;app->model->ha.at(i)->ignite(t);}
            else if(op=="CLICK") app->model->pointerPressed(t);
            else if(op=="PULSE") app->runtime->pulse(t,date);
            else if(op=="SUSPEND") app->runtime->suspend(t,date);
            else if(op=="RESUME") app->runtime->resume(t,date);
            else if(op=="FOCUS") app->runtime->clear(t,date);
            else if(op=="POLL") app->events();
            else if(op=="MOTION"||op=="PRESS"||op=="RELEASE") {
                int x,y;row>>x>>y;
                if(op=="MOTION") app->runtime->move(t,date,x,y);
                else if(op=="PRESS") app->runtime->press(t,date,x,y);
                else app->runtime->release(t,date,x,y);
            } else throw std::runtime_error("Unknown test command: "+op);
        }
    } catch(const std::exception& error) {reportError(error.what());app->text="ERROR";}
    return app->text.c_str();
}
EMSCRIPTEN_KEEPALIVE void hanabi_test_assets() {
    if(!app||!app->manual) return;
    for(int i=0;i<15;++i) {
        const hanabi::Image* image=i<12?&app->assets.months[i]:i==12?&app->assets.maeda:i==13?&app->assets.shiseido:&app->assets.numerals;
        const std::string name=i<12?"m"+std::to_string(i):i==12?"maeda":i==13?"shiseido":"numerals";
        std::ofstream out(("/"+name+".rgba").c_str(),std::ios::binary);
        for(std::uint32_t p:image->pixels) {const char bytes[]={char(p>>16),char(p>>8),char(p),char(p>>24)};out.write(bytes,4);}
    }
}
}
int main(int argc,char** argv) {
    try {
        bool test=false,fixed=false;hanabi::Date date;
        std::uint64_t seed=std::uint64_t(emscripten_date_now());
        for(int i=1;i<argc;++i) {
            const std::string arg=argv[i];
            if(arg=="--test") test=true;
            else if(arg=="--date"&&i+1<argc) {date=hanabi::Date::parse(argv[++i]);fixed=true;}
            else if(arg=="--seed"&&i+1<argc) {std::string value=argv[++i];std::size_t end;seed=std::uint64_t(std::stoll(value,&end));if(end!=value.size())throw std::runtime_error("Invalid seed");}
            else throw std::runtime_error("Invalid Hanabi argument");
        }
        app.reset(new Application(test,fixed,date,seed));
        emscripten_set_main_loop(tick,0,false);
        return 0;
    } catch(const std::exception& error) {reportError(error.what());return 1;}
}
