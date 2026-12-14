import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Event;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Date;
import java.awt.Panel;

// 
// Decompiled by Procyon v0.6.0
// 

class CalPanel extends Panel
{
    Orchid ff;
    int dayone;
    int cw;
    int ch;
    int cx;
    int cy;
    int thismonth;
    int fs;
    int thismonthdays;
    int thisyear;
    int days;
    int dayselected;
    Date seldate;
    Graphics ga;
    String caltitle;
   