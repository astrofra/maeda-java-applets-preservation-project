import java.util.Vector;
import java.awt.Color;

// 
// Decompiled by Procyon v0.6.0
// 

class tgpage
{
    public String name;
    public long id;
    public tgo2 curhighl;
    public boolean usetransitp;
    public boolean transitionp;
    public String transittarg;
    public tgo2 longest;
    public boolean erasebackp;
    public boolean internalrefreshp;
    public Color bg;
    public Vector curv;
    public boolean whenclosenotifyp;
    public long closenotifyt;
    
    public tgpage(final String s, final Color bgcolor) {
        this.usetransitp = true;
        this.transitionp = false;
        this.transittarg = null;
        this.longest = null;
        this.erasebackp = true;
        this.internalrefreshp = false;
        this.whenclosenotifyp = false;
        this.closenotifyt = 500L;
        this.name = s;
        this.curv = new Vector();
        this.curhighl = null;
        this.bg = bgcolor;
    }
    
    public tgo2 addElement(final tgo2 e) {
        if (this.longest == null) {
            this.longest = e;
        }
        else if (this.longest.tlength() < e.tlength()) {
            this.longest = e;
        }
        this.curv.addElement(e);
        return e;
    }
    
    public void settransition(final String targ) {
        this.transitionp = true;
        this.transittarg = targ;
    }
}
