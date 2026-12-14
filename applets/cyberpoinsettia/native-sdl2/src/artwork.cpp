#include "panels.hpp"

AppletPage page() { return {"CyberPoinsettia", 400, 420, true}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new poinsettia::Poinsettia);
}
