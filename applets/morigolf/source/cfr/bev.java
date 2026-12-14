/*
 * Decompiled with CFR 0.152.
 */
public class bev
extends clockable {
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
    int v1 = 0;
    int v2 = 0;

    public void acquirescratchvals() {
        this.v1 = this.c1[0];
        if (this.c2 != null) {
            this.v2 = this.c2[0];
        }
    }

    public void init(int _typcond, int[] _c1, int _c3, int[] _c2, int _typrise, int _trise, int _typdecay, int _tdecay, boolean _interp, boolean _interp2) {
        this.typcond = _typcond;
        this.tstart = -1L;
        this.c1 = _c1;
        this.c3 = _c3;
        this.c2 = _c2;
        this.tcorrectext = 0L;
        this.setprops(_typrise, _trise, _typdecay, _tdecay, _interp, _interp2);
    }

    public bev(int _typcond, int[] _c1, int _c3, int[] _c2, int _typrise, int _trise, int _typdecay, int _tdecay, boolean _interp, boolean _interp2) {
        this.init(_typcond, _c1, _c3, _c2, _typrise, _trise, _typdecay, _tdecay, _interp, _interp2);
    }

    public void setprops(int _typrise, int _trise, int _typdecay, int _tdecay, boolean _interp, boolean _interp2) {
        this.typrise = _typrise;
        this.trise = _trise;
        this.tcorrect = 0L;
        if (_typdecay == -1) {
            this.typdecay = this.typrise;
            this.tdecay = this.trise;
        } else {
            this.typdecay = _typdecay;
            this.tdecay = _tdecay;
        }
        this.trise_orig = this.trise;
        this.tdecay_orig = this.tdecay;
        this.interruptablerisp = _interp;
        this.interruptabledecp = _interp2;
    }

    public void adjrise(int c) {
        this.trise = this.trise_orig * c / 4096;
    }

    public void adjdecay(int c) {
        this.tdecay = this.tdecay_orig * c / 4096;
    }

    public void settrise(int t) {
        this.trise = t;
    }

    public void adjall(int c) {
        this.adjrise(c);
        this.adjdecay(c);
    }

    public void setstate(long t, int s) {
        this.setstate(t, s, 0, 4096);
    }

    public void setstate(long t, int s, int _loval, int _hival) {
        this.tstart = t;
        this.state = s;
        this.loval = _loval;
        this.hival = _hival;
        this.diffvallmh = this.hival - this.loval;
        this.diffvalhml = this.loval - this.hival;
    }

    /*
     * Recovered potentially malformed switches.  Disable with '--allowmalformedswitch false'
     * Unable to fully structure code
     * Enabled aggressive block sorting
     */
    public void clock(long t, GsOT ot) {
        if (this.tstart == -1L) {
            this.setstate(t, 0, 0, 4096);
        }
        newstate = this.state;
        condval = false;
        this.acquirescratchvals();
        v3 = this.c3;
        switch (this.typcond) {
            case 2: {
                condval = (this.v1 & v3) != 0;
                break;
            }
            case 0: {
                condval = this.v1 != 0;
                break;
            }
            case 1: {
                condval = this.v1 == 0;
                break;
            }
            case 3: {
                condval = this.v1 == v3;
                break;
            }
            case 4: {
                condval = this.v1 < v3;
                break;
            }
            case 5: {
                condval = this.v1 > v3;
                break;
            }
            case 6: {
                condval = this.v1 == this.v2;
                break;
            }
            case 7: {
                condval = this.v1 < this.v2;
                break;
            }
            case 8: {
                condval = this.v1 > this.v2;
                break;
            }
            default: {
                condval = false;
            }
        }
        if (!condval) ** GOTO lbl54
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
                if (!this.interruptabledecp) break;
                this.tcorrect = this.trise * this.value / 4096;
                this.setstate(t, 1, this.value, 4096);
                break;
            }
lbl54:
            // 1 sources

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
                    if (!this.interruptablerisp) break;
                    this.tcorrect = this.tdecay * (4096 - this.value) / 4096;
                    this.setstate(t, -1, 0, this.value);
                }
            }
            break;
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

    public void bevrise(long t, long dt) {
        long a;
        long trise_corr = (long)this.trise - this.tcorrect - this.tcorrectext;
        if (trise_corr == 0L) {
            trise_corr = 1L;
        }
        if (dt > trise_corr) {
            this.setstate(t, 2);
            this.bevhigh(t, dt);
            return;
        }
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
            }
        }
        this.value = (int)(a * (long)this.diffvallmh / 4096L + (long)this.loval);
    }

    public void settcorrext(long d) {
        this.tcorrectext = d;
    }

    public void bevdecay(long t, long dt) {
        long a;
        long tdecay_corr = (long)this.tdecay - this.tcorrect - this.tcorrectext;
        if (tdecay_corr == 0L) {
            tdecay_corr = 1L;
        }
        if (dt > tdecay_corr) {
            this.setstate(t, 0);
            this.bevlow(t, dt);
            return;
        }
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
            }
        }
        this.value = (int)((a * (long)this.diffvalhml + 2048L) / 4096L + (long)this.hival);
    }

    public void bevlow(long t, long dt) {
        this.value = this.loval;
    }

    public void bevhigh(long t, long dt) {
        this.value = this.hival;
    }
}

