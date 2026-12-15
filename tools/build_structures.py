# /// script
# requires-python = ">=3.10"
# dependencies = ["nbtlib==2.0.4"]
# ///
"""Regenerate the shipped templates with uv run tools/build_structures.py."""
import gzip
import io
from pathlib import Path
from random import Random

from nbtlib import Compound, File, Int, List, String

OUTPUT = Path(__file__).resolve().parents[1] / "src/main/resources/data/stillborough/structure"


class Template:
    def __init__(self, width, height, depth):
        self.size = (width, height, depth)
        self.blocks = {}
        self.barrel_table = None

    def put(self, x, y, z, name, **props):
        assert all(0 <= value < limit for value, limit in zip((x, y, z), self.size))
        self.blocks[x, y, z] = (name, tuple(sorted(props.items())))

    def fill(self, x1, y1, z1, x2, y2, z2, name, **props):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.put(x, y, z, name, **props)

    def barrel(self, table):
        self.put(4, 2, 4, "barrel", facing="up")
        self.barrel_table = table

    def save(self, name):
        palette = []
        indices = {}
        blocks = []
        for pos, state in sorted(self.blocks.items(), key=lambda entry: (entry[0][1], entry[0][0], entry[0][2])):
            block, props = state
            if state not in indices:
                indices[state] = len(palette)
                data = Compound(Name=String("minecraft:" + block))
                if props:
                    data["Properties"] = Compound({k: String(v) for k, v in props})
                palette.append(data)
            entry = Compound(pos=List[Int](pos), state=Int(indices[state]))
            if block == "barrel":
                entry["nbt"] = Compound(id=String("minecraft:barrel"), LootTable=String(self.barrel_table))
            blocks.append(entry)
        structure = File({
            "DataVersion": Int(3955), "size": List[Int](self.size), "palette": List[Compound](palette),
            "blocks": List[Compound](blocks), "entities": List[Compound](),
        })
        buf = io.BytesIO()
        structure.write(buf)
        OUTPUT.mkdir(parents=True, exist_ok=True)
        (OUTPUT / f"{name}.nbt").write_bytes(gzip.compress(buf.getvalue(), mtime=0))


def city_building(t, x0, z0, width, depth, stories, wall, door_side, rng):
    """Storefronts, hollow upper stories, and a broken parapet around each roof."""
    x1, z1 = x0 + width - 1, z0 + depth - 1
    roof = 2 + 4 * stories
    t.fill(x0, 1, z0, x1, 1, z1, "polished_andesite")
    for level in range(stories):
        bottom = 2 + 4 * level
        t.fill(x0, bottom + 3, z0, x1, bottom + 3, z1, "stone_bricks")
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if x not in (x0, x1) and z not in (z0, z1):
                    continue
                corner = x in (x0, x1) and z in (z0, z1)
                offset = z - z0 if x in (x0, x1) else x - x0
                for dy in range(3):
                    material = "polished_andesite" if corner else wall
                    if not corner and offset % 4 in (1, 2) and dy in (1, 2):
                        material = rng.choice(("glass", "glass", "air"))
                    t.put(x, bottom + dy, z, material)
        # Reach the roof via a clear ladder shaft against the west wall.
        t.fill(x0 + 1, bottom, z1 - 1, x0 + 1, bottom + 3, z1 - 1, "ladder", facing="east")
        t.fill(x0, bottom, z1 - 1, x0, bottom + 3, z1 - 1, wall)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if (x in (x0, x1) or z in (z0, z1)) and rng.randrange(5):
                t.put(x, roof, z, wall)
    door_x = (x0 + x1) // 2
    door_z = z1 if door_side == "south" else z0
    t.fill(door_x, 2, door_z, door_x + 1, 3, door_z, "air")
    t.fill(x0 + 2, 2, z0 + 1, x0 + 4, 2, z0 + 1, "smooth_stone_slab")
    t.put(x1 - 1, 2, z1 - 1, "cobweb")
    t.fill(x1 - 3, roof, z1 - 3, x1 - 2, roof, z1 - 2, "cut_copper")
    t.put(x1 - 2, roof + 1, z1 - 3, "lightning_rod")


def city():
    t = Template(45, 17, 45)
    rng = Random(121)
    t.fill(0, 0, 0, 44, 0, 44, "stone")
    # Clearing street height prevents surface growth from filling the alleys.
    t.fill(0, 2, 0, 44, 5, 44, "air")
    for x in range(45):
        for z in range(45):
            road = 19 <= x <= 25 or 19 <= z <= 25
            material = rng.choice(("gray_concrete", "gray_concrete", "andesite")) if road else "stone_bricks"
            if (x == 22 and z % 6 < 3 and not 19 <= z <= 25) or (z == 22 and x % 6 < 3 and not 19 <= x <= 25):
                material = "yellow_terracotta"
            if not road and rng.randrange(9) == 0:
                material = "cracked_stone_bricks"
            t.put(x, 1, z, material)
    city_building(t, 2, 3, 13, 13, 3, "bricks", "south", rng)
    city_building(t, 28, 2, 14, 14, 2, "white_terracotta", "south", rng)
    city_building(t, 2, 29, 12, 12, 2, "stone_bricks", "north", rng)
    city_building(t, 29, 29, 13, 12, 3, "cyan_terracotta", "north", rng)
    for x, z in ((17, 17), (27, 27), (17, 27), (27, 17)):
        t.put(x, 2, z, "polished_blackstone")
        t.fill(x, 3, z, x, 5, z, "polished_blackstone_wall")
        t.put(x, 6, z, "lantern")
    for x, z in ((16, 8), (36, 17), (7, 27), (27, 36)):
        t.fill(x, 2, z, x + 1, 2, z, "andesite_slab")
    t.barrel("stillborough:chests/city")
    return t


def farm():
    t = Template(29, 11, 25)
    t.fill(0, 0, 0, 28, 0, 24, "dirt")
    t.fill(0, 1, 0, 28, 1, 24, "coarse_dirt")
    t.fill(0, 2, 0, 28, 7, 24, "air")
    # A weatherboard barn with its doors gone and daylight through the roof.
    t.fill(2, 1, 2, 12, 1, 13, "spruce_planks")
    for x in (2, 12):
        t.fill(x, 2, 2, x, 5, 13, "spruce_planks")
        for z in (2, 7, 13):
            t.fill(x, 2, z, x, 5, z, "stripped_dark_oak_log")
        t.fill(x, 3, 9, x, 4, 10, "air")
    for z in (2, 13):
        t.fill(3, 2, z, 11, 5, z, "spruce_planks")
        for x in range(3, 12):
            top = 5 + min(x - 2, 12 - x) // 2
            t.fill(x, 5, z, x, top, z, "spruce_planks")
    t.fill(6, 2, 13, 8, 5, 13, "air")
    for x in range(1, 14):
        y = 6 + min(x - 1, 13 - x) // 2
        for z in range(1, 15):
            if not (x in (4, 5) and z in (6, 7)):
                t.put(x, y, z, "dark_oak_planks")
    t.fill(9, 2, 3, 11, 2, 5, "hay_block")
    t.put(10, 3, 4, "hay_block")
    t.put(3, 5, 12, "cobweb")
    # Dry furrows, a stone-lined well, and a broken paddock fence.
    for x in range(16, 28):
        for z in range(2, 23):
            t.put(x, 1, z, "rooted_dirt" if x % 3 else "dirt_path")
            if (x * 7 + z * 11) % 31 == 0:
                t.put(x, 2, z, "dead_bush")
    for x in range(3, 14):
        for z in (17, 23):
            if (x, z) not in ((8, 17), (9, 17), (12, 23)):
                t.put(x, 2, z, "oak_fence")
    for z in range(18, 23):
        for x in (3, 13):
            t.put(x, 2, z, "oak_fence")
    for x in range(13, 16):
        for z in range(15, 18):
            t.put(x, 2, z, "mossy_cobblestone" if (x + z) % 3 == 0 else "cobblestone")
    t.put(14, 2, 16, "air")
    t.put(14, 1, 16, "water")
    t.barrel("stillborough:chests/farm")
    return t


if __name__ == "__main__":
    city().save("city")
    farm().save("farm")
