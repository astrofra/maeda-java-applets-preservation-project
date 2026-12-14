/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Random;

class imdapanel
extends IdlePanel {
    boolean debugp = false;
    Ctm ai;
    int[] pn = new int[]{3, 4, 4, 4, 3, 3, 4};
    float[][] px = new float[7][5];
    float[][] py = new float[7][5];
    Image gim;
    Applet app;
    String str = "INTERMEDIADESIGNASSOCIATION";
    tpack[][] tp = new tpack[30][7];
    float[][] ps = new float[][]{{0.0f, 0.0f, 500.0f, 0.0f, 0.0f, 500.0f}, {0.0f, 500.0f, 250.0f, 250.0f, 250.0f, 750.0f, 0.0f, 1000.0f}, {0.0f, 1000.0f, 500.0f, 500.0f, 750.0f, 750.0f, 500.0f, 1000.0f}, {500.0f, 500.0f, 750.0f, 750.0f, 1000.0f, 500.0f, 750.0f, 250.0f}, {1000.0f, 0.0f, 1000.0f, 500.0f, 750.0f, 250.0f}, {500.0f, 1000.0f, 1000.0f, 500.0f, 1000.0f, 1000.0f}, {250.0f, 250.0f, 250.0f, 750.0f, 1000.0f, 0.0f, 500.0f, 0.0f}};
    float scinit = 1.0f;
    Image jmim;
    int jmimw = 52;
    int jmimh = 10;
    Image im;
    Graphics offg;
    int showind;
    int gimx;
    int gimy;
    int shsel;
    Color bgcol = Color.black;
    Color fgcol = Color.white;
    int cycle;
    int scrollx;
    int scrolly;
    int maxbuf;
    int maxbufactive;
    public fatom[][] fpos;
    public fatom[][] frot;
    public fatom[] ffgcol;
    public char[] fchar;
    Random ran = new Random();
    int sn;
    int cbw;
    int cbh;
    int cbx;
    int cby;
    int lastmx = -1;
    int lastmy;
    boolean lastmbutton = false;
    Color ltgray = new Color(247, 247, 247);

    public void vp(float[] s) {
        int i = 0;
        while (i < 5) {
            System.out.println(s[i]);
            ++i;
        }
    }

    public imdapanel(Applet a) {
        int j;
        this.app = a;
        this.str = this.str("text");
        this.str = "XINTERXMEDIAXDESIGNXASSOCIATION";
        System.out.println("Copyright (C)1998 MAEDASTUDIO LLP. All Rights Reserved.");
        this.animateinit();
        this.ai = new Ctm();
        int i = 0;
        while (i < 30) {
            j = 0;
            while (j < 7) {
                this.tp[i][j] = new tpack();
                this.tp[i][j].tx = this.ps[j][0];
                this.tp[i][j].ty = this.ps[j][1];
                this.tp[i][j].rot = 0.0f;
                this.tp[i][j].sc = this.scinit;
                ++j;
            }
            ++i;
        }
        j = 0;
        while (j < 7) {
            i = 0;
            while (i < this.pn[j]) {
                this.px[j][i] = this.ps[j][i * 2] - this.ps[j][0];
                this.py[j][i] = this.ps[j][i * 2 + 1] - this.ps[j][1];
                ++i;
            }
            ++j;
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
        i = 0;
        while (i < 30) {
            j = 0;
            while (j < 7) {
                this.tp[i][j].calcrefv();
                ++j;
            }
            ++i;
        }
    }

    public void sp(String s) {
        System.out.println(s);
    }

    public boolean keyDown(Event ev, int key) {
        int i;
        int dx = 0;
        int dy = 0;
        int d = 1;
        float r = 0.0f;
        float dr = 45.0f;
        switch (key) {
            case 112: {
                System.out.println("    n = " + this.showind + ";");
                i = 0;
                while (i < 7) {
                    System.out.println("    tp[n][" + i + "].ref=" + this.tp[this.showind][i].ref + "; tp[n][" + i + "].tx=" + this.tp[this.showind][i].tx + "; tp[n][" + i + "].ty=" + this.tp[this.showind][i].ty + "; tp[n][" + i + "].rot=" + this.tp[this.showind][i].rot + ";");
                    ++i;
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
            }
        }
        this.sp(this.showind + "+" + this.shsel);
        this.tp[this.showind][this.shsel].tx += (float)dx;
        this.tp[this.showind][this.shsel].ty += (float)dy;
        this.tp[this.showind][this.shsel].rot += r;
        if (key >= 65 && key <= 90) {
            if (!this.debugp) {
                i = 0;
                while (i < this.maxbufactive) {
                    this.transit2(i, this.str.charAt((this.cycle + i) % this.maxbufactive));
                    ++i;
                }
            } else {
                this.transit2(0, (char)key);
            }
            this.scrolly = 0;
            this.scrollx = 0;
            ++this.cycle;
        }
        return true;
    }

    public boolean mouseDown(Event ev, int x, int y) {
        return true;
    }

    public Color blend(Color c, Color c2, float per) {
        int bn;
        int gn;
        float r = c.getRed();
        float g = c.getGreen();
        float b = c.getBlue();
        float r2 = c2.getRed();
        float g2 = c2.getGreen();
        float b2 = c2.getBlue();
        int rn = (int)(r * per + (1.0f - per) * r2);
        if (rn < 0) {
            rn = 0;
        }
        if (rn > 255) {
            rn = 255;
        }
        if ((gn = (int)(g * per + (1.0f - per) * g2)) < 0) {
            gn = 0;
        }
        if (gn > 255) {
            gn = 255;
        }
        if ((bn = (int)(b * per + (1.0f - per) * b2)) < 0) {
            bn = 0;
        }
        if (bn > 255) {
            bn = 255;
        }
        return new Color(rn, gn, bn);
    }

    public void drawtang(Graphics g, tpack[] p, int orgx, int orgy, float mysc, Color fgcol, boolean fillp) {
        int j = 0;
        while (j < 7) {
            this.ai.push();
            this.ai.translate(orgx, orgy);
            this.ai.scale(mysc, mysc);
            this.ai.scale(p[j].sc, p[j].sc);
            this.ai.translate(p[j].tx, p[j].ty);
            this.ai.rotate(p[j].rot);
            this.ai.scale(p[j].refv / 100.0f, 1.0f);
            this.ai.moveto(this.px[j][0], this.py[j][0]);
            int i = 1;
            while (i < this.pn[j]) {
                this.ai.lineto(this.px[j][i], this.py[j][i]);
                ++i;
            }
            this.ai.lineto(this.px[j][0], this.py[j][0]);
            if (fillp) {
                g.setColor(fgcol);
                this.ai.fill(g);
            } else {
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
            ++j;
        }
    }

    public String str(String s) {
        String ms = this.app.getParameter(s);
        if (ms == null) {
            System.out.println("Error: couldn't get string '" + s + "'");
            return ":)";
        }
        return ms;
    }

    public void animate() {
        long t = System.currentTimeMillis();
        int i = 0;
        while (i < this.maxbufactive) {
            int j = 0;
            while (j < 7) {
                this.fpos[i][j].clock(t);
                this.frot[i][j].clock(t);
                this.ffgcol[i].clock(t);
                ++j;
            }
            ++i;
        }
    }

    public void animateinit() {
        this.maxbufactive = this.maxbuf = this.str.length();
        this.fpos = new fatom[this.maxbuf][7];
        this.frot = new fatom[this.maxbuf][7];
        this.ffgcol = new fatom[this.maxbuf];
        this.fchar = new char[this.maxbuf];
        int i = 0;
        while (i < this.maxbuf) {
            this.ffgcol[i] = new fatom(0, 0, 0, 0, 0, 0);
            this.ffgcol[i].doit(1000L, 500L);
            int j = 0;
            while (j < 7) {
                this.fpos[i][j] = new fatom(0, 0, 0, 0, 0, 0);
                this.frot[i][j] = new fatom(0, 0);
                this.fpos[i][j].doit(1000L, 500L);
                this.frot[i][j].doit(1000L, 500L);
                ++j;
            }
            ++i;
        }
    }

    public void dostep() {
        int i = 0;
        while (i < this.maxbufactive) {
            this.transit2(i, this.str.charAt((this.cycle + i) % this.maxbufactive));
            ++i;
        }
        ++this.cycle;
    }

    public void transit2(int n, char c) {
        int ind = c - 65 + 1;
        this.fchar[n] = c;
        this.showind = ind;
        int j = 0;
        while (j < 7) {
            if (n == this.maxbufactive - 1) {
                this.fpos[n][j].setposition(this.fpos[n][j].cx - (int)((float)(18 * this.maxbufactive) / 0.01f), this.fpos[n][j].cy, this.fpos[n][j].cz, (int)this.tp[ind][j].tx, (int)this.tp[ind][j].ty, (int)this.tp[ind][j].refv);
            } else {
                this.fpos[n][j].setposition(this.fpos[n][j].cx + 1800, this.fpos[n][j].cy, this.fpos[n][j].cz, (int)this.tp[ind][j].tx, (int)this.tp[ind][j].ty, (int)this.tp[ind][j].refv);
            }
            this.frot[n][j].setposition(this.frot[n][j].cx, this.frot[n][j].cy, (int)this.tp[ind][j].rot, (int)(this.ran.nextFloat() * 35.0f + 3.0f));
            this.fpos[n][j].doit(1500 + j * 50, 0L);
            this.frot[n][j].doit(1500 + j * 50, 0L);
            ++j;
        }
        if (c == 'X') {
            this.ffgcol[n].setposition(128, 128, 128, 255, 0, 0);
        } else {
            this.ffgcol[n].setposition(0, 0, 0, 0, 0, 0);
        }
        this.ffgcol[n].doit(1500 + j * 50, 0L);
    }

    public void redraw2(Graphics gv) {
    }

    public void redraw(Graphics gv) {
        Graphics g = this.offg;
        Rectangle r = this.bounds();
        g.setColor(Color.white);
        g.fillRect(0, 0, this.cbw, this.cbh);
        if (this.mbutton) {
            if (!this.lastmbutton) {
                this.lastmx = this.mx;
                this.lastmy = this.my;
            }
            this.scrollx += this.mx - this.lastmx;
            this.scrolly += this.my - this.lastmy;
        }
        this.lastmbutton = this.mbutton;
        this.lastmx = this.mx;
        this.lastmy = this.my;
        g.setColor(Color.black);
        if (!this.debugp) {
            int x;
            int j;
            Color fgcol;
            this.animate();
            int myxstep = 18;
            boolean fillp = false;
            int startx = (this.cbw - this.str.length() * myxstep) / 2 + 4;
            boolean hitdrawp = false;
            int hiti = -1;
            int hitn = (this.mx - startx) / myxstep;
            if (hitn >= 0 && hitn < this.maxbufactive) {
                if (this.mbutton) {
                    r.x = startx + myxstep * hitn;
                    r.width = myxstep;
                    g.setColor(this.ltgray);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
                hitdrawp = true;
                hiti = hitn;
            }
            int i = 0;
            while (i < this.maxbufactive) {
                fgcol = new Color(this.ffgcol[i].cx, this.ffgcol[i].cy, this.ffgcol[i].cz);
                j = 0;
                while (j < 7) {
                    this.tp[0][j].tx = this.fpos[i][j].cx;
                    this.tp[0][j].ty = this.fpos[i][j].cy;
                    this.tp[0][j].refv = this.fpos[i][j].cz;
                    this.tp[0][j].rot = this.frot[i][j].cx;
                    ++j;
                }
                x = startx + myxstep * i;
                fillp = this.mbutton;
                if (this.fchar[i] == 'X') {
                    fillp = true;
                }
                if (i == hiti) {
                    this.drawtang(g, this.tp[0], x, this.cby, 0.01f, Color.gray, false);
                } else {
                    this.drawtang(g, this.tp[0], x, this.cby, 0.01f, fgcol, fillp);
                }
                ++i;
            }
            if (hitdrawp && this.mbutton) {
                i = hiti;
                fgcol = new Color(this.ffgcol[i].cx, this.ffgcol[i].cy, this.ffgcol[i].cz);
                j = 0;
                while (j < 7) {
                    this.tp[0][j].tx = this.fpos[i][j].cx;
                    this.tp[0][j].ty = this.fpos[i][j].cy;
                    this.tp[0][j].refv = this.fpos[i][j].cz;
                    this.tp[0][j].rot = this.frot[i][j].cx;
                    ++j;
                }
                r.x = x = startx + myxstep * i;
                r.width = myxstep;
                float zoomsc = (float)Math.abs(this.my - this.cby) / 100.0f;
                this.drawtang(g, this.tp[0], x, this.cby - (int)(zoomsc * 100.0f), 0.01f + 0.2f * zoomsc, fgcol, this.fchar[i] != 'X');
            }
            if (this.ffgcol[this.maxbufactive - 1].finishedp()) {
                this.dostep();
            }
        } else {
            this.drawtang(g, this.tp[this.showind], this.scrollx + this.cbw / 4, this.scrolly + this.cbh / 4, 1.0f, Color.black, false);
        }
        g.setColor(Color.gray);
        g.drawRect(0, 0, this.cbw - 1, this.cbh - 1);
        g.drawImage(this.jmim, this.cbw - 56, this.cbh - 17, this);
        gv.drawImage(this.im, 0, 0, this);
    }

    public void paint(Graphics g) {
        Rectangle r = this.bounds();
        if (r.width > 1 && this.im == null) {
            this.im = this.createImage(r.width, r.height);
            this.offg = this.im.getGraphics();
            this.cbw = r.width;
            this.cbh = r.height;
            this.cby = this.cbh / 2;
            this.cbx = this.cbw / 2;
            char[] jmarr = new char[]{'\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0001', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000', '\u0000'};
            this.jmim = this.createImage(this.jmimw, this.jmimh);
            Graphics go = this.jmim.getGraphics();
            int k = 0;
            int j = 0;
            while (j < this.jmimh) {
                int i = 0;
                while (i < this.jmimw) {
                    if (jmarr[k] == '\u0000') {
                        go.setColor(Color.white);
                    } else {
                        go.setColor(Color.black);
                    }
                    go.fillRect(i, j, 1, 1);
                    ++i;
                    ++k;
                }
                ++j;
            }
            this.start();
        }
        g.setColor(Color.black);
        g.fillRect(0, 0, r.width, r.height);
    }
}
