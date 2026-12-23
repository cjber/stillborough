# /// script
# requires-python = ">=3.10"
# dependencies = ["nbtlib==2.0.4"]
# ///
"""Regenerate every structure template and worldgen file with uv run tools/build_structures.py.

Cities are jigsaw structures: a square starts the town, streets branch from it and buildings
attach to the street sides. Farms are single templates in three layouts. Each settlement comes in
eight biome palettes, so a plains city and a desert city share the same layout code.
"""

import gzip
import io
import json
from pathlib import Path
from random import Random

from nbtlib import Byte, Compound, Double, File, Float, Int, List, String

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/stillborough"
NS = "stillborough"

# ---------------------------------------------------------------------------
# Palettes


def palette(**values):
    return values


PALETTES = {
    "plains": palette(
        biomes=["minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow"],
        road=["cobblestone", "cobblestone", "andesite", "gravel", "stone"],
        pavement=["stone_bricks", "stone_bricks", "polished_andesite"],
        walls=["bricks", "stone_bricks", "white_terracotta", "spruce_planks"],
        accent="stripped_oak_log",
        floor="oak_planks",
        wood="oak",
        roof_wood="dark_oak",
        flat_roof=False,
        ground="grass_block",
        rubble=["cobblestone", "gravel", "andesite", "bricks"],
        plants=[
            "short_grass",
            "short_grass",
            "tall_grass",
            "fern",
            "poppy",
            "dandelion",
        ],
        leaves="oak_leaves",
        log="oak_log",
        lamp_post="cobblestone_wall",
        undead="zombie",
        crops=["wheat", "carrots", "potatoes"],
        animals=["horse", "chicken", "chicken", "cow"],
        snow=False,
    ),
    "savanna": palette(
        biomes=["minecraft:savanna", "minecraft:savanna_plateau"],
        road=["packed_mud", "coarse_dirt", "packed_mud", "red_sand"],
        pavement=["mud_bricks", "mud_bricks", "terracotta"],
        walls=["terracotta", "orange_terracotta", "acacia_planks", "mud_bricks"],
        accent="stripped_acacia_log",
        floor="acacia_planks",
        wood="acacia",
        roof_wood="acacia",
        flat_roof=False,
        ground="grass_block",
        rubble=["terracotta", "coarse_dirt", "mud_bricks"],
        plants=["short_grass", "short_grass", "tall_grass", "dead_bush"],
        leaves="acacia_leaves",
        log="acacia_log",
        lamp_post="mud_brick_wall",
        undead="zombie",
        crops=["wheat", "beetroots"],
        animals=["donkey", "chicken", "sheep"],
        snow=False,
    ),
    "taiga": palette(
        biomes=[
            "minecraft:taiga",
            "minecraft:old_growth_pine_taiga",
            "minecraft:old_growth_spruce_taiga",
        ],
        road=["gravel", "cobblestone", "mossy_cobblestone", "podzol", "coarse_dirt"],
        pavement=["cobblestone", "mossy_cobblestone", "stone"],
        walls=["spruce_planks", "cobblestone", "stripped_spruce_log", "stone_bricks"],
        accent="spruce_log",
        floor="spruce_planks",
        wood="spruce",
        roof_wood="spruce",
        flat_roof=False,
        ground="podzol",
        rubble=["cobblestone", "mossy_cobblestone", "gravel"],
        plants=["fern", "fern", "short_grass", "large_fern", "sweet_berry_bush"],
        leaves="spruce_leaves",
        log="spruce_log",
        lamp_post="cobblestone_wall",
        undead="zombie",
        crops=["potatoes", "carrots"],
        animals=["sheep", "sheep", "chicken"],
        snow=False,
    ),
    "desert": palette(
        biomes=["minecraft:desert"],
        road=["sandstone", "smooth_sandstone", "sand", "sandstone"],
        pavement=["cut_sandstone", "smooth_sandstone"],
        walls=["sandstone", "smooth_sandstone", "cut_sandstone", "terracotta"],
        accent="cut_sandstone",
        floor="jungle_planks",
        wood="jungle",
        roof_wood="jungle",
        flat_roof=True,
        ground="sand",
        rubble=["sand", "sandstone", "smooth_sandstone"],
        plants=["dead_bush", "dead_bush", "short_grass"],
        leaves=None,
        log="jungle_log",
        lamp_post="sandstone_wall",
        undead="husk",
        crops=["wheat"],
        animals=["camel", "rabbit"],
        snow=False,
    ),
    "snowy": palette(
        biomes=["minecraft:snowy_plains", "minecraft:snowy_taiga"],
        road=["cobblestone", "gravel", "packed_ice", "stone"],
        pavement=["stone_bricks", "polished_diorite"],
        walls=["spruce_planks", "stone_bricks", "polished_diorite", "dark_oak_planks"],
        accent="stripped_spruce_log",
        floor="spruce_planks",
        wood="spruce",
        roof_wood="dark_oak",
        flat_roof=False,
        ground="snow_block",
        rubble=["cobblestone", "gravel", "snow_block"],
        plants=["fern", "short_grass"],
        leaves="spruce_leaves",
        log="spruce_log",
        lamp_post="stone_brick_wall",
        undead="stray",
        crops=["potatoes", "beetroots"],
        animals=["sheep", "rabbit", "rabbit"],
        snow=True,
    ),
    "forest": palette(
        biomes=[
            "minecraft:forest",
            "minecraft:flower_forest",
            "minecraft:birch_forest",
            "minecraft:old_growth_birch_forest",
            "minecraft:dark_forest",
        ],
        road=["gravel", "coarse_dirt", "cobblestone", "podzol", "gravel"],
        pavement=["stone_bricks", "mossy_stone_bricks", "cobblestone"],
        walls=["birch_planks", "stone_bricks", "stripped_birch_log", "white_terracotta"],
        accent="stripped_birch_log",
        floor="birch_planks",
        wood="birch",
        roof_wood="dark_oak",
        flat_roof=False,
        ground="grass_block",
        rubble=["cobblestone", "mossy_cobblestone", "gravel", "bricks"],
        plants=["short_grass", "fern", "tall_grass", "lily_of_the_valley", "oxeye_daisy"],
        leaves="birch_leaves",
        log="birch_log",
        lamp_post="mossy_cobblestone_wall",
        undead="zombie",
        crops=["wheat", "carrots", "beetroots"],
        animals=["pig", "sheep", "chicken", "cow"],
        snow=False,
    ),
    "jungle": palette(
        biomes=["minecraft:jungle", "minecraft:sparse_jungle", "minecraft:bamboo_jungle"],
        road=["mossy_cobblestone", "coarse_dirt", "cobblestone", "gravel"],
        pavement=["mossy_stone_bricks", "stone_bricks", "mossy_cobblestone"],
        walls=["jungle_planks", "mossy_stone_bricks", "stripped_jungle_log", "mossy_cobblestone"],
        accent="stripped_jungle_log",
        floor="jungle_planks",
        wood="jungle",
        roof_wood="jungle",
        flat_roof=False,
        ground="grass_block",
        rubble=["mossy_cobblestone", "cobblestone", "gravel"],
        plants=["fern", "short_grass", "tall_grass", "large_fern", "poppy"],
        leaves="jungle_leaves",
        log="jungle_log",
        lamp_post="mossy_cobblestone_wall",
        undead="zombie",
        crops=["potatoes", "carrots"],
        animals=["chicken", "pig", "chicken"],
        snow=False,
    ),
    "swamp": palette(
        biomes=["minecraft:swamp", "minecraft:mangrove_swamp"],
        road=["gravel", "packed_mud", "coarse_dirt", "mud"],
        pavement=["mud_bricks", "mossy_stone_bricks", "stone_bricks"],
        walls=["mangrove_planks", "mud_bricks", "stripped_mangrove_log", "mossy_stone_bricks"],
        accent="stripped_mangrove_log",
        floor="mangrove_planks",
        wood="mangrove",
        roof_wood="mangrove",
        flat_roof=False,
        ground="grass_block",
        rubble=["mud_bricks", "mossy_cobblestone", "gravel", "packed_mud"],
        plants=["short_grass", "fern", "blue_orchid", "tall_grass", "dead_bush"],
        leaves="mangrove_leaves",
        log="mangrove_log",
        lamp_post="mud_brick_wall",
        undead="zombie",
        crops=["wheat", "potatoes"],
        animals=["sheep", "chicken", "cow"],
        snow=False,
    ),
}

RABBIT_TYPES = {"desert": 4, "snowy": 1}

# ---------------------------------------------------------------------------
# Template writer


def nbt(value):
    if isinstance(value, (Compound, List, String, Int, Byte, Double, Float)):
        return value
    if isinstance(value, bool):
        return Byte(int(value))
    if isinstance(value, int):
        return Int(value)
    if isinstance(value, float):
        return Double(value)
    if isinstance(value, str):
        return String(value)
    if isinstance(value, dict):
        return Compound({k: nbt(v) for k, v in value.items()})
    raise TypeError(value)


class Template:
    """A set of block states at any coordinates, normalised to the minimum corner on save."""

    def __init__(self):
        self.blocks = {}
        self.entities = []

    def put(self, x, y, z, name, nbt_data=None, **props):
        name = name if ":" in name else "minecraft:" + name
        self.blocks[x, y, z] = (
            name,
            tuple(sorted((k, str(v).lower()) for k, v in props.items())),
            nbt_data,
        )

    def get(self, x, y, z):
        entry = self.blocks.get((x, y, z))
        return entry[0].split(":")[1] if entry else None

    def fill(self, x1, y1, z1, x2, y2, z2, name, **props):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.put(x, y, z, name, **props)

    def air(self, x1, y1, z1, x2, y2, z2):
        self.fill(x1, y1, z1, x2, y2, z2, "air")

    def is_air(self, x, y, z):
        entry = self.blocks.get((x, y, z))
        return entry is not None and entry[0] in ("minecraft:air", "minecraft:cave_air")

    def container(self, x, y, z, table, block="barrel", **props):
        kind = "barrel" if block == "barrel" else "chest"
        if block == "barrel":
            props.setdefault("facing", "up")
        self.put(
            x,
            y,
            z,
            block,
            {"id": "minecraft:" + kind, "LootTable": f"{NS}:chests/{table}"},
            **props,
        )

    def strongbox(self, x, y, z, facing):
        self.put(x, y, z, f"{NS}:strongbox", facing=facing, pried=False)

    def jigsaw(self, x, y, z, facing, name, target, pool, final_state):
        self.put(
            x,
            y,
            z,
            "jigsaw",
            {
                "id": "minecraft:jigsaw",
                "name": name,
                "target": target,
                "pool": pool,
                "joint": "rollable",
                "final_state": "minecraft:" + final_state,
                "placement_priority": 0,
                "selection_priority": 0,
            },
            orientation=f"{facing}_north" if facing in ("up", "down") else f"{facing}_up",
        )

    def entity(self, x, y, z, entity_id, **data):
        data = {"id": "minecraft:" + entity_id, "PersistenceRequired": Byte(1), **data}
        self.entities.append((x, y, z, data))

    def save(self, path):
        xs = [p[0] for p in self.blocks]
        ys = [p[1] for p in self.blocks]
        zs = [p[2] for p in self.blocks]
        mn = (min(xs), min(ys), min(zs))
        size = (max(xs) - mn[0] + 1, max(ys) - mn[1] + 1, max(zs) - mn[2] + 1)
        palette_list, indices, blocks = [], {}, []
        for pos, (name, props, data) in sorted(
            self.blocks.items(), key=lambda e: (e[0][1], e[0][0], e[0][2])
        ):
            state = (name, props)
            if state not in indices:
                indices[state] = len(palette_list)
                entry = Compound(Name=String(name))
                if props:
                    entry["Properties"] = Compound({k: String(v) for k, v in props})
                palette_list.append(entry)
            local = [pos[i] - mn[i] for i in range(3)]
            block = Compound(pos=List[Int](local), state=Int(indices[state]))
            if data is not None:
                block["nbt"] = nbt(data)
            blocks.append(block)
        entities = []
        for x, y, z, data in self.entities:
            local = (x - mn[0], y - mn[1], z - mn[2])
            entities.append(
                Compound(
                    blockPos=List[Int](local),
                    pos=List[Double]([local[0] + 0.5, float(local[1]), local[2] + 0.5]),
                    nbt=nbt(data),
                )
            )
        structure = File(
            {
                "DataVersion": Int(3955),
                "size": List[Int](size),
                "palette": List[Compound](palette_list),
                "blocks": List[Compound](blocks),
                "entities": List[Compound](entities),
            }
        )
        buf = io.BytesIO()
        structure.write(buf)
        out = ROOT / "structure" / f"{path}.nbt"
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_bytes(gzip.compress(buf.getvalue(), mtime=0))
        return size


# ---------------------------------------------------------------------------
# Shared pieces of scenery


def pick(rng, options):
    return rng.choice(options)


def weathered_ground(t, pal, rng, x, z, base):
    """A ground block that has started to grow over, with something growing on top."""
    roll = rng.random()
    if pal["snow"]:
        t.put(x, 0, z, base)
        if roll < 0.55:
            t.put(x, 1, z, "snow", layers=rng.choice((1, 1, 2)))
        return
    if roll < 0.06:
        ground = "sand" if pal["ground"] == "sand" else "grass_block"
        t.put(x, 0, z, ground)
        plant(t, pal, rng, x, 1, z)
    elif roll < 0.1:
        t.put(x, 0, z, "coarse_dirt" if pal["ground"] != "sand" else "sand")
    elif roll < 0.13 and pal["leaves"]:
        t.put(x, 0, z, "moss_block")
        t.put(x, 1, z, "moss_carpet")
    else:
        t.put(x, 0, z, base)


def plant(t, pal, rng, x, y, z):
    name = pick(rng, pal["plants"])
    if name in ("tall_grass", "large_fern"):
        t.put(x, y, z, name, half="lower")
        t.put(x, y + 1, z, name, half="upper")
    elif name == "sweet_berry_bush":
        t.put(x, y, z, name, age=rng.randrange(4))
    else:
        t.put(x, y, z, name)


def lamp(t, pal, rng, x, z, fallen_dir=None):
    if fallen_dir:
        dx, dz = fallen_dir
        t.put(x, 1, z, pal["lamp_post"])
        for i in range(1, 3):
            t.put(x + dx * i, 1, z + dz * i, "chain", axis="x" if dx else "z")
        t.put(x + dx * 3, 1, z + dz * 3, "lantern")
        return
    for y in range(1, 4):
        t.put(x, y, z, pal["lamp_post"])
    t.put(x, 4, z, "lantern")


def cart(t, pal, rng, x, z, along_x, table=None, tipped=False):
    """A hand cart left in the road: slab bed, trapdoor wheels, shafts and a spilled load."""
    wood = pal["wood"]
    length = [(x + i, z) if along_x else (x, z + i) for i in range(3)]
    width = [(0, 1), (0, -1)] if along_x else [(1, 0), (-1, 0)]
    for cx, cz in length:
        t.put(cx, 1, cz, f"{wood}_slab", type="top")
    for cx, cz in (length[0], length[2]):
        for wx, wz in width:
            facing = (
                ("south" if wz > 0 else "north")
                if along_x
                else ("east" if wx > 0 else "west")
            )
            t.put(
                cx + wx,
                1,
                cz + wz,
                "spruce_trapdoor",
                facing=facing,
                open=True,
                half="bottom",
            )
    hx, hz = (x - 1, z) if along_x else (x, z - 1)
    t.put(hx, 1, hz, f"{wood}_fence")
    t.put(length[0][0], 2, length[0][1], "hay_block", axis="x" if along_x else "z")
    if table:
        t.container(length[1][0], 2, length[1][1], table)
    else:
        t.put(length[1][0], 2, length[1][1], "barrel", facing="up")
    if tipped:
        ex, ez = (x + 3, z + 1) if along_x else (x + 1, z + 3)
        t.put(ex, 1, ez, "barrel", facing="east" if along_x else "south")
        t.put(
            ex + (1 if along_x else 0),
            1,
            ez + (0 if along_x else 1),
            "hay_block",
            axis="y",
        )


def rubble(t, pal, rng, x, y, z, w, d):
    for dx in range(w):
        for dz in range(d):
            t.put(x + dx, y, z + dz, pick(rng, pal["rubble"]))
            if rng.random() < 0.4:
                t.put(x + dx, y + 1, z + dz, pick(rng, pal["rubble"]))


def vine_on(t, x, y, z, side):
    t.put(x, y, z, "vine", **{side: True})


# ---------------------------------------------------------------------------
# Buildings. Local frame: the street is to the north (negative z). Row z=0 is the front yard
# strip, walls run from z=1 to z=d, and x runs 0..w-1. Ground level is y=0.

OPP = {"north": "south", "south": "north", "east": "west", "west": "east"}


class Building:
    def __init__(self, t, pal, rng, w, d, floors, wall, roof=None, door_x=None):
        self.t, self.pal, self.rng = t, pal, rng
        self.w, self.d, self.floors, self.wall = w, d, floors, wall
        self.x1, self.z1 = w - 1, d
        self.roof = roof or ("flat" if pal["flat_roof"] else "pitched")
        self.door_x = door_x if door_x is not None else w // 2
        self.top = 4 * floors

    def level(self, storey):
        return 4 * storey

    def clear(self):
        height = self.top + (self.d // 2 + 3 if self.roof == "pitched" else 3)
        self.t.air(0, 1, 0, self.x1, height, self.z1)

    def shell(self, windows=True):
        t, pal, rng = self.t, self.pal, self.rng
        self.clear()
        for x in range(self.w):
            weathered_ground(t, pal, rng, x, 0, pick(rng, pal["pavement"]))
            t.air(x, 1, 0, x, 1, 0) if not t.get(x, 1, 0) else None
        t.fill(
            0,
            0,
            1,
            self.x1,
            0,
            self.z1,
            pal["floor"]
            if self.floors > 1
            else pick(rng, ("polished_andesite", pal["floor"])),
        )
        for storey in range(self.floors):
            base = self.level(storey)
            for x in range(self.w):
                for z in range(1, self.z1 + 1):
                    edge_x, edge_z = x in (0, self.x1), z in (1, self.z1)
                    if not (edge_x or edge_z):
                        continue
                    corner = edge_x and edge_z
                    offset = z if edge_x else x
                    for dy in range(1, 4):
                        y = base + dy
                        if corner:
                            t.put(x, y, z, pal["accent"], axis="y") if "log" in pal[
                                "accent"
                            ] else t.put(x, y, z, pal["accent"])
                        elif (
                            windows
                            and dy in (2, 3)
                            and offset % 3 == 1
                            and 0 < offset < (self.z1 if edge_x else self.x1)
                        ):
                            if rng.random() < 0.3:
                                t.put(x, y, z, "air")
                            else:
                                axis = (
                                    ("north", "south") if edge_x else ("east", "west")
                                )
                                t.put(
                                    x,
                                    y,
                                    z,
                                    "glass_pane",
                                    **{axis[0]: True, axis[1]: True},
                                )
                        else:
                            t.put(x, y, z, self.wall)
            if storey > 0:
                t.fill(1, base, 2, self.x1 - 1, base, self.z1 - 1, pal["floor"])
        # Ladder up the back left corner through every floor.
        for storey in range(self.floors):
            base = self.level(storey)
            for dy in range(1, 4 if storey == self.floors - 1 else 5):
                t.put(1, base + dy, self.z1 - 1, "ladder", facing="east")
        for storey in range(1, self.floors):
            t.put(1, self.level(storey), self.z1 - 1, "ladder", facing="east")
        self.door()
        self.roof_build()

    def door(self):
        t, x = self.t, self.door_x
        t.put(x, 0, 1, self.pal["floor"])
        state = self.rng.random()
        if state < 0.35:
            wood = self.pal["wood"]
            t.put(
                x,
                1,
                1,
                f"{wood}_door",
                half="lower",
                facing="north",
                hinge="left",
                open=True,
            )
            t.put(
                x,
                2,
                1,
                f"{wood}_door",
                half="upper",
                facing="north",
                hinge="left",
                open=True,
            )
        else:
            t.air(x, 1, 1, x, 2, 1)
        t.put(x, 3, 1, self.wall)

    def roof_build(self):
        t, pal, rng = self.t, self.pal, self.rng
        y0 = self.top
        if self.roof == "flat":
            slab = "smooth_sandstone_slab" if pal["flat_roof"] else "stone_brick_slab"
            for x in range(self.w):
                for z in range(1, self.z1 + 1):
                    edge = x in (0, self.x1) or z in (1, self.z1)
                    if edge:
                        t.put(x, y0, z, self.wall)
                        if rng.random() < 0.7:
                            t.put(x, y0 + 1, z, slab, type="bottom")
                    elif rng.random() < 0.06:
                        t.put(x, y0, z, "air")
                    else:
                        t.put(x, y0, z, self.wall if pal["flat_roof"] else pal["floor"])
            return
        wood = pal["roof_wood"]
        z_front, z_back = 1, self.z1
        k = 0
        while z_front + k <= z_back - k:
            zn, zs = z_front + k, z_back - k
            y = y0 + k
            for x in range(-1, self.w + 1):
                if zn == zs:
                    t.put(x, y, zn, f"{wood}_slab", type="bottom")
                    continue
                if rng.random() < 0.08:
                    if 0 < x < self.x1:
                        t.put(x, y, zn, "air")
                else:
                    t.put(
                        x,
                        y,
                        zn,
                        f"{wood}_stairs",
                        facing="south",
                        half="bottom",
                        shape="straight",
                    )
                if rng.random() < 0.08 and 0 < x < self.x1:
                    t.put(x, y, zs, "air")
                else:
                    t.put(
                        x,
                        y,
                        zs,
                        f"{wood}_stairs",
                        facing="north",
                        half="bottom",
                        shape="straight",
                    )
                if pal["leaves"] and rng.random() < 0.05:
                    t.put(x, y + 1, zn, pal["leaves"], persistent=True)
            # Gable end walls.
            if k > 0:
                for x in (0, self.x1):
                    for z in range(zn, zs + 1):
                        t.put(x, y, z, self.wall)
            for x in range(1, self.x1):
                for z in range(zn + 1, zs):
                    if (x, y, z) not in t.blocks or t.get(x, y, z) != "ladder":
                        t.put(x, y, z, "air") if k > 0 else None
            k += 1
        if pal["snow"]:
            for x in range(self.w):
                for z in range(1, self.z1 + 1):
                    for y in range(y0 + k + 1, y0 - 1, -1):
                        name = t.get(x, y, z)
                        if name and name.endswith("_slab"):
                            t.put(x, y + 1, z, "snow", layers=1)
                            break

    def collapse(self, storey, x, z, w, d):
        """Rotten boards around a hole in an upper floor, with the fallen floor below."""
        t, pal, rng = self.t, self.pal, self.rng
        base = self.level(storey)
        for dx in range(-1, w + 1):
            for dz in range(-1, d + 1):
                px, pz = x + dx, z + dz
                if (
                    1 <= px < self.x1
                    and 2 <= pz < self.z1
                    and t.get(px, base, pz) == pal["floor"]
                ):
                    t.put(px, base, pz, f"{NS}:rotten_planks")
        t.air(x, base, z, x + w - 1, base, z + d - 1)
        below = self.level(storey - 1)
        rubble(t, pal, rng, x, below + 1, z, w, d)
        for dx in range(w):
            if rng.random() < 0.5:
                t.put(x + dx, below + 2, z, f"{pal['wood']}_slab", type="bottom")

    def overgrow(self, amount=0.5):
        """Vines on the street face, moss and cobwebs inside."""
        t, pal, rng = self.t, self.pal, self.rng
        if pal["leaves"]:
            for x in range(1, self.x1):
                if rng.random() < amount * 0.6 and x != self.door_x:
                    height = rng.randrange(2, 2 + self.top)
                    for y in range(1, height):
                        if t.get(x, y, 1) in (self.wall, "glass_pane"):
                            vine_on(t, x, y, 0, "south")
        for _ in range(int(6 * amount) + 1):
            x, z = rng.randrange(1, self.x1), rng.randrange(2, self.z1)
            storey = rng.randrange(self.floors)
            y = self.level(storey) + 3
            if t.is_air(x, y, z):
                t.put(x, y, z, "cobweb")
        if pal["leaves"]:
            for _ in range(int(8 * amount)):
                x, z = rng.randrange(1, self.x1), rng.randrange(2, self.z1)
                if t.is_air(x, 1, z):
                    t.put(x, 1, z, "moss_carpet")


def lot_jigsaw(t, b, pal):
    t.jigsaw(
        b.door_x,
        0,
        0,
        "north",
        f"{NS}:lot",
        f"{NS}:lot_anchor",
        "minecraft:empty",
        pal["pavement"][0],
    )


def furnish_bed(t, x, y, z, facing, colour="white"):
    dx, dz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[
        facing
    ]
    t.put(x, y, z, f"{colour}_bed", part="foot", facing=facing, occupied=False)
    t.put(
        x + dx, y, z + dz, f"{colour}_bed", part="head", facing=facing, occupied=False
    )


def house(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 9, 9, 2, pick(rng, pal["walls"]))
    b.shell()
    lot_jigsaw(t, b, pal)
    t.put(7, 1, 7, "crafting_table")
    t.put(7, 1, 6, "furnace", facing="west", lit=False)
    t.container(7, 1, 5, "city_house", facing="west")
    t.put(
        2, 1, 3, f"{pal['wood']}_stairs", facing="east", half="bottom", shape="straight"
    )
    t.put(3, 1, 3, f"{pal['wood']}_fence")
    t.put(3, 2, 3, "flower_pot")
    furnish_bed(t, 6, 5, 7, "north", rng.choice(("red", "blue", "white")))
    t.container(3, 5, 8, "city_house", facing="north")
    t.put(2, 5, 2, "bookshelf")
    b.collapse(1, 4, 3, 2, 2)
    b.overgrow(0.6)
    return t


def shop(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 11, 9, 1, pick(rng, pal["walls"]), roof="flat")
    b.shell()
    lot_jigsaw(t, b, pal)
    # Wide shop window either side of the door.
    for x in (1, 2, 3, 7, 8, 9):
        t.air(x, 1, 1, x, 1, 1)
        t.put(
            x, 1, 1, f"{pal['wood']}_slab", type="bottom"
        ) if rng.random() < 0.7 else t.put(x, 1, 1, pick(rng, pal["rubble"]))
        for y in (2, 3):
            if rng.random() < 0.5:
                t.put(x, y, 1, "glass_pane", east=True, west=True)
            else:
                t.put(x, y, 1, "air")
    for x in range(2, 9):
        t.put(x, 1, 5, "barrel", facing="up") if x != 5 else t.container(
            x, 1, 5, "city_shop"
        )
    t.container(2, 1, 8, "city_shop", facing="north")
    t.strongbox(5, 1, 8, "north")
    t.container(8, 1, 8, "city_shop", facing="north")
    for x in (3, 4, 6, 7):
        t.put(x, 1, 8, "bookshelf" if rng.random() < 0.5 else "barrel", facing="north")
    t.put(5, 2, 5, "candle", candles=3, lit=False)
    sign = {
        "id": "minecraft:sign",
        "front_text": {
            "messages": [
                String('""'),
                String('{"text":"CLOSED"}'),
                String('""'),
                String('""'),
            ],
            "has_glowing_text": Byte(0),
            "color": "black",
        },
        "back_text": {"messages": [String('""')] * 4},
        "is_waxed": Byte(1),
    }
    sign["back_text"] = {
        "messages": List[String]([String('""')] * 4),
        "has_glowing_text": Byte(0),
        "color": "black",
    }
    sign["front_text"]["messages"] = List[String](sign["front_text"]["messages"])
    t.put(b.door_x + 1, 2, 0, f"{pal['wood']}_wall_sign", sign, facing="north")
    b.overgrow(0.4)
    return t


def apartment(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 11, 11, 3, pick(rng, pal["walls"]), roof="flat")
    b.shell()
    lot_jigsaw(t, b, pal)
    for storey in range(3):
        y = b.level(storey) + 1
        furnish_bed(
            t, 8, y, 3, "south", pick(rng, ("gray", "brown", "light_blue", "white"))
        )
        t.container(9, y, 9, "city_house", facing="west")
        t.put(9, y, 8, "furnace", facing="west", lit=False)
        if storey == 0:
            t.put(5, y, 9, "crafting_table")
    b.collapse(2, 4, 4, 3, 3)
    b.collapse(1, 5, 5, 2, 2)
    b.overgrow(0.8)
    return t


def workshop(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 11, 11, 1, pick(rng, pal["walls"]), roof="flat")
    b.shell(windows=False)
    lot_jigsaw(t, b, pal)
    # A wide cart door instead of a front door.
    t.air(3, 1, 1, 7, 3, 1)
    t.fill(3, 0, 1, 7, 0, 1, pick(rng, pal["pavement"]))
    t.put(2, 1, 9, "anvil", facing="east") if rng.random() < 0.5 else t.put(
        2, 1, 9, "chipped_anvil", facing="east"
    )
    t.put(2, 1, 8, "grindstone", face="floor", facing="east")
    t.put(2, 1, 7, "smithing_table")
    t.container(5, 1, 10, "city_tool_cache", facing="north")
    t.container(8, 1, 10, "city_workshop", facing="north")
    t.container(9, 1, 9, "city_workshop", facing="west")
    for x in (4, 6):
        t.put(x, 2, 10, "chain", axis="y")
        t.put(x, 3, 10, "chain", axis="y")
    cart(t, pal, rng, 5, 4, along_x=False)
    t.put(9, 1, 3, "blast_furnace", facing="west", lit=False)
    b.overgrow(0.5)
    return t


def clinic(pal, rng):
    t = Template()
    wall = "white_terracotta" if not pal["flat_roof"] else "smooth_sandstone"
    b = Building(t, pal, rng, 11, 9, 1, wall, roof="flat")
    b.shell()
    lot_jigsaw(t, b, pal)
    for x in (2, 4, 6):
        furnish_bed(t, x, 1, 8, "north", "white")
    t.put(
        8,
        1,
        8,
        "brewing_stand",
        has_bottle_0=True,
        has_bottle_1=False,
        has_bottle_2=False,
    )
    t.put(9, 1, 8, "cauldron")
    t.container(9, 1, 6, "city_clinic", facing="west")
    t.container(9, 1, 5, "city_clinic", facing="west")
    # A cellar under a broken trapdoor. Something is still down there.
    t.air(2, -4, 3, 6, -1, 6)
    t.fill(1, -5, 2, 7, -5, 7, "cobblestone")
    for x in range(1, 8):
        for z in range(2, 8):
            if x in (1, 7) or z in (2, 7):
                t.fill(
                    x,
                    -4,
                    z,
                    x,
                    -1,
                    z,
                    pick(rng, ("cobblestone", "mossy_cobblestone", "stone_bricks")),
                )
    t.put(4, 0, 4, "air")
    t.put(4, 0, 5, f"{pal['wood']}_trapdoor", facing="north", open=True, half="top")
    t.put(4, 0, 4, "air")
    for y in range(-4, 0):
        t.put(4, y, 3, "ladder", facing="south")
    t.put(
        4,
        -4,
        5,
        "spawner",
        {
            "id": "minecraft:mob_spawner",
            "SpawnData": {"entity": {"id": "minecraft:" + pal["undead"]}},
            "Delay": 20,
            "MinSpawnDelay": 200,
            "MaxSpawnDelay": 800,
            "SpawnCount": 2,
            "MaxNearbyEntities": 4,
            "RequiredPlayerRange": 12,
            "SpawnRange": 3,
        },
    )
    t.container(6, -4, 6, "city_clinic", block="chest", facing="west")
    t.strongbox(6, -4, 3, "west")
    t.put(2, -4, 6, "cobweb")
    b.overgrow(0.4)
    return t


def town_hall(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 11, 13, 2, pick(rng, pal["walls"]))
    b.shell()
    lot_jigsaw(t, b, pal)
    book = {
        "id": "minecraft:written_book",
        "count": 1,
        "components": {
            "minecraft:written_book_content": {
                "title": {"raw": "Notice"},
                "author": "The town clerk",
                "pages": List[Compound](
                    [
                        Compound(
                            raw=String(
                                '"The wells have gone bad and the fields with them. The last wagons leave for the coast at first light."'
                            )
                        ),
                        Compound(
                            raw=String(
                                '"Take only what you can carry. Leave the doors unlocked. Someone may need what is inside."'
                            )
                        ),
                        Compound(
                            raw=String(
                                '"Stay off the upper floors. The boards will not hold."'
                            )
                        ),
                    ]
                ),
                "resolved": Byte(1),
            }
        },
    }
    t.put(
        5,
        1,
        10,
        "lectern",
        {"id": "minecraft:lectern", "Book": book, "Page": 0},
        facing="north",
        has_book=True,
        powered=False,
    )
    for x in range(2, 9):
        if x != 5:
            for z in (5, 7):
                t.put(
                    x,
                    1,
                    z,
                    f"{pal['wood']}_stairs",
                    facing="south",
                    half="bottom",
                    shape="straight",
                )
    t.container(9, 1, 12, "city_town_hall", facing="north")
    t.strongbox(4, 1, 12, "north")
    t.strongbox(6, 1, 12, "north")
    t.container(2, 5, 12, "city_town_hall", block="chest", facing="north")
    t.put(5, 1, 12, "bell", attachment="floor", facing="north", powered=False)
    for x in (3, 7):
        t.put(x, 2, 12, "wall_torch" if False else "lantern")
    b.collapse(1, 4, 5, 3, 3)
    b.overgrow(0.5)
    return t


def ruin(pal, rng):
    t = Template()
    b = Building(t, pal, rng, 9, 9, 1, pick(rng, pal["walls"]), roof="flat")
    b.shell()
    lot_jigsaw(t, b, pal)
    # Knock the roof and most of the upper walls down into the room.
    for x in range(b.w):
        for z in range(1, b.z1 + 1):
            for y in range(2, b.top + 3):
                if y >= 2 + rng.randrange(0, 4) and t.get(x, y, z) not in (None, "air"):
                    t.put(x, y, z, "air")
    rubble(t, pal, rng, 2, 1, 3, 5, 4)
    if pal["leaves"]:
        t.fill(4, 1, 6, 4, 3, 6, pal["log"], axis="y")
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if abs(dx) + abs(dz) < 4:
                    t.put(4 + dx, 4, 6 + dz, pal["leaves"], persistent=True)
                    if abs(dx) + abs(dz) < 2:
                        t.put(4 + dx, 5, 6 + dz, pal["leaves"], persistent=True)
    for x in range(1, b.x1):
        for z in range(2, b.z1):
            if t.is_air(x, 1, z) and rng.random() < 0.35:
                plant(t, pal, rng, x, 1, z)
    return t


def garden(pal, rng):
    t = Template()
    t.air(0, 1, 0, 8, 8, 9)
    for x in range(9):
        for z in range(10):
            t.put(x, 0, z, pal["ground"])
            if pal["snow"]:
                t.put(x, 1, z, "snow", layers=1)
            elif rng.random() < 0.4:
                plant(t, pal, rng, x, 1, z)
    for x in range(9):
        if rng.random() < 0.7 and x != 4:
            t.put(x, 1, 1, f"{pal['wood']}_fence", east=x < 8, west=x > 0)
    t.put(4, 0, 0, pick(rng, pal["pavement"]))
    t.jigsaw(
        4,
        0,
        0,
        "north",
        f"{NS}:lot",
        f"{NS}:lot_anchor",
        "minecraft:empty",
        pal["pavement"][0],
    )
    t.put(2, 1, 6, "composter", level=0)
    t.put(
        6,
        1,
        7,
        f"{pal['wood']}_stairs",
        facing="north",
        half="bottom",
        shape="straight",
    )
    t.put(
        7,
        1,
        7,
        f"{pal['wood']}_stairs",
        facing="north",
        half="bottom",
        shape="straight",
    )
    if pal["leaves"]:
        t.fill(4, 1, 5, 4, 4, 5, pal["log"], axis="y")
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for y in (4, 5):
                    if abs(dx) + abs(dz) < (4 if y == 4 else 2) and not (
                        dx == 0 and dz == 0 and y == 4
                    ):
                        t.put(4 + dx, y, 5 + dz, pal["leaves"], persistent=True)
        t.put(4, 6, 5, pal["leaves"], persistent=True)
    else:
        for x, z in ((2, 3), (6, 4), (5, 8)):
            t.put(x, 1, z, "cactus", age=0)
            t.put(x, 2, z, "cactus", age=0)
    return t


BUILDINGS = {
    "house": (house, 6),
    "shop": (shop, 4),
    "apartment": (apartment, 3),
    "workshop": (workshop, 3),
    "clinic": (clinic, 1),
    "town_hall": (town_hall, 1),
    "ruin": (ruin, 3),
    "garden": (garden, 2),
}

# ---------------------------------------------------------------------------
# Streets. Local frame: entry at the north (z=0), road runs south.

STREET_NAME = f"{NS}:street_start"
STREET_TARGET = f"{NS}:street_end"


def road_strip(t, pal, rng, z_from, z_to, width=7):
    for z in range(z_from, z_to + 1):
        for x in range(width):
            t.air(x, 1, z, x, 7, z)
            edge = x in (0, width - 1)
            weathered_ground(
                t, pal, rng, x, z, pick(rng, pal["pavement"] if edge else pal["road"])
            )


def street_entry(t, pal):
    t.jigsaw(
        3, 0, 0, "north", STREET_NAME, STREET_TARGET, "minecraft:empty", pal["road"][0]
    )


def street_exit(t, pal, p, x, z, facing, pool="streets"):
    t.jigsaw(
        x,
        0,
        z,
        facing,
        STREET_TARGET,
        STREET_NAME,
        f"{NS}:city/{p}/{pool}",
        pal["road"][0],
    )


def lot_anchors(t, pal, p, length):
    for z in (6, 17) if length >= 24 else (length // 2,):
        t.jigsaw(
            0,
            0,
            z,
            "west",
            f"{NS}:lot_anchor",
            f"{NS}:lot",
            f"{NS}:city/{p}/buildings",
            pal["pavement"][0],
        )
        t.jigsaw(
            6,
            0,
            z,
            "east",
            f"{NS}:lot_anchor",
            f"{NS}:lot",
            f"{NS}:city/{p}/buildings",
            pal["pavement"][0],
        )


def street(pal, rng, p, kind):
    t = Template()
    length = 24
    road_strip(t, pal, rng, 0, length - 1)
    street_entry(t, pal)
    street_exit(t, pal, p, 3, length - 1, "south")
    lot_anchors(t, pal, p, length)
    lamp(t, pal, rng, 0, 11)
    if rng.random() < 0.5:
        lamp(t, pal, rng, 6, 22, fallen_dir=(-1, 0))
    else:
        lamp(t, pal, rng, 6, 22)
    if kind == "cart":
        cart(t, pal, rng, 2, 9, along_x=False, table="city_house", tipped=True)
    elif kind == "sinkhole":
        # The road has dropped into an old cellar.
        t.air(1, -3, 10, 5, 0, 14)
        for x in range(7):
            for z in range(9, 16):
                if not (1 <= x <= 5 and 10 <= z <= 14):
                    t.fill(x, -3, z, x, -1, z, pick(rng, ("dirt", "stone", "gravel")))
        t.fill(1, -4, 10, 5, -4, 14, "stone")
        rubble(t, pal, rng, 1, -3, 10, 5, 5)
        t.fill(2, -3, 12, 4, -3, 12, "water", level=0)
        for x in (1, 5):
            t.put(x, 0, 9, f"{pal['wood']}_fence")
    elif kind == "barricade":
        for x in range(1, 6):
            t.put(
                x,
                1,
                12,
                pick(rng, ("barrel", f"{pal['wood']}_fence", "hay_block", "air")),
                facing="up",
            ) if x % 2 else t.put(
                x, 1, 12, pick(rng, ("barrel", "cobblestone_wall")), facing="up"
            )
        t.put(3, 1, 12, "air")
    return t


def crossroads(pal, rng, p):
    t = Template()
    road_strip(t, pal, rng, 0, 6)
    street_entry(t, pal)
    street_exit(t, pal, p, 3, 6, "south")
    street_exit(t, pal, p, 0, 3, "west")
    street_exit(t, pal, p, 6, 3, "east")
    lamp(t, pal, rng, 0, 0)
    lamp(t, pal, rng, 6, 6)
    return t


def street_end(pal, rng, p):
    t = Template()
    road_strip(t, pal, rng, 0, 5)
    street_entry(t, pal)
    for x in range(7):
        t.put(x, 1, 5, pick(rng, pal["rubble"]))
        if rng.random() < 0.5:
            t.put(x, 2, 5, pick(rng, pal["rubble"]))
    lamp(t, pal, rng, 1, 3, fallen_dir=(1, 0))
    return t


# ---------------------------------------------------------------------------
# Town squares (the start pieces). 17x17 with up to four street exits.


def square_foundation(pal):
    """The stone layer a square stands on, hung from a jigsaw in the middle of its floor.

    A square on a shore floors the top water block, where vanilla's sand and gravel disks turn
    the floor into blocks that fall and leave pits. It is a piece of its own because a jigsaw
    start measures the ground from its lowest layer: a ninth layer in the square's template
    would leave the streets a block below its floor.
    """
    t = Template()
    block = "sandstone" if pal["ground"] == "sand" else "cobblestone"
    t.fill(0, 0, 0, 16, 0, 16, block)
    t.jigsaw(
        8,
        0,
        8,
        "up",
        f"{NS}:foundation_top",
        f"{NS}:foundation",
        "minecraft:empty",
        block,
    )
    return t


def square(pal, rng, p, kind):
    t = Template()
    t.air(0, 1, 0, 16, 8, 16)
    for x in range(17):
        for z in range(17):
            edge = x in (0, 16) or z in (0, 16)
            weathered_ground(
                t,
                pal,
                rng,
                x,
                z,
                pick(rng, pal["pavement"] if edge or (x + z) % 4 else pal["road"]),
            )
    exits = {"north": (8, 0), "south": (8, 16), "west": (0, 8), "east": (16, 8)}
    if kind == "green":
        exits = {k: v for k, v in exits.items() if k in ("west", "east")}
    for facing, (x, z) in exits.items():
        # A square never opens onto a dead end, or a green with two exits could
        # close off the whole town before a single lot is reached.
        street_exit(t, pal, p, x, z, facing, pool="main_streets")
    for x, z in ((2, 2), (14, 2), (2, 14), (14, 14)):
        # A fallen lamp lies towards the middle: one past the edge widens the
        # template, and a street never attaches to an exit inside its box.
        toward = (1 if x < 8 else -1, 0)
        lamp(t, pal, rng, x, z, fallen_dir=toward if rng.random() < 0.25 else None)
    if kind == "well":
        # A dry fountain with a bell that has come down off its frame.
        for x in range(6, 11):
            for z in range(6, 11):
                if x in (6, 10) or z in (6, 10):
                    t.put(
                        x,
                        1,
                        z,
                        pick(
                            rng,
                            (
                                "stone_bricks",
                                "cracked_stone_bricks",
                                "mossy_stone_bricks",
                            ),
                        ),
                    )
                else:
                    t.put(x, 0, z, "coarse_dirt" if not pal["snow"] else "packed_ice")
        t.fill(8, 1, 8, 8, 3, 8, pick(rng, ("stone_brick_wall", pal["lamp_post"])))
        t.put(8, 4, 8, "lantern")
        t.put(11, 1, 5, "bell", attachment="floor", facing="east", powered=False)
        cart(t, pal, rng, 3, 11, along_x=True, table="city_house", tipped=True)
    elif kind == "market":
        for sx, sz in ((4, 4), (10, 4), (4, 10), (10, 10)):
            wool = pick(rng, ("red_wool", "yellow_wool", "white_wool", "lime_wool"))
            for dx in (0, 2):
                for dz in (0, 2):
                    t.fill(
                        sx + dx, 1, sz + dz, sx + dx, 2, sz + dz, f"{pal['wood']}_fence"
                    )
            for dx in range(3):
                for dz in range(3):
                    if rng.random() < 0.75:
                        t.put(sx + dx, 3, sz + dz, wool)
            t.container(sx + 1, 1, sz + 1, "city_shop")
            t.put(sx + 1, 1, sz, f"{pal['wood']}_slab", type="top")
    else:
        if pal["leaves"]:
            for x, z in ((5, 8), (11, 8)):
                t.put(
                    x, 0, z, pal["ground"] if pal["ground"] != "sand" else "grass_block"
                )
                t.fill(x, 1, z, x, 3, z, pal["log"], axis="y")
                for dx in range(-2, 3):
                    for dz in range(-2, 3):
                        if abs(dx) + abs(dz) <= 3:
                            t.put(x + dx, 4, z + dz, pal["leaves"], persistent=True)
                        if abs(dx) + abs(dz) <= 1:
                            t.put(x + dx, 5, z + dz, pal["leaves"], persistent=True)
        for x in range(3, 14):
            for z in range(4, 13):
                if t.is_air(x, 1, z) and rng.random() < 0.3 and not pal["snow"]:
                    t.put(x, 0, z, pal["ground"] if pal["ground"] != "sand" else "sand")
                    plant(t, pal, rng, x, 1, z)
        t.put(
            8,
            1,
            12,
            f"{pal['wood']}_stairs",
            facing="north",
            half="bottom",
            shape="straight",
        )
        t.put(
            9,
            1,
            12,
            f"{pal['wood']}_stairs",
            facing="north",
            half="bottom",
            shape="straight",
        )
        cart(t, pal, rng, 6, 3, along_x=True)
    t.jigsaw(
        8,
        0,
        8,
        "down",
        f"{NS}:foundation",
        f"{NS}:foundation_top",
        f"{NS}:city/{p}/foundations",
        t.get(8, 0, 8),
    )
    return t


# ---------------------------------------------------------------------------
# Farms: single templates, ground at y=0.


def field(t, pal, rng, x0, z0, w, d):
    t.air(x0, 1, z0, x0 + w - 1, 3, z0 + d - 1)
    crop = pick(rng, pal["crops"])
    for x in range(x0, x0 + w):
        for z in range(z0, z0 + d):
            if (x - x0) % 5 == 2:
                if pal["flat_roof"]:
                    t.put(x, 0, z, "sand")
                else:
                    t.put(x, 0, z, "water", level=0)
                continue
            roll = rng.random()
            if pal["flat_roof"]:
                t.put(x, 0, z, "sand" if roll < 0.6 else "coarse_dirt")
                if roll < 0.15:
                    t.put(x, 1, z, "dead_bush")
            elif roll < 0.55:
                t.put(x, 0, z, "farmland", moisture=7)
                ages = 3 if crop == "beetroots" else 7
                t.put(x, 1, z, crop, age=rng.randrange(0, ages + 1))
            elif roll < 0.8:
                t.put(x, 0, z, "coarse_dirt" if not pal["snow"] else "dirt")
                if pal["snow"]:
                    t.put(x, 1, z, "snow", layers=2)
                else:
                    plant(t, pal, rng, x, 1, z)
            else:
                t.put(x, 0, z, "farmland", moisture=0)
                if pal["snow"]:
                    t.put(x, 1, z, "snow", layers=1)
    if pal["flat_roof"]:
        return


def scarecrow(t, pal, x, z):
    t.put(x, 1, z, f"{pal['wood']}_fence")
    t.put(x, 2, z, "hay_block", axis="y")
    t.put(x, 3, z, "carved_pumpkin", facing="south")
    t.put(x - 1, 2, z, f"{pal['wood']}_fence", east=True)
    t.put(x + 1, 2, z, f"{pal['wood']}_fence", west=True)


def well(t, pal, rng, x0, z0, dry):
    for x in range(x0, x0 + 3):
        for z in range(z0, z0 + 3):
            t.put(x, 1, z, "mossy_cobblestone" if rng.random() < 0.4 else "cobblestone")
    t.fill(x0 + 1, -4, z0 + 1, x0 + 1, 1, z0 + 1, "air")
    if dry:
        t.put(x0 + 1, -5, z0 + 1, "gravel")
    else:
        t.fill(x0 + 1, -5, z0 + 1, x0 + 1, -4, z0 + 1, "water", level=0)
    for x, z in ((x0, z0), (x0 + 2, z0)):
        t.fill(x, 2, z, x, 3, z, f"{pal['wood']}_fence")
    t.fill(x0, 4, z0, x0 + 2, 4, z0, f"{pal['wood']}_slab", type="bottom")


def paddock(t, pal, rng, x0, z0, w, d, animals):
    wood = pal["wood"]
    t.air(x0, 1, z0, x0 + w - 1, 3, z0 + d - 1)
    for x in range(x0, x0 + w):
        for z in range(z0, z0 + d):
            t.put(
                x,
                0,
                z,
                pal["ground"] if pal["ground"] != "snow_block" else "grass_block",
                **({"snowy": True} if pal["snow"] else {}),
            )
            if pal["snow"]:
                t.put(x, 1, z, "snow", layers=1)
            elif rng.random() < 0.3:
                plant(t, pal, rng, x, 1, z)
    for x in range(x0, x0 + w):
        for z in (z0, z0 + d - 1):
            if rng.random() < 0.85:
                t.put(x, 1, z, f"{wood}_fence", east=x < x0 + w - 1, west=x > x0)
    for z in range(z0, z0 + d):
        for x in (x0, x0 + w - 1):
            if rng.random() < 0.85:
                t.put(x, 1, z, f"{wood}_fence", north=z > z0, south=z < z0 + d - 1)
    t.put(
        x0 + w // 2,
        1,
        z0,
        f"{wood}_fence_gate",
        facing="north",
        open=True,
        in_wall=False,
        powered=False,
    )
    for i, animal in enumerate(animals):
        ax, az = (
            x0 + 1 + (i * 2) % (w - 2),
            z0 + 1 + (i // max(1, (w - 2) // 2)) % (d - 2),
        )
        extra = {}
        if animal == "rabbit":
            extra["RabbitType"] = Int(
                RABBIT_TYPES.get(next(k for k, v in PALETTES.items() if v is pal), 0)
            )
        if animal in ("horse", "donkey", "camel"):
            extra["Tame"] = Byte(0)
        if animal == "horse":
            extra["Variant"] = Int(
                rng.choice((0, 1, 2, 3, 4, 5)) + 256 * rng.randrange(5)
            )
        t.entity(ax, 1, az, animal, **extra)


def barn(t, pal, rng, x0, z0, table):
    """A tall barn with a loft whose boards are going soft."""
    sub = Template()
    b = Building(
        sub,
        pal,
        rng,
        11,
        13,
        2,
        f"{pal['wood']}_planks" if pal["ground"] != "sand" else "smooth_sandstone",
        roof="pitched",
    )
    b.shell(windows=False)
    sub.air(4, 1, 1, 6, 4, 1)
    sub.fill(4, 0, 1, 6, 0, 1, pal["floor"])
    sub.fill(4, 4, 1, 6, 4, 1, b.wall)
    for x in range(1, 10):
        for z in range(2, 13):
            if sub.get(x, 4, z) == pal["floor"] and (x < 3 or x > 7):
                continue
            if sub.get(x, 4, z) == pal["floor"]:
                sub.put(x, 4, z, "air")
    sub.fill(1, 4, 2, 2, 4, 12, f"{NS}:rotten_planks")
    sub.fill(8, 4, 2, 9, 4, 12, pal["floor"])
    sub.fill(8, 4, 9, 9, 4, 10, f"{NS}:rotten_planks")
    sub.fill(8, 1, 9, 9, 2, 11, "hay_block", axis="y")
    sub.put(9, 5, 3, "hay_block", axis="x")
    sub.container(2, 1, 12, table, facing="north")
    sub.container(8, 1, 3, "farm_barn", facing="west")
    sub.container(9, 5, 12, "farm_barn", facing="north")
    for z in (4, 6, 8):
        sub.fill(1, 1, z, 3, 1, z, f"{pal['wood']}_fence", east=True, west=True)
    sub.put(2, 1, 9, "cauldron")
    sub.put(2, 3, 5, "cobweb")
    sub.put(9, 3, 2, "cobweb")
    b.overgrow(0.5)
    for (x, y, z), state in sub.blocks.items():
        t.blocks[x0 + x, y, z0 + z] = state


def farmhouse(t, pal, rng, x0, z0, burnt=False):
    sub = Template()
    wall = pick(rng, pal["walls"])
    b = Building(sub, pal, rng, 9, 7, 1, wall)
    b.shell()
    furnish_bed(sub, 6, 1, 5, "north", "red")
    sub.put(2, 1, 6, "crafting_table")
    sub.put(3, 1, 6, "furnace", facing="north", lit=False)
    sub.container(7, 1, 3, "farm_house", facing="west")
    sub.put(2, 1, 3, "barrel", facing="up")
    sub.put(2, 2, 3, "flower_pot")
    if burnt:
        for x, y, z in list(sub.blocks):
            name = sub.get(x, y, z)
            if y >= 2 and name not in ("air", None) and rng.random() < 0.55:
                sub.put(x, y, z, "air")
            elif name and name.endswith(("_planks", "_log")) and rng.random() < 0.6:
                sub.put(
                    x,
                    y,
                    z,
                    "stripped_dark_oak_log"
                    if name.endswith("_log")
                    else "dark_oak_planks",
                    **({"axis": "y"} if name.endswith("_log") else {}),
                )
        sub.put(
            4,
            1,
            4,
            "campfire",
            lit=False,
            facing="north",
            signal_fire=False,
            waterlogged=False,
        )
        sub.put(5, 1, 3, "coal_block")
    b.overgrow(0.7)
    for (x, y, z), state in sub.blocks.items():
        t.blocks[x0 + x, y, z0 + z] = state


def silo(t, pal, rng, x0, z0):
    stone = "cobblestone" if not pal["flat_roof"] else "sandstone"
    t.air(x0, 1, z0, x0 + 4, 12, z0 + 4)
    for y in range(10):
        for x in range(5):
            for z in range(5):
                ring = (x in (0, 4) or z in (0, 4)) and not (
                    x in (0, 4) and z in (0, 4)
                )
                if y == 0:
                    t.put(x0 + x, 0, z0 + z, stone)
                elif (
                    ring
                    and not (y < 3 and x == 2 and z == 4)
                    and (y < 10 - rng.randrange(0, 3) or x == 2)
                ):
                    t.put(
                        x0 + x,
                        y,
                        z0 + z,
                        stone
                        if rng.random() > 0.2
                        else "mossy_cobblestone"
                        if stone == "cobblestone"
                        else "smooth_sandstone",
                    )
    t.container(x0 + 2, 1, z0 + 1, "farm_cellar")
    t.strongbox(x0 + 3, 1, z0 + 1, "south")
    t.put(x0 + 1, 1, z0 + 2, "composter", level=3)
    t.put(x0 + 3, 1, z0 + 2, "hay_block", axis="y")


def orchard(t, pal, rng, x0, z0, w, d):
    t.air(x0, 1, z0, x0 + w - 1, 6, z0 + d - 1)
    for x in range(x0, x0 + w):
        for z in range(z0, z0 + d):
            t.put(x, 0, z, pal["ground"])
            if pal["snow"]:
                t.put(x, 1, z, "snow", layers=1)
            elif rng.random() < 0.4:
                plant(t, pal, rng, x, 1, z)
    if not pal["leaves"]:
        for x in range(x0 + 1, x0 + w - 1, 3):
            for z in range(z0 + 1, z0 + d - 1, 3):
                t.fill(x, 1, z, x, 1 + rng.randrange(1, 3), z, "cactus", age=0)
        return
    for x in range(x0 + 2, x0 + w - 2, 4):
        for z in range(z0 + 2, z0 + d - 2, 4):
            t.fill(x, 1, z, x, 2, z, pal["log"], axis="y")
            for dx in range(-1, 2):
                for dz in range(-1, 2):
                    t.put(x + dx, 3, z + dz, pal["leaves"], persistent=True)
            t.put(x, 4, z, pal["leaves"], persistent=True)


def ground_plot(t, pal, rng, w, d):
    for x in range(w):
        for z in range(d):
            if pal["snow"]:
                t.put(x, 0, z, "grass_block", snowy=True)
                t.put(x, 1, z, "snow", layers=1)
            else:
                t.put(
                    x,
                    0,
                    z,
                    pal["ground"]
                    if rng.random() < 0.85
                    else "coarse_dirt"
                    if pal["ground"] != "sand"
                    else "sandstone",
                )
            t.air(x, 2, z, x, 3, z)


def path(t, pal, x1, z1, x2, z2):
    for x in range(min(x1, x2), max(x1, x2) + 1):
        for z in range(min(z1, z2), max(z1, z2) + 1):
            t.put(
                x,
                0,
                z,
                "dirt_path"
                if pal["ground"] not in ("sand", "snow_block")
                else "coarse_dirt"
                if pal["ground"] == "sand"
                else "gravel",
            )
            t.air(x, 1, z, x, 1, z)


def homestead(pal, rng, p):
    t = Template()
    ground_plot(t, pal, rng, 31, 27)
    farmhouse(t, pal, rng, 2, 2)
    field(t, pal, rng, 14, 2, 15, 11)
    scarecrow(t, pal, 21, 7)
    well(t, pal, rng, 4, 16, dry=pal["flat_roof"])
    paddock(t, pal, rng, 14, 16, 11, 8, pal["animals"][:2])
    cart(t, pal, rng, 9, 20, along_x=True, table="farm_house", tipped=True)
    t.container(10, 1, 16, "farm_tool_cache")
    path(t, pal, 6, 10, 6, 26)
    path(t, pal, 7, 14, 13, 14)
    return t


def farmstead(pal, rng, p):
    t = Template()
    ground_plot(t, pal, rng, 41, 35)
    barn(t, pal, rng, 2, 2, "farm_tool_cache")
    farmhouse(t, pal, rng, 2, 22)
    silo(t, pal, rng, 15, 4)
    field(t, pal, rng, 22, 2, 17, 14)
    field(t, pal, rng, 22, 19, 17, 8)
    scarecrow(t, pal, 30, 9)
    paddock(t, pal, rng, 14, 18, 7, 13, pal["animals"])
    well(t, pal, rng, 15, 11, dry=pal["flat_roof"])
    cart(t, pal, rng, 15, 32, along_x=True, table="farm_barn")
    path(t, pal, 7, 16, 7, 21)
    path(t, pal, 8, 17, 13, 17)
    return t


def croft(pal, rng, p):
    t = Template()
    ground_plot(t, pal, rng, 29, 25)
    farmhouse(t, pal, rng, 2, 2, burnt=True)
    sub = Template()
    b = Building(
        sub,
        pal,
        rng,
        7,
        8,
        1,
        f"{pal['wood']}_planks" if pal["ground"] != "sand" else "sandstone",
        roof="pitched",
    )
    b.shell(windows=False)
    sub.container(5, 1, 7, "farm_tool_cache", facing="north")
    sub.put(1, 1, 3, "hay_block", axis="y")
    sub.put(1, 2, 3, "hay_block", axis="y")
    sub.put(3, 2, 6, "cobweb")
    b.overgrow(0.9)
    for (x, y, z), state in sub.blocks.items():
        t.blocks[2 + x, y, 13 + z] = state
    orchard(t, pal, rng, 13, 2, 14, 10)
    field(t, pal, rng, 13, 14, 14, 9)
    scarecrow(t, pal, 20, 18)
    cart(t, pal, rng, 10, 22, along_x=True, tipped=True)
    for i, animal in enumerate(pal["animals"][-1:] * 2):
        t.entity(
            14 + 3 * i,
            1,
            12,
            animal,
            **(
                {"RabbitType": Int(RABBIT_TYPES.get(p, 0))}
                if animal == "rabbit"
                else {}
            ),
        )
    return t


FARMS = {"homestead": (homestead, 3), "farmstead": (farmstead, 3), "croft": (croft, 2)}

# ---------------------------------------------------------------------------
# Worldgen JSON


def write_json(path, data):
    out = ROOT / path
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(data, indent=2) + "\n")


def pool(
    name,
    elements,
    fallback="minecraft:empty",
    processors=f"{NS}:weathering",
    projection="rigid",
):
    """Elements are (location, weight) or (location, weight, projection)."""
    write_json(
        f"worldgen/template_pool/{name}.json",
        {
            "fallback": fallback,
            "elements": [
                {
                    "weight": weight,
                    "element": {
                        "element_type": "minecraft:single_pool_element",
                        "location": f"{NS}:{location}",
                        "processors": processors,
                        "projection": own[0] if own else projection,
                    },
                }
                for location, weight, *own in elements
            ],
        },
    )


SPAWNS = {
    "zombie": [
        ("zombie", 100, 2, 4),
        ("zombie_villager", 30, 1, 1),
        ("skeleton", 40, 1, 2),
        ("spider", 30, 1, 1),
    ],
    "husk": [
        ("husk", 100, 2, 4),
        ("zombie_villager", 20, 1, 1),
        ("skeleton", 30, 1, 2),
        ("spider", 30, 1, 1),
    ],
    "stray": [
        ("zombie", 80, 2, 4),
        ("stray", 60, 1, 2),
        ("zombie_villager", 30, 1, 1),
        ("spider", 20, 1, 1),
    ],
}

CITY_SIZE = {
    "plains": 7,
    "savanna": 5,
    "taiga": 5,
    "desert": 6,
    "snowy": 6,
    "forest": 6,
    "jungle": 5,
    "swamp": 5,
}


def structure(name, p, pal, start_pool, size, max_distance, dry=False):
    write_json(
        f"worldgen/structure/{name}.json",
        {
            # A dry structure only starts where its whole plot stands on level ground out of water.
            "type": f"{NS}:dry_jigsaw" if dry else "minecraft:jigsaw",
            "biomes": f"#{NS}:has_structure/{p}",
            "step": "surface_structures",
            "spawn_overrides": {
                "monster": {
                    "bounding_box": "piece",
                    "spawns": [
                        {
                            "type": f"minecraft:{mob}",
                            "weight": weight,
                            "minCount": lo,
                            "maxCount": hi,
                        }
                        for mob, weight, lo, hi in SPAWNS[pal["undead"]]
                    ],
                },
            },
            "terrain_adaptation": "beard_thin",
            "start_pool": start_pool,
            "size": size,
            # The start piece sits one block below this height plus the surface, so 0 lays a
            # town square's floor on the top block, level with its streets. A dry farm keeps -1.
            "start_height": {"absolute": -1 if dry else 0},
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "max_distance_from_center": max_distance,
            "use_expansion_hack": False,
        },
    )


def worldgen():
    for p, pal in PALETTES.items():
        rng = Random(f"stillborough-{p}")
        for kind in ("well", "market", "green"):
            square(pal, rng, p, kind).save(f"city/{p}/square_{kind}")
        pool(
            f"city/{p}/squares",
            [
                (f"city/{p}/square_well", 3),
                (f"city/{p}/square_market", 2),
                (f"city/{p}/square_green", 2),
            ],
        )
        square_foundation(pal).save(f"city/{p}/square_foundation")
        pool(f"city/{p}/foundations", [(f"city/{p}/square_foundation", 1)])
        streets = []
        for kind, weight in (
            ("plain", 6),
            ("cart", 3),
            ("sinkhole", 2),
            ("barricade", 1),
        ):
            street(pal, rng, p, kind).save(f"city/{p}/street_{kind}")
            # Streets follow the ground so a town spreads over hills instead of
            # hanging level off them; the sinkhole keeps its dug cellar rigid.
            projection = "rigid" if kind == "sinkhole" else "terrain_matching"
            streets.append((f"city/{p}/street_{kind}", weight, projection))
        crossroads(pal, rng, p).save(f"city/{p}/crossroads")
        street_end(pal, rng, p).save(f"city/{p}/street_end")
        main_streets = streets + [(f"city/{p}/crossroads", 4, "terrain_matching")]
        pool(
            f"city/{p}/main_streets",
            main_streets,
            fallback=f"{NS}:city/{p}/street_ends",
        )
        pool(
            f"city/{p}/streets",
            main_streets + [(f"city/{p}/street_end", 1, "terrain_matching")],
            fallback=f"{NS}:city/{p}/street_ends",
        )
        pool(
            f"city/{p}/street_ends",
            [(f"city/{p}/street_end", 1)],
            projection="terrain_matching",
        )
        buildings = []
        for name, (builder, weight) in BUILDINGS.items():
            builder(pal, Random(f"{p}-{name}")).save(f"city/{p}/{name}")
            buildings.append((f"city/{p}/{name}", weight))
        pool(f"city/{p}/buildings", buildings)
        structure(f"city_{p}", p, pal, f"{NS}:city/{p}/squares", CITY_SIZE[p], 96)

        farms = []
        for name, (builder, weight) in FARMS.items():
            builder(pal, Random(f"{p}-{name}"), p).save(f"farm/{p}/{name}")
            farms.append((f"farm/{p}/{name}", weight))
        pool(f"farm/{p}/start", farms, processors=f"{NS}:weathering")
        structure(f"farm_{p}", p, pal, f"{NS}:farm/{p}/start", 1, 48, dry=True)
        write_json(
            f"tags/worldgen/biome/has_structure/{p}.json", {"values": pal["biomes"]}
        )

    for kind, key, salt, exclusion in (
        ("city", "cities", 4819131, "minecraft:villages"),
        ("farm", "farms", 7311913, f"{NS}:cities"),
    ):
        write_json(
            f"worldgen/structure_set/{key}.json",
            {
                "structures": [
                    {"structure": f"{NS}:{kind}_{p}", "weight": 1} for p in PALETTES
                ],
                "placement": {
                    "type": f"{NS}:configured_spread",
                    "setting": kind,
                    "salt": salt,
                    "exclusion_zone": {"other_set": exclusion, "chunk_count": 5},
                },
            },
        )
        write_json(
            f"tags/worldgen/structure/{key}.json",
            {"values": [f"{NS}:{kind}_{p}" for p in PALETTES]},
        )

    rules = [
        ("stone_bricks", 0.3, "cracked_stone_bricks"),
        ("stone_bricks", 0.15, "mossy_stone_bricks"),
        ("cobblestone", 0.2, "mossy_cobblestone"),
        ("polished_andesite", 0.25, "andesite"),
        ("smooth_sandstone", 0.25, "sandstone"),
        ("glass_pane", 0.25, "air"),
        ("mud_bricks", 0.15, "packed_mud"),
    ]
    write_json(
        "worldgen/processor_list/weathering.json",
        {
            "processors": [
                {
                    "processor_type": "minecraft:rule",
                    "rules": [
                        {
                            "input_predicate": {
                                "predicate_type": "minecraft:random_block_match",
                                "block": f"minecraft:{block}",
                                "probability": chance,
                            },
                            "location_predicate": {
                                "predicate_type": "minecraft:always_true"
                            },
                            "output_state": {"Name": f"minecraft:{out}"},
                        }
                        for block, chance, out in rules
                    ],
                }
            ]
        },
    )


if __name__ == "__main__":
    worldgen()
