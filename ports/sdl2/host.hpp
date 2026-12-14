#pragma once

#include "awt.hpp"

class Artwork {
public:
    virtual ~Artwork() = default;
    virtual void init(const std::string& resources) = 0;
    virtual bool run(Graphics& graphics, std::int64_t wallTime, double monotonicTime) = 0;
    virtual void handleEvent(Event event, std::int64_t time) = 0;
    virtual int inspect(int field) const = 0;
    virtual void command(int) {}
    virtual void textInput(const char*) {}
    virtual void setDeterministic(bool) {}
    virtual bool advanceBeforeInput() const { return false; }
};

struct AppletPage {
    const char* title;
    int width, height;
    bool needsTypeface;
};

AppletPage page();
std::unique_ptr<Artwork> makeArtwork();
