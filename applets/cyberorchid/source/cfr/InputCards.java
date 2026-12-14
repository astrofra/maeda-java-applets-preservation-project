/*
 * Decompiled with CFR 0.152.
 */
import java.awt.CardLayout;
import java.awt.Panel;

class InputCards
extends Panel {
    ScribbleCard scard;
    TextCard tcard;
    public int state;
    Orchid fl;

    public InputCards(Orchid f) {
        this.fl = f;
        this.setLayout(new CardLayout());
        this.scard = new ScribbleCard(f);
        this.add("Scribble", this.scard);
        this.tcard = new TextCard(f);
        this.add("Text", this.tcard);
        this.fl.msgTyp = this.state = 0;
    }

    public void ActivateText() {
        ((CardLayout)this.getLayout()).show(this, "Text");
        this.fl.msgTyp = this.state = 0;
    }

    public void ActivateScribble() {
        ((CardLayout)this.getLayout()).show(this, "Scribble");
        this.fl.msgTyp = this.state = 1;
    }

    public void Erase() {
        if (this.state == 0) {
            this.tcard.message.setText("");
        } else if (this.state == 1) {
            this.scard.clear();
        }
    }
}

