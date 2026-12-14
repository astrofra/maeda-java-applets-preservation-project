#include "../../../cyberpoinsettia/native-sdl2/src/panels.hpp"

AppletPage page() { return {"CyberPoinsettia Pickup", 380, 420, true}; }
std::unique_ptr<Artwork> makeArtwork() {
    return std::unique_ptr<Artwork>(new poinsettia::PoinsettiaPickup);
}
