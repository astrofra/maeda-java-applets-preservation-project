#include "game.hpp"
#include <cmath>
#include <ctime>
#include <sstream>
#include <iomanip>
#include <stdexcept>
namespace sakura {
namespace { const double pi=3.14159265358979323846; }
    void Game::drawrotrect(Graphics& g, int x, int y, int sz, int deg) {
        int n = deg;
        if (n < 0) {
            n += 360;
        }
        if (n > 360) {
            n -= 360;
        }
        int i = 0;
        while (i < 4) {
            xs[i] = qsx[n][i] * sz / 100 + x;
            ys[i] = qsy[n][i] * sz / 100 + y;
            ++i;
        }
        g.fillPolygon(xs.data(), ys.data(), 4);
    }

    void Game::drawpets(Graphics& g, int /*sz*/) {
        std::int64_t dt;
        std::int64_t gamedt = curt - gamestartt;
        bool hitp = false;
        std::int64_t stepdt = curt - lastupdatet;
        float sc = (float)stepdt / 100.0f;
        int i = 0;
        while (i < maxspeed * 2 + 2) {
            std::int64_t sp = i - maxspeed;
            dxtable[i] = (int)(sp * stepdt / 100L);
            dytable[i] = (int)(sp * stepdt / 100L);
            ++i;
        }
        i = 0;
        while (i < 120) {
            if (poshitp[i]) {
                dt = curt - poshitt[i];
                if (dt < 500L) {
                    backimg.setColor(blend(poshitcol[i], curscol, (float)dt / 500.0f));
                    drawrotrect(backimg, posarrx[i], posarry[i], possz, posarrdeg[i]);
                    posdonep[i] = false;
                } else if (!posdonep[i]) {
                    backimg.setColor(poshitcol[i]);
                    drawrotrect(backimg, posarrx[i], posarry[i], possz, posarrdeg[i]);
                    posdonep[i] = true;
                }
            } else {
                posarrdeg[i] = (posarrdeg[i] + 4) % 360;
                int px = posarrx[i];
                int py = posarry[i];
                if ((px += (int)((float)dx[i] * sc)) < 0) {
                    px += cbw;
                }
                if (px > cbw) {
                    px -= cbw;
                }
                if ((py += (int)((float)dy[i] * sc)) < 0) {
                    py += cbh;
                }
                if (py > cbh) {
                    py -= cbh;
                }
                if (stepdt >= 100L) {
                    posarrx[i] = px;
                    posarry[i] = py;
                }
                if (px > mx - catchrad && px < mx + catchrad && py > my - catchrad && py < my + catchrad) {
                    poshitp[i] = true;
                    poshitt[i] = curt;
                    ++nhit;
                    posarrx[i] = px;
                    posarry[i] = py;
                    hitp = true;
                    sndplay2(sakurasong[keyd++]);
                    if (keyd >= sakurasonglen) {
                        keyd = 0;
                    }
                    if (nigorop) {
                        poshitcol[i] = babyblue;
                        backimg.setColor(poshitcol[i]);
                    } else {
                        poshitcol[i] = blend(babyblue, pinks[i % 24], 0.66f);
                        backimg.setColor(poshitcol[i]);
                    }
                    drawrotrect(backimg, posarrx[i], posarry[i], possz, posarrdeg[i]);
                }
                g.setColor(pinks[i % 24]);
                drawrotrect(g, px, py, possz, posarrdeg[i]);
            }
            ++i;
        }
        if (stepdt >= 100L) {
            lastupdatet = curt;
        }
        if (hitp) {
            g.setColor(colors::white);
            drawrotrect(g, mx, my, possz, (int)(curt % 1000L * 360L / 1000L));
        } else {
            g.setColor(curscol);
            drawrotrect(g, mx, my, possz, (int)(curt % 1000L * 360L / 1000L));
        }
        g.setColor(colors::yellow);
        dt = curt - gamestartt;
        g.fillRect(scoreindx, scoreindy, 72 * nhit / 120, 8);
        if (dt < 500L) {
            g.setColor(blend(babyblue, colors::red, 1.0f - (float)dt / 500.0f));
            g.drawRect(scoreindx, scoreindy, 72, 8);
        } else {
            g.setColor(colors::red);
            g.drawRect(scoreindx, scoreindy, 72, 8);
        }
        int x = cbw - 90 + (int)(72L * gamedt / 60000L);
        zdraws(g, std::to_string(60L - gamedt / 1000L), x + 3, scoreindtexty, 2);
        g.drawLine(x, 10, x, 32);
    }

    void Game::buildpetalrot(int x0, int y0, int sz, int deg) {
        double shift = (double)deg * pi / 180.0;
        catchrad = (int)((double)(sz + 1) * 1.41 * 0.8 + 0.5);
        if (catchrad < 1) {
            catchrad = 1;
        }
        if (possz < 1) {
            possz = 0;
        }
        possz = (sz *= 2) + 2;
        int i = 0;
        while (i < 35) {
            if (sakurarr[i] == 1) {
                int xn = (int)(srs[i] * (float)std::cos(sang[i] + shift) * (float)sz + 0.5f);
                int yn = (int)(srs[i] * (float)std::sin(sang[i] + shift) * (float)sz + 0.5f);
                posarrx[posc] = xn + x0;
                posarry[posc] = yn + y0;
                poshitp[posc] = false;
                posarrdeg[posc++] = deg;
            }
            ++i;
        }
    }

    void Game::drawpetals(Graphics& g) {
        int i = 0;
        while (i < 120) {
            g.setColor(pinks[i % 24]);
            drawrotrect(g, posarrx[i], posarry[i], possz, posarrdeg[i]);
            ++i;
        }
    }

    void Game::buildbackimsetup() {
        int n = cbw / 2 / granularity + 1;
        int div = cbh / 2 / granularity + 1;
        n = cbh / 2 / (div * 2);
        int startr = div + (n - 1) * div * 2;
        backrads = std::vector<int>(n);
        backcols = std::vector<Color>(n);
        int j = n - 1;
        while (j >= 0) {
            backcols[j] = webcol[webblues[j % webblues.size()]];
            backrads[j] = startr;
            startr -= div * 2;
            --j;
        }
        backcols[0] = babyblue;
    }

    void Game::renderbackim(Graphics& g) {
        buildbackimsetup();
        int n = backrads.size();
        g.setColor(babyblue);
        g.fillRect(0, 0, cbw, cbh);
        int j = n - 1;
        while (j >= 0) {
            g.setColor(backcols[j]);
            int startr = backrads[j];
            g.fillOval(cbx - startr, cby - startr, startr * 2, startr * 2);
            --j;
        }
        g.drawImage(jmim, cbw - 16, cbh - 56);
        backimcpg.drawImage(backimg, 0, 0);
    }

    void Game::statechange(int st) {
        statecht = curt;
        state = st;
        statejustchangedp = true;
        lastupdatet = curt;
    }

    void Game::buildpetalpositions(int cbx, int cby, int sz, float radoff) {
        int i = 0;
        while (i < 5) {
            // Math.cos promotes Java float arguments to double before evaluation.
            int deg = 360 * i / 5 + (int)(45.0 * std::cos(double(radoff)));
            buildpetalrot(cbx, cby, sz, deg %= 360);
            ++i;
        }
    }

    void Game::warppetals(Graphics& g, std::int64_t dt, std::int64_t warpdt) {
        dt = warpdt - dt;
        std::int64_t val1 = dt * dt;
        std::int64_t val2 = warpdt * warpdt;
        float sc = 1.0f - (float)(dt * dt) / (float)(warpdt * warpdt);
        int i = 0;
        while (i < 120) {
            g.setColor(blend(postargcol[i], posarrcol[i], sc));
            drawrotrect(g, posarrx[i] + (int)((std::int64_t)(-posarrx[i] + postargx[i]) * val1 / val2), posarry[i] + (int)((std::int64_t)(-posarry[i] + postargy[i]) * val1 / val2), possz, posarrdeg[i] + (int)((std::int64_t)(-posarrdeg[i] + postargdeg[i]) * val1 / val2));
            ++i;
        }
    }

    void Game::setscore(int newscore) {
        totalscore = newscore;
        scorestr = std::to_string(totalscore) + " L" + std::to_string(levelc);
        scoreposx = scoreindx - scorestr.size() * 12 - 5;
    }

    void Game::drawscore(Graphics& g) {
        g.setColor(colors::red);
        zdraws(g, scorestr, scoreposx, scoreindtexty, 2);
    }

    void Game::drawlives(Graphics& g) {
        std::string s = std::to_string(nlives) + " MORE";
        g.setColor(colors::green);
        zdraws(g, s, scoreindx + 8, scoreindtexty, 2);
    }

    void Game::zdraws(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            zdrawc(g, x + 6 * b * i, y, s[i], b);
            ++i;
        }
    }

    void Game::zdraws2(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            zdrawc2(g, x + 6 * b * i, y, s[i], b);
            ++i;
        }
    }

    void Game::zdrawsV(Graphics& g, std::string s, int x, int y, int b) {
        int len = s.size();
        int i = 0;
        while (i < len) {
            zdrawcV(g, x, y - 6 * b * i, s[i], b);
            ++i;
        }
    }

    void Game::zdrawc(Graphics& g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (ff[s] == 1) {
                    g.drawLine(xx, yy, xx + 1, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    void Game::zdrawc2(Graphics& g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            int xx = x;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy);
                }
                xx += b;
                ++s;
                ++i;
            }
            yy += b;
            ss += 215;
            ++j;
        }
    }

    void Game::zdrawcV(Graphics& g, int x, int y, char c, int b) {
        int s;
        int ss = s = (c - 48) * 5;
        int xx = x;
        int yy = y;
        if (c < '0' || c > 'Z') {
            return;
        }
        int j = 0;
        while (j < 7) {
            yy = y;
            s = ss;
            int i = 0;
            while (i < 5) {
                if (ff[s] == 1) {
                    g.drawLine(xx, yy, xx, yy - 1);
                }
                yy -= b;
                ++s;
                ++i;
            }
            xx += b;
            ss += 215;
            ++j;
        }
    }

Game::Game(const Assets& a,std::uint64_t seed):assets(a),ran(seed),shisim(65,12),jmim(10,52) {
    const int levels[]={255,206,156,99,49,0};
    int k=0;
    for(int r:levels)for(int g:levels)for(int b:levels)
        webcol[k++]=0xff000000u|(std::uint32_t(r)<<16)|(std::uint32_t(g)<<8)|b;
    dkbabyblue=webcol[176];ltbabyblue=webcol[78];babyblue=webcol[162];curscol=webcol[11];
    for(int i=0;i<24;++i)pinks[i]=webcol[webpinks[i%webpinks.size()]];
    const double angles[]={0.7853981633974483,2.356194490192345,3.9269908169872414,5.497787143782138};
    double radius=std::sqrt(2.0)*50;
    for(int i=0;i<360;++i){double off=pi*2*double(i)/360.0;
        for(int j=0;j<4;++j){double a0=off+angles[j];qsx[i][j]=int(0.5+radius*std::cos(a0));qsy[i][j]=int(0.5+radius*std::sin(a0));}}
    double x=-2,y=2;
    for(int i=0;i<35;++i){if(sakurarr[i]){srs[i]=float(std::sqrt(x*x+y*y));sang[i]=std::atan2(y,x);}
        x+=1;if((i+1)%5==0){y+=1;x=-2;}}
    const std::string melody="c1 c1 d1 c1 c1 d1 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 d1 d1# d1 c1 d1 c1 g0# g0 d0# g0 g0# g0 g0 d0# d0 c1 c1 d1 c1 c1 d1 d0 d0# g0 g0# c1 d1 c1 g0# g0";
    const int notes[]={0,2,3,5,7,8,10};
    std::istringstream input(melody);std::string token;
    while(input>>token)sakurasong.push_back(notes[token[0]-'a']+(token[1]-'0')*12+(token.size()>2?1:0)+3);
    sakurasonglen=int(sakurasong.size());
    for(std::uint32_t pixel:assets.font.pixels)ff.push_back((pixel&255u)?1:0);
    for(int yy=0;yy<12;++yy)for(int xx=0;xx<65;++xx){
        float value=float(assets.shiseido.pixels[yy*65+xx]&255u)/255.0f;
        shisim.setColor(blend(colors::white,babyblue,value));shisim.pixel(xx,yy);}
    jmim.setColor(babyblue);jmim.fillRect(0,0,10,52);
    jmim.setColor(blend(colors::white,babyblue,0.33f));
    for(int yy=0;yy<10;++yy)for(int xx=0;xx<52;++xx)
        if(assets.signature.pixels[yy*52+xx]&255u)jmim.pixel(10-yy,xx);
}
void Game::dolevelinits(){
    maxspeed=levelc<5?10:10+int(float(levelc+1-5)*1.5f+0.5f);
    dxtable.resize(maxspeed*2+2);dytable.resize(maxspeed*2+2);
    int lospd=int(float(maxspeed)*0.25f+0.5f);
    for(int i=0;i<120;++i){
        // Sequence explicitly: C++11 does not specify operand evaluation order.
        float magnitude=ran.nextFloat();float sign=ran.nextFloat();
        dx[i]=int(magnitude*float(maxspeed-1-lospd)+1.0f+float(lospd))*(sign>0.5f?1:-1);
        magnitude=ran.nextFloat();sign=ran.nextFloat();
        dy[i]=int(magnitude*float(maxspeed-1-lospd)+1.0f+float(lospd))*(sign>0.5f?1:-1);
    }
}
void Game::buildtimestr(){
    std::time_t seconds=static_cast<std::time_t>(civilMillis/1000);std::tm local{};
#ifdef _WIN32
    localtime_s(&local,&seconds);
#else
    localtime_r(&seconds,&local);
#endif
    int hour=local.tm_hour;if(hour>12)hour-=12;if(hour==0)hour=12;
    char separator=local.tm_sec%2==0?':':' ';
    std::ostringstream out;out<<std::setw(2)<<hour<<separator<<std::setfill('0')<<std::setw(2)<<local.tm_min<<separator<<std::setw(2)<<local.tm_sec;
    timestr=out.str();curt=simulationMillis;
}
void Game::tick(std::int64_t simulated,std::int64_t civil){
    simulationMillis=simulated;civilMillis=civil;notesToPlay.clear();
    Graphics& g=im;
    // The original radoff intentionally observes the preceding update's curt.
    float radoff=float(std::cos(double(curt%3000)*pi/3000.0));
    int sz=cbw/granularity/2+1,ow=50,oh=21;if(sz<1)sz=1;
    curt=simulationMillis;buildtimestr();
    if(!initialized){initialized=true;renderbackim(backimg);scoreindx=cbw-90;scoreindy=10;scoreindtexty=24;}
    g.drawImage(backimg,0,0);g.drawImage(shisim,8,9);
    posc=0;
    std::int64_t warpdt=1000;
    int dist=cbh/2+possz*4;
        switch (state) {
            case 5: {
                std::int64_t dt = curt - statecht;
                if (statejustchangedp) {
                    statejustchangedp = false;
                    int i = 0;
                    while (i < 120) {
                        postargx[i] = posarrx[i];
                        postargy[i] = posarry[i];
                        postargdeg[i] = posarrdeg[i];
                        double th = std::atan2(posarry[i] - cby, posarrx[i] - cbx);
                        posarrx[i] = cbx + (int)((double)dist * std::cos(th));
                        posarry[i] = cby + (int)((double)dist * std::sin(th));
                        posarrdeg[i] = 0;
                        posarrcol[i] = poshitcol[i];
                        postargcol[i] = pinks[i % 24];
                        ++i;
                    }
                    backimg.drawImage(backimcpg, 0, 0);
                }
                if (dt < warpdt) {
                    std::int64_t warpdt2 = warpdt / 2L;
                    if (dt < warpdt2) {
                        std::int64_t dt2 = warpdt2 - dt;
                        float sc = 1.0f - (float)(dt2 * dt2) / (float)(warpdt2 * warpdt2);
                        int startr = (int)((float)backrads[backrads.size() - 1] * sc + 0.5f);
                        backimg.setColor(babyblue);
                        backimg.fillOval(cbx - startr, cby - startr, startr * 2, startr * 2);
                    } else {
                        backimg.setColor(babyblue);
                        int startr = backrads[backrads.size() - 1];
                        backimg.fillOval(cbx - startr, cby - startr, startr * 2, startr * 2);
                    }
                    warppetals(g, dt, warpdt);
                } else {
                    drawpetals(g);
                    granularity += winstep;
                    renderbackim(backimg);
                    statechange(4);
                }
                drawscore(g);
                break;
            }
            case 4: {
                std::int64_t dt = curt - statecht;
                if (statejustchangedp) {
                    statejustchangedp = false;
                    int i = 0;
                    while (i < 120) {
                        postargx[i] = posarrx[i];
                        postargy[i] = posarry[i];
                        postargdeg[i] = posarrdeg[i];
                        posarrcol[i] = poshitp[i] ? poshitcol[i] : pinks[i % 24];
                        postargcol[i] = pinks[i % 24];
                        ++i;
                    }
                    buildpetalpositions(cbx, cby, sz, (float)(std::cos((statecht + warpdt) % 3000L) * pi / 3000.0));
                    backimg.drawImage(backimcpg, 0, 0);
                }
                if (dt < warpdt) {
                    warppetals(g, dt, warpdt);
                } else if (nlives == 0) {
                    statechange(3);
                } else {
                    drawpetals(g);
                    statechange(2);
                }
                drawscore(g);
                break;
            }
            case 1: {
                drawpets(g, sz);
                statejustchangedp = false;
                if (nhit == 120) {
                    statechange(5);
                    thisscore = 60 - (int)((curt - gamestartt) / 1000L);
                    ++levelc;
                    setscore(totalscore + thisscore);
                } else if (curt - gamestartt >= 60000L) {
                    --nlives;
                    backimg.drawImage(backimcpg, 0, 0);
                    statechange(4);
                }
                drawscore(g);
                break;
            }
            case 0: {
                statejustchangedp = false;
                buildpetalpositions(cbx, cby, sz, radoff);
                drawpetals(g);
                float amt = (float)(curt % 1000L) / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(dkbabyblue);
                } else {
                    g.setColor(babyblue);
                }
                butr.x = 13;
                butr.y = cbh - oh - 10;
                butr.width = ow;
                butr.height = oh - 1;
                g.fillRoundRect(butr.x, butr.y, butr.width, butr.height, 8, 8);
                if (butr.contains(mx, my)) {
                    if (nigorop) {
                        g.setColor(colors::white);
                    } else {
                        g.setColor(colors::red);
                    }
                    g.drawRoundRect(butr.x, butr.y, butr.width - 1, butr.height - 1, 8, 8);
                    if (mbutton) {
                        statechange(1);
                        nhit = 0;
                        gamestartt = curt;
                        levelc = 1;
                        setscore(0);
                        nlives = 3;
                        dolevelinits();
                    }
                } else {
                    g.setColor(colors::white);
                }
                zdraws2(g, "START", butr.x + 11, butr.y + 6, 1);
                break;
            }
            case 2: {
                statejustchangedp = false;
                buildpetalpositions(cbx, cby, sz, radoff);
                drawpetals(g);
                float amt = (float)(curt % 1000L) / 1000.0f;
                if (amt > 0.3f) {
                    g.setColor(dkbabyblue);
                } else {
                    g.setColor(babyblue);
                }
                g.fillRoundRect(butr.x, butr.y, butr.width, butr.height, 8, 8);
                if (butr.contains(mx, my)) {
                    if (nigorop) {
                        g.setColor(colors::white);
                    } else {
                        g.setColor(colors::red);
                    }
                    g.drawRoundRect(butr.x, butr.y, butr.width - 1, butr.height - 1, 8, 8);
                    if (mbutton) {
                        nhit = 0;
                        dolevelinits();
                        statechange(1);
                        gamestartt = curt;
                    }
                } else {
                    g.setColor(colors::white);
                }
                zdraws2(g, "CONT", butr.x + 11 + 2, butr.y + 6, 1);
                if (levelc > 1) {
                    drawscore(g);
                }
                drawlives(g);
                break;
            }
            case 3: {
                statejustchangedp = false;
                buildpetalpositions(cbx, cby, sz, radoff);
                drawpetals(g);
                drawscore(g);
                g.setColor(colors::red);
                if (curt % 1000L <= 300L) break;
                zdraws(g, "GAME OVER", cbx - 55 + 2, cby - 5, 2);
                break;
            }
        }
    if(state==0||state==2||state==5||state==4){g.setColor(colors::white);zdrawsV(g,timestr,cbw-40,cbh/2,4);}
    g.setColor(colors::darkGray);g.drawRect(0,0,cbw-1,cbh-1);
    if(newsoundp){
        newsoundp=false;
        if(soundp){sndloadedp=true;songf.fill(false);t_song=curt;}
        else{display.setColor(colors::white);display.fillRect(0,0,cbw,cbh);return;}
    }
    if(t_song!=-1){
        std::int64_t dt=curt-t_song;
        if(dt<1500){int n=int(dt/500);const int jingle[]={13,9,8};
            if(!songf[n]&&soundp){notesToPlay.push_back(jingle[n]);songf[n]=true;}}
        else t_song=-1;
    }
    if(restartp){state=0;totalscore=0;thisscore=0;levelc=1;restartp=false;nlives=maxlives;renderbackim(backimg);}
    display.drawImage(im,0,0);
}
}
