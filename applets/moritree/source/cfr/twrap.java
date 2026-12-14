/*
 * Decompiled with CFR 0.152.
 */
class twrap
extends clocked {
    float[] a;
    float[] scr1;
    float[] scr2;
    int len;
    tqu tq;
    tpod lasttpod;
    boolean emptyp = true;
    boolean expirehappenedp = false;
    int info;

    public twrap(float[] sample) {
        int _n = sample.length;
        this.a = sample;
        this.len = _n;
        this.scr1 = new float[_n];
        this.tq = new tqu(this);
        tlib.v.addElement(this);
    }

    public twrap(float[] sample, boolean copyp) {
        this(copyp ? new float[sample.length] : sample);
    }

    public void reportexpired(boolean t) {
        this.expirehappenedp = t;
    }

    public void clock(long t) {
        this.expirehappenedp = false;
        this.tq.clock(t);
    }

    public float[] acquirestate() {
        System.arraycopy(this.a, 0, this.scr1, 0, this.len);
        return this.scr1;
    }

    public float curphase(long nt) {
        return this.tq.curphase(nt);
    }

    public void add(tpod tt) {
        this.tq.add(tt);
        this.lasttpod = tt;
    }

    public void attachinfo2last(int info) {
        this.lasttpod.info = info;
    }

    public void ffwd() {
        this.tq.ffwd();
    }

    public void purge() {
        this.tq.purge();
    }
}

