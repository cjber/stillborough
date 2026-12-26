# Stillborough

Stillborough adds deserted towns and abandoned farms to new Overworld chunks in Minecraft Java Edition 1.20.1, 1.21.1, 1.21.11 and 26.4.1 on Fabric, Forge and NeoForge. Search them for loot, pry open locked Strongboxes with a Crowbar, watch your step on the rotten floors and recover a Machete and a Hatchet that clear undergrowth and fell whole trees.

[![CI](https://github.com/cjber/stillborough/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/stillborough/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/stillborough)](https://github.com/cjber/stillborough/releases/latest)

**Download on [Modrinth](https://modrinth.com/mod/stillborough) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/stillborough)**

![A survivor with a Machete on an overgrown jungle street at dusk. Mod-generated town; the zombies were placed for this shot.](docs/screenshots/street-dusk.png)

## Install

1. Download the jar for your Minecraft version and loader from the [latest release](https://github.com/cjber/stillborough/releases/latest).
2. Put it in the instance's `mods` folder. On Fabric also install Fabric Loader 0.20.1 or later and Fabric API: 0.92.13+1.20.1 for 1.20.1, 0.116.19+1.21.1 for 1.21.1, 0.141.7+1.21.11 for 1.21.11, or 0.170.0+26.4.1 for 26.4.1. On Forge install 47.4.29 or later for 1.20.1. On NeoForge install 21.1.268 or later for 1.21.1, 21.11.48 or later for 1.21.11, or 26.4.1.1-beta or later for 26.4.1.
3. Use Java 17 for 1.20.1, Java 21 for 1.21.1 and 1.21.11, or Java 25 for 26.4.1. For multiplayer, install the mod on the server and on every client.

## Quickstart

Create a world with structures on and head into a plains, forest, savanna, taiga, snowy, desert, jungle or swamp biome. Towns and farms only appear in chunks generated after the mod is installed. With cheats on, `/locate structure #stillborough:cities` or `/locate structure #stillborough:farms` gives the nearest one.

## Towns

Towns grow from a square with a dry well, an empty market or a green, and their streets follow the ground over hills and down to rivers. Along them stand houses, shops, apartments, workshops, clinics, a town hall, ruins and gardens, each with its own loot: food and books in houses, trade goods in shops, iron and rails in workshops, potions in clinics and gold, an enchanted book and sometimes a map to the nearest farm in the town hall.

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

A sandstone and terracotta town around an empty market, climbing a desert hill.

![A town hall chest with a map to the nearest farm among its loot](docs/screenshots/town-hall-chest.png)

## Signs of what happened

Carts lie tipped in the road, lamp posts have fallen, barricades block streets and some roads have dropped into flooded cellars. Roofs have holes, windows are broken and vines grow up the walls. The local undead still walk the streets at night: zombies, husks in the desert and strays in the snow. A clinic cellar holds a spawner.

![A town square at street level: a dry well, a fallen lamp post and a tipped hay cart](docs/screenshots/street-plains.png)

A town square at street level: a dry well, a fallen lamp post and a tipped hay cart.

![Zombies and a zombie villager around a dry well at dusk. The mobs were placed for this shot.](docs/screenshots/undead-dusk.png)

Some floors are Rotten Planks. They creak and give way a moment after a player or mob steps on them, and a fall onto them breaks them at once. Sneak to cross safely. Rotten Planks break into sticks.

![Rotten Planks giving way under a player on the upper floor of a town hall](docs/screenshots/rotten-planks.png)

## Farms

Abandoned homesteads, farmsteads and crofts sit away from the towns, with overgrown fields, orchards, scarecrows, barns and the odd animal that stayed. A tool cache holds the Hatchet, the cellar holds seeds and the farmhouse may have a map to the nearest town.

![A plains farm with a timber barn, a damaged farmhouse, crop beds, a scarecrow and stray animals](docs/screenshots/farm-plains.png)

## Tools

Every town has a Machete to find and every farm a Hatchet. Both are iron tools: they wear out, repair with iron ingots at an anvil and smelt down to iron nuggets.

- **Machete**: right-click grass, ferns, flowers, vines, berry bushes or cobwebs to clear a 3 by 3 by 3 patch in one swing. It cuts leaves, bamboo, melons, pumpkins, hay and moss quickly and takes the usual sword enchantments.
- **Hatchet**: chopping the bottom log of a tree fells the whole tree, up to 64 logs (a setting in the config), one point of durability per log. It leaves log walls and buildings alone, stops before the hatchet breaks, and cuts a single log when you sneak. It takes the usual axe enchantments.

![One swing of the Machete clearing a patch of grass](docs/screenshots/machete.png)

One swing of the Machete clearing a patch of grass.

![The Hatchet felling a whole acacia from its bottom log](docs/screenshots/hatchet.png)

## Strongboxes

Some town halls, shops, clinic cellars and farm silos hold a Strongbox: an iron-bound box that will not open by hand and gives nothing if you smash it. Pry it open with a Crowbar and it spills better loot than any chest: emeralds, gold, enchanted books, saddles, name tags and now and then a diamond or an ender pearl. Each pry costs the Crowbar some durability, so you choose which boxes are worth it.

The Crowbar is found in workshops and crafted from three iron ingots. Like the other tools it repairs with iron ingots and smelts down to iron nuggets.

![A player holding a Crowbar beside a pried-open Strongbox and a locked one at the town hall bell](docs/screenshots/strongbox-pry.png)

A player holding a Crowbar beside a pried-open Strongbox and a locked one at the town hall bell.

![A locked Strongbox against the wall of a shop](docs/screenshots/strongbox-locked.png)

## Advancements

Seven advancements follow the mod: walk into a town, find a farm, clear undergrowth with the Machete, fell a tree with the Hatchet, fall through Rotten Planks, carry both tools and pry open a Strongbox.

![The Empty Streets advancement, earned by walking into a town](docs/screenshots/advancement.png)

## Gallery

Snowy towns:

![Spruce houses and stone apartments under snow, with an empty market in the street](docs/screenshots/town-snowy.png)

Savanna towns:

![An acacia and terracotta town with broken roofs beside a savanna river](docs/screenshots/town-savanna.png)

Jungle towns:

![A jungle town of jungle wood and mossy stone, hung with vines](docs/screenshots/town-jungle.png)

A desert homestead:

![A desert homestead with a well, a scarecrow and dry beds](docs/screenshots/farm-desert.png)

## Configuration

`config/stillborough.json` is written on first launch. Each of `cities` and `farms` has `enabled` (set it to false to stop that kind spawning), `spacing` (the size in chunks of the grid cell each one may spawn in) and `separation` (the minimum gap, which must be smaller than `spacing`). `hatchetMaxLogs` is the most logs one swing of the Hatchet fells, from 1 to 512. Numbers must be whole. A file that fails to parse is reported in the log and the defaults are used. Changes apply after a restart, and worlds keep the towns they already have, though `/locate` no longer finds a switched off kind.

```json
{
  "cities": { "enabled": true, "spacing": 40, "separation": 14 },
  "farms": { "enabled": true, "spacing": 28, "separation": 9 },
  "hatchetMaxLogs": 64
}
```

## Compatibility

Stillborough is built for Minecraft Java Edition 1.20.1, 1.21.1, 1.21.11 and 26.4.1 on Fabric, Forge and NeoForge:

- 1.20.1: Fabric with Fabric Loader 0.20.1 or later and Fabric API, or Forge 47.4.29 or later, on Java 17.
- 1.21.1: Fabric with Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 21.1.268 or later, on Java 21.
- 1.21.11: Fabric with Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 21.11.48 or later, on Java 21.
- 26.4.1: Fabric with Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 26.4.1.1-beta or later, on Java 25.

Choose the jar for your Minecraft version and loader. Install it on the server and every client, since it adds items and a block. Towns stay clear of villages and farms stay clear of towns. Datapacks can change where they spawn through the biome tags under `data/stillborough/tags/worldgen/biome/has_structure/`.

## Development

See [CONTRIBUTING.md](CONTRIBUTING.md). `./gradlew :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest` runs one cell's unit tests, build and gametests, and `scripts/capture.sh` remakes the screenshots on a virtual display.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/stillborough/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)

## Licence

[MIT](LICENSE). Third-party credits are in [THIRD_PARTY.md](THIRD_PARTY.md).

[Contributing](CONTRIBUTING.md) · [Report a security issue](https://github.com/cjber/stillborough/security/policy)
