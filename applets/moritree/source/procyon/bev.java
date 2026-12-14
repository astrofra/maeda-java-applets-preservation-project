// 
// Decompiled by Procyon v0.6.0
// 

public class bev extends clockable
{
    int state;
    long tstart;
    long tcorrect;
    long tcorrectext;
    int typcond;
    int[] c1;
    int[] c2;
    int c3;
    int trise;
    int tdecay;
    int typrise;
    int typdecay;
    int trise_orig;
    int tdecay_orig;
    int loval;
    int hival;
    int diffvallmh;
    int diffvalhml;
    boolean interruptablerisp;
    boolean interruptabledecp;
    int v1;
    int v2;
    
    public void acquirescratchvals() {
        this.v1 = this.c1[0];
        if (this.c2 != null) {
            this.v2 = this.c2[0];
        }
    }
    
    public void init(final int _typcond, final int[] _c1, final int _c3, final int[] _c2, final int _typrise, final int _trise, final int _typdecay, final int _tdecay, final boolean _interp, final boolean _interp2) {
        this.typcond = _typcond;
        this.tstart = -1L;
        this.c1 = _c1;
        this.c3 = _c3;
        this.c2 = _c2;
        this.tcorrectext = 0L;
        this.setprops(_typrise, _trise, _typdecay, _tdecay, _interp, _interp2);
    }
    
    public bev(final int _typcond, final int[] _c1, final int _c3, final int[] _c2, final int _typrise, final int _trise, final int _typdecay, final int _tdecay, final boolean _interp, final boolean _interp2) {
        this.v1 = 0;
        this.v2 = 0;
        this.init(_typcond, _c1, _c3, _c2, _typrise, _trise, _typdecay, _tdecay, _interp, _interp2);
    }
    
    public void setprops(final int _typrise, final int _trise, final int _typdecay, final int _tdecay, final boolean _interp, final boolean _interp2) {
        this.typrise = _typrise;
        this.trise = _trise;
        this.tcorrect = 0L;
        if (_typdecay == -1) {
            this.typdecay = this.typrise;
            this.tdecay = this.trise;
        }
        else {
            this.typdecay = _typdecay;
            this.tdecay = _tdecay;
        }
        this.trise_orig = this.trise;
        this.tdecay_orig = this.tdecay;
        this.interruptablerisp = _interp;
        this.interruptabledecp = _interp2;
    }
    
    public void adjrise(final int c) {
        this.trise = this.trise_orig * c / 4096;
    }
    
    public void adjdecay(final int c) {
        this.tdecay = this.tdecay_orig * c / 4096;
    }
    
    public void settrise(final int t) {
        this.trise = t;
    }
    
    public void adjall(final int c) {
        this.adjrise(c);
        this.adjdecay(c);
    }
    
    public void setstate(final long t, final int s) {
        this.setstate(t, s, 0, 4096);
    }
    
    public void setstate(final long t, final int s, final int _loval, final int _hival) {
        this.tstart = t;
        this.state = s;
        this.loval = _loval;
        this.hival = _hival;
        this.diffvallmh = this.hival - this.loval;
        this.diffvalhml = this.loval - this.hival;
    }
    
    public void clock(final long t, final GsOT ot) {
        if (this.tstart == -1L) {
            this.setstate(t, 0, 0, 4096);
        }
        final int newstate = this.state;
        boolean condval = false;
        this.acquirescratchvals();
        final int v3 = this.c3;
        switch (this.typcond) {
            case 2: {
                condval = ((this.v1 & v3) != 0x0);
                break;
            }
            case 0: {
                condval = (this.v1 != 0);
                break;
            }
            case 1: {
                condval = (this.v1 == 0);
                break;
            }
            case 3: {
                condval = (this.v1 == v3);
                break;
            }
            case 4: {
                condval = (this.v1 < v3);
                break;
            }
            case 5: {
                condval = (this.v1 > v3);
                break;
            }
            case 6: {
                condval = (this.v1 == this.v2);
                break;
            }
            case 7: {
                condval = (this.v1 < this.v2);
                break;
            }
            case 8: {
                condval = (this.v1 > this.v2);
                break;
            }
            default: {
                condval = false;
                break;
            }
        }
        if (condval) {
            switch (this.state) {
                case 0: {
                    this.tcorrect = 0L;
                    if (this.trise != 0) {
                        this.setstate(t, 1);
                        break;
                    }
                    this.setstate(t, 2);
                    break;
                }
                case 2: {
                    this.tcorrect = 0L;
                    break;
                }
                case -1: {
                    if (this.interruptabledecp) {
                        this.tcorrect = this.trise * super.value / 4096;
                        this.setstate(t, 1, super.value, 4096);
                        break;
                    }
                    break;
                }
            }
        }
        else {
            switch (this.state) {
                case 2: {
                    this.tcorrect = 0L;
                    if (this.tdecay != 0) {
                        this.setstate(t, -1);
                        break;
                    }
                    this.setstate(t, 0);
                    break;
                }
                case 0: {
                    this.tcorrect = 0L;
                    break;
                }
                case 1: {
                    if (this.interruptablerisp) {
                        this.tcorrect = this.tdecay * (4096 - super.value) / 4096;
                        this.setstate(t, -1, 0, super.value);
                        break;
                    }
                    break;
                }
            }
        }
        switch (this.state) {
            case 0: {
                this.bevlow(t, t - this.tstart);
                break;
            }
            case 2: {
                this.bevhigh(t, t - this.tstart);
                break;
            }
            case 1: {
                this.bevrise(t, t - this.tstart);
                break;
            }
            case -1: {
                this.bevdecay(t, t - this.tstart);
                break;
            }
        }
        this.clockxlate();
    }
    
    public void terminate() {
        this.setstate(-1L, 0);
    }
    
    public void bevrise(final long t, long dt) {
        long trise_corr = this.trise - this.tcorrect - this.tcorrectext;
        if (trise_corr == 0L) {
            trise_corr = 1L;
        }
        if (dt > trise_corr) {
            this.setstate(t, 2);
            this.bevhigh(t, dt);
            return;
        }
        long a = 0L;
        switch (this.typrise) {
            case 3: {
                dt = trise_corr - dt;
                a = 4096L - (dt << 12) / trise_corr;
                break;
            }
            case 4: {
                dt = trise_corr - dt;
                a = 4096L - (dt << 12) / trise_corr * dt / trise_corr;
                break;
            }
            case 1: {
                a = (dt << 12) / trise_corr * dt / trise_corr;
                break;
            }
            case 2: {
                a = (dt << 12) / trise_corr * dt / trise_corr * dt / trise_corr;
                break;
            }
            case 0: {
                a = (dt << 12) / trise_corr;
                break;
            }
            default: {
                a = 0L;
                break;
            }
        }
        super.value = (int)(a * this.diffvallmh / 4096L + this.loval);
    }
    
    public void settcorrext(final long d) {
        this.tcorrectext = d;
    }
    
    public void bevdecay(final long t, long dt) {
        long tdecay_corr = this.tdecay - this.tcorrect - this.tcorrectext;
        if (tdecay_corr == 0L) {
            tdecay_corr = 1L;
        }
        if (dt > tdecay_corr) {
            this.setstate(t, 0);
            this.bevlow(t, dt);
            return;
        }
        long a = 0L;
        switch (this.typdecay) {
            case 3: {
                dt = tdecay_corr - dt;
                a = 4096L - (dt << 12) / tdecay_corr;
                break;
            }
            case 4: {
                dt = tdecay_corr - dt;
                a = 4096L - (dt << 12) / tdecay_corr * dt / tdecay_corr;
                break;
            }
            case 1: {
                a = (dt << 12) / tdecay_corr * dt / tdecay_corr;
                break;
            }
            case 2: {
                a = (dt << 12) / tdecay_corr * dt / tdecay_corr * dt / tdecay_corr;
                break;
            }
            case 0: {
                a = (dt << 12) / tdecay_corr;
                break;
            }
            default: {
                a = 0L;
                break;
            }
        }
        super.value = (int)((a * this.diffvalhml + 2048L) / 4096L + this.hival);
    }
    
    public void bevlow(final long t, final long dt) {
        super.value = this.loval;
    }
    
    public void bevhigh(final long t, final long dt) {
        super.value = this.hival;
    }
}
