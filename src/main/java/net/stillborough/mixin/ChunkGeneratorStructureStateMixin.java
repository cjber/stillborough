package net.stillborough.mixin;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.stillborough.world.ConfiguredSpreadPlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides switched off placements from structure searches. /locate and exploration maps walk the
 * grid without asking the placement whether a chunk may start one, so a switched off kind would
 * keep the server thread busy for the whole search radius and never be found.
 */
@Mixin(ChunkGeneratorStructureState.class)
abstract class ChunkGeneratorStructureStateMixin {
  @Inject(method = "getPlacementsForStructure", at = @At("RETURN"), cancellable = true)
  private void stillborough$skipSwitchedOff(
      Holder<Structure> structure, CallbackInfoReturnable<List<StructurePlacement>> info) {
    info.setReturnValue(
        info.getReturnValue().stream()
            .filter(
                placement ->
                    !(placement instanceof ConfiguredSpreadPlacement configured)
                        || configured.enabled())
            .toList());
  }
}
