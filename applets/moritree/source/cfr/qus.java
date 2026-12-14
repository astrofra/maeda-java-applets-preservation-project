/*
 * Decompiled with CFR 0.152.
 */
public class qus
extends clockable {
    public qu[] iq;
    public qu[] oq;
    public int ni;
    public int no;
    int[] vi;
    int[] vo;
    static qus lastqus = null;

    public void iconfig(int _ni) {
        this.ni = _ni;
        this.iq = new qu[this.ni];
        int i = 0;
        while (i < this.ni) {
            this.iq[i] = new qu();
            ++i;
        }
        this.vi = new int[this.ni];
    }

    public void oconfig(int _no) {
        this.no = _no;
        this.oq = new qu[this.no];
        int i = 0;
        while (i < this.no) {
            this.oq[i] = new qu();
            ++i;
        }
        this.vo = new int[this.no];
    }

    public void iacquire(qus p) {
        if (p != null) {
            if (this.iq != null) {
                this.iq = null;
                this.vi = null;
            }
            this.iq = p.oq;
            this.ni = p.no;
            this.vi = new int[this.ni];
            lastqus = this;
        }
    }

    public void oacquire(qus p) {
        if (this.oq != null) {
            this.oq = null;
            this.vo = null;
        }
        this.oq = p.iq;
        this.no = p.ni;
        this.vo = new int[this.no];
    }

    public qus() {
        this.no = 0;
        this.ni = 0;
    }

    public qus(int _ni, int _no) {
        this.iconfig(_ni);
        this.oconfig(_no);
        lastqus = this;
    }

    public void rcv(long t) {
        int i = 0;
        while (i < this.ni) {
            if (this.iq[i].availp(t)) {
                this.vi[i] = this.iq[i].pop();
            }
            ++i;
        }
    }

    public void xmit() {
        int i = 0;
        while (i < this.no) {
            this.oq[i].push(this.vo[i]);
            ++i;
        }
    }

    public void clock(long t, GsOT ot) {
    }
}

