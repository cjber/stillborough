package net.stillborough.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.stillborough.platform.Platform;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reports a block break only after the server finished removing the block and damaging the tool.
 * Forge and NeoForge have no successful post-break event once drops are skipped, and Fabric's AFTER
 * event fires before the tool is damaged.
 */
@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
  @Shadow protected ServerLevel level;

  @Shadow @Final protected ServerPlayer player;

  @Unique private BlockState stillborough$originalState;
  @Unique private ItemStack stillborough$tool;
  @Unique private boolean stillborough$sneaking;
  @Unique private boolean stillborough$active;

  @Inject(method = "destroyBlock", at = @At("HEAD"))
  private void stillborough$captureBreak(BlockPos pos, CallbackInfoReturnable<Boolean> info) {
    stillborough$originalState = level.getBlockState(pos);
    stillborough$tool = player.getMainHandItem();
    stillborough$sneaking = player.isShiftKeyDown();
    stillborough$active = true;
  }

  @Inject(method = "destroyBlock", at = @At("RETURN"))
  private void stillborough$afterBreak(BlockPos pos, CallbackInfoReturnable<Boolean> info) {
    if (!stillborough$active) {
      return;
    }
    stillborough$active = false;
    BlockState original = stillborough$originalState;
    ItemStack tool = stillborough$tool;
    boolean sneaking = stillborough$sneaking;
    stillborough$originalState = null;
    stillborough$tool = null;
    if (!info.getReturnValueZ() || original == null || tool == null) {
      return;
    }
    BlockState current = level.getBlockState(pos);
    if (current == original || current.is(original.getBlock())) {
      return;
    }
    Platform.fireBlockBroken(level, player, pos, original, tool, sneaking);
  }
}
