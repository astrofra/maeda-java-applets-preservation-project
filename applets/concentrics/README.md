# Concentrics

An archived Maeda Studio page declares a 400 × 300 applet with `fontsize=9`
and `page=0`. The [Whitney Idea Line database](https://artport.whitney.org/commissions/idea-line/textonly.html)
preserves the original Maeda Studio URL.

- [Original page](archive/pages/index.html) and [original entry class](archive/classes/Concentrics.class)
- [Archive provenance](archive/manifest.jsonl)
- [CFR decompilation](source/cfr/Concentrics.java) and [Procyon decompilation](source/procyon/Concentrics.java)

`Concentrics.init()` reads the two parameters, creates a `MsgPanel` and passes
it into `ConcentricOne`, which occupies the center of the layout. The recovered
class contains this entry-point code. The required drawing class
`ConcentricOne.class` and status component `MsgPanel.class` returned HTTP 404
on both Maeda Studio host variants, and the archive lookups found no captures.
A faithful executable port depends on recovering `ConcentricOne`.

The 15 December Wayback search recovered the [catalogue thumbnail](archive/assets/thumb.gif).
The 1998 page capture declares the same applet and relative codebase as the
2007 capture. Exact CDX searches yielded no entries for either dependency.
[1998 page capture](https://web.archive.org/web/19980215121414id_/http://www.maedastudio.com:80/concentrics/index.html)
