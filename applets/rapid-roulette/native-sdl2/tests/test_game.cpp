#include "game.hpp"
#include <fstream>
#include <iostream>
#include <limits>
#include <sstream>
#include <stdexcept>
#include <string>

using namespace roulette;
static void require(bool value, const char* message) { if (!value) throw std::runtime_error(message); }

static void fields(const Assets& assets, const std::string& output) {
    Game game(assets, 1998, 10000);
    game.ran.setSeed(1998); game.dolevelinits(true);
    game.gameenabledp = true; game.gamestartt = 10000;
    std::ofstream trace((output + "/fields.txt").c_str());
    require(bool(trace), "Cannot open field trace");
    int advances = 0, retreats = 0;
    for (int frame = 0; frame < 800; ++frame) {
        game.curt = 10000 + frame * 10; game.playsecs = frame / 100;
        game.mx = frame % 501; game.my = 125; game.mbutton = frame % 20 < 3;
        if (frame == 200 || frame == 300 || frame == 500) game.klevup();
        if (frame == 400) { game.levelc = 11; game.dolevelinits(true); }
        int before = game.klev;
        game.drawgamefield(game.offg);
        if (game.klev > before) ++advances;
        if (game.klev < before) ++retreats;
        trace << frame << ' ' << game.trace() << '\n';
        if (frame % 100 == 0) game.offg.savePpm(output + "/field-" + std::to_string(frame) + ".ppm");
    }
    require(advances == 8 && retreats == 11, "Reference crossings changed");
    std::cout << "PASS: 800 field states, 8 advances, 11 retreats\n";
}

static void timeline(const Assets& assets, const std::string& script, const std::string& output) {
    Game game(assets, 1998, 10000);
    std::int64_t now = 10000;
    std::ifstream input(script.c_str());
    std::ofstream trace((output + "/timeline.txt").c_str());
    require(bool(input) && bool(trace), "Cannot open timeline files");
    std::string line;
    while (std::getline(input, line)) {
        if (line.empty() || line[0] == '#') continue;
        std::istringstream command(line);
        std::string label, op; command >> label >> op;
        if (op == "TICK") {
            std::int64_t delta; command >> delta; now += delta;
            game.step(now, 10 * 3600 + 15 * 60 + 30);
            game.offg.savePpm(output + "/" + label + ".ppm");
        } else if (op == "DOWN" || op == "UP") {
            command >> game.mx >> game.my;
            game.mbutton = op == "DOWN"; game.dragp = false;
            game.step(now, 36930);
        } else if (op == "KEY") { int key; command >> key; game.keyPressed(key); }
        else if (op == "NEW") { game.releaseInput(); game.dorestart(); game.step(now, 36930); }
        else throw std::runtime_error("Unknown timeline operation");
        require(bool(command), "Malformed timeline command");
        trace << label << ' ' << game.trace() << '\n';
        if (label == "countdown-before") require(!game.gameenabledp, "Countdown ended early");
        if (label == "playing") require(game.gameenabledp && game.playsecs == 0, "Countdown threshold wrong");
        if (label == "win") require(game.state == 5 && game.levelc == 2 && game.totalscore == 48, "Win score wrong");
        if (label == "game-over") require(game.state == 3 && game.nlives == 0, "Game over/lives wrong");
        if (label == "restarted") require(game.state == 0 && game.nlives == 3 && game.totalscore == 0, "Restart failed");
    }
    std::cout << "PASS: countdown, shortcuts/final ring, WIN/NEXT, score, all lives, GAME OVER, restart\n";
}

int main(int argc, char** argv) {
    try {
        require(argc == 4, "Expected ASSETS TIMELINE OUTPUT");
        Assets assets(argv[1]);
        require(assets.font.width == 215 && assets.maeda.height == 52, "Asset decoding failed");
        Game game(assets, 1998, 10000);
        game.step(10000, 36930);
        require(game.timestr == "10:15:30", "Civil clock mismatch");
        game.mx = 500; int before = game.shgat[1]; game.step(10010, 36930);
        require(game.shgat[1] - before == 16, "Right-edge integer speed mismatch");
        game.mx = 0; before = game.shgat[1]; game.step(10020, 36930);
        require(game.shgat[1] - before == -16, "Left-edge integer speed mismatch");
        game.mx = 500;
        game.shgat[1] = std::numeric_limits<std::int32_t>::max();
        game.drawgamefield(game.offg);
        require(game.shgat[1] == std::numeric_limits<std::int32_t>::min() + 15,
            "Current-ring angle must wrap like Java without signed overflow");
        game.curt += 100000000000LL;
        game.drawgamefield(game.offg); // Java saturates float-to-int after a very long suspension.
        fields(assets, argv[3]); timeline(assets, argv[2], argv[3]);
        return 0;
    } catch (const std::exception& error) { std::cerr << error.what() << '\n'; return 1; }
}
