package net.stillborough.gametest;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.stillborough.Stillborough;
import net.stillborough.StillboroughContent;
import net.stillborough.block.RottenPlanksBlock;
import net.stillborough.block.StrongboxBlock;
import net.stillborough.compat.Compat;
import net.stillborough.config.StillboroughConfig;
import net.stillborough.config.StructureSpread;
import net.stillborough.item.TreeFeller;
import net.stillborough.world.ConfiguredSpreadPlacement;
import net.stillborough.world.DryJigsawStructure;

/** Shared game tests: one per README promise, run on every loader and Minecraft version. */
public final class StillboroughTests {
  private static final List<String> PALETTES =
      List.of("plains", "savanna", "taiga", "desert", "snowy", "forest", "jungle", "swamp");
  private static final Map<String, String> UNDEAD =
      Map.of(
          "plains", "zombie", "savanna", "zombie", "taiga", "zombie", "desert", "husk", "snowy",
          "stray", "forest", "zombie", "jungle", "zombie", "swamp", "zombie");
  private static final List<String> LOOT_TABLES =
      List.of(
          "city_house",
          "city_shop",
          "city_workshop",
          "city_tool_cache",
          "city_clinic",
          "city_town_hall",
          "farm_house",
          "farm_barn",
          "farm_tool_cache",
          "farm_cellar");

  public void everyCityAndFarmAssembles(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    BlockPos origin = test.absolutePos(BlockPos.ZERO);
    int chunkX = origin.getX() >> 4;
    int chunkZ = origin.getZ() >> 4;
    for (String palette : PALETTES) {
      for (String kind : List.of("city", "farm")) {
        var start =
            TestCompat.startAt(level, Stillborough.id(kind + "_" + palette), chunkX, chunkZ);
        test.assertTrue(
            TestCompat.structureValid(start), kind + "_" + palette + " assembled no pieces");
        if (kind.equals("farm")) {
          var farm = TestCompat.structure(level, Stillborough.id("farm_" + palette));
          test.assertTrue(
              farm instanceof DryJigsawStructure, "farm_" + palette + " does not check for water");
        }
        if (kind.equals("city")) {
          expectFullTown(test, palette, chunkX, chunkZ);
        }
      }
    }
    test.succeed();
  }

  private static void expectFullTown(GameTestHelper test, String palette, int chunkX, int chunkZ) {
    var start =
        TestCompat.startAt(test.getLevel(), Stillborough.id("city_" + palette), chunkX, chunkZ);
    var square = start.getPieces().get(0).getBoundingBox();
    var level = test.getLevel();
    var source = level.getChunkSource();
    int ground =
        source
            .getGenerator()
            .getFirstOccupiedHeight(
                (square.minX() + square.maxX()) / 2,
                (square.minZ() + square.maxZ()) / 2,
                Heightmap.Types.WORLD_SURFACE_WG,
                level,
                source.getGeneratorState().randomState());
    test.assertTrue(
        square.minY() == ground,
        "city_" + palette + " square floor is at " + square.minY() + ", ground at " + ground);
    // A floor over water with nothing solid below falls in when a worldgen disk turns it loose.
    test.assertTrue(
        start.getPieces().stream()
            .filter(piece -> piece.toString().contains("square_foundation"))
            .map(piece -> piece.getBoundingBox())
            .anyMatch(under ->
                under.minY() == square.minY() - 1
                    && under.getXSpan() == 17
                    && under.getZSpan() == 17
                    && square.isInside(under.getCenter().above())),
        "city_" + palette + " at " + chunkX + "," + chunkZ + " has no foundation under its square");
    long buildings =
        start.getPieces().stream()
            .map(Object::toString)
            .filter(piece ->
                !piece.contains("street")
                    && !piece.contains("square")
                    && !piece.contains("crossroads"))
            .count();
    test.assertTrue(
        start.getPieces().size() >= 7 && buildings >= 2,
        "city_"
            + palette
            + " at "
            + chunkX
            + ","
            + chunkZ
            + " is too small: "
            + start.getPieces().size()
            + " pieces, "
            + buildings
            + " buildings");
  }

  public void squaresNeverOpenOntoDeadEnds(GameTestHelper test) {
    // A street only attaches to an exit that faces out of its square's box.
    for (String palette : PALETTES) {
      for (String kind : List.of("green", "market", "well")) {
        String template = "city/" + palette + "/square_" + kind;
        var size =
            TestCompat.structureTemplates(test.getLevel())
                .get(Stillborough.id(template))
                .orElseThrow()
                .getSize();
        for (var jigsaw : TestCompat.infos(test.getLevel(), template, Blocks.JIGSAW)) {
          var facing = JigsawBlock.getFrontFacing(jigsaw.state());
          var out = jigsaw.pos().relative(facing);
          test.assertTrue(
              facing.getAxis().isVertical()
                  || out.getX() < 0
                  || out.getX() >= size.getX()
                  || out.getZ() < 0
                  || out.getZ() >= size.getZ(),
              template
                  + " is "
                  + size.getX()
                  + " by "
                  + size.getZ()
                  + ", enclosing its "
                  + facing
                  + " exit");
        }
      }
    }
    for (String palette : PALETTES) {
      for (int[] chunk :
          new int[][] {{397509, -599999}, {74, -106}, {4144, -5936}, {5624, -8056}}) {
        expectFullTown(test, palette, chunk[0], chunk[1]);
      }
    }
    test.succeed();
  }

  public void toolCachesHoldTheirTools(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (String palette : PALETTES) {
      expectContainer(
          level, test, "city/" + palette + "/workshop", Blocks.BARREL, "city_tool_cache");
      expectContainer(
          level, test, "farm/" + palette + "/farmstead", Blocks.BARREL, "farm_tool_cache");
      expectContainer(level, test, "farm/" + palette + "/croft", Blocks.BARREL, "farm_tool_cache");
      expectContainer(
          level, test, "farm/" + palette + "/homestead", Blocks.BARREL, "farm_tool_cache");
    }
    for (long seed = 0; seed < 8; seed++) {
      test.assertTrue(
          TestCompat.rollChest(level, "city_tool_cache", seed).stream()
              .anyMatch(stack -> stack.is(StillboroughContent.MACHETE.get())),
          "city tool cache lacks a machete");
      test.assertTrue(
          TestCompat.rollChest(level, "farm_tool_cache", seed).stream()
              .anyMatch(stack -> stack.is(StillboroughContent.HATCHET.get())),
          "farm tool cache lacks a hatchet");
    }
    test.succeed();
  }

  public void everyLootTableRollsItems(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (String table : LOOT_TABLES) {
      for (long seed = 0; seed < 4; seed++) {
        test.assertTrue(
            !TestCompat.rollChest(level, table, seed).isEmpty(),
            table + " rolled nothing with seed " + seed);
      }
    }
    List<ItemStack> townHallLoot =
        TestCompat.rollChest(level, "city_town_hall", 3318185797659316839L);
    List<ItemStack> enchantedBooks =
        townHallLoot.stream().filter(stack -> stack.is(Items.ENCHANTED_BOOK)).toList();
    test.assertTrue(
        !enchantedBooks.isEmpty(),
        "city_town_hall rolled no enchanted book with the reported seed");
    for (ItemStack book : enchantedBooks) {
      test.assertTrue(
          TestCompat.hasStoredEnchantments(book),
          "the town hall enchanted book is blank: " + book);
    }
    test.succeed();
  }

  public void clinicCellarsSpawnTheLocalUndead(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (String palette : PALETTES) {
      var spawners = TestCompat.infos(level, "city/" + palette + "/clinic", Blocks.SPAWNER);
      test.assertTrue(
          spawners.size() == 1, "clinic in " + palette + " has " + spawners.size() + " spawners");
      CompoundTag nbt = spawners.get(0).nbt();
      String mob =
          TestCompat.string(
              TestCompat.compound(TestCompat.compound(nbt, "SpawnData"), "entity"), "id");
      test.assertTrue(
          mob.equals("minecraft:" + UNDEAD.get(palette)), palette + " clinic spawns " + mob);

      var structure = TestCompat.structure(level, Stillborough.id("city_" + palette));
      var type =
          TestCompat.entityType(
              net.stillborough.compat.Compat.id("minecraft", UNDEAD.get(palette)));
      test.assertTrue(
          TestCompat.spawnsUndead(structure, type),
          "city_" + palette + " does not spawn its undead");
    }
    test.succeed();
  }

  public void spawnSpacingComesFromTheConfig(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    var config = StillboroughConfig.get();
    for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
      var set =
          TestCompat.structureSet(level, setting.id());
      test.assertTrue(
          set != null && set.structures().size() == PALETTES.size(),
          setting.name() + " structure set must list every palette");
      test.assertTrue(
          set.placement() instanceof ConfiguredSpreadPlacement placement
              && placement.setting() == setting
              && placement.spacing() == setting.spread(config).spacing()
              && placement.separation() == setting.spread(config).separation()
              && placement.enabled() == setting.spread(config).enabled(),
          setting.name() + " placement does not use the configured spacing");
    }
    test.succeed();
  }

  public void switchedOffStructuresNeverStart(GameTestHelper test) {
    var calculator = test.getLevel().getChunkSource().getGeneratorState();
    for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
      var on = ConfiguredSpreadPlacement.of(setting, new StructureSpread(true, 8, 2), 1234);
      var off = ConfiguredSpreadPlacement.of(setting, new StructureSpread(false, 8, 2), 1234);
      int starts = 0;
      for (int x = 0; x < 64; x++) {
        for (int z = 0; z < 64; z++) {
          test.assertTrue(
              !off.isStructureChunk(calculator, x, z), setting.name() + " started while off");
          starts += on.isStructureChunk(calculator, x, z) ? 1 : 0;
        }
      }
      test.assertTrue(starts >= 32, setting.name() + " placement found only " + starts + " starts");
    }
    test.succeed();
  }

  public void switchedOffStructuresAreNotSearched(GameTestHelper test) {
    for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
      var set = TestCompat.structureSet(test.getLevel(), setting.id());
      var structure = set.structures().get(0).structure();
      for (boolean enabled : new boolean[] {true, false}) {
        var placement =
            ConfiguredSpreadPlacement.of(setting, new StructureSpread(enabled, 8, 2), 1234);
        var state =
            TestCompat.structureState(
                test.getLevel(),
                structure.value().biomes().get(0),
                new StructureSet(set.structures(), placement));
        test.assertTrue(
            state.getPlacementsForStructure(structure).isEmpty() != enabled,
            setting.name() + " searchable must be " + enabled);
      }
    }
    test.succeed();
  }

  public void mapChestsNeverGiveBlankMaps(GameTestHelper test) {
    for (String chest : new String[] {"city_town_hall", "farm_house"}) {
      for (long seed = 0; seed < 20; seed++) {
        for (ItemStack stack : TestCompat.rollChest(test.getLevel(), chest, seed)) {
          test.assertFalse(TestCompat.isBlankMap(stack), chest + " gave a blank map");
        }
      }
    }
    test.assertFalse(
        TestCompat.applyMapFunction(test.getLevel()).isEmpty(), "a map with a destination was dropped");
    test.succeed();
  }

  public void farmsCheckTheBiomeBeforeTheGround(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    BlockPos origin = test.absolutePos(BlockPos.ZERO);
    int chunkX = origin.getX() >> 4;
    int chunkZ = origin.getZ() >> 4;
    int[] calls = new int[2];
    for (int i = 0; i < 2; i++) {
      boolean valid = i == 1;
      int[] count = new int[1];
      LevelHeightAccessor heights =
          (LevelHeightAccessor)
              Proxy.newProxyInstance(
                  LevelHeightAccessor.class.getClassLoader(),
                  new Class<?>[] {LevelHeightAccessor.class},
                  (proxy, method, args) -> {
                    count[0]++;
                    return method.invoke(level, args);
                  });
      TestCompat.generateAt(
          level, Stillborough.id("farm_plains"), chunkX, chunkZ, heights, biome -> valid);
      calls[i] = count[0];
    }
    test.assertTrue(calls[1] > 0, "an accepted farm sampled no ground");
    test.assertTrue(
        calls[0] < calls[1],
        "a rejected farm sampled " + calls[0] + " heights against " + calls[1] + " when accepted");
    test.succeed();
  }

  private static void loadConfig(String json) {
    try {
      Path file = Files.createTempFile("stillborough", ".json");
      Files.writeString(file, json);
      StillboroughConfig.load(file);
      Files.delete(file);
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  public void macheteClearsUndergrowth(GameTestHelper test) {
    for (int x = 0; x < 3; x++) {
      for (int z = 0; z < 3; z++) {
        test.setBlock(x, 1, z, Blocks.GRASS_BLOCK);
        test.setBlock(x, 2, z, TestCompat.shortGrass());
      }
    }
    test.setBlock(0, 2, 0, Blocks.OAK_FENCE);
    Player player = TestCompat.survivalPlayer(test);
    ItemStack machete = new ItemStack(StillboroughContent.MACHETE.get());
    TestCompat.setItemInHand(player, InteractionHand.MAIN_HAND, machete);
    TestCompat.useMacheteOn(player, machete, test.absolutePos(new BlockPos(1, 2, 1)));
    for (int x = 0; x < 3; x++) {
      for (int z = 0; z < 3; z++) {
        if (x != 0 || z != 0) {
          TestCompat.expectBlock(test, Blocks.AIR, x, 2, z);
        }
        TestCompat.expectBlock(test, Blocks.GRASS_BLOCK, x, 1, z);
      }
    }
    TestCompat.expectBlock(test, Blocks.OAK_FENCE, 0, 2, 0);
    test.assertTrue(
        machete.getDamageValue() == 8,
        "machete took " + machete.getDamageValue() + " damage, expected 8");
    test.assertTrue(
        TestCompat.onCooldown(player, StillboroughContent.MACHETE.get()),
        "machete has no cooldown after a swing");
    test.succeed();
  }

  public void toolsBehaveLikeIronTools(GameTestHelper test) {
    ItemStack machete = new ItemStack(StillboroughContent.MACHETE.get());
    ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET.get());
    test.assertTrue(
        machete.is(ItemTags.SWORDS) && hatchet.is(ItemTags.AXES), "tools must be enchantable");
    test.assertTrue(
        TestCompat.destroySpeed(machete, Blocks.VINE.defaultBlockState()) >= 12
            && TestCompat.destroySpeed(machete, Blocks.BAMBOO.defaultBlockState()) >= 12
            && TestCompat.isCorrectToolForDrops(machete, Blocks.COBWEB),
        "machete must cut plants and webs fast");
    test.assertTrue(
        TestCompat.destroySpeed(hatchet, Blocks.OAK_LOG.defaultBlockState()) > 1,
        "hatchet must chop logs");
    for (ItemStack tool : List.of(machete, hatchet)) {
      test.assertTrue(TestCompat.canRepair(tool), tool + " must repair with iron ingots");
    }
    for (String recipe :
        List.of("machete_smelting", "machete_blasting", "hatchet_smelting", "hatchet_blasting")) {
      test.assertTrue(
          TestCompat.recipePresent(test.getLevel(), Stillborough.id(recipe)),
          "missing recipe " + recipe);
    }
    test.succeed();
  }

  public void hatchetFellsATree(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    TestCompat.setItemInHand(
        player, InteractionHand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET.get()));
    player.gameMode.destroyBlock(test.absolutePos(new BlockPos(2, 1, 2)));
    test.runAfterDelay(
        2,
        () -> {
          for (int y = 1; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.AIR, 2, y, 2);
          }
          test.assertTrue(
              TestCompat.countItemEntities(test, Items.OAK_LOG, new BlockPos(2, 1, 2), 1.5) >= 4,
              "the felled tree did not drop its logs");
          test.succeed();
        });
  }

  public void hatchetFellsATreeInCreative(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.CREATIVE);
    TestCompat.setItemInHand(
        player, InteractionHand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET.get()));
    BlockPos origin = new BlockPos(2, 1, 2);
    player.gameMode.destroyBlock(test.absolutePos(origin));
    test.runAfterDelay(
        2,
        () -> {
          for (int y = 1; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.AIR, 2, y, 2);
          }
          test.assertTrue(
              TestCompat.countItemEntities(test, Items.OAK_LOG, origin, 2.0) >= 4,
              "the creative felled tree did not drop its logs");
          test.succeed();
        });
  }

  public void sneakingCutsOneLog(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    TestCompat.setSneaking(player, true);
    TestCompat.setItemInHand(
        player, InteractionHand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET.get()));
    player.gameMode.destroyBlock(test.absolutePos(new BlockPos(2, 1, 2)));
    test.runAfterDelay(
        2,
        () -> {
          TestCompat.expectBlock(test, Blocks.AIR, 2, 1, 2);
          for (int y = 2; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, y, 2);
          }
          test.succeed();
        });
  }

  public void hatchetFellsNoMoreThanTheConfiguredLogs(GameTestHelper test) {
    plantTree(test, true);
    for (int y = 6; y <= 9; y++) {
      test.setBlock(2, y, 2, Blocks.OAK_LOG);
    }
    BlockState leaves =
        Blocks.OAK_LEAVES
            .defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, false)
            .setValue(LeavesBlock.DISTANCE, 1);
    for (int x = 1; x <= 3; x++) {
      for (int z = 1; z <= 3; z++) {
        test.setBlock(x, 10, z, leaves);
      }
    }
    int limit = StillboroughConfig.get().hatchetMaxLogs();
    test.assertTrue(limit == 64, "the default log limit is " + limit);
    var original = StillboroughConfig.get();
    try {
      loadConfig("{\"hatchetMaxLogs\": 6}");
      ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET.get());
      BlockPos base = new BlockPos(2, 1, 2);
      BlockState log = test.getBlockState(base);
      test.setBlock(base, Blocks.AIR);
      int felled = TreeFeller.fell(test.getLevel(), test.absolutePos(base), log, null, hatchet);
      test.assertTrue(felled == 6, "felled " + felled + " logs with a limit of 6");
      TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, 8, 2);
    } finally {
      loadConfig(original.toJson());
    }
    test.succeed();
  }

  public void hatchetSparesBuildings(GameTestHelper test) {
    plantTree(test, false);
    ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET.get());
    BlockPos base = new BlockPos(2, 1, 2);
    BlockState log = test.getBlockState(base);
    test.setBlock(base, Blocks.AIR);
    int felled = TreeFeller.fell(test.getLevel(), test.absolutePos(base), log, null, hatchet);
    test.assertTrue(felled == 0, "a pillar with placed leaves lost " + felled + " logs");
    TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, 2, 2);

    // A 7 by 4 wall with one natural leaf on an end.
    for (int x = 0; x < 7; x++) {
      for (int y = 1; y <= 4; y++) {
        test.setBlock(x, y, 6, Blocks.OAK_LOG);
      }
    }
    test.setBlock(
        0,
        5,
        6,
        Blocks.OAK_LEAVES
            .defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, false)
            .setValue(LeavesBlock.DISTANCE, 1));
    BlockPos cut = new BlockPos(3, 1, 6);
    BlockState cutLog = test.getBlockState(cut);
    test.setBlock(cut, Blocks.AIR);
    felled = TreeFeller.fell(test.getLevel(), test.absolutePos(cut), cutLog, null, hatchet);
    test.assertTrue(felled == 0, "a wall with one natural leaf lost " + felled + " logs");

    // A wall bigger than one swing, with the leaf beside the cut: its ends are out of reach.
    test.setBlock(
        3,
        1,
        5,
        Blocks.OAK_LEAVES
            .defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, false)
            .setValue(LeavesBlock.DISTANCE, 1));
    var original = StillboroughConfig.get();
    try {
      loadConfig("{\"hatchetMaxLogs\": 4}");
      felled = TreeFeller.fell(test.getLevel(), test.absolutePos(cut), cutLog, null, hatchet);
    } finally {
      loadConfig(original.toJson());
    }
    test.assertTrue(felled == 0, "a wall bigger than the log limit lost " + felled + " logs");
    test.succeed();
  }

  public void hatchetFellsVanillaTrees(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    List<String> features =
        new ArrayList<>(
            List.of(
                "oak",
                "fancy_oak",
                "birch",
                "spruce",
                "pine",
                "mega_spruce",
                "mega_pine",
                "jungle_tree",
                "mega_jungle_tree",
                "acacia",
                "dark_oak",
                "cherry",
                "mangrove",
                "tall_mangrove",
                "azalea_tree",
                "swamp_oak"));
    //? if >=1.21.11 {
    /*features.add("pale_oak");
    *///?}
    BlockPos corner = test.absolutePos(BlockPos.ZERO);
    List<String> spared = new ArrayList<>();
    int index = 0;
    for (String feature : features) {
      int grown = 0;
      for (long seed = 0; seed < 20; seed++) {
        BlockPos base =
            new BlockPos(corner.getX() + index % 8 * 16, 270, corner.getZ() + index / 8 * 16);
        index++;
        // The test world outlives a run, so clear the plot before growing on it.
        for (BlockPos pos :
            BlockPos.betweenClosed(base.offset(-7, -3, -7), base.offset(7, 45, 7))) {
          level.setBlock(
              pos,
              (pos.getY() < base.getY() ? Blocks.DIRT : Blocks.AIR).defaultBlockState(),
              2);
        }
        String label = feature + " seed " + seed;
        if (!TestCompat.placeFeature(level, Compat.id("minecraft", feature), seed, base)) {
          continue;
        }
        grown++;
        BlockPos trunk = null;
        for (BlockPos pos :
            BlockPos.betweenClosed(base.offset(-7, -3, -7), base.offset(7, 45, 7))) {
          if (level.getBlockState(pos).is(BlockTags.LOGS)
              && (trunk == null
                  || pos.getY() < trunk.getY()
                  || (pos.getY() == trunk.getY() && pos.distSqr(base) < trunk.distSqr(base)))) {
            trunk = pos.immutable();
          }
        }
        test.assertTrue(trunk != null, label + " grew no logs");
        BlockState log = level.getBlockState(trunk);
        level.setBlock(trunk, Blocks.AIR.defaultBlockState(), 3);
        if (TreeFeller.fell(
                level, trunk, log, null, new ItemStack(StillboroughContent.HATCHET.get()))
            == 0) {
          spared.add(label);
        }
        level
            .getEntitiesOfClass(ItemEntity.class, new AABB(base).inflate(20), entity -> true)
            .forEach(ItemEntity::discard);
      }
      test.assertTrue(grown > 0, feature + " never grew");
    }
    test.assertTrue(spared.isEmpty(), "trees left standing: " + spared);
    test.succeed();
  }

  public void hatchetStopsBeforeBreaking(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET.get());
    hatchet.setDamageValue(hatchet.getMaxDamage() - 2);
    TestCompat.setItemInHand(player, InteractionHand.MAIN_HAND, hatchet);
    BlockPos origin = new BlockPos(2, 1, 2);
    player.gameMode.destroyBlock(test.absolutePos(origin));
    test.runAfterDelay(
        2,
        () -> {
          TestCompat.expectBlock(test, Blocks.AIR, 2, 1, 2);
          for (int y = 2; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, y, 2);
          }
          ItemStack held = player.getMainHandItem();
          test.assertTrue(
              !held.isEmpty() && held.getDamageValue() == held.getMaxDamage() - 1,
              "hatchet broke or took the wrong damage: "
                  + held.getDamageValue()
                  + " of "
                  + held.getMaxDamage());
          test.assertTrue(
              TestCompat.countItemEntities(test, Items.OAK_LOG, origin, 2.0) == 1,
              "only the origin log should drop when the last use is spent");
          test.succeed();
        });
  }

  public void cancelledHatchetBreakDoesNotFell(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.ADVENTURE);
    TestCompat.setItemInHand(
        player, InteractionHand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET.get()));
    BlockPos origin = new BlockPos(2, 1, 2);
    test.assertTrue(
        !player.gameMode.destroyBlock(test.absolutePos(origin)),
        "an adventure-mode break must be refused");
    test.runAfterDelay(
        2,
        () -> {
          for (int y = 1; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, y, 2);
          }
          test.assertTrue(
              TestCompat.countItemEntities(test, Items.OAK_LOG, origin, 2.0) == 0,
              "a refused break must not drop logs");
          test.assertTrue(
              player.getMainHandItem().getDamageValue() == 0,
              "a refused break must not use the hatchet");
          test.succeed();
        });
  }

  public void cancelledHatchetBreakWithReplacementDoesNotFell(GameTestHelper test) {
    plantTree(test, true);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    TestCompat.setItemInHand(
        player, InteractionHand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET.get()));
    player.addTag("stillborough_cancel_break");
    BlockPos origin = new BlockPos(2, 1, 2);
    player.gameMode.destroyBlock(test.absolutePos(origin));
    test.runAfterDelay(
        2,
        () -> {
          TestCompat.expectBlock(test, Blocks.STRIPPED_OAK_LOG, 2, 1, 2);
          for (int y = 2; y <= 5; y++) {
            TestCompat.expectBlock(test, Blocks.OAK_LOG, 2, y, 2);
          }
          test.assertTrue(
              TestCompat.countItemEntities(test, Items.OAK_LOG, origin, 2.0) == 0,
              "a cancelled break must not drop logs");
          test.assertTrue(
              player.getMainHandItem().getDamageValue() == 0,
              "a cancelled break must not use the hatchet");
          test.succeed();
        });
  }

  public void rottenPlanksGiveWayUnderAZombie(GameTestHelper test) {
    test.setBlock(1, 1, 1, StillboroughContent.ROTTEN_PLANKS.get());
    test.spawn(TestCompat.entityType(Compat.id("minecraft", "zombie")), new Vec3(1.5, 2, 1.5));
    test.runAfterDelay(
        RottenPlanksBlock.COLLAPSE_DELAY + 20,
        () -> {
          TestCompat.expectBlock(test, Blocks.AIR, 1, 1, 1);
          test.succeed();
        });
  }

  public void rottenPlanksHoldASneakingPlayer(GameTestHelper test) {
    BlockPos pos = new BlockPos(1, 1, 1);
    test.setBlock(pos, StillboroughContent.ROTTEN_PLANKS.get());
    ServerLevel level = test.getLevel();
    BlockPos absolute = test.absolutePos(pos);
    Block planks = StillboroughContent.ROTTEN_PLANKS.get();
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setSneaking(player, true);
    planks.stepOn(level, absolute, level.getBlockState(absolute), player);
    test.assertTrue(
        !TestCompat.blockTicksQueued(level, absolute, planks), "planks broke under a sneak");
    TestCompat.setSneaking(player, false);
    planks.stepOn(level, absolute, level.getBlockState(absolute), player);
    test.assertTrue(
        TestCompat.blockTicksQueued(level, absolute, planks), "planks held a walking player");
    test.succeed();
  }

  public void crowbarPriesAStrongboxOpen(GameTestHelper test) {
    BlockPos pos = new BlockPos(1, 1, 1);
    test.setBlock(pos, StillboroughContent.STRONGBOX.get());
    ServerLevel level = test.getLevel();
    BlockPos absolute = test.absolutePos(pos);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    ItemStack crowbar = new ItemStack(StillboroughContent.CROWBAR.get());
    TestCompat.setItemInHand(player, InteractionHand.MAIN_HAND, crowbar);
    TestCompat.useItemOn(
        level.getBlockState(absolute), crowbar, level, player, InteractionHand.MAIN_HAND, absolute);
    test.assertTrue(
        level.getBlockState(absolute).getValue(StrongboxBlock.PRIED), "the strongbox stayed shut");
    test.assertTrue(
        crowbar.getDamageValue() == StrongboxBlock.PRY_DAMAGE,
        "prying must cost the crowbar durability");
    test.assertTrue(
        !level
            .getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2), entity -> true)
            .isEmpty(),
        "an opened strongbox must spill loot");
    test.assertTrue(
        TestCompat.advancementDone(player, Stillborough.id("adventure/jimmied")),
        "prying grants Jimmied");
    TestCompat.useItemOn(
        level.getBlockState(absolute), crowbar, level, player, InteractionHand.MAIN_HAND, absolute);
    test.assertTrue(
        crowbar.getDamageValue() == StrongboxBlock.PRY_DAMAGE,
        "an open strongbox cannot be pried again");
    test.succeed();
  }

  public void strongboxStaysLockedWithoutACrowbar(GameTestHelper test) {
    BlockPos pos = new BlockPos(1, 1, 1);
    test.setBlock(pos, StillboroughContent.STRONGBOX.get());
    ServerLevel level = test.getLevel();
    BlockPos absolute = test.absolutePos(pos);
    ServerPlayer player = TestCompat.serverPlayer(test);
    TestCompat.setGameMode(player, GameType.SURVIVAL);
    // Through the game's own right click, which decides what reaches the block. A consumed click
    // means the box answered with its lock hint.
    for (ItemStack hand : List.of(ItemStack.EMPTY, new ItemStack(Items.IRON_INGOT))) {
      TestCompat.setItemInHand(player, InteractionHand.MAIN_HAND, hand);
      test.assertTrue(
          TestCompat.rightClick(player, absolute).consumesAction(),
          "a locked strongbox ignored a right click");
    }
    test.assertTrue(
        !level.getBlockState(absolute).getValue(StrongboxBlock.PRIED), "the lock must hold");
    test.assertTrue(
        level
            .getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2), entity -> true)
            .isEmpty(),
        "a locked strongbox spills nothing");
    test.succeed();
  }

  public void blockItemsUseTheBlockName(GameTestHelper test) {
    for (Item item :
        List.of(
            StillboroughContent.ROTTEN_PLANKS_ITEM.get(),
            StillboroughContent.STRONGBOX_ITEM.get())) {
      var name = (TranslatableContents) new ItemStack(item).getHoverName().getContents();
      String block = ((BlockItem) item).getBlock().getDescriptionId();
      test.assertTrue(name.getKey().equals(block), "item named by " + name.getKey());
    }
    test.succeed();
  }

  public void strongboxAlwaysSpillsSeveralStacks(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (long seed = 0; seed < 16; seed++) {
      List<ItemStack> loot = TestCompat.rollTable(level, StrongboxBlock.LOOT_ID, seed);
      test.assertTrue(
          loot.size() >= 2, "strongbox rolled " + loot.size() + " stacks with seed " + seed);
    }
    test.succeed();
  }

  public void crowbarIsAnIronTool(GameTestHelper test) {
    ItemStack crowbar = new ItemStack(StillboroughContent.CROWBAR.get());
    test.assertTrue(TestCompat.canRepair(crowbar), "the crowbar must repair with iron ingots");
    for (String recipe : List.of("crowbar", "crowbar_smelting", "crowbar_blasting")) {
      test.assertTrue(
          TestCompat.recipePresent(test.getLevel(), Stillborough.id(recipe)),
          "missing recipe " + recipe);
    }
    boolean found = false;
    for (long seed = 0; seed < 64 && !found; seed++) {
      found =
          TestCompat.rollChest(test.getLevel(), "city_workshop", seed).stream()
              .anyMatch(stack -> stack.is(StillboroughContent.CROWBAR.get()));
    }
    test.assertTrue(found, "workshops must stock crowbars");
    test.succeed();
  }

  public void townsAndFarmsHoldStrongboxes(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (String palette : PALETTES) {
      for (String template :
          List.of(
              "city/" + palette + "/town_hall",
              "city/" + palette + "/shop",
              "city/" + palette + "/clinic",
              "farm/" + palette + "/farmstead")) {
        test.assertTrue(
            !TestCompat.infos(level, template, StillboroughContent.STRONGBOX.get()).isEmpty(),
            template + " has no strongbox");
      }
    }
    test.succeed();
  }

  public void advancementsLoad(GameTestHelper test) {
    var server = test.getLevel().getServer();
    for (String name :
        List.of(
            "empty_streets",
            "gone_to_seed",
            "clearing_the_way",
            "timber",
            "mind_your_step",
            "salvage_rights",
            "jimmied")) {
      test.assertTrue(
          TestCompat.advancementLoaded(server, Stillborough.id("adventure/" + name)),
          "missing advancement " + name);
    }
    test.succeed();
  }

  private static void expectContainer(
      ServerLevel level, GameTestHelper test, String template, Block block, String table) {
    String wanted = Stillborough.MOD_ID + ":chests/" + table;
    test.assertTrue(
        TestCompat.infos(level, template, block).stream()
            .anyMatch(info ->
                info.nbt() != null && wanted.equals(TestCompat.string(info.nbt(), "LootTable"))),
        template + " has no " + table + " container");
  }

  /** A five-log oak with a crown of leaves, grown ({@code natural}) or placed by a builder. */
  private static void plantTree(GameTestHelper test, boolean natural) {
    BlockState leaves =
        Blocks.OAK_LEAVES
            .defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, !natural)
            .setValue(LeavesBlock.DISTANCE, 1);
    for (int x = 1; x <= 3; x++) {
      for (int z = 1; z <= 3; z++) {
        for (int y = 4; y <= 6; y++) {
          test.setBlock(x, y, z, leaves);
        }
      }
    }
    for (int y = 1; y <= 5; y++) {
      test.setBlock(2, y, 2, Blocks.OAK_LOG);
    }
  }
}
