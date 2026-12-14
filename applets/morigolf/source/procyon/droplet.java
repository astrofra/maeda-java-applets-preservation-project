// 
// Decompiled by Procyon v0.6.0
// 

class droplet
{
    int x;
    int y;
    long t;
    aim imsml;
    aim imbig;
    int uc;
    int ws;
    int wb;
    int phase;
    long floatt;
    int fws;
    int fwb;
    int fallspeed;
    int size;
    
    public droplet(final int _x, final int _y, final long _t, final aim _imsml, final aim _imbig, final int _size) {
        this.t = _t;
        this.x = _x;
        this.y = _y;
        this.imsml = _imsml;
        this.imbig = _imbig;
        this.fws = this.imsml.w;
        this.fwb = this.imbig.w;
        this.ws = this.imsml.w / 2;
        this.wb = this.imbig.w / 2;
        this.uc = 0;
        this.fallspeed = 0;
        this.size = _size;
    }
}
