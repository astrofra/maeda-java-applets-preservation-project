#include "audio.hpp"
#include <algorithm>
#include <fstream>
#include <iterator>
#include <memory>
#include <stdexcept>

namespace {
std::uint32_t big32(const std::uint8_t* bytes) {
    return std::uint32_t(bytes[0]) << 24 | std::uint32_t(bytes[1]) << 16 |
           std::uint32_t(bytes[2]) << 8 | bytes[3];
}

std::vector<std::uint8_t> readAU(std::istream& source) {
    const std::vector<std::uint8_t> input((std::istreambuf_iterator<char>(source)), {});
    if (input.size() < 24 || big32(input.data()) != 0x2e736e64 ||
        big32(&input[12]) != 1 || big32(&input[16]) != 8000 || big32(&input[20]) != 1) {
        throw std::runtime_error("Expected a mono 8 kHz µ-law AU");
    }
    const auto offset = big32(&input[4]);
    const auto declared = big32(&input[8]);
    if (offset < 24 || offset >= input.size()) throw std::runtime_error("Invalid AU sample offset");
    const std::size_t count = declared == 0xffffffff ? input.size() - offset : declared;
    if (count > input.size() - offset || count == 0) throw std::runtime_error("Invalid AU sample length");
    std::vector<std::uint8_t> output;
    output.reserve(count * 2);
    for (std::size_t i = offset; i < offset + count; ++i) {
        const auto code = std::uint8_t(~input[i]);
        const int magnitude = (((code & 15) << 3) + 0x84) << ((code & 0x70) >> 4);
        const std::uint16_t pcm = (code & 0x80) ? 0x84 - magnitude : magnitude - 0x84;
        output.push_back(pcm & 255);
        output.push_back(pcm >> 8);
    }
    return output;
}
}

GameAudio::~GameAudio() { if (device_) SDL_CloseAudioDevice(device_); }

void GameAudio::load(const std::string& base) {
    std::vector<std::string> names;
    for (int i = 1; i <= 12; ++i) names.push_back(std::to_string(i) + "a");
    for (int i = 1; i <= 8; ++i) names.push_back(std::to_string(i) + "b");
    for (int i = 1; i <= 13; ++i) names.push_back("x" + std::to_string(i));
    for (const auto& name : names) {
        const auto resource = "aunotes4/" + name + ".au";
        const auto original = base + resource;
        std::ifstream source(original, std::ios::binary);
        auto& sample = samples_[resource];
        if (source) {
            try { sample.bytes = readAU(source); }
            catch (const std::exception& error) { throw std::runtime_error(original + ": " + error.what()); }
        } else {
            const auto wav = base + "reconstructed/aunotes4/" + name + ".wav";
            SDL_AudioSpec format;
            Uint8* buffer = nullptr;
            Uint32 length = 0;
            if (!SDL_LoadWAV(wav.c_str(), &format, &buffer, &length)) {
                throw std::runtime_error(wav + ": " + SDL_GetError());
            }
            const std::unique_ptr<Uint8, decltype(&SDL_FreeWAV)> data(buffer, SDL_FreeWAV);
            if (format.freq != 8000 || format.channels != 1 || format.format != AUDIO_S16LSB || length == 0) {
                throw std::runtime_error(wav + ": expected mono 8 kHz PCM16");
            }
            sample.bytes.assign(buffer, buffer + length);
        }
        sample.position = sample.bytes.size();
    }
}

void GameAudio::prepare() {
    if (device_) return;
    if (SDL_InitSubSystem(SDL_INIT_AUDIO) != 0) throw std::runtime_error(SDL_GetError());
    SDL_AudioSpec format{};
    format.freq = 8000;
    format.channels = 1;
    format.samples = 512;
    format.format = AUDIO_S16LSB;
    format.callback = mix;
    format.userdata = this;
    device_ = SDL_OpenAudioDevice(nullptr, 0, &format, nullptr, 0);
    if (!device_) throw std::runtime_error(SDL_GetError());
    SDL_PauseAudioDevice(device_, 0);
}

GameAudio::Sound GameAudio::sound(const std::string& resource) const {
    if (!samples_.count(resource)) throw std::runtime_error("Unknown note: " + resource);
    return resource;
}

void GameAudio::play(const Sound& sound) {
    if (!device_) return;
    SDL_LockAudioDevice(device_);
    samples_.at(sound).position = 0;
    ++submissions_;
    SDL_UnlockAudioDevice(device_);
}

void GameAudio::stopAll() {
    if (!device_) return;
    SDL_LockAudioDevice(device_);
    for (auto& pair : samples_) pair.second.position = pair.second.bytes.size();
    SDL_UnlockAudioDevice(device_);
}

void GameAudio::mix(void* userdata, Uint8* output, int length) {
    auto& audio = *static_cast<GameAudio*>(userdata);
    SDL_memset(output, 0, length);
    for (auto& pair : audio.samples_) {
        auto& sample = pair.second;
        const auto count = std::min(sample.bytes.size() - sample.position, std::size_t(length));
        if (count) {
            SDL_MixAudioFormat(output, sample.bytes.data() + sample.position, AUDIO_S16LSB, count, SDL_MIX_MAXVOLUME);
            sample.position += count;
        }
    }
}
