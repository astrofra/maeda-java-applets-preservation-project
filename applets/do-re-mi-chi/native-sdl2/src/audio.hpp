#pragma once

#include <SDL.h>
#include <map>
#include <string>
#include <vector>

class GameAudio {
public:
    using Sound = std::string;
    GameAudio() = default;
    ~GameAudio();
    void load(const std::string& base);
    void prepare();
    Sound sound(const std::string& resource) const;
    void play(const Sound& sound);
    void stopAll();
    int count() const { return static_cast<int>(samples_.size()); }
    int submissions() const { return submissions_; }
private:
    struct Sample {
        std::vector<std::uint8_t> bytes;
        std::size_t position = 0;
    };
    static void mix(void*, Uint8*, int);
    SDL_AudioDeviceID device_ = 0;
    std::map<std::string, Sample> samples_;
    int submissions_ = 0;
};
