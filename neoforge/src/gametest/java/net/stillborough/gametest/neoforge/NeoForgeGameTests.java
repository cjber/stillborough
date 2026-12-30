package net.stillborough.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;
//? if <1.21.11 {
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}
import net.stillborough.gametest.StillboroughTests;

//? if <1.21.11 {
@PrefixGameTestTemplate(false)
//?}
public final class NeoForgeGameTests {
    private final StillboroughTests test = new StillboroughTests();

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void everyCityAndFarmAssembles(GameTestHelper helper) {
        test.everyCityAndFarmAssembles(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void squaresNeverOpenOntoDeadEnds(GameTestHelper helper) {
        test.squaresNeverOpenOntoDeadEnds(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void toolCachesHoldTheirTools(GameTestHelper helper) {
        test.toolCachesHoldTheirTools(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void everyLootTableRollsItems(GameTestHelper helper) {
        test.everyLootTableRollsItems(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void clinicCellarsSpawnTheLocalUndead(GameTestHelper helper) {
        test.clinicCellarsSpawnTheLocalUndead(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void spawnSpacingComesFromTheConfig(GameTestHelper helper) {
        test.spawnSpacingComesFromTheConfig(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void switchedOffStructuresNeverStart(GameTestHelper helper) {
        test.switchedOffStructuresNeverStart(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void switchedOffStructuresAreNotSearched(GameTestHelper helper) {
        test.switchedOffStructuresAreNotSearched(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void mapChestsNeverGiveBlankMaps(GameTestHelper helper) {
        test.mapChestsNeverGiveBlankMaps(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void farmsCheckTheBiomeBeforeTheGround(GameTestHelper helper) {
        test.farmsCheckTheBiomeBeforeTheGround(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void macheteClearsUndergrowth(GameTestHelper helper) {
        test.macheteClearsUndergrowth(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void toolsBehaveLikeIronTools(GameTestHelper helper) {
        test.toolsBehaveLikeIronTools(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetFellsATree(GameTestHelper helper) {
        test.hatchetFellsATree(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetFellsATreeInCreative(GameTestHelper helper) {
        test.hatchetFellsATreeInCreative(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void sneakingCutsOneLog(GameTestHelper helper) {
        test.sneakingCutsOneLog(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetFellsNoMoreThanTheConfiguredLogs(GameTestHelper helper) {
        test.hatchetFellsNoMoreThanTheConfiguredLogs(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetSparesBuildings(GameTestHelper helper) {
        test.hatchetSparesBuildings(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetFellsVanillaTrees(GameTestHelper helper) {
        test.hatchetFellsVanillaTrees(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void hatchetStopsBeforeBreaking(GameTestHelper helper) {
        test.hatchetStopsBeforeBreaking(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void cancelledHatchetBreakDoesNotFell(GameTestHelper helper) {
        test.cancelledHatchetBreakDoesNotFell(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void cancelledHatchetBreakWithReplacementDoesNotFell(GameTestHelper helper) {
        test.cancelledHatchetBreakWithReplacementDoesNotFell(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void rottenPlanksGiveWayUnderAZombie(GameTestHelper helper) {
        test.rottenPlanksGiveWayUnderAZombie(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void rottenPlanksHoldASneakingPlayer(GameTestHelper helper) {
        test.rottenPlanksHoldASneakingPlayer(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void crowbarPriesAStrongboxOpen(GameTestHelper helper) {
        test.crowbarPriesAStrongboxOpen(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void strongboxStaysLockedWithoutACrowbar(GameTestHelper helper) {
        test.strongboxStaysLockedWithoutACrowbar(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void strongboxAlwaysSpillsSeveralStacks(GameTestHelper helper) {
        test.strongboxAlwaysSpillsSeveralStacks(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void blockItemsUseTheBlockName(GameTestHelper helper) {
        test.blockItemsUseTheBlockName(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void crowbarIsAnIronTool(GameTestHelper helper) {
        test.crowbarIsAnIronTool(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void townsAndFarmsHoldStrongboxes(GameTestHelper helper) {
        test.townsAndFarmsHoldStrongboxes(helper);
    }

    //? if <1.21.11 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public void advancementsLoad(GameTestHelper helper) {
        test.advancementsLoad(helper);
    }
}
