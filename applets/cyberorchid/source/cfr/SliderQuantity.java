/*
 * Decompiled with CFR 0.152.
 */
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

class SliderQuantity
extends MyControl {
    int[] a0;
    int[] a1;
    int[] a2;
    int[] a3;
    int[] a4;

    public void drawnum(Graphics g, int n, int x, int y) {
        int j = 0;
        int ind = n * 3;
        if (n > 9) {
            return;
        }
        int i = 0;
        while (i < 3) {
            if (this.a0[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this.a1[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this.a2[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this.a3[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this.a4[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
    }

    public SliderQuantity(Orchid ff) {
        super(ff);
        int[] nArray = new int[30];
        nArray[1] = 1;
        nArray[4] = 1;
        nArray[7] = 1;
        nArray[9] = 1;
        nArray[10] = 1;
        nArray[14] = 1;
        nArray[15] = 1;
        nArray[16] = 1;
        nArray[17] = 1;
        nArray[19] = 1;
        nArray[20] = 1;
        nArray[21] = 1;
        nArray[22] = 1;
        nArray[23] = 1;
        nArray[25] = 1;
        nArray[26] = 1;
        nArray[27] = 1;
        nArray[28] = 1;
        this.a0 = nArray;
        int[] nArray2 = new int[30];
        nArray2[0] = 1;
        nArray2[2] = 1;
        nArray2[4] = 1;
        nArray2[6] = 1;
        nArray2[8] = 1;
        nArray2[11] = 1;
        nArray2[12] = 1;
        nArray2[14] = 1;
        nArray2[15] = 1;
        nArray2[18] = 1;
        nArray2[23] = 1;
        nArray2[24] = 1;
        nArray2[26] = 1;
        nArray2[27] = 1;
        nArray2[29] = 1;
        this.a1 = nArray2;
        int[] nArray3 = new int[30];
        nArray3[0] = 1;
        nArray3[2] = 1;
        nArray3[4] = 1;
        nArray3[8] = 1;
        nArray3[10] = 1;
        nArray3[12] = 1;
        nArray3[13] = 1;
        nArray3[14] = 1;
        nArray3[15] = 1;
        nArray3[16] = 1;
        nArray3[18] = 1;
        nArray3[19] = 1;
        nArray3[22] = 1;
        nArray3[25] = 1;
        nArray3[28] = 1;
        nArray3[29] = 1;
        this.a2 = nArray3;
        int[] nArray4 = new int[30];
        nArray4[0] = 1;
        nArray4[2] = 1;
        nArray4[4] = 1;
        nArray4[7] = 1;
        nArray4[11] = 1;
        nArray4[14] = 1;
        nArray4[17] = 1;
        nArray4[18] = 1;
        nArray4[20] = 1;
        nArray4[22] = 1;
        nArray4[24] = 1;
        nArray4[26] = 1;
        nArray4[29] = 1;
        this.a3 = nArray4;
        int[] nArray5 = new int[30];
        nArray5[1] = 1;
        nArray5[4] = 1;
        nArray5[6] = 1;
        nArray5[7] = 1;
        nArray5[8] = 1;
        nArray5[9] = 1;
        nArray5[10] = 1;
        nArray5[14] = 1;
        nArray5[15] = 1;
        nArray5[16] = 1;
        nArray5[19] = 1;
        nArray5[20] = 1;
        nArray5[22] = 1;
        nArray5[24] = 1;
        nArray5[25] = 1;
        nArray5[27] = 1;
        nArray5[28] = 1;
        this.a4 = nArray5;
        this.curval = 0.0f;
        this.title = "Quantity:";
    }

    public void drawthumb(Graphics gr, float val, boolean erasep) {
        int xval = (int)((float)(this.bds.width - 8) * val) + this.bds.x;
        if (erasep) {
            gr.setColor(Color.darkGray);
            gr.fillRect(this.bds.x, this.bds.y, this.bds.width, 8);
        } else {
            int x = this.bds.x;
            int y = this.bds.y;
            int w = this.bds.width;
            int h = this.bds.height;
            float segs = 9.0f;
            if (val >= 1.0f) {
                val = 0.999f;
            }
            int j = (int)(val * 9.0f);
            int seglen = (int)((float)w / segs);
            int i = 0;
            while (i < (int)segs) {
                int left = (int)((float)(i * w) / segs);
                int segw = (int)((float)((i + 1) * w) / segs - (float)left) - 1;
                if (i == j) {
                    gr.setColor(Color.white);
                    if (i == (int)segs - 1) {
                        gr.fillRect(left + x + 1, y + 1, w - left - 2, 6);
                    } else if (i == 0) {
                        gr.fillRect(left + x + 1, y + 1, segw - 1, 6);
                    } else {
                        gr.fillRect(left + x, y + 1, segw, 6);
                    }
                }
                ++i;
            }
        }
    }

    public void Draw(Graphics gr, int x, int y, int w, int h) {
        float segs = 9.0f;
        this.bds = new Rectangle(x, y, w, h);
        gr.setColor(Color.darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color.gray);
        gr.fillRect(x, y + 8, w, 8);
        int seglen = (int)((float)w / segs);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * w) / segs);
            float val = (float)i / (segs - 1.0f);
            gr.setColor(Color.black);
            int segw = (int)((float)((i + 1) * w) / segs - (float)left) - 1;
            if (i == (int)segs - 1) {
                gr.fillRect(left + x, y + 8, w - left, 8);
            } else {
                gr.fillRect(left + x, y + 8, segw, 8);
            }
            gr.setColor(Color.white);
            this.drawnum(gr, i + 1, left + x + 1 + segw / 2 - 2, 8 + y + 2);
            ++i;
        }
        this.drawthumb(gr, this.curval, false);
        this.DrawLabel(gr, x, y, w, h);
    }
}

