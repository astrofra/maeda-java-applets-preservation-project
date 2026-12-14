#!/usr/bin/env python3
"""Serve the generated Maeda applet gallery on this computer."""

import argparse
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
import webbrowser

SITE = Path(__file__).resolve().parents[1] / 'dist' / 'wasm' / 'site'


class StaticFiles(SimpleHTTPRequestHandler):
    extensions_map = {
        **SimpleHTTPRequestHandler.extensions_map,
        '.wasm': 'application/wasm',
        '.mjs': 'text/javascript',
        '.js': 'text/javascript',
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--port', type=int, default=8000, help='HTTP port (0 selects a free port)')
    parser.add_argument('--no-browser', action='store_true', help='serve without opening a browser window')
    args = parser.parse_args()

    if not 0 <= args.port <= 65535:
        parser.error('port must be between 0 and 65535')
    if not (SITE / 'index.html').is_file() or not (SITE / 'gallery.css').is_file():
        parser.exit(1, 'The gallery has not been built. Run ./tools/build-wasm.sh first.\n')

    try:
        server = ThreadingHTTPServer(('127.0.0.1', args.port), partial(StaticFiles, directory=SITE))
    except OSError as error:
        parser.exit(1, f'Unable to start the local gallery on port {args.port} ({error}). Try --port 0.\n')

    with server:
        url = f'http://127.0.0.1:{server.server_port}/'
        print(f'Maeda applet gallery at {url}', flush=True)
        print('Press Ctrl+C to stop the server.', flush=True)
        if not args.no_browser:
            Thread(target=webbrowser.open, args=(url,), daemon=True).start()
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == '__main__':
    main()
