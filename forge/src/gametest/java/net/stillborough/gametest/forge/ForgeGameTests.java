package net.stillborough.gametest.forge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.stillborough.gametest.StillboroughTests;

@PrefixGameTestTemplate(false)
public final class ForgeGameTests {
  private final StillboroughTests test = new StillboroughTests();

  @GameTest(template = "empty", timeoutTicks = 200)
  public void everyCityAndFarmAssembles(GameTestHelper helper) {
    test.everyCityAndFarmAssembles(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void squaresNeverOpenOntoDeadEnds(GameTestHelper helper) {
    test.squaresNeverOpenOntoDeadEnds(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void toolCachesHoldTheirTools(GameTestHelper helper) {
    test.toolCachesHoldTheirTools(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void everyLootTableRollsItems(GameTestHelper helper) {
    test.everyLootTableRollsItems(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void clinicCellarsSpawnTheLocalUndead(GameTestHelper helper) {
    test.clinicCellarsSpawnTheLocalUndead(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void spawnSpacingComesFromTheConfig(GameTestHelper helper) {
    test.spawnSpacingComesFromTheConfig(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void switchedOffStructuresNeverStart(GameTestHelper helper) {
    test.switchedOffStructuresNeverStart(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void macheteClearsUndergrowth(GameTestHelper helper) {
    test.macheteClearsUndergrowth(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void toolsBehaveLikeIronTools(GameTestHelper helper) {
    test.toolsBehaveLikeIronTools(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void hatchetFellsATree(GameTestHelper helper) {
    test.hatchetFellsATree(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void sneakingCutsOneLog(GameTestHelper helper) {
    test.sneakingCutsOneLog(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void hatchetFellsNoMoreThanTheConfiguredLogs(GameTestHelper helper) {
    test.hatchetFellsNoMoreThanTheConfiguredLogs(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void hatchetSparesBuildings(GameTestHelper helper) {
    test.hatchetSparesBuildings(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void hatchetStopsBeforeBreaking(GameTestHelper helper) {
    test.hatchetStopsBeforeBreaking(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void cancelledHatchetBreakDoesNotFell(GameTestHelper helper) {
    test.cancelledHatchetBreakDoesNotFell(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void rottenPlanksGiveWayUnderAZombie(GameTestHelper helper) {
    test.rottenPlanksGiveWayUnderAZombie(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void rottenPlanksHoldASneakingPlayer(GameTestHelper helper) {
    test.rottenPlanksHoldASneakingPlayer(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void crowbarPriesAStrongboxOpen(GameTestHelper helper) {
    test.crowbarPriesAStrongboxOpen(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void strongboxStaysLockedWithoutACrowbar(GameTestHelper helper) {
    test.strongboxStaysLockedWithoutACrowbar(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void strongboxAlwaysSpillsSeveralStacks(GameTestHelper helper) {
    test.strongboxAlwaysSpillsSeveralStacks(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void crowbarIsAnIronTool(GameTestHelper helper) {
    test.crowbarIsAnIronTool(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void townsAndFarmsHoldStrongboxes(GameTestHelper helper) {
    test.townsAndFarmsHoldStrongboxes(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 200)
  public void advancementsLoad(GameTestHelper helper) {
    test.advancementsLoad(helper);
  }
}
