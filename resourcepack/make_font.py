"""Rebuilds thai-font/ from Kanit Medium (SIL OFL 1.1, https://github.com/cadsondemak/kanit).

Minecraft draws text glyph by glyph, with no mark positioning, and a chat line is only 9 pixels
tall. So the font is reshaped once, ahead of time:

- Every tone mark points at Kanit's raised copy (uniXXXX.small), so a tone over an upper vowel
  (as in ที่) sits above the vowel instead of on it. The copies are shrunk a little.
- Upper vowels are flattened a little; lower vowels are flattened and raised.
- The Thai block is drawn at size 7.5, not 9, on the same baseline as Minecraft's font. With the
  marks packed this way the whole stack, from tone to lower vowel, fits inside one chat line, so
  each tone mark reads with its own line and none of them hides behind the next line's background.

Only the Thai block comes from this font; every other character keeps Minecraft's own font.

    pip install fonttools
    python make_font.py path/to/Kanit-Medium.ttf
"""
import json
import sys
from pathlib import Path

from fontTools.ttLib import TTFont

HERE = Path(__file__).parent / "thai-font"
TONE_MARKS = (0x0E48, 0x0E49, 0x0E4A, 0x0E4B)
UPPER_VOWELS = (0x0E31, 0x0E34, 0x0E35, 0x0E36, 0x0E37, 0x0E47, 0x0E4C, 0x0E4D, 0x0E4E)
LOWER_VOWELS = (0x0E38, 0x0E39, 0x0E3A)

# Font units (Kanit: 1000 per em). Scales are vertical only, about the edge nearest the consonant.
TONE_SCALE, TONE_SHIFT = 0.75, 40
UPPER_SCALE, UPPER_SHIFT = 0.9, 0
LOWER_SCALE, LOWER_SHIFT = 0.6, 50
SIZE, SHIFT_Y = 7.5, 0


def reshape(font, name, scale, shift, from_top=False):
    """Squash a glyph vertically toward its bottom (or top) edge, then move it up by shift."""
    glyph = font["glyf"][name]
    if glyph.isComposite() or glyph.numberOfContours == 0:
        return
    coords = glyph.coordinates
    ys = [y for _, y in coords]
    anchor = max(ys) if from_top else min(ys)
    for i, (x, y) in enumerate(coords):
        coords[i] = (x, round(anchor + (y - anchor) * scale + shift))
    glyph.recalcBounds(font["glyf"])


font = TTFont(sys.argv[1], recalcTimestamp=False)  # same input, same bytes
cmap = font.getBestCmap()
for table in font["cmap"].tables:
    if table.isUnicode():
        for cp in TONE_MARKS:
            if cp in table.cmap:
                table.cmap[cp] = "uni%04X.small" % cp
for cp in TONE_MARKS:
    reshape(font, "uni%04X.small" % cp, TONE_SCALE, TONE_SHIFT)
for cp in UPPER_VOWELS:
    if cp in cmap:
        reshape(font, cmap[cp], UPPER_SCALE, UPPER_SHIFT)
for cp in LOWER_VOWELS:
    if cp in cmap:
        reshape(font, cmap[cp], LOWER_SCALE, LOWER_SHIFT, from_top=True)

for record in font["name"].names:
    if record.nameID in (1, 16):
        record.string = "Babel Kanit"
    elif record.nameID == 4:
        record.string = "Babel Kanit Medium"
    elif record.nameID == 6:
        record.string = "BabelKanit-Medium"
    elif record.nameID == 3:
        record.string = "BabelKanit-Medium; modified from Kanit Medium"
out = HERE / "assets/babel/font/kanit.ttf"
out.parent.mkdir(parents=True, exist_ok=True)
font.save(out)

skip = "".join(chr(cp) for cp in sorted(font.getBestCmap()) if cp > 0x20 and not 0x0E00 <= cp <= 0x0E7F)
provider = {"type": "ttf", "file": "babel:kanit.ttf", "shift": [0, SHIFT_Y], "size": SIZE, "oversample": 4,
            "skip": skip}
default = HERE / "assets/minecraft/font/default.json"
default.parent.mkdir(parents=True, exist_ok=True)
default.write_text(json.dumps({"providers": [provider]}, ensure_ascii=False), encoding="utf-8")
print("wrote", out, "and", default)
