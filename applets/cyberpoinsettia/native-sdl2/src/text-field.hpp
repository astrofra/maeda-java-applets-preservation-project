#pragma once
#include "plant.hpp"

namespace poinsettia {

struct TextField3 {
    std::string s;
    bool activep = false, refrp = false;
    Image im{nullptr, SDL_FreeSurface};
    std::unique_ptr<Graphics> offg;
    int x = 0, y = 0, w = 0, h = 24;
    Font f;
    TextField3* next = nullptr;
    int selstart = -1, selend = -1, insert = 0, msselstart = 0;

    void setnext(TextField3* tf) {
        this->next = tf;
    }

    std::string getText() {
        return this->s;
    }

    void deselect() {
        this->activep = false;
        this->insert = 0;
    }

    void selectAll() {
        this->selstart = 0;
        this->insert = this->selend = int(this->s.size());
        this->activep = true;
    }

    void setText(std::string ss) {
        this->s = ss;
        this->insert = int(ss.size());
        this->selectAll();
    }

    TextField3(std::string is, int ix, int iy, int iw) {
        this->w = iw;
        this->x = ix;
        this->y = iy;
        this->f = Font("System", 0, 12);
        this->refrp = true;
        this->setText(is);
    }

    void paint(Graphics& g) {
        if (!this->im) {
            this->im = createImage(this->w, this->h);
            this->offg.reset(new Graphics(Graphics::forImage(this->im, g.typeface())));
        }
        bool blinkp = wallClock % 1000LL > 500LL;
        int selstart2 = this->selstart;
        int selend2 = this->selend;
        int insert2 = this->insert;
        if (this->selend != -1 && selend2 < selstart2) {
            int a = selend2;
            selend2 = selstart2;
            selstart2 = a;
            insert2 = selend2;
        }
        this->offg->setColor(Color::white);
        this->offg->fillRect(1, 1, this->w - 2, this->h - 2);
        this->offg->setColor(Color::gray);
        this->offg->drawRect(0, 0, this->w - 1, this->h - 1);
        this->offg->setColor(Color::black);
        this->offg->setFont(this->f);
        int xx = 4;
        int yy = this->h - 8;
        if (!this->activep) {
            this->offg->drawString(this->s, xx, yy);
            this->offg->finish();
        g.drawImage(this->im, this->x, this->y, this);
            return;
        }
        int selx0 = 0;
        int selx1 = 0;
        int i = 0;
        while (i < int(this->s.size())) {
            if (i == selstart2) {
                selx0 = xx;
            }
            if (i == selend2) {
                selx1 = xx;
            }
            std::string c = this->s.substr(i, (i + 1) - (i));
            this->offg->setColor(Color::black);
            this->offg->drawString(c, xx, yy);
            if (i == insert2 && selend2 == -1) {
                this->offg->drawLine(xx, yy + 1, xx + 2, yy + 3);
                this->offg->drawLine(xx, yy + 1, xx - 2, yy + 3);
                this->offg->drawLine(xx - 2, yy + 3, xx + 2, yy + 3);
                if (blinkp) {
                    this->offg->setColor(Color::gray);
                    this->offg->drawLine(xx, yy, xx, yy - 12);
                    this->offg->setColor(Color::black);
                }
            }
            xx += this->offg->getFontMetrics().stringWidth(c);
            ++i;
        }
        if (i == insert2) {
            if (i == selstart2) {
                selx0 = xx;
            }
            if (i == selend2) {
                selx1 = xx;
            }
            if (selend2 == -1) {
                this->offg->drawLine(xx, yy + 1, xx + 2, yy + 3);
                this->offg->drawLine(xx, yy + 1, xx - 2, yy + 3);
                this->offg->drawLine(xx - 2, yy + 3, xx + 2, yy + 3);
                if (blinkp) {
                    this->offg->setColor(Color::gray);
                    this->offg->drawLine(xx, yy, xx, yy - 12);
                    this->offg->setColor(Color::black);
                }
            }
        }
        if (selend2 != -1) {
            if (selx1 < selx0) {
                int a = selx1;
                selx1 = selx0;
                selx0 = a;
            }
            this->offg->finish();
            for (int j = 2; j < this->h - 2; ++j) {
                auto* row = reinterpret_cast<std::uint32_t*>(static_cast<std::uint8_t*>(this->im->pixels) + j * this->im->pitch);
                for (int i = std::max(0, selx0); i < std::min(this->w, selx1); ++i) row[i] ^= 0x00ffffff;
            }
        }
        this->offg->finish();
        g.drawImage(this->im, this->x, this->y, this);
        this->refrp = false;
    }

    void dodelete() {
        int slen = int(this->s.size());
        if (this->selend != -1) {
            this->adjsel();
            this->s = this->s.substr(0, this->selstart) + this->s.substr(this->selend, (slen) - (this->selend));
            this->insert = this->selstart;
            this->selstart = -1;
            this->selend = -1;
            return;
        }
        if (this->insert != 0) {
            if (this->insert == slen) {
                this->s = this->s.substr(0, (slen - 1) - (0));
                --this->insert;
                return;
            }
            this->s = this->s.substr(0, (this->insert - 1) - (0)) + this->s.substr(this->insert + 1, (slen) - (this->insert + 1));
            --this->insert;
        }
    }

    void doinsert(char key) {
        int slen;
        if (this->selend != -1) {
            this->dodelete();
        }
        if ((slen = int(this->s.size())) >= 64) {
            return;
        }
        if (this->insert == 0) {
            this->s = key + this->s;
            ++this->insert;
            return;
        }
        if (this->insert == slen) {
            this->s = this->s + key;
            ++this->insert;
            return;
        }
        this->s = this->s.substr(0, (this->insert) - (0)) + key + this->s.substr(this->insert, (slen) - (this->insert));
        ++this->insert;
    }

    void keyDown(int key) {
        if (!this->activep) {
            return;
        }
        switch (key) {
            case 9: {
                if (!this->next) break;
                this->deselect();
                this->next->selectAll();
                break;
            }
            case 1006: {
                --this->insert;
                if (this->insert < 0) {
                    this->insert = 0;
                }
                this->refrp = true;
                break;
            }
            case 1007: {
                ++this->insert;
                if (this->insert > int(this->s.size())) {
                    this->insert = int(this->s.size());
                }
                this->refrp = true;
                break;
            }
            case 8:
            case 127: {
                this->dodelete();
                this->refrp = true;
                break;
            }
            default: {
                this->doinsert((char)key);
                this->refrp = true;
            }
            case 10:
            case 13: break;
        }
        this->selend = -1;
    }

    int getpt(int mx, int my) {
        int xx = 4 + this->x;
        int dist = 0;
        bool foundp = false;
        int insert2 = 0;
        int slen = int(this->s.size());
        if (mx > this->x && my > this->y && mx < this->x + this->w && my < this->y + this->h) {
            if (!this->offg) return 0;
            int i = 0;
            while (i < slen) {
                std::string c = this->s.substr(i, (i + 1) - (i));
                if (mx > xx) {
                    insert2 = i;
                    foundp = true;
                    dist = mx - xx;
                }
                if (foundp && xx - mx < dist) {
                    insert2 = i;
                }
                xx += this->offg->getFontMetrics().stringWidth(c);
                ++i;
            }
            if (foundp && xx - mx < dist) {
                insert2 = i;
            }
            return insert2;
        }
        if (my < this->y + 24 && mx < this->x) {
            return 0;
        }
        return slen;
    }

    bool mouseDown(int mx, int my) {
        this->selend = -1;
        if (mx > this->x && my > this->y && mx < this->x + this->w && my < this->y + this->h) {
            this->msselstart = this->selstart = (this->insert = this->offg ? this->getpt(mx, my) : 0);
            this->activep = true;
            return true;
        }
        this->activep = false;
        return false;
    }

    void adjsel() {
        if (this->selend != -1 && this->selend < this->selstart) {
            int a = this->selend;
            this->selend = this->selstart;
            this->selstart = a;
            this->insert = this->selend;
        }
    }

    void mouseDrag(int mx, int my) {
        if (!this->activep) {
            return;
        }
        this->selend = this->getpt(mx, my);
        if (this->selend == this->selstart) {
            this->selend = -1;
            this->insert = this->selstart;
            return;
        }
        this->insert = this->selend;
    }

    void mouseUp(int x, int y) {
        if (!this->activep) {
            return;
        }
        this->adjsel();
    }
};

}
