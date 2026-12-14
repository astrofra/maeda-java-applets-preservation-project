#pragma once
#include "plant.hpp"

#include <iomanip>
#include <sstream>

namespace poinsettia {

// Local counterpart of the recovered card encoding. The CGI transport remains
// in the archived Java classes.
struct CyberIOPoinsettia {
    std::vector<std::uint8_t> mybytes;
    std::size_t nbytes = 0;
    int growinc = 512;
    std::string pickupmsg;
    bool successp = false;

    int fixbyte(std::int8_t b) const { return b < 0 ? b + 256 : b; }

    bool pickuphex(const std::string& hd, EdelNode* nd, int maxnodes) {
        this->successp = false;
        this->mybytes.clear();
        this->nbytes = 0;
        int j = 0;
        try {
            if (hd.empty() || hd.size() % 2 != 0 || hd.size() > 32768) return false;
            while (j < int(hd.size())) {
                std::size_t parsed = 0;
                int value = std::stoi(hd.substr(j, 2), &parsed, 16);
                if (parsed != 2 || value < 0 || value > 255) return false;
                this->mybytes.push_back(std::uint8_t(value));
                j += 2;
            }
            std::vector<EdelNode> recovered(nd, nd + maxnodes);
            this->convertEdelnodesfrombytes(recovered.data(), maxnodes);
            auto text = this->bytegetstring();
            std::copy(recovered.begin(), recovered.end(), nd);
            this->pickupmsg = text;
            this->successp = true;
        } catch (const std::exception&) {
            log("Unable to parse hex stream.");
        }
        return this->successp;
    }

    std::string hexout() const {
        std::ostringstream stream;
        for (auto byte : this->mybytes) {
            stream << std::hex << std::setfill('0') << std::setw(2) << int(byte);
        }
        return stream.str();
    }

    void convertEdelnodes2bytes(const EdelNode* nd, int n) {
        int count = 0;
        int i = 0;
        while (i < n) {
            if (nd[i].inusep) ++count;
            ++i;
        }
        this->mybytes.clear();
        this->mybytes.reserve(64);
        this->nbytes = 0;
        this->byteaddshort(std::int16_t(count));
        i = 0;
        while (i < n) {
            const EdelNode& e = nd[i];
            if (e.inusep) {
                this->byteaddshort(std::int16_t(i));
                this->byteaddshort(std::int16_t(e.x));
                this->byteaddshort(std::int16_t(e.y));
                this->byteaddshort(std::int16_t(e.c));
                this->byteaddshort(std::int16_t(e.n));
                int j = 0;
                while (j < e.n) {
                    this->byteaddshort(std::int16_t(e.nodes[j]));
                    ++j;
                }
            }
            ++i;
        }
    }

    void convertEdelnodesfrombytes(EdelNode* nd, int n) {
        int i = 0;
        while (i < n) {
            nd[i].inusep = false;
            ++i;
        }
        this->nbytes = 0;
        const int count = this->bytegetshort();
        if (count < 1 || count > n) throw std::invalid_argument("Invalid card node count");
        int j = 0;
        while (j < count) {
            i = this->bytegetshort();
            if (i < 0 || i >= n || nd[i].inusep) throw std::invalid_argument("Invalid card node index");
            EdelNode& e = nd[i];
            e.inusep = true;
            e.x = this->bytegetshort();
            e.y = this->bytegetshort();
            e.c = (char)this->bytegetshort();
            e.n = this->bytegetshort();
            if (e.n < 0 || e.n > 5) throw std::invalid_argument("Invalid card node connections");
            int k = 0;
            while (k < e.n) {
                e.nodes[k] = this->bytegetshort();
                if (e.nodes[k] < 0 || e.nodes[k] >= n) throw std::invalid_argument("Invalid card connection");
                ++k;
            }
            ++j;
        }
        std::vector<bool> visited(n, false);
        this->checkTree(nd, visited, 0);
    }

    void checkTree(const EdelNode* nd, std::vector<bool>& visited, int i) const {
        if (!nd[i].inusep || visited[i]) throw std::invalid_argument("Invalid card tree");
        visited[i] = true;
        for (int k = 0; k < nd[i].n; ++k) this->checkTree(nd, visited, nd[i].nodes[k]);
    }

    void byteaddshort(std::int16_t value) { this->byteaddunichar(std::uint16_t(value)); }
    std::int16_t bytegetshort() { return std::int16_t(this->bytegetunichar()); }

    void byteaddunichar(std::uint16_t value) {
        this->mybytes.push_back(std::uint8_t(value >> 8));
        this->mybytes.push_back(std::uint8_t(value));
        this->nbytes += 2;
    }
    std::uint16_t bytegetunichar() {
        const auto high = this->mybytes.at(this->nbytes++);
        const auto low = this->mybytes.at(this->nbytes++);
        return std::uint16_t((int(high) << 8) | low);
    }
    void byteaddint(std::uint32_t value) {
        this->byteaddunichar(std::uint16_t(value >> 16));
        this->byteaddunichar(std::uint16_t(value));
    }
    std::uint32_t bytegetint() {
        auto high = this->bytegetunichar();
        auto low = this->bytegetunichar();
        return (std::uint32_t(high) << 16) | low;
    }

    void byteaddstring(const std::u16string& value) {
        this->byteaddshort(std::int16_t(value.size()));
        for (auto c : value) this->byteaddunichar(c);
    }

    std::string bytegetstring() {
        const auto len = this->bytegetshort();
        if (len < 0 || std::size_t(len) > (this->mybytes.size() - this->nbytes) / 2) throw std::invalid_argument("Invalid card text length");
        std::string text;
        for (int i = 0; i < len; ++i) {
            unsigned c = this->bytegetunichar();
            if (c >= 0xd800 && c <= 0xdbff && i + 1 < len) {
                const unsigned low = this->bytegetunichar();
                ++i;
                c = low >= 0xdc00 && low <= 0xdfff ? 0x10000 + ((c - 0xd800) << 10) + (low - 0xdc00) : 0xfffd;
            }
            if (c >= 0xd800 && c <= 0xdfff) c = 0xfffd;
            if (c < 0x80) {
                text.push_back(char(c));
            } else if (c < 0x800) {
                text.push_back(char(0xc0 | (c >> 6)));
                text.push_back(char(0x80 | (c & 63)));
            } else if (c < 0x10000) {
                text.push_back(char(0xe0 | (c >> 12)));
                text.push_back(char(0x80 | ((c >> 6) & 63)));
                text.push_back(char(0x80 | (c & 63)));
            } else {
                text.push_back(char(0xf0 | (c >> 18)));
                text.push_back(char(0x80 | ((c >> 12) & 63)));
                text.push_back(char(0x80 | ((c >> 6) & 63)));
                text.push_back(char(0x80 | (c & 63)));
            }
        }
        return text;
    }
};

}
