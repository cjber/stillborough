package net.stillborough.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
//? if <1.21.11 {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//?}
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.stillborough.gametest.StillboroughTests;
import net.stillborough.gametest.TestCompat;

//? if <1.21.11 {
public final class FabricGameTests implements FabricGameTest {
//?} else {
/*public final class FabricGameTests {
*///?}
    static {
        PlayerBlockBreakEvents.BEFORE.register(
                (world, player, pos, state, blockEntity) -> {
                    if (TestCompat.hasTag(player, "stillborough_cancel_break")
                            && state.is(Blocks.OAK_LOG)) {
                        world.setBlock(pos, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 3);
                        return false;
                    }
                    return true;
                });
    }

    private final StillboroughTests test = new StillboroughTests();

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void everyCityAndFarmAssembles(GameTestHelper helper) {
        test.everyCityAndFarmAssembles(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void squaresNeverOpenOntoDeadEnds(GameTestHelper helper) {
        test.squaresNeverOpenOntoDeadEnds(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void toolCachesHoldTheirTools(GameTestHelper helper) {
        test.toolCachesHoldTheirTools(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void everyLootTableRollsItems(GameTestHelper helper) {
        test.everyLootTableRollsItems(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void clinicCellarsSpawnTheLocalUndead(GameTestHelper helper) {
        test.clinicCellarsSpawnTheLocalUndead(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void spawnSpacingComesFromTheConfig(GameTestHelper helper) {
        test.spawnSpacingComesFromTheConfig(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void switchedOffStructuresNeverStart(GameTestHelper helper) {
        test.switchedOffStructuresNeverStart(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void switchedOffStructuresAreNotSearched(GameTestHelper helper) {
        test.switchedOffStructuresAreNotSearched(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void mapChestsNeverGiveBlankMaps(GameTestHelper helper) {
        test.mapChestsNeverGiveBlankMaps(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void farmsCheckTheBiomeBeforeTheGround(GameTestHelper helper) {
        test.farmsCheckTheBiomeBeforeTheGround(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void macheteClearsUndergrowth(GameTestHelper helper) {
        test.macheteClearsUndergrowth(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void toolsBehaveLikeIronTools(GameTestHelper helper) {
        test.toolsBehaveLikeIronTools(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetFellsATree(GameTestHelper helper) {
        test.hatchetFellsATree(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetFellsATreeInCreative(GameTestHelper helper) {
        test.hatchetFellsATreeInCreative(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void sneakingCutsOneLog(GameTestHelper helper) {
        test.sneakingCutsOneLog(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetFellsNoMoreThanTheConfiguredLogs(GameTestHelper helper) {
        test.hatchetFellsNoMoreThanTheConfiguredLogs(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetSparesBuildings(GameTestHelper helper) {
        test.hatchetSparesBuildings(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetFellsVanillaTrees(GameTestHelper helper) {
        test.hatchetFellsVanillaTrees(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void hatchetStopsBeforeBreaking(GameTestHelper helper) {
        test.hatchetStopsBeforeBreaking(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void cancelledHatchetBreakDoesNotFell(GameTestHelper helper) {
        test.cancelledHatchetBreakDoesNotFell(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void cancelledHatchetBreakWithReplacementDoesNotFell(GameTestHelper helper) {
        test.cancelledHatchetBreakWithReplacementDoesNotFell(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void rottenPlanksGiveWayUnderAZombie(GameTestHelper helper) {
        test.rottenPlanksGiveWayUnderAZombie(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void rottenPlanksHoldASneakingPlayer(GameTestHelper helper) {
        test.rottenPlanksHoldASneakingPlayer(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void crowbarPriesAStrongboxOpen(GameTestHelper helper) {
        test.crowbarPriesAStrongboxOpen(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void strongboxStaysLockedWithoutACrowbar(GameTestHelper helper) {
        test.strongboxStaysLockedWithoutACrowbar(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void strongboxAlwaysSpillsSeveralStacks(GameTestHelper helper) {
        test.strongboxAlwaysSpillsSeveralStacks(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void blockItemsUseTheBlockName(GameTestHelper helper) {
        test.blockItemsUseTheBlockName(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void crowbarIsAnIronTool(GameTestHelper helper) {
        test.crowbarIsAnIronTool(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void townsAndFarmsHoldStrongboxes(GameTestHelper helper) {
        test.townsAndFarmsHoldStrongboxes(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    //?} else {
    /*@net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "stillborough_test:default")
    *///?}
    public void advancementsLoad(GameTestHelper helper) {
        test.advancementsLoad(helper);
    }
}
