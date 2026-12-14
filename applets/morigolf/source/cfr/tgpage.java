/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.util.Vector;

class tgpage {
    public String name;
    public long id;
    public tgo2 curhighl;
    public boolean usetransitp = true;
    public boolean transitionp = false;
    public String transittarg = null;
    public tgo2 longest = null;
    public boolean erasebackp = true;
    public boolean internalrefreshp = false;
    public Color bg;
    public Vector curv;
    public boolean whenclosenotifyp = false;
    public long closenotifyt = 500L;

    public tgpage(String s, Color bgcolor) {
        this.name = s;
        this.curv = new Vector();
        this.curhighl = null;
        this.bg = bgcolor;
    }

    public tgo2 addElement(tgo2 e) {
        if (this.longest == null) {
            this.longest = e;
        } else if (this.longest.tlength() < e.tlength()) {
            this.longest = e;
        }
        this.curv.addElement(e);
        return e;
    }

    public void settransition(String targ) {
        this.transitionp = true;
        this.transittarg = targ;
    }
}

