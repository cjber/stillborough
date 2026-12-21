package net.stillborough;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.stillborough.compat.Compat;
import net.stillborough.config.StillboroughConfig;
import net.stillborough.item.TreeFeller;
import net.stillborough.platform.Platform;
import net.stillborough.world.ConfiguredSpreadPlacement;
import net.stillborough.world.DryJigsawStructure;

/** Shared mod entrypoint: config, registries and world generation hooks. */
public final class Stillborough {
  public static final String MOD_ID = "stillborough";

  private Stillborough() {}

  public static ResourceLocation id(String path) {
    return Compat.id(MOD_ID, path);
  }

  public static void init(Platform platform) {
    Platform.set(platform);
    StillboroughConfig.load(platform.configDir().resolve("stillborough.json"));
    ConfiguredSpreadPlacement.register();
    DryJigsawStructure.register();
    StillboroughContent.register();
    platform.onBlockBroken((level, player, pos, state, tool, sneaking) -> {
      if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
        TreeFeller.afterBreak(serverLevel, serverPlayer, pos, state, tool, sneaking);
      }
    });
    platform.runAfterContentRegistered(StillboroughContent::addToCreativeTab);
  }
}
