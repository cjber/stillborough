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
import net.stillborough.config.StillboroughConfig;
import net.stillborough.world.ConfiguredSpreadPlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Drops the map to a switched off kind from loot; vanilla would leave a blank map carrying its name.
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

  @Inject(method = "run", at = @At("HEAD"), cancellable = true)
  private void stillborough$dropSwitchedOffMap(
      ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> info) {
    //? if >=26.4.1 {
    /*var tag = destination.unwrapKey().orElse(null);
    *///?} else {
    var tag = destination;
    //?}
    for (var setting : ConfiguredSpreadPlacement.Setting.values()) {
      if (TagKey.create(Registries.STRUCTURE, setting.id()).equals(tag)
          && !setting.spread(StillboroughConfig.get()).enabled()) {
        // Not ItemStack.EMPTY: the functions after this one would rename that shared instance.
        info.setReturnValue(new ItemStack(Items.MAP, 0));
      }
    }
  }
}
