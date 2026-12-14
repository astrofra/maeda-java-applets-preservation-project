// 
// Decompiled by Procyon v0.6.0
// 

class twrap extends clocked
{
    float[] a;
    float[] scr1;
    float[] scr2;
    int len;
    tqu tq;
    tpod lasttpod;
    boolean emptyp;
    boolean expirehappenedp;
    int info;
    
    public twrap(final float[] sample) {
        this.emptyp = true;
        this.expirehappenedp = false;
        final int _n = sample.length;
        this.a = sample;
        this.len = _n;
        this.scr1 = new float[_n];
        this.tq = new tqu(this);
        tlib.v.addElement(this);
    }
    
    public twrap(final float[] sample, final boolean copyp) {
        this(copyp ? new float[sample.length] : sample);
    }
    
    public void reportexpired(final boolean t) {
        this.expirehappenedp = t;
    }
    
    public void clock(final long t) {
        this.expirehappenedp = false;
        this.tq.clock(t);
    }
    
    public float[] acquirestate() {
        System.arraycopy(this.a, 0, this.scr1, 0, this.len);
        return this.scr1;
    }
    
    public float curphase(final long nt) {
        return this.tq.curphase(nt);
    }
    
    public void add(final tpod tt) {
        this.tq.add(tt);
        this.lasttpod = tt;
    }
    
    public void attachinfo2last(final int info) {
        this.lasttpod.info = info;
    }
    
    public void ffwd() {
        this.tq.ffwd();
    }
    
    public void purge() {
        this.tq.purge();
    }
}
