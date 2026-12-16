# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow>=11"]
# ///
"""Draws the mod's pixel art from the character grids below.

Run: uv run tools/make_art.py
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEXTURES = ROOT / "src/main/resources/assets/stillborough/textures"

ROTTEN_PLANKS_COLOURS = {
    "a": (112, 92, 66),  # board face
    "b": (96, 78, 55),  # board grain
    "c": (79, 63, 44),  # board shadow
    "d": (52, 40, 28),  # seam
    "e": (33, 25, 18),  # rot hole
    "f": (88, 98, 52),  # moss
    "g": (108, 120, 63),  # moss highlight
    "h": (128, 110, 82),  # worn edge
}

ROTTEN_PLANKS = [
    "hhaaabaaaahaaaba",
    "abaaaaabaaaabaac",
    "aaabaaaaaccaaaac",
    "ddddddddddddddde",
    "aaahaaaaadaabaaa",
    "abaaaaabadaaaaba",
    "aaaabaaaadfgaaaa",
    "ddddddcddddffddd",
    "aaaaadaaaaaahaaa",
    "aabaadaaebaaaaba",
    "faaaadaeecaaabaa",
    "ffddddddddddddfd",
    "gaaaabaaaadaafgf",
    "abaaaaaabadaaffa",
    "aaacaaaaaadabaaa",
    "dddddddddddddddd",
]


# The item sprites, shared by the textures and the icon.
TOOL_COLOURS = {
    "a": (41, 42, 44),  # outline
    "b": (131, 146, 147),  # iron
    "c": (200, 214, 199),  # iron highlight
    "d": (83, 95, 98),  # iron shadow
    "e": (170, 115, 77),  # handle
    "f": (221, 172, 108),  # handle highlight
    "g": (73, 57, 52),  # handle end
    "h": (120, 81, 65),  # handle shadow
}

MACHETE = [
    "................",
    "............aaa.",
    "...........abca.",
    "..........adbca.",
    ".........adbca..",
    "........adbca...",
    ".......adbca....",
    "......adbca.....",
    ".....adbca......",
    "....aadca.......",
    "....efga........",
    "...ahea.........",
    "..ahfa..........",
    ".ahea...........",
    ".aga............",
    "................",
]

HATCHET = [
    "................",
    ".........aa.....",
    "........afca....",
    ".....aaadhaa....",
    ".....adbdbbaa...",
    "......adcbbca...",
    "......afaccca...",
    ".....ahfaaca....",
    ".....afa..a.....",
    "....ahfa........",
    "...ahfa.........",
    "...afa..........",
    "..ahfa..........",
    ".ahfa...........",
    ".aga............",
    "................",
]

ICON_BACKGROUND = (74, 92, 62)  # moss green, one flat colour
ICON_SIZE = 40
ICON_SCALE = 10


def draw(grid, colours):
    height, width = len(grid), len(grid[0])
    image = Image.new("RGBA", (width, height))
    for y, row in enumerate(grid):
        assert len(row) == width, f"row {y} is {len(row)} wide, expected {width}"
        for x, key in enumerate(row):
            image.putpixel((x, y), (*colours[key], 255) if key != "." else (0, 0, 0, 0))
    return image


def icon():
    """The machete and a mirrored hatchet crossed, each sprite pixel drawn as a 2x2 block."""
    image = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (*ICON_BACKGROUND, 255))
    hatchet = draw(HATCHET, TOOL_COLOURS).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    for sprite in (hatchet, draw(MACHETE, TOOL_COLOURS)):
        sprite = sprite.resize((32, 32), Image.Resampling.NEAREST)
        image.alpha_composite(sprite, (4, 4))
    return image


def main():
    draw(MACHETE, TOOL_COLOURS).save(TEXTURES / "item/machete.png")
    draw(HATCHET, TOOL_COLOURS).save(TEXTURES / "item/hatchet.png")
    big = icon().resize((ICON_SIZE * ICON_SCALE,) * 2, Image.Resampling.NEAREST)
    big.save(ROOT / "media/icon-400.png")
    big.save(ROOT / "src/main/resources/assets/stillborough/icon.png")
    draw(ROTTEN_PLANKS, ROTTEN_PLANKS_COLOURS).save(
        TEXTURES / "block/rotten_planks.png"
    )


if __name__ == "__main__":
    main()
