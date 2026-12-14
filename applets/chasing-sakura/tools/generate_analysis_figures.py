#!/usr/bin/env python3
"""Reproducible analytical plates for Chasing Sakura (not a game renderer).

Literal tables are read from the CFR reconstruction. Formula translations retain
Java float32 operations, truncation toward zero, and the integer polygon lookup.
Run from any directory; see documentation/analysis-figures.md for scope/provenance.
"""
from __future__ import annotations

import argparse
import ast
import hashlib
import json
import math
from pathlib import Path
import re
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.backends.backend_pdf import PdfPages
from matplotlib.collections import PatchCollection
from matplotlib.patches import Circle, Polygon, Rectangle
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "source/cfr/game2panel.java"
F32 = np.float32
INK = "#223543"
MUTED = "#536777"
ACCENT = "#ba386c"
BLUE = "#227ba5"
PAPER = "#faf9f6"
FIGSIZE = (12, 8)


def literal_array(text, name):
    """Deliberately narrow parser: one literal int[] field, no Java expressions."""
    matches = re.findall(r"int\[\]\s+" + name + r"\s*=\s*new int\[\]\s*\{([^}]+)\};", text)
    if len(matches) != 1:
        raise ValueError(f"Expected one literal int[] {name}")
    tokens = [s.strip() for s in matches[0].split(",")]
    if not all(re.fullmatch(r"-?(?:0x[0-9a-fA-F]+|[0-9]+)", s) for s in tokens):
        raise ValueError(f"Nonliteral integer in {name}")
    return np.array([int(s, 16 if "0x" in s else 10) for s in tokens], dtype=np.int64)


def font_table(text):
    match = re.search(r"char\[\] ffchars = new char\[\]\{(.*?)\};", text)
    if match is None:
        raise ValueError("Missing CFR ffchars literal table")
    tokens = re.findall(r"'(?:\\.|[^'\\])*'", match[1])
    if re.sub(r"'(?:\\.|[^'\\])*'|[\s,]", "", match[1]):
        raise ValueError("Unexpected ffchars syntax")
    values = [ord(ast.literal_eval(token)) for token in tokens]
    bits = [(v >> bit) & 1 for v in values for bit in range(7, -1, -1)]
    if len(bits) < 215 * 7:
        raise ValueError("Truncated font table")
    return np.array(bits[:215 * 7]).reshape(7, 215)


def jdiv(a, b):
    """Java integer division, for bounded arrays/scalars (no int64 overflow)."""
    a = np.asarray(a, dtype=np.int64)
    return np.sign(a) * (np.abs(a) // b)


def blend(first, second, weight):
    """IdlePanel3.blend: weight applies to FIRST color, with float32 steps."""
    w = F32(weight)
    return np.clip(np.trunc(np.asarray(first, dtype=F32) * w
                           + (F32(1) - w) * np.asarray(second, dtype=F32)), 0, 255).astype(int)


class JavaRandom:
    """java.util.Random's 48-bit recurrence; only nextFloat is needed here."""
    def __init__(self, seed):
        self.state = (seed ^ 0x5DEECE66D) & ((1 << 48) - 1)

    def next_float(self):
        self.state = (self.state * 0x5DEECE66D + 11) & ((1 << 48) - 1)
        return F32((self.state >> 24) / (1 << 24))


class Model:
    def __init__(self, seed=1234):
        text = SOURCE.read_text()
        self.seed = seed
        self.mask = literal_array(text, "sakurarr").reshape(7, 5)
        packed = literal_array(text, "webcolhexarr")
        self.web = np.array([[(v >> 16) & 255, (v >> 8) & 255, v & 255] for v in packed])
        self.webpinks = literal_array(text, "webpinks")
        self.webblues = literal_array(text, "webblues")
        self.font = font_table(text)
        song = re.findall(r'String sakura = "([^"]+)";', text)
        if len(song) != 1 or not all(re.fullmatch(r"[a-g][0-9]#?", s) for s in song[0].split()):
            raise ValueError("Unexpected sakura score literal")
        self.notes = song[0].split()
        self.song = np.array([[0, 2, 3, 5, 7, 8, 10][ord(s[0]) - 97]
                              + int(s[1]) * 12 + (len(s) > 2) + 3 for s in self.notes])
        if self.mask.sum() != 24 or self.web.shape != (216, 3) or len(self.song) != 53:
            raise ValueError("Source tables no longer match the documented production")
        self.pinks = self.web[self.webpinks[np.arange(24) % len(self.webpinks)]]
        self.babyblue, self.cursor = self.web[162], self.web[11]
        self.pink_base = blend([255, 0, 0], [255, 175, 175], .25)
        self.blue_base = blend([0, 255, 255], [0, 0, 255], .5)
        ran = JavaRandom(seed)
        self.random_pinks = np.array([blend(self.pink_base, [255] * 3,
                                            ran.next_float() * F32(.4) + F32(.6)) for _ in range(24)])
        self.q = np.empty((360, 4, 2), dtype=int)
        # dogameinits: the +0.5 cast is intentionally asymmetric for negatives.
        angles = [0.7853981633974483, 2.356194490192345, 3.9269908169872414, 5.497787143782138]
        for deg in range(360):
            off = math.pi * 2 * deg / 360
            for k, angle in enumerate(angles):
                self.q[deg, k] = [int(.5 + math.sqrt(2) * 50 * math.cos(off + angle)),
                                  int(.5 + math.sqrt(2) * 50 * math.sin(off + angle))]

    def flower(self, radoff=0., size=9, center=(150, 200)):
        """dogameinits / buildpetalpositions / buildpetalrot; outputs x,y,degree."""
        positions = []
        for petal in range(5):
            deg = (360 * petal // 5 + int(45 * math.cos(float(F32(radoff))))) % 360
            shift = deg * math.pi / 180
            for row, col in zip(*np.where(self.mask)):
                x, y = int(col) - 2, int(row) + 2
                radius = F32(math.sqrt(x * x + y * y))
                angle = math.atan2(y, x) + shift
                xn = int(radius * F32(math.cos(angle)) * F32(size * 2) + F32(.5))
                yn = int(radius * F32(math.sin(angle)) * F32(size * 2) + F32(.5))
                positions.append([xn + center[0], yn + center[1], deg])
        return np.array(positions)

    def polygon(self, position, size=20):
        x, y, deg = map(int, position)
        # Plate inputs stay inside [0,359]; don't normalize a faulty caller.
        if not 0 <= deg < 360:
            raise ValueError(f"Angle outside drawing lookup: {deg}")
        return jdiv(self.q[deg] * size, 100) + [x, y]

    def scattered(self):
        """Constructed configuration, NOT a recorded play session or game preset."""
        ran = JavaRandom(self.seed + 1)
        return np.array([[int(ran.next_float() * F32(300)),
                          int(ran.next_float() * F32(400)),
                          int(ran.next_float() * F32(360))] for _ in range(120)])

    def rings(self):
        div = 400 // 2 // 18 + 1
        n = 400 // 2 // (div * 2)
        radii = div + np.arange(n) * div * 2
        colors = self.web[self.webblues[np.arange(n) % len(self.webblues)]].copy()
        colors[0] = self.babyblue
        return radii, colors

    def glyph(self, char):
        if not "0" <= char <= "Z":
            return np.zeros((7, 5), dtype=int)
        start = (ord(char) - 48) * 5
        return self.font[:, start:start + 5]


def warp(start, end, dt, duration=1000):
    """warppetals: start=postarg, end=posarr; coordinates AND unwrapped angle."""
    if not 0 <= dt <= duration or duration <= 0:
        raise ValueError("This study models an uninterrupted, bounded warp")
    return end + jdiv((start - end) * (duration - dt) ** 2, duration ** 2)


def move(position, velocity, step_ms=100):
    """drawpets position update, restricted to steps >=100 ms that commit state."""
    if step_ms < 100:
        raise ValueError("Sub-100 ms preview/state caching is outside this helper")
    p = np.array(position, dtype=int).copy()
    p[:2] += np.trunc(np.asarray(velocity, dtype=F32) * (F32(step_ms) / F32(100))).astype(int)
    for i, extent in enumerate((300, 400)):
        if p[i] < 0:
            p[i] += extent
        if p[i] > extent:  # strict >, not >= or modulo
            p[i] -= extent
    p[2] = (p[2] + 4) % 360
    return p


def caught(position, pointer, radius):
    return all(pointer[i] - radius < position[i] < pointer[i] + radius for i in range(2))


def rgb(color):
    return np.asarray(color) / 255.


def style():
    plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 10,
                         "text.color": INK, "axes.labelcolor": INK,
                         "xtick.color": MUTED, "ytick.color": MUTED,
                         "axes.edgecolor": "#aebbc2", "axes.spines.top": False,
                         "axes.spines.right": False, "axes.titleweight": "bold",
                         "axes.titlesize": 11, "axes.titlepad": 12,
                         "pdf.fonttype": 42, "svg.fonttype": "none", "svg.hashsalt": "chasing-sakura-analysis"})


def sheet(number, title, subtitle, footer):
    fig = plt.figure(figsize=FIGSIZE, facecolor=PAPER)
    fig.text(.055, .955, f"{number:02d}  /  {title}", fontsize=21, weight="bold", va="top")
    fig.text(.055, .897, subtitle, fontsize=11, color=MUTED, va="top")
    fig.text(.055, .058, footer, fontsize=8.2, color=MUTED, va="top", linespacing=1.5)
    return fig


def noframe(ax):
    ax.set_axis_off()
    ax.set_aspect("equal")


def squares(ax, model, positions, colors=None, highlight=None):
    colors = model.pinks[np.arange(len(positions)) % 24] if colors is None else colors
    patches = [Polygon(model.polygon(p), closed=True) for p in positions]
    ax.add_collection(PatchCollection(patches, facecolors=rgb(colors), edgecolors="none", antialiased=True))
    if highlight is not None:
        ax.add_patch(Polygon(model.polygon(positions[highlight]), fill=False,
                             edgecolor=INK, linewidth=1.5, zorder=5))


def background(ax, model):
    ax.add_patch(Rectangle((0, 0), 300, 400, color=rgb(model.babyblue), ec="none"))
    radii, colors = model.rings()
    for radius, color in zip(radii[::-1], colors[::-1]):
        ax.add_patch(Circle((150, 200), radius, color=rgb(color), ec="none"))


def figure_flower(m):
    fig = sheet(1, "Une fleur écrite dans les données",
                "Section 1 · 24 cellules occupées, répétées cinq fois : 120 éléments persistants.",
                "Source : sakurarr · dogameinits() · buildpetalrot() · buildpetalpositions() · drawrotrect().\n"
                "Palette limitée ; centre (150, 200), sz = 9, radoff = 0 ; polygones entiers, affichage anticrénelé.")
    gs = fig.add_gridspec(2, 2, left=.07, right=.95, top=.81, bottom=.17,
                          height_ratios=[4, 1], width_ratios=[1, 1.5], hspace=.48, wspace=.3)
    ax = fig.add_subplot(gs[0, 0])
    ax.set_title("Le motif 5 × 7, dans l’ordre du tableau")
    k = 0
    for row in range(7):
        for col in range(5):
            occupied = m.mask[row, col]
            ax.add_patch(Rectangle((col, row), 1, 1, facecolor=rgb(m.pinks[k]) if occupied else "#eef0ef",
                                   edgecolor=PAPER, lw=2))
            if occupied:
                ax.text(col + .5, row + .5, str(k), ha="center", va="center", fontsize=8)
                k += 1
    ax.set(xlim=(-.1, 5.1), ylim=(7.1, -.1))
    noframe(ax)
    ax = fig.add_subplot(gs[0, 1])
    ax.set_title("Cinq rotations espacées de 72°")
    flower = m.flower()
    squares(ax, m, flower)
    for p in range(5):
        angle = math.radians(45 + p * 72 + 90)
        ax.text(150 + 175 * math.cos(angle), 200 + 175 * math.sin(angle), f"{p * 72}°",
                ha="center", va="center", fontsize=9)
    ax.plot(150, 200, "+", color=INK, ms=9)
    ax.set(xlim=(-40, 340), ylim=(390, 10))
    noframe(ax)
    ax = fig.add_subplot(gs[1, :])
    ax.imshow(rgb(np.tile(m.pinks, (1, 5, 1))), aspect="auto", extent=(-.5, 119.5, 1, 0), interpolation="nearest")
    ax.set(yticks=[], xticks=[0, 23, 47, 71, 95, 119], xlabel="Indice de l’élément i  —  couleur = pinks[i % 24]")
    for p in range(1, 5):
        ax.axvline(p * 24 - .5, color=PAPER, lw=3)
    ax.set_title("La même séquence de couleurs revient dans chaque pétale", pad=8)
    return fig


def figure_motion(m):
    fig = sheet(2, "Une matière graphique, plusieurs états",
                "Section 2 · Le retour vers la fleur ralentit ; les déplacements en jeu restent géométriques.",
                "Source : warppetals() · buildpetalpositions() · drawpets(). Dispersion construite, graine + 1 ; élément 0 encadré.\n"
                "Palette limitée ; T = 1 000 ms ; positions / angles entiers. Trajet de jeu isolé : pas de 100 ms, sans capture.")
    gs = fig.add_gridspec(2, 4, left=.065, right=.96, top=.81, bottom=.18, hspace=.7, wspace=.43)
    start = m.scattered()
    end = m.flower(F32(math.cos(1000) * math.pi / 3000))  # TIMEOUT at statecht=0
    for j, dt in enumerate([0, 250, 500, 1000]):
        ax = fig.add_subplot(gs[0, j])
        squares(ax, m, warp(start, end, dt), highlight=0)
        ax.set_title(f"t = {dt} ms", pad=6)
        ax.set(xlim=(-10, 310), ylim=(410, -10), facecolor="#eff4f6")
        noframe(ax)
    ax = fig.add_subplot(gs[1, :2])
    t = np.linspace(0, 1, 201)
    ax.plot(t * 1000, t, color="#aab4ba", ls="--", label="Linéaire : repère construit")
    ax.plot(t * 1000, 1 - (1 - t) ** 2, color=ACCENT, lw=2.5, label="Progression du retour")
    for dt in [0, 250, 500, 1000]:
        ax.plot(dt, 1 - (1 - dt / 1000) ** 2, "o", color=ACCENT)
    ax.set(xlabel="Temps écoulé (ms)", ylabel="Fraction du trajet", xlim=(0, 1000), ylim=(0, 1.04))
    ax.set_title("s(t) = 1 − (1 − t/T)²")
    ax.legend(fontsize=8, loc="lower right", frameon=False)
    ax = fig.add_subplot(gs[1, 2:])
    path = [np.array([270, 110, 0])]
    for _ in range(10):
        path.append(move(path[-1], [9, 5]))
    path = np.array(path)
    for a, b in zip(path, path[1:]):
        if abs(a[0] - b[0]) < 150:
            ax.plot([a[0], b[0]], [a[1], b[1]], color=BLUE, lw=1)
    squares(ax, m, path, np.tile(m.pinks[0], (len(path), 1)))
    ax.axvline(0, color=MUTED, ls="--", lw=1)
    ax.axvline(300, color=MUTED, ls="--", lw=1)
    ax.set(xlim=(-14, 314), ylim=(182, 86), xticks=[0, 150, 300], yticks=[100, 150], xlabel="x (pixels logiques)", ylabel="y ↓")
    ax.set_aspect("equal")
    ax.set_title("Passage du bord · rotation de +4° par appel", fontsize=10)
    return fig


def figure_music(m):
    fig = sheet(3, "Les captures donnent son rythme à la mélodie",
                "Section 3 · L’ordre des notes est fixé ; leurs instants dépendent des rencontres avec le curseur.",
                "Source : sakura · parsesong() · drawpets() : sndplay2(sakurasong[keyd++]), puis bouclage.\n"
                "Deux chronologies construites, non enregistrées. Indices de samples, pas une transcription des hauteurs acoustiques. Son activable.")
    gs = fig.add_gridspec(2, 2, left=.08, right=.96, top=.80, bottom=.18, hspace=.7, wspace=.23)
    ax = fig.add_subplot(gs[0, :])
    ids = np.arange(1, 55)
    song = m.song[(ids - 1) % 53]
    ax.plot(ids, song, color=ACCENT, lw=1, marker="o", ms=4)
    ax.axvspan(53.5, 54.5, color="#dae8ef")
    labels = {int(n): token for n, token in zip(m.song, m.notes)}
    values = sorted(labels)
    ax.set(yticks=values, yticklabels=[f"{labels[v]}  [{v}]" for v in values],
           xlabel="Numéro de capture (le 54e événement reprend la première note)",
           xlim=(.5, 54.5), xticks=[1, 10, 20, 30, 40, 50, 54])
    ax.set_title("La séquence complète : 53 notes, sept samples utilisés")
    ax.grid(axis="y", alpha=.15)
    times = [np.arange(12) * .7, np.array([0, .1, .2, .3, 2.4, 3.9, 4, 4.1, 6.8, 6.9, 7, 7.7])]
    for k, title in enumerate(["Captures régulières", "Captures groupées et pauses"]):
        ax = fig.add_subplot(gs[1, k])
        for i, instant in enumerate(times[k]):
            ax.vlines(instant, 7, m.song[i], color=ACCENT, alpha=.25)
        ax.scatter(times[k], m.song[:12], color=ACCENT, s=35)
        ax.set(xlim=(-.2, 8), ylim=(7, 23), yticks=[8, 13, 18, 20, 21],
               xlabel="Temps construit (s)", ylabel="Indice du sample" if k == 0 else "")
        ax.set_title(title + "\nLes 12 mêmes notes", fontsize=10)
        ax.grid(axis="y", alpha=.15)
    return fig


def figure_imprints(m):
    fig = sheet(4, "Les captures s’inscrivent dans le fond",
                "Section 4 · Le carré cesse de bouger ; son empreinte reste jusqu’à la restauration du fond.",
                "Source : drawpets() · IdlePanel3.blend() · buildbackimsetup() · renderbackim(). Mode palette limitée.\n"
                "Positions de capture construites ; cadrage agrandi. Les cercles sont vectoriels, les carrés gardent leurs sommets entiers.")
    gs = fig.add_gridspec(2, 3, left=.065, right=.96, top=.81, bottom=.19,
                          height_ratios=[3, 1], hspace=.6, wspace=.22)
    positions = np.array([[145, 130, 28], [170, 148, 81], [95, 182, 16], [160, 190, 52],
                          [205, 210, 144], [133, 245, 99], [190, 260, 232], [150, 105, 0]])
    for k, title in enumerate(["Avant les captures", "Empreintes stabilisées (≥ 500 ms)", "Après restauration du fond"]):
        ax = fig.add_subplot(gs[0, k])
        background(ax, m)
        if k < 2:
            colors = m.pinks[:len(positions)] if k == 0 else np.tile(m.babyblue, (len(positions), 1))
            squares(ax, m, positions, colors)
        ax.set(xlim=(52.5, 247.5), ylim=(280, 85))
        noframe(ax)
        ax.set_title(title, fontsize=10)
    ax = fig.add_subplot(gs[1, :])
    times = [10, 125, 250, 375, 499, 500]
    for k, dt in enumerate(times):
        color = blend(m.babyblue, m.cursor, F32(dt) / F32(500)) if dt < 500 else m.babyblue
        ax.add_patch(Rectangle((k, 0), .92, .6, color=rgb(color), ec="none"))
        ax.text(k + .46, .77, f"{dt} ms", ha="center", va="center", fontsize=10)
    ax.set(xlim=(-.04, 6), ylim=(1, -.15))
    ax.set_axis_off()
    ax.set_title("Mises à jour après capture : couleur du curseur → couleur de l’empreinte", pad=9)
    fig.text(.065, .125, "À l’événement de capture : empreinte finale écrite dans backimg + carré rose dessiné au premier plan.",
             color=MUTED, fontsize=9)
    return fig


def swatches(ax, colors, labels=None):
    colors = np.asarray(colors)
    ax.imshow(rgb(colors[None, :, :]), interpolation="nearest", aspect="auto")
    ax.set(yticks=[])
    if labels is None:
        ax.set(xticks=[])
    else:
        ax.set(xticks=np.arange(len(colors)), xticklabels=labels)
        ax.tick_params(axis="x", labelsize=8, length=0)
    for spine in ax.spines.values():
        spine.set_visible(False)


def figure_color(m):
    fig = sheet(5, "Le hasard reste dans des familles de couleurs",
                "Section 5 · Deux régimes chromatiques : une sélection discrète ou des mélanges bornés.",
                "Source : webcolhexarr · webpinks · webblues · dogameinits() · buildbackimsetup() · IdlePanel3.blend().\n"
                "blend(A, B, u) = uA + (1−u)B, canaux tronqués. Tirage rose reproductible : java.util.Random(seed), 24 appels.")
    gs = fig.add_gridspec(2, 2, left=.07, right=.95, top=.80, bottom=.17, hspace=.62, wspace=.28)
    ax = fig.add_subplot(gs[0, 0])
    ax.imshow(rgb(m.web.reshape(12, 18, 3)), interpolation="nearest")
    for indices, color in [(m.webpinks, "#222222"), (m.webblues, "white")]:
        for i in indices:
            ax.add_patch(Rectangle((i % 18 - .5, i // 18 - .5), 1, 1, fill=False, ec=color, lw=1.7))
    ax.set_title("216 couleurs · sélections encadrées", fontsize=10)
    noframe(ax)
    sub = gs[0, 1].subgridspec(2, 1, hspace=.95)
    ax = fig.add_subplot(sub[0])
    swatches(ax, m.web[m.webpinks], m.webpinks)
    ax.set_title("14 roses sélectionnés (indices dans la table)")
    ax = fig.add_subplot(sub[1])
    swatches(ax, m.web[m.webblues], m.webblues)
    ax.set_title("4 bleus sélectionnés")
    sub = gs[1, 0].subgridspec(2, 1, hspace=1.05)
    for j, (base, low, high, title) in enumerate([(m.pink_base, .6, 1., "Roses : mélange rouge / rose, puis blanc"),
                                                (m.blue_base, .3, .6, "Anneaux : mélange cyan / bleu, puis blanc")]):
        ax = fig.add_subplot(sub[j])
        weights = np.linspace(low, high, 101)
        swatches(ax, [blend(base, [255] * 3, w) for w in weights])
        ax.set(xticks=[0, 100], xticklabels=[f"u = {low:.1f}", f"limite u → {high:.1f}"])
        ax.set_title(title, fontsize=10, pad=8)
    sub = gs[1, 1].subgridspec(2, 1, hspace=1.05)
    ax = fig.add_subplot(sub[0])
    swatches(ax, m.random_pinks)
    ax.set_title(f"24 roses tirés · graine {m.seed}", fontsize=10)
    ax = fig.add_subplot(sub[1])
    baby = blend(m.blue_base, [255] * 3, .45)
    colors = np.array([m.random_pinks[0], [255, 200, 0], blend(baby, m.random_pinks[0], .66)])
    swatches(ax, colors, ["Mobile", "Curseur", "Empreinte"])
    ax.set_title("Les couleurs distinguent aussi les états", fontsize=10)
    return fig


def dot_text(ax, model, text, x, y, spacing, mode="normal", color=INK):
    """Pixel footprints of zdraws/zdraws2/zdrawsV; inclusive AWT line endpoints."""
    for i, char in enumerate(text):
        for row, col in zip(*np.where(model.glyph(char))):
            if mode == "vertical":
                rect = Rectangle((x + row * spacing, y - (i * 6 + col) * spacing - 1), 1, 2)
            else:
                rect = Rectangle((x + (i * 6 + col) * spacing, y + row * spacing),
                                 1 if mode == "point" else 2, 1)
            rect.set_facecolor(color)
            rect.set_edgecolor("none")
            ax.add_patch(rect)


def figure_type(m):
    fig = sheet(6, "Une typographie faite de points espacés",
                "Section 6 · Le paramètre b écarte les marques ; il n’agrandit pas leur épaisseur.",
                "Source : ffchars · zdrawc() / zdrawc2() / zdrawcV() · buildtimestr() · drawpets().\n"
                "Pixels logiques dessinés en rectangles vectoriels ; heure 12:34:56 choisie pour l’étude, compte à rebours construit.")
    gs = fig.add_gridspec(2, 3, left=.07, right=.95, top=.80, bottom=.16, hspace=.55, wspace=.35,
                          width_ratios=[1, 1.35, .8])
    ax = fig.add_subplot(gs[0, 0])
    ax.imshow(m.glyph("6"), cmap="Greys", vmin=0, vmax=1, interpolation="nearest")
    ax.set_xticks(np.arange(-.5, 5, 1), minor=True)
    ax.set_yticks(np.arange(-.5, 7, 1), minor=True)
    ax.grid(which="minor", color=PAPER, lw=2)
    ax.tick_params(which="both", bottom=False, left=False, labelbottom=False, labelleft=False)
    ax.set_title("Le caractère « 6 » : 5 × 7")
    ax = fig.add_subplot(gs[0, 1])
    for i, b in enumerate([1, 2, 4]):
        dot_text(ax, m, "60", i * 55, 0, b)
        ax.text(i * 55 + b * 5, 36, f"b = {b}", ha="center", fontsize=10)
    ax.set(xlim=(-4, 160), ylim=(43, -3))
    noframe(ax)
    ax.set_title("zdrawc : marques de 2 × 1 pixels")
    ax = fig.add_subplot(gs[1, :2])
    dot_text(ax, m, "60", 0, 0, 2, color=ACCENT)
    dot_text(ax, m, "30", 46, 0, 2, color=ACCENT)
    dot_text(ax, m, "0", 92, 0, 2, color=ACCENT)
    for x, label in [(10, "t = 0 s"), (56, "t = 30 s"), (96, "t = 60 s")]:
        ax.text(x, 24, label, ha="center", fontsize=10)
    ax.set(xlim=(-10, 112), ylim=(37, -5))
    noframe(ax)
    ax.set_title("Le temps de jeu : 60 − division entière(ms / 1 000)")
    ax = fig.add_subplot(gs[:, 2])
    dot_text(ax, m, "12:34:56", 0, 0, 4, mode="vertical", color=BLUE)
    ax.set(xlim=(-8, 36), ylim=(10, -194))
    noframe(ax)
    ax.set_title("L’heure civile\nzdrawcV, b = 4")
    return fig


FIGURES = [("01_fleur", figure_flower), ("02_mouvement", figure_motion),
           ("03_musique", figure_music), ("04_empreintes", figure_imprints),
           ("05_couleurs", figure_color), ("06_typographie", figure_type)]


def verify(m):
    """Meaningful source-derived invariants; independent bytecode oracle is separate."""
    flower = m.flower()
    start = m.scattered()
    checks = {
        "24_cells_5_petals_120_elements": m.mask.sum() == 24 and flower.shape == (120, 3),
        "rotations_72_degrees": np.array_equal(flower[::24, 2], [45, 117, 189, 261, 333]),
        "warp_starts_at_postarg": np.array_equal(warp(start, flower, 0), start),
        "warp_ends_at_posarr": np.array_equal(warp(start, flower, 1000), flower),
        "negative_division_truncates_toward_zero": int(jdiv(-7, 3)) == -2,
        "53_notes_7_samples": len(m.song) == 53 and set(m.song) == {8, 9, 13, 14, 18, 20, 21},
        "capture_boundary_excluded": not caught([160, 200], [150, 200], 10) and caught([159, 200], [150, 200], 10),
        "screen_edge_is_strict": move([291, 100, 0], [9, 0])[0] == 300 and move([292, 100, 0], [9, 0])[0] == 1,
        "fade_endpoints": np.array_equal(blend(m.babyblue, m.cursor, 0), m.cursor)
                          and np.array_equal(blend(m.babyblue, m.cursor, 1), m.babyblue),
        "font_matches_preserved_lossless_export": np.array_equal(
            (plt.imread(ROOT / "desktop/assets/graphics/font.png") > .5).astype(int), m.font),
    }
    failures = [key for key, ok in checks.items() if not ok]
    if failures:
        raise ValueError("Verification failed: " + ", ".join(failures))
    return {key: bool(value) for key, value in checks.items()}


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=Path, default=ROOT / "dist/analysis", help="default: repository/dist/analysis")
    parser.add_argument("--formats", nargs="+", choices=["png", "pdf", "svg"], default=["png", "pdf"])
    parser.add_argument("--dpi", type=int, default=200, help="PNG resolution (default: 200 → 2400 × 1600)")
    parser.add_argument("--seed", type=int, default=1234)
    parser.add_argument("--check-only", action="store_true", help="verify model invariants without exporting figures")
    args = parser.parse_args()
    if args.dpi <= 0:
        parser.error("--dpi must be positive")
    model = Model(args.seed)
    checks = verify(model)
    print(f"PASS: {len(checks)} model checks")
    if args.check_only:
        return
    style()
    out = args.output_dir.resolve()
    out.mkdir(parents=True, exist_ok=True)
    pdf_path = out / "chasing_sakura_figures.pdf"
    # Omit wall-clock dates so identical runs have identical document metadata.
    pdf = PdfPages(pdf_path, metadata={"Title": "Chasing Sakura — études du code",
                   "Author": "Analytical reconstruction; artwork by John Maeda",
                   "CreationDate": None, "ModDate": None}) if "pdf" in args.formats else None
    outputs = []
    try:
        for name, draw in FIGURES:
            fig = draw(model)
            for fmt in ("png", "svg"):
                if fmt in args.formats:
                    path = out / f"{name}.{fmt}"
                    fig.savefig(path, dpi=args.dpi, facecolor=PAPER,
                                metadata={"Date": None} if fmt == "svg" else None)
                    outputs.append(path)
            if pdf:
                pdf.savefig(fig, facecolor=PAPER)
            plt.close(fig)
            print(f"Generated {name}")
    finally:
        if pdf:
            pdf.close()
    if pdf:
        outputs.append(pdf_path)
    sources = [SOURCE, ROOT / "source/cfr/IdlePanel3.java", ROOT / "source/procyon/game2panel.java",
               ROOT / "source/procyon/IdlePanel3.java", ROOT / "archive/classes/game2panel.class",
               ROOT / "archive/classes/IdlePanel3.class", ROOT / "desktop/assets/graphics/font.png",
               Path(__file__).resolve()]
    analysis = ROOT / "documentation/chasing_sakura_artistic_code_analysis_en.md"
    if analysis.exists():
        sources.append(analysis)
    report = {
        "description": "Analytical study sheets, not historical screenshots or a complete game simulation.",
        "sources_sha256": {str(p.relative_to(ROOT)): sha256(p) for p in sources},
        "parsed_tables": ["sakurarr", "webcolhexarr", "webpinks", "webblues", "sakura", "ffchars"],
        "translated_formulas": ["dogameinits", "buildpetalrot", "buildpetalpositions", "drawrotrect",
                                "warppetals", "drawpets (isolated movement/fade/capture)", "buildbackimsetup",
                                "parsesong", "zdrawc/zdrawc2/zdrawcV", "IdlePanel3.blend"],
        "controls": {"seed": args.seed, "constructed_scatter_seed": args.seed + 1, "canvas": [300, 400],
                     "granularity": 18, "sz": 9, "possz": 20, "warp_ms": [0, 250, 500, 1000],
                     "civil_clock_example": "12:34:56", "captions_language": "fr"},
        "rendering": {"polygons": "Recovered integer lookup/vertices; Java float32 and signed truncation",
                      "rings": "Continuous vector circles; no AWT pixel coverage claim",
                      "font": "Logical pixel footprints from recovered table",
                      "antialiasing": True, "png_dpi": args.dpi,
                      "png_pixels": [int(x * args.dpi) for x in FIGSIZE], "formats": args.formats},
        "constructed_examples": ["Scattered endpoints and capture sites", "Two event timelines",
                                 "Isolated 100 ms movement updates", "Linear reference curve", "Civil clock and countdown"],
        "limits": ["No audio synthesis or historical cadence claim", "No rapid input/state machine simulation",
                   "Source geometry is not pixel-identical AWT rasterization", "Interpretation is not evidence of authorial intent"],
        "environment": {"python": sys.version.split()[0], "numpy": np.__version__, "matplotlib": matplotlib.__version__},
        "checks": checks,
        "outputs_sha256": {p.name: sha256(p) for p in outputs},
    }
    (out / "provenance.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    print(f"Exports and provenance: {out}")


if __name__ == "__main__":
    main()
