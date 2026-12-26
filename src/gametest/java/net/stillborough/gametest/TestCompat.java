package net.stillborough.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
//? if >=1.21.11 {
import net.minecraft.resources.ResourceKey;
//?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
//? if >=26.4.1 {
/*import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.maps.MapId;
*///?}
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.stillborough.Stillborough;
import net.stillborough.compat.Compat;

/** Version differences the shared gametests meet. */
public final class TestCompat {
    private TestCompat() {
    }

    @SuppressWarnings("removal")
    public static ServerPlayer serverPlayer(GameTestHelper helper) {
//? if <1.21 {
        /*try {
            return helper.makeMockServerPlayerInLevel();
        } catch (NullPointerException error) {
            // Forge 1.20.1 logs mock players in through PlayerList, which needs a netty channel.
            ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                    new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),
                            "test-mock-player"));
            player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(
                    helper.getLevel().getServer(),
                    new net.minecraft.network.Connection(
                            net.minecraft.network.protocol.PacketFlow.SERVERBOUND),
                    player);
            return player;
        }
        *///?} else {
        return helper.makeMockServerPlayerInLevel();
        //?}
    }

    public static Player survivalPlayer(GameTestHelper helper) {
//? if >=1.21 {
        return helper.makeMockPlayer(GameType.SURVIVAL);
//?} else {
        /*return helper.makeMockSurvivalPlayer();
        *///?}
    }

    public static void setGameMode(ServerPlayer player, GameType mode) {
        player.gameMode.changeGameModeForPlayer(mode);
    }

    public static void setItemInHand(Player player, InteractionHand hand, ItemStack stack) {
        player.setItemInHand(hand, stack);
    }

    public static void setSneaking(Player player, boolean sneaking) {
        player.setShiftKeyDown(sneaking);
    }

    public static boolean hasTag(Player player, String tag) {
//? if >=26.4.1 {
        /*return player.entityTags().contains(tag);
        *///?} else {
        return player.getTags().contains(tag);
        //?}
    }

    public static Block shortGrass() {
//? if >=1.21 {
        return Blocks.SHORT_GRASS;
//?} else {
        /*return Blocks.GRASS;
        *///?}
    }

    public static void expectBlock(GameTestHelper helper, Block expected, int x, int y, int z) {
        BlockState state = helper.getBlockState(new BlockPos(x, y, z));
        helper.assertTrue(state.getBlock() == expected,
                "expected " + expected.getName().getString() + " at " + x + "," + y + "," + z
                        + " but was " + state.getBlock().getName().getString());
    }

    public static int countItemEntities(GameTestHelper helper, Item item, BlockPos relativeCenter,
            double radius) {
        Vec3 center = helper.absoluteVec(Vec3.atCenterOf(relativeCenter));
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, box,
                entity -> entity.getItem().is(item)).size();
    }

    public static List<ItemStack> rollTable(ServerLevel level, ResourceLocation id, long seed) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(BlockPos.ZERO))
                .create(LootContextParamSets.CHEST);
        return new ArrayList<>(Compat.lootTable(level, id).getRandomItems(params, seed));
    }

    public static List<ItemStack> rollChest(ServerLevel level, String table, long seed) {
        return rollTable(level, Stillborough.id("chests/" + table), seed);
    }

    public static boolean hasStoredEnchantments(ItemStack stack) {
//? if >=1.21 {
        var enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return enchantments != null && !enchantments.isEmpty();
//?} else {
        /*return !net.minecraft.world.item.EnchantedBookItem.getEnchantments(stack).isEmpty();
        *///?}
    }

    public static boolean isBlankMap(ItemStack stack) {
//? if >=26.4.1 {
        /*return stack.is(Items.FILLED_MAP) && !stack.has(DataComponents.MAP_ID) || stack.is(Items.MAP);
        *///?} else {
        return stack.is(Items.MAP);
        //?}
    }

    /** Runs our map function over a map that already leads somewhere, as after a successful search. */
    public static ItemStack applyMapFunction(ServerLevel level) {
        var cities = TagKey.create(Registries.STRUCTURE, Stillborough.id("cities"));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(BlockPos.ZERO))
                .create(LootContextParamSets.CHEST);
//? if >=26.4.1 {
        /*ItemStack found = new ItemStack(Items.FILLED_MAP);
        found.set(DataComponents.MAP_ID, new MapId(0));
        var function = ExplorationMapFunction.makeExplorationMap(
                level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(cities));
        *///?} else {
        ItemStack found = new ItemStack(Items.FILLED_MAP);
        var function = ExplorationMapFunction.makeExplorationMap().setDestination(cities);
        //?}
//? if >=1.21 {
        LootContext context = new LootContext.Builder(params).create(Optional.empty());
//?} else {
        /*LootContext context = new LootContext.Builder(params).create(null);
        *///?}
        return function.build().apply(found, context);
    }

    public static boolean placeFeature(ServerLevel level, ResourceLocation id, long seed,
            BlockPos pos) {
        RandomSource random = RandomSource.create(seed);
//? if >=26.4.1 {
        /*var feature = level.registryAccess().lookupOrThrow(Registries.FEATURE).getValue(id);
        return feature != null
                && feature.place(level, level.getChunkSource().getGenerator(), random, pos);
        *///?} elif >=1.21.11 {
        /*var feature = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getValue(id);
        return feature != null
                && feature.place(level, level.getChunkSource().getGenerator(), random, pos);
        *///?} else {
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(id);
        return feature != null
                && feature.place(level, level.getChunkSource().getGenerator(), random, pos);
        //?}
    }

    public static StructureTemplateManager structureTemplates(ServerLevel level) {
//? if >=26.4.1 {
        /*return level.getStructureTemplateManager();
        *///?} else {
        return level.getStructureManager();
        //?}
    }

    public static List<StructureTemplate.StructureBlockInfo> infos(ServerLevel level, String template,
            Block block) {
        Optional<StructureTemplate> found = structureTemplates(level).get(Stillborough.id(template));
        if (found.isEmpty()) {
            throw new IllegalStateException("missing template " + template);
        }
        return found.get().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block);
    }

    public static Structure structure(ServerLevel level, ResourceLocation id) {
        RegistryAccess registries = level.registryAccess();
//? if >=1.21.11 {
        /*return registries.lookupOrThrow(Registries.STRUCTURE).getValue(id);
        *///?} else {
        return registries.registryOrThrow(Registries.STRUCTURE).get(id);
        //?}
    }

    public static ChunkGeneratorStructureState structureState(ServerLevel level,
            Holder<Biome> biome, StructureSet set) {
        return ChunkGeneratorStructureState.createForFlat(level.getChunkSource().randomState(), 1L,
//? if >=26.4.1 {
                /*new ChunkPos(0, 0),
                *///?}
                new FixedBiomeSource(biome), Stream.of(Holder.direct(set)));
    }

    public static StructureSet structureSet(ServerLevel level, ResourceLocation id) {
        RegistryAccess registries = level.registryAccess();
//? if >=1.21.11 {
        /*return registries.lookupOrThrow(Registries.STRUCTURE_SET).getValue(id);
        *///?} else {
        return registries.registryOrThrow(Registries.STRUCTURE_SET).get(id);
        //?}
    }

    public static boolean structureValid(StructureStart start) {
        if (start == null) {
            return false;
        }
//? if >=26.4.1 {
        /*return !start.getPieces().isEmpty();
        *///?} else {
        return start.isValid();
        //?}
    }

    public static StructureStart startAt(ServerLevel level, ResourceLocation id, int chunkX,
            int chunkZ) {
        return generateAt(level, id, chunkX, chunkZ, level, biome -> true, true);
    }

    public static StructureStart generateAt(ServerLevel level, ResourceLocation id, int chunkX,
            int chunkZ, LevelHeightAccessor heightAccessor,
            Predicate<Holder<Biome>> validBiome) {
        return generateAt(level, id, chunkX, chunkZ, heightAccessor, validBiome, false);
    }

    private static StructureStart generateAt(ServerLevel level, ResourceLocation id, int chunkX,
            int chunkZ, LevelHeightAccessor heightAccessor,
            Predicate<Holder<Biome>> validBiome, boolean unwrapDry) {
        RegistryAccess registries = level.registryAccess();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        var biomes = generator.getBiomeSource();
        RandomState noise = level.getChunkSource().getGeneratorState().randomState();
        StructureTemplateManager templates = structureTemplates(level);
        long seed = level.getSeed();
        var chunk = new net.minecraft.world.level.ChunkPos(chunkX, chunkZ);
//? if >=26.4.1 {
        /*var holder = registries.lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id));
        var sampler = noise.createClimateSampler(
                net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder()
                        .enableCaches().build());
        return holder.value().generate(holder, level.dimension(), registries, generator, biomes,
                sampler, noise, templates, seed, chunk, heightAccessor, validBiome);
        *///?} elif >=1.21.11 {
        /*var holder = registries.lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id));
        return holder.value().generate(holder, level.dimension(), registries, generator, biomes,
                noise, templates, seed, chunk, 0, heightAccessor, validBiome);
        *///?} else {
        Structure structure = registries.registryOrThrow(Registries.STRUCTURE).get(id);
        if (unwrapDry && structure instanceof net.stillborough.world.DryJigsawStructure dry) {
            structure = dry.jigsaw();
        }
        return structure.generate(registries, generator, biomes, noise, templates, seed, chunk, 0,
                heightAccessor, validBiome);
        //?}
    }

    public static boolean recipePresent(ServerLevel level, ResourceLocation id) {
//? if >=1.21.11 {
        /*var holder = level.getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, id)).orElse(null);
        if (holder == null) return false;
        var displays = holder.value().display();
        if (displays.isEmpty()) return false;
        return !displays.get(0).result().resolveForFirstStack(
                net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level))
                .isEmpty();
        *///?} elif >=1.21 {
        var holder = level.getServer().getRecipeManager().byKey(id).orElse(null);
        return holder != null && !holder.value().getResultItem(level.registryAccess()).isEmpty();
//?} else {
        /*var recipe = level.getServer().getRecipeManager().byKey(id).orElse(null);
        return recipe != null && !recipe.getResultItem(level.registryAccess()).isEmpty();
        *///?}
    }

    public static boolean advancementLoaded(MinecraftServer server, ResourceLocation id) {
//? if >=1.21 {
        return server.getAdvancements().get(id) != null;
//?} else {
        /*return server.getAdvancements().getAdvancement(id) != null;
        *///?}
    }

    public static boolean advancementDone(ServerPlayer player, ResourceLocation id) {
//? if >=1.21 {
        return player.getAdvancements().getOrStartProgress(
                player.level().getServer().getAdvancements().get(id)).isDone();
//?} else {
        /*return player.getAdvancements().getOrStartProgress(
                player.level().getServer().getAdvancements().getAdvancement(id)).isDone();
        *///?}
    }

    public static CompoundTag compound(CompoundTag tag, String key) {
//? if >=1.21.11 {
        /*return tag.getCompoundOrEmpty(key);
        *///?} else {
        return tag.getCompound(key);
        //?}
    }

    public static String string(CompoundTag tag, String key) {
//? if >=1.21.11 {
        /*return tag.getStringOr(key, "");
        *///?} else {
        return tag.getString(key);
        //?}
    }

    @SuppressWarnings("deprecation")
    public static EntityType<?> entityType(ResourceLocation id) {
//? if >=1.21.11 {
        /*return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(id);
        *///?} else {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(id);
        //?}
    }

    public static boolean spawnsUndead(Structure structure, EntityType<?> type) {
        var override = structure.spawnOverrides().get(MobCategory.MONSTER);
        if (override == null) {
            return false;
        }
//? if >=1.21.11 {
        /*return override.spawns().unwrap().stream()
                .anyMatch(weighted -> weighted.value().type() == type);
        *///?} else {
        return override.spawns().unwrap().stream().anyMatch(data -> data.type == type);
        //?}
    }

    public static void useItemOn(BlockState state, ItemStack stack, Level level, Player player,
            InteractionHand hand, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), DirectionAccess.UP, pos, false);
//? if <1.21 {
        /*state.use(level, player, hand, hit);
        *///?} else {
        state.useItemOn(stack, level, player, hand, hit);
        //?}
    }

    public static void useWithoutItem(BlockState state, Level level, Player player, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), DirectionAccess.UP, pos, false);
//? if >=1.21 {
        state.useWithoutItem(level, player, hit);
//?} else {
        /*state.use(level, player, InteractionHand.MAIN_HAND, hit);
        *///?}
    }

    public static InteractionResult useMacheteOn(Player player, ItemStack stack, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), DirectionAccess.UP, pos, false);
        return stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    public static boolean canRepair(ItemStack tool) {
        ItemStack ingot = new ItemStack(net.minecraft.world.item.Items.IRON_INGOT);
//? if >=1.21.11 {
        /*return tool.isValidRepairItem(ingot);
        *///?} else {
        return tool.getItem().isValidRepairItem(tool, ingot);
        //?}
    }

    public static boolean isCorrectToolForDrops(ItemStack stack, Block block) {
        return stack.isCorrectToolForDrops(block.defaultBlockState());
    }

    public static float destroySpeed(ItemStack stack, BlockState state) {
        return stack.getDestroySpeed(state);
    }

    public static boolean onCooldown(Player player, Item item) {
        return Compat.onCooldown(player, item);
    }

    public static boolean blockTicksQueued(ServerLevel level, BlockPos pos, Block block) {
        return level.getBlockTicks().hasScheduledTick(pos, block);
    }

    private static final class DirectionAccess {
        static final net.minecraft.core.Direction UP = net.minecraft.core.Direction.UP;
    }
}
