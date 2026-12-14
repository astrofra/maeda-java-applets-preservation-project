import java.awt.Container;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.CardLayout;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class InputCards extends Panel
{
    ScribbleCard scard;
    TextCard tcard;
    public int state;
    Orchid fl;
    
    public InputCards(final Orchid f) {
        this.fl = f;
        this.setLayout(new CardLayout());
        this.add("Scribble", this.scard = new ScribbleCard(f));
        this.add("Text", this.tcard = new TextCard(f));
        this.state = 0;
        this.fl.msgTyp = this.state;
    }
    
    public void ActivateText() {
        ((CardLayout)this.getLayout()).show(this, "Text");
        this.state = 0;
        this.fl.msgTyp = this.state;
    }
    
    public void ActivateScribble() {
        ((CardLayout)this.getLayout()).show(this, "Scribble");
        this.state = 1;
        this.fl.msgTyp = this.state;
    }
    
    public void Erase() {
        if (this.state == 0) {
            this.tcard.message.setText("");
        }
        else if (this.state == 1) {
            this.scard.clear();
        }
    }
}
