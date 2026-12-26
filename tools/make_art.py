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

CROWBAR = [
    "................",
    "..........aaa...",
    ".........abcca..",
    "........abdaaca.",
    "........adaa.aa.",
    ".......abda.....",
    "......abda......",
    ".....abda.......",
    "....abda........",
    "...abda.........",
    "..abdaa.........",
    ".abdaa..........",
    ".aeaa...........",
    "..aa............",
    "................",
    "................",
]

# The Strongbox and its open twin share one 32x16 sheet: front, back, left and right sides across the top,
# the lid and the inside below. Block models divide UVs by 16 and ignore texture_size, so U 0..16 spans the sheet.
STRONGBOX_COLOURS = {
    "o": (38, 36, 36),  # outline and shadow
    "w": (104, 76, 50),  # wood
    "W": (128, 95, 62),  # wood highlight
    "v": (76, 55, 37),  # wood shadow
    "i": (92, 99, 103),  # iron
    "I": (140, 150, 152),  # iron highlight
    "p": (196, 152, 64),  # padlock brass
    "P": (236, 202, 112),  # padlock highlight
    "q": (122, 90, 34),  # padlock shadow
    "k": (18, 16, 16),  # keyhole and gouge
    "r": (142, 86, 52),  # rust and bright wood
    "n": (30, 24, 20),  # inside, dark
    "m": (52, 41, 31),  # inside, lit
    "g": (176, 168, 70),  # a glint of coin
}

STRONGBOX_FRONT = [
    "owWwwWwwwo",
    "oIwwwwwwIo",
    "oiwvvvvwio",
    "oiiiiiiiio",
    "oIwwqqwwIo",
    "oiwwPpwwio",
    "oIwwpkwwIo",
    "oooooooooo",
]
STRONGBOX_BACK = [
    "owwwWwwWwo",
    "oIwwwwwwIo",
    "oiwvvvvwio",
    "oiiiiiiiio",
    "oIwWwwwwIo",
    "oiwwwwvwio",
    "oIwwwwwwIo",
    "oooooooooo",
]
STRONGBOX_PRIED_FRONT = [
    "owWwwWwwwo",
    "oIwwwwwwIo",
    "oiwvvvvwio",
    "oiiiirkkio",
    "oIwwrkrwIo",
    "oiwwwrwqio",
    "oIwwwwpPIo",
    "oooooooooo",
]
STRONGBOX_SIDE = [
    "owWwwo",
    "owwwwo",
    "ovvvvo",
    "oiiiio",
    "owwWwo",
    "owwwwo",
    "owvwwo",
    "oooooo",
]
STRONGBOX_TOP = [
    "oooooooooo",
    "oiwWwwwwio",
    "oIwwwWwwIo",
    "oiwwvwwwio",
    "oIwwwwwwIo",
    "oooooooooo",
]
STRONGBOX_INSIDE = [
    "oooooooooo",
    "onnnnnnnno",
    "onnmmnngno",
    "onmnnnnnno",
    "onnnnmnnno",
    "oooooooooo",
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


def strongbox_sheet(front):
    """One block texture: the faces of the box at 1:1, laid out as strongbox.json expects."""
    sheet = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    for grid, at in (
        (front, (0, 0)),
        (STRONGBOX_BACK, (10, 0)),
        (STRONGBOX_SIDE, (20, 0)),
        (STRONGBOX_SIDE, (26, 0)),
        (STRONGBOX_TOP, (0, 8)),
        (STRONGBOX_INSIDE, (10, 8)),
    ):
        sheet.paste(draw(grid, STRONGBOX_COLOURS), at)
    return sheet


def icon():
    """The Machete and a mirrored Hatchet crossed, each sprite pixel drawn as a 2x2 block."""
    image = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (*ICON_BACKGROUND, 255))
    hatchet = draw(HATCHET, TOOL_COLOURS).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    for sprite in (hatchet, draw(MACHETE, TOOL_COLOURS)):
        sprite = sprite.resize((32, 32), Image.Resampling.NEAREST)
        image.alpha_composite(sprite, (4, 4))
    return image


def main():
    draw(MACHETE, TOOL_COLOURS).save(TEXTURES / "item/machete.png")
    draw(HATCHET, TOOL_COLOURS).save(TEXTURES / "item/hatchet.png")
    draw(CROWBAR, TOOL_COLOURS).save(TEXTURES / "item/crowbar.png")
    strongbox_sheet(STRONGBOX_FRONT).save(TEXTURES / "block/strongbox.png")
    strongbox_sheet(STRONGBOX_PRIED_FRONT).save(TEXTURES / "block/strongbox_pried.png")
    big = icon().resize((ICON_SIZE * ICON_SCALE,) * 2, Image.Resampling.NEAREST)
    big.save(ROOT / "media/icon-400.png")
    big.save(ROOT / "src/main/resources/assets/stillborough/icon.png")
    draw(ROTTEN_PLANKS, ROTTEN_PLANKS_COLOURS).save(
        TEXTURES / "block/rotten_planks.png"
    )


if __name__ == "__main__":
    main()
