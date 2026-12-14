import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;

// 
// Decompiled by Procyon v0.6.0
// 

class MyControl
{
    Rectangle bds;
    Orchid f;
    float curval;
    String title;
    
    public MyControl(final Orchid ff) {
        this.f = ff;
        this.title = "Unknown:";
    }
    
    public void DrawLabel(final Graphics gr, final int x, final int y, final int w, final int h) {
        final Font f = new Font("System", 0, 9);
        gr.setColor(Color.w