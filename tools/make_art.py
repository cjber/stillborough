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


def draw(grid, colours):
    height, width = len(grid), len(grid[0])
    image = Image.new("RGBA", (width, height))
    for y, row in enumerate(grid):
        assert len(row) == width, f"row {y} is {len(row)} wide, expected {width}"
        for x, key in enumerate(row):
            image.putpixel((x, y), (*colours[key], 255) if key != "." else (0, 0, 0, 0))
    return image


def main():
    draw(ROTTEN_PLANKS, ROTTEN_PLANKS_COLOURS).save(
        TEXTURES / "block/rotten_planks.png"
    )


if __name__ == "__main__":
    main()
