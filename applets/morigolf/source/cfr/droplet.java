/*
 * Decompiled with CFR 0.152.
 */
class droplet {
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

    public droplet(int _x, int _y, long _t, aim _imsml, aim _imbig, int _size) {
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

