package net.stillborough.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ItemActionResult;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.structure.Structure;
import net.stillborough.Stillborough;
import net.stillborough.StillboroughContent;
import net.stillborough.block.RottenPlanksBlock;
import net.stillborough.block.StrongboxBlock;
import net.stillborough.config.StillboroughConfig;
import net.stillborough.config.StructureSpread;
import net.stillborough.item.TreeFeller;
import net.stillborough.world.ConfiguredSpreadPlacement;
import net.stillborough.world.DryJigsawStructure;

public final class StillboroughTests implements FabricGameTest {
    private static final List<String> PALETTES = List.of("plains", "savanna", "taiga", "desert", "snowy",
            "forest", "jungle", "swamp");
    private static final Map<String, String> UNDEAD = Map.of("plains", "zombie", "savanna", "zombie",
            "taiga", "zombie", "desert", "husk", "snowy", "stray", "forest", "zombie", "jungle", "zombie",
            "swamp", "zombie");
    private static final List<String> LOOT_TABLES = List.of("city_house", "city_shop", "city_workshop",
            "city_tool_cache", "city_clinic", "city_town_hall", "farm_house", "farm_barn", "farm_tool_cache",
            "farm_cellar");

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void everyCityAndFarmAssembles(TestContext test) {
        ChunkPos chunk = new ChunkPos(test.getAbsolutePos(BlockPos.ORIGIN));
        for (String palette : PALETTES) {
            for (String kind : List.of("city", "farm")) {
                StructureStart start = startAt(test, kind + "_" + palette, chunk);
                test.assertTrue(start.hasChildren(), kind + "_" + palette + " assembled no pieces");
                if (kind.equals("farm")) {
                    var farm = test.getWorld().getRegistryManager().get(RegistryKeys.STRUCTURE)
                            .get(Stillborough.id("farm_" + palette));
                    test.assertTrue(farm instanceof DryJigsawStructure, "farm_" + palette + " does not check for water");
                }
                if (kind.equals("city")) {
                    expectFullTown(test, palette, chunk);
                }
            }
        }
        test.complete();
    }

    private static void expectFullTown(TestContext test, String palette, ChunkPos chunk) {
        StructureStart start = startAt(test, "city_" + palette, chunk);
        long buildings = start.getChildren().stream()
                .map(Object::toString)
                .filter(piece -> !piece.contains("street") && !piece.contains("square")
                        && !piece.contains("crossroads"))
                .count();
        test.assertTrue(start.getChildren().size() >= 6 && buildings >= 2,
                "city_" + palette + " at " + chunk + " is too small: " + start.getChildren().size() + " pieces, "
                        + buildings + " buildings");
    }

    private static StructureStart startAt(TestContext test, String name, ChunkPos chunk) {
        ServerWorld world = test.getWorld();
        Structure structure = world.getRegistryManager().get(RegistryKeys.STRUCTURE).get(Stillborough.id(name));
        test.assertTrue(structure != null, name + " is not registered");
        var generator = world.getChunkManager().getChunkGenerator();
        return structure.createStructureStart(world.getRegistryManager(), generator, generator.getBiomeSource(),
                world.getChunkManager().getNoiseConfig(), world.getStructureTemplateManager(), world.getSeed(),
                chunk, 0, world, biome -> true);
    }

    /** Chunks where a green square once opened onto two dead ends and the town stopped at the square. */
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void squaresNeverOpenOntoDeadEnds(TestContext test) {
        for (String palette : PALETTES) {
            for (ChunkPos chunk : List.of(new ChunkPos(397509, -599999), new ChunkPos(74, -106),
                    new ChunkPos(4144, -5936), new ChunkPos(5624, -8056))) {
                expectFullTown(test, palette, chunk);
            }
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void toolCachesHoldTheirTools(TestContext test) {
        for (String palette : PALETTES) {
            expectContainer(test, "city/" + palette + "/workshop", Blocks.BARREL, "city_tool_cache");
            expectContainer(test, "farm/" + palette + "/farmstead", Blocks.BARREL, "farm_tool_cache");
            expectContainer(test, "farm/" + palette + "/croft", Blocks.BARREL, "farm_tool_cache");
        }
        for (long seed = 0; seed < 8; seed++) {
            test.assertTrue(roll(test, "city_tool_cache", seed).stream()
                    .anyMatch(stack -> stack.isOf(StillboroughContent.MACHETE)), "city tool cache lacks a machete");
            test.assertTrue(roll(test, "farm_tool_cache", seed).stream()
                    .anyMatch(stack -> stack.isOf(StillboroughContent.HATCHET)), "farm tool cache lacks a hatchet");
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void everyLootTableRollsItems(TestContext test) {
        for (String table : LOOT_TABLES) {
            for (long seed = 0; seed < 4; seed++) {
                test.assertTrue(!roll(test, table, seed).isEmpty(), table + " rolled nothing with seed " + seed);
            }
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void clinicCellarsSpawnTheLocalUndead(TestContext test) {
        for (String palette : PALETTES) {
            var spawners = infos(test, "city/" + palette + "/clinic", Blocks.SPAWNER);
            test.assertTrue(spawners.size() == 1, "clinic in " + palette + " has " + spawners.size() + " spawners");
            String mob = spawners.get(0).nbt().getCompound("SpawnData").getCompound("entity").getString("id");
            test.assertTrue(mob.equals("minecraft:" + UNDEAD.get(palette)), palette + " clinic spawns " + mob);

            var spawns = test.getWorld().getRegistryManager().get(RegistryKeys.STRUCTURE)
                    .get(Stillborough.id("city_" + palette)).getStructureSpawns().get(SpawnGroup.MONSTER);
            test.assertTrue(spawns != null && spawns.spawns().getEntries().stream()
                    .anyMatch(entry -> entry.type == Registries.ENTITY_TYPE.get(Identifier.ofVanilla(UNDEAD.get(palette)))),
                    "city_" + palette + " does not spawn its undead");
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void spawnSpacingComesFromTheConfig(TestContext test) {
        var sets = test.getWorld().getRegistryManager().get(RegistryKeys.STRUCTURE_SET);
        var config = StillboroughConfig.get();
        for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
            var set = sets.get(Stillborough.id(setting == ConfiguredSpreadPlacement.Setting.CITY ? "cities" : "farms"));
            test.assertTrue(set != null && set.structures().size() == PALETTES.size(),
                    setting.asString() + " structure set must list every palette");
            test.assertTrue(set.placement() instanceof ConfiguredSpreadPlacement placement
                    && placement.setting() == setting
                    && placement.getSpacing() == setting.spread(config).spacing()
                    && placement.getSeparation() == setting.spread(config).separation()
                    && placement.enabled() == setting.spread(config).enabled(),
                    setting.asString() + " placement does not use the configured spacing");
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void switchedOffStructuresNeverStart(TestContext test) {
        var calculator = test.getWorld().getChunkManager().getStructurePlacementCalculator();
        for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
            var on = ConfiguredSpreadPlacement.of(setting, new StructureSpread(true, 8, 2), 1234);
            var off = ConfiguredSpreadPlacement.of(setting, new StructureSpread(false, 8, 2), 1234);
            int starts = 0;
            for (int x = 0; x < 64; x++) {
                for (int z = 0; z < 64; z++) {
                    test.assertTrue(!off.shouldGenerate(calculator, x, z), setting.asString() + " started while off");
                    starts += on.shouldGenerate(calculator, x, z) ? 1 : 0;
                }
            }
            test.assertTrue(starts >= 32, setting.asString() + " placement found only " + starts + " starts");
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void macheteClearsUndergrowth(TestContext test) {
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                test.setBlockState(x, 1, z, Blocks.GRASS_BLOCK);
                test.setBlockState(x, 2, z, Blocks.SHORT_GRASS);
            }
        }
        test.setBlockState(0, 2, 0, Blocks.OAK_FENCE);
        PlayerEntity player = test.createMockPlayer(GameMode.SURVIVAL);
        ItemStack machete = new ItemStack(StillboroughContent.MACHETE);
        player.setStackInHand(Hand.MAIN_HAND, machete);
        // useStackOnBlock clicks the block beside the given one in the given direction.
        test.useStackOnBlock(player, machete, new BlockPos(1, 1, 1), Direction.UP);
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                if (x != 0 || z != 0) {
                    test.expectBlock(Blocks.AIR, x, 2, z);
                }
                test.expectBlock(Blocks.GRASS_BLOCK, x, 1, z);
            }
        }
        test.expectBlock(Blocks.OAK_FENCE, 0, 2, 0);
        test.assertTrue(machete.getDamage() == 8, "machete took " + machete.getDamage() + " damage, expected 8");
        test.assertTrue(player.getItemCooldownManager().isCoolingDown(StillboroughContent.MACHETE),
                "machete has no cooldown after a swing");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void toolsBehaveLikeIronTools(TestContext test) {
        ItemStack machete = new ItemStack(StillboroughContent.MACHETE);
        ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET);
        test.assertTrue(machete.isIn(ItemTags.SWORDS) && hatchet.isIn(ItemTags.AXES), "tools must be enchantable");
        test.assertTrue(machete.getMiningSpeedMultiplier(Blocks.VINE.getDefaultState()) >= 12
                && machete.getMiningSpeedMultiplier(Blocks.BAMBOO.getDefaultState()) >= 12
                && machete.isSuitableFor(Blocks.COBWEB.getDefaultState()), "machete must cut plants and webs fast");
        test.assertTrue(hatchet.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState()) > 1,
                "hatchet must chop logs");
        for (ItemStack tool : List.of(machete, hatchet)) {
            test.assertTrue(tool.getItem().canRepair(tool, new ItemStack(Items.IRON_INGOT)),
                    tool + " must repair with iron ingots");
        }
        var recipes = test.getWorld().getRecipeManager();
        for (String recipe : List.of("machete_smelting", "machete_blasting", "hatchet_smelting", "hatchet_blasting")) {
            test.assertTrue(recipes.get(Stillborough.id(recipe)).isPresent(), "missing recipe " + recipe);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hatchetFellsATree(TestContext test) {
        plantTree(test, true);
        ServerPlayerEntity player = serverPlayer(test);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET));
        player.interactionManager.tryBreakBlock(test.getAbsolutePos(new BlockPos(2, 1, 2)));
        for (int y = 1; y <= 5; y++) {
            test.expectBlock(Blocks.AIR, 2, y, 2);
        }
        test.expectItemsAt(Items.OAK_LOG, new BlockPos(2, 1, 2), 1.5, 4);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void sneakingCutsOneLog(TestContext test) {
        plantTree(test, true);
        ServerPlayerEntity player = serverPlayer(test);
        player.setSneaking(true);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(StillboroughContent.HATCHET));
        player.interactionManager.tryBreakBlock(test.getAbsolutePos(new BlockPos(2, 1, 2)));
        test.expectBlock(Blocks.AIR, 2, 1, 2);
        test.expectBlock(Blocks.OAK_LOG, 2, 2, 2);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hatchetFellsNoMoreThanTheConfiguredLogs(TestContext test) throws IOException {
        plantTree(test, true);
        for (int y = 6; y <= 9; y++) {
            test.setBlockState(2, y, 2, Blocks.OAK_LOG);
        }
        int limit = StillboroughConfig.get().hatchetMaxLogs();
        test.assertTrue(limit == 64, "the default log limit is " + limit);
        var original = StillboroughConfig.get();
        Path file = Files.createTempFile("stillborough", ".json");
        try {
            Files.writeString(file, "{\"hatchetMaxLogs\": 6}");
            StillboroughConfig.load(file);
            ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET);
            BlockPos base = new BlockPos(2, 1, 2);
            BlockState log = test.getBlockState(base);
            test.setBlockState(base, Blocks.AIR);
            int felled = TreeFeller.fell(test.getWorld(), test.getAbsolutePos(base), log, null, hatchet);
            test.assertTrue(felled == 6, "felled " + felled + " logs with a limit of 6");
            test.expectBlock(Blocks.OAK_LOG, 2, 8, 2);
        } finally {
            Files.writeString(file, original.toJson());
            StillboroughConfig.load(file);
            Files.delete(file);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hatchetSparesBuildings(TestContext test) {
        plantTree(test, false);
        ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET);
        BlockPos base = new BlockPos(2, 1, 2);
        BlockState log = test.getBlockState(base);
        test.setBlockState(base, Blocks.AIR);
        int felled = TreeFeller.fell(test.getWorld(), test.getAbsolutePos(base), log, null, hatchet);
        test.assertTrue(felled == 0, "a pillar with placed leaves lost " + felled + " logs");
        test.expectBlock(Blocks.OAK_LOG, 2, 2, 2);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hatchetStopsBeforeBreaking(TestContext test) {
        plantTree(test, true);
        ItemStack hatchet = new ItemStack(StillboroughContent.HATCHET);
        hatchet.setDamage(hatchet.getMaxDamage() - 3);
        BlockPos base = new BlockPos(2, 1, 2);
        BlockState log = test.getBlockState(base);
        test.setBlockState(base, Blocks.AIR);
        int felled = TreeFeller.fell(test.getWorld(), test.getAbsolutePos(base), log, null, hatchet);
        test.assertTrue(felled == 2 && !hatchet.isEmpty() && hatchet.getDamage() == hatchet.getMaxDamage() - 1,
                "felled " + felled + " logs, damage " + hatchet.getDamage());
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void rottenPlanksGiveWayUnderAZombie(TestContext test) {
        test.setBlockState(1, 1, 1, StillboroughContent.ROTTEN_PLANKS);
        test.spawnEntity(EntityType.ZOMBIE, new Vec3d(1.5, 2, 1.5));
        test.waitAndRun(RottenPlanksBlock.COLLAPSE_DELAY + 20, () -> {
            test.expectBlock(Blocks.AIR, 1, 1, 1);
            test.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void rottenPlanksHoldASneakingPlayer(TestContext test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlockState(pos, StillboroughContent.ROTTEN_PLANKS);
        ServerWorld world = test.getWorld();
        BlockPos absolute = test.getAbsolutePos(pos);
        Block planks = StillboroughContent.ROTTEN_PLANKS;
        ServerPlayerEntity player = serverPlayer(test);
        player.setSneaking(true);
        planks.onSteppedOn(world, absolute, world.getBlockState(absolute), player);
        test.assertTrue(!world.getBlockTickScheduler().isQueued(absolute, planks), "planks broke under a sneak");
        player.setSneaking(false);
        planks.onSteppedOn(world, absolute, world.getBlockState(absolute), player);
        test.assertTrue(world.getBlockTickScheduler().isQueued(absolute, planks), "planks held a walking player");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void crowbarPriesAStrongboxOpen(TestContext test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlockState(pos, StillboroughContent.STRONGBOX);
        ServerWorld world = test.getWorld();
        BlockPos absolute = test.getAbsolutePos(pos);
        ServerPlayerEntity player = serverPlayer(test);
        player.changeGameMode(GameMode.SURVIVAL);
        ItemStack crowbar = new ItemStack(StillboroughContent.CROWBAR);
        player.setStackInHand(Hand.MAIN_HAND, crowbar);
        var hit = new BlockHitResult(Vec3d.ofCenter(absolute), Direction.UP, absolute, false);
        world.getBlockState(absolute).onUseWithItem(crowbar, world, player, Hand.MAIN_HAND, hit);
        test.assertTrue(world.getBlockState(absolute).get(StrongboxBlock.PRIED), "the strongbox stayed shut");
        test.assertTrue(crowbar.getDamage() == StrongboxBlock.PRY_DAMAGE, "prying must cost the crowbar durability");
        test.assertTrue(!world.getEntitiesByType(EntityType.ITEM, new Box(absolute).expand(2), item -> true).isEmpty(),
                "an opened strongbox must spill loot");
        var advancement = world.getServer().getAdvancementLoader().get(Stillborough.id("adventure/jimmied"));
        test.assertTrue(player.getAdvancementTracker().getProgress(advancement).isDone(), "prying grants Jimmied");
        world.getBlockState(absolute).onUseWithItem(crowbar, world, player, Hand.MAIN_HAND, hit);
        test.assertTrue(crowbar.getDamage() == StrongboxBlock.PRY_DAMAGE, "an open strongbox cannot be pried again");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void strongboxStaysLockedWithoutACrowbar(TestContext test) {
        BlockPos pos = new BlockPos(1, 1, 1);
        test.setBlockState(pos, StillboroughContent.STRONGBOX);
        ServerWorld world = test.getWorld();
        BlockPos absolute = test.getAbsolutePos(pos);
        ServerPlayerEntity player = serverPlayer(test);
        ItemStack hand = new ItemStack(Items.IRON_INGOT);
        var hit = new BlockHitResult(Vec3d.ofCenter(absolute), Direction.UP, absolute, false);
        var result = world.getBlockState(absolute).onUseWithItem(hand, world, player, Hand.MAIN_HAND, hit);
        test.assertTrue(result == ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "other items must not pry");
        test.assertTrue(world.getBlockState(absolute).onUse(world, player, hit).isAccepted(), "using it must answer");
        test.assertTrue(!world.getBlockState(absolute).get(StrongboxBlock.PRIED), "the lock must hold");
        test.assertTrue(world.getEntitiesByType(EntityType.ITEM, new Box(absolute).expand(2), item -> true).isEmpty(),
                "a locked strongbox spills nothing");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void strongboxLootIsBetterThanChestLoot(TestContext test) {
        for (long seed = 0; seed < 16; seed++) {
            List<ItemStack> loot = rollTable(test, StrongboxBlock.LOOT, seed);
            test.assertTrue(loot.size() >= 2, "strongbox rolled " + loot.size() + " stacks with seed " + seed);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void crowbarIsAnIronTool(TestContext test) {
        ItemStack crowbar = new ItemStack(StillboroughContent.CROWBAR);
        test.assertTrue(crowbar.getItem().canRepair(crowbar, new ItemStack(Items.IRON_INGOT)),
                "the crowbar must repair with iron ingots");
        var recipes = test.getWorld().getRecipeManager();
        for (String recipe : List.of("crowbar", "crowbar_smelting", "crowbar_blasting")) {
            test.assertTrue(recipes.get(Stillborough.id(recipe)).isPresent(), "missing recipe " + recipe);
        }
        boolean found = false;
        for (long seed = 0; seed < 64 && !found; seed++) {
            found = roll(test, "city_workshop", seed).stream().anyMatch(stack -> stack.isOf(StillboroughContent.CROWBAR));
        }
        test.assertTrue(found, "workshops must stock crowbars");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void townsAndFarmsHoldStrongboxes(TestContext test) {
        for (String palette : PALETTES) {
            for (String template : List.of("city/" + palette + "/town_hall", "city/" + palette + "/shop",
                    "city/" + palette + "/clinic", "farm/" + palette + "/farmstead")) {
                test.assertTrue(!infos(test, template, StillboroughContent.STRONGBOX).isEmpty(),
                        template + " has no strongbox");
            }
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void advancementsLoad(TestContext test) {
        var loader = test.getWorld().getServer().getAdvancementLoader();
        for (String name : List.of("empty_streets", "gone_to_seed", "clearing_the_way", "timber", "mind_your_step",
                "salvage_rights", "jimmied")) {
            test.assertTrue(loader.get(Stillborough.id("adventure/" + name)) != null, "missing advancement " + name);
        }
        test.complete();
    }

    // The only server player TestContext can make in 1.21.1; it is marked for removal in a later
    // version, where the test API replaces it.
    @SuppressWarnings("removal")
    private static ServerPlayerEntity serverPlayer(TestContext test) {
        return test.createMockCreativeServerPlayerInWorld();
    }

    /** A five-log oak with a crown of leaves, grown ({@code natural}) or placed by a builder. */
    private static void plantTree(TestContext test, boolean natural) {
        BlockState leaves = Blocks.OAK_LEAVES.getDefaultState()
                .with(LeavesBlock.PERSISTENT, !natural)
                .with(LeavesBlock.DISTANCE, 1);
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                for (int y = 4; y <= 6; y++) {
                    test.setBlockState(x, y, z, leaves);
                }
            }
        }
        for (int y = 1; y <= 5; y++) {
            test.setBlockState(2, y, 2, Blocks.OAK_LOG);
        }
    }

    private static List<ItemStack> roll(TestContext test, String table, long seed) {
        return rollTable(test, RegistryKey.of(RegistryKeys.LOOT_TABLE, Stillborough.id("chests/" + table)), seed);
    }

    private static List<ItemStack> rollTable(TestContext test, RegistryKey<LootTable> table, long seed) {
        ServerWorld world = test.getWorld();
        var loot = world.getServer().getReloadableRegistries().getLootTable(table);
        var parameters = new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(test.getAbsolutePos(BlockPos.ORIGIN)))
                .build(LootContextTypes.CHEST);
        return new ArrayList<>(loot.generateLoot(parameters, seed));
    }

    private static List<StructureTemplate.StructureBlockInfo> infos(TestContext test, String template, Block block) {
        var found = test.getWorld().getStructureTemplateManager().getTemplate(Stillborough.id(template));
        test.assertTrue(found.isPresent(), "missing template " + template);
        return found.get().getInfosForBlock(BlockPos.ORIGIN, new StructurePlacementData(), block);
    }

    private static void expectContainer(TestContext test, String template, Block block, String table) {
        String wanted = Stillborough.MOD_ID + ":chests/" + table;
        test.assertTrue(infos(test, template, block).stream()
                .anyMatch(info -> info.nbt() != null && wanted.equals(info.nbt().getString("LootTable"))),
                template + " has no " + table + " container");
    }
}
