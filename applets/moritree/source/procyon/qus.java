// 
// Decompiled by Procyon v0.6.0
// 

public class qus extends clockable
{
    public qu[] iq;
    public qu[] oq;
    public int ni;
    public int no;
    int[] vi;
    int[] vo;
    static qus lastqus;
    
    static {
        qus.lastqus = null;
    }
    
    public void iconfig(final int _ni) {
        this.ni = _ni;
        this.iq = new qu[this.ni];
        for (int i = 0; i < this.ni; ++i) {
            this.iq[i] = new qu();
        }
        this.vi = new int[this.ni];
    }
    
    public void oconfig(final int _no) {
        this.no = _no;
        this.oq = new qu[this.no];
        for (int i = 0; i < this.no; ++i) {
            this.oq[i] = new qu();
        }
        this.vo = new int[this.no];
    }
    
    public void iacquire(final qus p) {
        if (p != null) {
            if (this.iq != null) {
                this.iq = null;
                this.vi = null;
            }
            this.iq = p.oq;
            this.ni = p.no;
            this.vi = new int[this.ni];
            qus.lastqus = this;
        }
    }
    
    public void oacquire(final qus p) {
        if (this.oq != null) {
            this.oq = null;
            this.vo = null;
        }
        this.oq = p.iq;
        this.no = p.ni;
        this.vo = new int[this.no];
    }
    
    public qus() {
        final int n = 0;
        this.no = n;
        this.ni = n;
    }
    
    public qus(final int _ni, final int _no) {
        this.iconfig(_ni);
        this.oconfig(_no);
        qus.lastqus = this;
    }
    
    public void rcv(final long t) {
        for (int i = 0; i < this.ni; ++i) {
            if (this.iq[i].availp(t)) {
                this.vi[i] = this.iq[i].pop();
            }
        }
    }
    
    public void xmit() {
        for (int i = 0; i < this.no; ++i) {
            this.oq[i].push(this.vo[i]);
        }
    }
    
    public void clock(final long t, final GsOT ot) {
    }
}
