# Changelog

## [Unreleased]

## [1.5.0] - 2026-12-30

### Added

- Play Stillborough on Minecraft 26.3 with Fabric or NeoForge, or on 26.4 with Fabric.

### Fixed

- On Minecraft 1.21.11 and newer, right-clicking a locked Strongbox shows the hint and rattles the lock again.
- On Minecraft 1.21.11 and newer, the Strongbox and Rotten Planks show their names instead of translation keys.

## [1.4.1] - 2026-12-29

### Fixed

- Opening a town hall or farmhouse chest could freeze a server while it looked for the map's destination.
- Maps from town halls and farmhouses no longer search as far away. A chest with nothing in range
  holds no map, instead of a blank one.
- On Minecraft 26.4.1, those maps now show their destination. Using one used to give a map of the area
  around you.
- Strongboxes now show their front, side and open-lid textures instead of duplicated faces and a blank side.
- Enchanted books from town hall chests now carry an enchantment instead of being blank.

## [1.4.0] - 2026-12-25

### Added

- Fabric and Forge builds for Minecraft 1.20.1, and Fabric and NeoForge builds for 1.21.1, 1.21.11 and 26.4.1, all from the same source.

### Fixed

- The Hatchet no longer fells a log wall or building when one natural leaf touches it.
- With farms or cities switched off, `/locate` and loot no longer search the world for them, which
  hung the server. Town halls and farmhouses give no map to a switched off kind, and `/locate` no
  longer finds the ones a world already generated.
- The Crowbar, tool smelting and Rotten Planks recipes now appear in the recipe book once you hold what they are made from.
- Homesteads have a tool cache, so every farm has a Hatchet. Farms already generated keep their old layout.
- Town squares sit at ground level instead of one block down, so squares in swamps are no longer flooded. Only newly generated chunks change.
- Town squares no longer lose their east street when a lamp has fallen: fallen lamps lie towards the middle of the square. Only newly generated chunks change.

## [1.3.0] - 2026-12-18

### Added

- Strongboxes in town halls, shops, clinic cellars and farm silos: iron-bound boxes that open only when pried, and hold emeralds, gold, enchanted books and the odd diamond.
- The Crowbar, found in workshops or crafted from three iron ingots, pries Strongboxes open. It repairs with iron ingots.
- The Jimmied advancement.

### Fixed

- Farms no longer generate with part of their plot over water or on steep ground; a start that would is skipped.
- Shop barrels and the town hall chest face into the room instead of the wall.

## [1.2.0] - 2026-12-17

### Added

- Towns and farms now appear in forests, flower, birch and dark forests, jungles, sparse and bamboo jungles, swamps and mangrove swamps, each built from local materials.
- New config: enabled switches for cities and farms, and hatchetMaxLogs (1 to 512), the most logs one Hatchet swing fells.

### Changed

- A fractional spacing such as 2.5 is now rejected instead of being cut to 2.

### Fixed

- Jungle farms keep jungle floors instead of sandstone.

## [1.1.0] - 2026-12-17

### Added

- Towns and farms in plains, savanna, taiga, snowy and desert biomes, each built from local materials and guarded by the local undead.
- Town squares, streets and eight building types, each with its own loot, plus maps that lead from towns to farms and back.
- Tipped carts, barricades, fallen lamp posts, flooded sinkholes and spawner cellars in clinics.
- Rotten Planks that give way under anything that walks on them unless it sneaks.
- The Machete clears a 3 by 3 by 3 patch of undergrowth, and the Hatchet fells a whole tree unless you sneak.
- Six advancements.
- `config/stillborough.json` sets how far apart towns and farms spawn.

### Changed

- Town streets follow the ground instead of staying level with the square.
- The icon is drawn from the Machete and Hatchet sprites.

## [1.0.0]

### Added

- Empty city blocks with a machete to recover and abandoned farms with a hatchet to recover in Minecraft 1.21.1.
