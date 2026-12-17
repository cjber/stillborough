# Stillborough

Stillborough adds deserted towns and abandoned farms to new Overworld chunks in Minecraft Java Edition 1.21.1. Search them for loot, watch your step on the rotten floors and recover a Machete and a Hatchet that clear undergrowth and fell whole trees.

[![CI](https://github.com/cjber/stillborough/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/stillborough/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/stillborough)](https://github.com/cjber/stillborough/releases/latest)

**Download on [Modrinth](https://modrinth.com/mod/stillborough) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/stillborough)**

![A survivor with a Machete facing zombies down an overgrown jungle street at dusk](docs/screenshots/street-dusk.png)

## Install

1. Install Fabric Loader 0.20.1 or later for Minecraft 1.21.1 and Fabric API 0.116.19+1.21.1 or later.
2. Download the Stillborough jar from the [latest release](https://github.com/cjber/stillborough/releases/latest) and put it with Fabric API in the instance's `mods` folder. For multiplayer, install both on the server and on every client.

## Quickstart

Create a world with structures on and head into a plains, forest, savanna, taiga, snowy, desert, jungle or swamp biome. Towns and farms only appear in chunks generated after the mod is installed. With cheats on, `/locate structure #stillborough:cities` or `/locate structure #stillborough:farms` gives the nearest one.

## Towns

Towns grow from a square with a dry well, an empty market or a green, and their streets follow the ground over hills and down to rivers. Along them stand houses, shops, apartments, workshops, clinics, a town hall, ruins and gardens, each with its own loot: food and books in houses, trade goods in shops, iron and rails in workshops, potions in clinics and gold, an enchanted book and a map to the nearest farm in the town hall.

Each biome builds its towns from its own materials:

- Plains, sunflower plains and meadows: oak, brick and stone brick.
- Forests, flower forests, birch forests and dark forests: birch, stone brick and dark oak roofs.
- Savannas: acacia, terracotta and mud brick.
- Taigas and old growth taigas: spruce, cobblestone and stone brick.
- Snowy plains and snowy taigas: spruce, stone brick and diorite under snow.
- Deserts: sandstone and terracotta with flat roofs.
- Jungles, sparse jungles and bamboo jungles: jungle wood and mossy stone brick, with vines.
- Swamps and mangrove swamps: mangrove wood and mud brick.

![A sandstone and terracotta town around an empty market, climbing a desert hill](docs/screenshots/town-desert.png)

![The town hall chest, holding a map, golden carrots, emeralds and a book](docs/screenshots/town-hall-chest.png)

## Signs of what happened

Carts lie tipped in the road, lamp posts have fallen, barricades block streets and some roads have dropped into flooded cellars. Roofs have holes, windows are broken and vines grow up the walls. The local undead still walk the streets at night: zombies, husks in the desert and strays in the snow. A clinic cellar holds a spawner.

![A town square at street level: a dry well, a fallen lamp post and a tipped hay cart](docs/screenshots/street-plains.png)

![Zombies, a zombie villager and a skeleton in a town square at dusk](docs/screenshots/undead-dusk.png)

Some floors are Rotten Planks. They creak and give way a moment after a player or mob steps on them, and a fall onto them breaks them at once. Sneak to cross safely. Rotten Planks break into sticks.

![Rotten Planks giving way under a player on the upper floor of a town hall](docs/screenshots/rotten-planks.png)

## Farms

Abandoned homesteads, farmsteads and crofts sit away from the towns, with overgrown fields, orchards, scarecrows, barns and the odd animal that stayed. A tool cache holds the Hatchet, the cellar holds seeds and the farmhouse has a map to the nearest town.

![A plains farm with a farmhouse, a stone silo, a well, a scarecrow and stray animals](docs/screenshots/farm-plains.png)

## Tools

Every town has a Machete to find and every farm a Hatchet. Both are iron tools: they wear out, repair with iron ingots at an anvil and smelt down to iron nuggets.

- **Machete**: right-click grass, ferns, flowers, vines, berry bushes or cobwebs to clear a 3 by 3 by 3 patch in one swing. It cuts leaves, bamboo, melons, pumpkins, hay and moss quickly and takes the usual sword enchantments.
- **Hatchet**: chopping the bottom log of a tree fells the whole tree, up to 64 logs (a setting in the config), one point of durability per log. It leaves log walls and buildings alone, stops before the hatchet breaks, and cuts a single log when you sneak. It takes the usual axe enchantments.

![One swing of the Machete clearing a patch of grass](docs/screenshots/machete.png)

![The Hatchet felling a whole acacia from its bottom log](docs/screenshots/hatchet.png)

## Advancements

Six advancements follow the mod: walk into a town, find a farm, clear undergrowth with the Machete, fell a tree with the Hatchet, fall through Rotten Planks and carry both tools.

![The Empty Streets advancement, earned by walking into a town](docs/screenshots/advancement.png)

## Gallery

Snowy towns:

![Spruce houses and stone apartments under snow, with an empty market in the street](docs/screenshots/town-snowy.png)

Savanna towns:

![An acacia and terracotta town with broken roofs beside a savanna river](docs/screenshots/town-savanna.png)

Jungle towns:

![A jungle town of jungle wood and mossy stone, hung with vines](docs/screenshots/town-jungle.png)

A desert homestead:

![A desert homestead with a cactus patch and dry beds](docs/screenshots/farm-desert.png)

## Configuration

`config/stillborough.json` is written on first launch. Each of `cities` and `farms` has `enabled` (set it to false to stop that kind spawning), `spacing` (the size in chunks of the grid cell each one may spawn in) and `separation` (the minimum gap, which must be smaller than `spacing`). `hatchetMaxLogs` is the most logs one swing of the Hatchet fells, from 1 to 512. Numbers must be whole. A file that fails to parse is reported in the log and the defaults are used. Changes apply after a restart, and worlds keep the towns they already have.

```json
{
  "cities": { "enabled": true, "spacing": 40, "separation": 14 },
  "farms": { "enabled": true, "spacing": 28, "separation": 9 },
  "hatchetMaxLogs": 64
}
```

## Compatibility

Stillborough needs Fabric API and runs on both the server and the client, since it adds items and a block. Towns stay clear of villages and farms stay clear of towns. Datapacks can change where they spawn through the biome tags under `data/stillborough/tags/worldgen/biome/has_structure/`.

## Development

See [CONTRIBUTING.md](CONTRIBUTING.md). `./gradlew build runGametest` builds the jar and runs the gametests, and `scripts/capture.sh` remakes the screenshots on a virtual display.

## Licence

[MIT](LICENSE). Third-party credits are in [THIRD_PARTY.md](THIRD_PARTY.md).

[Contributing](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/stillborough/security/policy)
