/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Event;
import java.awt.Panel;

class ListenerPanel
extends Panel {
    tg3 tg;
    TextField3 tf3;
    long submitid;

    public ListenerPanel(tg3 itg, TextField3 itf3, long isubmitid) {
        this.tg = itg;
        this.tf3 = itf3;
        this.submitid = isubmitid;
    }

    public boolean keyDown(Event ev, int key) {
        System.out.println("blah");
        if (this.tg.curpage.id == this.submitid) {
            this.tf3.keyDown(key);
        }
        return true;
    }
}
