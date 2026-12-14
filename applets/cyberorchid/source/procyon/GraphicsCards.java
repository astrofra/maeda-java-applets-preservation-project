import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class GraphicsCards extends Panel
{
    public GraphicsCards(final Image imhlp, final Orchid f, final String home, final int port, final MyCmdBar cb) {
        this.setLayout(new CardLayout());
        this.add("title", new TitleCard(f, this));
        this.add("design", new DesignCard(f));
        this.add("style", new StyleCard(f));
        this.add("greeting", new GreetingCard(f));
        this.add("send", new SendCard(f, this));
        this.add("help", new HelpCard(imhlp, f));
        this.add("submit", new SubmitCard(f, home, port, this));
        this.add("finished", new FinishedCard(f, this, cb));
    }
}
