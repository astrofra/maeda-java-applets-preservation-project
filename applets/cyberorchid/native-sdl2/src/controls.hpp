#pragma once
#include "orchid.hpp"

namespace cyberorchid {

struct MyControl {
    Rectangle bds;
    Orchid& f;
    float curval = 0.0f;
    std::string title;

    virtual ~MyControl() = default;

    explicit MyControl(Orchid& ff) : f(ff) {
        this->title = "Unknown:";
    }

    void DrawLabel(Graphics& gr, int x, int y, int w, int h) {
        Font f = Font("System", 0, 9);
        gr.setColor(Color::white);
        gr.setFont(f);
        gr.drawString(this->title, x - gr.getFontMetrics().stringWidth(this->title) - 4, y + h - 5);
    }

    virtual void Draw(Graphics& gr, int x, int y, int w, int h) {
    }

    virtual float calcval(int x, int y) {
        float v = (float)(x - this->bds.x) / (float)this->bds.width;
        if (v < 0.0f) {
            v = 0.0f;
        }
        if (v > 1.0f) {
            v = 1.0f;
        }
        return v;
    }

    virtual bool HitTest(int x, int y) {
        return x >= this->bds.x - 4 && x - this->bds.x < this->bds.width + 4 && y >= this->bds.y - 8 && y - this->bds.y < this->bds.height + 2;
    }

    virtual void dochange(Graphics& gr, float val) {
    }

    virtual bool MouseDown(Graphics& gr, int x, int y) {
        float newval = this->calcval(x, y);
        if (newval != this->curval) {
            this->drawthumb(gr, this->curval, true);
            this->curval = newval;
            this->drawthumb(gr, this->curval, false);
            this->dochange(gr, this->curval);
            return true;
        }
        return false;
    }

    virtual bool MouseMoved(Graphics& gr, int x, int y) {
        float newval = this->calcval(x, y);
        if (newval != this->curval) {
            this->drawthumb(gr, this->curval, true);
            this->curval = newval;
            this->drawthumb(gr, this->curval, false);
            this->dochange(gr, this->curval);
            return true;
        }
        return false;
    }

    virtual bool MouseUp(Graphics& gr, int x, int y) {
        return false;
    }

    virtual void drawthumb(Graphics& g, float val, bool erasep) {
        int xval = (int)((float)(this->bds.width - 8) * val) + this->bds.x;
        if (erasep) {
            g.setColor(Color::darkGray);
            g.fillRect(xval, this->bds.y, 8, 8);
        } else {
            g.setColor(Color::white);
            g.fillOval(xval + 1, this->bds.y + 1, 6, 6);
            g.setColor(Color::gray);
            g.drawOval(xval + 1, this->bds.y + 1, 5, 5);
        }
    }
};

struct SliderQuantity : MyControl {
    std::array<int, 30> a0{}, a1{}, a2{}, a3{}, a4{};

    void drawnum(Graphics& g, int n, int x, int y) {
        int j = 0;
        int ind = n * 3;
        if (n > 9) {
            return;
        }
        int i = 0;
        while (i < 3) {
            if (this->a0[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this->a1[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this->a2[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this->a3[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
        i = 0;
        while (i < 3) {
            if (this->a4[i + ind] == 1) {
                g.drawLine(x + i, y + j, x + i, y + j);
            }
            ++i;
        }
        ++j;
    }

    explicit SliderQuantity(Orchid& ff) : MyControl(ff) {
        std::array<int, 30> nArray{};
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
        this->a0 = nArray;
        std::array<int, 30> nArray2{};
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
        this->a1 = nArray2;
        std::array<int, 30> nArray3{};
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
        this->a2 = nArray3;
        std::array<int, 30> nArray4{};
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
        this->a3 = nArray4;
        std::array<int, 30> nArray5{};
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
        this->a4 = nArray5;
        this->curval = 0.0f;
        this->title = "Quantity:";
    }

    void drawthumb(Graphics& gr, float val, bool erasep) override {
        int xval = (int)((float)(this->bds.width - 8) * val) + this->bds.x;
        if (erasep) {
            gr.setColor(Color::darkGray);
            gr.fillRect(this->bds.x, this->bds.y, this->bds.width, 8);
        } else {
            int x = this->bds.x;
            int y = this->bds.y;
            int w = this->bds.width;
            int h = this->bds.height;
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
                    gr.setColor(Color::white);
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

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        float segs = 9.0f;
        this->bds = Rectangle(x, y, w, h);
        gr.setColor(Color::darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color::gray);
        gr.fillRect(x, y + 8, w, 8);
        int seglen = (int)((float)w / segs);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * w) / segs);
            float val = (float)i / (segs - 1.0f);
            gr.setColor(Color::black);
            int segw = (int)((float)((i + 1) * w) / segs - (float)left) - 1;
            if (i == (int)segs - 1) {
                gr.fillRect(left + x, y + 8, w - left, 8);
            } else {
                gr.fillRect(left + x, y + 8, segw, 8);
            }
            gr.setColor(Color::white);
            this->drawnum(gr, i + 1, left + x + 1 + segw / 2 - 2, 8 + y + 2);
            ++i;
        }
        this->drawthumb(gr, this->curval, false);
        this->DrawLabel(gr, x, y, w, h);
    }
};

struct SliderScale : MyControl {
    explicit SliderScale(Orchid& ff) : MyControl(ff) {
        this->curval = 0.0f;
        this->title = "Scale:";
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        float segs = 7.0f;
        this->bds = Rectangle(x, y, w, h);
        gr.setColor(Color::darkGray);
        gr.fillRect(x, y, w, 8);
        gr.setColor(Color::gray);
        gr.fillRect(x, y + 8, w, 8);
        gr.setColor(Color::white);
        int i = 0;
        while (i < (int)segs) {
            int left = (int)((float)(i * w) / segs);
            gr.fillRect(left + x, 8 + (7 - i) + y, (int)((float)((i + 1) * w) / segs - (float)left), 8 - (7 - i));
            ++i;
        }
        this->drawthumb(gr, this->curval, false);
        this->DrawLabel(gr, x, y, w, h);
    }
};

struct SliderBackColor : MyControl {
    explicit SliderBackColor(Orchid& ff) : MyControl(ff) {
        this->curval = ff.bkgndcolorval;
        this->title = "Background:";
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        int left;
        float segs = 10.0f;
        this->bds = Rectangle(x, y, w, h);
        this->curval = this->f.bkgndcolorval;
        gr.setColor(Color::darkGray);
        gr.fillRect(x, y, w, 8);
        int i = 0;
        while (i < (int)segs) {
            left = (int)((float)(i * w / 2) / segs);
            float val = (float)i / (segs - 1.0f);
            gr.setColor(Color(int(val * 255 + 0.5f), int(val * 255 + 0.5f), int(val * 255 + 0.5f)));
            gr.fillRect(left + x, y + 8, (int)((float)((i + 1) * w / 2) / segs - (float)left), 8);
            ++i;
        }
        segs = 30.0f;
        i = 0;
        while (i < (int)segs) {
            left = (int)((float)(i * w / 2) / segs);
            gr.setColor(Color::getHSBColor((float)i / segs, 1.0f, 1.0f));
            if (i == (int)segs - 1) {
                gr.fillRect(left + x + w / 2, y + 8, w - left - w / 2, 8);
            } else {
                gr.fillRect(left + x + w / 2, y + 8, (int)((float)((i + 1) * w / 2) / segs - (float)left), 8);
            }
            ++i;
        }
        this->drawthumb(gr, this->curval, false);
        this->DrawLabel(gr, x, y, w, h);
    }

    void dochange(Graphics& gr, float val) override {
        if (this->curval >= 1.0f) {
            this->curval = 0.999999f;
        }
        this->f.setBkgndColorVal(this->curval);
    }
};

struct SliderPlainScale : SliderScale {
    explicit SliderPlainScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.relorchscale;
    }

    void dochange(Graphics& gr, float val) override {
        this->f.relorchscale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.relorchscale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderArrxQty : SliderQuantity {
    explicit SliderArrxQty(Orchid& ff) : SliderQuantity(ff) {
        this->curval = this->f.maxorcharrx;
        this->title = "X-qty:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.maxorcharrx = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.maxorcharrx;
        SliderQuantity::Draw(gr, x, y, w, h);
    }
};

struct SliderArryQty : SliderQuantity {
    explicit SliderArryQty(Orchid& ff) : SliderQuantity(ff) {
        this->curval = this->f.maxorcharry;
        this->title = "Y-qty:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.maxorcharry = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.maxorcharry;
        SliderQuantity::Draw(gr, x, y, w, h);
    }
};

struct SliderCloudQty : SliderScale {
    explicit SliderCloudQty(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.maxorchcloud;
        this->title = "Amount:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.generateCLOUD(val);
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.maxorchcloud;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderRotQty : SliderQuantity {
    explicit SliderRotQty(Orchid& ff) : SliderQuantity(ff) {
        this->curval = this->f.frotcount;
        this->title = "Quantity:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.frotcount = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.frotcount;
        SliderQuantity::Draw(gr, x, y, w, h);
    }
};

struct SliderRotOrient : SliderScale {
    explicit SliderRotOrient(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.frotorient;
        this->title = "Orientation:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.frotorient = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.frotorient;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderRotScale : SliderScale {
    explicit SliderRotScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.frotscale;
        this->title = "Scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.frotscale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.frotscale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderBurstBaseScale : SliderScale {
    explicit SliderBurstBaseScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.scbasescale;
        this->title = "Min-scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.scbasescale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.scbasescale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderBurstMaxScale : SliderScale {
    explicit SliderBurstMaxScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.scmaxscale;
        this->title = "Max-scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.scmaxscale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.scmaxscale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderRotBaseScale : SliderScale {
    explicit SliderRotBaseScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.rotbasescale;
        this->title = "Min-scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.rotbasescale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.rotbasescale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderRotMaxScale : SliderScale {
    explicit SliderRotMaxScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.rotmaxscale;
        this->title = "Max-scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.rotmaxscale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.rotmaxscale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderFreehBaseScale : SliderScale {
    explicit SliderFreehBaseScale(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.fhbasescale;
        this->title = "Base-scale:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.fhbasescale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.fhbasescale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderTreeWidth : SliderScale {
    explicit SliderTreeWidth(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.fhtreescale;
        this->title = "Tree W:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.fhtreescale = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.fhtreescale;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct SliderTreeHeight : SliderScale {
    explicit SliderTreeHeight(Orchid& ff) : SliderScale(ff) {
        this->curval = this->f.maxorcharry;
        this->title = "Tree H:";
    }

    void dochange(Graphics& gr, float val) override {
        this->f.maxorcharry = val;
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        this->curval = this->f.maxorcharry;
        SliderScale::Draw(gr, x, y, w, h);
    }
};

struct CyberEraser : MyControl {
    explicit CyberEraser(Orchid& ff) : MyControl(ff) {
        this->curval = 0.0f;
        this->title = "Erase All";
    }

    void DrawLabel(Graphics& gr, int x, int y, int w, int h) {
        Font f = Font("System", 0, 9);
        gr.setColor(Color::white);
        gr.setFont(f);
        gr.drawString(this->title, x + w / 2 - gr.getFontMetrics().stringWidth(this->title) / 2, y + h - 5);
    }

    void Draw(Graphics& gr, int x, int y, int w, int h) override {
        gr.setColor(Color::darkGray);
        gr.fillRect(x, y, w, h);
        this->bds = Rectangle(x, y, w, h);
        this->DrawLabel(gr, x, y, w, h);
    }

    bool MouseDown(Graphics& gr, int x, int y) override {
        gr.setColor(Color::lightGray);
        gr.fillRect(this->bds.x, this->bds.y, this->bds.width, this->bds.height);
        this->DrawLabel(gr, this->bds.x, this->bds.y, this->bds.width, this->bds.height);
        return false;
    }

    bool MouseUp(Graphics& gr, int x, int y) override {
        gr.setColor(Color::darkGray);
        gr.fillRect(this->bds.x, this->bds.y, this->bds.width, this->bds.height);
        this->DrawLabel(gr, this->bds.x, this->bds.y, this->bds.width, this->bds.height);
        if (this->f.fhcount != 0) {
            this->f.fhcount = 0;
            return true;
        }
        return false;
    }

    bool MouseMoved(Graphics& gr, int x, int y) override {
        return false;
    }
};

}
