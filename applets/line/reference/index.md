# Java restoration reference frames

These are newly generated study/verification frames, **not historical captures**.
Generated on 2026-10-02 by `desktop/src/test/java/RestorationCheck.java`, using
the desktop source prepared after recovery commit `a76b7f5` (see the subsequent
restoration commit for the exact version). Platform: macOS arm64, OpenJDK 25.0.2,
logical size 460 × 400, scale 1 pixel per logical pixel, default BufferedImage
text/line rendering without added antialiasing. Current-time highlighting is
set to October 2, 2026 at 12:34:56 for these controlled images; year labels come
from the initialization date, 2026. The actual application follows local time.

| File | Controlled state |
| --- | --- |
| `java/overview.png` | Mouse (350,110), no button, 1×. |
| `java/zoom-50.png` | Same point held, increment 50, 24×. |
| `java/zoom-400.png` | Same point held, increment 400, 1,728×. |
| `java/zoom-750.png` | Same point held, increment 750, 103,680×. |
| `java/zoom-1200.png` | Same point held, increment 1,200, maximum 6,220,800×. |

Each saved frame matched the original class's output pixel for pixel with the
same buffer, fonts, assets and controlled state. These are offscreen buffer
exports, not screen captures of window chrome. The overview and zoom levels
50, 750 and 1200 were visually inspected during restoration. Existing overlap
and clipping of enlarged labels are retained.
