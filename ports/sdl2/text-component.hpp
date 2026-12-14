#pragma once
#include "awt.hpp"

struct TextComponent {
    Rectangle bounds;
    std::string text;
    std::size_t selectedBegin = 0, selectedEnd = 0;
    bool active = false;
    bool multiline;

    explicit TextComponent(bool multiline_) : multiline(multiline_) {}
    void reshape(int x, int y, int w, int h) { this->bounds.reshape(x, y, w, h); }
    void move(int x, int y) { this->bounds.x = x; this->bounds.y = y; }
    void setText(const std::string& value) { this->text = value; this->select(text.size(), text.size()); }
    const std::string& getText() const { return this->text; }
    void select(std::size_t x, std::size_t y) { selectedBegin = x; selectedEnd = y; }
    void selectAll() { select(0, text.size()); }
    void requestFocus() { this->active = true; SDL_StartTextInput(); }
    void blur() {
        if (this->active) SDL_StopTextInput();
        this->active = false;
    }
    void focusAtEnd() {
        this->select(text.size(), text.size());
        this->requestFocus();
    }
    void replace(const std::string& value) {
        this->text.replace(selectedBegin, selectedEnd - selectedBegin, value);
        this->select(selectedBegin + value.size(), selectedBegin + value.size());
    }
    void keyDown(int key) {
        if (key == 8) {
            if (selectedBegin == selectedEnd && selectedBegin > 0) {
                do { --selectedBegin; }
                while (selectedBegin > 0 && (text[selectedBegin] & 0xc0) == 0x80);
            }
            this->replace("");
        } else if (key == 10 && this->multiline) {
            this->replace("\n");
        } else if (key == 'a' && (SDL_GetModState() & (KMOD_CTRL | KMOD_GUI))) {
            this->selectAll();
        }
    }
    void draw(Graphics& g) const {
        if (bounds.x >= 400) return;
        g.setColor(Color::white);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setColor(Color::lightGray);
        g.drawRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1);
        g.setColor(Color::black);
        g.setFont(Font("System", 0, 12));
        int y = bounds.y + 16;
        std::size_t first = 0;
        for (std::size_t i = 0; i <= text.size(); ++i) {
            if (i == text.size() || text[i] == '\n' ||
                (multiline && g.getFontMetrics().stringWidth(text.substr(first, i - first)) > bounds.width - 12 &&
                 (text[i] & 0xc0) != 0x80)) {
                if (y >= bounds.y + bounds.height - 1) break;
                g.drawString(text.substr(first, i - first), bounds.x + 5, y);
                if (i == text.size() && active) {
                    const int caret = bounds.x + 5 + g.getFontMetrics().stringWidth(text.substr(first, i - first));
                    g.drawLine(caret, y - 10, caret, y);
                }
                first = i < text.size() && text[i] == '\n' ? i + 1 : i;
                y += 15;
            }
        }
    }
};
