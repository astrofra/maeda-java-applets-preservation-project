# stb_image 2.30

Unmodified decoder and license from `nothings/stb` revision
`2c980bb59875b0d32144a71867fbdebb2f77cd20`, copied from the locally preserved
Rapid Roulette port on 2026-10-01. Original source:
<https://raw.githubusercontent.com/nothings/stb/2c980bb59875b0d32144a71867fbdebb2f77cd20/stb_image.h>.

- Header SHA-256: `594c2fe35d49488b4382dbfaec8f98366defca819d916ac95becf3e75f4200b3`
- License SHA-256: `bebfe904b14301657e4e5d655c811d51fd31b97c455b9cc2d8600d6bac6cff63`

The MIT/public-domain license is preserved in `LICENSE`. Implementation is
compiled once, in `assets.cpp`; only PNG/GIF decoding is enabled. All images
remain separate resource files, not compiled byte arrays.
