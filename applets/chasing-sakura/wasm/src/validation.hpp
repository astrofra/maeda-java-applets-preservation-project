// Test serialization mirrors native-sdl2/tests/{reference,timing}.cpp.
// The shipping model and scheduler themselves are not duplicated.
extern "C" {
EMSCRIPTEN_KEEPALIVE void sakura_test_reset(){
    if(!app->manual)return;
    app->testNow=0;app->testCivil=1759320000000LL;
    app->reset(1234,0,app->testCivil);
}
EMSCRIPTEN_KEEPALIVE void sakura_test_event(double ns,int op,int x,int y){
    if(!app->manual)return;
    app->testNow=std::int64_t(ns);app->testCivil=1759320000000LL+app->testNow/1000000;
    auto& r=*app->runtime;
    if(op<=2)r.mouse(app->testNow,app->testCivil,x,y,op==1,false,op!=0);
    else if(op==3)r.suspend(app->testNow,app->testCivil);
    else if(op==4)r.resume(app->testNow);
    else if(op==5)r.restart(app->testNow,app->testCivil);
    else if(op==7)app->advance();
    else r.advance(app->testNow,app->testCivil);
    app->present(r.game);
}
EMSCRIPTEN_KEEPALIVE const char* sakura_test_timing(){
    if(!app->manual)return "";
    const auto& r=*app->runtime;const auto& g=r.game;std::ostringstream s;
    s<<r.clock.ticks<<','<<r.clock.discardedNanos<<','<<r.clock.millis()<<','<<r.clock.suspended()<<','<<g.state<<','<<g.nhit<<','<<g.levelc
     <<','<<g.nlives<<','<<g.totalscore<<','<<g.granularity<<','<<g.curt<<','<<g.lastupdatet<<','<<g.gamestartt<<','<<g.mbutton<<','<<g.mx<<','<<g.my;
    for(const auto* a:{&g.posarrx,&g.posarry,&g.posarrdeg})for(int v:*a)s<<','<<v;
    for(bool v:g.poshitp)s<<','<<v;
    s<<'\n';app->text=s.str();return app->text.c_str();
}
EMSCRIPTEN_KEEPALIVE void sakura_replay_start(){
    if(app->manual)app->replay.reset(new sakura::Game(app->assets,1234));
}
EMSCRIPTEN_KEEPALIVE const char* sakura_replay_tick(double sim,double civil,int x,int y,int down,int restart){
    if(!app->manual||!app->replay)return "";
    auto& g=*app->replay;g.mx=x;g.my=y;g.mbutton=down!=0;if(restart)g.restart();
    g.tick(std::int64_t(sim),std::int64_t(civil));app->present(g);
    std::ostringstream s;
    s<<g.state<<','<<g.nhit<<','<<g.levelc<<','<<g.nlives<<','<<g.totalscore<<','<<g.granularity<<','<<g.possz<<','<<g.catchrad
     <<','<<g.curt<<','<<g.lastupdatet<<','<<g.gamestartt<<','<<g.statecht<<','<<g.keyd<<','<<g.posc<<','<<g.statejustchangedp;
    for(const auto* a:{&g.posarrx,&g.posarry,&g.posarrdeg,&g.dx,&g.dy,&g.postargx,&g.postargy,&g.postargdeg})for(int v:*a)s<<','<<v;
    for(bool v:g.poshitp)s<<','<<v;
    for(bool v:g.posdonep)s<<','<<v;
    for(auto v:g.poshitt)s<<','<<v;
    s<<'\n';app->text=s.str();return app->text.c_str();
}
EMSCRIPTEN_KEEPALIVE const void* sakura_pcm(int note){return app->assets.notes.at(note).pcm.data();}
EMSCRIPTEN_KEEPALIVE int sakura_pcm_size(int note){return int(app->assets.notes.at(note).pcm.size()*sizeof(std::int16_t));}
}
