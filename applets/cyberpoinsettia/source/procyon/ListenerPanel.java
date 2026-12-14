import java.awt.Event;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class ListenerPanel extends Panel
{
    tg3 tg;
    TextField3 tf3;
    long submitid;
    
    public ListenerPanel(final tg3 itg, final TextField3 itf3, final long isubmitid) {
        this.tg = itg;
        this.tf3 = itf3;
        this.submitid = isubmitid;
    }
    
    public boolean keyDown(final Event ev, final int key) {
        System.out.println("blah");
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.keyDown(key);
        }
        return true;
    }
}
