"""Rebuilds thai-font/ from Kanit Medium (SIL OFL 1.1, https://github.com/cadsondemak/kanit).

Minecraft draws text glyph by glyph, with no mark positioning. A Thai tone mark over an upper vowel
(as in ที่) lands on the vowel and disappears. Kanit already holds a raised copy of each tone mark
(uniXXXX.small), so the tone marks are pointed at those. Only the Thai block comes from this font;
every other character keeps Minecraft's own font.

    pip install fonttools
    python make_font.py path/to/Kanit-Medium.ttf
"""
import json
import sys
from pathlib import Path

from fontTools.ttLib import TTFont

HERE = Path(__file__).parent / "thai-font"
TONE_MARKS = (0x0E48, 0x0E49, 0x0E4A, 0x0E4B)

font = TTFont(sys.argv[1])
for table in font["cmap"].tables:
    if table.isUnicode():
        for cp in TONE_MARKS:
            if cp in table.cmap:
                table.cmap[cp] = "uni%04X.small" % cp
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
provider = {"type": "ttf", "file": "babel:kanit.ttf", "shift": [0, 1], "size": 9, "oversample": 4, "skip": skip}
default = HERE / "assets/minecraft/font/default.json"
default.parent.mkdir(parents=True, exist_ok=True)
default.write_text(json.dumps({"providers": [provider]}, ensure_ascii=False), encoding="utf-8")
print("wrote", out, "and", default)
