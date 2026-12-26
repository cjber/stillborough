package net.stillborough.mixin;

//? if >=26.4.1 {
/*import net.minecraft.core.HolderSet;
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.stillborough.world.ConfiguredSpreadPlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Drops the map when a search for one of our structure tags finds no destination; vanilla would
 * leave a blank map carrying its name. A switched off kind is hidden from the search too.
 */
@Mixin(ExplorationMapFunction.class)
abstract class ExplorationMapFunctionMixin {
  //? if >=26.4.1 {
  /*@Shadow @Final private HolderSet<Structure> destination;
  *///?} else if >=1.21 {
  @Shadow @Final private TagKey<Structure> destination;
  //?} else {
  /*@Shadow @Final TagKey<Structure> destination;
  *///?}

  @Inject(method = "run", at = @At("RETURN"), cancellable = true)
  private void stillborough$dropMissingMap(
      ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> info) {
    if (!info.getReturnValue().is(Items.MAP)) {
      return;
    }
    //? if >=26.4.1 {
    /*// A map with a destination is still Items.MAP here, told apart by its id.
    if (info.getReturnValue().has(net.minecraft.core.component.DataComponents.MAP_ID)) {
      return;
    }
    var tag = destination.unwrapKey().orElse(null);
    *///?} else {
    var tag = destination;
    //?}
    for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
      if (TagKey.create(Registries.STRUCTURE, setting.id()).equals(tag)) {
        // Not ItemStack.EMPTY: the functions after this one would rename that shared instance.
        info.setReturnValue(new ItemStack(Items.MAP, 0));
        return;
      }
    }
  }
}
