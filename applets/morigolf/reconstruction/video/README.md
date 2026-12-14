# Mori Golf tutorial

The original 266 × 266 QuickTime file contains QuickTime Animation video and
IMA ADPCM audio. It is archived with the popup page and source URL.
The upload package uses a 266 × 266 H.264/AAC copy for browser playback.

```sh
ffmpeg -i archive/assets/tutorial.mov -map 0:v:0 -map 0:a:0 \
  -c:v libx264 -crf 15 -pix_fmt yuv420p -c:a aac -b:a 128k \
  -movflags +faststart reconstruction/video/tutorial.mp4
```

| File | SHA-256 |
| --- | --- |
| Original MOV | `9ae132e8d15cffbee694bac6c277052e58d466d270fb8c7121e77b410349ae2a` |
| Browser MP4 | `ab3b7d88848a854752852f76a7d39bc1c0197ef6c0e4a24d6d6ad7e15c45fabf` |

The container duration changes from 28.593 to 28.638 seconds due to video/audio
encoding and sample alignment. Source and converted file counts and duration
were checked with `ffprobe`.

[Original tutorial page](https://maedastudio.com/2001/morigolf/tutorial.html).
