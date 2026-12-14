#include "game_loop.hpp"
#include <fstream>
#include <iostream>
#include <memory>
#include <sstream>
#include <stdexcept>
#include <string>

int main(int argc, char** argv) {
    try {
        if (argc != 4) throw std::runtime_error("Expected ASSETS SCENARIOS OUTPUT");
        roulette::Assets assets(argv[1]);
        std::ifstream input(argv[2]); std::ofstream output(argv[3]);
        if (!input || !output) throw std::runtime_error("Cannot open timing fixture files");
        std::unique_ptr<roulette::Game> game;
        std::unique_ptr<roulette::GameLoop> loop;
        std::string line;
        while (std::getline(input, line)) {
            if (line.empty() || line[0] == '#') continue;
            std::istringstream row(line);
            std::string label, op; std::int64_t t; int x = 0, y = 0;
            row >> label >> op >> t;
            if (op == "RESET") {
                loop.reset(); game.reset(new roulette::Game(assets, 1998, t));
                loop.reset(new roulette::GameLoop(*game));
            } else if (op == "PULSE" || op == "MARK") loop->advance(t, 36930);
            else if (op == "MOVE" || op == "DRAG") {
                row >> x >> y; loop->move(t, 36930, x, y, op == "DRAG");
            } else if (op == "DOWN" || op == "UP") {
                row >> x >> y; loop->button(t, 36930, x, y, op == "DOWN");
            } else if (op == "KEY") { row >> x; loop->key(t, 36930, x); }
            else if (op == "NEW") loop->restart(t, 36930);
            else if (op == "SUSPEND" || op == "RESUME") loop->suspend(op == "SUSPEND");
            else if (op == "BLUR") game->releaseInput();
            else throw std::runtime_error("Unknown operation: " + op);
            if (!row) throw std::runtime_error("Malformed row: " + line);
            if (op == "MARK") output << label << ' ' << game->trace() << ' ' << loop->ticks << ' '
                << game->mx << ' ' << game->my << ' ' << int(game->mbutton) << ' ' << int(game->dragp)
                << ' ' << game->curt << '\n';
        }
        return 0;
    } catch (const std::exception& e) { std::cerr << e.what() << '\n'; return 1; }
}
