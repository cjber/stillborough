package net.stillborough.gametest.neoforge;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
//? if >=26.3 {
/*import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
*///?} else {
import net.neoforged.neoforge.event.level.BlockEvent;
//?}
import net.stillborough.gametest.TestCompat;

@Mod("stillborough_test")
public final class NeoForgeTestMod {
    public NeoForgeTestMod(IEventBus modBus) {
        modBus.addListener(this::onRegisterGameTests);
//? if >=26.3 {
        /*NeoForge.EVENT_BUS.addListener(BreakBlockEvent.class, event -> {
            if (cancelTestBreak(event.getLevel(), event.getPos(), event.getState(), event.getPlayer())) {
                event.setCanceled(true);
            }
        });
        *///?} else {
        NeoForge.EVENT_BUS.addListener(BlockEvent.BreakEvent.class, event -> {
            if (cancelTestBreak(event.getLevel(), event.getPos(), event.getState(), event.getPlayer())) {
                event.setCanceled(true);
            }
        });
        //?}
    }

    private static boolean cancelTestBreak(
            LevelAccessor level, BlockPos pos, BlockState state, Player player) {
        if (TestCompat.hasTag(player, "stillborough_cancel_break")
                && state.is(Blocks.OAK_LOG)) {
            level.setBlock(pos, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 3);
            return true;
        }
        return false;
    }

//? if <1.21.11 {
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        event.register(NeoForgeGameTests.class);
    }
//?} else {
/*    @SuppressWarnings({"rawtypes", "unchecked"})
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        Holder environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath("stillborough_test", "default"),
                new TestEnvironmentDefinition.AllOf());
        NeoForgeGameTests test = new NeoForgeGameTests();
        register(event, environment, "every_city_and_farm_assembles", 200, test::everyCityAndFarmAssembles);
        register(event, environment, "squares_never_open_onto_dead_ends", 200, test::squaresNeverOpenOntoDeadEnds);
        register(event, environment, "tool_caches_hold_their_tools", 200, test::toolCachesHoldTheirTools);
        register(event, environment, "every_loot_table_rolls_items", 200, test::everyLootTableRollsItems);
        register(event, environment, "clinic_cellars_spawn_the_local_undead", 200, test::clinicCellarsSpawnTheLocalUndead);
        register(event, environment, "spawn_spacing_comes_from_the_config", 200, test::spawnSpacingComesFromTheConfig);
        register(event, environment, "switched_off_structures_never_start", 200, test::switchedOffStructuresNeverStart);
        register(event, environment, "switched_off_structures_are_not_searched", 200, test::switchedOffStructuresAreNotSearched);
        register(event, environment, "map_chests_never_give_blank_maps", 200, test::mapChestsNeverGiveBlankMaps);
        register(event, environment, "farms_check_the_biome_before_the_ground", 200, test::farmsCheckTheBiomeBeforeTheGround);
        register(event, environment, "machete_clears_undergrowth", 200, test::macheteClearsUndergrowth);
        register(event, environment, "tools_behave_like_iron_tools", 200, test::toolsBehaveLikeIronTools);
        register(event, environment, "hatchet_fells_a_tree", 200, test::hatchetFellsATree);
        register(event, environment, "hatchet_fells_a_tree_in_creative", 200, test::hatchetFellsATreeInCreative);
        register(event, environment, "sneaking_cuts_one_log", 200, test::sneakingCutsOneLog);
        register(event, environment, "hatchet_fells_no_more_than_the_configured_logs", 200, test::hatchetFellsNoMoreThanTheConfiguredLogs);
        register(event, environment, "hatchet_spares_buildings", 200, test::hatchetSparesBuildings);
        register(event, environment, "hatchet_fells_vanilla_trees", 200, test::hatchetFellsVanillaTrees);
        register(event, environment, "hatchet_stops_before_breaking", 200, test::hatchetStopsBeforeBreaking);
        register(event, environment, "cancelled_hatchet_break_does_not_fell", 200, test::cancelledHatchetBreakDoesNotFell);
        register(event, environment, "cancelled_hatchet_break_with_replacement_does_not_fell", 200, test::cancelledHatchetBreakWithReplacementDoesNotFell);
        register(event, environment, "rotten_planks_give_way_under_a_zombie", 200, test::rottenPlanksGiveWayUnderAZombie);
        register(event, environment, "rotten_planks_hold_a_sneaking_player", 200, test::rottenPlanksHoldASneakingPlayer);
        register(event, environment, "crowbar_pries_a_strongbox_open", 200, test::crowbarPriesAStrongboxOpen);
        register(event, environment, "strongbox_stays_locked_without_a_crowbar", 200, test::strongboxStaysLockedWithoutACrowbar);
        register(event, environment, "strongbox_always_spills_several_stacks", 200, test::strongboxAlwaysSpillsSeveralStacks);
        register(event, environment, "block_items_use_the_block_name", 200, test::blockItemsUseTheBlockName);
        register(event, environment, "crowbar_is_an_iron_tool", 200, test::crowbarIsAnIronTool);
        register(event, environment, "towns_and_farms_hold_strongboxes", 200, test::townsAndFarmsHoldStrongboxes);
        register(event, environment, "advancements_load", 200, test::advancementsLoad);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void register(RegisterGameTestsEvent event, Holder environment, String name,
            int maxTicks, Consumer<GameTestHelper> body) {
        TestData data = new TestData(environment,
                Identifier.fromNamespaceAndPath("minecraft", "empty"), maxTicks, 0, true,
                Rotation.NONE);
        event.registerTest(
                Identifier.fromNamespaceAndPath("stillborough_test", name),
                testData -> new MethodGameTest(testData, body), data);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class MethodGameTest extends GameTestInstance {
        private final Consumer<GameTestHelper> body;

        private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
            super(data);
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Stillborough game test");
        }
    }
*///?}
}
