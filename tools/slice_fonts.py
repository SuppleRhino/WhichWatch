"""Build the app's Module 7 font resources from the concept font files.

Reads full fonts from docs/concepts/fonts (and the DSEG / Departure Mono
downloads kept in docs/concepts/fonts) and writes Latin-subset TTFs/OTFs into
app/src/main/res/font. M PLUS 1 is a variable font, so it is instanced at the
five weights the app uses before subsetting.

Run from the project root:  python tools/slice_fonts.py
Requires:                   python -m pip install fonttools
"""
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "docs" / "concepts" / "fonts"
OUT = ROOT / "app" / "src" / "main" / "res" / "font"

# Basic Latin, Latin-1, general punctuation, arrows and a few math symbols.
UNICODES = (
    list(range(0x0020, 0x007F))
    + list(range(0x00A0, 0x0100))
    + [0x2013, 0x2014, 0x2018, 0x2019, 0x201A, 0x201C, 0x201D, 0x201E, 0x2022, 0x2026]
    + [0x20AC, 0x2122, 0x2190, 0x2191, 0x2192, 0x2193, 0x2212, 0x00D7]
)


def subset_font(font: TTFont, out_name: str) -> None:
    options = subset.Options()
    options.layout_features = ["*"]
    options.name_IDs = ["*"]
    options.notdef_outline = True
    options.recalc_bounds = True
    subsetter = subset.Subsetter(options=options)
    subsetter.populate(unicodes=UNICODES)
    subsetter.subset(font)
    target = OUT / out_name
    font.save(target)
    print(f"  {out_name}: {target.stat().st_size / 1024:.0f} KB")


def instance_mplus(weight: int, style: str) -> None:
    font = TTFont(SRC / "MPLUS1-Variable.ttf")
    font = instancer.instantiateVariableFont(font, {"wght": weight})
    subset_font(font, f"mplus1_{style}.ttf")


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    print("M PLUS 1 (variable, instanced + subset):")
    for weight, style in [(400, "regular"), (500, "medium"), (600, "semibold"), (700, "bold"), (800, "extrabold")]:
        instance_mplus(weight, style)

    print("Static faces (subset):")
    subset_font(TTFont(SRC / "Michroma-Regular.ttf"), "michroma_regular.ttf")
    subset_font(TTFont(SRC / "DepartureMono-Regular.otf"), "departure_mono_regular.otf")
    subset_font(TTFont(SRC / "DSEG7Classic-Bold.ttf"), "dseg7_classic_bold.ttf")


if __name__ == "__main__":
    main()
