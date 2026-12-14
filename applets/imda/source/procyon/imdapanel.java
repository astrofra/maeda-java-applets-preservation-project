import java.awt.Rectangle;
import java.awt.image.ImageObserver;
import java.awt.Event;
import java.util.Random;
import java.awt.Color;
import java.awt.Graphics;
import java.applet.Applet;
import java.awt.Image;

// 
// Decompiled by Procyon v0.6.0
// 

class imdapanel extends IdlePanel
{
    boolean debugp;
    Ctm ai;
    int[] pn;
    float[][] px;
    float[][] py;
    Image gim;
    Applet app;
    String str;
    tpack[][] tp;
    float[][] ps;
    float scinit;
    Image jmim;
    int jmimw;
    int jmimh;
    Image im;
    Graphics offg;
    int showind;
    int gimx;
    int gimy;
    int shsel;
    Color bgcol;
    Color fgcol;
    int cycle;
    int scrollx;
    int scrolly;
    int maxbuf;
    int maxbufactive;
    public fatom[][] fpos;
    public fatom[][] frot;
    public fatom[] ffgcol;
    public char[] fchar;
    Random ran;
    int sn;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    int lastmx;
    int lastmy;
    boolean lastmbutton;
    Color ltgray;
    
    public void vp(final float[] s) {
        for (int i = 0; i < 5; ++i) {
            System.out.println(s[i]);
        }
    }
    
    public imdapanel(final Applet a) {
        this.debugp = false;
        this.pn = new int[] { 3, 4, 4, 4, 3, 3, 4 };
        this.px = new float[7][5];
        this.py = new float[7][5];
        this.str = "INTERMEDIADESIGNASSOCIATION";
        this.tp = new tpack[30][7];
        this.ps = new float[][] { { 0.0f, 0.0f, 500.0f, 0.0f, 0.0f, 500.0f }, { 0.0f, 500.0f, 250.0f, 250.0f, 250.0f, 750.0f, 0.0f, 1000.0f }, { 0.0f, 1000.0f, 500.0f, 500.0f, 750.0f, 750.0f, 500.0f, 1000.0f }, { 500.0f, 500.0f, 750.0f, 750.0f, 1000.0f, 500.0f, 750.0f, 250.0f }, { 1000.0f, 0.0f, 1000.0f, 500.0f, 750.0f, 250.0f }, { 500.0f, 1000.0f, 1000.0f, 500.0f, 1000.0f, 1000.0f }, { 250.0f, 250.0f, 250.0f, 750.0f, 1000.0f, 0.0f, 500.0f, 0.0f } };
        this.scinit = 1.0f;
        this.jmimw = 52;
        this.jmimh = 10;
        this.bgcol = Color.black;
        this.fgcol = Color.white;
        this.ran = new Random();
        this.lastmx = -1;
        this.lastmbutton = false;
        this.ltgray = new Color(247, 247, 247);
        this.app = a;
        this.str = this.str("text");
        this.str = "XINTERXMEDIAXDESIGNXASSOCIATION";
        System.out.println("Copyright (C)1998 MAEDASTUDIO LLP. All Rights Reserved.");
        this.animateinit();
        this.ai = new Ctm();
        for (int i = 0; i < 30; ++i) {
            for (int j = 0; j < 7; ++j) {
                this.tp[i][j] = new tpack();
                this.tp[i][j].tx = this.ps[j][0];
                this.tp[i][j].ty = this.ps[j][1];
                this.tp[i][j].rot = 0.0f;
                this.tp[i][j].sc = this.scinit;
            }
        }
        for (int j = 0; j < 7; ++j) {
            for (int i = 0; i < this.pn[j]; ++i) {
                this.px[j][i] = this.ps[j][i * 2] - this.ps[j][0];
                this.py[j][i] = this.ps[j][i * 2 + 1] - this.ps[j][1];
            }
        }
        int n = 1;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 350.0f;
        this.tp[n][0].ty = 648.0f;
        this.tp[n][0].rot = 855.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 351.0f;
        this.tp[n][1].ty = -60.0f;
        this.tp[n][1].rot = 405.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 705.0f;
        this.tp[n][2].ty = -61.0f;
        this.tp[n][2].rot = 225.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 705.0f;
        this.tp[n][3].ty = 646.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 352.0f;
        this.tp[n][4].ty = -60.0f;
        this.tp[n][4].rot = 225.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = -4.0f;
        this.tp[n][5].ty = 294.0f;
        this.tp[n][5].rot = 405.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 705.0f;
        this.tp[n][6].ty = -61.0f;
        this.tp[n][6].rot = 315.0f;
        n = 3;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 354.0f;
        this.tp[n][0].ty = 644.0f;
        this.tp[n][0].rot = 135.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 0.0f;
        this.tp[n][1].ty = 290.0f;
        this.tp[n][1].rot = 315.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 0.0f;
        this.tp[n][2].ty = 998.0f;
        this.tp[n][2].rot = 495.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 707.0f;
        this.tp[n][3].ty = 644.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 500.0f;
        this.tp[n][4].ty = -417.0f;
        this.tp[n][4].rot = 585.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 854.0f;
        this.tp[n][5].ty = -771.0f;
        this.tp[n][5].rot = 180.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 0.0f;
        this.tp[n][6].ty = -64.0f;
        this.tp[n][6].rot = 315.0f;
        n = 4;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 360.0f;
        this.tp[n][0].ty = 1000.0f;
        this.tp[n][0].rot = 225.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 359.0f;
        this.tp[n][1].ty = 292.0f;
        this.tp[n][1].rot = 225.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 714.0f;
        this.tp[n][2].ty = -61.0f;
        this.tp[n][2].rot = 225.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 6.0f;
        this.tp[n][3].ty = 292.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 1068.0f;
        this.tp[n][4].ty = -768.0f;
        this.tp[n][4].rot = 405.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 715.0f;
        this.tp[n][5].ty = 646.0f;
        this.tp[n][5].rot = 405.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 714.0f;
        this.tp[n][6].ty = -61.0f;
        this.tp[n][6].rot = 315.0f;
        n = 15;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 6.0f;
        this.tp[n][0].ty = 650.0f;
        this.tp[n][0].rot = 315.0f;
        this.tp[n][1].ref = true;
        this.tp[n][1].tx = 360.0f;
        this.tp[n][1].ty = 296.0f;
        this.tp[n][1].rot = 765.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 1068.0f;
        this.tp[n][2].ty = 649.0f;
        this.tp[n][2].rot = 1125.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 360.0f;
        this.tp[n][3].ty = 650.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 360.0f;
        this.tp[n][4].ty = -58.0f;
        this.tp[n][4].rot = 45.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 714.0f;
        this.tp[n][5].ty = 1002.0f;
        this.tp[n][5].rot = 315.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 360.0f;
        this.tp[n][6].ty = -412.0f;
        this.tp[n][6].rot = 45.0f;
        n = 18;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 0.0f;
        this.tp[n][0].ty = 650.0f;
        this.tp[n][0].rot = 315.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 1061.0f;
        this.tp[n][1].ty = -58.0f;
        this.tp[n][1].rot = 135.0f;
        this.tp[n][2].ref = false;
        this.tp[n][2].tx = 0.0f;
        this.tp[n][2].ty = -412.0f;
        this.tp[n][2].rot = 45.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 708.0f;
        this.tp[n][3].ty = 650.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 0.0f;
        this.tp[n][4].ty = 650.0f;
        this.tp[n][4].rot = 315.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 354.0f;
        this.tp[n][5].ty = 296.0f;
        this.tp[n][5].rot = 45.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 354.0f;
        this.tp[n][6].ty = -58.0f;
        this.tp[n][6].rot = 135.0f;
        n = 20;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 604.0f;
        this.tp[n][0].ty = 504.0f;
        this.tp[n][0].rot = 0.0f;
        this.tp[n][1].ref = true;
        this.tp[n][1].tx = 604.0f;
        this.tp[n][1].ty = -58.0f;
        this.tp[n][1].rot = 405.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 604.0f;
        this.tp[n][2].ty = -412.0f;
        this.tp[n][2].rot = 675.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 604.0f;
        this.tp[n][3].ty = -412.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 250.0f;
        this.tp[n][4].ty = -766.0f;
        this.tp[n][4].rot = 315.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 604.0f;
        this.tp[n][5].ty = -1119.0f;
        this.tp[n][5].rot = 135.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 250.0f;
        this.tp[n][6].ty = 650.0f;
        this.tp[n][6].rot = 315.0f;
        n = 13;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 360.0f;
        this.tp[n][0].ty = 290.0f;
        this.tp[n][0].rot = 135.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 756.0f;
        this.tp[n][1].ty = 186.0f;
        this.tp[n][1].rot = 0.0f;
        this.tp[n][2].ref = false;
        this.tp[n][2].tx = 360.0f;
        this.tp[n][2].ty = 290.0f;
        this.tp[n][2].rot = 135.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 1006.0f;
        this.tp[n][3].ty = 642.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 1006.0f;
        this.tp[n][4].ty = 642.0f;
        this.tp[n][4].rot = 225.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 1006.0f;
        this.tp[n][5].ty = 642.0f;
        this.tp[n][5].rot = 315.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 506.0f;
        this.tp[n][6].ty = -64.0f;
        this.tp[n][6].rot = 90.0f;
        n = 14;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 354.0f;
        this.tp[n][0].ty = 654.0f;
        this.tp[n][0].rot = 135.0f;
        this.tp[n][1].ref = true;
        this.tp[n][1].tx = 0.0f;
        this.tp[n][1].ty = 300.0f;
        this.tp[n][1].rot = 180.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 250.0f;
        this.tp[n][2].ty = 550.0f;
        this.tp[n][2].rot = 540.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 750.0f;
        this.tp[n][3].ty = 1050.0f;
        this.tp[n][3].rot = 0.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 0.0f;
        this.tp[n][4].ty = 1008.0f;
        this.tp[n][4].rot = 225.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 250.0f;
        this.tp[n][5].ty = 50.0f;
        this.tp[n][5].rot = 90.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 896.0f;
        this.tp[n][6].ty = 696.0f;
        this.tp[n][6].rot = 315.0f;
        n = 12;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 370.0f;
        this.tp[n][0].ty = 641.0f;
        this.tp[n][0].rot = 135.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 370.0f;
        this.tp[n][1].ty = 287.0f;
        this.tp[n][1].rot = 135.0f;
        this.tp[n][2].ref = false;
        this.tp[n][2].tx = 370.0f;
        this.tp[n][2].ty = 640.0f;
        this.tp[n][2].rot = 45.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 16.0f;
        this.tp[n][3].ty = -1128.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 370.0f;
        this.tp[n][4].ty = -774.0f;
        this.tp[n][4].rot = 45.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 724.0f;
        this.tp[n][5].ty = 994.0f;
        this.tp[n][5].rot = 225.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 16.0f;
        this.tp[n][6].ty = -67.0f;
        this.tp[n][6].rot = 315.0f;
        n = 5;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 708.0f;
        this.tp[n][0].ty = 500.0f;
        this.tp[n][0].rot = 0.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 707.0f;
        this.tp[n][1].ty = -60.0f;
        this.tp[n][1].rot = 45.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 354.0f;
        this.tp[n][2].ty = 647.0f;
        this.tp[n][2].rot = 405.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 354.0f;
        this.tp[n][3].ty = 646.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 0.0f;
        this.tp[n][4].ty = 1000.0f;
        this.tp[n][4].rot = 225.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 0.0f;
        this.tp[n][5].ty = 1000.0f;
        this.tp[n][5].rot = 315.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 354.0f;
        this.tp[n][6].ty = -414.0f;
        this.tp[n][6].rot = 45.0f;
        n = 7;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 453.0f;
        this.tp[n][0].ty = 1395.0f;
        this.tp[n][0].rot = 45.0f;
        this.tp[n][1].ref = false;
        this.tp[n][1].tx = 1057.0f;
        this.tp[n][1].ty = 1499.0f;
        this.tp[n][1].rot = 180.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 350.0f;
        this.tp[n][2].ty = 1000.0f;
        this.tp[n][2].rot = 405.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 703.0f;
        this.tp[n][3].ty = 293.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 1057.0f;
        this.tp[n][4].ty = 1001.0f;
        this.tp[n][4].rot = 135.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 1057.0f;
        this.tp[n][5].ty = 1001.0f;
        this.tp[n][5].rot = 225.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 350.0f;
        this.tp[n][6].ty = -61.0f;
        this.tp[n][6].rot = 45.0f;
        n = 9;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 360.0f;
        this.tp[n][0].ty = -420.0f;
        this.tp[n][0].rot = 225.0f;
        this.tp[n][1].ref = true;
        this.tp[n][1].tx = 360.0f;
        this.tp[n][1].ty = -420.0f;
        this.tp[n][1].rot = 225.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 360.0f;
        this.tp[n][2].ty = -67.0f;
        this.tp[n][2].rot = 945.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 360.0f;
        this.tp[n][3].ty = -1320.0f;
        this.tp[n][3].rot = 45.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 6.0f;
        this.tp[n][4].ty = -774.0f;
        this.tp[n][4].rot = 315.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 714.0f;
        this.tp[n][5].ty = -420.0f;
        this.tp[n][5].rot = 495.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 360.0f;
        this.tp[n][6].ty = 640.0f;
        this.tp[n][6].rot = 45.0f;
        n = 19;
        this.tp[n][0].ref = false;
        this.tp[n][0].tx = 292.0f;
        this.tp[n][0].ty = 251.0f;
        this.tp[n][0].rot = 315.0f;
        this.tp[n][1].ref = true;
        this.tp[n][1].tx = 0.0f;
        this.tp[n][1].ty = 750.0f;
        this.tp[n][1].rot = 180.0f;
        this.tp[n][2].ref = true;
        this.tp[n][2].tx = 1000.0f;
        this.tp[n][2].ty = 250.0f;
        this.tp[n][2].rot = 270.0f;
        this.tp[n][3].ref = false;
        this.tp[n][3].tx = 793.0f;
        this.tp[n][3].ty = -248.0f;
        this.tp[n][3].rot = 0.0f;
        this.tp[n][4].ref = false;
        this.tp[n][4].tx = 750.0f;
        this.tp[n][4].ty = 1000.0f;
        this.tp[n][4].rot = 90.0f;
        this.tp[n][5].ref = false;
        this.tp[n][5].tx = 646.0f;
        this.tp[n][5].ty = 604.0f;
        this.tp[n][5].rot = 315.0f;
        this.tp[n][6].ref = false;
        this.tp[n][6].tx = 293.0f;
        this.tp[n][6].ty = -248.0f;
        this.tp[n][6].rot = 0.0f;
        for (int i = 0; i < 30; ++i) {
            for (int j = 0; j < 7; ++j) {
                this.tp[i][j].calcrefv();
            }
        }
    }
    
    public void sp(final String s) {
        System.out.println(s);
    }
    
    public boolean keyDown(final Event ev, final int key) {
        int dx = 0;
        int dy = 0;
        final int d = 1;
        float r = 0.0f;
        final float dr = 45.0f;
        switch (key) {
            case 112: {
                System.out.println("    n = " + this.showind + ";");
                for (int i = 0; i < 7; ++i) {
                    System.out.println("    tp[n][" + i + "].ref=" + this.tp[this.showind][i].ref + "; tp[n][" + i + "].tx=" + this.tp[this.showind][i].tx + "; tp[n][" + i + "].ty=" + this.tp[this.showind][i].ty + "; tp[n][" + i + "].rot=" + this.tp[this.showind][i].rot + ";");
                }
                break;
            }
            case 49:
            case 50:
            case 51:
            case 52:
            case 53:
            case 54:
            case 55: {
                this.shsel = key - 49;
                break;
            }
            case 1006: {
                dx = -d;
                break;
            }
            case 1007: {
                dx = d;
                break;
            }
            case 1004: {
                dy = -d;
                break;
            }
            case 1005: {
                dy = d;
                break;
            }
            case 115: {
                this.tp[this.showind][this.shsel].ref = !this.tp[this.showind][this.shsel].ref;
                break;
            }
            case 114: {
                r = dr;
                break;
            }
        }
        this.sp(this.showind + "+" + this.shsel);
        final tpack tpack = this.tp[this.showind][this.shsel];
        tpack.tx += dx;
        final tpack tpack2 = this.tp[this.showind][this.shsel];
        tpack2.ty += dy;
        final tpack tpack3 = this.tp[this.showind][this.shsel];
        tpack3.rot += r;
        if (key >= 65 && key <= 90) {
            if (!this.debugp) {
                for (int i = 0; i < this.maxbufactive; ++i) {
                    this.transit2(i, this.str.charAt((this.cycle + i) % this.maxbufactive));
                }
            }
            else {
                this.transit2(0, (char)key);
            }
            final int n = 0;
            this.scrolly = n;
            this.scrollx = n;
            ++this.cycle;
        }
        return true;
    }
    
    public boolean mouseDown(final Event ev, final int x, final int y) {
        return true;
    }
    
    public Color blend(final Color c, final Color c2, final float per) {
        final float r = (float)c.getRed();
        final float g = (float)c.getGreen();
        final float b = (float)c.getBlue();
        final float r2 = (float)c2.getRed();
        final float g2 = (float)c2.getGreen();
        final float b2 = (float)c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        int gn = (int)(g * per + (1.0f - per) * g2);
        if (gn < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        int bn = (int)(b * per + (1.0f - per) * b2);
        if (bn < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }
    
    public void drawtang(final Graphics g, final tpack[] p, final int orgx, final int orgy, final float mysc, final Color fgcol, final boolean fillp) {
        for (int j = 0; j < 7; ++j) {
            this.ai.push();
            this.ai.translate((float)orgx, (float)orgy);
            this.ai.scale(mysc, mysc);
            this.ai.scale(p[j].sc, p[j].sc);
            this.ai.translate(p[j].tx, p[j].ty);
            this.ai.rotate(p[j].rot);
            this.ai.scale(p[j].refv / 100.0f, 1.0f);
            this.ai.moveto(this.px[j][0], this.py[j][0]);
            for (int i = 1; i < this.pn[j]; ++i) {
                this.ai.lineto(this.px[j][i], this.py[j][i]);
            }
            this.ai.lineto(this.px[j][0], this.py[j][0]);
            if (fillp) {
                g.setColor(fgcol);
                this.ai.fill(g);
            }
            else {
                g.setColor(fgcol);
                this.ai.stroke(g);
            }
            if (this.debugp) {
                this.ai.moveto(this.px[j][0], this.py[j][0]);
                this.ai.lineto(this.px[j][0] + 16.0f, this.py[j][0] + 16.0f);
                if (j == this.shsel) {
                    g.setColor(Color.blue);
                }
                this.ai.stroke(g);
                g.drawString("" + (j + 1), this.ai.x(this.px[j][0], this.py[j][0]), this.ai.y(this.px[j][0], this.py[j][0]));
            }
            this.ai.pop();
        }
    }
    
    public String str(final String s) {
        final String ms = this.app.getParameter(s);
        if (ms == null) {
            System.out.println("Error: couldn't get string '" + s + "'");
            return ":)";
        }
        return ms;
    }
    
    public void animate() {
        final long t = System.currentTimeMillis();
        for (int i = 0; i < this.maxbufactive; ++i) {
            for (int j = 0; j < 7; ++j) {
                this.fpos[i][j].clock(t);
                this.frot[i][j].clock(t);
                this.ffgcol[i].clock(t);
            }
        }
    }
    
    public void animateinit() {
        this.maxbuf = this.str.length();
        this.maxbufactive = this.maxbuf;
        this.fpos = new fatom[this.maxbuf][7];
        this.frot = new fatom[this.maxbuf][7];
        this.ffgcol = new fatom[this.maxbuf];
        this.fchar = new char[this.maxbuf];
        for (int i = 0; i < this.maxbuf; ++i) {
            (this.ffgcol[i] = new fatom(0, 0, 0, 0, 0, 0)).doit(1000L, 500L);
            for (int j = 0; j < 7; ++j) {
                this.fpos[i][j] = new fatom(0, 0, 0, 0, 0, 0);
                this.frot[i][j] = new fatom(0, 0);
                this.fpos[i][j].doit(1000L, 500L);
                this.frot[i][j].doit(1000L, 500L);
            }
        }
    }
    
    public void dostep() {
        for (int i = 0; i < this.maxbufactive; ++i) {
            this.transit2(i, this.str.charAt((this.cycle + i) % this.maxbufactive));
        }
        ++this.cycle;
    }
    
    public void transit2(final int n, final char c) {
        final int ind = c - 'A' + 1;
        this.fchar[n] = c;
        this.showind = ind;
        int j;
        for (j = 0; j < 7; ++j) {
            if (n == this.maxbufactive - 1) {
                this.fpos[n][j].setposition(this.fpos[n][j].cx - (int)(18 * this.maxbufactive / 0.01f), this.fpos[n][j].cy, this.fpos[n][j].cz, (int)this.tp[ind][j].tx, (int)this.tp[ind][j].ty, (int)this.tp[ind][j].refv);
            }
            else {
                this.fpos[n][j].setposition(this.fpos[n][j].cx + 1800, this.fpos[n][j].cy, this.fpos[n][j].cz, (int)this.tp[ind][j].tx, (int)this.tp[ind][j].ty, (int)this.tp[ind][j].refv);
            }
            this.frot[n][j].setposition(this.frot[n][j].cx, this.frot[n][j].cy, (int)this.tp[ind][j].rot, (int)(this.ran.nextFloat() * 35.0f + 3.0f));
            this.fpos[n][j].doit(1500 + j * 50, 0L);
            this.frot[n][j].doit(1500 + j * 50, 0L);
        }
        if (c == 'X') {
            this.ffgcol[n].setposition(128, 128, 128, 255, 0, 0);
        }
        else {
            this.ffgcol[n].setposition(0, 0, 0, 0, 0, 0);
        }
        this.ffgcol[n].doit(1500 + j * 50, 0L);
    }
    
    public void redraw2(final Graphics gv) {
    }
    
    public void redraw(final Graphics gv) {
        final Graphics g = this.offg;
        final Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, this.cbw, this.cbh);
        if (super.mbutton) {
            if (!this.lastmbutton) {
                this.lastmx = super.mx;
                this.lastmy = super.my;
            }
            this.scrollx += super.mx - this.lastmx;
            this.scrolly += super.my - this.lastmy;
        }
        this.lastmbutton = super.mbutton;
        this.lastmx = super.mx;
        this.lastmy = super.my;
        g.setColor(Color.black);
        if (!this.debugp) {
            this.animate();
            final int myxstep = 18;
            boolean fillp = false;
            final int startx = (this.cbw - this.str.length() * myxstep) / 2 + 4;
            boolean hitdrawp = false;
            int hiti = -1;
            final int hitn = (super.mx - startx) / myxstep;
            if (hitn >= 0 && hitn < this.maxbufactive) {
                if (super.mbutton) {
                    r.x = startx + myxstep * hitn;
                    r.width = myxstep;
                    g.setColor(this.ltgray);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
                hitdrawp = true;
                hiti = hitn;
            }
            for (int i = 0; i < this.maxbufactive; ++i) {
                final Color fgcol = new Color(this.ffgcol[i].cx, this.ffgcol[i].cy, this.ffgcol[i].cz);
                for (int j = 0; j < 7; ++j) {
                    this.tp[0][j].tx = (float)this.fpos[i][j].cx;
                    this.tp[0][j].ty = (float)this.fpos[i][j].cy;
                    this.tp[0][j].refv = (float)this.fpos[i][j].cz;
                    this.tp[0][j].rot = (float)this.frot[i][j].cx;
                }
                final int x = startx + myxstep * i;
                fillp = super.mbutton;
                if (this.fchar[i] == 'X') {
                    fillp = true;
                }
                if (i == hiti) {
                    this.drawtang(g, this.tp[0], x, this.cby, 0.01f, Color.gray, false);
                }
                else {
                    this.drawtang(g, this.tp[0], x, this.cby, 0.01f, fgcol, fillp);
                }
            }
            if (hitdrawp && super.mbutton) {
                final int i = hiti;
                final Color fgcol = new Color(this.ffgcol[i].cx, this.ffgcol[i].cy, this.ffgcol[i].cz);
                for (int j = 0; j < 7; ++j) {
                    this.tp[0][j].tx = (float)this.fpos[i][j].cx;
                    this.tp[0][j].ty = (float)this.fpos[i][j].cy;
                    this.tp[0][j].refv = (float)this.fpos[i][j].cz;
                    this.tp[0][j].rot = (float)this.frot[i][j].cx;
                }
                final int x = startx + myxstep * i;
                r.x = x;
                r.width = myxstep;
                final float zoomsc = Math.abs(super.my - this.cby) / 100.0f;
                this.drawtang(g, this.tp[0], x, this.cby - (int)(zoomsc * 100.0f), 0.01f + 0.2f * zoomsc, fgcol, this.fchar[i] != 'X');
            }
            if (this.ffgcol[this.maxbufactive - 1].finishedp()) {
                this.dostep();
            }
        }
        else {
            this.drawtang(g, this.tp[this.showind], this.scrollx + this.cbw / 4, this.scrolly + this.cbh / 4, 1.0f, Color.black, false);
        }
        g.setColor(Color.gray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        g.drawImage(this.jmim, this.cbw - 56, this.cbh - 17, this);
        gv.drawImage(this.im, 0, 0, this);
    }
    
    public void paint(final Graphics g) {
        final Rectangle r = this.bounds();
        if (r.width > 1 && this.im == null) {
            this.im = this.createImage(r.width, r.height);
            this.offg = this.im.getGraphics();
            this.cbw = r.width;
            this.cbh = r.height;
            this.cby = this.cbh / 2;
            this.cbx = this.cbw / 2;
            final char[] jmarr = { '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\u0001', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\u0001', '\u0001', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\u0001', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0' };
            this.jmim = this.createImage(this.jmimw, this.jmimh);
            final Graphics go = this.jmim.getGraphics();
            int k = 0;
            for (int j = 0; j < this.jmimh; ++j) {
                for (int i = 0; i < this.jmimw; ++i, ++k) {
                    if (jmarr[k] == '\0') {
                        go.setColor(Color.white);
                    }
                    else {
                        go.setColor(Color.black);
                    }
                    go.fillRect(i, j, 1, 1);
                }
            }
            this.start();
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }
}
